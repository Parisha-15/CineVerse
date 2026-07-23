package com.moviebooking;
import java.sql.*;
import java.util.*;

public class UserService {
    private Scanner sc = new Scanner(System.in);

    // In-memory user booking lists, for quick access if needed
    private Map<Integer, LinkedList> bookingLists = new HashMap<>();

    public void viewMovies() { new AdminService().viewAllMovies(); }
    public void viewShows() { new AdminService().viewShows(); }

    public void viewSeating() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Enter show id: ");
            int showId = Integer.parseInt(sc.nextLine());
            PreparedStatement pst = con.prepareStatement("SELECT row, cols FROM showtime WHERE show_id=?");
            pst.setInt(1, showId);
            ResultSet rs = pst.executeQuery();
            if(!rs.next()) { System.out.println("Show not found."); return; }
            int nRows = rs.getInt(1);
            int nCols = rs.getInt(2);

            char[][] seats = new char[nRows][nCols];
            for(char[] row : seats) Arrays.fill(row, 'O');
            PreparedStatement seatPst = con.prepareStatement("SELECT row_name, col_no, is_booked FROM seat WHERE show_id=?");
            seatPst.setInt(1, showId);
            ResultSet seatRs = seatPst.executeQuery();
            while(seatRs.next()) {
                int r = seatRs.getString(1).charAt(0) - 'A';
                int c = seatRs.getInt(2) - 1;
                boolean booked = seatRs.getBoolean(3);
                seats[r][c] = booked ? 'X' : 'O';
            }
            System.out.print("   ");
            for(int c = 1; c <= nCols; c++) System.out.print(c + " ");
            System.out.println();
            for(int r = 0; r < nRows; r++) {
                System.out.print((char)('A'+r) + ": ");
                for(int c = 0; c < nCols; c++) System.out.print(seats[r][c] + " ");
                System.out.println();
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void bookTickets(int customerId) {
        try (Connection con = DBConn.getConnection()) {
            new AdminService().viewShows();
            System.out.print("Enter show id: ");
            int showId = Integer.parseInt(sc.nextLine());
            PreparedStatement showPst = con.prepareStatement("SELECT row, cols FROM showtime WHERE show_id=?");
            showPst.setInt(1, showId);
            ResultSet showRs = showPst.executeQuery();
            if(!showRs.next()) { System.out.println("Show not found."); return; }
            int nRows = showRs.getInt(1), nCols = showRs.getInt(2);

            viewSeatingForShow(showId, nRows, nCols);

            System.out.print("How many tickets to book? ");
            int ticketCount = Integer.parseInt(sc.nextLine());
            List<String> seatList = new ArrayList<>();
            double pricePerTicket = 150.0;
            double total = 0;
            LinkedList userList = bookingLists.computeIfAbsent(customerId, k -> new LinkedList());

            for(int t=0; t<ticketCount; t++) {
                System.out.print("Enter seat (e.g., A1): ");
                String seat = sc.nextLine().toUpperCase();
                if(seat.length() < 2) { System.out.println("Invalid seat."); t--; continue; }
                char rowChar = seat.charAt(0);
                int col;
                try { col = Integer.parseInt(seat.substring(1)); }
                catch(Exception e) { System.out.println("Invalid seat."); t--; continue; }
                int rowIdx = rowChar - 'A';
                if(rowIdx < 0 || rowIdx >= nRows || col < 1 || col > nCols) {
                    System.out.println("Seat out of range."); t--; continue;
                }
                // Check if seat is booked
                PreparedStatement seatChk = con.prepareStatement("SELECT is_booked FROM seat WHERE show_id=? AND row_name=? AND col_no=?");
                seatChk.setInt(1, showId); seatChk.setString(2, String.valueOf(rowChar)); seatChk.setInt(3, col);
                ResultSet seatRs = seatChk.executeQuery();
                if(!seatRs.next()) { System.out.println("Seat not found."); t--; continue; }
                if(seatRs.getBoolean(1)) { System.out.println("Seat already booked."); t--; continue; }

                // Book seat
                PreparedStatement upd = con.prepareStatement("UPDATE seat SET is_booked=TRUE WHERE show_id=? AND row_name=? AND col_no=?");
                upd.setInt(1, showId); upd.setString(2, String.valueOf(rowChar)); upd.setInt(3, col);
                upd.executeUpdate();

                PreparedStatement bookPst = con.prepareStatement("INSERT INTO booking (customer_id, show_id, seat_row, seat_col) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                bookPst.setInt(1, customerId); bookPst.setInt(2, showId); bookPst.setString(3, String.valueOf(rowChar)); bookPst.setInt(4, col);
                bookPst.executeUpdate();
                ResultSet bkRs = bookPst.getGeneratedKeys();
                int bookingId = -1; if (bkRs.next()) bookingId = bkRs.getInt(1);

                seatList.add(seat);
                total += pricePerTicket;
                ShowBookingStacks.pushBooking(showId, customerId);
                userList.add(bookingId, showId, seat);

                System.out.println("Seat " + seat + " booked. Booking ID: " + bookingId);
            }
            // Bill
            System.out.println("--- Bill ---");
            System.out.println("Customer ID: " + customerId);
            System.out.println("Show ID: " + showId);
            System.out.println("Seats: " + String.join(", ", seatList));
            System.out.println("Total: Rs. " + total);
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void viewSeatingForShow(int showId, int nRows, int nCols) {
        try (Connection con = DBConn.getConnection()) {
            char[][] seats = new char[nRows][nCols];
            for(char[] row : seats) Arrays.fill(row, 'O');
            PreparedStatement seatPst = con.prepareStatement("SELECT row_name, col_no, is_booked FROM seat WHERE show_id=?");
            seatPst.setInt(1, showId);
            ResultSet seatRs = seatPst.executeQuery();
            while(seatRs.next()) {
                int r = seatRs.getString(1).charAt(0) - 'A';
                int c = seatRs.getInt(2) - 1;
                boolean booked = seatRs.getBoolean(3);
                seats[r][c] = booked ? 'X' : 'O';
            }
            System.out.print("   ");
            for(int c = 1; c <= nCols; c++) System.out.print(c + " ");
            System.out.println();
            for(int r = 0; r < nRows; r++) {
                System.out.print((char)('A'+r) + ": ");
                for(int c = 0; c < nCols; c++) System.out.print(seats[r][c] + " ");
                System.out.println();
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void myBookings(int customerId) {
        LinkedList list = bookingLists.get(customerId);
        if(list != null) list.print();
        else System.out.println("No bookings found in memory. Fetching from DB:");
        viewOwnBookings(customerId);
    }

    public void cancelBooking(int customerId) {
        try (Connection con = DBConn.getConnection()) {
            myBookings(customerId);
            System.out.print("Enter booking id to cancel: ");
            int bookId = Integer.parseInt(sc.nextLine());
            PreparedStatement pst = con.prepareStatement("SELECT show_id, seat_row, seat_col FROM booking WHERE booking_id=? AND customer_id=?");
            pst.setInt(1, bookId); pst.setInt(2, customerId);
            ResultSet rs = pst.executeQuery();
            if(!rs.next()) { System.out.println("Booking not found."); return; }
            int showId = rs.getInt(1);
            String row = rs.getString(2);
            int col = rs.getInt(3);

            PreparedStatement del = con.prepareStatement("DELETE FROM booking WHERE booking_id=?");
            del.setInt(1, bookId); del.executeUpdate();
            PreparedStatement upd = con.prepareStatement("UPDATE seat SET is_booked=FALSE WHERE show_id=? AND row_name=? AND col_no=?");
            upd.setInt(1, showId); upd.setString(2, row); upd.setInt(3, col); upd.executeUpdate();

            LinkedList list = bookingLists.get(customerId);
            if(list != null) list.remove(bookId);

            System.out.println("Booking canceled.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void viewOwnBookings(int customerId) {
        try (Connection con = DBConn.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                    "SELECT b.booking_id, b.show_id, b.seat_row, b.seat_col, s.show_date, s.show_time, m.title " +
                            "FROM booking b INNER JOIN showtime s ON b.show_id = s.show_id " +
                            "INNER JOIN movie m ON s.movie_id = m.movie_id WHERE b.customer_id=? ORDER BY b.booking_time DESC");
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            boolean found = false;
            while(rs.next()) {
                found = true;
                System.out.println("BookingID: " + rs.getInt(1) + " | Movie: " + rs.getString(7) +
                        " | ShowID: " + rs.getInt(2) + " | Seat: " + rs.getString(3) + rs.getInt(4) +
                        " | Date: " + rs.getString(5) + " | Time: " + rs.getString(6));
            }
            if(!found) System.out.println("No bookings found.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void viewRecentBookingsForShow() {
        System.out.print("Enter show id to see recent customer stack: ");
        int showId = Integer.parseInt(sc.nextLine());
        ShowBookingStacks.printRecentBookings(showId);
    }
}