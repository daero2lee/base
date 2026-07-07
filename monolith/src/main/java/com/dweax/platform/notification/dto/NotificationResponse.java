package com.dweax.platform.notification.dto;

import com.dweax.platform.notification.domain.Notification;
import com.dweax.platform.notification.domain.NotificationType;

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
