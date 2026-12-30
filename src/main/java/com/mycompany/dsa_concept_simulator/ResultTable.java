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
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Set;

final class ResultTable {

    private static final Color HEADER_BG = Theme.PRIMARY_DARK;
    private static final Color STRIPE = new Color(250, 247, 240);
    private static final Color WINNER = new Color(226, 240, 214);
    private static final int MIN_ROW_HEIGHT = 36;
    private static final int HEADER_HEIGHT = 40;

    static final String HIGHLIGHT_ROW = "highlightRow";
    private static final String MEASURING = "measuring";

    private ResultTable() {
    }

    /**
     * Creates a read-only, styled table.
     *
     * @param leftColumns columns whose text is aligned to the left
     * @param wrapColumns columns whose text may run over several lines
     * @param weights relative width of every column
     */
    static JTable create(
            DefaultTableModel model,
            Set<Integer> leftColumns,
            Set<Integer> wrapColumns,
            int... weights) {

        JTable table = new JTable(model);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setRowHeight(MIN_ROW_HEIGHT);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setDefaultRenderer(
            Object.class, new CellRenderer(leftColumns, wrapColumns)
        );

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(10, HEADER_HEIGHT));
        header.setDefaultRenderer(new HeaderRenderer(leftColumns));

        for (int i = 0; i < weights.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(weights[i]);
        }

        return table;
    }

    /** Puts the table in a scroll pane that is exactly as tall as the rows. */
    static JScrollPane wrap(JTable table, Set<Integer> wrapColumns) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.INK, 2));
        scroll.getViewport().setBackground(Theme.SURFACE);

        table.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fit(table, scroll, wrapColumns);
            }
        });

        return scroll;
    }

    /** Re-measures the rows (wrapped text) and the height of the scroll pane. */
    static void fit(JTable table, JScrollPane scroll, Set<Integer> wrapColumns) {
        int total = 0;
        table.putClientProperty(MEASURING, true);

        for (int row = 0; row < table.getRowCount(); row++) {
            int height = MIN_ROW_HEIGHT;

            for (int column : wrapColumns) {
                Component cell = table.prepareRenderer(
                    table.getCellRenderer(row, column), row, column
                );
                cell.setSize(
                    table.getColumnModel().getColumn(column).getWidth(),
                    Short.MAX_VALUE
                );
                height = Math.max(height, cell.getPreferredSize().height + 4);
            }

            if (table.getRowHeight(row) != height) {
                table.setRowHeight(row, height);
            }
            total += height;
        }

        table.putClientProperty(MEASURING, false);
        table.repaint();

        int wanted = total + HEADER_HEIGHT + 4;
        if (scroll.getPreferredSize().height != wanted) {
            scroll.setPreferredSize(new Dimension(10, wanted));
            scroll.revalidate();
        }
    }

    // ------------------------------------------------------------ renderers

    private static final class CellRenderer implements TableCellRenderer {

        private final JLabel label = new JLabel();
        private final JTextArea area = new JTextArea();
        private final Set<Integer> left;
        private final Set<Integer> wrap;

        CellRenderer(Set<Integer> left, Set<Integer> wrap) {
            this.left = left;
            this.wrap = wrap;

            label.setOpaque(true);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {

            Object marked = table.getClientProperty(HIGHLIGHT_ROW);
            boolean highlight = marked instanceof Set<?> rows
                && rows.contains(row);

            Color background = highlight ? WINNER
                : row % 2 == 0 ? Theme.SURFACE : STRIPE;
            String text = value == null ? "" : value.toString();

            var border = new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Main.LINE),
                new EmptyBorder(6, 14, 6, 14)
            );

            if (wrap.contains(column)) {
                area.setText(text);
                area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                area.setForeground(Main.INK);
                area.setBackground(background);

                // Centre the text vertically, like the other columns.
                int pad = 6;
                if (!Boolean.TRUE.equals(table.getClientProperty(MEASURING))) {
                    area.setBorder(new EmptyBorder(0, 14, 0, 14));
                    area.setSize(
                        table.getColumnModel().getColumn(column).getWidth(),
                        Short.MAX_VALUE
                    );
                    int textHeight = area.getPreferredSize().height;
                    pad = Math.max(6, (table.getRowHeight(row) - textHeight) / 2);
                }

                area.setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Main.LINE),
                    new EmptyBorder(pad, 14, pad, 14)
                ));
                return area;
            }

            label.setText(text);
            label.setFont(new Font(
                "Segoe UI",
                column == 0 || highlight ? Font.BOLD : Font.PLAIN,
                14
            ));
            label.setForeground(Main.INK);
            label.setBackground(background);
            label.setBorder(border);
            label.setHorizontalAlignment(
                left.contains(column) ? SwingConstants.LEFT : SwingConstants.CENTER
            );
            return label;
        }
    }

    private static final class HeaderRenderer implements TableCellRenderer {

        private final JLabel label = new JLabel();
        private final Set<Integer> left;

        HeaderRenderer(Set<Integer> left) {
            this.left = left;
            label.setOpaque(true);
            label.setBackground(HEADER_BG);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setBorder(new EmptyBorder(0, 10, 0, 10));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {

            label.setText(value == null ? "" : value.toString());
            label.setHorizontalAlignment(
                left.contains(column) ? SwingConstants.LEFT : SwingConstants.CENTER
            );
            return label;
        }
    }
}