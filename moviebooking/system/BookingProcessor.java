package com.moviebooking.system;

import com.moviebooking.model.BookingTask;
import com.moviebooking.datastructures.CustomQueue;
import java.sql.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.*;

public class BookingProcessor implements Runnable {
    private final CustomQueue<BookingTask> bookingQueue;
    private final Lock processLock = new ReentrantLock();
    private volatile boolean running = true;
    private final Condition hasTasks = processLock.newCondition();

    public BookingProcessor(CustomQueue<BookingTask> bookingQueue) {
        this.bookingQueue = bookingQueue;
    }

    @Override
    public void run() {
        while (running) {
            processLock.lock();
            try {
                while (bookingQueue.isEmpty() && running) {
                    try {
                        hasTasks.await(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                if (!running) break;

                BookingTask task = bookingQueue.dequeue();
                if (task != null) {
                    processBooking(task);
                }
            } finally {
                processLock.unlock();
            }
        }
    }

    private void processBooking(BookingTask task) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // 1. Check seat availability
            if (!checkSeatAvailability(conn, task.showId, task.seats.size())) {
                System.out.println("Booking failed for customer " + task.customerId +
                        ": Not enough seats available");
                return;
            }

            // 2. Create booking record
            String bookingId = createBookingRecord(conn, task);
            if (bookingId == null) {
                conn.rollback();
                System.out.println("Booking failed for customer " + task.customerId +
                        ": Could not create booking record");
                return;
            }

            // 3. Reserve seats
            if (!reserveSeats(conn, bookingId, task.showId, task.seats)) {
                conn.rollback();
                System.out.println("Booking failed for customer " + task.customerId +
                        ": Could not reserve seats");
                return;
            }

            // 4. Update show availability
            if (!updateShowAvailability(conn, task.showId, task.seats.size())) {
                conn.rollback();
                System.out.println("Booking failed for customer " + task.customerId +
                        ": Could not update show availability");
                return;
            }

            conn.commit();
            System.out.println("Booking successful! Booking ID: " + bookingId +
                    " for customer " + task.customerId);

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error during rollback: " + ex.getMessage());
            }
            System.err.println("Error processing booking: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    private boolean checkSeatAvailability(Connection conn, int showId, int numSeats) throws SQLException {
        String sql = "SELECT available_seats FROM show_times WHERE show_id = ? FOR UPDATE";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, showId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("available_seats") >= numSeats;
            }
            return false;
        }
    }

    private String createBookingRecord(Connection conn, BookingTask task) throws SQLException {
        String sql = "INSERT INTO bookings (show_id, customer_id, booking_date, " +
                "total_amount, payment_status) VALUES (?, ?, NOW(), ?, 'CONFIRMED')";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, task.showId);
            pstmt.setInt(2, task.customerId);
            pstmt.setDouble(3, calculateTotalAmount(task.showId, task.seats.size()));

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return null;
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return "BK" + generatedKeys.getInt(1);
                }
            }
            return null;
        }
    }

    private boolean reserveSeats(Connection conn, String bookingId, int showId, List<String> seats) throws SQLException {
        String sql = "INSERT INTO booked_seats (booking_id, show_id, seat_number) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (String seat : seats) {
                pstmt.setString(1, bookingId);
                pstmt.setInt(2, showId);
                pstmt.setString(3, seat.trim());
                pstmt.addBatch();
            }
            int[] results = pstmt.executeBatch();
            for (int result : results) {
                if (result != Statement.SUCCESS_NO_INFO && result <= 0) {
                    return false;
                }
            }
            return true;
        }
    }

    private boolean updateShowAvailability(Connection conn, int showId, int seatsBooked) throws SQLException {
        String sql = "UPDATE show_times SET available_seats = available_seats - ? WHERE show_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seatsBooked);
            pstmt.setInt(2, showId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private double calculateTotalAmount(int showId, int numSeats) {
        return numSeats * 12.50; // $12.50 per seat
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(MovieTicketBookingSystem.DB_URL,
                MovieTicketBookingSystem.DB_USER,
                MovieTicketBookingSystem.DB_PASSWORD);
    }

    public void shutdown() {
        processLock.lock();
        try {
            running = false;
            hasTasks.signalAll();
        } finally {
            processLock.unlock();
        }
    }
}