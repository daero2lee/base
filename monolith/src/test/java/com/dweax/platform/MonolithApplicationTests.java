package com.dweax.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies that the full application context (JPA, MongoDB, Redis, RabbitMQ, Kafka,
 * OpenSearch, Security) starts up with the configured beans.
 */
@SpringBootTest
class MonolithApplicationTests {

    @Test
    void contextLoads() {
    }
}
