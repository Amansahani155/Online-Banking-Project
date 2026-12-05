package com.onlinebanking.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Server-side input validation helpers for user input, amounts, dates, and identifiers.
 */
public final class ValidationUtil {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+()\\-\\s]{7,20}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[A-Z0-9-]{6,30}$");

    private ValidationUtil() {
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.trim().length() <= 120 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return true;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidFullName(String fullName) {
        if (isBlank(fullName)) {
            return false;
        }
        String trimmed = fullName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasLower && hasDigit;
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && ACCOUNT_NUMBER_PATTERN.matcher(accountNumber.trim().toUpperCase()).matches();
    }

    /**
     * Parses a monetary amount string into a positive BigDecimal with at most 2 decimal places.
     * Returns null if invalid or non-positive.
     */
    public static BigDecimal parsePositiveAmount(String rawAmount) {
        if (isBlank(rawAmount)) {
            return null;
        }
        try {
            BigDecimal amount = new BigDecimal(rawAmount.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2) {
                return null;
            }
            return amount.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Parses a non-negative monetary amount string (0.00 or greater).
     */
    public static BigDecimal parseNonNegativeAmount(String rawAmount) {
        if (isBlank(rawAmount)) {
            return null;
        }
        try {
            BigDecimal amount = new BigDecimal(rawAmount.trim());
            if (amount.compareTo(BigDecimal.ZERO) < 0 || amount.scale() > 2) {
                return null;
            }
            return amount.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static Long parsePositiveLong(String rawId) {
        if (isBlank(rawId)) {
            return null;
        }
        try {
            long parsed = Long.parseLong(rawId.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static LocalDate parseDate(String rawDate) {
        if (isBlank(rawDate)) {
            return null;
        }
        try {
            return LocalDate.parse(rawDate.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
