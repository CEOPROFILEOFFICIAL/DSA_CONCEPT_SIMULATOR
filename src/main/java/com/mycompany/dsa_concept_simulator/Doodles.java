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

final class Doodles {

    private Doodles() {
    }

    private static void ink(Graphics2D g) {
        g.setColor(Theme.INK);
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    private static void box(Graphics2D g, int x, int y, int w, int h, Color fill, long seed) {
        g.setColor(fill);
        g.fillRect(x, y, w, h);
        ink(g);
        Theme.wobble(g, x, y, x + w, y, seed);
        Theme.wobble(g, x + w, y, x + w, y + h, seed + 1);
        Theme.wobble(g, x + w, y + h, x, y + h, seed + 2);
        Theme.wobble(g, x, y + h, x, y, seed + 3);
    }

    /** Bars of different heights: sorting. */
    static void bars(Graphics2D g, int x, int y, int w, int h) {
        double[] heights = {0.45, 0.8, 0.3, 0.95, 0.62};
        Color[] fills = {Theme.SURFACE, Theme.MUSTARD, Theme.SURFACE, Theme.ROSE, Theme.SURFACE};
        int barWidth = w / 5;

        for (int i = 0; i < 5; i++) {
            int barHeight = (int) (h * heights[i]);
            box(g, x + i * barWidth, y + h - barHeight, barWidth - 5, barHeight, fills[i], 11 + i * 7);
        }
        ink(g);
        Theme.wobble(g, x - 4, y + h + 3, x + w, y + h + 3, 90);
    }

    /** A magnifying glass over small boxes: searching. */
    static void magnifier(Graphics2D g, int x, int y, int w, int h) {
        int cell = w / 4;
        for (int i = 0; i < 4; i++) {
            box(g, x + i * cell, y + h - cell, cell - 5, cell - 5,
                i == 2 ? Theme.TOMATO : Theme.SURFACE, 30 + i * 5);
        }

        int d = (int) (h * 0.62);
        int cx = x + w / 2 - d / 4;
        int cy = y + 4;
        g.setColor(new Color(253, 249, 240, 235));
        g.fillOval(cx, cy, d, d);
        ink(g);
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(cx, cy, d, d);
        Theme.wobble(g, cx + d * 0.85, cy + d * 0.85, cx + d * 1.35, cy + d * 1.35, 77);
    }

    /** Dots joined by lines: graphs. */
    static void graph(Graphics2D g, int x, int y, int w, int h) {
        int[][] points = {
            {x + 8, y + h / 2}, {x + w / 3, y + 8}, {x + w * 2 / 3, y + h - 10},
            {x + w - 8, y + h / 3}
        };
        ink(g);
        int[][] links = {{0, 1}, {1, 2}, {2, 3}, {0, 2}};
        for (int i = 0; i < links.length; i++) {
            Theme.wobble(
                g, points[links[i][0]][0], points[links[i][0]][1],
                points[links[i][1]][0], points[links[i][1]][1], 40 + i
            );
        }
        Color[] fills = {Theme.SURFACE, Theme.MUSTARD, Theme.SURFACE, Theme.ROSE};
        for (int i = 0; i < points.length; i++) {
            g.setColor(fills[i]);
            g.fillOval(points[i][0] - 11, points[i][1] - 11, 22, 22);
            ink(g);
            g.drawOval(points[i][0] - 11, points[i][1] - 11, 22, 22);
        }
    }

    /** A flag and speed lines: racing. */
    static void flag(Graphics2D g, int x, int y, int w, int h) {
        ink(g);
        Theme.wobble(g, x + w * 0.35, y + h, x + w * 0.35, y, 55);

        Polygon cloth = new Polygon(
            new int[] {(int) (x + w * 0.35), x + w - 4, (int) (x + w * 0.35)},
            new int[] {y, y + h / 4, y + h / 2}, 3
        );
        g.setColor(Theme.TOMATO);
        g.fillPolygon(cloth);
        ink(g);
        g.drawPolygon(cloth);

        Theme.wobble(g, x, y + h * 0.7, x + w * 0.25, y + h * 0.7, 61);
        Theme.wobble(g, x + 6, y + h * 0.88, x + w * 0.3, y + h * 0.88, 62);
    }

    /** A speech bubble with a question mark: the quiz. */
    static void question(Graphics2D g, int x, int y, int w, int h) {
        int bubbleHeight = (int) (h * 0.78);
        g.setColor(Theme.SURFACE);
        g.fillRoundRect(x, y, w, bubbleHeight, 24, 24);
        g.fillPolygon(
            new int[] {x + w / 4, x + w / 4 + 16, x + w / 4 - 6},
            new int[] {y + bubbleHeight - 2, y + bubbleHeight - 2, y + h}, 3
        );
        ink(g);
        g.drawRoundRect(x, y, w, bubbleHeight, 24, 24);
        g.setColor(Theme.SURFACE);
        g.setStroke(new BasicStroke(4f));
        g.drawLine(x + w / 4 + 3, y + bubbleHeight - 1, x + w / 4 + 14, y + bubbleHeight - 1);
        ink(g);
        Theme.wobble(g, x + w / 4 - 6, y + h, x + w / 4 + 15, y + bubbleHeight, 66);

        g.setFont(Theme.heading(Math.max(24, (int) (h * 0.7))));
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(Theme.TOMATO);
        g.drawString(
            "?", x + (w - metrics.stringWidth("?")) / 2,
            y + (bubbleHeight + metrics.getAscent()) / 2 - 3
        );
    }

    /** Three flat layers: a stack. */
    static void layers(Graphics2D g, int x, int y, int w, int h) {
        Color[] fills = {Theme.SAGE, Theme.MUSTARD, Theme.ROSE};
        int layer = h / 3;
        for (int i = 2; i >= 0; i--) {
            int shift = i * 10;
            box(g, x + shift, y + i * layer, w - 30, layer - 6, fills[i], 120 + i * 9);
        }
    }

    /** Linked boxes joined by arrows: lists. */
    static void chain(Graphics2D g, int x, int y, int w, int h) {
        int size = Math.min(h, w / 4);
        for (int i = 0; i < 3; i++) {
            int bx = x + i * (size + 22);
            box(g, bx, y + (h - size) / 2, size, size,
                i == 1 ? Theme.MUSTARD : Theme.SURFACE, 140 + i * 6);
            if (i < 2) {
                ink(g);
                Theme.wobble(g, bx + size + 2, y + h / 2, bx + size + 19, y + h / 2, 150 + i);
            }
        }
    }
}