package com.eddie.research.ai_research.common;

import org.springframework.http.HttpStatus;

/**
 * Closed set of API error codes. Every one carries the HTTP status it maps
 * to, so a thrown {@link ApiException} never has to repeat that decision.
 */
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_CONTENT),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    ALREADY_EXISTS(HttpStatus.CONFLICT),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR),

    // auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED),
    TOKEN_REUSED(HttpStatus.UNAUTHORIZED),

    // documents
    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE),
    QUOTA_EXCEEDED(HttpStatus.CONFLICT),
    UNSUPPORTED_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    CONTENT_MISMATCH(HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    UNREADABLE_PDF(HttpStatus.UNPROCESSABLE_ENTITY),
    NO_TEXT_LAYER(HttpStatus.UNPROCESSABLE_ENTITY),
    DOCUMENT_NOT_READY(HttpStatus.CONFLICT),

    // chat / workspace scoping
    CROSS_WORKSPACE(HttpStatus.CONFLICT),

    // retrieval / prompt assembly
    CONTEXT_TOO_LARGE(HttpStatus.UNPROCESSABLE_CONTENT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
