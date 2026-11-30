package app.management.event.util;

public final class InputValidator {

    private InputValidator() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^[+]?[0-9 ()-]{7,20}$");
    }

    public static void requirePositiveNumber(int number, String field) {
        if (number <= 0) {
            throw new IllegalArgumentException(field + " must be greater than zero.");
        }
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }

        return value.trim();
    }

    public static void validateEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
    }

    public static void validatePhone(String phone) {
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
    }
}
