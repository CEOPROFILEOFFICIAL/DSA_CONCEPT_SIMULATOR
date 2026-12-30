/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

class Hashing {

    enum Technique {
        CHAINING("Chaining", "Separate Chaining"),
        LINEAR("Linear Probing", "Linear Probing"),
        QUADRATIC("Quadratic Probing", "Quadratic Probing"),
        DOUBLE("Double Hashing", "Double Hashing");

        final String button;
        final String title;

        Technique(String button, String title) {
            this.button = button;
            this.title = title;
        }
    }

    /** A snapshot of the table, so every step can be drawn later. */
    private record View(
            int[] cells,
            int[][] chains,
            int hot,
            Color hotColor,
            int newBucket,
            int newPos,
            String calc1,
            String calc2,
            String waiting) {
    }

    private static final int EMPTY = Integer.MIN_VALUE;
    private static final Color EMPTY_COLOR = Theme.OUT;
    private static final int MAX_CHAIN_SHOWN = 5;

    private final Main ui;

    private Technique technique;
    private int m;
    private int[] cells;
    private final List<List<Integer>> chains = new ArrayList<>();

    private int collisions;
    private int probes;
    private int stored;

    Hashing(Main ui) {
        this.ui = ui;
    }

    // ------------------------------------------------------------------ run

    void run(Technique technique, String keyText, String sizeText) {
        this.technique = technique;
        this.m = parseSize(sizeText);
        int[] keys = parseKeys(keyText);

        cells = new int[m];
        Arrays.fill(cells, EMPTY);
        chains.clear();
        for (int i = 0; i < m; i++) {
            chains.add(new ArrayList<>());
        }
        collisions = 0;
        probes = 0;
        stored = 0;

        show(intro(),
            view(-1, null, -1, -1,
                "The table has " + m + " empty slots (0 to " + (m - 1) + ").",
                "Keys will be inserted one by one: " + join(keys, 0),
                waitingFrom(keys, 0)));

        for (int n = 0; n < keys.length; n++) {
            insert(keys[n], waitingFrom(keys, n + 1));
        }

        finish(keys.length);
    }

    private void insert(int key, String waiting) {
        int h = Math.floorMod(key, m);

        if (contains(key)) {
            show("Key " + key + " is already in the table, so it is skipped.",
                view(-1, null, -1, -1,
                    "Key " + key + " is already stored.",
                    "The same key is not added twice.", waiting));
            return;
        }

        if (technique == Technique.CHAINING) {
            insertChaining(key, h, waiting);
        } else {
            insertProbing(key, h, waiting);
        }
    }

    // ------------------------------------------------------------- chaining

    private void insertChaining(int key, int h, String waiting) {
        String hashLine = "h(" + key + ") = " + key + " mod " + m + " = " + h;
        List<Integer> chain = chains.get(h);

        show("Insert key " + key + ". The hash function gives " + hashLine
                + ", so the key belongs in bucket " + h + ".",
            view(h, Main.ACTIVE, -1, -1, hashLine,
                "Go to bucket " + h, waiting));

        if (chain.isEmpty()) {
            chain.add(key);
            stored++;
            show("Bucket " + h + " is empty, so " + key
                    + " is placed there. No collision.",
                view(h, Main.DONE, h, 0, hashLine,
                    "Bucket " + h + " was empty: " + key + " is stored directly",
                    waiting));
            return;
        }

        collisions++;
        String before = chainText(chain);

        show("Bucket " + h + " already holds " + before
                + ". Two keys with the same hash share a bucket: "
                + "this is a collision.",
            view(h, Main.BAD, -1, -1, hashLine,
                "Collision! Bucket " + h + " already holds " + before,
                waiting));

        chain.add(key);
        stored++;

        show("Chaining solves the collision by linking " + key
                + " at the end of the list in bucket " + h
                + ". No other key has to move.",
            view(h, Main.DONE, h, chain.size() - 1, hashLine,
                "Chaining: " + key + " is added to the list " + chainText(chain),
                waiting));
    }

