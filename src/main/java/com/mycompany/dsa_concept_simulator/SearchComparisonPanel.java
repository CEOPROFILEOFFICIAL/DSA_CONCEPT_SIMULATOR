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
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;

public class SearchComparisonPanel extends JPanel {

    private static final Color BG = Main.BG;
    private static final Color INK = Main.INK;
    private static final Color ACCENT = Main.ACCENT;
    private static final Color LINEAR_COLOR = Theme.PINE;
    private static final Color BINARY_COLOR = Theme.PLUM;
    private static final Color OUT_COLOR = Theme.OUT;

    private static final int MAX_NUMBERS = 15;

    private static final int OPEN = 0;
    private static final int CHECKING = 1;
    private static final int RULED_OUT = 2;
    private static final int FOUND = 3;

    private static final Set<Integer> LEFT_COLUMNS = Set.of(0, 1, 3, 5);
    private static final Set<Integer> WRAP_COLUMNS = Set.of(1, 3, 5);

    /** One picture of the array: what every box looks like at this step. */
    private record SearchStep(
            String text, int[] marks, int low, int mid, int high,
            int comparisons) {
    }

    private record SearchResult(int foundAt, int comparisons) {
    }

    // ------------------------------------------------------------------ UI

    private final JTextField arrayInput = new JTextField("38 27 43 3 9 82 10", 20);
    private final JTextField targetInput = new JTextField("82", 5);

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[] {
            "Algorithm", "Array Used", "Comparisons", "Result",
            "Avg. Time (µs)", "Time Complexity"
        },
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = ResultTable.create(
        model, LEFT_COLUMNS, WRAP_COLUMNS, 110, 240, 110, 150, 120, 230
    );
    private final JScrollPane tableScroll = ResultTable.wrap(table, WRAP_COLUMNS);

    private final SearchPane linearPane = new SearchPane(
        "LINEAR SEARCH",
        "Checks the boxes one by one from the left",
        LINEAR_COLOR
    );
    private final SearchPane binaryPane = new SearchPane(
        "BINARY SEARCH",
        "Looks at the middle and drops half of the boxes each time",
        BINARY_COLOR
    );

    private final JButton startButton = new Main.Flat("Start Comparison", Theme.MUSTARD);
    private final JSlider speed = new JSlider(1, 8, 4);
    private final JLabel status = new JLabel();
    private final JPanel results = new JPanel(new BorderLayout(0, 8));
    private final JLabel summary = new JLabel(" ");
    private final javax.swing.Timer timer = new javax.swing.Timer(1000, e -> tick());

