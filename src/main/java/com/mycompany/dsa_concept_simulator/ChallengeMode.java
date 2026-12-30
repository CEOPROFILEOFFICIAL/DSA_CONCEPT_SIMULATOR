/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class ChallengeMode extends JPanel {

    private static final int POINTS_PER_ANSWER = 10;
    private static final int[] CHOICES = {10, 20, 30};

    private static final Color BG = Main.BG;
    private static final Color INK = Main.INK;
    private static final Color ACCENT = Main.ACCENT;
    private static final Color GOOD = Main.DONE;
    private static final Color BAD = Main.BAD;

    private final CardLayout pages = new CardLayout();

    // start page
    private final JLabel startMessage = new JLabel(" ");

    // quiz page
    private final JLabel progressLabel = new JLabel();
    private final JLabel pointsLabel = new JLabel();
    private final JTextArea promptArea = new JTextArea();
    private final JPanel optionsPanel = new JPanel();
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JTextArea feedback = new JTextArea(3, 20);
    private final JButton actionButton = new Main.Flat("Submit Answer", Theme.PLUM);

    // result page
    private final JLabel pointsValue = new JLabel();
    private final JLabel correctValue = new JLabel();
    private final JLabel wrongValue = new JLabel();
    private final JLabel outOfLabel = new JLabel();

    private List<QuestionDAO.Question> questions = new ArrayList<>();
    private int index;
    private int correct;
    private int wrong;
    private boolean answered;

    public ChallengeMode() {
        setLayout(pages);
        setBackground(BG);

        add(buildStartPage(), "start");
        add(buildQuizPage(), "quiz");
        add(buildResultPage(), "result");

        showStart();
    }

    /** Shows the "how many questions?" page. */
    public void showStart() {
        startMessage.setText(" ");
        pages.show(this, "start");
    }

    // ----------------------------------------------------------------- pages

    private JPanel buildStartPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JComponent picture = new JComponent() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                Theme.quality(g);
                Doodles.question(g, (getWidth() - 110) / 2, 4, 110, 84);
                g.dispose();
            }
        };
        picture.setPreferredSize(new Dimension(130, 96));
        picture.setMaximumSize(new Dimension(130, 96));
        picture.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = label("Challenge", 32, Font.BOLD, INK);
        JLabel subtitle = label(
            "Test your knowledge. How many questions do you want to attempt?",
            16, Font.PLAIN, Theme.MUTED
        );

        JPanel choices = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        choices.setOpaque(false);
        choices.setAlignmentX(Component.CENTER_ALIGNMENT);

        for (int count : CHOICES) {
            JButton button = new Main.Flat(count + " Questions", Theme.PLUM);
            button.setFont(new Font("Segoe UI", Font.BOLD, 18));
            button.setBorder(new EmptyBorder(18, 34, 18, 34));
            button.addActionListener(e -> startChallenge(count));
            choices.add(button);
        }

        startMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        startMessage.setForeground(BAD);
        startMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(picture);
        box.add(Box.createVerticalStrut(8));
        box.add(title);
        box.add(Box.createVerticalStrut(10));
        box.add(subtitle);
        box.add(Box.createVerticalStrut(30));
        box.add(choices);
        box.add(Box.createVerticalStrut(20));
        box.add(startMessage);

        page.add(box);
        return page;
    }

    private JPanel buildQuizPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(24, 36, 24, 36));

        progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        progressLabel.setForeground(INK);
        pointsLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        pointsLabel.setForeground(INK);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(progressLabel, BorderLayout.WEST);
        top.add(pointsLabel, BorderLayout.EAST);

        promptArea.setEditable(false);
        promptArea.setLineWrap(true);
        promptArea.setWrapStyleWord(true);
        promptArea.setOpaque(false);
        promptArea.setFont(new Font("Segoe UI", Font.BOLD, 20));
        promptArea.setForeground(INK);

        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        JPanel middle = new JPanel(new BorderLayout(0, 16));
        middle.setOpaque(false);
        middle.add(promptArea, BorderLayout.NORTH);
        middle.add(optionsPanel, BorderLayout.CENTER);

        feedback.setEditable(false);
        feedback.setLineWrap(true);
        feedback.setWrapStyleWord(true);
        feedback.setOpaque(false);
        feedback.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        actionButton.addActionListener(e -> {
            if (!answered) {
                submitAnswer();
            } else {
                nextQuestion();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(actionButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(feedback, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        page.add(top, BorderLayout.NORTH);
        page.add(middle, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildResultPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = label("Challenge complete", 32, Font.BOLD, INK);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        stats.add(statBox("POINTS", pointsValue, Theme.MUSTARD));
        stats.add(statBox("CORRECT", correctValue, Theme.SAGE));
        stats.add(statBox("WRONG", wrongValue, Theme.ROSE));

        outOfLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        outOfLabel.setForeground(Theme.MUTED);
        outOfLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton again = new Main.Flat("Play Again", Theme.PLUM);
        again.setAlignmentX(Component.CENTER_ALIGNMENT);
        again.addActionListener(e -> showStart());

        box.add(title);
        box.add(Box.createVerticalStrut(26));
        box.add(stats);
        box.add(Box.createVerticalStrut(18));
        box.add(outOfLabel);
        box.add(Box.createVerticalStrut(26));
        box.add(again);

        page.add(box);
        return page;
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(size >= 28
            ? new Font(Theme.HEADING_FONT, style, size)
            : new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private static JPanel statBox(String name, JLabel value, Color color) {
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                Theme.card(
                    g, 0, 0, getWidth() - Theme.SHADOW,
                    getHeight() - Theme.SHADOW, 18, color
                );
                g.dispose();
            }
        };
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(18, 10, 18, 10));
        box.setPreferredSize(new Dimension(170, 120));

        value.setFont(Theme.heading(42));
        value.setForeground(Theme.textOn(color));
        value.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel caption = label(name, 13, Font.BOLD, Theme.textOn(color));

        box.add(Box.createVerticalGlue());
        box.add(value);
        box.add(Box.createVerticalStrut(4));
        box.add(caption);
        box.add(Box.createVerticalGlue());
        return box;
    }

    // ------------------------------------------------------------ the quiz

    private void startChallenge(int count) {
        List<QuestionDAO.Question> loaded;

        try {
            loaded = new QuestionDAO().getRandomQuestions(count);
        } catch (SQLException ex) {
            startMessage.setText("Could not load the questions: " + ex.getMessage());
            return;
        }

        if (loaded.isEmpty()) {
            startMessage.setText("There are no questions in the database yet.");
            return;
        }

        // The database already gives a random selection and order; the answer
        // options are shuffled too so the right answer is never in a fixed spot.
        questions = new ArrayList<>();
        for (QuestionDAO.Question question : loaded) {
            questions.add(shuffleOptions(question));
        }

        index = 0;
        correct = 0;
        wrong = 0;
        showQuestion();
        pages.show(this, "quiz");
    }

    private static QuestionDAO.Question shuffleOptions(QuestionDAO.Question q) {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < q.options().length; i++) {
            order.add(i);
        }
        Collections.shuffle(order);

        String[] options = new String[order.size()];
        int newCorrect = 0;

        for (int i = 0; i < order.size(); i++) {
            options[i] = q.options()[order.get(i)];
            if (order.get(i) == q.correctIndex()) {
                newCorrect = i;
            }
        }

        return new QuestionDAO.Question(
            q.id(), q.topic(), q.prompt(), options, newCorrect, q.explanation()
        );
    }

    private void showQuestion() {
        QuestionDAO.Question question = questions.get(index);
        answered = false;

        progressLabel.setText(
            "Question " + (index + 1) + " of " + questions.size()
        );
        pointsLabel.setText("Points: " + correct * POINTS_PER_ANSWER);
        promptArea.setText(question.prompt());

        optionsPanel.removeAll();
        optionGroup.clearSelection();
        for (Enumeration<AbstractButton> e = optionGroup.getElements();
                e.hasMoreElements();) {
            optionGroup.remove(e.nextElement());
        }

        for (String option : question.options()) {
            JRadioButton radio = new JRadioButton(option);
            radio.setOpaque(false);
            radio.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            radio.setForeground(INK);
            radio.setBorder(new EmptyBorder(6, 0, 6, 0));
            optionGroup.add(radio);
            optionsPanel.add(radio);
        }

        feedback.setText("");
        actionButton.setText("Submit Answer");
        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void submitAnswer() {
        int selected = selectedIndex();

        if (selected < 0) {
            feedback.setForeground(BAD);
            feedback.setText("Choose an answer first.");
            return;
        }

        QuestionDAO.Question question = questions.get(index);
        answered = true;

        if (selected == question.correctIndex()) {
            correct++;
            feedback.setForeground(GOOD);
            feedback.setText("Correct! " + question.explanation());
        } else {
            wrong++;
            feedback.setForeground(BAD);
            feedback.setText(
                "Wrong. The right answer is: "
                    + question.options()[question.correctIndex()]
                    + ". " + question.explanation()
            );
        }

        for (Component c : optionsPanel.getComponents()) {
            c.setEnabled(false);
        }

        pointsLabel.setText("Points: " + correct * POINTS_PER_ANSWER);
        actionButton.setText(
            index + 1 < questions.size() ? "Next Question" : "Finish"
        );
    }

    private int selectedIndex() {
        Component[] radios = optionsPanel.getComponents();
        for (int i = 0; i < radios.length; i++) {
            if (radios[i] instanceof JRadioButton radio && radio.isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private void nextQuestion() {
        index++;

        if (index >= questions.size()) {
            showResult();
        } else {
            showQuestion();
        }
    }

    private void showResult() {
        pointsValue.setText(String.valueOf(correct * POINTS_PER_ANSWER));
        correctValue.setText(String.valueOf(correct));
        wrongValue.setText(String.valueOf(wrong));
        outOfLabel.setText(
            correct + " out of " + questions.size() + " questions correct  ("
                + POINTS_PER_ANSWER + " points for each correct answer)"
        );
        pages.show(this, "result");
    }
}