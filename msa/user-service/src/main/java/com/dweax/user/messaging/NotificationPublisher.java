package com.dweax.user.messaging;

import com.dweax.common.event.NotificationChannels;
import com.dweax.common.event.NotificationEvent;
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
        rabbitTemplate.convertAndSend(
                NotificationChannels.EXCHANGE, NotificationChannels.routingKey(event.type()), event);
    }
}
