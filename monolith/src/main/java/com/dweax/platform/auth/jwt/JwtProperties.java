package com.dweax.platform.auth.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT settings bound from {@code app.jwt.*}.
 *
 * @param secret          HMAC-SHA signing secret (>= 32 bytes); supplied via environment
 * @param accessTokenTtl  access token lifetime (default 30 minutes)
 * @param refreshTokenTtl refresh token lifetime (default 14 days)
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration accessTokenTtl, Duration refreshTokenTtl) {
}
