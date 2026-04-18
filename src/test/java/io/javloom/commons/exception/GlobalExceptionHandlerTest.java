package io.javloom.commons.exception;

import io.javloom.commons.response.ApiError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setup() {
        handler = new GlobalExceptionHandler();
    }

    @Test
        // Verifies that ApiException status and domain error details are propagated as-is.
    void should_return_correct_status_for_api_exception() {
        ApiException ex = ApiException.notFound("User", 42L);
        ResponseEntity<ApiError> response = handler.handleApiException(ex);

        assertNotNull(response);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        assertNotNull(response.getBody());
        assertThat(response.getBody()).isInstanceOf(ApiError.class);
        assertThat(response.getBody().getExceptionName()).isEqualTo(ExceptionName.ResourceNotFoundException);
        assertThat(response.getBody().getMessage()).isEqualTo("User not found with identifier: 42");
    }

    @Test
        // Verifies that validation exceptions are translated into 400 with field-level errors.
    void should_return_400_for_validation_exception() throws Exception {
        MethodArgumentNotValidException ex = buildValidationException("email", "must not be blank");
        ResponseEntity<ApiError> response = handler.handleValidation(ex);

        assertNotNull(response);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        assertNotNull(response.getBody());
        assertThat(response.getBody()).isInstanceOf(ApiError.class);
        assertThat(response.getBody().getFieldErrors()).hasSize(1);
        assertThat(response.getBody().getFieldErrors().getFirst().getField()).isEqualTo("email");
        assertThat(response.getBody().getFieldErrors().getFirst().getMessage()).isEqualTo("must not be blank");
    }

    @Test
        // Verifies that unexpected exceptions are normalized to a generic 500 response.
    void should_return_500_for_generic_exception() {
        ResponseEntity<ApiError> response = handler.handleGeneric(new RuntimeException("boom"));

        assertNotNull(response);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

        assertNotNull(response.getBody());
        assertThat(response.getBody()).isInstanceOf(ApiError.class);
        assertThat(response.getBody().getExceptionName()).isEqualTo(ExceptionName.InternalServerErrorException);
    }

    /**
     * Helper method to build a MethodArgumentNotValidException with a single field error for testing.
     *
     * @param field   the name of the field that failed validation
     * @param message the validation error message for the field
     * @return a MethodArgumentNotValidException containing the specified field error
     */
    private MethodArgumentNotValidException buildValidationException(String field, String message) throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", field, message));
        return new MethodArgumentNotValidException(null, bindingResult);
    }
}