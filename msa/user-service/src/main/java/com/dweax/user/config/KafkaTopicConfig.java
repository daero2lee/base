package com.dweax.user.config;

import com.dweax.common.event.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Declares the {@code user-activity} topic user-service publishes to. */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic userActivityTopic() {
        return TopicBuilder.name(Topics.USER_ACTIVITY)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
