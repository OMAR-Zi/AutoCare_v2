package com.autocare.desktop;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class FormValidator {
    private FormValidator() {}

    public static int parsePositiveInt(String value, String fieldName) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) throw new IllegalArgumentException(fieldName + " must be positive.");
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }

    public static int parseNonNegativeInt(String value, String fieldName) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number < 0) throw new IllegalArgumentException(fieldName + " must be non-negative.");
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }

    public static LocalDate parseDate(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(fieldName + " must use YYYY-MM-DD format.");
        }
    }
}
