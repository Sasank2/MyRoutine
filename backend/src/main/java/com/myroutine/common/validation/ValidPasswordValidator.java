package com.myroutine.common.validation;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidPasswordValidator implements ConstraintValidator<ValidPassword, String> {
    public static final int MIN_LENGTH = 12;
    public static final int MAX_LENGTH = 72;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            // @NotBlank owns the missing-value message.
            return true;
        }
        return hasValidLength(value);
    }

    public static boolean hasValidLength(String value) {
        int characters = value.codePointCount(0, value.length());
        int bytes = value.getBytes(StandardCharsets.UTF_8).length;
        return characters >= MIN_LENGTH && characters <= MAX_LENGTH
                && bytes >= MIN_LENGTH && bytes <= MAX_LENGTH;
    }
}