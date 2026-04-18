package io.javloom.commons.response;

import io.javloom.commons.exception.ExceptionName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

/**
 * Represents an API error response containing status, code, message, and optional field errors.
 */
@Getter
@Builder
@AllArgsConstructor
public class ApiError {

    /**
     * Human-readable error message describing the problem.
     */
    private final String message;

    /**
     * Exception name typically matching the exception class name.
     */
    private final ExceptionName exceptionName;

    /**
     * List of field-specific validation errors, if any.
     */
    private final List<FieldError> fieldErrors;

    /**
     * Timestamp of when the error occurred.
     */
    @Builder.Default
    private final Instant timestamp = Instant.now();

    /**
     * Creates an error payload without field-level validation errors.
     *
     * @param message       human-readable error message
     * @param exceptionName exception name
     * @return an ApiError instance
     */
    public static ApiError of(final String message,
                              final ExceptionName exceptionName) {
        return of(message, exceptionName, null);
    }

    /**
     * Creates an error payload with field-level validation errors.
     *
     * @param message       human-readable error message
     * @param exceptionName exception name
     * @param fieldErrors   validation errors by field
     * @return an ApiError instance
     */
    public static ApiError of(final String message,
                              final ExceptionName exceptionName,
                              final List<FieldError> fieldErrors) {
        return ApiError.builder()
                .message(message)
                .exceptionName(exceptionName)
                .fieldErrors(fieldErrors)
                .build();
    }

    /**
     * Represents a field-specific validation error.
     */
    @Getter
    @Setter
    @Builder
    public static class FieldError {

        /**
         * The name of the field that caused the error.
         */
        private final String field;

        /**
         * The error message describing the issue with the field.
         */
        private final String message;

    }
}
