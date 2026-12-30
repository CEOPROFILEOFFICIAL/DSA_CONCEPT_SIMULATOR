/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
public class SQLiteDiagnostic {

    public static void main(String[] args) {

        System.out.println("Java Version: "
                + System.getProperty("java.version"));

        System.out.println("Architecture: "
                + System.getProperty("os.arch"));

        System.out.println("Java Library Path: "
                + System.getProperty("java.library.path"));

        try {
            Class.forName("org.sqlite.JDBC");

            System.out.println("SQLite JDBC driver loaded!");

            try (var con = DBConnection.getConnection()) {
                System.out.println("SQLite connection successful!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