    private List<SearchStep> linearSteps = new ArrayList<>();
    private List<SearchStep> binarySteps = new ArrayList<>();
    private int linearIndex;
    private int binaryIndex;

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.paper(g, getWidth(), getHeight());
        g.dispose();
    }

    public SearchComparisonPanel() {
        super(new BorderLayout(0, 12));
        setBackground(BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel heading = new JLabel("Linear vs. Binary Search");
        heading.setFont(Theme.heading(26));
        heading.setForeground(INK);

        status.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        status.setForeground(Theme.MUTED);
        status.setText(
            "Both searches look for the same number. Press Start to watch "
                + "how each one finds it."
        );

        JLabel arrayLabel = new JLabel("Array:");
        arrayLabel.setForeground(INK);
        JLabel targetLabel = new JLabel("Search for:");
        targetLabel.setForeground(INK);
        JLabel speedLabel = new JLabel("Speed");
        speedLabel.setForeground(INK);
        speed.setOpaque(false);
        speed.setPreferredSize(new Dimension(110, 24));
        speed.addChangeListener(e -> timer.setDelay(4000 / speed.getValue()));
        timer.setDelay(4000 / speed.getValue());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setOpaque(false);
        controls.add(arrayLabel);
        controls.add(arrayInput);
        controls.add(targetLabel);
        controls.add(targetInput);
        controls.add(speedLabel);
        controls.add(speed);
        controls.add(startButton);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(heading);
        top.add(Box.createVerticalStrut(4));
        top.add(status);
        top.add(Box.createVerticalStrut(4));
        top.add(controls);

        JPanel sideBySide = new JPanel(new GridLayout(1, 2, 16, 0));
        sideBySide.setOpaque(false);
        sideBySide.add(linearPane);
        sideBySide.add(binaryPane);

        JLabel resultsHeading = new JLabel("Results");
        resultsHeading.setFont(Theme.heading(20));
        resultsHeading.setForeground(INK);

        summary.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        summary.setForeground(INK);

        results.setOpaque(false);
        results.add(resultsHeading, BorderLayout.NORTH);
        results.add(tableScroll, BorderLayout.CENTER);
        results.add(summary, BorderLayout.SOUTH);
        results.setVisible(false);

        add(top, BorderLayout.NORTH);
        add(sideBySide, BorderLayout.CENTER);
        add(results, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startComparison());

        // stop animating when the person leaves this screen
        addHierarchyListener(e -> {
            if (!isShowing() && timer.isRunning()) {
                timer.stop();
                startButton.setText("Start Comparison");
                status.setText("The comparison was stopped. Press Start to run it again.");
            }
        });

        linearPane.reset();
        binaryPane.reset();
    }

    // ------------------------------------------------------------- running

    private void startComparison() {
        if (timer.isRunning()) {
            return;
        }

        final int[] original;
        final int target;

        try {
            original = parseArray(arrayInput.getText());
            target = Integer.parseInt(targetInput.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Enter whole numbers for the array and for the number to search for.");
            return;
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        int[] sorted = original.clone();
        Arrays.sort(sorted);

        linearSteps = buildLinearSteps(original, target);
        binarySteps = buildBinarySteps(sorted, target);
        linearIndex = 0;
        binaryIndex = 0;
        linearPane.setValues(original);
        binaryPane.setValues(sorted);

        SearchResult linear = linearSearch(original, target);
        SearchResult binary = binarySearch(sorted, target);
        double linearMicros = averageMicros(v -> linearSearch(original, target));
        double binaryMicros = averageMicros(v -> binarySearch(sorted, target));

        model.setRowCount(0);
        model.addRow(new Object[] {
            "Linear Search", Arrays.toString(original), linear.comparisons(),
            resultText(linear, false), String.format("%.3f", linearMicros),
            "O(n): in the worst case every value is checked. Works on any array."
        });
        model.addRow(new Object[] {
            "Binary Search", Arrays.toString(sorted), binary.comparisons(),
            resultText(binary, true), String.format("%.3f", binaryMicros),
            "O(log n): half of the values are dropped each step. Needs a sorted array."
        });
        summary.setText(
            "<html>Linear Search needed " + linear.comparisons()
                + " comparison" + (linear.comparisons() == 1 ? "" : "s")
                + " and Binary Search needed " + binary.comparisons()
                + ". With more numbers the gap grows: Linear Search grows "
                + "with n, Binary Search only with log n.</html>"
        );

        results.setVisible(false);
        startButton.setText("Running...");
        status.setText("Both searches move one step at a time, side by side.");

        showSteps();
        timer.start();
    }

    private void tick() {
        boolean moved = false;

        if (linearIndex < linearSteps.size() - 1) {
            linearIndex++;
            moved = true;
        }
        if (binaryIndex < binarySteps.size() - 1) {
            binaryIndex++;
            moved = true;
        }

        showSteps();

        if (!moved) {
            finish();
        }
    }

    private void finish() {
        timer.stop();
        startButton.setText("Run Again");
        status.setText("Both searches are finished. The results are below.");

        results.setVisible(true);
        revalidate();
        SwingUtilities.invokeLater(() -> {
            ResultTable.fit(table, tableScroll, WRAP_COLUMNS);
            revalidate();
        });
    }

    private void showSteps() {
        linearPane.show(linearSteps.get(linearIndex), linearIndex, linearSteps.size());
        binaryPane.show(binarySteps.get(binaryIndex), binaryIndex, binarySteps.size());
    }

    // ---------------------------------------------------------- the steps

    private List<SearchStep> buildLinearSteps(int[] values, int target) {
        List<SearchStep> steps = new ArrayList<>();
        int[] marks = new int[values.length];
        int comparisons = 0;

        steps.add(new SearchStep(
            "Looking for " + target + ". Linear Search checks the boxes one "
                + "by one, starting from the left.",
            marks.clone(), -1, -1, -1, 0
        ));

        for (int i = 0; i < values.length; i++) {
            comparisons++;
            int[] now = marks.clone();

            if (values[i] == target) {
                now[i] = FOUND;
                steps.add(new SearchStep(
                    "Box " + i + " holds " + values[i] + ". That is the "
                        + "number we want! Found it after " + comparisons
                        + " comparison" + (comparisons == 1 ? "." : "s."),
                    now, -1, -1, -1, comparisons
                ));
                return steps;
            }

            now[i] = CHECKING;
            steps.add(new SearchStep(
                "Box " + i + " holds " + values[i] + ". Is it " + target
                    + "? No, so move on to the next box.",
                now, -1, -1, -1, comparisons
            ));
            marks[i] = RULED_OUT;
        }

        steps.add(new SearchStep(
            "Every box was checked and " + target + " was not found. "
                + comparisons + " comparisons were needed.",
            marks.clone(), -1, -1, -1, comparisons
        ));
        return steps;
    }

    private List<SearchStep> buildBinarySteps(int[] values, int target) {
        List<SearchStep> steps = new ArrayList<>();
        int[] marks = new int[values.length];
        int low = 0;
        int high = values.length - 1;
        int comparisons = 0;

        steps.add(new SearchStep(
            "Binary Search needs a sorted array, so it uses the sorted copy. "
                + "It looks at the middle box and drops the half that cannot "
                + "contain " + target + ".",
            marks.clone(), low, -1, high, 0
        ));

        while (low <= high) {
            int mid = low + (high - low) / 2;
            comparisons++;

            int[] looking = marks.clone();
            looking[mid] = CHECKING;
            steps.add(new SearchStep(
                "The boxes still in play are " + low + " to " + high
                    + ". The middle one is box " + mid + ", which holds "
                    + values[mid] + ". Is it " + target + "?",
                looking, low, mid, high, comparisons
            ));

            if (values[mid] == target) {
                marks[mid] = FOUND;
                steps.add(new SearchStep(
                    values[mid] + " is the number we want! Found it in box "
                        + mid + " after " + comparisons + " comparison"
                        + (comparisons == 1 ? "." : "s."),
                    marks.clone(), low, mid, high, comparisons
                ));
                return steps;
            }

            String text;
            if (values[mid] < target) {
                text = values[mid] + " is smaller than " + target
                    + ", so " + target + " can only be on the right. Drop "
                    + "boxes " + low + " to " + mid + ".";
                for (int k = low; k <= mid; k++) {
                    marks[k] = RULED_OUT;
                }
                low = mid + 1;
            } else {
                text = values[mid] + " is bigger than " + target
                    + ", so " + target + " can only be on the left. Drop "
                    + "boxes " + mid + " to " + high + ".";
                for (int k = mid; k <= high; k++) {
                    marks[k] = RULED_OUT;
                }
                high = mid - 1;
            }

            boolean empty = low > high;
            steps.add(new SearchStep(
                text, marks.clone(),
                empty ? -1 : low, -1, empty ? -1 : high, comparisons
            ));
        }

        steps.add(new SearchStep(
            "No boxes are left, so " + target + " is not in the array. "
                + comparisons + " comparison" + (comparisons == 1 ? "" : "s")
                + " were needed to find that out.",
            marks.clone(), -1, -1, -1, comparisons
        ));
        return steps;
    }

    // ----------------------------------------------------------- algorithms

    private SearchResult linearSearch(int[] values, int target) {
        int comparisons = 0;

        for (int i = 0; i < values.length; i++) {
            comparisons++;
            if (values[i] == target) {
                return new SearchResult(i, comparisons);
            }
        }
        return new SearchResult(-1, comparisons);
    }

    private SearchResult binarySearch(int[] values, int target) {
        int comparisons = 0;
        int low = 0;
        int high = values.length - 1;

        while (low <= high) {
            int middle = low + (high - low) / 2;
            comparisons++;

            if (values[middle] == target) {
                return new SearchResult(middle, comparisons);
            }

            if (values[middle] < target) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return new SearchResult(-1, comparisons);
    }

    private double averageMicros(IntFunction<SearchResult> algorithm) {
        for (int i = 0; i < 2000; i++) {
            algorithm.apply(i);
        }

        int runs = 20000;
        long started = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            algorithm.apply(i);
        }
        return (System.nanoTime() - started) / (runs * 1000.0);
    }

    // -------------------------------------------------------------- helpers

    private int[] parseArray(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter at least one number.");
        }

        String[] parts = text.trim().split("[,\\s]+");
        if (parts.length > MAX_NUMBERS) {
            throw new IllegalArgumentException(
                "Enter no more than " + MAX_NUMBERS
                    + " numbers so the boxes stay readable."
            );
        }

        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            values[i] = Integer.parseInt(parts[i]);
        }
        return values;
    }

    private String resultText(SearchResult result, boolean sortedCopy) {
        if (result.foundAt() < 0) {
            return "Not found";
        }
        return "Found at box " + result.foundAt()
            + (sortedCopy ? " (sorted copy)" : "");
    }

    private void showError(String message) {
        status.setText(message);
        JOptionPane.showMessageDialog(
            this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE
        );
    }

    // ------------------------------------------------------- inner classes

    /** Title, row of boxes, explanation and numbers for one search. */
    private static final class SearchPane extends JPanel {

        private final BoxRow row = new BoxRow();
        private final JTextArea explanation = new JTextArea(3, 20);
        private final JLabel stats = new JLabel(" ");
        private final Color color;
        private JPanel headBox;

        SearchPane(String title, String subtitle, Color color) {
            super(new BorderLayout());
            this.color = color;
            setOpaque(false);

            JLabel name = new JLabel(title);
            name.setFont(new Font("Segoe UI", Font.BOLD, 17));
            name.setForeground(Theme.textOn(color));

            JLabel sub = new JLabel(subtitle);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            sub.setForeground(Theme.textOn(color));

            JPanel head = new JPanel();
            headBox = head;
            head.setOpaque(false);
            head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
            head.setBorder(new EmptyBorder(10, 14, 6, 14));
            name.setAlignmentX(Component.LEFT_ALIGNMENT);
            sub.setAlignmentX(Component.LEFT_ALIGNMENT);
            head.add(name);
            head.add(sub);

            explanation.setEditable(false);
            explanation.setLineWrap(true);
            explanation.setWrapStyleWord(true);
            explanation.setOpaque(false);
            explanation.setFont(new Font("Segoe UI", Font.BOLD, 14));
            explanation.setForeground(Main.INK);
            explanation.setBorder(new EmptyBorder(8, 14, 2, 14));

            stats.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            stats.setForeground(Theme.MUTED);
            stats.setBorder(new EmptyBorder(0, 14, 10, 14));

            JPanel foot = new JPanel(new BorderLayout());
            foot.setOpaque(false);
            foot.add(explanation, BorderLayout.CENTER);
            foot.add(stats, BorderLayout.SOUTH);

            add(head, BorderLayout.NORTH);
            add(row, BorderLayout.CENTER);
            add(foot, BorderLayout.SOUTH);
        }

        void reset() {
            row.setContent(null, null);
            explanation.setText("Waiting to start.");
            stats.setText(" ");
        }

        void show(SearchStep step, int index, int count) {
            row.setContent(currentValues, step);
            explanation.setText(step.text());
            stats.setText(
                index == count - 1
                    ? "Finished  |  " + step.comparisons() + " comparison"
                        + (step.comparisons() == 1 ? "" : "s")
                    : "Step " + (index + 1) + " of " + count
                        + "  |  Comparisons so far: " + step.comparisons()
            );
        }

        private int[] currentValues;

        void setValues(int[] values) {
            this.currentValues = values;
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

    /** Draws the array as a row of numbered boxes. */
    private static final class BoxRow extends JPanel {

        private int[] values;
        private SearchStep step;

        BoxRow() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 200));
        }

        void setContent(int[] values, SearchStep step) {
            this.values = values;
            this.step = step;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (values == null || step == null) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int count = values.length;
            int cell = Math.min(72, (getWidth() - 24) / count);
            int box = cell - 6;
            int left = (getWidth() - cell * count) / 2;
            int top = getHeight() / 2 - 34;

            Font numberFont = new Font("Segoe UI", Font.BOLD, box >= 40 ? 18 : 13);
            Font smallFont = new Font("Segoe UI", Font.PLAIN, 12);
            Font labelFont = new Font("Segoe UI", Font.BOLD, 12);

            for (int i = 0; i < count; i++) {
                int x = left + i * cell + 3;
                int mark = step.marks()[i];

                Color fill = switch (mark) {
                    case CHECKING -> Main.ACTIVE;
                    case FOUND -> Main.DONE;
                    case RULED_OUT -> OUT_COLOR;
                    default -> Theme.PINE;
                };

                g.setColor(fill);
                g.fillRoundRect(x, top, box, 56, 12, 12);

                g.setFont(numberFont);
                g.setColor(mark == RULED_OUT ? new Color(160, 156, 138) : Theme.textOn(fill));
                String value = String.valueOf(values[i]);
                g.drawString(
                    value,
                    x + (box - g.getFontMetrics().stringWidth(value)) / 2,
                    top + 34
                );

                g.setFont(smallFont);
                g.setColor(Main.INK);
                String index = String.valueOf(i);
                g.drawString(
                    index,
                    x + (box - g.getFontMetrics().stringWidth(index)) / 2,
                    top + 78
                );

                if (mark == CHECKING || mark == FOUND) {
                    int cx = x + box / 2;
                    g.setColor(mark == FOUND ? Main.DONE : Main.ACTIVE);
                    g.fillPolygon(
                        new int[] {cx - 7, cx + 7, cx},
                        new int[] {top - 16, top - 16, top - 5},
                        3
                    );
                }

                StringBuilder pointers = new StringBuilder();
                if (i == step.low()) {
                    pointers.append("low");
                }
                if (i == step.mid()) {
                    pointers.append(pointers.length() > 0 ? "/" : "").append("mid");
                }
                if (i == step.high()) {
                    pointers.append(pointers.length() > 0 ? "/" : "").append("high");
                }
                if (pointers.length() > 0) {
                    g.setFont(labelFont);
                    g.setColor(Main.INK);
                    String text = pointers.toString();
                    g.drawString(
                        text,
                        x + (box - g.getFontMetrics().stringWidth(text)) / 2,
                        top + 98
                    );
                }
            }

            g.dispose();
        }
    }
}