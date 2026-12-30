package com.mycompany.dsa_concept_simulator;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;

public class Main extends JFrame {

    static final Color BG = Theme.PAPER;
    static final Color BOX = Theme.BOX;
    static final Color ACTIVE = Theme.ACTIVE;
    static final Color DONE = Theme.DONE;
    static final Color BAD = Theme.BAD;
    static final Color INK = Theme.INK;
    static final Color LINE = Theme.LINE;
    static final Color SOFT = Theme.SOFT;
    static final Color PANEL = Theme.SURFACE;
    static final Color ACCENT = Theme.PRIMARY;

    static final String[][] TOPICS = {
        {"Dijkstra", "Shortest path: visit the nearest unvisited node and relax its links. O((V+E) log V)"},
        {"Kruskal", "Minimum spanning tree: take cheapest edges that form no cycle. O(E log E)"},
        {"Prim", "Minimum spanning tree: repeatedly select the cheapest edge connecting a new vertex. O(E log V)"},
        {"Bubble Sort", "Swap neighbours that are in the wrong order. O(n²)"},
        {"Selection Sort", "Pick the smallest remaining item and place it next. O(n²)"},
        {"Insertion Sort", "Insert each item into the sorted left part. O(n²)"},
        {"Merge Sort", "Divide in halves, sort them, merge. O(n log n)"},
        {"Quick Sort", "Partition around a pivot. Average O(n log n), worst O(n²)"},
        {"Linear Search", "Check items one by one. O(n)"},
        {"Binary Search", "Halve a sorted range each time. O(log n)"},
        {"Stack", "Last In, First Out. Push and pop are O(1)"},
        {"Queue", "First In, First Out. Enqueue and dequeue are O(1)"},
        {"Linked List", "Nodes joined by next pointers. Head insert O(1), search O(n)"},
        {"Binary Search Tree", "Insert, search, delete and traverse nodes in a binary search tree."},
        {"Hashing", "Store keys with a hash function and solve collisions four ways. Average O(1)"}
    };

    record Step(String text, Consumer<Graphics2D> draw) { }
    record Link(int a, int b, int cost) { }

    static final int[][] POS = {
        {90, 170}, {270, 80}, {270, 290}, {470, 80},
        {470, 290}, {660, 170}, {660, 340}, {850, 250}
    };

    static final Link[] LINKS = {
        new Link(0, 1, 4), new Link(0, 2, 3), new Link(1, 2, 2),
        new Link(1, 3, 5), new Link(2, 4, 4), new Link(3, 4, 2),
        new Link(3, 5, 3), new Link(4, 5, 2), new Link(4, 6, 3),
        new Link(5, 7, 4), new Link(6, 7, 2)
    };

    private final MyLinkedList<Step> steps = new MyLinkedList<>();
    private final MyStack<Integer> stack = new MyStack<>();
    private final MyQueue<Integer> queue = new MyQueue<>();
    private final MyLinkedList<Integer> list = new MyLinkedList<>();

    private int pos;
    private final JProgressBar progress = new JProgressBar();

    java.util.function.Supplier<String[][]> table;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    
    JPanel controls = new JPanel();

    private final JLabel title = new JLabel();
    private final JLabel counter = new JLabel();
    private final JLabel banner = new JLabel();
    private final JLabel complexity = new JLabel("Complexity: —");

    private final JTextArea explain = new JTextArea(3, 60);
    private final JSlider speed = new JSlider(1, 10, 4);

    private enum Mode { LEARN, SIMULATE }

    private Mode mode = Mode.LEARN;
    private String currentComplexity = "—";

    private JButton learnButton;
    private JButton simulateButton;
    private JButton prevButton;
    private JButton nextButton;
    private JButton pauseButton;
    private JPanel learnControls;
    private JPanel simulateControls;
private final javax.swing.Timer timer =
    new javax.swing.Timer(1000, e -> move(1));

