/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
class MyQueue<T> {
    static final int DEFAULT_CAPACITY = 8;

    private final Object[] items;
    private int frontIndex;
    private int size;

    MyQueue() {
        this(DEFAULT_CAPACITY);
    }

    MyQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                "Queue capacity must be positive."
            );
        }

        items = new Object[capacity];
        frontIndex = 0;
        size = 0;
    }

    void enqueue(T value) {
        if (isFull()) {
            throw new IllegalStateException(
                "Queue overflow: capacity is " + items.length + "."
            );
        }

        int rearIndex = (frontIndex + size) % items.length;
        items[rearIndex] = value;
        size++;
    }

    @SuppressWarnings("unchecked")
    T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException(
                "Queue underflow: queue is empty."
            );
        }

        T value = (T) items[frontIndex];
        items[frontIndex] = null;
        frontIndex = (frontIndex + 1) % items.length;
        size--;

        if (size == 0) {
            frontIndex = 0;
        }

        return value;
    }

    @SuppressWarnings("unchecked")
    T front() {
        if (isEmpty()) {
            throw new IllegalStateException(
                "Queue underflow: queue is empty."
            );
        }

        return (T) items[frontIndex];
    }

    @SuppressWarnings("unchecked")
    T rear() {
        if (isEmpty()) {
            throw new IllegalStateException(
                "Queue underflow: queue is empty."
            );
        }

        int rearIndex = (frontIndex + size - 1) % items.length;
        return (T) items[rearIndex];
    }

    /** Index 0 is the front item; used by the visualizer. */
    @SuppressWarnings("unchecked")
    T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                "Queue index " + index + " is outside 0.." + (size - 1)
            );
        }

        int actualIndex = (frontIndex + index) % items.length;
        return (T) items[actualIndex];
    }

    boolean isEmpty() {
        return size == 0;
    }

    boolean isFull() {
        return size == items.length;
    }

    int size() {
        return size;
    }

    int capacity() {
        return items.length;
    }

    void clear() {
        for (int i = 0; i < items.length; i++) {
            items[i] = null;
        }

        frontIndex = 0;
        size = 0;
    }
}