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
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AlgorithmRace extends JPanel {

    private static final String[] ALGORITHMS = {
        "Bubble Sort", "Selection Sort", "Insertion Sort",
        "Merge Sort", "Quick Sort"
    };

    /** How each algorithm works, in plain words. */
    private static final String[] IDEAS = {
        "Swaps neighbours that are in the wrong order, again and again.",
        "Finds the smallest number and puts it at the front.",
        "Takes each number and slides it into its place on the left.",
        "Splits the numbers in halves, sorts them, then merges them.",
        "Picks a pivot, then moves smaller numbers to its left."
    };

    /** best, average, worst, space */
    private static final String[][] COMPLEXITY = {
        {"O(n)", "O(n²)", "O(n²)", "O(1)"},
        {"O(n²)", "O(n²)", "O(n²)", "O(1)"},
        {"O(n)", "O(n²)", "O(n²)", "O(1)"},
        {"O(n log n)", "O(n log n)", "O(n log n)", "O(n)"},
        {"O(n log n)", "O(n log n)", "O(n²)", "O(log n)"}
    };

    private static final Color[] COLORS = {
        Theme.TOMATO, Theme.MUSTARD, Theme.SAGE, Theme.ROSE, Theme.PLUM
    };

    private static final int MAX_NUMBERS = 12;

    private static final int PLAIN = 0;
    private static final int COMPARE = 1;
    private static final int SWAP = 2;
    private static final int DONE = 3;

    private static final Set<Integer> LEFT_COLUMNS = Set.of(1);
    private static final Set<Integer> NO_WRAP = Set.of();

    /** One picture of the numbers while they are being sorted. */
    private record Frame(
            int[] values, int a, int b, int kind,
            long comparisons, long swaps, String text) {
    }

    // ------------------------------------------------------------------ UI

    private final JTextField input = new JTextField("38 27 43 3 9 82 10", 24);
    private final JButton startButton = new Main.Flat("Start Race", Theme.ROSE);
    private final JSlider speed = new JSlider(1, 10, 4);
    private final JLabel status = new JLabel();

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[] {
            "Place", "Algorithm", "Comparisons", "Swaps / Moves",
            "Total Steps", "Avg. Time (µs)", "Best", "Average", "Worst", "Space"
        },
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = ResultTable.create(
        model, LEFT_COLUMNS, NO_WRAP, 60, 140, 105, 105, 90, 115, 100, 100, 100, 80
    );
    private final JScrollPane tableScroll = ResultTable.wrap(table, NO_WRAP);
    private final JLabel summary = new JLabel(" ");

    private final CardLayout views = new CardLayout();
    private final JPanel center = new JPanel(views);

    private final List<Racer> racers = new ArrayList<>();
    private final javax.swing.Timer timer = new javax.swing.Timer(400, e -> tick());
    private int placed;

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.paper(g, getWidth(), getHeight());
        g.dispose();
    }

    public AlgorithmRace() {
        super(new BorderLayout(0, 12));
        setBackground(Main.BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel heading = new JLabel("Algorithm Race");
        heading.setFont(Theme.heading(26));
        heading.setForeground(Main.INK);

        status.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        status.setForeground(Theme.MUTED);
        status.setText(
            "Five algorithms sort the same numbers at the same time. "
                + "Each comparison or swap is one step, and the fewest "
                + "steps finishes first."
        );

        JLabel arrayLabel = new JLabel("Numbers:");
        arrayLabel.setForeground(Main.INK);
        JLabel speedLabel = new JLabel("Speed");
        speedLabel.setForeground(Main.INK);
        speed.setOpaque(false);
        speed.setPreferredSize(new Dimension(110, 24));
        speed.addChangeListener(e -> timer.setDelay(delay()));
        timer.setDelay(delay());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setOpaque(false);
        controls.add(arrayLabel);
        controls.add(input);
        controls.add(speedLabel);
        controls.add(speed);
        controls.add(startButton);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {heading, status, controls}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        top.add(heading);
        top.add(Box.createVerticalStrut(4));
        top.add(status);
        top.add(Box.createVerticalStrut(4));
        top.add(controls);

        JPanel lanes = new JPanel(new GridLayout(1, ALGORITHMS.length, 12, 0));
        lanes.setOpaque(false);
        for (int i = 0; i < ALGORITHMS.length; i++) {
            Racer racer = new Racer(ALGORITHMS[i], IDEAS[i], COMPLEXITY[i], COLORS[i]);
            racers.add(racer);
            lanes.add(racer);
        }

        JLabel resultsHeading = new JLabel("Results");
        resultsHeading.setFont(Theme.heading(22));
        resultsHeading.setForeground(Main.INK);

        summary.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        summary.setForeground(Main.INK);

        JPanel resultsBox = new JPanel();
        resultsBox.setOpaque(false);
        resultsBox.setLayout(new BoxLayout(resultsBox, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {resultsHeading, tableScroll, summary}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        resultsBox.add(resultsHeading);
        resultsBox.add(Box.createVerticalStrut(10));
        resultsBox.add(tableScroll);
        resultsBox.add(Box.createVerticalStrut(12));
        resultsBox.add(summary);

        JPanel results = new JPanel(new BorderLayout());
        results.setOpaque(false);
        results.add(resultsBox, BorderLayout.NORTH);

        center.setOpaque(false);
        center.add(lanes, "lanes");
        center.add(results, "results");

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        startButton.addActionListener(e -> startRace());

        // stop animating when the person leaves this screen
        addHierarchyListener(e -> {
            if (!isShowing() && timer.isRunning()) {
                timer.stop();
                startButton.setText("Start Race");
                status.setText("The race was stopped. Press Start Race to run it again.");
            }
        });
    }

    private int delay() {
        return Math.max(60, 1600 / speed.getValue());
    }

    // ------------------------------------------------------------- running

    private void startRace() {
        if (timer.isRunning()) {
            return;
        }

        final int[] source;
        try {
            source = parseInput(input.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this, ex.getMessage(), "Invalid Numbers",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        for (int i = 0; i < ALGORITHMS.length; i++) {
            List<Frame> frames = new Sorter(source, true).run(ALGORITHMS[i]);
            racers.get(i).load(frames, averageMicros(ALGORITHMS[i], source));
        }

        placed = 0;
        views.show(center, "lanes");
        startButton.setText("Racing...");
        status.setText(
            "The race is on! Watch the sentence under each picture to see "
                + "what the algorithm is doing."
        );
        timer.start();
    }

    private void tick() {
        int before = placed;
        int finishingNow = 0;
        boolean running = false;

        for (Racer racer : racers) {
            if (racer.isFinished()) {
                continue;
            }

            racer.advance();

            if (racer.isFinished()) {
                racer.setPlace(before + 1);
                finishingNow++;
            } else {
                running = true;
            }
        }

        placed += finishingNow;

        if (!running) {
            // let the last "Sorted!" be seen before the table appears
            timer.stop();
            javax.swing.Timer pause = new javax.swing.Timer(1500, e -> finishRace());
            pause.setRepeats(false);
            pause.start();
        }
    }

    private void finishRace() {
        startButton.setText("Race Again");

        List<Racer> order = new ArrayList<>(racers);
        order.sort(
            Comparator.comparingInt(Racer::place).thenComparing(Racer::name)
        );

        model.setRowCount(0);
        for (Racer racer : order) {
            String[] c = racer.complexity();
            Frame last = racer.lastFrame();
            model.addRow(new Object[] {
                ordinal(racer.place()), racer.name(),
                last.comparisons(), last.swaps(),
                last.comparisons() + last.swaps(),
                String.format("%.2f", racer.micros()),
                c[0], c[1], c[2], c[3]
            });
        }

        // every algorithm that shares first place gets the green row
        Set<Integer> firstPlace = new HashSet<>();
        List<String> winners = new ArrayList<>();
        for (int row = 0; row < order.size(); row++) {
            if (order.get(row).place() == 1) {
                firstPlace.add(row);
                winners.add(order.get(row).name());
            }
        }
        table.putClientProperty(ResultTable.HIGHLIGHT_ROW, firstPlace);

        summary.setText(
            "<html>" + String.join(" and ", winners)
                + (winners.size() == 1
                    ? " finished first"
                    : " finished together in first place")
                + " because it needed the fewest steps. A step is one "
                + "comparison or one swap. With only a few numbers the order "
                + "can be surprising: the faster algorithms win more clearly "
                + "when there are many numbers. Time is the average of 1000 "
                + "real runs.</html>"
        );
        status.setText("The race is over. Here are the results.");

        views.show(center, "results");
        SwingUtilities.invokeLater(() -> {
            ResultTable.fit(table, tableScroll, NO_WRAP);
            revalidate();
        });
    }

    private static String ordinal(int place) {
        return switch (place) {
            case 1 -> "1st";
            case 2 -> "2nd";
            case 3 -> "3rd";
            default -> place + "th";
        };
    }

    private double averageMicros(String algorithm, int[] source) {
        for (int i = 0; i < 200; i++) {
            new Sorter(source, false).run(algorithm);
        }

        int runs = 1000;
        long started = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            new Sorter(source, false).run(algorithm);
        }
        return (System.nanoTime() - started) / (runs * 1000.0);
    }

    private int[] parseInput(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter at least one number.");
        }

        String[] parts = text.trim().split("[,\\s]+");
        if (parts.length > MAX_NUMBERS) {
            throw new IllegalArgumentException(
                "Enter no more than " + MAX_NUMBERS + " numbers so the "
                    + "pictures stay easy to follow."
            );
        }

        int[] values = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                values[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                "Use whole numbers separated by spaces or commas."
            );
        }
        return values;
    }

    // -------------------------------------------------------------- sorting

    /** Sorts a copy of the numbers and (optionally) records every step. */
    private static final class Sorter {

        private final int[] values;
        private final boolean record;
        private final List<Frame> frames = new ArrayList<>();
        private long comparisons;
        private long swaps;

        Sorter(int[] source, boolean record) {
            this.values = source.clone();
            this.record = record;
        }

        List<Frame> run(String algorithm) {
            frame(PLAIN, -1, -1, "Waiting for the first step.");

            switch (algorithm) {
                case "Bubble Sort" -> bubble();
                case "Selection Sort" -> selection();
                case "Insertion Sort" -> insertion();
                case "Merge Sort" -> merge(0, values.length);
                case "Quick Sort" -> quick(0, values.length - 1);
                default -> throw new IllegalArgumentException(
                    "Unsupported algorithm: " + algorithm
                );
            }

            frame(DONE, -1, -1, "Sorted!");
            return frames;
        }

        private void frame(int kind, int a, int b, String text) {
            if (record) {
                frames.add(new Frame(
                    values.clone(), a, b, kind, comparisons, swaps, text
                ));
            }
        }

        private void swap(int a, int b) {
            String text = record
                ? "Swap " + values[a] + " and " + values[b] : "";
            int temp = values[a];
            values[a] = values[b];
            values[b] = temp;
            swaps++;
            frame(SWAP, a, b, text);
        }

        private void compared(int a, int b, String text) {
            comparisons++;
            frame(COMPARE, a, b, text);
        }

        private void bubble() {
            for (int end = values.length - 1; end > 0; end--) {
                boolean changed = false;
                for (int i = 0; i < end; i++) {
                    compared(i, i + 1, record
                        ? "Compare " + values[i] + " and " + values[i + 1] : "");
                    if (values[i] > values[i + 1]) {
                        swap(i, i + 1);
                        changed = true;
                    }
                }
                if (!changed) {
                    break;
                }
            }
        }

        private void selection() {
            for (int i = 0; i < values.length - 1; i++) {
                int min = i;
                for (int j = i + 1; j < values.length; j++) {
                    compared(j, min, record
                        ? "Is " + values[j] + " smaller than " + values[min] + "?" : "");
                    if (values[j] < values[min]) {
                        min = j;
                    }
                }
                if (min != i) {
                    swap(i, min);
                }
            }
        }

        private void insertion() {
            for (int i = 1; i < values.length; i++) {
                int j = i;
                while (j > 0) {
                    compared(j - 1, j, record
                        ? "Compare " + values[j - 1] + " and " + values[j] : "");
                    if (values[j - 1] <= values[j]) {
                        break;
                    }
                    swap(j - 1, j);
                    j--;
                }
            }
        }

        private void merge(int low, int high) {
            if (high - low < 2) {
                return;
            }

            int middle = low + (high - low) / 2;
            merge(low, middle);
            merge(middle, high);

            int[] left = Arrays.copyOfRange(values, low, middle);
            int[] right = Arrays.copyOfRange(values, middle, high);
            int i = 0;
            int j = 0;

            for (int k = low; k < high; k++) {
                if (i < left.length && j < right.length) {
                    compared(k, -1, record
                        ? "Compare " + left[i] + " and " + right[j] : "");
                }

                if (j >= right.length
                        || (i < left.length && left[i] <= right[j])) {
                    values[k] = left[i++];
                } else {
                    values[k] = right[j++];
                }
                swaps++;
                frame(SWAP, k, -1, record
                    ? "Put " + values[k] + " in position " + (k + 1) : "");
            }
        }

        private void quick(int low, int high) {
            if (low >= high) {
                return;
            }

            int pivot = values[high];
            int boundary = low;

            for (int i = low; i < high; i++) {
                compared(i, high, record
                    ? "Compare " + values[i] + " with pivot " + pivot : "");
                if (values[i] < pivot) {
                    if (boundary != i) {
                        swap(boundary, i);
                    }
                    boundary++;
                }
            }

            if (boundary != high) {
                swap(boundary, high);
            }

            quick(low, boundary - 1);
            quick(boundary + 1, high);
        }
    }

    // --------------------------------------------------------------- racers

    /** One lane: name, idea, bars and two live numbers for one algorithm. */
    private static final class Racer extends JPanel {

        private final String name;
        private final String[] complexity;
        private final Color color;
        private JPanel headBox;
        private final BarCanvas canvas = new BarCanvas();
        private final JLabel caption = new JLabel(" ");
        private final JLabel numbers = new JLabel(" ");
        private final JLabel badge = new JLabel(" ");

        private List<Frame> frames = new ArrayList<>();
        private int index;
        private int place;
        private double micros;

        Racer(String name, String idea, String[] complexity, Color color) {
            super(new BorderLayout(0, 4));
            this.name = name;
            this.complexity = complexity;
            this.color = color;
            setOpaque(false);

            JLabel title = new JLabel(name);
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            title.setForeground(Theme.textOn(color));

            JTextArea description = new JTextArea(idea, 3, 10);
            description.setEditable(false);
            description.setFocusable(false);
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            description.setOpaque(false);
            description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            description.setForeground(Theme.textOn(color));
            description.setBorder(null);

            JPanel head = new JPanel(new BorderLayout(0, 2));
            headBox = head;
            head.setOpaque(false);
            head.setBorder(new EmptyBorder(12, 12, 0, 12));
            head.add(title, BorderLayout.NORTH);
            head.add(description, BorderLayout.CENTER);

            caption.setFont(new Font("Segoe UI", Font.BOLD, 13));
            numbers.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            numbers.setForeground(Main.INK);
            badge.setFont(new Font("Segoe UI", Font.BOLD, 14));

            JPanel foot = new JPanel();
            foot.setOpaque(false);
            foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
            foot.setBorder(new EmptyBorder(0, 12, 12, 12));
            caption.setAlignmentX(Component.LEFT_ALIGNMENT);
            numbers.setAlignmentX(Component.LEFT_ALIGNMENT);
            badge.setAlignmentX(Component.LEFT_ALIGNMENT);
            foot.add(caption);
            foot.add(Box.createVerticalStrut(4));
            foot.add(numbers);
            foot.add(Box.createVerticalStrut(4));
            foot.add(badge);

            add(head, BorderLayout.NORTH);
            add(canvas, BorderLayout.CENTER);
            add(foot, BorderLayout.SOUTH);
        }

        String name() {
            return name;
        }

        String[] complexity() {
            return complexity;
        }

        int place() {
            return place;
        }

        double micros() {
            return micros;
        }

        Frame lastFrame() {
            return frames.get(frames.size() - 1);
        }

        boolean isFinished() {
            return !frames.isEmpty() && index >= frames.size() - 1;
        }

        void load(List<Frame> frames, double micros) {
            this.frames = frames;
            this.micros = micros;
            this.index = 0;
            this.place = 0;
            badge.setText(" ");
            refresh();
        }

        void advance() {
            if (index < frames.size() - 1) {
                index++;
                refresh();
            }
        }

        void setPlace(int place) {
            this.place = place;
            badge.setText(ordinal(place) + " place");
            badge.setForeground(place == 1 ? Main.DONE : Main.INK);
        }

        private void refresh() {
            Frame f = frames.get(index);
            canvas.setFrame(f);

            caption.setText(f.text());
            caption.setForeground(switch (f.kind()) {
                case COMPARE -> Main.ACTIVE;
                case SWAP -> Main.BAD;
                case DONE -> Main.DONE;
                default -> Theme.MUTED;
            });
            numbers.setText(
                "Comparisons: " + f.comparisons() + "   Swaps: " + f.swaps()
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            Theme.cardWithBand(
                g, 0, 0, getWidth() - Theme.SHADOW, getHeight() - Theme.SHADOW,
                16, Theme.SURFACE, color,
                headBox == null ? 60 : headBox.getHeight()
            );
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** Draws the numbers as bars with the value written above each bar. */
    private static final class BarCanvas extends JPanel {

        private Frame frame;

        BarCanvas() {
            setOpaque(false);
            setPreferredSize(new Dimension(150, 200));
        }

        void setFrame(Frame frame) {
            this.frame = frame;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (frame == null) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int[] values = frame.values();
            int count = values.length;
            int min = Arrays.stream(values).min().orElse(0);
            int max = Arrays.stream(values).max().orElse(1);

            int pad = 10;
            int barWidth = Math.max(1, (getWidth() - 2 * pad) / count);
            int left = pad + (getWidth() - 2 * pad - barWidth * count) / 2;
            int gap = barWidth >= 12 ? 4 : 2;
            int baseline = getHeight() - 6;
            int available = baseline - 24;

            g.setFont(new Font("Segoe UI", Font.BOLD, barWidth >= 24 ? 13 : 11));

            for (int i = 0; i < count; i++) {
                double ratio = max == min
                    ? 1.0 : 0.15 + 0.85 * (values[i] - min) / (double) (max - min);
                int height = (int) Math.round(ratio * available);
                int x = left + i * barWidth;

                boolean marked = i == frame.a() || i == frame.b();
                Color color = frame.kind() == DONE ? Main.DONE
                    : marked && frame.kind() == COMPARE ? Main.ACTIVE
                    : marked && frame.kind() == SWAP ? Main.BAD
                    : Theme.PINE;

                g.setColor(color);
                g.fillRoundRect(x, baseline - height, barWidth - gap, height, 4, 4);

                String text = String.valueOf(values[i]);
                int textWidth = g.getFontMetrics().stringWidth(text);
                if (textWidth <= barWidth) {
                    g.setColor(Main.INK);
                    g.drawString(
                        text,
                        x + (barWidth - gap - textWidth) / 2,
                        baseline - height - 4
                    );
                }
            }

            g.dispose();
        }
    }
}