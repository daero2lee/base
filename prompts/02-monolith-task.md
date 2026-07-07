# Task 2 — 모놀리틱 베이스 코드 작성

전제: Task 1(인프라) 완료 상태. 아래 내용을 Opus 세션에 그대로 전달한다.

---

`README.md`와 `CLAUDE.md`를 먼저 읽고, `docs/02-monolith-spec.md` 명세대로 `monolith/` 프로젝트를 구현해줘.

진행 순서 (각 단계마다 `./gradlew build` 통과 확인 후 다음 단계로):
1. 프로젝트 스캐폴딩 — Gradle wrapper, build.gradle, application.yml(local/docker 프로파일), common 패키지(전역 예외 처리, ApiResponse)
2. user 도메인 — JPA 엔티티/리포지토리/CRUD API (아직 인증 없이 permitAll로 시작)
3. auth 도메인 — OAuth2 로그인 + JWT 발급/재발급/로그아웃, Security 설정 완성 (이 시점에 보호 경로 적용)
4. chat 도메인 — WebSocket/STOMP + Redis pub/sub + MongoDB 저장 + chat.html 테스트 페이지
5. notification 도메인 — RabbitMQ 발행/소비 + 알림 조회 API
6. search 도메인 — Kafka `user-activity` 발행(user 도메인에 연결) + consumer + OpenSearch 색인/검색 API
7. Dockerfile + `monolith/docker-compose.yml` (루트 infra include)

작업 규칙:
- 의존성 버전은 추측하지 말 것 — Spring Boot 3.5.x BOM이 관리하지 않는 것(jjwt, opensearch 클라이언트 등)만 Context7이나 공식 문서로 최신 호환 버전 확인
- 시크릿 하드코딩 금지 (OAuth2 client-id/secret, JWT secret → 환경변수, `.env.example` 갱신)
- OAuth2 실계정 로그인은 수동 확인 영역이므로, 자동 검증은 JWT 발급 로직 단위 테스트 + 나머지 API 스모크로 대체
- 완료 기준: 명세의 완료 기준 4개 항목을 직접 실행/검증하고 결과 보고. 인프라가 안 떠 있으면 `docker compose -f ../docker-compose.infra.yml up -d` 먼저
