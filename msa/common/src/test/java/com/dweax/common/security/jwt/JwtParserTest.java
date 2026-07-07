package com.dweax.common.security.jwt;

import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.security.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link JwtParser} verification and claim extraction (no Spring context). */
class JwtParserTest {

    private static final String SECRET = "unit-test-jwt-secret-key-0123456789abcdef";

    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    private final JwtParser parser = new JwtParser(SECRET);

    private String accessToken(long userId, String email, Role role) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(JwtClaimNames.EMAIL, email)
                .claim(JwtClaimNames.ROLE, role.name())
                .claim(JwtClaimNames.TYPE, JwtClaimNames.TYPE_ACCESS)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(key)
                .compact();
    }

    @Test
    void parse_extractsIdentityClaims_fromAccessToken() {
        Claims claims = parser.parse(accessToken(42L, "a@dweax.com", Role.ADMIN));

        assertThat(parser.isAccessToken(claims)).isTrue();
        AuthPrincipal principal = parser.toPrincipal(claims);
        assertThat(principal.id()).isEqualTo(42L);
        assertThat(principal.email()).isEqualTo("a@dweax.com");
        assertThat(principal.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void parse_throws_onTamperedToken() {
        String token = accessToken(1L, "a@dweax.com", Role.USER);
        String tampered = token.substring(0, token.length() - 2) + "xy";

        assertThatThrownBy(() -> parser.parse(tampered))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_TOKEN);
    }

    @Test
    void parse_throws_onTokenSignedWithDifferentSecret() {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "a-totally-different-secret-key-0123456789".getBytes(StandardCharsets.UTF_8));
        String foreign = Jwts.builder().subject("1").signWith(otherKey).compact();

        assertThatThrownBy(() -> parser.parse(foreign))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_TOKEN);
    }
}
