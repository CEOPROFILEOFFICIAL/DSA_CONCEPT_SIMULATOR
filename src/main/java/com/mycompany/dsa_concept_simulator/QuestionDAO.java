/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class QuestionDAO {

    public record Question(
            int id,
            String topic,
            String prompt,
            String[] options,
            int correctIndex,
            String explanation) {
    }

    /** Returns up to {@code count} different questions in random order. */
    public List<Question> getRandomQuestions(int count) throws SQLException {
        String sql = """
            SELECT question_id, topic, prompt,
                   option_a, option_b, option_c, option_d,
                   correct_option, explanation
            FROM Questions
            ORDER BY RANDOM()
            LIMIT ?
            """;

        List<Question> questions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, count);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    questions.add(new Question(
                        rows.getInt("question_id"),
                        rows.getString("topic"),
                        rows.getString("prompt"),
                        new String[] {
                            rows.getString("option_a"),
                            rows.getString("option_b"),
                            rows.getString("option_c"),
                            rows.getString("option_d")
                        },
                        rows.getInt("correct_option"),
                        rows.getString("explanation")
                    ));
                }
            }
        }

        return questions;
    }
}