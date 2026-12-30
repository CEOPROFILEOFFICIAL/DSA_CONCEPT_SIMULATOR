/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

final class Theme {

    
    static final Color PAPER = new Color(244, 236, 222);
    static final Color SURFACE = new Color(253, 249, 240);
    static final Color INK = new Color(43, 33, 28);
    static final Color ESPRESSO = new Color(47, 36, 31);
    static final Color MUTED = new Color(112, 98, 86);
    static final Color LINE = new Color(214, 200, 178);

    // crayon colours: every section of the app has its own
    static final Color TOMATO = new Color(217, 93, 57);
    static final Color MUSTARD = new Color(238, 177, 54);
    static final Color SAGE = new Color(150, 184, 128);
    static final Color ROSE = new Color(232, 156, 146);
    static final Color PLUM = new Color(112, 66, 92);
    static final Color PINE = new Color(52, 112, 104);
    static final Color NOTE = new Color(252, 230, 140);

    // names used by older parts of the code
    static final Color BG = PAPER;
    static final Color SOFT = new Color(250, 245, 234);
    static final Color TINT = new Color(248, 236, 208);
    static final Color OUT = new Color(228, 220, 204);
    static final Color PRIMARY = TOMATO;
    static final Color PRIMARY_LIGHT = new Color(232, 122, 86);
    static final Color PRIMARY_DARK = ESPRESSO;
    static final Color CLAY = TOMATO;
    static final Color OCHRE = MUSTARD;
    static final Color BERRY = PLUM;
    static final Color SLATE = PINE;

    // meaning of the colours inside the simulations
    static final Color ACTIVE = new Color(214, 138, 22);
    static final Color DONE = new Color(92, 154, 82);
    static final Color BAD = new Color(176, 52, 44);
    static final Color BOX = new Color(150, 138, 122);

    static final String HEADING_FONT = "Georgia";
    static final int SHADOW = 4;

    private static BufferedImage grain;

    private Theme() {
    }

    // ---------------------------------------------------------------- fonts

    static Font heading(int size) {
        return new Font(HEADING_FONT, Font.BOLD, size);
    }

    static Font handwritten(int size) {
        return new Font(HEADING_FONT, Font.BOLD | Font.ITALIC, size);
    }

    // --------------------------------------------------------------- colours

    static boolean isLight(Color color) {
        double luminance = 0.299 * color.getRed()
            + 0.587 * color.getGreen() + 0.114 * color.getBlue();
        return luminance > 140;
    }

    /** Ink on light colours, cream on dark colours. */
    static Color textOn(Color background) {
        return isLight(background) ? INK : SURFACE;
    }

    /** The colour that belongs to a section of the app. */
    static Color section(String key) {
        return switch (key) {
            case "visualizer" -> TOMATO;
            case "search" -> MUSTARD;
            case "mst" -> SAGE;
            case "race" -> ROSE;
            case "challenge" -> PLUM;
            default -> PAPER;
        };
    }

    // -------------------------------------------------------------- drawing

    static void quality(Graphics2D g) {
        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON
        );
        g.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );
    }

    /** A flat card with an ink outline and a hard offset shadow. */
    static void card(Graphics2D g, int x, int y, int w, int h, int arc, Color fill) {
        g.setColor(INK);
        g.fillRoundRect(x + SHADOW, y + SHADOW, w, h, arc, arc);
        g.setColor(fill);
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setColor(INK);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);
    }

    /** Like card(), with a coloured band along the top. */
    static void cardWithBand(
            Graphics2D g, int x, int y, int w, int h, int arc,
            Color fill, Color band, int bandHeight) {

        card(g, x, y, w, h, arc, fill);

        Shape oldClip = g.getClip();
        g.clip(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc, arc));
        g.setColor(band);
        g.fillRect(x, y, w, bandHeight);
        g.setColor(INK);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x, y + bandHeight, x + w, y + bandHeight);
        g.setClip(oldClip);

        g.setColor(INK);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);
    }

    /** Very faint paper grain, so flat colours do not look digital. */
    static void paper(Graphics2D g, int width, int height) {
        if (grain == null) {
            grain = new BufferedImage(220, 220, BufferedImage.TYPE_INT_ARGB);
            Random random = new Random(7);
            for (int i = 0; i < 520; i++) {
                int x = random.nextInt(220);
                int y = random.nextInt(220);
                int alpha = 10 + random.nextInt(22);
                grain.setRGB(x, y, (alpha << 24) | 0x6B5642);
                if (random.nextInt(4) == 0) {
                    grain.setRGB((x + 1) % 220, y, (alpha << 24) | 0x6B5642);
                }
            }
        }

        Paint old = g.getPaint();
        g.setPaint(new TexturePaint(grain, new Rectangle(0, 0, 220, 220)));
        g.fillRect(0, 0, width, height);
        g.setPaint(old);
    }

    /** A line that wobbles a little, like it was drawn by hand. */
    static void wobble(Graphics2D g, double x1, double y1, double x2, double y2, long seed) {
        Random random = new Random(seed);
        int parts = Math.max(2, (int) (Math.hypot(x2 - x1, y2 - y1) / 12));

        Path2D.Double path = new Path2D.Double();
        path.moveTo(x1 + jitter(random), y1 + jitter(random));
        for (int i = 1; i < parts; i++) {
            double t = i / (double) parts;
            path.lineTo(
                x1 + (x2 - x1) * t + jitter(random),
                y1 + (y2 - y1) * t + jitter(random)
            );
        }
        path.lineTo(x2 + jitter(random), y2 + jitter(random));

        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
    }

    private static double jitter(Random random) {
        return (random.nextDouble() - 0.5) * 2.2;
    }

    /** A hand-drawn wavy underline. */
    static void squiggle(Graphics2D g, int x, int y, int width, Color color) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x, y);
        for (int i = 0; i <= width; i += 6) {
            path.lineTo(x + i, y + Math.sin(i / 7.0) * 3 + (i % 12 == 0 ? 0.6 : 0));
        }
        g.setColor(color);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
    }

    // ---------------------------------------------------------- look & feel

    /** Gives the standard Swing parts (sliders, bars, dialogs) the same palette. */
    static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new PaperTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
            // the default look is still fine
        }
    }

    private static final class PaperTheme extends DefaultMetalTheme {

        @Override
        public String getName() {
            return "Paper";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(INK);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(TOMATO);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(246, 214, 160);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(120, 104, 90);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(205, 192, 170);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(PAPER);
        }

        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(INK);
        }

        @Override
        protected ColorUIResource getWhite() {
            return new ColorUIResource(SURFACE);
        }
    }
}