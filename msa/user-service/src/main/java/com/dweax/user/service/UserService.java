package com.dweax.user.service;

import com.dweax.common.event.NotificationEvent;
import com.dweax.common.event.NotificationType;
import com.dweax.common.event.UserActivityEvent;
import com.dweax.common.event.UserSignupEvent;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.user.domain.User;
import com.dweax.user.dto.UserResponse;
import com.dweax.user.dto.UserUpdateRequest;
import com.dweax.user.messaging.NotificationPublisher;
import com.dweax.user.messaging.UserActivityProducer;
import com.dweax.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Application service for the user store. Users are created through the {@code user-signup} event
 * (auth-service owns identity), while reads and updates are served by the REST API. Every mutation
 * emits a {@code user-activity} event for search indexing.
 */
@Service
@Transactional(readOnly = true)
public class UserService {

    private static final String ACTION_CREATED = "CREATED";
    private static final String ACTION_UPDATED = "UPDATED";

    private final UserRepository userRepository;
    private final NotificationPublisher notificationPublisher;
    private final UserActivityProducer userActivityProducer;

    public UserService(UserRepository userRepository,
                       NotificationPublisher notificationPublisher,
                       UserActivityProducer userActivityProducer) {
        this.userRepository = userRepository;
        this.notificationPublisher = notificationPublisher;
        this.userActivityProducer = userActivityProducer;
    }

    /**
     * Synchronises the user store from a {@code user-signup} event: creates the user on first sight
     * (emitting a welcome notification) or refreshes the nickname on subsequent logins, keyed by the
     * id auth-service assigned.
     */
    @Transactional
    public void upsertFromSignup(UserSignupEvent event) {
        userRepository.findById(event.userId())
                .ifPresentOrElse(
                        existing -> {
                            existing.update(event.nickname(), null);
                            publishActivity(existing, ACTION_UPDATED);
                        },
                        () -> registerNewUser(event));
    }

    private void registerNewUser(UserSignupEvent event) {
        User user = userRepository.save(new User(
                event.userId(), event.email(), event.nickname(), event.provider(), event.role()));
        notificationPublisher.publish(new NotificationEvent(
                user.getId(), NotificationType.USER_SIGNUP, "Welcome, " + user.getNickname()));
        publishActivity(user, ACTION_CREATED);
    }

    /**
     * Returns a single user.
     *
     * @throws BusinessException {@code USER_NOT_FOUND} if no user has the given id
     */
    public UserResponse get(Long id) {
        return UserResponse.from(findOrThrow(id));
    }

    /** Returns a page of users. */
    public Page<UserResponse> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    /**
     * Updates mutable fields of a user.
     *
     * @throws BusinessException {@code USER_NOT_FOUND} if no user has the given id
     */
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findOrThrow(id);
        user.update(request.nickname(), request.role());
        publishActivity(user, ACTION_UPDATED);
        return UserResponse.from(user);
    }

    /**
     * Deletes a user.
     *
     * @throws BusinessException {@code USER_NOT_FOUND} if no user has the given id
     */
    @Transactional
    public void delete(Long id) {
        userRepository.delete(findOrThrow(id));
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void publishActivity(User user, String action) {
        userActivityProducer.publish(new UserActivityEvent(
                user.getId(), user.getEmail(), user.getNickname(), action, Instant.now()));
    }
}
