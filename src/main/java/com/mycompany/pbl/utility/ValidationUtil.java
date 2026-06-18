package com.mycompany.pbl.utility;

public final class ValidationUtil {

    private ValidationUtil() {}

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidStudentEmail(String email) {
        return email != null && email.trim().toLowerCase().endsWith("@student.com");
    }

    public static boolean isValidAdminEmail(String email) {
        if (email == null) return false;
        String e = email.trim().toLowerCase();
        return e.endsWith("@admin.com") || e.endsWith("@warden.com");
    }

    public static boolean isValidWardenEmail(String email) {
        return isValidAdminEmail(email);
    }

    public static boolean isValidPlatformAdminEmail(String email) {
        return email != null && "admin@syncstay.com".equalsIgnoreCase(email.trim());
    }

    public static boolean isValidOwnerEmail(String email) {
        return email != null && email.trim().toLowerCase().endsWith("@owner.com");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }
}
