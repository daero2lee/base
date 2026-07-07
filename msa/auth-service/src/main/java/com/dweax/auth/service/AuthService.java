package com.dweax.auth.service;

import com.dweax.auth.account.UserAccount;
import com.dweax.auth.dto.TokenResponse;
import com.dweax.auth.jwt.JwtProvider;
import com.dweax.auth.token.RefreshTokenStore;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.security.jwt.JwtParser;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;

/** Handles refresh-token rotation and logout for the auth domain. */
@Service
public class AuthService {

    private final JwtProvider jwtProvider;
    private final JwtParser jwtParser;
    private final RefreshTokenStore refreshTokenStore;
    private final UserAccountService userAccountService;

    public AuthService(JwtProvider jwtProvider,
                       JwtParser jwtParser,
                       RefreshTokenStore refreshTokenStore,
                       UserAccountService userAccountService) {
        this.jwtProvider = jwtProvider;
        this.jwtParser = jwtParser;
        this.refreshTokenStore = refreshTokenStore;
        this.userAccountService = userAccountService;
    }

    /**
     * Validates a refresh token against the one stored in Redis and, on success, rotates it: a new
     * access/refresh pair is issued and the stored refresh token is replaced.
     *
     * @throws BusinessException {@code INVALID_TOKEN} if malformed/expired or not a refresh token,
     *                           {@code REFRESH_TOKEN_MISMATCH} if it does not match the stored token,
     *                           {@code USER_NOT_FOUND} if the subject no longer exists
     */
    public TokenResponse refresh(String refreshToken) {
        Claims claims = jwtParser.parse(refreshToken);
        if (!jwtParser.isRefreshToken(claims)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, "Not a refresh token");
        }
        Long userId = jwtParser.getUserId(claims);
        if (!refreshTokenStore.matches(userId, refreshToken)) {
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_MISMATCH);
        }
        UserAccount account = userAccountService.getById(userId);

        String newAccess = jwtProvider.createAccessToken(account.getId(), account.getEmail(), account.getRole());
        String newRefresh = jwtProvider.createRefreshToken(account.getId());
        refreshTokenStore.save(account.getId(), newRefresh, jwtProvider.refreshTokenTtl());
        return TokenResponse.bearer(newAccess, newRefresh, jwtProvider.accessTokenTtl().toSeconds());
    }

    /** Revokes the user's refresh token so it can no longer be used to obtain access tokens. */
    public void logout(Long userId) {
        refreshTokenStore.delete(userId);
    }
}
