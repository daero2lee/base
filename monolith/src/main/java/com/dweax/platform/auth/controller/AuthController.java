package com.dweax.platform.auth.controller;

import com.dweax.platform.auth.dto.RefreshRequest;
import com.dweax.platform.auth.dto.TokenResponse;
import com.dweax.platform.auth.jwt.AuthUser;
import com.dweax.platform.auth.service.AuthService;
import com.dweax.platform.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Token lifecycle endpoints. Login itself is performed via the OAuth2 flow
 * ({@code /oauth2/authorization/{provider}}), which issues the initial token pair.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Rotates a valid refresh token into a new access/refresh pair. */
    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.ok(authService.refresh(request.refreshToken()));
    }

    /** Revokes the current user's refresh token. No-op when the caller is not authenticated. */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal AuthUser principal) {
        if (principal != null) {
            authService.logout(principal.id());
        }
        return ApiResponse.ok();
    }
}
