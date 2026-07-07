# syntax=docker/dockerfile:1
# Shared multi-stage build template for every MSA service. The target module is selected with the
# SERVICE build argument (e.g. SERVICE=gateway-service), so a single Dockerfile builds all six
# service images. Run with the msa/ project root as the build context.

# ── Build stage: compile and package the selected module's Spring Boot jar ──
FROM eclipse-temurin:21-jdk AS builder
ARG SERVICE
WORKDIR /workspace

# Copy the whole multi-module project (build outputs are excluded via .dockerignore).
COPY . .

# Tests require the live infra (unavailable during image build); they run via ./gradlew build in CI.
RUN ./gradlew --no-daemon :${SERVICE}:bootJar -x test

# ── Runtime stage: JRE-only image running the packaged jar ──
FROM eclipse-temurin:21-jre AS runtime
ARG SERVICE
WORKDIR /app

# curl is used by the compose healthcheck against /actuator/health.
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /workspace/${SERVICE}/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
