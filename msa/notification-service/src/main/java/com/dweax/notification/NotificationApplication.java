package com.dweax.notification;

import com.dweax.common.exception.GlobalExceptionHandler;
import com.dweax.common.web.HeaderAuthConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Notification service: consumes notification events from RabbitMQ, persists them and serves the
 * authenticated user's notifications behind the gateway.
 */
@SpringBootApplication
@Import({GlobalExceptionHandler.class, HeaderAuthConfig.class})
public class NotificationApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }
}
