package com.dweax.common.event;

/**
 * Event published to RabbitMQ when something noteworthy happens (user signup, chat message).
 * Consumed by notification-service and persisted as a notification record.
 *
 * @param recipientId user the notification is for
 * @param type        the kind of event
 * @param message     human-readable notification text
 */
public record NotificationEvent(Long recipientId, NotificationType type, String message) {
}
