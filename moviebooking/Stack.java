package com.moviebooking;

public class Stack {
    private int[] arr;
    private int top;
    public Stack(int capacity) {
        arr = new int[capacity];
        top = -1;
    }
    public void push(int x) {
        if(top < arr.length - 1) arr[++top] = x;
    }
    public int pop() {
        if(top < 0) return -1;
        return arr[top--];
    }
    public void print() {
        if(top == -1) System.out.println("No recent bookings for this show.");
        else {
            System.out.print("Recent Customer IDs: ");
            for(int i = top; i >= 0; i--) System.out.print(arr[i] + " ");
            System.out.println();
        }
    }
}