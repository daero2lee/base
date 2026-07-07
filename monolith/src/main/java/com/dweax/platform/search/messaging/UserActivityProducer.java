package com.dweax.platform.search.messaging;

import com.dweax.platform.common.config.KafkaConfig;
import com.dweax.platform.search.dto.UserActivityEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Publishes {@link UserActivityEvent}s to the Kafka {@code user-activity} topic. */
@Component
public class UserActivityProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public UserActivityProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(UserActivityEvent event) {
        kafkaTemplate.send(KafkaConfig.USER_ACTIVITY_TOPIC, String.valueOf(event.userId()), event);
    }
}
