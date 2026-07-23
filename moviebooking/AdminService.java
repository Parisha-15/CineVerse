package com.moviebooking;
import java.sql.*;
import java.util.Scanner;

public class AdminService {
    private Scanner sc = new Scanner(System.in);

    public void addMovie() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Movie title: ");
            String title = sc.nextLine();
            System.out.print("Description: ");
            String desc = sc.nextLine();
            PreparedStatement pst = con.prepareStatement("INSERT INTO movie (title, description) VALUES (?, ?)");
            pst.setString(1, title); pst.setString(2, desc);
            pst.executeUpdate();
            System.out.println("Movie added.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void updateMovie() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Movie id to update: ");
            int id = Integer.parseInt(sc.nextLine());
            System.out.print("New title: ");
            String title = sc.nextLine();
            System.out.print("New description: ");
            String desc = sc.nextLine();
            PreparedStatement pst = con.prepareStatement("UPDATE movie SET title=?, description=? WHERE movie_id=?");
            pst.setString(1, title); pst.setString(2, desc); pst.setInt(3, id);
            int n = pst.executeUpdate();
            System.out.println(n > 0 ? "Updated." : "Not found.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void deleteMovie() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Movie id to delete: ");
            int id = Integer.parseInt(sc.nextLine());
            PreparedStatement pst = con.prepareStatement("DELETE FROM movie WHERE movie_id=?");
            pst.setInt(1, id);
            int n = pst.executeUpdate();
            System.out.println(n > 0 ? "Deleted." : "Not found.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void addShow() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Movie id: "); int mId = Integer.parseInt(sc.nextLine());
            System.out.print("Show date (YYYY-MM-DD): "); String date = sc.nextLine();
            System.out.print("Show time (HH:MM:SS): "); String time = sc.nextLine();
            System.out.print("Rows (A-Z): "); int nRows = Integer.parseInt(sc.nextLine());
            System.out.print("Cols (number): "); int nCols = Integer.parseInt(sc.nextLine());

            PreparedStatement pst = con.prepareStatement("INSERT INTO showtime (movie_id, show_date, show_time, row, cols) VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, mId); pst.setString(2, date); pst.setString(3, time); pst.setInt(4, nRows); pst.setInt(5, nCols);
            pst.executeUpdate();
            ResultSet rs = pst.getGeneratedKeys();
            int showId = -1; if(rs.next()) showId = rs.getInt(1);

            if(showId > 0) {
                PreparedStatement seatPst = con.prepareStatement("INSERT INTO seat (show_id, row_name, col_no) VALUES (?, ?, ?)");
                for(int r = 0; r < nRows; r++) {
                    char row = (char)('A' + r);
                    for(int c = 1; c <= nCols; c++) {
                        seatPst.setInt(1, showId);
                        seatPst.setString(2, String.valueOf(row));
                        seatPst.setInt(3, c);
                        seatPst.addBatch();
                    }
                }
                seatPst.executeBatch();
                System.out.println("Show and seats added.");
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void updateShow() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Show id to update: ");
            int id = Integer.parseInt(sc.nextLine());
            System.out.print("New date (YYYY-MM-DD): ");
            String date = sc.nextLine();
            System.out.print("New time (HH:MM:SS): ");
            String time = sc.nextLine();
            PreparedStatement pst = con.prepareStatement("UPDATE showtime SET show_date=?, show_time=? WHERE show_id=?");
            pst.setString(1, date); pst.setString(2, time); pst.setInt(3, id);
            int n = pst.executeUpdate();
            System.out.println(n > 0 ? "Show updated." : "Not found.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void deleteShow() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Show id to delete: ");
            int id = Integer.parseInt(sc.nextLine());
            PreparedStatement pst = con.prepareStatement("DELETE FROM showtime WHERE show_id=?");
            pst.setInt(1, id);
            int n = pst.executeUpdate();
            System.out.println(n > 0 ? "Show deleted." : "Not found.");
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void viewAllMovies() {
        try (Connection con = DBConn.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT * FROM movie");
            while(rs.next()) {
                System.out.println("ID: " + rs.getInt(1) + " | Title: " + rs.getString(2) + " | Desc: " + rs.getString(3));
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public void viewShows() {
        try (Connection con = DBConn.getConnection(); Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT s.show_id, m.title, s.show_date, s.show_time, s.row, s.cols FROM showtime s JOIN movie m ON s.movie_id = m.movie_id");
            while(rs.next()) {
                System.out.println("ShowID: " + rs.getInt(1) + " | Movie: " + rs.getString(2) + " | Date: " + rs.getString(3) + " | Time: " + rs.getString(4) + " | Rows: " + rs.getInt(5) + " | Cols: " + rs.getInt(6));
            }
        } catch(Exception e) { e.printStackTrace(); }
    }
}