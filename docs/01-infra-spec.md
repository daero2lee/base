# 01. 공용 인프라 docker-compose 명세

인프라는 **두 벌**을 제공한다. 앱(monolith/msa)은 기본적으로 single을 include하고, HA는 파일 교체로 전환한다.

| 파일 | 용도 |
|---|---|
| `docker-compose.infra.yml` | 단일 노드 구성 — 평소 개발용, 가볍고 빠름 |
| `docker-compose.infra-ha.yml` | 이중화 구성 — 레플리케이션/페일오버 검증용 |

## 공통 요구사항 (두 파일 모두)

- Compose spec 최신 문법 (`version:` 키 사용 안 함)
- 모든 서비스에 `healthcheck` 정의 (앱이 `depends_on: condition: service_healthy` 가능해야 함)
- named volume 영속화, 공용 네트워크 `platform-net` (bridge, 이름 고정)
- 계정/비밀번호는 `.env` 주입, 루트 `.env.example`에 키 목록 커밋 (실값 금지)
- 로컬 개발용 — 보안 플러그인/TLS 비활성화
- 두 구성은 **동시에 띄우지 않는다** (포트/볼륨 이름 충돌 없게 HA 쪽 볼륨은 별도 이름 사용)

---

## A. 단일 구성 (`docker-compose.infra.yml`)

| 서비스 | 이미지 | 호스트 포트 | 비고 |
|---|---|---|---|
| postgres | postgres:16-alpine | 5432 | init 스크립트(`docker/postgres/init.sql`)로 `platform`, `auth`, `user` DB 생성 |
| mongodb | mongo:8 | 27017 | 채팅 메시지 저장용 |
| redis | redis:7-alpine | 6379 | append-only 켜기 |
| rabbitmq | rabbitmq:4-management | 5672, 15672 | management UI 포함 |
| kafka | apache/kafka:3.9.x | 9092(내부), 9094(호스트) | KRaft 단일 노드. 내부(kafka:9092)/호스트(localhost:9094) 리스너 분리 광고 |
| opensearch | opensearchproject/opensearch:2.x | 9200 | single-node, security 비활성, heap 512m |
| opensearch-dashboards | opensearchproject/opensearch-dashboards:2.x | 5601 | security 비활성 설정 맞춤 |

---

## B. 이중화 구성 (`docker-compose.infra-ha.yml`)

로컬 머신에서 돌 수 있는 최소 HA 토폴로지. 리소스 한계를 고려해 heap/메모리 상한을 낮게 잡는다.

### PostgreSQL — primary + replica (streaming replication)
- `postgres-primary`(5432) + `postgres-replica`(5433, read-only)
- 스트리밍 복제 구성이 간단한 bitnami/postgresql 이미지 사용 권장 (repmgr 불필요, 자동 페일오버는 스코프 외 — 복제 동작 확인까지만)
- primary에 동일한 init DB 생성

### MongoDB — replica set: primary + secondary + arbiter
- `mongo-primary`(27017), `mongo-secondary`(27018), `mongo-arbiter`(27019)
- replica set 이름 `rs0`, keyFile 없이 (로컬, 인증 비활성)
- 초기화 컨테이너(또는 healthcheck 겸용 init 서비스)가 `rs.initiate()` 수행 — arbiter는 `arbiterOnly: true`
- 앱 접속 URI: `mongodb://mongo-primary:27017,mongo-secondary:27018/chat?replicaSet=rs0`

### Redis — Sentinel 구성 (노드 3개)
- `redis-master`(6379) + `redis-replica-1`(6380) + `redis-replica-2`(6381)
- `sentinel-1..3`(26379~26381), quorum 2, master 이름 `platform-master`
- 앱은 sentinel 경유 접속 (Spring: `spring.data.redis.sentinel.master/nodes`)

### RabbitMQ — 3노드 클러스터
- `rabbitmq-1..3`, 동일 erlang cookie(.env 주입), `rabbitmq-1`에만 management UI 호스트 노출(15672)
- quorum queue 사용을 기본 정책으로 문서화 (앱 명세의 queue 선언은 quorum 타입 arguments 사용)

### Kafka — 3브로커 KRaft 클러스터
- `kafka-1..3` combined mode(broker+controller), controller quorum 3노드
- 호스트 리스너 9094/9095/9096, 내부 리스너 kafka-N:9092
- 기본 replication factor 3, min.insync.replicas 2

### OpenSearch — 2노드 클러스터
- `opensearch-1`(9200) + `opensearch-2`(9201), `discovery.seed_hosts`/`initial_cluster_manager_nodes` 설정
- dashboards는 1개, 두 노드 모두 hosts로 지정

### 앱 연결 전환
- 앱의 `docker` 프로파일은 접속 정보를 전부 환경변수로 받으므로, HA 전환 시 compose의 environment 값만 교체하면 된다
- Redis만 접속 방식 자체가 다름(standalone ↔ sentinel) — 앱 명세에서 두 방식 모두 환경변수로 선택 가능하게 구성할 것 (`REDIS_MODE=standalone|sentinel`)

---

## 완료 기준

### 단일 구성
1. `docker compose -f docker-compose.infra.yml config -q` 통과, `up -d` 후 전 컨테이너 healthy
2. 스모크: psql 접속 + DB 3개 확인, mongosh ping, redis-cli ping, RabbitMQ UI(15672) 응답, OpenSearch `curl :9200`, kafka-topics.sh 토픽 생성/조회

### 이중화 구성
1. `config -q` 통과, `up -d` 후 전 컨테이너 healthy
2. 복제 동작 확인:
   - PostgreSQL: primary에 INSERT → replica에서 SELECT로 확인
   - MongoDB: `rs.status()`에 PRIMARY/SECONDARY/ARBITER 3멤버, primary 쓰기 → secondary 읽기(readPreference) 확인
   - Redis: master 쓰기 → replica에서 읽기, `SENTINEL master platform-master` 응답 확인
   - RabbitMQ: `rabbitmqctl cluster_status`에 3노드
   - Kafka: replication-factor 3 토픽 생성 → describe로 ISR 3개 확인
   - OpenSearch: `_cluster/health`에서 nodes 2, status green(또는 yellow 사유 명시)
3. 페일오버 스모크 (최소 2개):
   - `docker stop mongo-primary` → secondary가 PRIMARY로 승격되는지 `rs.status()` 확인 후 재기동
   - `docker stop redis-master` → sentinel이 replica를 master로 승격하는지 확인 후 재기동
4. `.env.example` 갱신, README에 단일/HA 기동·전환 방법 추가
