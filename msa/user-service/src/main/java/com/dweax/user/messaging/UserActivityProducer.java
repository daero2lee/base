package com.dweax.user.messaging;

import com.dweax.common.event.Topics;
import com.dweax.common.event.UserActivityEvent;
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
        kafkaTemplate.send(Topics.USER_ACTIVITY, String.valueOf(event.userId()), event);
    }
}
