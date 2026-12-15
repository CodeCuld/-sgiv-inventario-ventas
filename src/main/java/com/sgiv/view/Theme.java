package com.sgiv.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;

final class Theme {
    static final Color NAVY = new Color(22, 42, 69);
    static final Color BLUE = new Color(38, 105, 190);
    static final Color BACKGROUND = new Color(244, 247, 251);
    static final Color SURFACE = Color.WHITE;
    static final Color TEXT = new Color(32, 46, 64);
    static final Color MUTED = new Color(106, 121, 140);
    static final Color BORDER = new Color(222, 229, 237);
    static final Color GREEN = new Color(27, 133, 91);

    private Theme() {}

    static void install() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.focus", new Color(0,0,0,0));
    }

    static JPanel surface(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    static void table(JTable table) {
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 239, 244));
        table.setSelectionBackground(new Color(226, 239, 255));
        table.setSelectionForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader h = table.getTableHeader();
        h.setUI(new javax.swing.plaf.basic.BasicTableHeaderUI());
        h.setOpaque(true);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 38));
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setForeground(MUTED);
        h.setBackground(new Color(248, 250, 252));
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
        h.setResizingAllowed(true);
        h.setReorderingAllowed(false);
        TableCellRenderer headerRenderer = (t, value, selected, focus, row, column) -> {
            JLabel label = new JLabel(value == null ? "" : value.toString());
            label.setOpaque(true);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(new Color(22, 42, 69));
            label.setBackground(new Color(232, 239, 248));
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER),
                    new EmptyBorder(0, 10, 0, 10)));
            label.setHorizontalAlignment(SwingConstants.LEFT);
            return label;
        };
        h.setDefaultRenderer(headerRenderer);
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setHeaderRenderer(headerRenderer);
        }
        table.setTableHeader(null);
    }

    static JPanel tableView(JTable table) {
        TableColumnModel columns = table.getColumnModel();
        JPanel headings = new JPanel(new GridLayout(1, columns.getColumnCount()));
        headings.setOpaque(true);
        headings.setBackground(new Color(232, 239, 248));
        for (int i = 0; i < columns.getColumnCount(); i++) {
            JLabel label = new JLabel(String.valueOf(columns.getColumn(i).getHeaderValue()));
            label.setOpaque(true);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(NAVY);
            label.setBackground(new Color(232, 239, 248));
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER),
                    new EmptyBorder(0, 10, 0, 10)));
            headings.add(label);
        }
        headings.setPreferredSize(new Dimension(100, 40));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(null);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        JPanel view = new JPanel(new BorderLayout(0, 0));
        view.setOpaque(true);
        view.setBackground(Color.WHITE);
        view.add(headings, BorderLayout.NORTH);
        view.add(scroll, BorderLayout.CENTER);
        return view;
    }

    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        // Use Swing's basic painter so the Windows native theme cannot replace
        // the chosen foreground with a low-contrast system color.
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBorder(new EmptyBorder(9, 15, 9, 15));
        b.setBackground(primary ? BLUE : SURFACE);
        b.setForeground(primary ? Color.WHITE : TEXT);
        if (!primary) b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(8,14,8,14)));
        return b;
    }
}
