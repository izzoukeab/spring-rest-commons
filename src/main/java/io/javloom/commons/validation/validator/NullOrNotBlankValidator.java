package io.javloom.commons.validation.validator;

import io.javloom.commons.validation.annotation.NullOrNotBlank;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates that a {@link String} is either {@code null} or non-blank.
 *
 * @see NullOrNotBlank
 */
public class NullOrNotBlankValidator implements ConstraintValidator<NullOrNotBlank, String> {

    /**
     * Returns {@code true} if {@code value} is {@code null} or contains at least one non-whitespace character.
     *
     * @param value   string to validate
     * @param context constraint validator context
     * @return {@code true} if valid, {@code false} if blank
     */
    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        return !value.isBlank();
    }

}
