package com.dweax.common.security;

/**
 * Authenticated principal a downstream service reconstructs from the gateway-injected identity
 * headers (see {@link HeaderNames}). Also the principal bound to an authenticated STOMP session.
 *
 * @param id    user id
 * @param email user email
 * @param role  authorization role
 */
public record AuthPrincipal(Long id, String email, Role role) {
}
