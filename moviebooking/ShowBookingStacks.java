package com.moviebooking;

import java.util.HashMap;

public class ShowBookingStacks {
    private static HashMap<Integer, Stack> showStacks = new HashMap<>();
    public static void pushBooking(int showId, int customerId) {
        showStacks.computeIfAbsent(showId, k -> new Stack(100)).push(customerId);
    }
    public static Integer popBooking(int showId) {
        Stack stack = showStacks.get(showId);
        if (stack != null) return stack.pop();
        return null;
    }
    public static void printRecentBookings(int showId) {
        Stack stack = showStacks.get(showId);
        if (stack == null) System.out.println("No recent bookings for this show.");
        else stack.print();
    }
}