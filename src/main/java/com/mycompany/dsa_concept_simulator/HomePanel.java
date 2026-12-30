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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class HomePanel extends JPanel {

    HomePanel(String username, Consumer<String> opener) {
        super(new BorderLayout());

        Page page = new Page();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 48, 30, 48));

        page.add(buildIntro(username));
        page.add(Box.createVerticalStrut(12));
        page.add(new Board(opener));

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------- intro

    private JPanel buildIntro(String username) {
        JPanel intro = new JPanel(new BorderLayout(24, 0));
        intro.setOpaque(false);
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        Hello hello = new Hello("Hi, " + username + "!");

        JLabel title = new JLabel("Learn DSA by watching it move.");
        title.setFont(Theme.heading(36));
        title.setForeground(Theme.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        WrapLabel about = new WrapLabel(
            intro,
            "This is a small studio for data structures and algorithms. "
                + "Pick something below, watch it run one step at a time, "
                + "and when you feel ready, test yourself.",
            16, Font.PLAIN, Theme.INK, 330, 600
        );

        text.add(hello);
        text.add(Box.createVerticalStrut(2));
        text.add(title);
        text.add(Box.createVerticalStrut(10));
        text.add(about);
        text.add(Box.createVerticalGlue());

        // three stickers, each a little off from the others
        JPanel stickers = new JPanel();
        stickers.setOpaque(false);
        stickers.setLayout(new BoxLayout(stickers, BoxLayout.Y_AXIS));
        int[] shift = {0, 26, 8};
        Sticker[] all = {
            new Sticker("LEARN", "go through every step yourself", Theme.SAGE, -2.0),
            new Sticker("SIMULATE", "sit back and watch it play", Theme.MUSTARD, 1.6),
            new Sticker("TEST YOURSELF", "quiz yourself when ready", Theme.ROSE, -1.2)
        };
        for (int i = 0; i < all.length; i++) {
            all[i].setBorder(new EmptyBorder(0, shift[i], 0, 0));
            all[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            stickers.add(all[i]);
        }

        intro.add(text, BorderLayout.CENTER);
        intro.add(stickers, BorderLayout.EAST);
        return intro;
    }

    // ----------------------------------------------------------- inner parts

    /** The paper-coloured page. It is as wide as the window. */
    private static final class Page extends JPanel implements Scrollable {

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(Theme.PAPER);
            g.fillRect(0, 0, getWidth(), getHeight());
            Theme.paper(g, getWidth(), getHeight());
            g.dispose();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport
                && viewport.getHeight() > getPreferredSize().height;
        }
    }

    /** "Hi, name!" with a hand-drawn underline. */
    private static final class Hello extends JComponent {

        private final String text;

        Hello(String text) {
            this.text = text;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(320, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);
            g.setFont(Theme.handwritten(22));
            g.setColor(Theme.TOMATO);
            g.drawString(text, 2, 24);
            Theme.squiggle(g, 2, 34, g.getFontMetrics().stringWidth(text), Theme.MUSTARD);
            g.dispose();
        }
    }

    /** A wrapped text label that fits itself to the width of its owner. */
    private static final class WrapLabel extends JLabel {

        private final String raw;
        private int width;

        WrapLabel(JComponent owner, String raw, int size, int style,
                Color color, int padding, int maxWidth) {

            this.raw = raw;
            setFont(new Font("Segoe UI", style, size));
            setForeground(color);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setVerticalAlignment(SwingConstants.TOP);
            show(Math.min(420, maxWidth));

            owner.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    int fit = Math.min(owner.getWidth() - padding, maxWidth);
                    if (fit > 60 && fit != width) {
                        show(fit);
                    }
                }
            });
        }

        private void show(int fit) {
            width = fit;
            setText("<html>" + String.join("<br>", lines(raw, getFontMetrics(getFont()), fit)) + "</html>");
        }
    }

    private static List<String> lines(String text, FontMetrics metrics, int width) {
        List<String> result = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (String word : text.split(" ")) {
            String attempt = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.stringWidth(attempt) > width) {
                result.add(line.toString().replace("&", "&amp;"));
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(attempt);
            }
        }
        result.add(line.toString().replace("&", "&amp;"));
        return result;
    }

    /** A tilted label, like a sticker. */
    private static final class Sticker extends JComponent {

        private final String title;
        private final String note;
        private final Color fill;
        private final double angle;

        Sticker(String title, String note, Color fill, double angle) {
            this.title = title;
            this.note = note;
            this.fill = fill;
            this.angle = angle;
            setPreferredSize(new Dimension(290, 76));
            setMaximumSize(new Dimension(290, 76));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            Insets inset = getInsets();
            int w = getWidth() - inset.left - 24;
            int h = getHeight() - 16;
            g.rotate(Math.toRadians(angle), getWidth() / 2.0, getHeight() / 2.0);
            g.translate(inset.left + 8, 6);

            Theme.card(g, 0, 0, w, h, 16, fill);

            g.setColor(Theme.textOn(fill));
            g.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g.drawString(title, 16, 26);
            g.setFont(Theme.handwritten(14));
            g.drawString(note, 16, 46);
            g.dispose();
        }
    }

    // ---------------------------------------------------------------- board

    /** The coloured cards, placed a little unevenly on purpose. */
    private static final class Board extends JPanel {

        private final List<Piece> pieces = new ArrayList<>();

        private record Piece(JComponent component, double x, double y, double w, double h) {
        }

        Board(Consumer<String> opener) {
            super(null);
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(900, 540));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 640));

            String[][] sections = AppNavigator.SECTIONS;

            place(new Tile(
                "DSA VISUALIZER", sections[0][2], Theme.TOMATO, -1.0, true, "bars",
                () -> opener.accept(sections[0][0])), 0, 18, 480, 320);
            place(new Tile(
                sections[1][1], sections[1][2], Theme.MUSTARD, 1.5, false, "magnifier",
                () -> opener.accept(sections[1][0])), 515, 0, 245, 190);
            place(new Tile(
                sections[2][1], sections[2][2], Theme.SAGE, -1.2, false, "graph",
                () -> opener.accept(sections[2][0])), 785, 42, 245, 190);
            place(new Tile(
                sections[3][1], sections[3][2], Theme.ROSE, -0.8, false, "flag",
                () -> opener.accept(sections[3][0])), 515, 232, 245, 190);
            place(new Tile(
                sections[4][1], sections[4][2], Theme.PLUM, 1.1, false, "question",
                () -> opener.accept(sections[4][0])), 785, 274, 245, 190);
            place(new Note(
                "Tip: choose Learn if you want to click through each step "
                    + "yourself, or Simulate to just sit back and watch."),
                18, 372, 440, 124);
        }

        private void place(JComponent component, double x, double y, double w, double h) {
            pieces.add(new Piece(component, x, y, w, h));
            add(component);
        }

        @Override
        public void doLayout() {
            double scale = Math.max(0.78, Math.min(1.12, getWidth() / 1040.0));
            double left = Math.max(0, (getWidth() - 1040 * scale) / 2);

            for (Piece piece : pieces) {
                int margin = 16;
                piece.component().setBounds(
                    (int) (left + piece.x() * scale) - margin,
                    (int) (piece.y() * scale) - margin + 8,
                    (int) (piece.w() * scale) + 2 * margin,
                    (int) (piece.h() * scale) + 2 * margin
                );
            }
        }
    }

    /** A coloured, slightly tilted card you can click. */
    private static final class Tile extends JComponent {

        private final String title;
        private final String description;
        private final Color fill;
        private final double angle;
        private final boolean big;
        private final String doodle;
        private boolean hover;

        Tile(String title, String description, Color fill, double angle,
                boolean big, String doodle, Runnable action) {

            this.title = title;
            this.description = description;
            this.fill = fill;
            this.angle = angle;
            this.big = big;
            this.doodle = doodle;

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

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (contains(e.getPoint())) {
                        action.run();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            int margin = 16;
            int w = getWidth() - 2 * margin - Theme.SHADOW;
            int h = getHeight() - 2 * margin - Theme.SHADOW;

            g.rotate(Math.toRadians(angle), getWidth() / 2.0, getHeight() / 2.0);
            g.translate(margin, margin);
            if (hover) {
                g.translate(-3, -3);
            }

            Theme.card(g, 0, 0, w, h, 18, fill);

            Color text = Theme.textOn(fill);
            int pad = big ? 28 : 18;

            g.setColor(text);
            g.setFont(Theme.heading(big ? 32 : 21));
            g.drawString(title, pad, big ? 56 : 40);

            g.setFont(new Font("Segoe UI", Font.PLAIN, big ? 16 : 13));
            FontMetrics metrics = g.getFontMetrics();
            int y = big ? 90 : 62;
            int textWidth = big ? (int) (w * 0.5) : w - 2 * pad;
            for (String line : HomePanel.lines(description, metrics, textWidth)) {
                g.drawString(line.replace("&amp;", "&"), pad, y);
                y += big ? 24 : 18;
            }

            g.setFont(Theme.handwritten(big ? 20 : 16));
            g.drawString("Open  \u2192", pad, h - (big ? 26 : 16));

            int doodleWidth = big ? 190 : 84;
            int doodleHeight = big ? 150 : 62;
            int dx = w - doodleWidth - (big ? 34 : 18);
            int dy = h - doodleHeight - (big ? 30 : 16);

            switch (doodle) {
                case "bars" -> Doodles.bars(g, dx, dy, doodleWidth, doodleHeight);
                case "magnifier" -> Doodles.magnifier(g, dx, dy, doodleWidth, doodleHeight);
                case "graph" -> Doodles.graph(g, dx, dy, doodleWidth, doodleHeight);
                case "flag" -> Doodles.flag(g, dx, dy, doodleWidth, doodleHeight);
                default -> Doodles.question(g, dx, dy, doodleWidth, doodleHeight);
            }

            g.dispose();
        }
    }

    /** A sticky note with a piece of tape. */
    private static final class Note extends JComponent {

        private final String text;

        Note(String text) {
            this.text = text;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            int margin = 16;
            int w = getWidth() - 2 * margin - Theme.SHADOW;
            int h = getHeight() - 2 * margin - Theme.SHADOW;

            AffineTransform old = g.getTransform();
            g.rotate(Math.toRadians(0.9), getWidth() / 2.0, getHeight() / 2.0);
            g.translate(margin, margin);

            Theme.card(g, 0, 0, w, h, 6, Theme.NOTE);

            g.setColor(new Color(232, 156, 146, 200));
            g.fillRect(w / 2 - 36, -9, 72, 20);
            g.setColor(Theme.INK);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRect(w / 2 - 36, -9, 72, 20);

            g.setColor(Theme.INK);
            g.setFont(Theme.handwritten(17));
            FontMetrics metrics = g.getFontMetrics();
            int y = 42;
            for (String line : HomePanel.lines(text, metrics, w - 40)) {
                g.drawString(line.replace("&amp;", "&"), 20, y);
                y += 25;
            }

            g.setTransform(old);
            g.dispose();
        }
    }
}