/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
public class UserTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        try {

            char[] password = "Test12345".toCharArray();

            // Register
            int userId = userDAO.register(
                    "Student1",
                    password
            );

            System.out.println("Registration successful!");
            System.out.println("User ID: " + userId);

            // Login
            int loginId = userDAO.authenticate(
                    "Student1",
                    password
            );

            if (loginId != -1) {
                System.out.println("Login successful!");
            } else {
                System.out.println("Login failed!");
            }

            java.util.Arrays.fill(password, '\0');

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
