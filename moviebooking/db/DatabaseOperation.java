package com.moviebooking.db;

import java.sql.*;

public abstract class DatabaseOperation {
    protected Connection connection;
    private static final int MAX_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 1000;

    public DatabaseOperation() throws SQLException {
        int attempts = 0;
        while (attempts < MAX_RETRIES) {
            try {
                this.connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/movie_booking_system",
                        "root",
                        "");
                break;
            } catch (SQLException e) {
                attempts++;
                if (attempts == MAX_RETRIES) {
                    throw e;
                }
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new SQLException("Interrupted during connection retry", ie);
                }
            }
        }
    }

    public abstract void execute() throws SQLException;

    public void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}