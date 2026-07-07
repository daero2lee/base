package com.dweax.platform.auth.service;

import com.dweax.platform.auth.dto.TokenResponse;
import com.dweax.platform.auth.jwt.JwtProvider;
import com.dweax.platform.auth.token.RefreshTokenStore;
import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.user.domain.User;
import com.dweax.platform.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

/** Handles refresh-token rotation and logout for the auth domain. */
@Service
public class AuthService {

    private final JwtProvider jwtProvider;
    private final RefreshTokenStore refreshTokenStore;
    private final UserRepository userRepository;

    public AuthService(JwtProvider jwtProvider,
                       RefreshTokenStore refreshTokenStore,
                       UserRepository userRepository) {
        this.jwtProvider = jwtProvider;
        this.refreshTokenStore = refreshTokenStore;
        this.userRepository = userRepository;
    }

    /**
     * Validates a refresh token against the one stored in Redis and, on success, rotates it:
     * a new access/refresh pair is issued and the stored refresh token is replaced.
     *
     * @throws BusinessException {@code INVALID_TOKEN} if malformed/expired or not a refresh token,
     *                           {@code REFRESH_TOKEN_MISMATCH} if it does not match the stored token,
     *                           {@code USER_NOT_FOUND} if the subject no longer exists
     */
    public TokenResponse refresh(String refreshToken) {
        Claims claims = jwtProvider.parse(refreshToken);
        if (!jwtProvider.isRefreshToken(claims)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, "Not a refresh token");
        }
        Long userId = jwtProvider.getUserId(claims);
        if (!refreshTokenStore.matches(userId, refreshToken)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_MISMATCH);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String newAccess = jwtProvider.createAccessToken(user.getId(), user.getEmail(), user.getRole());
        String newRefresh = jwtProvider.createRefreshToken(user.getId());
        refreshTokenStore.save(user.getId(), newRefresh, jwtProvider.refreshTokenTtl());
        return TokenResponse.bearer(newAccess, newRefresh, jwtProvider.accessTokenTtl().toSeconds());
    }

    /** Revokes the user's refresh token so it can no longer be used to obtain access tokens. */
    public void logout(Long userId) {
        refreshTokenStore.delete(userId);
    }
}
