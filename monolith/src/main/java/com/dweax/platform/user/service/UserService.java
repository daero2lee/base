package com.dweax.platform.user.service;

import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.user.domain.Provider;
import com.dweax.platform.user.domain.Role;
import com.dweax.platform.user.domain.User;
import com.dweax.platform.notification.domain.NotificationType;
import com.dweax.platform.notification.dto.NotificationEvent;
import com.dweax.platform.notification.messaging.NotificationPublisher;
import com.dweax.platform.search.dto.UserActivityEvent;
import com.dweax.platform.search.messaging.UserActivityProducer;
import com.dweax.platform.user.dto.UserCreateRequest;
import com.dweax.platform.user.dto.UserResponse;
import com.dweax.platform.user.dto.UserUpdateRequest;
import com.dweax.platform.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Application service for user CRUD operations. */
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
     * Creates a new user.
     *
     * @throws BusinessException if the email is already registered
     */
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        Role role = request.role() != null ? request.role() : Role.USER;
        User user = userRepository.save(
                new User(request.email(), request.nickname(), request.provider(), role));
        publishActivity(user, ACTION_CREATED);
        return UserResponse.from(user);
    }

    /**
     * Creates the user on first OAuth2 login or refreshes the nickname on subsequent logins,
     * keyed by email. Returns the persisted entity.
     */
    @Transactional
    public User upsertOnLogin(String email, String nickname, Provider provider) {
        return userRepository.findByEmail(email)
                .map(existing -> {
                    existing.update(nickname, null);
                    publishActivity(existing, ACTION_UPDATED);
                    return existing;
                })
                .orElseGet(() -> registerNewUser(email, nickname, provider));
    }

    private User registerNewUser(String email, String nickname, Provider provider) {
        User user = userRepository.save(new User(email, nickname, provider, Role.USER));
        notificationPublisher.publish(new NotificationEvent(
                user.getId(), NotificationType.USER_SIGNUP, "Welcome, " + user.getNickname()));
        publishActivity(user, ACTION_CREATED);
        return user;
    }

    /**
     * Returns a single user.
     *
     * @throws BusinessException if no user has the given id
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
     * @throws BusinessException if no user has the given id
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
     * @throws BusinessException if no user has the given id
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
