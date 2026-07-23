package com.moviebooking.datastructures;

import java.util.List;

public class CustomQueue<T> {
    private final DoublyLinkedList<T> list;
    private final Object queueLock = new Object();

    public CustomQueue() {
        list = new DoublyLinkedList<>();
    }

    public void enqueue(T item) {
        synchronized(queueLock) {
            list.addLast(item);
            queueLock.notifyAll();
        }
    }

    public T dequeue() {
        synchronized(queueLock) {
            while (list.isEmpty()) {
                try {
                    queueLock.wait(1000);
                    if (list.isEmpty()) return null;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            return list.removeFirst();
        }
    }

    public T peek() {
        synchronized(queueLock) {
            if (list.isEmpty()) return null;
            return list.toList().get(0);
        }
    }

    public int size() {
        synchronized(queueLock) {
            return list.size();
        }
    }

    public boolean isEmpty() {
        synchronized(queueLock) {
            return list.isEmpty();
        }
    }

    public List<T> getAllElements() {
        synchronized(queueLock) {
            return list.toList();
        }
    }
}