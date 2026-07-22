package com.zeal.edumanager.util;

import java.util.regex.Pattern;

/**
 * ValidationUtil
 * -----------------------------------------------------------------------
 * Central, reusable collection of server-side validation rules used
 * across every module in the application (Login, Candidate, Faculty,
 * Course, Batch, Exam, Enquiry).
 * <p>
 * All methods are static and the class cannot be instantiated.
 * -----------------------------------------------------------------------
 */
public final class ValidationUtil {

    /** Standard email format: local-part@domain.tld */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    /** 11-digit Pakistani mobile number, must start with 0 (e.g. 03001234567). */
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^0[0-9]{10}$");

    /**
     * Strong password: minimum 8 characters, at least one uppercase
     * letter, one lowercase letter, one digit, and one special character.
     */
    private static final Pattern STRONG_PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$");

    private ValidationUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Checks that a required field is not null, empty, or whitespace-only.
     *
     * @param value the field value to check
     * @return true if the value is present and non-blank
     */
    public static boolean isRequired(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates an email address against a standard email format.
     *
     * @param email the email address to validate
     * @return true if the email is present and correctly formatted
     */
    public static boolean isValidEmail(String email) {
        return isRequired(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates an 11-digit Pakistani mobile phone number (e.g. 03001234567).
     *
     * @param phone the phone number to validate
     * @return true if the phone number is present and correctly formatted
     */
    public static boolean isValidPhone(String phone) {
        return isRequired(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validates password strength: at least 8 characters, with at least
     * one uppercase letter, one lowercase letter, one digit, and one
     * special character.
     *
     * @param password the plaintext password to validate
     * @return true if the password meets the strength requirement
     */
    public static boolean isStrongPassword(String password) {
        return isRequired(password) && STRONG_PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Validates that a string's length falls within the given inclusive
     * bounds after trimming whitespace.
     *
     * @param value     the string to check
     * @param minLength the minimum allowed length (inclusive)
     * @param maxLength the maximum allowed length (inclusive)
     * @return true if the trimmed value's length is within range
     */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (!isRequired(value)) {
            return false;
        }
        int length = value.trim().length();
        return length >= minLength && length <= maxLength;
    }
}
