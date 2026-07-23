package com.moviebooking.datastructures;

import java.util.ArrayList;
import java.util.List;

public class DoublyLinkedList<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;
    private final Object lock = new Object();

    public DoublyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    public void addLast(T data) {
        synchronized(lock) {
            Node<T> newNode = new Node<>(data);
            if (tail == null) {
                head = tail = newNode;
            } else {
                tail.next = newNode;
                newNode.prev = tail;
                tail = newNode;
            }
            size++;
            lock.notifyAll();
        }
    }

    public void addFirst(T data) {
        synchronized(lock) {
            Node<T> newNode = new Node<>(data);
            if (head == null) {
                head = tail = newNode;
            } else {
                newNode.next = head;
                head.prev = newNode;
                head = newNode;
            }
            size++;
            lock.notifyAll();
        }
    }

    public T removeFirst() {
        synchronized(lock) {
            if (head == null) {
                try {
                    lock.wait(1000);
                    if (head == null) return null;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }

            Node<T> temp = head;
            head = head.next;
            if (head != null) {
                head.prev = null;
            } else {
                tail = null;
            }
            size--;
            return temp.data;
        }
    }

    public T removeLast() {
        synchronized(lock) {
            if (tail == null) {
                try {
                    lock.wait(1000);
                    if (tail == null) return null;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }

            Node<T> temp = tail;
            tail = tail.prev;
            if (tail != null) {
                tail.next = null;
            } else {
                head = null;
            }
            size--;
            return temp.data;
        }
    }

    public int size() {
        synchronized(lock) {
            return size;
        }
    }

    public boolean isEmpty() {
        synchronized(lock) {
            return size == 0;
        }
    }

    public void printForward() {
        synchronized(lock) {
            Node<T> current = head;
            while (current != null) {
                System.out.print(current.data + " ");
                current = current.next;
            }
            System.out.println();
        }
    }

    public void printBackward() {
        synchronized(lock) {
            Node<T> current = tail;
            while (current != null) {
                System.out.print(current.data + " ");
                current = current.prev;
            }
            System.out.println();
        }
    }

    public List<T> toList() {
        synchronized(lock) {
            List<T> list = new ArrayList<>();
            Node<T> current = head;
            while (current != null) {
                list.add(current.data);
                current = current.next;
            }
            return list;
        }
    }

    static class Node<T> {
        T data;
        Node<T> next;
        Node<T> prev;

        public Node(T data) {
            this.data = data;
            this.next = null;
            this.prev = null;
        }

        public T getData() { return data; }
        public Node<T> getNext() { return next; }
        public Node<T> getPrev() { return prev; }
    }
}