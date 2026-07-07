package com.dweax.chat.config;

import com.dweax.common.security.AuthPrincipal;

import java.security.Principal;

/**
 * Adapts an {@link AuthPrincipal} to {@link Principal} so it can be bound to a STOMP session as the
 * session user, without pulling Spring Security into the chat service.
 */
public record StompPrincipal(AuthPrincipal user) implements Principal {

    @Override
    public String getName() {
        return String.valueOf(user.id());
    }
}
