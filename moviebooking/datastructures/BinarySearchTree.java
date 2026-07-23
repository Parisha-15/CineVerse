package com.moviebooking.datastructures;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BinarySearchTree {
    private BSTNode root;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

    class BSTNode {
        int key;
        Object value;
        BSTNode left, right;

        public BSTNode(int key, Object value) {
            this.key = key;
            this.value = value;
            left = right = null;
        }
    }

    public void insert(int key, Object value) {
        rwLock.writeLock().lock();
        try {
            root = insertRec(root, key, value);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    private BSTNode insertRec(BSTNode root, int key, Object value) {
        if (root == null) {
            return new BSTNode(key, value);
        }

        if (key < root.key) {
            root.left = insertRec(root.left, key, value);
        } else if (key > root.key) {
            root.right = insertRec(root.right, key, value);
        }

        return root;
    }

    public Object search(int key) {
        rwLock.readLock().lock();
        try {
            return searchRec(root, key);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    private Object searchRec(BSTNode root, int key) {
        if (root == null || root.key == key) {
            return root != null ? root.value : null;
        }

        if (key < root.key) {
            return searchRec(root.left, key);
        }

        return searchRec(root.right, key);
    }

    public void inorder() {
        rwLock.readLock().lock();
        try {
            inorderRec(root);
        } finally {
            rwLock.readLock().unlock();
        }
    }

    private void inorderRec(BSTNode root) {
        if (root != null) {
            inorderRec(root.left);
            System.out.println("Key: " + root.key + ", Value: " + root.value);
            inorderRec(root.right);
        }
    }

    public List<Object> getAllValues() {
        rwLock.readLock().lock();
        try {
            List<Object> values = new ArrayList<>();
            getAllValuesRec(root, values);
            return values;
        } finally {
            rwLock.readLock().unlock();
        }
    }

    private void getAllValuesRec(BSTNode root, List<Object> values) {
        if (root != null) {
            getAllValuesRec(root.left, values);
            values.add(root.value);
            getAllValuesRec(root.right, values);
        }
    }
}
