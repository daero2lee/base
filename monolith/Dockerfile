# syntax=docker/dockerfile:1

# ── Build stage: compile and package the Spring Boot jar ──
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# Warm the Gradle wrapper and dependency cache before copying sources for better layer reuse.
COPY gradle gradle
COPY gradlew settings.gradle build.gradle ./
RUN ./gradlew --no-daemon dependencies > /dev/null 2>&1 || true

COPY src src
# Tests require the live infra (unavailable during image build); they run via ./gradlew build in CI.
RUN ./gradlew --no-daemon clean bootJar -x test

# ── Runtime stage: JRE-only image running the packaged jar ──
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# curl is used by the compose healthcheck against /actuator/health.
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
