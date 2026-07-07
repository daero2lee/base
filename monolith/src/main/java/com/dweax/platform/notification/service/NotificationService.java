package com.dweax.platform.notification.service;

import com.dweax.platform.notification.domain.Notification;
import com.dweax.platform.notification.dto.NotificationEvent;
import com.dweax.platform.notification.dto.NotificationResponse;
import com.dweax.platform.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Persists incoming notification events and serves a user's notifications. */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /** Persists a notification from a consumed event. */
    @Transactional
    public void save(NotificationEvent event) {
        notificationRepository.save(
                new Notification(event.recipientId(), event.type(), event.message()));
    }

    /** Returns a page of a user's notifications, newest first. */
    @Transactional(readOnly = true)
    public Page<NotificationResponse> list(Long recipientId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId, pageable)
                .map(NotificationResponse::from);
    }
}
