package com.moviebooking;
import java.sql.*;
import java.util.Scanner;

public class CustomerService {
    private Scanner sc = new Scanner(System.in);

    public void register() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Name: "); String name = sc.nextLine();
            System.out.print("Email: "); String email = sc.nextLine();
            System.out.print("Password: "); String pass = sc.nextLine();
            String status;
            while(true) {
                System.out.print("Status (admin/user): ");
                status = sc.nextLine().toLowerCase();
                if(status.equalsIgnoreCase("admin") || status.equalsIgnoreCase("user")) break;
                System.out.println("Type 'admin' or 'user'.");
            }
            PreparedStatement pst = con.prepareStatement("INSERT INTO customer (name, email, password, status) VALUES (?, ?, ?, ?)");
            pst.setString(1, name); pst.setString(2, email); pst.setString(3, pass); pst.setString(4, status);
            pst.executeUpdate();
            System.out.println("Registration successful.");
        } catch(SQLException e) { System.out.println("Registration failed. Email may exist."); }
    }

    public Customer login() {
        try (Connection con = DBConn.getConnection()) {
            System.out.print("Email: "); String email = sc.nextLine();
            System.out.print("Password: "); String pass = sc.nextLine();
            PreparedStatement pst = con.prepareStatement("SELECT * FROM customer WHERE email=? AND password=?");
            pst.setString(1, email); pst.setString(2, pass);
            ResultSet rs = pst.executeQuery();
            if(rs.next()) return new Customer(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5));
            else { System.out.println("Wrong credentials."); return null; }
        } catch(SQLException e) { e.printStackTrace(); return null; }
    }
}