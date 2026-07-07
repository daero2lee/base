package com.dweax.common.security;

/**
 * Names of the identity headers the gateway injects after validating a JWT, and which the
 * downstream services trust. Clients must never set these directly — the gateway strips any
 * inbound copies before injecting its own.
 */
public final class HeaderNames {

    public static final String USER_ID = "X-User-Id";
    public static final String USER_EMAIL = "X-User-Email";
    public static final String USER_ROLE = "X-User-Role";

    private HeaderNames() {
    }
}
