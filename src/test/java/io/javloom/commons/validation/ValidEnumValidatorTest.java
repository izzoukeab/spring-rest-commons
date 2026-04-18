package io.javloom.commons.validation;

import io.javloom.commons.validation.annotation.ValidEnum;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidEnumValidatorTest {

    private static Validator validator;

    enum Role { ADMIN, USER, MODERATOR }

    @AllArgsConstructor
    static class Request {
        @ValidEnum(enumClass = Role.class)
        String role;
    }

    @AllArgsConstructor
    static class CaseSensitiveRequest {
        @ValidEnum(enumClass = Role.class, ignoreCase = false)
        String role;
    }

    @BeforeAll
    static void setup() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    // Null is always accepted — constraint targets non-null invalid values only.
    void should_pass_when_value_is_null() {
        assertThat(validator.validate(new Request(null))).isEmpty();
    }

    @Test
    // Exact case match against a valid enum constant passes.
    void should_pass_when_value_matches_enum_exact() {
        assertThat(validator.validate(new Request("ADMIN"))).isEmpty();
    }

    @Test
    // Case-insensitive matching (default) accepts lowercase and mixed-case variants.
    void should_pass_when_value_matches_enum_case_insensitive() {
        assertThat(validator.validate(new Request("admin"))).isEmpty();
        assertThat(validator.validate(new Request("Admin"))).isEmpty();
    }

    @Test
    // A value with no matching enum constant fails with an "must be one of:" message.
    void should_fail_when_value_does_not_match_any_enum() {
        Set<ConstraintViolation<Request>> violations = validator.validate(new Request("SUPERADMIN"));
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .contains("must be one of:");
    }

    @Test
    // With ignoreCase=false, a lowercase value that only matches by case is rejected.
    void should_fail_when_case_sensitive_and_lowercase_provided() {
        Set<ConstraintViolation<CaseSensitiveRequest>> violations =
                validator.validate(new CaseSensitiveRequest("admin"));
        assertThat(violations).hasSize(1);
    }

    @Test
    // With ignoreCase=false, an exact uppercase match still passes.
    void should_pass_when_case_sensitive_and_exact_match() {
        assertThat(validator.validate(new CaseSensitiveRequest("ADMIN"))).isEmpty();
    }
}