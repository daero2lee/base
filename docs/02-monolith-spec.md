# 02. 모놀리틱 프로젝트 명세 (`monolith/`)

단일 Spring Boot 앱에 전체 기술 스택을 통합한 베이스 코드.
패키지-바이-도메인(package-by-domain) 구조로, 이후 실제 플랫폼 개발 시 도메인만 갈아끼울 수 있게 한다.

## 프로젝트 설정

- Java 21, Spring Boot 3.5.x 최신 패치, Gradle Groovy DSL (`./gradlew` wrapper 포함)
- 루트 패키지: `com.dweax.platform`
- 서버 포트: 8080
- 프로파일: `local`(bootRun, localhost 미들웨어), `docker`(컨테이너, 서비스명 접속) — `application.yml` + `application-local.yml` + `application-docker.yml`
- 미들웨어 접속 정보는 전부 환경변수로 오버라이드 가능해야 함 (인프라를 단일↔HA로 전환할 때 코드 수정 없이 environment 값만 교체)
- Redis는 접속 방식이 달라지므로 `REDIS_MODE=standalone|sentinel` 환경변수로 분기하는 `RedisConfig` 작성 (sentinel일 때 `REDIS_SENTINEL_MASTER`, `REDIS_SENTINEL_NODES` 사용)

## 의존성

`spring-boot-starter-web`, `data-jpa`, `data-mongodb`, `data-redis`, `security`,
`oauth2-client`, `websocket`, `validation`, `amqp`(RabbitMQ), `spring-kafka`,
`opensearch-java` 클라이언트(또는 spring-data-opensearch — 3.5 호환 버전 확인 후 선택),
`jjwt` 0.12.x, PostgreSQL driver, lombok, `spring-boot-docker-compose`(optional, local 편의).

## 패키지 구조

```
com.dweax.platform
├── common/          # 전역 설정·예외·응답 포맷
│   ├── config/      # SecurityConfig, RedisConfig, KafkaConfig, RabbitConfig, OpenSearchConfig, WebSocketConfig
│   ├── exception/   # GlobalExceptionHandler, ErrorCode, BusinessException
│   └── response/    # ApiResponse<T> 공통 래퍼
├── auth/            # OAuth2 + JWT
├── user/            # JPA CRUD 레퍼런스
├── chat/            # WebSocket 채팅
├── notification/    # RabbitMQ
└── search/          # Kafka → OpenSearch
```

## 도메인별 요구사항

### auth — OAuth2 + JWT
- OAuth2 로그인: Google, GitHub (client-id/secret은 환경변수, `.env.example`에 키만)
- 로그인 성공 핸들러에서 JWT **access(30분) + refresh(14일)** 발급, refresh는 Redis에 `refresh:{userId}`로 저장
- `POST /api/auth/refresh` (재발급), `POST /api/auth/logout` (Redis refresh 삭제)
- JWT 인증 필터: `Authorization: Bearer` 검증 → SecurityContext 설정
- SecurityConfig: `/api/auth/**`, `/oauth2/**`, actuator health는 permitAll, 나머지 인증 필요. 세션 STATELESS

### user — JPA / PostgreSQL
- `User` 엔티티: id, email(unique), nickname, provider(GOOGLE/GITHUB), role(USER/ADMIN), BaseTimeEntity(생성/수정일시, Auditing)
- OAuth2 로그인 시 upsert. CRUD REST API (`/api/users`) — 페이징 조회 포함
- 사용자 생성/수정 시 Kafka로 `user-activity` 이벤트 발행 (search 도메인이 소비)

### chat — WebSocket + Redis + MongoDB
- STOMP endpoint `/ws` (SockJS fallback), app prefix `/app`, broker prefix `/topic`
- CONNECT 시 JWT 검증하는 `ChannelInterceptor`
- 메시지 흐름: `/app/chat/{roomId}` 수신 → MongoDB `chat_messages` 컬렉션 저장 → Redis pub/sub 발행 → 구독 리스너가 `/topic/chat/{roomId}`로 브로드캐스트 (다중 인스턴스 대비 구조)
- REST: 채팅방 생성/목록(`/api/chat/rooms`, PostgreSQL), 방별 메시지 히스토리 페이징(`/api/chat/rooms/{id}/messages`, MongoDB)
- 정적 테스트 페이지 1장 (`/static/chat.html`) — 수동 확인용

### notification — RabbitMQ
- exchange `platform.notification` (topic), queue `notification.queue`, DLQ 포함 선언
- 채팅 메시지 저장·회원 가입 시 이벤트 발행 → consumer가 `Notification` 엔티티(PostgreSQL) 저장
- REST: 내 알림 목록 `/api/notifications`

### search — Kafka + OpenSearch
- `user-activity` 토픽 consumer → OpenSearch `user-activity` 인덱스에 색인
- REST: `/api/search/activities?q=` — match 쿼리 검색
- 인덱스 매핑은 기동 시 없으면 생성

## docker-compose (`monolith/docker-compose.yml`)

- 루트 `docker-compose.infra.yml`을 `include`로 재사용
- 앱 서비스: multi-stage Dockerfile(gradle build → JRE 21 runtime) 빌드, `docker` 프로파일, 인프라 healthy 이후 기동

## 완료 기준

1. `./gradlew build` 통과 (컨텍스트 로드 테스트 + 도메인별 최소 단위 테스트)
2. 인프라 기동 후 `./gradlew bootRun -Dspring.profiles.active=local` 정상 기동
3. `docker compose up -d --build` 로 전체 기동, `/actuator/health` UP
4. 스모크: chat.html 두 브라우저 간 메시지 송수신, 메시지가 MongoDB에 저장, 알림 레코드 생성, user 생성 → OpenSearch 검색 API에서 조회됨
