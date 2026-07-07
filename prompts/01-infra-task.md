# Task 1 — 공용 인프라 docker-compose 작성

아래 내용을 Opus 세션에 그대로 전달한다.

---

`README.md`와 `CLAUDE.md`를 먼저 읽고, `docs/01-infra-spec.md` 명세대로 공용 인프라를 구축해줘.
인프라는 단일 구성과 이중화(HA) 구성 두 벌이다.

산출물:
1. 루트 `docker-compose.infra.yml` — 단일 구성: PostgreSQL 16, MongoDB 8, Redis 7, RabbitMQ 4(management), Kafka(KRaft 단일 노드), OpenSearch 2.x + Dashboards
2. 루트 `docker-compose.infra-ha.yml` — 이중화 구성: PostgreSQL primary+replica, MongoDB replica set(primary/secondary/arbiter), Redis Sentinel(master+replica 2, sentinel 3), RabbitMQ 3노드 클러스터, Kafka 3브로커 KRaft, OpenSearch 2노드
3. `docker/postgres/init.sql` — `platform`, `auth`, `user` 데이터베이스 생성 (두 구성 공용)
4. 루트 `.env.example` + `.gitignore` (`.env` 제외 포함)

진행 순서:
1. 단일 구성 완성 → 명세의 "단일 구성 완료 기준" 검증
2. 단일 구성을 내린 후 HA 구성 작성 → "이중화 구성 완료 기준" 검증 (복제 확인 + MongoDB/Redis 페일오버 스모크 포함)

작업 규칙:
- 두 구성은 동시에 띄우지 않는다 — HA 쪽 볼륨은 별도 이름을 써서 충돌 방지
- Kafka는 내부/호스트 리스너를 모두 광고해야 함 — 명세의 리스너 절 참고
- 자격증명은 `.env` 주입, 실값 커밋 금지 (RabbitMQ erlang cookie 포함)
- 검증까지 끝나면 구성별로 실행한 스모크/페일오버 테스트 명령과 결과를 요약해서 보고해줘
