# 03. MSA 프로젝트 명세 (`msa/`)

모놀리틱과 동일한 기능을 도메인별 서비스로 분리한 Gradle 멀티모듈 프로젝트.
서비스 디스커버리는 도입하지 않는다 — docker network 서비스명 + 환경변수로 주소 주입.

## 프로젝트 설정

- Java 21, Spring Boot 3.5.x, Spring Cloud **2025.0.x** (gateway만 사용), Gradle Groovy DSL 멀티모듈
- 루트 `build.gradle`에서 공통 플러그인/BOM/버전 관리(`subprojects` 블록), 모듈별 `build.gradle`은 의존성만
- 각 서비스 패키지 루트: `com.dweax.<service>` (예: `com.dweax.auth`)
- 프로파일: `local` / `docker` (모놀리틱과 동일 규칙)
- 미들웨어 접속 정보는 전부 환경변수 오버라이드 가능 (단일↔HA 인프라 전환 시 compose environment만 교체)
- Redis 사용 서비스(auth, chat)는 `REDIS_MODE=standalone|sentinel` 분기 지원 — 모놀리틱과 동일한 RedisConfig 패턴, common 모듈에 두지 말고 각 서비스에 배치

## 모듈 구성

| 모듈 | 포트 | 저장소 | 역할 |
|---|---|---|---|
| common | - | - | 공유 라이브러리 (라이브러리 모듈, bootJar 비활성) |
| gateway-service | 8080 | - | Spring Cloud Gateway, JWT 검증, 라우팅 |
| auth-service | 8081 | PostgreSQL(`auth` DB), Redis | OAuth2 로그인, JWT 발급/재발급 |
| user-service | 8082 | PostgreSQL(`user` DB) | 사용자 CRUD, Kafka `user-activity` 발행 |
| chat-service | 8083 | MongoDB, Redis | STOMP 채팅, Redis pub/sub, RabbitMQ 알림 발행 |
| notification-service | 8084 | PostgreSQL(`user` DB 공유 또는 자체 스키마) | RabbitMQ consumer, 알림 조회 API |
| search-service | 8085 | OpenSearch | Kafka consumer 색인, 검색 API |

### common 모듈
- JWT 유틸(발급 제외, 파싱/검증), 공통 `ApiResponse<T>`, 공통 예외/에러코드, Kafka/RabbitMQ 이벤트 DTO
- 서비스 간 중복을 없애는 목적. Spring 의존은 최소화(security 미포함)

### gateway-service
- 라우팅: `/api/auth/**, /oauth2/**, /login/**` → auth, `/api/users/**` → user, `/api/chat/**, /ws/**` → chat(WebSocket 라우팅 포함), `/api/notifications/**` → notification, `/api/search/**` → search
- GlobalFilter로 JWT 검증(공개 경로 제외), 통과 시 `X-User-Id`, `X-User-Role` 헤더 주입 — 하위 서비스는 이 헤더를 신뢰
- 하위 서비스는 gateway 외 직접 접근을 가정하지 않음 (docker에서 gateway만 호스트 포트 노출)

### auth-service
- 모놀리틱 auth 도메인과 동일: OAuth2(Google/GitHub) + JWT 발급, refresh는 Redis
- 로그인한 사용자 정보를 Kafka `user-signup` 이벤트로 발행 → user-service가 소비해 자기 DB에 upsert (서비스 간 동기 호출 대신 이벤트 동기화 레퍼런스)

### user-service / chat-service / notification-service / search-service
- 기능 요구사항은 모놀리틱 명세(docs/02)의 해당 도메인과 동일
- 차이점만: 인증은 게이트웨이가 주입한 `X-User-Id` 헤더 기반 (서비스 내 Security는 헤더 → Principal 변환하는 얇은 필터만)
- chat-service의 채팅방 메타는 MongoDB에 저장 (PostgreSQL 의존 제거)

## docker-compose (`msa/docker-compose.yml`)

- 루트 `docker-compose.infra.yml` `include`
- 6개 서비스 전부 빌드/기동, gateway만 호스트 8080 노출 (나머지는 디버깅용으로 주석 처리된 ports 제공)
- 공통 Dockerfile 템플릿(multi-stage) — 모듈별 빌드 인자로 재사용 가능하면 하나로

## 완료 기준

1. `./gradlew build` 전 모듈 통과
2. `docker compose up -d --build` 후 전 서비스 healthy, gateway `/actuator/health` UP
3. 스모크 (gateway 경유):
   - OAuth2 로그인 → JWT 수신 → `/api/users/me` 조회 (auth→Kafka→user 동기화 확인)
   - chat.html(gateway 경유 `/ws`)로 메시지 송수신, MongoDB 저장 확인
   - 채팅 발생 → notification-service에 알림 레코드 생성
   - user 활동 → search-service 검색 API에서 조회
4. JWT 없이 보호 경로 접근 시 gateway가 401 반환
