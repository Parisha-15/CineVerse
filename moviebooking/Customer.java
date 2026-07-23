package com.moviebooking;

public class Customer {
    private int customerId;
    private String name, email, password, status;
    public Customer(int customerId, String name, String email, String password, String status) {
        this.customerId = customerId; this.name = name; this.email = email; this.password = password; this.status = status;
    }
    public int getCustomerId() { return customerId; }
    public String getStatus() { return status; }
}