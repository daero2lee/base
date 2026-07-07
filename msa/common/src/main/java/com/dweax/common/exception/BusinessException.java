package com.dweax.common.exception;

/**
 * Application-level exception carrying an {@link ErrorCode}. Thrown by domain services and by
 * shared components (e.g. JWT parsing) and translated to a uniform error response.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
