package io.javloom.commons.validation.annotation;

import io.javloom.commons.validation.validator.ValidEnumValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a string value matches a constant in the given enum class.
 * Comparison is case-insensitive by default; see {@link #ignoreCase()}.
 *
 * @see ValidEnumValidator
 */
@Documented
@Constraint(validatedBy = ValidEnumValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEnum {

    /** Enum class to validate against. */
    Class<? extends Enum<?>> enumClass();

    /** Whether to ignore case when matching. Defaults to true. */
    boolean ignoreCase() default true;

    /** Violation message returned when the value is not a valid enum constant. */
    String message() default "must be a valid enum value";

    /** Validation groups this constraint belongs to. */
    Class<?>[] groups() default {};

    /** Payload for constraint metadata. */
    Class<? extends Payload>[] payload() default {};

}
