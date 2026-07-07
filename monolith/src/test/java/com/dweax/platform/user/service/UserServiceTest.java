package com.dweax.platform.user.service;

import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.user.domain.Provider;
import com.dweax.platform.user.domain.Role;
import com.dweax.platform.user.domain.User;
import com.dweax.platform.user.dto.UserCreateRequest;
import com.dweax.platform.user.dto.UserResponse;
import com.dweax.platform.user.dto.UserUpdateRequest;
import com.dweax.platform.user.repository.UserRepository;
import com.dweax.platform.notification.messaging.NotificationPublisher;
import com.dweax.platform.search.messaging.UserActivityProducer;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Unit tests for {@link UserService} using a mocked repository (no Spring context). */
class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final NotificationPublisher notificationPublisher = mock(NotificationPublisher.class);
    private final UserActivityProducer userActivityProducer = mock(UserActivityProducer.class);
    private final UserService userService =
            new UserService(userRepository, notificationPublisher, userActivityProducer);

    @Test
    void create_defaultsRoleToUser_whenNotProvided() {
        when(userRepository.existsByEmail("a@dweax.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.create(
                new UserCreateRequest("a@dweax.com", "alice", Provider.GOOGLE, null));

        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.email()).isEqualTo("a@dweax.com");
    }

    @Test
    void create_throws_whenEmailExists() {
        when(userRepository.existsByEmail("dup@dweax.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(
                new UserCreateRequest("dup@dweax.com", "dup", Provider.GITHUB, null)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);
    }

    @Test
    void update_changesNickname_andKeepsRoleWhenNull() {
        User existing = new User("b@dweax.com", "bob", Provider.GOOGLE, Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserResponse response = userService.update(1L, new UserUpdateRequest("bobby", null));

        assertThat(response.nickname()).isEqualTo("bobby");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void get_throws_whenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.get(99L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.USER_NOT_FOUND);
    }
}
