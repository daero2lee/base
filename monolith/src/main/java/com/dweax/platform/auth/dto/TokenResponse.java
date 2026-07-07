package com.dweax.platform.auth.dto;

/**
 * Issued token pair.
 *
 * @param accessToken   short-lived access token
 * @param refreshToken  long-lived refresh token
 * @param tokenType     authorization scheme (always {@code Bearer})
 * @param expiresIn     access token lifetime in seconds
 */
public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {

    public static TokenResponse bearer(String accessToken, String refreshToken, long expiresInSeconds) {
        return new TokenResponse(accessToken, refreshToken, "Bearer", expiresInSeconds);
    }
}
