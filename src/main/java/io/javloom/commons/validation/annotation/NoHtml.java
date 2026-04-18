package io.javloom.commons.validation.annotation;

import io.javloom.commons.validation.validator.NoHtmlValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rejects any string that contains HTML tags — keeps user input clean and XSS-safe.
 *
 * @see NoHtmlValidator
 */
@Documented
@Constraint(validatedBy = NoHtmlValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoHtml {

    /** Violation message when HTML markup is detected. */
    String message() default "must not contain HTML tags";

    /** Validation groups this constraint belongs to. */
    Class<?>[] groups() default {};

    /** Payload for constraint metadata. */
    Class<? extends Payload>[] payload() default {};
}