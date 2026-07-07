package com.dweax.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point for the monolithic platform base application.
 *
 * <p>Bundles the full reference stack (JPA/PostgreSQL, MongoDB, Redis, RabbitMQ, Kafka,
 * OpenSearch, WebSocket, OAuth2 + JWT) in a single Spring Boot application using a
 * package-by-domain layout so individual domains can later be swapped out.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MonolithApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonolithApplication.class, args);
    }
}
