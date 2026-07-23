package com.moviebooking.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Booking {
    private final String bookingId;
    private final int showId;
    private final int customerId;
    private final Date bookingDate;
    private final double totalAmount;
    private volatile String paymentStatus;
    private final List<String> seats;
    private final Lock statusLock = new ReentrantLock();

    public Booking(String bookingId, int showId, int customerId,
                   Date bookingDate, double totalAmount,
                   String paymentStatus, List<String> seats) {
        if (totalAmount <= 0) throw new IllegalArgumentException("Total amount must be positive");
        if (seats == null || seats.isEmpty()) throw new IllegalArgumentException("At least one seat required");

        this.bookingId = Objects.requireNonNull(bookingId, "Booking ID cannot be null");
        this.showId = showId;
        this.customerId = customerId;
        this.bookingDate = Objects.requireNonNull(bookingDate, "Booking date cannot be null");
        this.totalAmount = totalAmount;
        this.paymentStatus = Objects.requireNonNull(paymentStatus, "Payment status cannot be null");
        this.seats = new ArrayList<>(seats); // Defensive copy
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public int getShowId() { return showId; }
    public int getCustomerId() { return customerId; }
    public Date getBookingDate() { return bookingDate; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentStatus() {
        statusLock.lock();
        try {
            return paymentStatus;
        } finally {
            statusLock.unlock();
        }
    }
    public List<String> getSeats() { return new ArrayList<>(seats); } // Defensive copy

    public void updatePaymentStatus(String newStatus) {
        statusLock.lock();
        try {
            this.paymentStatus = newStatus;
        } finally {
            statusLock.unlock();
        }
    }

    @Override
    public String toString() {
        return String.format("Booking ID: %s, Show ID: %d, Total: $%.2f, Status: %s, Seats: %s",
                bookingId, showId, totalAmount, paymentStatus, seats);
    }
}
