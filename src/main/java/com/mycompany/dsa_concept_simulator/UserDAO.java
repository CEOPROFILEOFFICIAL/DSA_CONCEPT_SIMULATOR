/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {

    public int register(String username, char[] password)
            throws SQLException, GeneralSecurityException {

        String cleanUsername = validateUsername(username);
        validatePassword(password);

        String passwordHash = PasswordUtil.hashPassword(password);

        String sql = """
            INSERT INTO Users(username, password_hash)
            VALUES (?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, cleanUsername);
            statement.setString(2, passwordHash);
            statement.executeUpdate();

          
            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                     "SELECT last_insert_rowid()")) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        throw new SQLException("The user was created, but its ID could not be read.");
    }

  
    public int authenticate(String username, char[] password)
            throws SQLException, GeneralSecurityException {

        if (username == null || username.isBlank()
                || password == null || password.length == 0) {
            return -1;
        }

        String sql = """
            SELECT user_id, password_hash
            FROM Users
            WHERE username = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username.trim());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return -1;
                }

                String storedHash = result.getString("password_hash");
                if (!PasswordUtil.verifyPassword(password, storedHash)) {
                    return -1;
                }

                return result.getInt("user_id");
            }
        }
    }

    private String validateUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        String cleanUsername = username.trim();

        if (cleanUsername.length() < 3 || cleanUsername.length() > 30) {
            throw new IllegalArgumentException(
                "Username must be between 3 and 30 characters."
            );
        }

        if (!cleanUsername.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException(
                "Username may contain only letters, numbers, and underscores."
            );
        }

        return cleanUsername;
    }

    private void validatePassword(char[] password) {
        if (password == null || password.length < 8) {
            throw new IllegalArgumentException(
                "Password must contain at least 8 characters."
            );
        }
    }
}