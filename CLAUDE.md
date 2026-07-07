# CLAUDE.md — Platform Base Code

이 저장소는 플랫폼 개발용 베이스 코드다. `docs/`의 명세가 요구사항의 단일 출처(source of truth)이며,
명세와 충돌하는 판단이 필요하면 임의로 결정하지 말고 사용자에게 확인한다.

## 저장소 구성

- `docker-compose.infra.yml` — 공용 인프라 단일 구성 (루트)
- `docker-compose.infra-ha.yml` — 공용 인프라 이중화 구성 (동시 기동 금지, 볼륨 이름 분리)
- `monolith/` — 단일 Spring Boot 앱 (독립 Gradle 프로젝트)
- `msa/` — Gradle 멀티모듈 프로젝트 (gateway, auth, user, chat, notification, search, common)
- `docs/` — 상세 명세, `prompts/` — 단계별 작업 지시서

## 기술 결정 (변경 금지)

- Java 21, Spring Boot 3.5.x 최신 패치, Gradle **Groovy DSL**
- MSA의 gateway는 Spring Cloud Gateway — Spring Cloud **2025.0.x** 릴리즈 트레인 사용
- 서비스 디스커버리 없음: MSA 서비스 간 주소는 docker network 서비스명 + 환경변수로 주입
- 인프라 컨테이너 버전: PostgreSQL 16, MongoDB 8, Redis 7, RabbitMQ 4 (management), Kafka는 apache/kafka KRaft 모드, OpenSearch 2.x + Dashboards

## 빌드 / 검증 명령

```bash
# 인프라 기동 (루트) — 단일 / 이중화 중 하나만
docker compose -f docker-compose.infra.yml up -d
docker compose -f docker-compose.infra-ha.yml up -d

# 모놀리틱
cd monolith && ./gradlew build && ./gradlew bootRun

# MSA (전체 모듈)
cd msa && ./gradlew build
docker compose up -d --build   # msa/ 안에서
```

- 코드 변경 후에는 반드시 `./gradlew build`(컴파일 + 테스트)가 통과해야 한다.
- docker-compose 변경 후에는 `docker compose config -q`로 문법 검증하고, 기동 후 healthcheck가 전부 healthy인지 확인한다.

## 코드 규칙

- 패키지 루트: `com.dweax.platform` (모놀리틱), `com.dweax.<service>` (MSA 각 서비스)
- 시크릿(OAuth2 client-id/secret, JWT secret, DB 비밀번호)은 **절대 하드코딩 금지** — 환경변수 또는 `.env` 참조. `.env.example`로 키 목록만 커밋한다.
- 디버그용 print/System.out 금지, `TODO`/`FIXME` 커밋 금지, 미사용 import/변수/함수 금지
- 예외는 삼키지 않는다 — 전역 `@RestControllerAdvice`에서 로깅 후 일관된 에러 응답으로 변환
- public API(컨트롤러, 서비스 인터페이스)에는 Javadoc 작성
- 베이스 코드 목적이므로 과도한 비즈니스 로직 없이, 각 기술 스택의 **동작하는 최소 레퍼런스 구현**을 지향한다
