package com.dweax.platform.user.dto;

import com.dweax.platform.user.domain.Provider;
import com.dweax.platform.user.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Payload for creating a user through the CRUD API. */
public record UserCreateRequest(
        @NotBlank @Email String email,
        @NotBlank String nickname,
        @NotNull Provider provider,
        Role role) {
}
