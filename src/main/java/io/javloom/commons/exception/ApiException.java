package io.javloom.commons.exception;

import io.javloom.commons.response.ApiError;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Objects;

/**
 * Runtime exception carrying HTTP status and API error details.
 */
@Getter
public class ApiException extends RuntimeException {

    /**
     * HTTP status returned to the client.
     */
    private final HttpStatus status;

    /**
     * Structured error payload associated with this exception.
     */
    private final ApiError error;

    /**
     * Creates an API exception from status and error payload.
     *
     * @param status HTTP status
     * @param error  API error payload
     */
    public ApiException(final HttpStatus status, final ApiError error) {
        super(Objects.requireNonNull(error, "error must not be null").getMessage());
        this.status = status;
        this.error = error;
    }

    /**
     * Creates an API exception with default code equal to status name.
     *
     * @param status        HTTP status
     * @param message       error message
     * @param exceptionName exception name
     * @return new ApiException
     */
    public static ApiException of(final HttpStatus status,
                                  final String message,
                                  final ExceptionName exceptionName) {
        return of(status, message, exceptionName, null);
    }

    /**
     * Creates an API exception with field-level validation errors.
     *
     * @param status        HTTP status
     * @param message       error message
     * @param exceptionName exception name
     * @param fieldErrors   field-level errors
     * @return new ApiException
     */
    public static ApiException of(final HttpStatus status,
                                  final String message,
                                  final ExceptionName exceptionName,
                                  final List<ApiError.FieldError> fieldErrors) {
        return new ApiException(status, ApiError.of(message, exceptionName, fieldErrors));
    }

    /**
     * Creates a not-found exception for a resource id.
     *
     * @param resource resource name
     * @param id       resource identifier
     * @return 404 ApiException
     */
    public static ApiException notFound(final String resource, final Object id) {
        return ApiException.of(
                HttpStatus.NOT_FOUND,
                resource + " not found with identifier: " + id,
                ExceptionName.ResourceNotFoundException);
    }

    /**
     * Creates an unauthorized exception indicating missing or invalid authentication.
     * @return 401 ApiException
     */
    public static ApiException unauthorized() {
        return ApiException.of(
                HttpStatus.UNAUTHORIZED,
                "User doesn't have permission to access this resource",
                ExceptionName.UnauthorizedException);
    }

}
