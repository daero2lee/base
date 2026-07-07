# Task 3 — MSA 베이스 코드 작성

전제: Task 1, 2 완료 상태 (모놀리틱 코드를 참조 구현으로 활용 가능). 아래 내용을 Opus 세션에 그대로 전달한다.

---

`README.md`와 `CLAUDE.md`를 먼저 읽고, `docs/03-msa-spec.md` 명세대로 `msa/` 멀티모듈 프로젝트를 구현해줘.
도메인 로직은 `monolith/`의 해당 도메인 구현을 참조하되, 명세에 적힌 MSA 차이점(게이트웨이 JWT 검증, `X-User-Id` 헤더 신뢰, Kafka 기반 사용자 동기화, chat의 MongoDB 단일 저장소)을 반영해줘.

진행 순서 (각 단계마다 `./gradlew build` 통과 확인 후 다음 단계로):
1. 멀티모듈 스캐폴딩 — 루트 build.gradle/settings.gradle, common 모듈(JWT 파싱 유틸, ApiResponse, 이벤트 DTO)
2. auth-service — OAuth2 + JWT 발급 + Redis refresh + `user-signup` Kafka 발행
3. user-service — JPA CRUD + `user-signup` consumer(upsert) + `user-activity` 발행
4. gateway-service — Spring Cloud Gateway 라우팅 + JWT GlobalFilter + 헤더 주입 (WebSocket 라우팅 포함)
5. chat-service — STOMP + Redis pub/sub + MongoDB + RabbitMQ 알림 발행
6. notification-service — RabbitMQ consumer + 조회 API
7. search-service — Kafka consumer + OpenSearch 색인/검색 API
8. 모듈별 Dockerfile(공통 템플릿) + `msa/docker-compose.yml` (루트 infra include, gateway만 호스트 노출)

작업 규칙:
- Spring Cloud는 2025.0.x 릴리즈 트레인 — Boot 3.5.x와의 호환 최신 패치를 확인해서 고정
- 하위 서비스에는 무거운 Security 설정을 두지 말 것 — `X-User-Id`/`X-User-Role` 헤더를 Principal로 변환하는 얇은 필터만
- 시크릿 하드코딩 금지, 서비스 간 주소는 환경변수 주입
- 완료 기준: 명세의 완료 기준 4개 항목(전 모듈 빌드, 전 서비스 healthy, gateway 경유 스모크, 401 확인)을 직접 실행/검증하고 결과 보고
