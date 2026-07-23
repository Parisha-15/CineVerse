package com.moviebooking.model;

import java.util.Objects;

public class Customer {
    private final int customerId;
    private final String name;
    private final String email;
    private final String phone;

    public Customer(int customerId, String name, String email, String phone) {
        if (!email.contains("@")) throw new IllegalArgumentException("Invalid email format");
        if (phone.length() < 10) throw new IllegalArgumentException("Phone number too short");

        this.customerId = customerId;
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.email = Objects.requireNonNull(email, "Email cannot be null");
        this.phone = Objects.requireNonNull(phone, "Phone cannot be null");
    }

    // Getters
    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return String.format("%s (ID: %d, Email: %s, Phone: %s)",
                name, customerId, email, phone);
    }
}
