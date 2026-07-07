package com.dweax.notification.messaging;

import com.dweax.common.event.NotificationChannels;
import com.dweax.common.event.NotificationEvent;
import com.dweax.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consumes notification events from RabbitMQ and persists them via {@link NotificationService}. */
@Component
public class NotificationConsumer {

    private final NotificationService notificationService;

    public NotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = NotificationChannels.QUEUE)
    public void onEvent(NotificationEvent event) {
        notificationService.save(event);
    }
}
