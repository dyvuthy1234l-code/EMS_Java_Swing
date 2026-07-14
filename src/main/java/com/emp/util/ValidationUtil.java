package com.emp.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static boolean validateLogin(String username, String password) {
        return username != null && !username.isEmpty() &&
               password != null && !password.isEmpty();
    }

    public static boolean validateEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean validatePhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return true; // Phone is optional
        }
        return phone.matches("^\\d{10,15}$");
    }

    public static boolean validateSalary(String salary) {
        if (salary == null || salary.isEmpty()) {
            return false;
        }
        try {
            double s = Double.parseDouble(salary);
            return s > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** Validates that the given text is a real date in YYYY-MM-DD format. */
    public static boolean validateDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return false;
        }
        try {
            java.time.LocalDate.parse(date.trim());
            return true;
        } catch (java.time.format.DateTimeParseException e) {
            return false;
        }
    }
}