    // -------------------------------------------------------------- probing

    private void insertProbing(int key, int h, String waiting) {
        int stepSize = technique == Technique.DOUBLE
            ? 1 + Math.floorMod(key, m - 1) : 0;

        String hashLine = technique == Technique.DOUBLE
            ? "h1(" + key + ") = " + key + " mod " + m + " = " + h
                + "     h2(" + key + ") = 1 + (" + key + " mod " + (m - 1)
                + ") = " + stepSize
            : "h(" + key + ") = " + key + " mod " + m + " = " + h;

        for (int i = 0; i < m; i++) {
            int slot = slotFor(h, stepSize, i);
            String formula = formula(h, stepSize, i, slot);

            if (i == 0) {
                show("Insert key " + key + ". The hash function gives "
                        + hashLine.replace("     ", ", ")
                        + ". The first slot to try is " + slot + ".",
                    view(slot, Main.ACTIVE, -1, -1, hashLine,
                        "First try: slot " + slot, waiting));
            } else {
                show("Probe " + i + ": " + formula + ". Check slot " + slot + ".",
                    view(slot, Main.ACTIVE, -1, -1, hashLine, formula, waiting));
            }
            probes++;

            if (cells[slot] == EMPTY) {
                cells[slot] = key;
                stored++;

                show(i == 0
                        ? "Slot " + slot + " is empty, so " + key
                            + " is stored there. No collision."
                        : "Slot " + slot + " is empty, so " + key
                            + " is finally stored there after " + i
                            + (i == 1 ? " collision." : " collisions."),
                    view(slot, Main.DONE, slot, -1, hashLine,
                        (i == 0 ? "Slot " + slot + " is empty" : formula)
                            + "  -> " + key + " is stored",
                        waiting));
                return;
            }

            collisions++;

            String next = i + 1 < m
                ? "Next probe: " + formula(h, stepSize, i + 1,
                    slotFor(h, stepSize, i + 1))
                : "No more probes are left.";

            show("Slot " + slot + " already holds " + cells[slot]
                    + ": collision! " + (i + 1 < m
                        ? "The probe sequence moves on to probe " + (i + 1) + "."
                        : "That was the last probe."),
                view(slot, Main.BAD, -1, -1, hashLine,
                    "Collision! Slot " + slot + " holds " + cells[slot]
                        + ". " + next,
                    waiting));
        }

        show("All " + m + " probes failed, so " + key + " cannot be stored."
                + (technique == Technique.QUADRATIC
                    ? " Quadratic probing only visits some slots, so it can "
                        + "fail even when the table is not full."
                    : " The table has no free slot left."),
            view(-1, null, -1, -1, hashLine,
                "No empty slot found after " + m + " probes: " + key
                    + " is not stored.",
                waiting));
    }

    private int slotFor(int h, int stepSize, int i) {
        return switch (technique) {
            case LINEAR -> Math.floorMod(h + i, m);
            case QUADRATIC -> Math.floorMod(h + i * i, m);
            case DOUBLE -> Math.floorMod(h + i * stepSize, m);
            default -> h;
        };
    }

    private String formula(int h, int stepSize, int i, int slot) {
        return switch (technique) {
            case LINEAR ->
                "(" + h + " + " + i + ") mod " + m + " = " + slot;
            case QUADRATIC ->
                "(" + h + " + " + i + "²) mod " + m + " = " + slot;
            case DOUBLE ->
                "(" + h + " + " + i + " × " + stepSize + ") mod " + m
                    + " = " + slot;
            default -> String.valueOf(slot);
        };
    }

    // --------------------------------------------------------------- finish

