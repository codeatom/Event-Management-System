package app.management.event.database;

import app.management.event.exception.DatabaseException;
import app.management.event.model.User;
import app.management.event.model.UserRole;
import app.management.event.repository.UserRepository;
import app.management.event.repository.UserRepositoryImpl;
import app.management.event.util.PasswordUtil;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() {
        try {
            executeSchema();
            initializeSuperAdmin();
        } catch (Exception e) {
            throw new DatabaseException("Could not initialize database: " + e.getMessage(), e);
        }
    }

    /**
     * Reads and executes schema.sql.
     */
    private static void executeSchema() throws Exception {
        try (
                InputStream input = DatabaseInitializer.class
                                .getClassLoader()
                                .getResourceAsStream("schema.sql")
        ) {

            if (input == null) {
                throw new IllegalStateException("schema.sql not found in resources.");
            }

            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);

            try (
                    Connection connection = DatabaseConnection.getServerConnection();
                    Statement statement = connection.createStatement()
            ) {

                for (String command : sql.split(";")) {
                    String trimmed = command.trim();

                    if (!trimmed.isEmpty()) {
                        statement.execute(trimmed);
                    }
                }
            }
        }
    }

    /**
     * Creates the default super administrator if one does not exist.
     *
     * Default credentials:
     * Username: admin
     * Password: 1234
     */
    private static void initializeSuperAdmin() {
        UserRepository userRepository = new UserRepositoryImpl();

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User(
                    0,
                    "admin",
                    PasswordUtil.hashPassword("1234"),
                    UserRole.SUPER_ADMIN,
                    null
            );

            userRepository.create(admin);
            System.out.println("Default super administrator created successfully.");
        } else {
            System.out.println("Super administrator already exists.");
        }
    }
}
