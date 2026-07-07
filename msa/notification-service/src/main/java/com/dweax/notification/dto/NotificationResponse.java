package com.dweax.notification.dto;

import com.dweax.common.event.NotificationType;
import com.dweax.notification.domain.Notification;

import java.time.Instant;

/** API view of a {@link Notification}. */
public record NotificationResponse(
        Long id,
        Long recipientId,
        NotificationType type,
        String message,
        boolean read,
        Instant createdAt) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getRecipientId(),
                notification.getType(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}
