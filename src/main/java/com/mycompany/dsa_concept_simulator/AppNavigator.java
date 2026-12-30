/*
 * Main window shown after login.
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public final class AppNavigator extends JFrame {

    private static final Color DARK = Theme.ESPRESSO;
    private static final Color INK = Theme.INK;

    /** key, menu title, description (shared with the home screen). */
    static final String[][] SECTIONS = {
        {"visualizer", "DSA Visualizer",
            "Sorting, searching, graph algorithms, stacks, queues, trees and "
                + "hashing. Learn each one step by step or watch it "
                + "simulate."},
        {"search", "Search Comparison",
            "Linear and Binary Search side by side."},
        {"mst", "MST Comparison",
            "Prim and Kruskal on the same graph."},
        {"race", "Algorithm Race",
            "Race sorting algorithms on one array."},
        {"challenge", "Challenge",
            "Test your knowledge and earn points."}
    };

    private final CardLayout pages = new CardLayout();
    private final JPanel pageHolder = new JPanel(pages);

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);

    private final JPanel drawer = new JPanel();
    private final JPanel sectionPage = new JPanel(new BorderLayout());
    private final JLabel sectionTitle = new JLabel();
    private final JPanel topBar = new JPanel(new BorderLayout());
    private final Hamburger menuButton = new Hamburger();
    private final List<NavButton> navButtons = new ArrayList<>();

    private final Main simulator = new Main();
    private final ChallengeMode challenge = new ChallengeMode();

    private String currentKey = "home";

    public AppNavigator() {
        super("DSA Studio");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 820);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);

        content.add(simulator.getContentPane(), "visualizer");
        content.add(new SearchComparisonPanel(), "search");
        content.add(new MstComparisonPanel(), "mst");
        content.add(new AlgorithmRace(), "race");
        content.add(challenge, "challenge");

        buildDrawer();

        sectionPage.add(buildTopBar(), BorderLayout.NORTH);
        sectionPage.add(drawer, BorderLayout.WEST);
        sectionPage.add(content, BorderLayout.CENTER);

        pageHolder.add(
            new HomePanel(UserSession.getUsername(), this::openSection),
            "home"
        );
        pageHolder.add(sectionPage, "section");

        setLayout(new BorderLayout());
        add(pageHolder, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------ navigation

    private void openSection(String key) {
        if (!"visualizer".equals(key)) {
            simulator.pausePlayback();
        }
        if ("visualizer".equals(key)) {
            simulator.showMenu();
        }
        if ("challenge".equals(key)) {
            challenge.showStart();
        }

        currentKey = key;
        showColour(Theme.section(key));
        sectionTitle.setText(titleOf(key));
        contentLayout.show(content, key);
        drawer.setVisible(false);
        pages.show(pageHolder, "section");
        drawer.repaint();
    }

    private void showColour(Color colour) {
        topBar.setBackground(colour);
        sectionTitle.setForeground(Theme.textOn(colour));
        menuButton.setBarColour(Theme.textOn(colour));
        topBar.repaint();
    }

    private void goHome() {
        simulator.pausePlayback();
        currentKey = "home";
        drawer.setVisible(false);
        pages.show(pageHolder, "home");
    }

    private void toggleDrawer() {
        drawer.setVisible(!drawer.isVisible());
        sectionPage.revalidate();
        sectionPage.repaint();
    }

    private static String titleOf(String key) {
        for (String[] section : SECTIONS) {
            if (section[0].equals(key)) {
                return section[1];
            }
        }
        return "";
    }

    // ----------------------------------------------------------------- parts

    private JPanel buildTopBar() {
        menuButton.addActionListener(e -> toggleDrawer());

        sectionTitle.setFont(Theme.heading(22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        left.setOpaque(false);
        left.add(menuButton);
        left.add(sectionTitle);

        topBar.setBackground(Theme.TOMATO);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, INK));
        topBar.add(left, BorderLayout.WEST);
        return topBar;
    }

    private void buildDrawer() {
        drawer.setLayout(new BoxLayout(drawer, BoxLayout.Y_AXIS));
        drawer.setBackground(DARK);
        drawer.setBorder(new EmptyBorder(20, 14, 18, 14));
        drawer.setPreferredSize(new Dimension(260, 100));

        JLabel heading = new JLabel("Where to?");
        heading.setFont(Theme.handwritten(22));
        heading.setForeground(Theme.NOTE);
        heading.setBorder(new EmptyBorder(0, 6, 14, 0));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        drawer.add(heading);

        addNav("home", "Home", Theme.SURFACE, this::goHome);

        for (String[] section : SECTIONS) {
            String key = section[0];
            addNav(key, section[1], Theme.section(key), () -> openSection(key));
        }

        drawer.setVisible(false);
    }

    private void addNav(String key, String text, Color colour, Runnable action) {
        NavButton button = new NavButton(key, text, colour);
        button.addActionListener(e -> action.run());
        navButtons.add(button);
        drawer.add(button);
        drawer.add(Box.createVerticalStrut(8));
    }

    /** The three-line menu button. */
    private static final class Hamburger extends JButton {

        private boolean hover;
        private Color bars = INK;

        Hamburger() {
            setPreferredSize(new Dimension(44, 44));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setToolTipText("Menu");
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setBarColour(Color colour) {
            bars = colour;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            if (hover) {
                g.setColor(new Color(255, 255, 255, 70));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }

            g.setColor(bars);
            int x = (getWidth() - 24) / 2;
            int y = (getHeight() - 18) / 2;
            for (int i = 0; i < 3; i++) {
                g.fillRoundRect(x, y + i * 8, 24, 4, 4, 4);
            }

            g.dispose();
        }
    }

    /** One entry in the side menu, with a dot in the colour of its section. */
    private final class NavButton extends JButton {

        private final String key;
        private final Color colour;
        private boolean hover;

        NavButton(String key, String text, Color colour) {
            super(text);
            this.key = key;
            this.colour = colour;

            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(0, 44, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(232, 46));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        public Color getForeground() {
            // called by the button's constructor, before the fields are set
            if (key == null || colour == null) {
                return Theme.SURFACE;
            }
            return key.equals(currentKey)
                ? Theme.textOn(colour) : Theme.SURFACE;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            boolean selected = key.equals(currentKey);

            if (selected) {
                g.setColor(colour);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g.setColor(Theme.SURFACE);
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            } else if (hover) {
                g.setColor(new Color(74, 58, 50));
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }

            g.setColor(selected ? Theme.textOn(colour) : colour);
            g.fillOval(16, getHeight() / 2 - 7, 14, 14);
            g.setColor(selected ? Theme.INK : Theme.SURFACE);
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval(16, getHeight() / 2 - 7, 14, 14);

            g.dispose();
            super.paintComponent(graphics);
        }
    }
}