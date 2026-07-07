package com.dweax.platform.auth.jwt;

import com.dweax.platform.common.exception.BusinessException;
import com.dweax.platform.common.exception.ErrorCode;
import com.dweax.platform.user.domain.Role;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link JwtProvider} token issuance and validation (no Spring context). */
class JwtProviderTest {

    private static final String SECRET = "unit-test-jwt-secret-key-0123456789abcdef";

    private final JwtProvider jwtProvider = new JwtProvider(
            new JwtProperties(SECRET, Duration.ofMinutes(30), Duration.ofDays(14)));

    @Test
    void accessToken_carriesIdentityClaims() {
        String token = jwtProvider.createAccessToken(42L, "a@dweax.com", Role.ADMIN);

        Claims claims = jwtProvider.parse(token);
        AuthUser authUser = jwtProvider.toAuthUser(claims);

        assertThat(authUser.id()).isEqualTo(42L);
        assertThat(authUser.email()).isEqualTo("a@dweax.com");
        assertThat(authUser.role()).isEqualTo(Role.ADMIN);
        assertThat(jwtProvider.isRefreshToken(claims)).isFalse();
    }

    @Test
    void refreshToken_isFlaggedAsRefresh() {
        String token = jwtProvider.createRefreshToken(7L);

        Claims claims = jwtProvider.parse(token);

        assertThat(jwtProvider.isRefreshToken(claims)).isTrue();
        assertThat(jwtProvider.getUserId(claims)).isEqualTo(7L);
    }

    @Test
    void parse_throws_onTamperedToken() {
        String token = jwtProvider.createAccessToken(1L, "a@dweax.com", Role.USER);
        String tampered = token.substring(0, token.length() - 2) + "xy";

        assertThatThrownBy(() -> jwtProvider.parse(tampered))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_TOKEN);
    }

    @Test
    void parse_throws_onExpiredToken() {
        JwtProvider expiringProvider = new JwtProvider(
                new JwtProperties(SECRET, Duration.ofSeconds(-1), Duration.ofDays(14)));
        String expired = expiringProvider.createAccessToken(1L, "a@dweax.com", Role.USER);

        assertThatThrownBy(() -> jwtProvider.parse(expired))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_TOKEN);
    }
}
