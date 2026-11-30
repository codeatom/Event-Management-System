package app.management.event.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides connections to the MySQL server and application database.
 */
public final class DatabaseConnection {

    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/event_management";
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "1234");

    private DatabaseConnection() {
    }

    /**
     * Connects to the application database
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL, USER, PASSWORD);
    }
}
