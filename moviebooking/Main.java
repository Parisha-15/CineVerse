package com.moviebooking;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        DBInit.createTables();
        Scanner sc = new Scanner(System.in);
        CustomerService cs = new CustomerService();
        AdminService as = new AdminService();
        UserService us = new UserService();

        while(true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            if(ch == 1) {
                cs.register();
            } else if(ch == 2) {
                Customer cust = cs.login();
                if(cust == null) continue;
                if(cust.getStatus().equals("admin")) {
                    while(true) {
                        System.out.println("\n--- Admin Menu ---");
                        System.out.println("1. Add Movie");
                        System.out.println("2. Update Movie");
                        System.out.println("3. Delete Movie");
                        System.out.println("4. Add Show");
                        System.out.println("5. Update Show");
                        System.out.println("6. Delete Show");
                        System.out.println("7. View Movies");
                        System.out.println("8. View Shows");
                        System.out.println("9. View Recent Bookings for Show (Stack)");
                        System.out.println("10. Logout");
                        System.out.print("Choose: ");
                        int c = Integer.parseInt(sc.nextLine());
                        if(c==1) as.addMovie();
                        else if(c==2) as.updateMovie();
                        else if(c==3) as.deleteMovie();
                        else if(c==4) as.addShow();
                        else if(c==5) as.updateShow();
                        else if(c==6) as.deleteShow();
                        else if(c==7) as.viewAllMovies();
                        else if(c==8) as.viewShows();
                        else if(c==9) us.viewRecentBookingsForShow();
                        else if(c==10) break;
                        else System.out.println("Invalid choice.");
                    }
                } else {
                    while(true) {
                        System.out.println("\n--- User Menu ---");
                        System.out.println("1. View Movies");
                        System.out.println("2. View Shows");
                        System.out.println("3. View Seating");
                        System.out.println("4. Book Ticket");
                        System.out.println("5. View My Bookings");
                        System.out.println("6. Cancel Booking");
                        System.out.println("7. View Recent Bookings for Show");
                        System.out.println("8. Logout");
                        System.out.print("Choose: ");
                        int c = Integer.parseInt(sc.nextLine());
                        if(c==1) us.viewMovies();
                        else if(c==2) us.viewShows();
                        else if(c==3) us.viewSeating();
                        else if(c==4) us.bookTickets(cust.getCustomerId());
                        else if(c==5) us.myBookings(cust.getCustomerId());
                        else if(c==6) us.cancelBooking(cust.getCustomerId());
                        else if(c==7) us.viewRecentBookingsForShow();
                        else if(c==8) break;
                        else System.out.println("Invalid choice.");
                    }
                }
            } else if(ch == 3) {
                System.out.println("Bye!");
                break;
            }
        }
    }
}