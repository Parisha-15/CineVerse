package com.moviebooking.model;

import java.util.ArrayList;
import java.util.List;

public class BookingTask {
    public final int showId;
    public final int customerId;
    public final List<String> seats;

    public BookingTask(int showId, int customerId, List<String> seats) {
        if (showId <= 0) throw new IllegalArgumentException("Invalid show ID");
        if (customerId <= 0) throw new IllegalArgumentException("Invalid customer ID");
        if (seats == null || seats.isEmpty()) throw new IllegalArgumentException("No seats specified");

        this.showId = showId;
        this.customerId = customerId;
        this.seats = new ArrayList<>(seats); // Defensive copy
    }
}