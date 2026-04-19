package com.example.ordermgmt.common.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        String errorCode,
        String message,
        List<FieldError> fieldErrors,
        Instant timestamp,
        String path
) {

    public static ErrorResponse of(String errorCode, String message, String path) {
        return new ErrorResponse(errorCode, message, List.of(), Instant.now(), path);
    }

    public static ErrorResponse of(String errorCode, String message, List<FieldError> fieldErrors, String path) {
        return new ErrorResponse(errorCode, message, fieldErrors, Instant.now(), path);
    }

    public record FieldError(String field, String message) {}
}
