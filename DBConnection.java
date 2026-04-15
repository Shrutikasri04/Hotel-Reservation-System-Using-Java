package com.hotel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Singleton JDBC Connection Manager for Hotel Reservation System
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/hotel_reservation?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "your_password_here"; // Change this

    private static Connection connection = null;

    // Private constructor — Singleton
    private DBConnection() {}

    /**
     * Returns a single shared connection (creates one if not exists or closed).
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DBConnection] ✅ Connected to database successfully.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-java to classpath.", e);
        }
        return connection;
    }

    /**
     * Closes the connection if open.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DBConnection] 🔌 Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
        }
    }
}
