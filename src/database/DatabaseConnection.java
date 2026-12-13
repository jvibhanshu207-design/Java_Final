/*
 * Project: Smart Library Management System
 * Developed By: Member 4 - [Student Name]
 * Module: Database Integration and Connection Management
 */
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton class that manages the MySQL database connection.
 * Only ONE connection object is created and shared across all services.
 * This avoids creating multiple connections and wasting resources.
 */
public class DatabaseConnection {

    // ── Database credentials -- change PASSWORD to match your MySQL setup ──
    private static final String URL =
        "jdbc:mysql://localhost:3306/smart_library?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "root123";

    // The single shared Connection instance (starts as null)
    private static Connection connection = null;

    // Private constructor: no one can do "new DatabaseConnection()" from outside
    private DatabaseConnection() {}

    /**
     * Returns the shared Connection.
     * If the connection is null or was closed, it creates a fresh one.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load the MySQL JDBC driver class
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "MySQL Driver not found. Please place mysql-connector-j-*.jar inside the lib/ folder.");
            }
            // Create a new connection using the credentials above
            connection = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }

    /**
     * Cleanly closes the database connection when the application exits.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully.");
            }
        } catch (SQLException e) {
            System.out.println("Error while closing connection: " + e.getMessage());
        }
    }
}
