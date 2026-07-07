package com.dweax.user.dto;

import com.dweax.common.security.Role;

/** Payload for updating mutable user fields; null fields are left unchanged. */
public record UserUpdateRequest(String nickname, Role role) {
}
