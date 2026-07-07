# Platform Base Code

플랫폼 개발에 재사용할 Spring Boot 베이스 코드 저장소.
동일한 기술 스택을 **모놀리틱**과 **MSA** 두 가지 아키텍처로 구현한다.

## 기술 스택

| 구분 | 선택 |
|---|---|
| Language / JDK | Java 21 |
| Framework | Spring Boot 3.5.x (최신 패치) |
| Build | Gradle (Groovy DSL) |
| ORM | Spring Data JPA + PostgreSQL |
| 인증 | OAuth2 (소셜 로그인) + JWT (access/refresh) |
| 실시간 | WebSocket (STOMP) 채팅 |
| Cache / PubSub | Redis |
| Message Broker | RabbitMQ (알림), Kafka (이벤트 스트림) |
| 검색 | OpenSearch |
| NoSQL | MongoDB (채팅 메시지 저장) |

## 최종 디렉토리 구조 (작업 완료 후)

```
base/
├── docker-compose.infra.yml      # 공용 인프라 — 단일 구성 (평소 개발용)
├── docker-compose.infra-ha.yml   # 공용 인프라 — 이중화 구성 (PG primary/replica, Mongo RS, Redis Sentinel, RabbitMQ·Kafka 클러스터, OpenSearch 2노드)
├── monolith/                  # 단일 Spring Boot 앱 — 전체 스택 통합
│   ├── docker-compose.yml     # infra include + 앱 컨테이너
│   └── src/...
└── msa/                       # Gradle 멀티모듈 — 도메인별 서비스 분리
    ├── docker-compose.yml     # infra include + 전체 서비스 컨테이너
    ├── common/                # 공유 모듈 (DTO, JWT 유틸, 공통 설정)
    ├── gateway-service/       # Spring Cloud Gateway, JWT 검증 (8080)
    ├── auth-service/          # OAuth2 로그인, JWT 발급 (8081)
    ├── user-service/          # JPA CRUD, PostgreSQL (8082)
    ├── chat-service/          # WebSocket/STOMP + Redis pub/sub + MongoDB (8083)
    ├── notification-service/  # RabbitMQ consumer (8084)
    └── search-service/        # Kafka consumer → OpenSearch 색인/검색 (8085)
```

## 작업 진행 방법 (Opus 세션에 지시)

작업은 3단계로 나뉘어 있고, 각 단계의 프롬프트가 `prompts/`에 준비되어 있다.
**순서대로** 새 Claude Code 세션(또는 이어서)에 프롬프트 파일 내용을 전달하면 된다.

1. `prompts/01-infra-task.md` — 공용 인프라 docker-compose 작성
2. `prompts/02-monolith-task.md` — 모놀리틱 베이스 코드 작성
3. `prompts/03-msa-task.md` — MSA 베이스 코드 작성

각 프롬프트는 상세 명세(`docs/`)를 참조하며, 완료 기준(빌드/기동/스모크 테스트)이 명시되어 있다.

## 상세 명세

- `docs/01-infra-spec.md` — 인프라 docker-compose 명세
- `docs/02-monolith-spec.md` — 모놀리틱 프로젝트 명세
- `docs/03-msa-spec.md` — MSA 프로젝트 명세

## 공용 인프라 실행

인프라는 **단일 구성**과 **이중화(HA) 구성** 두 벌이다. 두 구성은 포트/네트워크(`platform-net`)를
공유하므로 **동시에 띄우지 않는다**. 볼륨 이름은 `ha-*` 로 분리되어 데이터는 섞이지 않는다.

```bash
# 0) 최초 1회: 환경변수 파일 준비 (실값은 커밋되지 않는다)
cp .env.example .env   # 그리고 비밀번호/erlang cookie 값을 채운다

# ── 단일 구성 (평소 개발용) ──
docker compose -f docker-compose.infra.yml up -d
docker compose -f docker-compose.infra.yml ps        # 전 컨테이너 healthy 확인
docker compose -f docker-compose.infra.yml down      # 정지 (볼륨 유지)

# ── 이중화(HA) 구성 (레플리케이션/페일오버 검증용) ──
docker compose -f docker-compose.infra.yml down      # 단일 구성을 먼저 내리고
docker compose -f docker-compose.infra-ha.yml up -d
docker compose -f docker-compose.infra-ha.yml down
```

### 서비스별 접속 정보

| 서비스 | 단일 구성 | HA 구성 |
|---|---|---|
| PostgreSQL | `localhost:5432` | primary `:5432`, replica(read-only) `:5433` |
| MongoDB | `localhost:27017` | `mongodb://mongo-primary:27017,mongo-secondary:27018/chat?replicaSet=rs0` (arbiter `:27019`) |
| Redis | `localhost:6379` (standalone) | Sentinel: master `:6379`, replica `:6380`/`:6381`, sentinel `:26379~26381`, master 이름 `platform-master`, quorum 2 |
| RabbitMQ | AMQP `:5672`, UI `:15672` | 3노드 클러스터, node-1 만 `:5672`/`:15672` 노출, 기본 큐 타입 quorum |
| Kafka | 내부 `kafka:9092`, 호스트 `localhost:9094` | 내부 `kafka-{1,2,3}:9092`, 호스트 `localhost:9094/9095/9096`, RF 3 / min.insync.replicas 2 |
| OpenSearch | `localhost:9200` (single-node) | `localhost:9200`(node-1) + `:9201`(node-2) 2노드 클러스터 |
| Dashboards | `localhost:5601` | `localhost:5601` |

## MSA 실행 (`msa/`)

```bash
cd msa
./gradlew build                # 전 모듈 빌드

# 인프라가 이미 단독 기동 중이면 앱만 올린다 (인프라 재생성 방지):
docker compose --env-file ../.env up -d --build --no-deps \
  auth-service user-service chat-service notification-service search-service gateway-service

# 인프라까지 한 번에 (초기 구동):
docker compose --env-file ../.env up -d --build

docker compose --env-file ../.env down   # 앱 컨테이너만 정리 (인프라 프로젝트는 유지)
```

호스트에 노출되는 서비스는 gateway(`:8080`) 하나다. 채팅 테스트 페이지: `http://localhost:8080/chat.html`

### 앱의 단일 ↔ HA 전환

앱(`monolith`/`msa`)은 접속 정보를 전부 환경변수로 받으므로, compose 의 `environment` 값만 교체하면 된다.
Redis 만 접속 방식이 달라 `REDIS_MODE=standalone|sentinel` 로 선택한다 (단일=standalone, HA=sentinel).
