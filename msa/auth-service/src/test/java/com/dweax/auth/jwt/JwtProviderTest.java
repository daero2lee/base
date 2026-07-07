package com.dweax.auth.jwt;

import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.security.Role;
import com.dweax.common.security.jwt.JwtParser;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link JwtProvider} issuance, verified by parsing the issued token with the
 * shared {@link JwtParser} (no Spring context).
 */
class JwtProviderTest {

    private static final String SECRET = "unit-test-jwt-secret-key-0123456789abcdef";

    private final JwtProvider provider = new JwtProvider(
            new JwtProperties(SECRET, Duration.ofMinutes(30), Duration.ofDays(14)));
    private final JwtParser parser = new JwtParser(SECRET);

    @Test
    void accessToken_carriesIdentityClaims_andIsReadableByParser() {
        String token = provider.createAccessToken(42L, "a@dweax.com", Role.ADMIN);

        Claims claims = parser.parse(token);
        AuthPrincipal principal = parser.toPrincipal(claims);

        assertThat(parser.isAccessToken(claims)).isTrue();
        assertThat(parser.isRefreshToken(claims)).isFalse();
        assertThat(principal.id()).isEqualTo(42L);
        assertThat(principal.email()).isEqualTo("a@dweax.com");
        assertThat(principal.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void refreshToken_isFlaggedAsRefresh_andCarriesOnlySubject() {
        String token = provider.createRefreshToken(7L);

        Claims claims = parser.parse(token);

        assertThat(parser.isRefreshToken(claims)).isTrue();
        assertThat(parser.isAccessToken(claims)).isFalse();
        assertThat(parser.getUserId(claims)).isEqualTo(7L);
        assertThat(parser.getEmail(claims)).isNull();
    }
}
