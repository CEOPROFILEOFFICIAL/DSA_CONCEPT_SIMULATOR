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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class MstComparisonPanel extends JPanel {

    private static final Color BG = Main.BG;
    private static final Color INK = Main.INK;
    private static final Color ACCENT = Main.ACCENT;
    private static final Color PRIM_COLOR = Theme.PINE;
    private static final Color KRUSKAL_COLOR = Theme.TOMATO;

    private static final int VERTICES = Main.POS.length;

    private static final Set<Integer> LEFT_COLUMNS = Set.of(0, 1, 4);
    private static final Set<Integer> WRAP_COLUMNS = Set.of(1, 4);

    /** One picture of the graph: which vertices/edges are in which state. */
    private record MstStep(
            String text, boolean[] vertices, int[] edges, int total) {
    }

    private record MstResult(List<Main.Link> edges, int totalWeight) {
    }

    // ------------------------------------------------------------------ UI

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[] {
            "Algorithm", "Selected Edges (in order)", "Total Weight",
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
        model, LEFT_COLUMNS, WRAP_COLUMNS, 100, 330, 125, 145, 240
    );
    private final JScrollPane tableScroll = ResultTable.wrap(table, WRAP_COLUMNS);

    private final AlgorithmPane primPane = new AlgorithmPane(
        "PRIM'S ALGORITHM",
        "Grows from vertex A, adding the cheapest edge to a new vertex",
        PRIM_COLOR
    );
    private final AlgorithmPane kruskalPane = new AlgorithmPane(
        "KRUSKAL'S ALGORITHM",
        "Takes the lightest edges, skipping any that make a cycle",
        KRUSKAL_COLOR
    );

    private final JButton startButton = new Main.Flat("Start Comparison", Theme.SAGE);
    private final JSlider speed = new JSlider(1, 8, 4);
    private final JLabel status = new JLabel();
    private final JPanel results = new JPanel(new BorderLayout(0, 8));
    private final JLabel summary = new JLabel(" ");
    private final javax.swing.Timer timer = new javax.swing.Timer(1000, e -> tick());

    private List<MstStep> primSteps = new ArrayList<>();
    private List<MstStep> kruskalSteps = new ArrayList<>();
    private int primIndex;
    private int kruskalIndex;

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.paper(g, getWidth(), getHeight());
        g.dispose();
    }

    public MstComparisonPanel() {
        super(new BorderLayout(0, 12));
        setBackground(BG);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel heading = new JLabel("Prim vs. Kruskal");
        heading.setFont(Theme.heading(26));
        heading.setForeground(INK);

        status.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        status.setForeground(Theme.MUTED);
        status.setText(
            "Both algorithms find the cheapest set of edges that connects "
                + "every vertex of the same graph. Press Start to watch them."
        );

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(heading);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(status);

        JLabel speedLabel = new JLabel("Speed");
        speedLabel.setForeground(INK);
        speed.setOpaque(false);
        speed.setPreferredSize(new Dimension(120, 24));
        speed.addChangeListener(e -> timer.setDelay(4000 / speed.getValue()));
        timer.setDelay(4000 / speed.getValue());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        controls.setOpaque(false);
        controls.add(speedLabel);
        controls.add(speed);
        controls.add(startButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleBox, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        JPanel sideBySide = new JPanel(new GridLayout(1, 2, 16, 0));
        sideBySide.setOpaque(false);
        sideBySide.add(primPane);
        sideBySide.add(kruskalPane);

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

        primPane.reset();
        kruskalPane.reset();
    }

    // ------------------------------------------------------------- running

    private void startComparison() {
        if (timer.isRunning()) {
            return;
        }

        MstResult prim;
        MstResult kruskal;

        try {
            prim = runPrim();
            kruskal = runKruskal();
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
            return;
        }

        double primMicros = averageMicros(this::runPrim);
        double kruskalMicros = averageMicros(this::runKruskal);

        primSteps = buildPrimSteps(prim);
        kruskalSteps = buildKruskalSteps();
        primIndex = 0;
        kruskalIndex = 0;

        model.setRowCount(0);
        model.addRow(new Object[] {
            "Prim", edgeList(prim.edges()), prim.totalWeight(),
            String.format("%.2f", primMicros),
            "O(V²) as coded here, O(E log V) with a priority queue"
        });
        model.addRow(new Object[] {
            "Kruskal", edgeList(kruskal.edges()), kruskal.totalWeight(),
            String.format("%.2f", kruskalMicros),
            "O(E log E), because of sorting the edges"
        });
        summary.setText(summaryText(prim, kruskal));

        results.setVisible(false);
        startButton.setText("Running...");
        status.setText("Both algorithms move one step at a time, side by side.");

        showSteps();
        timer.start();
    }

    private void tick() {
        boolean moved = false;

        if (primIndex < primSteps.size() - 1) {
            primIndex++;
            moved = true;
        }
        if (kruskalIndex < kruskalSteps.size() - 1) {
            kruskalIndex++;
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
        status.setText("Both algorithms are finished. The results are below.");

        results.setVisible(true);
        revalidate();
        SwingUtilities.invokeLater(() -> {
            ResultTable.fit(table, tableScroll, WRAP_COLUMNS);
            revalidate();
        });
    }

    private void showSteps() {
        primPane.show(primSteps.get(primIndex), primIndex, primSteps.size());
        kruskalPane.show(
            kruskalSteps.get(kruskalIndex), kruskalIndex, kruskalSteps.size()
        );
    }

    // ---------------------------------------------------------- algorithms

    private MstResult runPrim() {
        int count = VERTICES;
        List<List<Main.Link>> adjacency = makeAdjacency(count);

        boolean[] included = new boolean[count];
        int[] key = new int[count];
        int[] parent = new int[count];
        Arrays.fill(key, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        key[0] = 0;

        List<Main.Link> selected = new ArrayList<>();
        int total = 0;

        for (int iteration = 0; iteration < count; iteration++) {
            int current = -1;

            for (int v = 0; v < count; v++) {
                if (!included[v]
                        && (current == -1 || key[v] < key[current])) {
                    current = v;
                }
            }

            if (current == -1 || key[current] == Integer.MAX_VALUE) {
                throw new IllegalArgumentException(
                    "The graph is disconnected, so not every vertex can be connected."
                );
            }

            included[current] = true;

            if (parent[current] >= 0) {
                Main.Link edge = findEdge(parent[current], current);
                selected.add(edge);
                total += edge.cost();
            }

            for (Main.Link edge : adjacency.get(current)) {
                int next = edge.a() == current ? edge.b() : edge.a();

                if (!included[next] && edge.cost() < key[next]) {
                    key[next] = edge.cost();
                    parent[next] = current;
                }
            }
        }

        return new MstResult(selected, total);
    }

    private MstResult runKruskal() {
        Main.Link[] edges = Main.LINKS.clone();
        Arrays.sort(edges, (a, b) -> Integer.compare(a.cost(), b.cost()));

        DisjointSet sets = new DisjointSet(VERTICES);
        List<Main.Link> selected = new ArrayList<>();
        int total = 0;

        for (Main.Link edge : edges) {
            if (sets.find(edge.a()) == sets.find(edge.b())) {
                continue;
            }

            sets.union(edge.a(), edge.b());
            selected.add(edge);
            total += edge.cost();

            if (selected.size() == VERTICES - 1) {
                break;
            }
        }

        if (selected.size() != VERTICES - 1) {
            throw new IllegalArgumentException(
                "The graph is disconnected, so not every vertex can be connected."
            );
        }

        return new MstResult(selected, total);
    }

    /** Average run time of an algorithm in microseconds (after a warm-up). */
    private double averageMicros(Supplier<MstResult> algorithm) {
        for (int i = 0; i < 300; i++) {
            algorithm.get();
        }

        int runs = 2000;
        long started = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            algorithm.get();
        }
        return (System.nanoTime() - started) / (runs * 1000.0);
    }

    // ----------------------------------------------------------- the steps

    private List<MstStep> buildPrimSteps(MstResult result) {
        List<MstStep> steps = new ArrayList<>();
        boolean[] inTree = new boolean[VERTICES];
        int[] state = new int[Main.LINKS.length];
        int total = 0;

        inTree[0] = true;
        steps.add(new MstStep(
            "Start at vertex A. It is the first vertex of the connected part.",
            inTree.clone(), state.clone(), total
        ));

        for (Main.Link chosen : result.edges()) {
            int[] candidates = state.clone();
            List<String> names = new ArrayList<>();

            for (int k = 0; k < Main.LINKS.length; k++) {
                Main.Link link = Main.LINKS[k];
                if (inTree[link.a()] != inTree[link.b()]) {
                    candidates[k] = 1;
                    names.add(edgeName(link));
                }
            }

            steps.add(new MstStep(
                "Edges leaving the connected part: " + String.join(", ", names)
                    + ". The cheapest is " + edgeName(chosen) + ", so Prim "
                    + "takes it.",
                inTree.clone(), candidates, total
            ));

            int newVertex = inTree[chosen.a()] ? chosen.b() : chosen.a();
            state[indexOf(chosen)] = 2;
            inTree[newVertex] = true;
            total += chosen.cost();

            steps.add(new MstStep(
                "Add " + edgeName(chosen) + " and vertex "
                    + Main.node(newVertex) + " to the connected part. "
                    + "Weight so far: " + total + ".",
                inTree.clone(), state.clone(), total
            ));
        }

        steps.add(new MstStep(
            "Prim is finished. " + (VERTICES - 1) + " edges connect all "
                + VERTICES + " vertices. Total weight: " + total + ".",
            inTree.clone(), state.clone(), total
        ));
        return steps;
    }

    private List<MstStep> buildKruskalSteps() {
        List<MstStep> steps = new ArrayList<>();
        Main.Link[] edges = Main.LINKS.clone();
        Arrays.sort(edges, (a, b) -> Integer.compare(a.cost(), b.cost()));

        DisjointSet sets = new DisjointSet(VERTICES);
        boolean[] touched = new boolean[VERTICES];
        int[] state = new int[Main.LINKS.length];
        int total = 0;
        int accepted = 0;

        List<String> order = new ArrayList<>();
        for (Main.Link edge : edges) {
            order.add(edgeName(edge));
        }
        steps.add(new MstStep(
            "Sort all " + edges.length + " edges from the lightest to the "
                + "heaviest: " + String.join(", ", order) + ".",
            touched.clone(), state.clone(), total
        ));

        for (Main.Link edge : edges) {
            if (accepted == VERTICES - 1) {
                break;
            }

            int k = indexOf(edge);
            int[] looking = state.clone();
            looking[k] = 1;

            steps.add(new MstStep(
                "Next lightest edge: " + edgeName(edge) + ". Are "
                    + Main.node(edge.a()) + " and " + Main.node(edge.b())
                    + " already connected?",
                touched.clone(), looking, total
            ));

            if (sets.find(edge.a()) == sets.find(edge.b())) {
                state[k] = 3;
                steps.add(new MstStep(
                    Main.node(edge.a()) + " and " + Main.node(edge.b())
                        + " are already connected, so " + edgeName(edge)
                        + " would make a cycle. Reject it.",
                    touched.clone(), state.clone(), total
                ));
                continue;
            }

            sets.union(edge.a(), edge.b());
            state[k] = 2;
            touched[edge.a()] = true;
            touched[edge.b()] = true;
            total += edge.cost();
            accepted++;

            steps.add(new MstStep(
                Main.node(edge.a()) + " and " + Main.node(edge.b())
                    + " are in different groups, so " + edgeName(edge)
                    + " is accepted. Weight so far: " + total + ".",
                touched.clone(), state.clone(), total
            ));
        }

        steps.add(new MstStep(
            "Kruskal is finished. " + (VERTICES - 1) + " edges connect all "
                + VERTICES + " vertices, so the remaining heavier edges are "
                + "not needed. Total weight: " + total + ".",
            touched.clone(), state.clone(), total
        ));
        return steps;
    }

    // ------------------------------------------------------------- helpers

    private String summaryText(MstResult prim, MstResult kruskal) {
        if (prim.totalWeight() != kruskal.totalWeight()) {
            return "The weights differ, so check the graph and the results.";
        }

        Set<Main.Link> first = new HashSet<>(prim.edges());
        Set<Main.Link> second = new HashSet<>(kruskal.edges());

        return "Both algorithms connected every vertex with the same "
            + "smallest total weight, " + prim.totalWeight() + ". "
            + (first.equals(second)
                ? "They chose the same set of edges, but in a different order."
                : "They chose different edges, because several edges have "
                    + "the same weight.");
    }

    private static int indexOf(Main.Link edge) {
        for (int k = 0; k < Main.LINKS.length; k++) {
            if (Main.LINKS[k].equals(edge)) {
                return k;
            }
        }
        throw new IllegalStateException("Unknown edge.");
    }

    private static String edgeName(Main.Link edge) {
        return Main.node(edge.a()) + "-" + Main.node(edge.b())
            + " (" + edge.cost() + ")";
    }

    private List<List<Main.Link>> makeAdjacency(int count) {
        List<List<Main.Link>> adjacency = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            adjacency.add(new ArrayList<>());
        }

        for (Main.Link edge : Main.LINKS) {
            if (edge.cost() < 0) {
                throw new IllegalArgumentException(
                    "MST comparison requires non-negative edge weights."
                );
            }
            adjacency.get(edge.a()).add(edge);
            adjacency.get(edge.b()).add(edge);
        }

        return adjacency;
    }

    private Main.Link findEdge(int first, int second) {
        for (Main.Link edge : Main.LINKS) {
            if ((edge.a() == first && edge.b() == second)
                    || (edge.a() == second && edge.b() == first)) {
                return edge;
            }
        }

        throw new IllegalStateException("Could not find an MST edge.");
    }

    private String edgeList(List<Main.Link> edges) {
        List<String> names = new ArrayList<>();
        for (Main.Link edge : edges) {
            names.add(edgeName(edge));
        }
        return String.join(", ", names);
    }

    // ------------------------------------------------------- inner classes

    /** Title, graph picture and explanation for one algorithm. */
    private static final class AlgorithmPane extends JPanel {

        private final GraphCanvas canvas = new GraphCanvas();
        private final JTextArea explanation = new JTextArea(3, 20);
        private final JLabel stats = new JLabel(" ");
        private final Color color;
        private JPanel headBox;

        AlgorithmPane(String title, String subtitle, Color color) {
            super(new BorderLayout(0, 0));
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
            add(canvas, BorderLayout.CENTER);
            add(foot, BorderLayout.SOUTH);
        }

        void reset() {
            canvas.setStep(null);
            explanation.setText("Waiting to start.");
            stats.setText(" ");
        }

        void show(MstStep step, int index, int count) {
            canvas.setStep(step);
            explanation.setText(step.text());
            stats.setText(
                index == count - 1
                    ? "Finished  |  Total weight: " + step.total()
                    : "Step " + (index + 1) + " of " + count
                        + "  |  Weight so far: " + step.total()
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

    /** Draws the graph for one step. */
    private static final class GraphCanvas extends JPanel {

        private MstStep step;

        GraphCanvas() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 250));
        }

        void setStep(MstStep step) {
            this.step = step;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // the graph lives in a 850 x 350 area; scale it to fit
            double scale = Math.min(getWidth() / 850.0, getHeight() / 350.0);
            g.translate(
                (getWidth() - 850 * scale) / 2 - 50 * scale,
                (getHeight() - 350 * scale) / 2 - 40 * scale
            );
            g.scale(scale, scale);

            Font label = new Font("Segoe UI", Font.BOLD, 22);
            g.setFont(label);

            for (int k = 0; k < Main.LINKS.length; k++) {
                Main.Link link = Main.LINKS[k];
                int[] a = Main.POS[link.a()];
                int[] b = Main.POS[link.b()];
                int state = step == null ? 0 : step.edges()[k];

                switch (state) {
                    case 1 -> {
                        g.setColor(Main.ACTIVE);
                        g.setStroke(new BasicStroke(8));
                    }
                    case 2 -> {
                        g.setColor(Main.DONE);
                        g.setStroke(new BasicStroke(8));
                    }
                    case 3 -> {
                        g.setColor(Main.BAD);
                        g.setStroke(new BasicStroke(
                            5, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                            10, new float[] {14, 10}, 0
                        ));
                    }
                    default -> {
                        g.setColor(Main.LINE);
                        g.setStroke(new BasicStroke(3));
                    }
                }
                g.drawLine(a[0], a[1], b[0], b[1]);
            }

            for (int k = 0; k < Main.LINKS.length; k++) {
                Main.Link link = Main.LINKS[k];
                int[] a = Main.POS[link.a()];
                int[] b = Main.POS[link.b()];
                String cost = String.valueOf(link.cost());
                int mx = (a[0] + b[0]) / 2;
                int my = (a[1] + b[1]) / 2;
                int w = g.getFontMetrics().stringWidth(cost) + 14;

                g.setColor(Color.WHITE);
                g.fillRoundRect(mx - w / 2, my - 15, w, 30, 10, 10);
                g.setColor(Main.LINE);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(mx - w / 2, my - 15, w, 30, 10, 10);
                g.setColor(Main.INK);
                g.drawString(cost, mx - w / 2 + 7, my + 8);
            }

            for (int i = 0; i < Main.POS.length; i++) {
                boolean inTree = step != null && step.vertices()[i];
                int x = Main.POS[i][0];
                int y = Main.POS[i][1];

                g.setColor(inTree ? Main.DONE : Main.BOX);
                g.fillOval(x - 28, y - 28, 56, 56);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(3));
                g.drawOval(x - 25, y - 25, 50, 50);

                String name = Main.node(i);
                g.drawString(
                    name,
                    x - g.getFontMetrics().stringWidth(name) / 2,
                    y + 8
                );
            }

            g.dispose();
        }
    }

    // --------------------------------------------------------- disjoint set

    private static final class DisjointSet {
        private final int[] parent;
        private final int[] rank;

        private DisjointSet(int size) {
            parent = new int[size];
            rank = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i;
            }
        }

        private int find(int value) {
            if (parent[value] != value) {
                parent[value] = find(parent[value]);
            }
            return parent[value];
        }

        private void union(int first, int second) {
            int a = find(first);
            int b = find(second);

            if (a == b) {
                return;
            }

            if (rank[a] < rank[b]) {
                parent[a] = b;
            } else if (rank[a] > rank[b]) {
                parent[b] = a;
            } else {
                parent[b] = a;
                rank[a]++;
            }
        }
    }
}