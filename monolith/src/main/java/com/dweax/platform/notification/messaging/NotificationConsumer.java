package com.dweax.platform.notification.messaging;

import com.dweax.platform.common.config.RabbitConfig;
import com.dweax.platform.notification.dto.NotificationEvent;
import com.dweax.platform.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consumes notification events from RabbitMQ and persists them via {@link NotificationService}. */
@Component
public class NotificationConsumer {

    private final NotificationService notificationService;

    public NotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onEvent(NotificationEvent event) {
        notificationService.save(event);
    }
}
