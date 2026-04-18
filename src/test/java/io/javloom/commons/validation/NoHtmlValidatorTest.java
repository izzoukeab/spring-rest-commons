package io.javloom.commons.validation;

import io.javloom.commons.validation.annotation.NoHtml;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NoHtmlValidatorTest {

    private static Validator validator;

    @AllArgsConstructor
    static class Request {
        @NoHtml
        String value;
    }

    @BeforeAll
    static void setup() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    // Null is always accepted — constraint only targets non-null values.
    void should_pass_when_value_is_null() {
        assertThat(validator.validate(new Request(null))).isEmpty();
    }

    @Test
    // Plain text with no markup passes without violations.
    void should_pass_when_value_is_plain_text() {
        assertThat(validator.validate(new Request("Hello world"))).isEmpty();
    }

    @Test
    // A script tag is detected and rejected with the default violation message.
    void should_fail_when_value_contains_script_tag() {
        Set<ConstraintViolation<Request>> violations =
                validator.validate(new Request("<script>alert('xss')</script>"));
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("must not contain HTML tags");
    }

    @Test
    // Inline HTML tags such as <b> are rejected.
    void should_fail_when_value_contains_html_tag() {
        Set<ConstraintViolation<Request>> violations =
                validator.validate(new Request("<b>bold</b>"));
        assertThat(violations).hasSize(1);
    }

    @Test
    // Named HTML entities [e.g. &amp;] are detected and rejected.
    void should_fail_when_value_contains_html_entity() {
        Set<ConstraintViolation<Request>> violations =
                validator.validate(new Request("Hello &amp; world"));
        assertThat(violations).hasSize(1);
    }

    @Test
    // Uppercase tags (e.g. <IMG>) are caught by the case-insensitive pattern.
    void should_fail_when_value_contains_uppercase_tag() {
        Set<ConstraintViolation<Request>> violations =
                validator.validate(new Request("<IMG src='x'>"));
        assertThat(violations).hasSize(1);
    }
}