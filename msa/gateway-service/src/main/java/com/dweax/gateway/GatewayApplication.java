package com.dweax.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API gateway: the single host-exposed entry point. Routes to the downstream services, validates
 * the JWT on protected routes and injects the trusted identity headers the services rely on.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
