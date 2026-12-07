package com.paisatrack.util;

import com.paisatrack.exception.ValidationException;

/**
 * Common validation utilities for user inputs.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    public static double parsePositiveAmount(String text, String fieldName) {
        requireNonBlank(text, fieldName);
        try {
            double amount = Double.parseDouble(text.trim().replace(",", ""));
            if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
                throw new ValidationException(fieldName + " must be greater than zero.");
            }
            return Math.round(amount * 100.0) / 100.0;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid number.");
        }
    }

    public static double parseNonNegativeAmount(String text, String fieldName) {
        requireNonBlank(text, fieldName);
        try {
            double amount = Double.parseDouble(text.trim().replace(",", ""));
            if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
                throw new ValidationException(fieldName + " cannot be negative.");
            }
            return Math.round(amount * 100.0) / 100.0;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid number.");
        }
    }
}
