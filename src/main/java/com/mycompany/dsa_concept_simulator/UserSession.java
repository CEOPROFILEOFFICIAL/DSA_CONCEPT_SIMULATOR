/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
public final class UserSession {
    private static int userId = -1;
    private static String username = "";

    private UserSession() {
       
    }

    public static synchronized void setUser(int id, String name) {
        if (id < 0) {
            throw new IllegalArgumentException("User ID must be valid.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        userId = id;
        username = name.trim();
    }

    public static synchronized int getUserId() {
        return userId;
    }

    public static synchronized String getUsername() {
        return username;
    }

    public static synchronized boolean isLoggedIn() {
        return userId >= 0;
    }

    public static synchronized void logout() {
        userId = -1;
        username = "";
    }
}