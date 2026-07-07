package com.dweax.user.controller;

import com.dweax.common.response.ApiResponse;
import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.web.CurrentUser;
import com.dweax.user.dto.UserResponse;
import com.dweax.user.dto.UserUpdateRequest;
import com.dweax.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read/update REST API for users. Identity comes from the gateway-injected headers
 * ({@code @CurrentUser}); user creation happens through the {@code user-signup} event, not here.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Returns the currently authenticated user. */
    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@CurrentUser AuthPrincipal principal) {
        return ApiResponse.ok(userService.get(principal.id()));
    }

    /** Returns a single user by id. */
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(userService.get(id));
    }

    /** Returns a page of users. */
    @GetMapping
    public ApiResponse<Page<UserResponse>> list(Pageable pageable) {
        return ApiResponse.ok(userService.list(pageable));
    }

    /** Updates mutable fields of a user. */
    @PutMapping("/{id}")
    public ApiResponse<UserResponse> update(@PathVariable Long id,
                                            @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.ok(userService.update(id, request));
    }

    /** Deletes a user. */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.ok();
    }
}
