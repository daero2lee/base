package com.dweax.notification.controller;

import com.dweax.common.response.ApiResponse;
import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.web.CurrentUser;
import com.dweax.notification.dto.NotificationResponse;
import com.dweax.notification.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST API for the authenticated user's notifications. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** Returns a page of the current user's notifications, newest first. */
    @GetMapping
    public ApiResponse<Page<NotificationResponse>> myNotifications(
            @CurrentUser AuthPrincipal principal, Pageable pageable) {
        return ApiResponse.ok(notificationService.list(principal.id(), pageable));
    }
}
