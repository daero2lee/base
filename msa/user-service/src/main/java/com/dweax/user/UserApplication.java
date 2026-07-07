package com.dweax.user;

import com.dweax.common.exception.GlobalExceptionHandler;
import com.dweax.common.web.HeaderAuthConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * User service: keeps a JPA user store synchronised from the {@code user-signup} Kafka event,
 * serves a read/update API behind the gateway (trusting the injected identity headers) and emits
 * {@code user-activity} events for search indexing.
 */
@SpringBootApplication
@Import({GlobalExceptionHandler.class, HeaderAuthConfig.class})
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
