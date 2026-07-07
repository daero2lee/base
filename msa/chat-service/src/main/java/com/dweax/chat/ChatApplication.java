package com.dweax.chat;

import com.dweax.common.exception.GlobalExceptionHandler;
import com.dweax.common.web.HeaderAuthConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;

/**
 * Chat service: STOMP/WebSocket messaging with Redis pub/sub fan-out, MongoDB as the single store
 * for rooms and messages, and a RabbitMQ notification published on each message.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import({GlobalExceptionHandler.class, HeaderAuthConfig.class})
public class ChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
    }
}
