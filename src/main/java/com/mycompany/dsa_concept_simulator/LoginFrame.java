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
import java.awt.event.*;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;



public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final Runnable onLoginSuccess;

    private final Color BACKGROUND = Theme.PAPER;
    private final Color CARD = Theme.SURFACE;
    private final Color BLUE = Theme.TOMATO;
    private final Color WHITE = Theme.INK;
    private final Color MUTED = Theme.MUTED;

    private CardLayout cardLayout;
    private JPanel formCards;

    private JTextField loginUsername;
    private JPasswordField loginPassword;

    private JTextField registerUsername;
    private JPasswordField registerPassword;
    private JPasswordField confirmPassword;

    public LoginFrame(Runnable onLoginSuccess) {

        this.onLoginSuccess = onLoginSuccess;
        setTitle("Learn DSA | Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);

        buildInterface();
    }

    private void buildInterface() {

        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BACKGROUND);
                g2.fillRect(0, 0, getWidth(), getHeight());
                Theme.paper(g2, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel mainCard = new JPanel(new GridLayout(1, 2));
        mainCard.setBackground(CARD);
        mainCard.setBorder(BorderFactory.createLineBorder(Theme.INK, 3));
        mainCard.setPreferredSize(new Dimension(900, 540));

        mainCard.add(createBrandPanel());
        mainCard.add(createFormPanel());

        // a hard shadow behind the card, like a paper cut-out
        JPanel holder = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.INK);
                g.fillRect(12, 12, getWidth() - 12, getHeight() - 12);
            }
        };
        holder.setOpaque(false);
        holder.setBorder(new EmptyBorder(0, 0, 12, 12));
        holder.add(mainCard);

        root.add(holder);
        setContentPane(root);
    }

    private JPanel createBrandPanel() {

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.quality(g2);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(Theme.TOMATO);
                g2.fillRect(0, 0, w, h);
                Theme.paper(g2, w, h);

                g2.setStroke(new BasicStroke(3f));

                // sun
                g2.setColor(Theme.MUSTARD);
                g2.fillOval(w - 128, 26, 92, 92);
                g2.setColor(Theme.INK);
                g2.drawOval(w - 128, 26, 92, 92);

                // two hills
                g2.setColor(Theme.SAGE);
                g2.fillOval(-90, h - 170, (int) (w * 0.78), 300);
                g2.setColor(Theme.INK);
                g2.drawOval(-90, h - 170, (int) (w * 0.78), 300);

                g2.setColor(Theme.ROSE);
                g2.fillOval((int) (w * 0.38), h - 120, (int) (w * 0.85), 280);
                g2.setColor(Theme.INK);
                g2.drawOval((int) (w * 0.38), h - 120, (int) (w * 0.85), 280);

                // little drawings sitting on the hills
                Doodles.bars(g2, 44, h - 150, 110, 82);
                Doodles.graph(g2, (int) (w * 0.55), h - 112, 120, 68);

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 40, 35, 40));

        JLabel tagline = new JLabel("LEARN  \u2022  VISUALIZE  \u2022  MASTER");
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tagline.setForeground(Theme.SURFACE);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel studio = new JLabel("DSA Studio");
        studio.setFont(Theme.heading(46));
        studio.setForeground(Theme.SURFACE);
        studio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(
                "<html>A place to watch data structures<br>"
                + "and algorithms move, one step at a time.</html>"
        );
        heading.setFont(Theme.handwritten(18));
        heading.setForeground(Theme.SURFACE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(tagline);
        panel.add(Box.createVerticalStrut(70));
        panel.add(studio);
        panel.add(Box.createVerticalStrut(8));
        panel.add(heading);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createFormPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(new EmptyBorder(55, 48, 45, 48));

        cardLayout = new CardLayout();
        formCards = new JPanel(cardLayout);
        formCards.setBackground(CARD);

        formCards.add(createLoginPanel(), "LOGIN");
        formCards.add(createRegisterPanel(), "REGISTER");

        panel.add(formCards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLoginPanel() {

        JPanel panel = createFormContainer();

        JLabel title = createTitle("Welcome back");
        JLabel subtitle = createSubtitle(
                "Sign in to continue to Learn DSA."
        );

        loginUsername = createTextField();
        loginPassword = createPasswordField();

        JButton loginButton = createButton("Sign In");
        loginButton.addActionListener(e -> login());

        JButton registerLink = createLinkButton(
                "Don't have an account? Create one"
        );

        registerLink.addActionListener(e -> {
            cardLayout.show(formCards, "REGISTER");
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);

        panel.add(Box.createVerticalStrut(38));

        panel.add(createLabel("USERNAME"));
        panel.add(Box.createVerticalStrut(8));
        panel.add(loginUsername);

        panel.add(Box.createVerticalStrut(22));

        panel.add(createLabel("PASSWORD"));
        panel.add(Box.createVerticalStrut(8));
        panel.add(loginPassword);

        panel.add(Box.createVerticalStrut(30));

        panel.add(loginButton);

        panel.add(Box.createVerticalStrut(22));
        panel.add(registerLink);

        return panel;
    }

    private JPanel createRegisterPanel() {

        JPanel panel = createFormContainer();

        JLabel title = createTitle("Create account");
        JLabel subtitle = createSubtitle(
                "Create an account to start learning."
        );

        registerUsername = createTextField();
        registerPassword = createPasswordField();
        confirmPassword = createPasswordField();

        JButton registerButton = createButton("Create Account");
        registerButton.addActionListener(e -> register());

        JButton loginLink = createLinkButton(
                "Already registered? Sign in"
        );

        loginLink.addActionListener(e -> {
            cardLayout.show(formCards, "LOGIN");
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);

        panel.add(Box.createVerticalStrut(25));

        panel.add(createLabel("USERNAME"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(registerUsername);

        panel.add(Box.createVerticalStrut(15));

        panel.add(createLabel("PASSWORD"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(registerPassword);

        panel.add(Box.createVerticalStrut(15));

        panel.add(createLabel("CONFIRM PASSWORD"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(confirmPassword);

        panel.add(Box.createVerticalStrut(23));

        panel.add(registerButton);

        panel.add(Box.createVerticalStrut(17));
        panel.add(loginLink);

        return panel;
    }

    private void login() {

        String username = loginUsername.getText().trim();
        char[] password = loginPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {

            showMessage("Please enter your username and password.");
            Arrays.fill(password, '\0');
            return;
        }

        try {

            int id = userDAO.authenticate(username, password);

            if (id != -1) {

                UserSession.setUser(id, username);

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome back, " + username + "!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                }

            } else {

                showMessage("Invalid username or password.");
                loginPassword.setText("");
            }

        } catch (Exception e) {

            showMessage("Login error: " + e.getMessage());
            e.printStackTrace();

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void register() {

        String username = registerUsername.getText().trim();

        char[] password = registerPassword.getPassword();
        char[] confirm = confirmPassword.getPassword();

        try {

            if (username.isEmpty()
                    || password.length == 0
                    || confirm.length == 0) {

                showMessage("Please complete all fields.");
                return;
            }

            if (username.length() < 3) {
                showMessage("Username must contain at least 3 characters.");
                return;
            }

            if (password.length < 8) {
                showMessage("Password must contain at least 8 characters.");
                return;
            }

            if (!Arrays.equals(password, confirm)) {
                showMessage("Passwords do not match.");
                confirmPassword.setText("");
                return;
            }

            int id = userDAO.register(username, password);

            JOptionPane.showMessageDialog(
                    this,
                    "Your account has been created successfully!\n"
                    + "You can now sign in.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            registerUsername.setText("");
            registerPassword.setText("");
            confirmPassword.setText("");

            loginUsername.setText(username);
            loginPassword.setText("");

            cardLayout.show(formCards, "LOGIN");

        } catch (SQLException e) {

            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("unique")) {

                showMessage("This username is already registered.");

            } else {

                showMessage("Database error: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (GeneralSecurityException | IllegalArgumentException e) {

            showMessage("Registration error: " + e.getMessage());

        } finally {

            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private JPanel createFormContainer() {

        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        return panel;
    }

    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(Theme.heading(28));
        label.setForeground(WHITE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createSubtitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JTextField createTextField() {

        JTextField field = new JTextField();

        styleField(field);

        return field;
    }

    private JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();

        styleField(field);

        return field;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Theme.INK);
        field.setBackground(Color.WHITE);

        field.setCaretColor(Theme.INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.INK, 2),
                new EmptyBorder(11, 13, 11, 13)
        ));

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton createButton(String text) {

        JButton button = new Main.Flat(text, BLUE);

        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 54)
        );
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    private JButton createLinkButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setForeground(new Color(176, 68, 36));
        button.setBackground(CARD);

        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Learn DSA",
                JOptionPane.WARNING_MESSAGE
        );
    }
}