package com.moviebooking;
import java.sql.*;

public class DBInit {
    public static void createTables() {
        try (Connection con = DBConn.getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS customer (customer_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), email VARCHAR(100) UNIQUE, password VARCHAR(100), status ENUM('admin','user'))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS movie (movie_id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(100), description VARCHAR(255))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS showtime (show_id INT AUTO_INCREMENT PRIMARY KEY, movie_id INT, show_date DATE, show_time TIME, row INT, cols INT, FOREIGN KEY (movie_id) REFERENCES movie(movie_id) ON DELETE CASCADE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS seat (seat_id INT AUTO_INCREMENT PRIMARY KEY, show_id INT, row_name CHAR(1), col_no INT, is_booked BOOLEAN DEFAULT FALSE, FOREIGN KEY (show_id) REFERENCES showtime(show_id) ON DELETE CASCADE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS booking (booking_id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT, show_id INT, seat_row CHAR(1), seat_col INT, booking_time DATETIME DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE, FOREIGN KEY (show_id) REFERENCES showtime(show_id) ON DELETE CASCADE)");
            System.out.println("Tables initialized.");
            System.out.println("Connection successful");
        } catch(Exception e) { e.printStackTrace(); }
    }
}