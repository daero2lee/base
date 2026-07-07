package com.dweax.auth.messaging;

import com.dweax.common.event.Topics;
import com.dweax.common.event.UserSignupEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes {@link UserSignupEvent}s to the Kafka {@code user-signup} topic so user-service can
 * synchronise its own user store without a synchronous call back into auth-service.
 */
@Component
public class UserSignupProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public UserSignupProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(UserSignupEvent event) {
        kafkaTemplate.send(Topics.USER_SIGNUP, String.valueOf(event.userId()), event);
    }
}
