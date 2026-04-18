package io.javloom.commons.validation.validator;

import io.javloom.commons.validation.annotation.ValidEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validates that a {@link String} value matches a constant in the target enum class.
 * Builds an allowed-values set on initialization for O(1) lookup.
 *
 * @see ValidEnum
 */
public class ValidEnumValidator implements ConstraintValidator<ValidEnum, String> {

    /** Pre-computed set of accepted enum constant names. */
    private Set<String> validValues;

    /** Whether comparison is case-insensitive. */
    private boolean ignoreCase;

    /**
     * Builds the allowed-values set from the annotation's enum class.
     *
     * @param annotation the {@link ValidEnum} annotation metadata
     */
    @Override
    public void initialize(final ValidEnum annotation) {
        this.ignoreCase = annotation.ignoreCase();
        this.validValues = Arrays.stream(annotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .map(ignoreCase ? String::toUpperCase : v -> v)
                .collect(Collectors.toSet());
    }

    /**
     * Returns {@code true} if {@code value} is {@code null} or matches an allowed constant.
     * Replaces the default message with the explicit list of valid values on failure.
     *
     * @param value   value to validate
     * @param context constraint validator context
     * @return {@code true} if valid
     */
    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        String candidate = ignoreCase ? value.toUpperCase() : value;
        boolean valid = validValues.contains(candidate);

        if (!valid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "must be one of: " + String.join(", ", validValues)
            ).addConstraintViolation();
        }

        return valid;
    }
}