/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */

class MyStack<T> {
    static final int DEFAULT_CAPACITY = 8;

    private final int capacity;
    private Node<T> top;
    private int size;

    MyStack() {
        this(DEFAULT_CAPACITY);
    }

    MyStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Stack capacity must be positive.");
        }
        this.capacity = capacity;
    }

    void push(T value) {
        if (isFull()) {
            throw new IllegalStateException("Stack overflow: capacity is " + capacity + ".");
        }

        Node<T> node = new Node<>(value);
        node.next = top;
        top = node;
        size++;
    }

    T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: stack is empty.");
        }

        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: stack is empty.");
        }
        return top.data;
    }

    
    T get(int index) {
        checkIndex(index);

        Node<T> current = top;
        for (int i = size - 1; i > index; i--) {
            current = current.next;
        }
        return current.data;
    }

    boolean isEmpty() {
        return size == 0;
    }

    boolean isFull() {
        return size == capacity;
    }

    int size() {
        return size;
    }

    int capacity() {
        return capacity;
    }

    void clear() {
        top = null;
        size = 0;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                "Stack index " + index + " is outside 0.." + (size - 1)
            );
        }
    }
}