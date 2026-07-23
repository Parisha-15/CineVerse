package com.moviebooking;

class Node {
    int bookingId, showId;
    String seat;
    Node next;
    Node(int bookingId, int showId, String seat) {
        this.bookingId = bookingId; this.showId = showId; this.seat = seat; this.next = null;
    }
}

public class LinkedList {
    private Node head;
    public void add(int bookingId, int showId, String seat) {
        Node node = new Node(bookingId, showId, seat);
        if(head == null) head = node;
        else {
            Node temp = head;
            while(temp.next != null) temp = temp.next;
            temp.next = node;
        }
    }
    public void remove(int bookingId) {
        Node temp = head, prev = null;
        while(temp != null) {
            if(temp.bookingId == bookingId) {
                if(prev == null) head = temp.next;
                else prev.next = temp.next;
                return;
            }
            prev = temp; temp = temp.next;
        }
    }
    public void print() {
        Node temp = head;
        if(temp == null) System.out.println("No bookings found.");
        while(temp != null) {
            System.out.println("BookingID: " + temp.bookingId + " | ShowID: " + temp.showId + " | Seat: " + temp.seat);
            temp = temp.next;
        }
    }
}