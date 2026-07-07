package com.dweax.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Uniform envelope for all REST responses across services.
 *
 * @param success   whether the request succeeded
 * @param data      payload on success (null on error)
 * @param error     error detail on failure (null on success)
 * @param timestamp response creation time
 * @param <T>       payload type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, T data, ErrorBody error, Instant timestamp) {

    /** Error detail carried inside a failed {@link ApiResponse}. */
    public record ErrorBody(String code, String message) {
    }

    /** Builds a success response wrapping the given payload. */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    /** Builds a success response with no payload. */
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, null, Instant.now());
    }

    /** Builds a failure response from an error code and message. */
    public static ApiResponse<Void> error(String code, String message) {
        return new ApiResponse<>(false, null, new ErrorBody(code, message), Instant.now());
    }
}
