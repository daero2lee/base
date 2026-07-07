package com.dweax.auth.jwt;

import com.dweax.common.security.Role;
import com.dweax.common.security.jwt.JwtClaimNames;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Issues signed JWT access/refresh tokens (HMAC-SHA256, jjwt 0.12.x). Access tokens carry the
 * user id (subject), email and role; refresh tokens carry only the subject. A {@code type} claim
 * distinguishes the two. Validation/parsing is provided separately by
 * {@link com.dweax.common.security.jwt.JwtParser}.
 */
@Component
public class JwtProvider {

    private final SecretKey key;
    private final JwtProperties properties;

    public JwtProvider(JwtProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.properties = properties;
    }

    /** Issues a signed access token for the given user. */
    public String createAccessToken(Long userId, String email, Role role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(JwtClaimNames.EMAIL, email)
                .claim(JwtClaimNames.ROLE, role.name())
                .claim(JwtClaimNames.TYPE, JwtClaimNames.TYPE_ACCESS)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.accessTokenTtl())))
                .signWith(key)
                .compact();
    }

    /** Issues a signed refresh token for the given user. */
    public String createRefreshToken(Long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(JwtClaimNames.TYPE, JwtClaimNames.TYPE_REFRESH)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.refreshTokenTtl())))
                .signWith(key)
                .compact();
    }

    public Duration accessTokenTtl() {
        return properties.accessTokenTtl();
    }

    public Duration refreshTokenTtl() {
        return properties.refreshTokenTtl();
    }
}
