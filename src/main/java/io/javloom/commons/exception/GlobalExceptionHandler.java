package io.javloom.commons.exception;

import io.javloom.commons.response.ApiError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Handles REST exceptions and maps them to {@link ApiError} payloads.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles domain exceptions represented by {@link ApiException}.
     *
     * @param ex thrown API exception
     * @return response with the original status and error payload
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApiException(final ApiException ex) {
        log.warn("API exception handled: status={}, exceptionName={}, message={}",
                ex.getStatus(),
                ex.getError().getExceptionName(),
                ex.getError().getMessage());

        return ResponseEntity.status(ex.getStatus()).body(ex.getError());
    }

    /**
     * Handles bean validation failures from {@code @Valid}/{@code @Validated}.
     *
     * @param ex validation exception
     * @return {@code 400 Bad Request} with field-level errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(final MethodArgumentNotValidException ex) {
        log.warn("Validation failed with {} error(s)", ex.getBindingResult().getFieldErrorCount());

        List<ApiError.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::buildFieldError)
                .toList();

        ApiError error = ApiError.of("Validation failed", ExceptionName.ValidationException, fieldErrors);

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handles uncaught exceptions as internal server errors.
     *
     * @param ex unexpected exception
     * @return {@code 500 Internal Server Error} response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(final Exception ex) {
        log.error("Unhandled exception caught by global handler", ex);

        ApiError error = ApiError.of("An unexpected error occurred", ExceptionName.InternalServerErrorException);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Maps Spring validation {@link FieldError} to API field error payload.
     *
     * @param fe source validation field error
     * @return mapped API field error
     */
    private static ApiError.FieldError buildFieldError(FieldError fe) {
        return ApiError.FieldError.builder()
                .field(fe.getField())
                .message(fe.getDefaultMessage())
                .build();
    }
}