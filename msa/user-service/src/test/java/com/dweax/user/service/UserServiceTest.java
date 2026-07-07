package com.dweax.user.service;

import com.dweax.common.event.NotificationEvent;
import com.dweax.common.event.UserActivityEvent;
import com.dweax.common.event.UserSignupEvent;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.security.Provider;
import com.dweax.common.security.Role;
import com.dweax.user.domain.User;
import com.dweax.user.dto.UserResponse;
import com.dweax.user.dto.UserUpdateRequest;
import com.dweax.user.messaging.NotificationPublisher;
import com.dweax.user.messaging.UserActivityProducer;
import com.dweax.user.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for {@link UserService} using mocked collaborators (no Spring context). */
class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final NotificationPublisher notificationPublisher = mock(NotificationPublisher.class);
    private final UserActivityProducer userActivityProducer = mock(UserActivityProducer.class);
    private final UserService userService =
            new UserService(userRepository, notificationPublisher, userActivityProducer);

    private UserSignupEvent signup(long id, String nickname) {
        return new UserSignupEvent(id, "a@dweax.com", nickname, Provider.GOOGLE, Role.USER, Instant.now());
    }

    @Test
    void upsertFromSignup_createsUser_andEmitsWelcomeNotification_whenNew() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.upsertFromSignup(signup(1L, "alice"));

        verify(userRepository, times(1)).save(any(User.class));
        verify(notificationPublisher, times(1)).publish(any(NotificationEvent.class));
        verify(userActivityProducer, times(1)).publish(any(UserActivityEvent.class));
    }

    @Test
    void upsertFromSignup_updatesNickname_andSkipsWelcome_whenExisting() {
        User existing = new User(1L, "a@dweax.com", "alice", Provider.GOOGLE, Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.upsertFromSignup(signup(1L, "alice2"));

        assertThat(existing.getNickname()).isEqualTo("alice2");
        verify(userRepository, never()).save(any(User.class));
        verify(notificationPublisher, never()).publish(any(NotificationEvent.class));
        verify(userActivityProducer, times(1)).publish(any(UserActivityEvent.class));
    }

    @Test
    void update_changesNickname_andKeepsRoleWhenNull() {
        User existing = new User(1L, "b@dweax.com", "bob", Provider.GOOGLE, Role.ADMIN);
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
