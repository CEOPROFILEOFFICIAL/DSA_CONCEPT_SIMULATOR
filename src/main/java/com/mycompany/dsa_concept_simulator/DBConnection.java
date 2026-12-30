/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {
    private static final String DB_URL;

    static {
        try {
          
            System.setProperty("org.sqlite.lib.useTempFile", "true");
            Class.forName("org.sqlite.JDBC");

          
            Path databaseFolder = Paths.get("data");
            Files.createDirectories(databaseFolder);

            Path databaseFile = databaseFolder
                .resolve("dsa_studio.db")
                .toAbsolutePath()
                .normalize();

            DB_URL = "jdbc:sqlite:" + databaseFile;

        } catch (Exception ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private DBConnection() {
       
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
            return connection;
        } catch (SQLException ex) {
            
            try {
                connection.close();
            } catch (SQLException closeError) {
                ex.addSuppressed(closeError);
            }
            throw ex;
        }
    }
}