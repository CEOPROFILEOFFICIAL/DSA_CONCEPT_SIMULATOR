/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.util.Arrays;
class Kruskal {
    private final Main ui;

    Kruskal(Main ui) {
        this.ui = ui;
    }

    void run() {
        int vertexCount = Main.POS.length;
        Main.Link[] edges = Main.LINKS.clone();

        for (Main.Link edge : edges) {
            if (edge.cost() < 0) {
                throw new IllegalArgumentException(
                    "Kruskal's algorithm requires non-negative edge weights."
                );
            }
            if (edge.a() < 0 || edge.a() >= vertexCount
                    || edge.b() < 0 || edge.b() >= vertexCount) {
                throw new IllegalArgumentException(
                    "The graph contains an edge with an invalid vertex."
                );
            }
        }

        Arrays.sort(edges, (a, b) -> Integer.compare(a.cost(), b.cost()));

        DisjointSetUnion sets = new DisjointSetUnion(vertexCount);
        MyLinkedList<Main.Link> mst = new MyLinkedList<>();
        String[] status = new String[edges.length];
        Arrays.fill(status, "Waiting");

        int[] totalWeight = {0};

        ui.table = () -> {
            String[][] rows = new String[edges.length + 1][];
            rows[0] = new String[]{"Edge", "Cost", "Status"};

            for (int i = 0; i < edges.length; i++) {
                rows[i + 1] = new String[]{
                    Main.node(edges[i].a()) + "-" + Main.node(edges[i].b()),
                    "" + edges[i].cost(),
                    status[i]
                };
            }
            return rows;
        };

        ui.graph(
            "Sort all graph edges from lowest weight to highest. "
                + "Each vertex starts in its own set.",
            tags(sets, vertexCount),
            mst,
            null,
            Main.ACTIVE
        );

        for (int i = 0; i < edges.length && mst.size() < vertexCount - 1; i++) {
            Main.Link edge = edges[i];
            String edgeName =
                Main.node(edge.a()) + "-" + Main.node(edge.b());

            status[i] = "Checking";

            ui.graph(
                "Consider edge " + edgeName + " with weight "
                    + edge.cost() + ". Check whether its endpoints "
                    + "are already connected.",
                tags(sets, vertexCount),
                mst,
                edge,
                Main.ACTIVE
            );

            if (sets.find(edge.a()) == sets.find(edge.b())) {
                status[i] = "Rejected";

                ui.graph(
                    "Reject edge " + edgeName
                        + ". Its endpoints are already connected, "
                        + "so adding it would create a cycle. "
                        + "Current MST total: " + totalWeight[0] + ".",
                    tags(sets, vertexCount),
                    mst,
                    edge,
                    Main.BAD
                );
                continue;
            }

            sets.union(edge.a(), edge.b());
            mst.addLast(edge);
            status[i] = "Accepted";
            totalWeight[0] += edge.cost();

            ui.graph(
                "Accept edge " + edgeName + ". It connects two separate "
                    + "sets without creating a cycle. Current MST total: "
                    + totalWeight[0] + ".",
                tags(sets, vertexCount),
                mst,
                edge,
                Main.DONE
            );
        }

        if (mst.size() != vertexCount - 1) {
            ui.graph(
                "The graph is disconnected, so a complete spanning tree "
                    + "cannot be formed. Partial tree weight: "
                    + totalWeight[0] + ".",
                tags(sets, vertexCount),
                mst,
                null,
                Main.BAD
            );
            return;
        }

        ui.graph(
            "Kruskal's algorithm is complete. The MST has "
                + mst.size() + " edges and total weight "
                + totalWeight[0] + ".",
            tags(sets, vertexCount),
            mst,
            null,
            Main.DONE
        );
    }

    private String[] tags(DisjointSetUnion sets, int vertexCount) {
        String[] result = new String[vertexCount];

        for (int i = 0; i < vertexCount; i++) {
            result[i] = "set " + Main.node(sets.find(i));
        }

        return result;
    }

    /** Disjoint Set Union with path compression and union by rank. */
    private static final class DisjointSetUnion {
        private final int[] parent;
        private final int[] rank;

        private DisjointSetUnion(int size) {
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
            int rootFirst = find(first);
            int rootSecond = find(second);

            if (rootFirst == rootSecond) {
                return;
            }

            if (rank[rootFirst] < rank[rootSecond]) {
                parent[rootFirst] = rootSecond;
            } else if (rank[rootFirst] > rank[rootSecond]) {
                parent[rootSecond] = rootFirst;
            } else {
                parent[rootSecond] = rootFirst;
                rank[rootFirst]++;
            }
        }
    }
}