    private void finish(int keyCount) {
        String load = String.format(
            Locale.US, "%.2f", (double) stored / m
        );

        String second;
        if (technique == Technique.CHAINING) {
            int longest = 0;
            for (List<Integer> chain : chains) {
                longest = Math.max(longest, chain.size());
            }
            second = "Collisions: " + collisions + "     Longest chain: " + longest;
        } else {
            second = "Collisions: " + collisions + "     Total probes: " + probes;
        }

        show("All keys are processed. " + stored + " of " + keyCount
                + " keys are stored. The load factor is " + stored + " / "
                + m + " = " + load + ". " + second.replace("     ", ", ") + ".",
            view(-1, null, -1, -1,
                "Done!  Load factor = " + stored + " / " + m + " = " + load,
                second, "All keys have been inserted."));
    }

    private String intro() {
        String start = "Hashing stores each key at a position given by a hash "
            + "function: h(k) = k mod " + m + ". When two keys get the same "
            + "position, that is a collision. ";

        return switch (technique) {
            case CHAINING -> start + "Separate chaining keeps a list in "
                + "every bucket and adds the new key to that list.";
            case LINEAR -> start + "Linear probing checks the next slot, "
                + "then the next, until it finds an empty one: "
                + "(h + i) mod " + m + ".";
            case QUADRATIC -> start + "Quadratic probing jumps further each "
                + "time (1, 4, 9, ...): (h + i²) mod " + m + ". This avoids "
                + "long runs of filled slots.";
            case DOUBLE -> start + "Double hashing uses a second hash "
                + "function as the jump size: (h1 + i × h2) mod " + m
                + ", so different keys follow different paths.";
        };
    }

    private String rule() {
        return switch (technique) {
            case CHAINING -> "Collision rule: keep a list in every bucket "
                + "and add the new key to it";
            case LINEAR -> "Collision rule: try (h + i) mod " + m
                + " for i = 0, 1, 2, ...";
            case QUADRATIC -> "Collision rule: try (h + i²) mod " + m
                + " for i = 0, 1, 2, ...";
            case DOUBLE -> "Collision rule: try (h1 + i × h2) mod " + m
                + " for i = 0, 1, 2, ...   with h2 = 1 + (k mod " + (m - 1) + ")";
        };
    }

    // -------------------------------------------------------------- helpers

    private boolean contains(int key) {
        if (technique == Technique.CHAINING) {
            return chains.get(Math.floorMod(key, m)).contains(key);
        }
        for (int cell : cells) {
            if (cell == key) {
                return true;
            }
        }
        return false;
    }

    private static String chainText(List<Integer> chain) {
        StringBuilder text = new StringBuilder();
        for (int value : chain) {
            if (text.length() > 0) {
                text.append(" → ");
            }
            text.append(value);
        }
        return text.toString();
    }

