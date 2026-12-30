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

class Dijkstra {
    private final Main ui;

    private record Neighbor(int vertex, int weight, Main.Link edge) { }
    private record QueueEntry(int vertex, int distance) { }

    Dijkstra(Main ui) {
        this.ui = ui;
    }

    void run(String input) {
        String cleaned = input == null
            ? ""
            : input.toUpperCase().replaceAll("[^A-Z]", "");

        if (!cleaned.matches("[A-H]{2}")) {
            throw new IllegalArgumentException(
                "Enter a start and destination from A to H, for example A H."
            );
        }

        int source = cleaned.charAt(0) - 'A';
        int destination = cleaned.charAt(1) - 'A';
        int vertexCount = Main.POS.length;

        List<List<Neighbor>> adjacency = buildAdjacencyList(vertexCount);

        int[] distance = new int[vertexCount];
        int[] previous = new int[vertexCount];
        boolean[] settled = new boolean[vertexCount];
        Main.Link[] parentEdge = new Main.Link[vertexCount];

        Arrays.fill(distance, Integer.MAX_VALUE);
        Arrays.fill(previous, -1);
        distance[source] = 0;

        ui.table = () -> {
            String[][] rows = new String[vertexCount + 1][];
            rows[0] = new String[]{"Node", "Status", "Distance", "Previous"};

            for (int i = 0; i < vertexCount; i++) {
                rows[i + 1] = new String[]{
                    Main.node(i),
                    settled[i] ? "Permanent"
                        : distance[i] != Integer.MAX_VALUE ? "Temporary" : "-",
                    distance[i] == Integer.MAX_VALUE ? "∞" : "" + distance[i],
                    previous[i] == -1 ? "-" : Main.node(previous[i])
                };
            }
            return rows;
        };

        MyLinkedList<Main.Link> tree = new MyLinkedList<>();
        PriorityQueue<QueueEntry> queue = new PriorityQueue<>(
            (a, b) -> Integer.compare(a.distance(), b.distance())
        );
        queue.add(new QueueEntry(source, 0));

        ui.graph(
            "Start at " + Main.node(source)
                + ". Its distance is 0; all other distances are infinity.",
            tags(distance),
            tree,
            null,
            Main.ACTIVE
        );

        while (!queue.isEmpty()) {
            QueueEntry entry = queue.remove();
            int current = entry.vertex();

            // Ignore outdated queue entries.
            if (settled[current] || entry.distance() != distance[current]) {
                continue;
            }

            settled[current] = true;

            if (parentEdge[current] != null) {
                tree.addLast(parentEdge[current]);
            }

            ui.graph(
                "Choose the unsettled vertex with the smallest temporary "
                    + "distance: " + Main.node(current) + " = "
                    + distance[current] + ". Mark it permanent.",
                tags(distance),
                tree,
                null,
                Main.ACTIVE
            );

            if (current == destination) {
                break;
            }

            for (Neighbor neighbor : adjacency.get(current)) {
                int next = neighbor.vertex();

                if (settled[next]) {
                    continue;
                }

                int candidate = distance[current] + neighbor.weight();

                ui.graph(
                    "Check " + Main.node(current) + " to "
                        + Main.node(next) + ": " + distance[current]
                        + " + " + neighbor.weight() + " = " + candidate + ".",
                    tags(distance),
                    tree,
                    neighbor.edge(),
                    Main.ACTIVE
                );

                if (candidate < distance[next]) {
                    distance[next] = candidate;
                    previous[next] = current;
                    parentEdge[next] = neighbor.edge();
                    queue.add(new QueueEntry(next, candidate));

                    ui.graph(
                        "A shorter route to " + Main.node(next)
                            + " was found through " + Main.node(current)
                            + ". Update its distance to " + candidate + ".",
                        tags(distance),
                        tree,
                        neighbor.edge(),
                        Main.DONE
                    );
                }
            }
        }

        if (distance[destination] == Integer.MAX_VALUE) {
            ui.graph(
                "There is no path from " + Main.node(source)
                    + " to " + Main.node(destination) + ".",
                tags(distance),
                tree,
                null,
                Main.BAD
            );
            return;
        }

        MyLinkedList<Main.Link> pathEdges = new MyLinkedList<>();
        StringBuilder route = new StringBuilder(Main.node(destination));

        for (int vertex = destination; vertex != source; vertex = previous[vertex]) {
            Main.Link edge = parentEdge[vertex];

            // Defensive guard in case the graph data is inconsistent.
            if (edge == null || previous[vertex] == -1) {
                ui.graph(
                    "Could not reconstruct the path from "
                        + Main.node(source) + " to " + Main.node(destination) + ".",
                    tags(distance),
                    pathEdges,
                    null,
                    Main.BAD
                );
                return;
            }

            pathEdges.addFirst(edge);
            route.insert(0, Main.node(previous[vertex]) + " → ");
        }

        ui.graph(
            "Shortest path: " + route
                + ". Total distance: " + distance[destination] + ".",
            tags(distance),
            pathEdges,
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
                    "Dijkstra requires non-negative edge weights."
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

    private String[] tags(int[] distance) {
        String[] result = new String[distance.length];

        for (int i = 0; i < distance.length; i++) {
            result[i] = distance[i] == Integer.MAX_VALUE
                ? "dist ∞"
                : "dist " + distance[i];
        }

        return result;
    }
}