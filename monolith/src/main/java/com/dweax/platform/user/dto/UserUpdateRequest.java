package com.dweax.platform.user.dto;

import com.dweax.platform.user.domain.Role;

/** Payload for updating mutable user fields; null fields are left unchanged. */
public record UserUpdateRequest(String nickname, Role role) {
}
