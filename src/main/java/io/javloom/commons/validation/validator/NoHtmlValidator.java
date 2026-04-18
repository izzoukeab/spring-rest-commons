package io.javloom.commons.validation.validator;

import io.javloom.commons.validation.annotation.NoHtml;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Rejects strings containing HTML tags or HTML entities using a single regex pass.
 *
 * @see NoHtml
 */
public class NoHtmlValidator implements ConstraintValidator<NoHtml, String> {

    /** Matches HTML tags ({@code <...>}) and named/numeric HTML entities. */
    private static final Pattern HTML_PATTERN = Pattern.compile(
            "<[^>]+>|&[a-zA-Z]{2,6};|&#?\\w+;",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Returns {@code true} if {@code value} is {@code null} or contains no HTML markup.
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

        return !HTML_PATTERN.matcher(value).find();
    }
}