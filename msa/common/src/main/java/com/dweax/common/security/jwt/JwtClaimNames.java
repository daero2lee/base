package com.dweax.common.security.jwt;

/** Custom JWT claim names and token-type values shared by the issuer (auth) and verifiers. */
public final class JwtClaimNames {

    public static final String EMAIL = "email";
    public static final String ROLE = "role";
    public static final String TYPE = "type";

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private JwtClaimNames() {
    }
}
