package app.management.event.exception;

import java.sql.SQLException;

public final class ExceptionHandler {

    private ExceptionHandler() {
    }

    public static void handle(Exception exception) {
        if (exception instanceof CapacityExceededException) {
            System.out.println("Capacity error: " + exception.getMessage());
        } else if (exception instanceof DuplicateInvitationException) {
            System.out.println("Duplicate invitation: " + exception.getMessage());
        } else if (exception instanceof EventValidationException) {
            System.out.println("Event validation error: " + exception.getMessage());
        } else if (exception instanceof AuthenticationException) {
            System.out.println("Authentication error: " + exception.getMessage());
        } else if (exception instanceof DatabaseException) {
            System.out.println("Database error: " + exception.getMessage());
        } else if (exception instanceof SQLException) {
            System.out.println("SQL error: " + exception.getMessage());
        } else if (exception instanceof IllegalArgumentException) {
            System.out.println("Invalid input: " + exception.getMessage());
        } else {
            System.out.println("Unexpected error: " + exception.getMessage());
        }
    }
}