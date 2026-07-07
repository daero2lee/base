package com.dweax.platform.notification.messaging;

import com.dweax.platform.common.config.RabbitConfig;
import com.dweax.platform.notification.dto.NotificationEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publishes {@link NotificationEvent}s onto the notification topic exchange. */
@Component
public class NotificationPublisher {

    private final RabbitTemplate rabbitTemplate;

    public NotificationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(NotificationEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey(event), event);
    }

    private String routingKey(NotificationEvent event) {
        return switch (event.type()) {
            case USER_SIGNUP -> "notification.user";
            case CHAT_MESSAGE -> "notification.chat";
        };
    }
}
