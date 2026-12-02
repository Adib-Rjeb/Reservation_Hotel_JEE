package com.hotel.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Utilitaires de validation des champs de formulaires (F5). */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[0-9\\s.-]{8,20}$");
    private static final Pattern CIN_PATTERN =
            Pattern.compile("^[A-Za-z0-9-]{4,20}$");

    private ValidationUtil() { }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidTelephone(String telephone) {
        if (isBlank(telephone)) return false;
        String trimmed = telephone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) return false;
        long digits = trimmed.chars().filter(Character::isDigit).count();
        return digits >= 8 && digits <= 15;
    }

    public static boolean isValidCin(String cin) {
        return !isBlank(cin) && CIN_PATTERN.matcher(cin.trim()).matches();
    }

    public static Integer parseInt(String value) {
        if (isBlank(value)) return null;
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal parseBigDecimal(String value) {
        if (isBlank(value)) return null;
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate parseDate(String value) {
        if (isBlank(value)) return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
