package com.dweax.user.messaging;

import com.dweax.common.event.Topics;
import com.dweax.common.event.UserSignupEvent;
import com.dweax.user.service.UserService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consumes {@code user-signup} events from Kafka and upserts the user into the local store. */
@Component
public class UserSignupConsumer {

    private final UserService userService;

    public UserSignupConsumer(UserService userService) {
        this.userService = userService;
    }

    @KafkaListener(topics = Topics.USER_SIGNUP)
    public void onEvent(UserSignupEvent event) {
        userService.upsertFromSignup(event);
    }
}
