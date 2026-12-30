/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */

class MyLinkedList<T> {
    private Node<T> head;
    private int size;

    void addFirst(T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        size++;
    }

    void addLast(T value) {
        if (head == null) { addFirst(value); return; }
        nodeAt(size - 1).next = new Node<>(value);
        size++;
    }

    void removeAt(int index) {
        if (index < 0 || index >= size) 
            throw new IndexOutOfBoundsException("No node " + index);
        if (index == 0) 
            head = head.next;
        else {
            Node<T> previous = nodeAt(index - 1);
            previous.next = previous.next.next;
        }
        size--;
    }

    T get(int index) { return nodeAt(index).data; }

    boolean contains(T value) {
        for (Node<T> n = head; n != null; n = n.next)
            if (n.data.equals(value)) return true;
        return false;
    }

    private Node<T> nodeAt(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("No node " + index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) current = current.next;
        return current;
    }

    boolean isEmpty() { return head == null; }
    int size() { return size; }
    void clear() { head = null; size = 0; }
}