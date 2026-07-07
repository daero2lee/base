package com.dweax.common.security.jwt;

import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.security.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Verifies and reads HMAC-SHA256 JWTs (jjwt 0.12.x). Token issuance lives in auth-service; every
 * other token consumer (the gateway, the chat STOMP handshake) uses this to validate a token and
 * extract its claims. Constructed from the shared signing secret.
 */
public class JwtParser {

    private final SecretKey key;

    public JwtParser(String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Parses and verifies a token's signature and expiry.
     *
     * @throws BusinessException {@code INVALID_TOKEN} if the token is malformed, tampered or expired
     */
    public Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, "Invalid or expired token");
        }
    }

    /** Returns the user id (subject) carried by validated claims. */
    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    /** Returns the email claim, or {@code null} when absent (e.g. on a refresh token). */
    public String getEmail(Claims claims) {
        return claims.get(JwtClaimNames.EMAIL, String.class);
    }

    /** Returns the role claim, or {@code null} when absent. */
    public String getRole(Claims claims) {
        return claims.get(JwtClaimNames.ROLE, String.class);
    }

    /** True if the claims come from an access (rather than refresh) token. */
    public boolean isAccessToken(Claims claims) {
        return JwtClaimNames.TYPE_ACCESS.equals(claims.get(JwtClaimNames.TYPE, String.class));
    }

    /** True if the claims come from a refresh (rather than access) token. */
    public boolean isRefreshToken(Claims claims) {
        return JwtClaimNames.TYPE_REFRESH.equals(claims.get(JwtClaimNames.TYPE, String.class));
    }

    /** Extracts the authenticated principal from validated access-token claims. */
    public AuthPrincipal toPrincipal(Claims claims) {
        return new AuthPrincipal(getUserId(claims), getEmail(claims), Role.valueOf(getRole(claims)));
    }
}