    private static String join(int[] keys, int from) {
        StringBuilder text = new StringBuilder();
        for (int i = from; i < keys.length; i++) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(keys[i]);
        }
        return text.toString();
    }

    private static String waitingFrom(int[] keys, int from) {
        return from >= keys.length
            ? "No more keys waiting."
            : "Keys waiting: " + join(keys, from);
    }

    private static int parseSize(String text) {
        int size = Integer.parseInt(text.trim());
        if (size < 5 || size > 13) {
            throw new IllegalArgumentException(
                "The table size must be between 5 and 13."
            );
        }
        return size;
    }

    private static int[] parseKeys(String text) {
        String[] parts = text.trim().split("[\\s,]+");
        List<Integer> keys = new ArrayList<>();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            int key = Integer.parseInt(part);
            if (key < 0) {
                throw new IllegalArgumentException(
                    "Keys must be zero or positive whole numbers."
                );
            }
            keys.add(key);
        }

        if (keys.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one key.");
        }
        if (keys.size() > 12) {
            throw new IllegalArgumentException("Use at most 12 keys.");
        }

        return keys.stream().mapToInt(Integer::intValue).toArray();
    }

    // ------------------------------------------------------------- drawing

    private View view(
            int hot, Color hotColor, int newBucket, int newPos,
            String calc1, String calc2, String waiting) {

        int[][] chainCopy = new int[m][];
        for (int i = 0; i < m; i++) {
            chainCopy[i] = chains.get(i).stream()
                .mapToInt(Integer::intValue).toArray();
        }

        return new View(
            cells.clone(), chainCopy, hot, hotColor,
            newBucket, newPos, calc1, calc2, waiting
        );
    }

    private void show(String text, View view) {
        // Copy the values the drawing needs, so later steps cannot change it.
        Technique shownTechnique = technique;
        int shownSize = m;
        String shownRule = rule();

        ui.step(text, g -> draw(g, shownTechnique, shownSize, shownRule, view));
    }

    private static void draw(
            Graphics2D g, Technique technique, int m, String rule, View v) {

        Font oldFont = g.getFont();
        Font bold = new Font("Segoe UI", Font.BOLD, 16);
        Font plain = new Font("Segoe UI", Font.PLAIN, 14);

        g.setFont(bold);
        Main.write(g, technique.title + "   |   table size m = " + m
            + "   |   hash function: h(k) = k mod " + m, 40, 30);

        g.setFont(plain);
        Main.write(g, rule, 40, 52);

        // the calculation box
        g.setColor(Theme.TINT);
        g.fillRoundRect(40, 66, 920, 64, 14, 14);
        g.setColor(Theme.INK);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(40, 66, 920, 64, 14, 14);

        g.setFont(bold);
        Main.write(g, v.calc1(), 58, 94);
        Main.write(g, v.calc2(), 58, 118);

        g.setFont(plain);
        Main.write(g, v.waiting(), 40, 158);

        int cellWidth = Math.min(80, 900 / m);
        int left = (1000 - cellWidth * m) / 2;
        int top = 192;
        boolean chaining = technique == Technique.CHAINING;

        for (int i = 0; i < m; i++) {
            int x = left + i * cellWidth;
            int boxWidth = cellWidth - 8;

            Color color;
            if (i == v.hot()) {
                color = v.hotColor();
            } else if (chaining) {
                color = Main.BOX;
            } else {
                color = v.cells()[i] == EMPTY ? EMPTY_COLOR : Theme.PINE;
            }

            if (chaining) {
                Main.box(g, x + 4, top, boxWidth, 40, i, color);
                drawChain(g, v, i, x + 4, boxWidth, top + 40);
            } else {
                g.setFont(plain);
                String index = String.valueOf(i);
                g.setColor(Main.INK);
                g.drawString(
                    index,
                    x + 4 + (boxWidth - g.getFontMetrics().stringWidth(index)) / 2,
                    top - 8
                );

                g.setFont(bold);
                Main.box(
                    g, x + 4, top, boxWidth, 46,
                    v.cells()[i] == EMPTY ? "" : v.cells()[i], color
                );
            }
        }

        g.setFont(oldFont);
    }

    private static void drawChain(
            Graphics2D g, View v, int bucket, int x, int width, int startY) {

        int[] chain = v.chains()[bucket];
        int shown = Math.min(chain.length, MAX_CHAIN_SHOWN);
        int lastY = startY;

        for (int j = 0; j < shown; j++) {
            int y = startY + 14 + j * 33;

            g.setColor(Main.INK);
            g.setStroke(new BasicStroke(2));
            g.drawLine(x + width / 2, lastY, x + width / 2, y);

            boolean last = j == MAX_CHAIN_SHOWN - 1 && chain.length > MAX_CHAIN_SHOWN;
            Color color = bucket == v.newBucket() && j == v.newPos()
                ? Main.DONE : Theme.PINE;

            Main.box(
                g, x, y, width, 28,
                last ? "+" + (chain.length - j) : chain[j], color
            );
            lastY = y + 28;
        }
    }
}