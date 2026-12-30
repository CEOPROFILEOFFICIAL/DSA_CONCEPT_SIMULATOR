/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
class Prim {
    private final Main ui;

    private record Neighbor(int vertex, int weight, Main.Link edge) { }
    private record Candidate(int vertex, int weight) { }

    Prim(Main ui) {
        this.ui = ui;
    }

    void run(String input) {
        String start = input == null ? "" : input.trim().toUpperCase();

        if (!start.matches("[A-H]")) {
            throw new IllegalArgumentException(
                "Enter a starting vertex from A to H."
            );
        }

        int vertexCount = Main.POS.length;
        int source = start.charAt(0) - 'A';
        List<List<Neighbor>> adjacency = buildAdjacencyList(vertexCount);

        int[] key = new int[vertexCount];
        int[] parent = new int[vertexCount];
        boolean[] included = new boolean[vertexCount];
        Main.Link[] parentEdge = new Main.Link[vertexCount];

        Arrays.fill(key, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        key[source] = 0;

        MyLinkedList<Main.Link> mst = new MyLinkedList<>();
        int[] totalWeight = {0};
        int[] includedCount = {0};

        ui.table = () -> {
            String[][] rows = new String[vertexCount + 1][];
            rows[0] = new String[]{"Vertex", "Key", "Parent", "Status"};

            for (int i = 0; i < vertexCount; i++) {
                rows[i + 1] = new String[]{
                    Main.node(i),
                    key[i] == Integer.MAX_VALUE ? "∞" : "" + key[i],
                    parent[i] == -1 ? "-" : Main.node(parent[i]),
                    included[i] ? "Included" : "Waiting"
                };
            }
            return rows;
        };

        PriorityQueue<Candidate> queue = new PriorityQueue<>(
            (a, b) -> Integer.compare(a.weight(), b.weight())
        );

        queue.add(new Candidate(source, 0));

        ui.graph(
            "Start Prim's algorithm at vertex " + Main.node(source)
                + ". Its key is 0; all other keys are infinity.",
            tags(key),
            mst,
            null,
            Main.ACTIVE
        );

        while (!queue.isEmpty()) {
            Candidate candidate = queue.remove();
            int current = candidate.vertex();

            // Ignore stale queue entries.
            if (included[current]
                    || candidate.weight() != key[current]) {
                continue;
            }

            included[current] = true;
            includedCount[0]++;

            if (parentEdge[current] != null) {
                mst.addLast(parentEdge[current]);
                totalWeight[0] += parentEdge[current].cost();

                ui.graph(
                    "Select edge " + Main.node(parent[current]) + "-"
                        + Main.node(current) + " with weight "
                        + parentEdge[current].cost()
                        + ". Current MST total: " + totalWeight[0] + ".",
                    tags(key),
                    mst,
                    parentEdge[current],
                    Main.DONE
                );
            } else {
                ui.graph(
                    "Include starting vertex " + Main.node(current)
                        + ". It has no parent edge.",
                    tags(key),
                    mst,
                    null,
                    Main.ACTIVE
                );
            }

            for (Neighbor neighbor : adjacency.get(current)) {
                int next = neighbor.vertex();

                if (included[next]) {
                    continue;
                }

                ui.graph(
                    "Check edge " + Main.node(current) + "-"
                        + Main.node(next) + " with weight "
                        + neighbor.weight() + ".",
                    tags(key),
                    mst,
                    neighbor.edge(),
                    Main.ACTIVE
                );

                if (neighbor.weight() < key[next]) {
                    key[next] = neighbor.weight();
                    parent[next] = current;
                    parentEdge[next] = neighbor.edge();
                    queue.add(new Candidate(next, key[next]));

                    ui.graph(
                        "This is the cheapest known edge connecting "
                            + Main.node(next) + " to the growing tree. "
                            + "Update its key to " + key[next] + ".",
                        tags(key),
                        mst,
                        neighbor.edge(),
                        Main.DONE
                    );
                } else {
                    ui.graph(
                        "Keep the existing key for " + Main.node(next)
                            + "; this edge is not cheaper.",
                        tags(key),
                        mst,
                        neighbor.edge(),
                        Main.BAD
                    );
                }
            }
        }

        if (includedCount[0] != vertexCount) {
            ui.graph(
                "The graph is disconnected, so no spanning tree can include "
                    + "every vertex. Partial tree weight: "
                    + totalWeight[0] + ".",
                tags(key),
                mst,
                null,
                Main.BAD
            );
            return;
        }

        ui.graph(
            "Prim's algorithm is complete. The MST has "
                + mst.size() + " edges and total weight "
                + totalWeight[0] + ".",
            tags(key),
            mst,
            null,
            Main.DONE
        );
    }

    private List<List<Neighbor>> buildAdjacencyList(int vertexCount) {
        List<List<Neighbor>> adjacency = new ArrayList<>();

        for (int i = 0; i < vertexCount; i++) {
            adjacency.add(new ArrayList<>());
        }

        for (Main.Link edge : Main.LINKS) {
            if (edge.cost() < 0) {
                throw new IllegalArgumentException(
                    "Prim's algorithm requires non-negative edge weights."
                );
            }

            if (edge.a() < 0 || edge.a() >= vertexCount
                    || edge.b() < 0 || edge.b() >= vertexCount) {
                throw new IllegalArgumentException(
                    "The graph contains an edge with an invalid vertex."
                );
            }

            adjacency.get(edge.a()).add(
                new Neighbor(edge.b(), edge.cost(), edge)
            );
            adjacency.get(edge.b()).add(
                new Neighbor(edge.a(), edge.cost(), edge)
            );
        }

        return adjacency;
    }

    private String[] tags(int[] key) {
        String[] result = new String[key.length];

        for (int i = 0; i < key.length; i++) {
            result[i] = key[i] == Integer.MAX_VALUE
                ? "key ∞"
                : "key " + key[i];
        }

        return result;
    }
}