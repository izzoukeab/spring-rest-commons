package io.javloom.commons.validation.annotation;

import io.javloom.commons.validation.validator.NullOrNotBlankValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Accepts {@code null} values and rejects blank strings.
 * Validated by {@link NullOrNotBlankValidator}.
 */
@Documented
@Constraint(validatedBy = NullOrNotBlankValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NullOrNotBlank {

    /** Violation message. */
    String message() default "must be null or not blank";

    /** Validation groups. */
    Class<?>[] groups() default {};

    /** Payload metadata. */
    Class<? extends Payload>[] payload() default {};

}
