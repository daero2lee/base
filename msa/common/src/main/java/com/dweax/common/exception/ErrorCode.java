package com.dweax.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Enumerates business error conditions with their HTTP status and a stable code surfaced to
 * API clients. Shared across services so error codes are consistent platform-wide.
 */
public enum ErrorCode {

    // Common
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON_400", "Invalid input"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_500", "Internal server error"),

    // Auth
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_401", "Authentication required"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_4011", "Invalid or expired token"),
    REFRESH_TOKEN_MISMATCH(HttpStatus.UNAUTHORIZED, "AUTH_4012", "Refresh token does not match"),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_404", "User not found"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "USER_409", "Email already exists"),

    // Chat
    CHAT_ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "CHAT_404", "Chat room not found");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
