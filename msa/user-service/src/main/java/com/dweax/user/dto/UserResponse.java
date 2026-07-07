package com.dweax.user.dto;

import com.dweax.common.security.Provider;
import com.dweax.common.security.Role;
import com.dweax.user.domain.User;

import java.time.Instant;

/** API view of a {@link User}. */
public record UserResponse(
        Long id,
        String email,
        String nickname,
        Provider provider,
        Role role,
        Instant createdAt,
        Instant updatedAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getProvider(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
