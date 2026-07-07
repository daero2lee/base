package com.dweax.platform.notification.dto;

import com.dweax.platform.notification.domain.NotificationType;

/**
 * Event published to RabbitMQ when something noteworthy happens (user signup, chat message).
 * Consumed by the notification listener and persisted as a {@code Notification}.
 *
 * @param recipientId user the notification is for
 * @param type        the kind of event
 * @param message     human-readable notification text
 */
public record NotificationEvent(Long recipientId, NotificationType type, String message) {
}
