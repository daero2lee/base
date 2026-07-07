package com.dweax.platform.auth.jwt;

import com.dweax.platform.user.domain.Role;

/**
 * Authenticated principal extracted from a validated access token and stored in the
 * security context.
 */
public record AuthUser(Long id, String email, Role role) {
}
