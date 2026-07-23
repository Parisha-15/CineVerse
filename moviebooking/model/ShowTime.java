package com.moviebooking.model;

import java.util.Date;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ShowTime {
    private final int showId;
    private final int movieId;
    private final Date showTime;
    private final String screen;
    private final double price;
    private final int totalSeats;
    private volatile int availableSeats;
    private final Lock seatLock = new ReentrantLock();

    public ShowTime(int showId, int movieId, Date showTime,
                    String screen, double price, int totalSeats, int availableSeats) {
        if (price <= 0) throw new IllegalArgumentException("Price must be positive");
        if (totalSeats <= 0) throw new IllegalArgumentException("Total seats must be positive");
        if (availableSeats < 0 || availableSeats > totalSeats) {
            throw new IllegalArgumentException("Invalid available seats count");
        }

        this.showId = showId;
        this.movieId = movieId;
        this.showTime = Objects.requireNonNull(showTime, "Show time cannot be null");
        this.screen = Objects.requireNonNull(screen, "Screen cannot be null");
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    // Getters
    public int getShowId() { return showId; }
    public int getMovieId() { return movieId; }
    public Date getShowTime() { return showTime; }
    public String getScreen() { return screen; }
    public double getPrice() { return price; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() {
        seatLock.lock();
        try {
            return availableSeats;
        } finally {
            seatLock.unlock();
        }
    }

    public boolean reserveSeats(int numSeats) {
        seatLock.lock();
        try {
            if (availableSeats >= numSeats) {
                availableSeats -= numSeats;
                return true;
            }
            return false;
        } finally {
            seatLock.unlock();
        }
    }

    public void releaseSeats(int numSeats) {
        seatLock.lock();
        try {
            if (availableSeats + numSeats <= totalSeats) {
                availableSeats += numSeats;
            } else {
                throw new IllegalStateException("Cannot release more seats than total capacity");
            }
        } finally {
            seatLock.unlock();
        }
    }

    @Override
    public String toString() {
        return String.format("Show ID: %d, Time: %s, Screen: %s, Price: $%.2f, Available: %d/%d",
                showId, showTime, screen, price, getAvailableSeats(), totalSeats);
    }
}
