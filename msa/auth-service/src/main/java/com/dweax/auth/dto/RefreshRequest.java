package com.dweax.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Request body for the token refresh endpoint. */
public record RefreshRequest(@NotBlank String refreshToken) {
}
