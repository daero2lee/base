package com.dweax.auth.oauth;

import com.dweax.auth.account.UserAccount;
import com.dweax.auth.jwt.JwtProvider;
import com.dweax.auth.service.UserAccountService;
import com.dweax.auth.token.RefreshTokenStore;
import com.dweax.common.security.Provider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;

/**
 * On successful OAuth2 login, upserts the account (which also emits the {@code user-signup}
 * event), issues an access/refresh token pair, stores the refresh token in Redis and redirects to
 * the configured frontend URL with the tokens as query parameters.
 */
@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserAccountService userAccountService;
    private final JwtProvider jwtProvider;
    private final RefreshTokenStore refreshTokenStore;
    private final String redirectUri;

    public OAuth2LoginSuccessHandler(UserAccountService userAccountService,
                                     JwtProvider jwtProvider,
                                     RefreshTokenStore refreshTokenStore,
                                     @Value("${app.oauth2.redirect-uri}") String redirectUri) {
        this.userAccountService = userAccountService;
        this.jwtProvider = jwtProvider;
        this.refreshTokenStore = refreshTokenStore;
        this.redirectUri = redirectUri;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        Provider provider = toProvider(token.getAuthorizedClientRegistrationId());
        OAuth2User oAuth2User = token.getPrincipal();

        String email = resolveEmail(provider, oAuth2User.getAttributes());
        String nickname = resolveNickname(oAuth2User.getAttributes());
        UserAccount account = userAccountService.upsertOnLogin(email, nickname, provider);

        String accessToken = jwtProvider.createAccessToken(account.getId(), account.getEmail(), account.getRole());
        String refreshToken = jwtProvider.createRefreshToken(account.getId());
        refreshTokenStore.save(account.getId(), refreshToken, jwtProvider.refreshTokenTtl());

        String target = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build().toUriString();
        getRedirectStrategy().sendRedirect(request, response, target);
    }

    private Provider toProvider(String registrationId) {
        return Provider.valueOf(registrationId.toUpperCase());
    }

    private String resolveEmail(Provider provider, Map<String, Object> attributes) {
        Object email = attributes.get("email");
        if (email != null) {
            return email.toString();
        }
        // GitHub may withhold the email when it is private; derive a stable fallback from the login.
        Object login = attributes.get("login");
        if (provider == Provider.GITHUB && login != null) {
            return login + "@users.noreply.github.com";
        }
        throw new IllegalStateException("OAuth2 provider did not supply an email address");
    }

    private String resolveNickname(Map<String, Object> attributes) {
        Object name = attributes.get("name");
        if (name != null) {
            return name.toString();
        }
        Object login = attributes.get("login");
        return login != null ? login.toString() : "user";
    }
}
