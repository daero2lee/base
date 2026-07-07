package com.dweax.platform.common.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Declares the Kafka topic used for the user-activity event stream. */
@Configuration
public class KafkaConfig {

    public static final String USER_ACTIVITY_TOPIC = "user-activity";

    @Bean
    public NewTopic userActivityTopic() {
        return TopicBuilder.name(USER_ACTIVITY_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
