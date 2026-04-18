package io.javloom.commons.validation;

import io.javloom.commons.validation.annotation.NullOrNotBlank;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NullOrNotBlankValidatorTest {

    private static Validator validator;

    @AllArgsConstructor
    static class Request {
        @NullOrNotBlank
        String value;
    }

    @BeforeAll
    static void setup() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    // Verifies that null values are allowed by the constraint.
    void should_pass_when_value_is_null() {
        Set<ConstraintViolation<Request>> violations = validator.validate(new Request(null));
        assertThat(violations).isEmpty();
    }

    @Test
    // Verifies that non-blank values pass validation.
    void should_pass_when_value_is_valid() {
        Set<ConstraintViolation<Request>> violations = validator.validate(new Request("hello"));
        assertThat(violations).isEmpty();
    }

    @Test
    // Verifies that an empty string is rejected with the default message.
    void should_fail_when_value_is_empty() {
        Set<ConstraintViolation<Request>> violations = validator.validate(new Request(""));
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("must be null or not blank");
    }

    @Test
    // Verifies that whitespace-only strings are rejected with the default message.
    void should_fail_when_value_is_blank() {
        Set<ConstraintViolation<Request>> violations = validator.validate(new Request("   "));
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("must be null or not blank");
    }
}