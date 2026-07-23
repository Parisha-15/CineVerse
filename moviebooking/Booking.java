package com.moviebooking;
import java.time.LocalDateTime;

public class Booking {
    private int bookingId;
    private int customerId;
    private int showId;
    private int seatRow;
    private int seatCol;
    private LocalDateTime bookingTime;

    public Booking(int bookingId, int customerId, int showId, int seatRow, int seatCol, LocalDateTime bookingTime)
    {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.showId = showId;
        this.seatRow = seatRow;
        this.seatCol = seatCol;
        this.bookingTime = bookingTime;
    }

    public int getBookingId()
    {
        return bookingId;
    }
    public int getCustomerId()
    {
        return customerId;
    }
    public int getShowId()
    {
        return showId;
    }
    public int getSeatRow()
    {
        return seatRow;
    }
    public int getSeatCol()
    {
        return seatCol;
    }
    public LocalDateTime getBookingTime()
    {
        return bookingTime;
    }
}