    private final JPanel canvas = new JPanel() {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            double scale = Math.min(
                getWidth() / 1000.0,
                getHeight() / 420.0
            );

            g.translate(
                (getWidth() - 1000 * scale) / 2,
                (getHeight() - 420 * scale) / 2
            );
            g.scale(scale, scale);

            if (!steps.isEmpty()) {
                steps.get(pos).draw().accept(g);
            }

            g.dispose();
        }
    };

    static class Flat extends JButton {

        private static final int SHADOW = 3;

        Flat(String text, Color base) {
            super(text);
            setBackground(base);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(
                8, 22, 8 + SHADOW, 22 + SHADOW
            ));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        /** Outlined buttons have a white or cream background. */
        private boolean isLight() {
            Color background = getBackground();
            return Color.WHITE.equals(background)
                || Theme.SURFACE.equals(background);
        }

        @Override
        public Color getForeground() {
            return isLight() ? INK : Theme.textOn(getBackground());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.quality(g);

            boolean light = isLight();
            boolean hover = isEnabled() && getModel().isRollover();
            boolean pressed = isEnabled() && getModel().isArmed();

            if (!isEnabled()) {
                g.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.45f
                ));
            }

            int w = getWidth() - SHADOW;
            int h = getHeight() - SHADOW;
            int arc = 14;

            if (!pressed) {
                g.setColor(INK);
                g.fillRoundRect(SHADOW, SHADOW, w, h, arc, arc);
            }

            int shift = pressed ? SHADOW : 0;
            g.translate(shift, shift);

            g.setColor(
                !hover ? getBackground()
                    : light ? Theme.TINT
                    : Theme.isLight(getBackground())
                        ? getBackground().brighter()
                        : getBackground().brighter()
            );
            g.fillRoundRect(0, 0, w, h, arc, arc);

            g.setColor(INK);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, w - 2, h - 2, arc, arc);

            g.dispose();

            Graphics2D text = (Graphics2D) graphics.create();
            text.translate(shift, shift);
            super.paintComponent(text);
            text.dispose();
        }
    }

    public Main() {
        super("DSA Learning through Simulations");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 760);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);

        // The cards sit a little unevenly, like pieces of paper on a desk.
        JPanel menu = panel(new GridLayout(3, 5, 14, 14) {
            @Override
            public void layoutContainer(Container parent) {
                super.layoutContainer(parent);
                Component[] cards = parent.getComponents();
                for (int i = 0; i < cards.length; i++) {
                    int dy = ((i * 37) % 13) - 6;
                    int dx = ((i * 17) % 7) - 3;
                    Rectangle r = cards[i].getBounds();
                    cards[i].setBounds(r.x + dx, r.y + dy, r.width, r.height - 6);
                }
            }
        }, BG);
        menu.setPreferredSize(new Dimension(920, 390));

        String[] order = {
            "Bubble Sort", "Selection Sort", "Insertion Sort",
            "Merge Sort", "Quick Sort",
            "Linear Search", "Binary Search",
            "Dijkstra", "Prim", "Kruskal",
            "Linked List", "Stack", "Queue",
            "Binary Search Tree", "Hashing"
        };

        for (int i = 0; i < order.length; i++) {
            for (String[] topic : TOPICS) {
                if (!topic[0].equals(order[i])) {
                    continue;
                }

                JButton card = button(topic[0], () -> open(topic[0], topic[1]));
                card.setName("card");
                card.setBackground(
                    i < 5 ? Theme.TOMATO : i < 10 ? Theme.MUSTARD : Theme.SAGE
                );
                card.setFont(Theme.heading(16));
                String[] words = topic[0].split(" ");
                if (words.length >= 3) {
                    card.setText(
                        "<html><center>" + words[0] + " " + words[1]
                            + "<br>" + words[2] + "</center></html>"
                    );
                }
                card.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 12));
                menu.add(card);
            }
        }

        // The topic grid shrinks with the window (for example when the side
        // menu is open) instead of collapsing into tiny buttons.
        JPanel center = new JPanel(null) {
            @Override
            public void doLayout() {
                int w = Math.max(0, Math.min(920, getWidth() - 40));
                int h = Math.max(0, Math.min(390, getHeight() - 20));
                menu.setBounds(
                    (getWidth() - w) / 2, (getHeight() - h) / 2, w, h
                );
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                Theme.paper(g, getWidth(), getHeight());
                g.dispose();
            }
        };
        center.setBackground(BG);
        center.add(menu);

        JLabel heading = new JLabel(
            "<html><center>"
            + "<span style='font-size:22px;font-family:Georgia,serif'>DSA VISUALIZER</span>"
            + "<br><span style='font-size:11px;font-weight:normal'>"
            + "Choose a topic, then Learn it step by step or Simulate it"
            + "</span></center></html>"
        );
        heading.setForeground(INK);
        heading.setOpaque(true);
        heading.setBackground(Theme.SURFACE);
        heading.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, INK),
            BorderFactory.createEmptyBorder(20, 40, 18, 40)
        ));
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel home = panel(new BorderLayout(), BG);
        JLabel legend = new JLabel(
            "<html><center>"
            + "<font color='#d95d39'>&#9632;</font> Sorting &nbsp;&nbsp;&nbsp;"
            + "<font color='#eeb136'>&#9632;</font> Searching and graph algorithms &nbsp;&nbsp;&nbsp;"
            + "<font color='#96b880'>&#9632;</font> Data structures"
            + "</center></html>"
        );
        legend.setForeground(INK);
        legend.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        legend.setHorizontalAlignment(SwingConstants.CENTER);
        legend.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        home.add(heading, BorderLayout.NORTH);
        home.add(center);
        home.add(legend, BorderLayout.SOUTH);

        JPanel barLeft = panel(new FlowLayout(FlowLayout.LEFT, 14, 10), PANEL);
        barLeft.add(button("← Menu", () -> {
            timer.stop();
            cards.show(root, "home");
        }));

        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(INK);
        barLeft.add(title);

        learnButton = button("Learn", () -> setMode(Mode.LEARN));
        simulateButton = button("Simulate", () -> setMode(Mode.SIMULATE));

        JLabel modeLabel = new JLabel("Mode:");
        modeLabel.setForeground(INK);
        modeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel barRight = panel(new FlowLayout(FlowLayout.RIGHT, 8, 10), PANEL);
        barRight.add(modeLabel);
        barRight.add(learnButton);
        barRight.add(simulateButton);

        JPanel bar = panel(new BorderLayout(), PANEL);
        bar.add(barLeft, BorderLayout.WEST);
        bar.add(barRight, BorderLayout.EAST);

        controls.setBackground(PANEL);
        JPanel top = panel(new BorderLayout(), PANEL);
        top.add(bar, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);

        JPanel player = panel(new FlowLayout(FlowLayout.CENTER, 14, 10), PANEL);

        prevButton = button("◀ Previous", () -> {
            timer.stop();
            move(-1);
        });
        nextButton = button("Next ▶", () -> {
            timer.stop();
            move(1);
        });

        learnControls = panel(new FlowLayout(FlowLayout.CENTER, 8, 0), PANEL);
        learnControls.add(prevButton);
        learnControls.add(nextButton);

        pauseButton = button("Pause", this::togglePause);

        JLabel speedLabel = new JLabel("Speed");
        speedLabel.setForeground(INK);
        counter.setForeground(INK);
        speed.setOpaque(false);

        simulateControls = panel(new FlowLayout(FlowLayout.CENTER, 8, 0), PANEL);
        simulateControls.add(pauseButton);
        simulateControls.add(speedLabel);
        simulateControls.add(speed);

        player.add(learnControls);
        player.add(simulateControls);
        player.add(counter);

        speed.addChangeListener(e -> timer.setDelay(8000 / speed.getValue()));
        timer.setDelay(2000);

        explain.setEditable(false);
        explain.setLineWrap(true);
        explain.setWrapStyleWord(true);
        explain.setFont(new Font("Segoe UI", Font.BOLD, 19));
        explain.setBackground(SOFT);
        explain.setForeground(INK);
        explain.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 8, 0, 0, ACTIVE),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        complexity.setForeground(INK);
        complexity.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        complexity.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        JPanel explanationArea = panel(new BorderLayout(), PANEL);
        explanationArea.add(complexity, BorderLayout.NORTH);
        explanationArea.add(explain, BorderLayout.CENTER);

        JPanel bottom = panel(new BorderLayout(), PANEL);

        banner.setFont(new Font("Segoe UI", Font.BOLD, 15));
        banner.setOpaque(true);
        banner.setBackground(Theme.PRIMARY_DARK);
        banner.setForeground(Color.WHITE);
        banner.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));

        bottom.add(banner, BorderLayout.NORTH);
        bottom.add(explanationArea, BorderLayout.CENTER);
        bottom.add(player, BorderLayout.SOUTH);

        progress.setPreferredSize(new Dimension(180, 8));
        progress.setForeground(ACCENT);
        progress.setBorderPainted(false);
        player.add(progress);

        canvas.setBackground(Theme.SURFACE);

        JPanel sim = panel(new BorderLayout(), BG);
        sim.add(top, BorderLayout.NORTH);
        sim.add(canvas);
        sim.add(bottom, BorderLayout.SOUTH);

        root.add(home, "home");
        root.add(sim, "sim");
        add(root);
    }

    private static JPanel panel(LayoutManager manager, Color color) {
        JPanel p = new JPanel(manager);
        p.setBackground(color);
        return p;
    }

    JButton button(String text, Runnable action) {
        JButton b = new Flat(text, ACCENT);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    this, "Please enter a valid number.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE
                );
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                    this, "Invalid input: " + ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE
                );
            }
        });
        return b;
    }

    private void open(String name, String info) {
        timer.stop();
        stack.clear();
        queue.clear();
        list.clear();
        steps.clear();
        pos = 0;
        currentComplexity = complexityFor(name);
        controls.removeAll();
        title.setText(name);

        JTextField in = new JTextField(22);
        controls.add(new JLabel("Input:"));
        controls.add(in);

        switch (name) {
            case "Dijkstra" -> {
                in.setText("A H");
                run("Start", () -> new Dijkstra(this).run(in.getText()));
            }
            case "Kruskal" -> {
                in.setVisible(false);
                controls.remove(0);
                run("Start", () -> new Kruskal(this).run());
            }
            case "Prim" -> {
                in.setText("A");
                run("Start", () -> new Prim(this).run(in.getText()));
            }
            case "Binary Search Tree" -> {
                in.setText("50");
                BST bst = new BST(this);
                controls.add(button("Insert", () -> bstValue(in, bst::insert)));
                controls.add(button("Search", () -> bstValue(in, bst::search)));
                controls.add(button("Delete", () -> bstValue(in, bst::delete)));
                controls.add(button("Show Traversals", () -> batch(bst::showTraversals)));
                controls.add(button("Tree Information", () -> batch(bst::showInformation)));
                controls.add(button("Clear Tree", () -> batch(bst::clear)));
            }
            case "Hashing" -> {
                in.setText("50 700 76 85 92 73 101");
                in.setColumns(17);
                in.setCaretPosition(0);

                JTextField size = new JTextField("7", 3);
                controls.add(new JLabel("Table size:"));
                controls.add(size);

                Color[] colours = {
                    Theme.TOMATO, Theme.MUSTARD, Theme.SAGE, Theme.ROSE
                };
                for (Hashing.Technique technique : Hashing.Technique.values()) {
                    run(technique.button, () ->
                        new Hashing(this).run(technique, in.getText(), size.getText())
                    );
                    controls.getComponent(controls.getComponentCount() - 1)
                        .setBackground(colours[technique.ordinal()]);
                }
            }
            case "Stack" -> {
                in.setText("10");
                ops(in, "Push", "Pop", "Peek");
            }
            case "Queue" -> {
                in.setText("10");
                ops(in, "Enqueue", "Dequeue");
            }
            case "Linked List" -> {
                in.setText("10");
                ops(in, "Insert Head", "Insert Tail", "Delete", "Search");
            }
            default -> {
                in.setText("38 27 43 3 9 82 10");
                JTextField key = new JTextField("43", 4);
                if (name.endsWith("Search")) {
                    controls.add(new JLabel("Find:"));
                    controls.add(key);
                }
                run("Start", () -> arrays(name, in.getText(), key.getText()));
            }
        }

        for (Component c : controls.getComponents()) {
            if (c instanceof JLabel) {
                c.setForeground(INK);
            }
            if (c instanceof JTextField field) {
                field.setFont(new Font("Monospaced", Font.BOLD, 15));
                field.setBackground(SOFT);
                field.setForeground(INK);
                field.setCaretColor(INK);
                field.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            }
        }

        explain.setText(info);
        complexity.setText("Complexity: " + currentComplexity);
        counter.setText("");
        progress.setValue(0);
        applyMode();

        cards.show(root, "sim");
        controls.revalidate();
        controls.repaint();
        repaint();
    }

    private String complexityFor(String name) {
        return switch (name) {
            case "Bubble Sort" ->
                "Best O(n) | Average O(n²) | Worst O(n²) | Space O(1)";
            case "Selection Sort" ->
                "Best O(n²) | Average O(n²) | Worst O(n²) | Space O(1)";
            case "Insertion Sort" ->
                "Best O(n) | Average O(n²) | Worst O(n²) | Space O(1)";
            case "Merge Sort" ->
                "Best/Average/Worst O(n log n) | Space O(n)";
            case "Quick Sort" ->
                "Best/Average O(n log n) | Worst O(n²) | Space O(log n) average";
            case "Linear Search" ->
                "Best O(1) | Average O(n) | Worst O(n) | Space O(1)";
            case "Binary Search" ->
                "Best O(1) | Average/Worst O(log n) | Space O(1)";
            case "Dijkstra" ->
                "Best/Average/Worst O((V + E) log V) | Space O(V + E)";
            case "Prim" ->
                "Best/Average/Worst O(E log V) | Space O(V + E)";
            case "Kruskal" ->
                "Best/Average/Worst O(E log E) | Space O(V)";
            case "Stack", "Queue" ->
                "Push/pop or enqueue/dequeue O(1) | Space O(n)";
            case "Linked List" ->
                "Head insert O(1) | Search/delete O(n) | Space O(n)";
            case "Binary Search Tree" ->
                "Average operation O(log n) | Worst O(n) | Space O(n)";
            case "Hashing" ->
                "Average insert/search O(1) | Worst O(n) | Space O(m + n)";
            default -> "See module description";
        };
    }

    /** Clears the old steps, builds a fresh set, then shows or plays it. */
    private void batch(Runnable build) {
        timer.stop();
        steps.clear();
        pos = 0;
        canvas.repaint();

        try {
            build.run();
        } finally {
            move(0);
            autoPlay();
        }
    }

    private void run(String label, Runnable build) {
        controls.add(button(label, () -> batch(build)));
    }

    /** Validates the number first so a typo does not wipe the current picture. */
    private void bstValue(JTextField in, Consumer<String> operation) {
        String text = in.getText();
        Integer.parseInt(text.trim());
        batch(() -> operation.accept(text));
    }

    private void setMode(Mode newMode) {
        if (mode == newMode) {
            return;
        }

        mode = newMode;
        timer.stop();
        applyMode();
        autoPlay();
    }

    private void applyMode() {
        boolean learn = mode == Mode.LEARN;

        learnButton.setBackground(learn ? ACCENT : Color.WHITE);
        simulateButton.setBackground(learn ? Color.WHITE : ACCENT);
        learnControls.setVisible(learn);
        simulateControls.setVisible(!learn);

        if (steps.isEmpty()) {
            banner.setText(
                learn
                    ? "ABOUT THIS TOPIC  |  LEARN: start it above, then press Next ▶ for each step"
                    : "ABOUT THIS TOPIC  |  SIMULATE: start it above and it plays automatically"
            );
        }

        syncControls();
        learnControls.getParent().revalidate();
        learnControls.getParent().repaint();
    }

    private void autoPlay() {
        if (mode == Mode.SIMULATE
                && !steps.isEmpty()
                && pos < steps.size() - 1) {
            timer.start();
        }
        syncControls();
    }

    private void togglePause() {
        if (timer.isRunning()) {
            timer.stop();
        } else if (!steps.isEmpty() && pos < steps.size() - 1) {
            timer.start();
        }
        syncControls();
    }

    private void syncControls() {
        boolean has = !steps.isEmpty();
        boolean atEnd = !has || pos >= steps.size() - 1;

        prevButton.setEnabled(has && pos > 0);
        nextButton.setEnabled(!atEnd);
        pauseButton.setEnabled(!atEnd);
        pauseButton.setText(
            timer.isRunning() ? "Pause" : has && atEnd ? "Finished" : "Resume"
        );
    }

    /** Shows the list of topics (used when the Visualizer is opened). */
    void showMenu() {
        timer.stop();
        cards.show(root, "home");
        syncControls();
    }

    /** Called when the person leaves the Visualizer. */
    void pausePlayback() {
        timer.stop();
        syncControls();
    }

    private void ops(JTextField in, String... names) {
        for (String op : names) {
            run(op, () -> structure(op, in.getText()));
        }
    }

    void resetSteps() {
        timer.stop();
        steps.clear();
        pos = 0;
        canvas.repaint();
        explain.setText("");
        banner.setText("SIMULATION RESET");
        counter.setText("Step 0 / 0");
        progress.setValue(0);
        syncControls();
    }

  void move(int by) {
    if (steps.isEmpty()) {
        canvas.repaint();
        syncControls();
        return;
    }

    pos = Math.max(0, Math.min(steps.size() - 1, pos + by));

    if (pos == steps.size() - 1) {
        timer.stop();
    }

    banner.setText(
        "WHAT IS HAPPENING  |  Step " + (pos + 1) + " of " + steps.size()
    );
    explain.setText(steps.get(pos).text());
    counter.setText("Step " + (pos + 1) + " / " + steps.size());
    progress.setMaximum(steps.size());
    progress.setValue(pos + 1);

    syncControls();
    canvas.repaint();
}

    void step(String text, Consumer<Graphics2D> draw) {
        steps.addLast(new Step(text, draw));
    }

    static void box(Graphics2D g, int x, int y, int w, int h, Object value, Color c) {
        g.setColor(c);
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setColor(Color.WHITE);
        String s = String.valueOf(value);
        g.drawString(
            s,
            x + (w - g.getFontMetrics().stringWidth(s)) / 2,
            y + h / 2 + 5
        );
    }

    static void circle(Graphics2D g, int x, int y, String name, Color c) {
        g.setColor(c);
        g.fillOval(x - 24, y - 24, 48, 48);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3));
        g.drawOval(x - 21, y - 21, 42, 42);
        g.drawString(
            name,
            x - g.getFontMetrics().stringWidth(name) / 2,
            y + 5
        );
    }

    static void write(Graphics2D g, String s, int x, int y) {
        g.setColor(INK);
        g.drawString(s, x, y);
    }

    void bars(String text, int[] source, int x, int y, int from, int to) {
        int[] a = source.clone();

        step(text, g -> {
            int max = 1;
            for (int v : a) {
                max = Math.max(max, v);
            }

            String[] labels = {"Not processed", "In focus", "Sorted / in range"};
            Color[] keys = {BOX, ACTIVE, DONE};

            for (int k = 0; k < 3; k++) {
                g.setColor(keys[k]);
                g.fillOval(50 + k * 190, 14, 13, 13);
                write(g, labels[k], 70 + k * 190, 26);
            }

            g.setColor(LINE);
            g.fillRect(40, 312, 930, 2);

            for (int i = 0; i < a.length; i++) {
                int h = 30 + (int) (220L * a[i] / max);
                box(
                    g, 50 + i * 75, 310 - h, 60, h, a[i],
                    i == x || i == y ? ACTIVE
                        : i >= from && i < to ? DONE : BOX
                );
                write(g, "[" + i + "]", 68 + i * 75, 335);

                if (i == x || i == y) {
                    g.setColor(ACTIVE);
                    g.fillPolygon(
                        new int[]{80 + i * 75, 70 + i * 75, 90 + i * 75},
                        new int[]{346, 362, 362},
                        3
                    );
                }
            }
        });
    }

    private void arrays(String name, String input, String key) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("enter at least one number");
        }

        String[] parts = trimmed.split("[,\\s]+");
        int n = parts.length;
        int[] a = new int[n];
        boolean outOfRange = false;

        for (int i = 0; i < n; i++) {
            a[i] = Integer.parseInt(parts[i]);
            outOfRange |= a[i] < 0 || a[i] > 9999;
        }

        if (n > 12 || outOfRange) {
            throw new IllegalArgumentException("enter up to 12 numbers from 0 to 9999");
        }

        if (name.endsWith("Search")) {
            Searching searching = new Searching(this);
            int target = Integer.parseInt(key.trim());

            if (name.startsWith("Linear")) {
                searching.linearSearch(a, target);
            } else {
                searching.binarySearch(a, target);
            }
            return;
        }

        bars(
            "This is your starting array.\n"
                + "Orange = items being looked at now. Green = sorted part or current range.",
            a, -1, -1, 0, 0
        );

        Sorting sorting = new Sorting(this);
        switch (name) {
            case "Bubble Sort" -> sorting.bubbleSort(a);
            case "Selection Sort" -> sorting.selectionSort(a);
            case "Insertion Sort" -> sorting.insertionSort(a);
            case "Merge Sort" -> sorting.mergeSort(a);
            default -> sorting.quickSort(a);
        }

        bars("Finished!\nThe whole array is now sorted from smallest to largest.",
            a, -1, -1, 0, n);
    }

    static String node(int i) {
        return String.valueOf((char) ('A' + i));
    }

    void graph(
            String text,
            String[] tags,
            MyLinkedList<Link> chosen,
            Link current,
            Color currentColor) {

        String[] t = tags.clone();
        boolean[] picked = new boolean[LINKS.length];

        for (int i = 0; i < LINKS.length; i++) {
            picked[i] = chosen.contains(LINKS[i]);
        }

        String[][] rows = table.get();

        step(text, g -> {
            drawTable(g, rows);
            g.scale(0.68, 0.68);

            for (int k = 0; k < LINKS.length; k++) {
                Link link = LINKS[k];
                int[] a = POS[link.a()];
                int[] b = POS[link.b()];

                g.setColor(
                    link.equals(current) ? currentColor
                        : picked[k] ? DONE : LINE
                );
                g.setStroke(new BasicStroke(
                    link.equals(current) || picked[k] ? 6 : 2
                ));
                g.drawLine(a[0], a[1], b[0], b[1]);

                write(g, "" + link.cost(),
                    (a[0] + b[0]) / 2, (a[1] + b[1]) / 2 - 8);
            }

            for (int i = 0; i < POS.length; i++) {
                circle(
                    g, POS[i][0], POS[i][1], node(i),
                    rows[0][1].equals("Status")
                        && rows[i + 1][1].equals("Permanent") ? DONE : BOX
                );
                write(g, t[i], POS[i][0] - 22, POS[i][1] + 40);
            }
        });
    }

    private static void drawTable(Graphics2D g, String[][] rows) {
        int width = 360 / rows[0].length;
        g.setStroke(new BasicStroke(1));

        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                int x = 630 + c * width;
                int y = 20 + r * 27;
                String value = rows[r][c];

                g.setColor(
                    r == 0 ? ACCENT
                        : value.equals("Permanent") || value.equals("Accepted")
                            ? new Color(226, 240, 214)
                        : value.equals("Rejected")
                            ? new Color(246, 221, 214)
                        : value.equals("Checking")
                            ? new Color(250, 235, 205)
                        : Color.WHITE
                );
                g.fillRect(x, y, width, 27);
                g.setColor(LINE);
                g.drawRect(x, y, width, 27);
                g.setColor(r == 0 ? Color.WHITE : INK);
                g.drawString(
                    value,
                    x + (width - g.getFontMetrics().stringWidth(value)) / 2,
                    y + 19
                );
            }
        }
    }

    private void picture(String text, int mark) {
        String kind = title.getText();
        int[] values = new int[count()];

        for (int i = 0; i < values.length; i++) {
            values[i] = kind.equals("Stack") ? stack.get(i)
                : kind.equals("Queue") ? queue.get(i)
                : list.get(i);
        }

        step(text, g -> {
            if (values.length == 0) {
                write(g, kind + " is empty (null)", 400, 200);
            }

            for (int i = 0; i < values.length; i++) {
                Color color = i == mark ? ACTIVE : BOX;

                if (kind.equals("Stack")) {
                    box(g, 400, 340 - i * 40, 150, 35, values[i], color);
                    if (i == values.length - 1) {
                        write(g, "← TOP", 570, 363 - i * 40);
                    }
                } else {
                    int x = 40 + i * 115;
                    box(g, x, 180, 80, 55, values[i], color);

                    if (i == 0) {
                        write(g, kind.equals("Queue") ? "FRONT" : "HEAD", x + 15, 165);
                    }
                    if (i == values.length - 1) {
                        write(g, kind.equals("Queue") ? "REAR" : "TAIL", x + 20, 260);
                    }
                    if (kind.equals("Linked List")) {
                        write(g, i == values.length - 1 ? "→ null" : "→", x + 88, 212);
                    }
                }
            }
        });
    }

    private void structure(String op, String input) {
        boolean removes = op.equals("Pop") || op.equals("Dequeue") || op.equals("Peek");
        int value = removes ? 0 : Integer.parseInt(input.trim());
        boolean adds = op.equals("Push") || op.equals("Enqueue") || op.startsWith("Insert");

        if (adds && count() == 8) {
            picture("Full: this demo holds 8 items (overflow).", -1);
            return;
        }
        if (removes && count() == 0) {
            picture("Underflow: there is nothing to " + op.toLowerCase() + ".", -1);
            return;
        }

        switch (op) {
            case "Push" -> {
                picture("We want to push " + value + ".\nA stack only adds items at the TOP.", -1);
                stack.push(value);
                picture("Pushed " + value + " on the top.\nIt will be the first one to come out (Last In, First Out).",
                    count() - 1);
            }
            case "Enqueue" -> {
                picture("We want to enqueue " + value + ".\nA queue only adds items at the REAR.", -1);
                queue.enqueue(value);
                picture("Enqueued " + value + " at the rear.\nIt waits until everyone ahead of it has left (First In, First Out).",
                    count() - 1);
            }
            case "Pop" -> {
                picture("The top item leaves first (LIFO).", count() - 1);
                int removed = stack.pop();
                picture("Popped " + removed + ".\nThe item below it is now the top.", -1);
            }
            case "Peek" -> picture("Top item is " + stack.peek() + " (not removed).", count() - 1);
            case "Dequeue" -> {
                picture("The front item leaves first (FIFO).", 0);
                int removed = queue.dequeue();
                picture("Dequeued " + removed + ".\nThe next item is now at the front.", -1);
            }
            case "Insert Head" -> {
                picture("Create node " + value + " and point its next to the current head.", -1);
                list.addFirst(value);
                picture("Move HEAD to the new node " + value + ".\nInsertion at the head needs no traversal.", 0);
            }
            case "Insert Tail" -> {
                picture("Create node " + value + ". Walk from HEAD to the last node.", -1);
                for (int i = 0; i < list.size(); i++) {
                    picture("Visit node " + list.get(i) + ".\nFollow its next pointer to move forward.", i);
                }
                list.addLast(value);
                picture("Point the last node's next to " + value + ".\nThe new node is now the tail.", count() - 1);
            }
            default -> {
                for (int i = 0; i < list.size(); i++) {
                    picture("Is this node " + value + "?", i);
                    if (list.get(i) != value) {
                        continue;
                    }
                    if (op.equals("Search")) {
                        picture("Found " + value + " at position " + i, i);
                        return;
                    }
                    list.removeAt(i);
                    picture("Previous node (or HEAD) now skips it. " + value + " is deleted.", -1);
                    return;
                }
                picture(value + " is not in the list.", -1);
            }
        }
    }

    private int count() {
        return switch (title.getText()) {
            case "Stack" -> stack.size();
            case "Queue" -> queue.size();
            default -> list.size();
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}