package com.dweax.auth.config;

import com.dweax.common.event.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Declares the {@code user-signup} topic auth-service publishes to. */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic userSignupTopic() {
        return TopicBuilder.name(Topics.USER_SIGNUP)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
