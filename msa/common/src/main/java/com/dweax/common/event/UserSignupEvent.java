package com.dweax.common.event;

import com.dweax.common.security.Provider;
import com.dweax.common.security.Role;

import java.time.Instant;

/**
 * Emitted by auth-service on the Kafka {@code user-signup} topic when a user authenticates, so
 * user-service can upsert the user into its own store without a synchronous call.
 *
 * @param userId     the authenticated user's id (assigned by auth-service)
 * @param email      user email
 * @param nickname   user nickname
 * @param provider   OAuth2 provider the user logged in through
 * @param role       authorization role
 * @param occurredAt when the login happened
 */
public record UserSignupEvent(
        Long userId,
        String email,
        String nickname,
        Provider provider,
        Role role,
        Instant occurredAt) {
}
