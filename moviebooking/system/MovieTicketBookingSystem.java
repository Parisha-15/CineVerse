package com.moviebooking.system;
import com.moviebooking.model.*;
import com.moviebooking.datastructures.*;
import com.moviebooking.db.DatabaseOperation;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class MovieTicketBookingSystem {
    // Database connection details
    public static final String DB_URL = "jdbc:mysql://localhost:3306/movie_booking_system";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "";

    // Main system components
    private final CustomQueue<BookingTask> bookingQueue;
    private final ExecutorService executor;
    private final BinarySearchTree bst;
    private final Map<Integer, Movie> moviesCache;
    private final Map<Integer, ShowTime> showsCache;
    private final BookingProcessor bookingProcessor;

    public MovieTicketBookingSystem() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Initialize data structures
            bookingQueue = new CustomQueue<>();
            bst = new BinarySearchTree();
            moviesCache = new ConcurrentHashMap<>();
            showsCache = new ConcurrentHashMap<>();

            // Start booking processor
            bookingProcessor = new BookingProcessor(bookingQueue);
            executor = Executors.newSingleThreadExecutor();
            executor.execute(bookingProcessor);

            // Load initial data
            loadInitialData();

        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found", e);
        } catch (SQLException e) {
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private void loadInitialData() throws SQLException {
        loadMovies();
        loadShows();
    }

    private void loadMovies() throws SQLException {
        String sql = "SELECT * FROM movies";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Movie movie = new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getString("language"),
                        rs.getDate("release_date"),
                        rs.getString("director"),
                        rs.getDouble("rating")
                );

                moviesCache.put(movie.getMovieId(), movie);
                bst.insert(movie.getMovieId(), movie);
            }
        }
    }

    private void loadShows() throws SQLException {
        String sql = "SELECT * FROM show_times WHERE available_seats > 0";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ShowTime show = new ShowTime(
                        rs.getInt("show_id"),
                        rs.getInt("movie_id"),
                        rs.getTimestamp("show_time"),
                        rs.getString("screen"),
                        rs.getDouble("price"),
                        rs.getInt("total_seats"),
                        rs.getInt("available_seats")
                );

                showsCache.put(show.getShowId(), show);
            }
        }
    }

    // Database connection helper with retry logic
    private Connection getConnection() throws SQLException {
        final int MAX_RETRIES = 3;
        int attempt = 0;
        SQLException lastException = null;

        while (attempt < MAX_RETRIES) {
            try {
                return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            } catch (SQLException e) {
                lastException = e;
                attempt++;
                try {
                    Thread.sleep(1000 * attempt); // Wait longer with each attempt
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new SQLException("Interrupted during connection retry", ie);
                }
            }
        }

        throw lastException;
    }

    // Public methods for the booking system with enhanced error handling
    public void displayMovies() {
        System.out.println("\n=== Available Movies ===");
        List<Object> movies = bst.getAllValues();
        if (movies.isEmpty()) {
            System.out.println("No movies available.");
            return;
        }

        for (Object movieObj : movies) {
            Movie movie = (Movie) movieObj;
            System.out.printf("%d. %s\n", movie.getMovieId(), movie);
        }
    }

    public void displayMovieDetails(int movieId) {
        try {
            Movie movie = moviesCache.get(movieId);
            if (movie == null) {
                System.out.println("Movie not found with ID: " + movieId);
                return;
            }

            System.out.println("\n=== Movie Details ===");
            System.out.println("Title: " + movie.getTitle());
            System.out.println("Genre: " + movie.getGenre());
            System.out.println("Duration: " + movie.getDuration() + " minutes");
            System.out.println("Language: " + movie.getLanguage());
            System.out.println("Release Date: " + movie.getReleaseDate());
            System.out.println("Director: " + movie.getDirector());
            System.out.printf("Rating: %.1f/10\n", movie.getRating());

        } catch (Exception e) {
            System.err.println("Error displaying movie details: " + e.getMessage());
        }
    }

    public void displayShowsForMovie(int movieId) {
        try {
            if (!moviesCache.containsKey(movieId)) {
                System.out.println("Invalid Movie ID");
                return;
            }

            Movie movie = moviesCache.get(movieId);
            System.out.printf("\n=== Shows for %s ===\n", movie.getTitle());

            String sql = "SELECT * FROM show_times WHERE movie_id = ? AND available_seats > 0 " +
                    "ORDER BY show_time";

            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, movieId);

                ResultSet rs = pstmt.executeQuery();
                boolean hasShows = false;

                while (rs.next()) {
                    hasShows = true;
                    ShowTime show = new ShowTime(
                            rs.getInt("show_id"),
                            rs.getInt("movie_id"),
                            rs.getTimestamp("show_time"),
                            rs.getString("screen"),
                            rs.getDouble("price"),
                            rs.getInt("total_seats"),
                            rs.getInt("available_seats")
                    );
                    System.out.println(show);
                }

                if (!hasShows) {
                    System.out.println("No available shows for this movie.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving shows: " + e.getMessage());
        }
    }

    public int registerCustomer(String name, String email, String phone) {
        try {
            String sql = "INSERT INTO customers (name, email, phone) VALUES (?, ?, ?)";

            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, name);
                pstmt.setString(2, email);
                pstmt.setString(3, phone);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating customer failed, no rows affected.");
                }

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int customerId = generatedKeys.getInt(1);
                        System.out.println("Customer registered successfully. ID: " + customerId);
                        return customerId;
                    } else {
                        throw new SQLException("Creating customer failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error registering customer: " + e.getMessage());
            return -1;
        }
    }

    public void bookTickets(int showId, int customerId, List<String> seats) {
        try {
            if (!showsCache.containsKey(showId)) {
                System.out.println("Invalid Show ID or no seats available");
                return;
            }

            if (seats == null || seats.isEmpty()) {
                System.out.println("No seats selected for booking");
                return;
            }

            // Add booking task to queue
            bookingQueue.enqueue(new BookingTask(showId, customerId, seats));
            System.out.println("Booking request received. Processing in background...");

        } catch (Exception e) {
            System.err.println("Error creating booking request: " + e.getMessage());
        }
    }

    public void viewBookings(int customerId) {
        try {
            String sql = "SELECT b.booking_id, b.show_id, b.booking_date, " +
                    "b.total_amount, b.payment_status, GROUP_CONCAT(bs.seat_number) as seats " +
                    "FROM bookings b JOIN booked_seats bs ON b.booking_id = bs.booking_id " +
                    "WHERE b.customer_id = ? GROUP BY b.booking_id ORDER BY b.booking_date DESC";

            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, customerId);

                ResultSet rs = pstmt.executeQuery();
                System.out.println("\n=== Your Bookings ===");

                boolean hasBookings = false;
                while (rs.next()) {
                    hasBookings = true;
                    List<String> seats = Arrays.asList(rs.getString("seats").split(","));
                    Booking booking = new Booking(
                            rs.getString("booking_id"),
                            rs.getInt("show_id"),
                            customerId,
                            rs.getTimestamp("booking_date"),
                            rs.getDouble("total_amount"),
                            rs.getString("payment_status"),
                            seats
                    );
                    System.out.println(booking);
                }

                if (!hasBookings) {
                    System.out.println("No bookings found for customer ID: " + customerId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving bookings: " + e.getMessage());
        }
    }

    public void cancelBooking(String bookingId, int customerId) {
        try {
            String checkSql = "SELECT payment_status FROM bookings WHERE booking_id = ? AND customer_id = ?";
            String updateSql = "UPDATE bookings SET payment_status = 'CANCELLED' WHERE booking_id = ?";

            try (Connection conn = getConnection();
                 PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

                conn.setAutoCommit(false);

                // 1. Check if booking exists and belongs to customer
                checkStmt.setString(1, bookingId);
                checkStmt.setInt(2, customerId);
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    System.out.println("No booking found with ID " + bookingId + " for your account.");
                    return;
                }

                String status = rs.getString("payment_status");
                if ("CANCELLED".equals(status)) {
                    System.out.println("Booking " + bookingId + " is already cancelled.");
                    return;
                }

                // 2. Update booking status
                updateStmt.setString(1, bookingId);
                int updated = updateStmt.executeUpdate();

                if (updated > 0) {
                    // 3. Release seats (this would be more complex in a real system)
                    System.out.println("Booking " + bookingId + " has been cancelled.");
                    conn.commit();
                } else {
                    conn.rollback();
                    System.out.println("Failed to cancel booking " + bookingId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error cancelling booking: " + e.getMessage());
        }
    }

    public void shutdown() {
        try {
            // Shutdown booking processor
            bookingProcessor.shutdown();

            // Shutdown executor
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }

            System.out.println("System shutdown completed.");
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // Main method with enhanced console interface
    public static void main(String[] args) {
        MovieTicketBookingSystem system = new MovieTicketBookingSystem();
        Scanner scanner = new Scanner(System.in);

        try {
            while (true) {
                System.out.println("\n=== Movie Ticket Booking System ===");
                System.out.println("1. View All Movies");
                System.out.println("2. View Movie Details");
                System.out.println("3. View Shows for a Movie");
                System.out.println("4. Register as New Customer");
                System.out.println("5. Book Tickets");
                System.out.println("6. View My Bookings");
                System.out.println("7. Cancel Booking");
                System.out.println("8. Exit");
                System.out.print("Enter your choice (1-8): ");

                try {
                    int choice = scanner.nextInt();
                    scanner.nextLine(); // Consume newline

                    switch (choice) {
                        case 1:
                            system.displayMovies();
                            break;
                        case 2:
                            System.out.print("Enter Movie ID: ");
                            int movieId = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            system.displayMovieDetails(movieId);
                            break;
                        case 3:
                            System.out.print("Enter Movie ID: ");
                            int movieIdForShows = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            system.displayShowsForMovie(movieIdForShows);
                            break;
                        case 4:
                            System.out.print("Enter your name: ");
                            String name = scanner.nextLine();
                            System.out.print("Enter your email: ");
                            String email = scanner.nextLine();
                            System.out.print("Enter your phone: ");
                            String phone = scanner.nextLine();
                            system.registerCustomer(name, email, phone);
                            break;
                        case 5:
                            System.out.print("Enter Show ID: ");
                            int showId = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            System.out.print("Enter Customer ID: ");
                            int customerId = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            System.out.print("Enter seat numbers (comma separated): ");
                            String seatInput = scanner.nextLine();
                            List<String> seats = Arrays.asList(seatInput.split(","));
                            system.bookTickets(showId, customerId, seats);
                            break;
                        case 6:
                            System.out.print("Enter Customer ID: ");
                            int customerIdForBookings = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            system.viewBookings(customerIdForBookings);
                            break;
                        case 7:
                            System.out.print("Enter Booking ID: ");
                            String bookingId = scanner.nextLine();
                            System.out.print("Enter Customer ID: ");
                            int customerIdForCancel = scanner.nextInt();
                            scanner.nextLine(); // Consume newline
                            system.cancelBooking(bookingId, customerIdForCancel);
                            break;
                        case 8:
                            System.out.println("Exiting system...");
                            system.shutdown();
                            scanner.close();
                            return;
                        default:
                            System.out.println("Invalid choice. Please enter a number between 1-8.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.nextLine(); // Clear the invalid input
                } catch (Exception e) {
                    System.out.println("An error occurred: " + e.getMessage());
                }
            }
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
    }
}