package com.paisatrack.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Centralized design tokens and Swing styling helpers for PaisaTrack.
 */
public final class Theme {

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);        // #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);     // #1E293B
    public static final Color SIDEBAR_ACTIVE = new Color(30, 41, 59);    // #1E293B
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);   // #CBD5E1
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;

    public static final Color CANVAS_BG = new Color(241, 245, 249);      // #F1F5F9
    public static final Color CARD_BG = Color.WHITE;
    public static final Color CARD_BORDER = new Color(226, 232, 240);    // #E2E8F0

    public static final Color PRIMARY = new Color(79, 70, 229);          // #4F46E5
    public static final Color PRIMARY_DARK = new Color(67, 56, 202);     // #4338CA
    public static final Color PRIMARY_SOFT = new Color(238, 242, 255);   // #EEF2FF

    public static final Color INCOME = new Color(16, 185, 129);          // #10B981
    public static final Color INCOME_SOFT = new Color(236, 253, 245);    // #ECFDF5

    public static final Color EXPENSE = new Color(239, 68, 68);          // #EF4444
    public static final Color EXPENSE_SOFT = new Color(254, 242, 242);   // #FEF2F2

    public static final Color WARNING = new Color(245, 158, 11);         // #F59E0B
    public static final Color WARNING_SOFT = new Color(255, 251, 235);   // #FFFBEB

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);      // #0F172A
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);   // #475569
    public static final Color TEXT_MUTED = new Color(148, 163, 184);     // #94A3B8

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);

    private Theme() {
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton incomeButton(String text) {
        return createButton(text, INCOME, Color.WHITE);
    }

    public static JButton expenseButton(String text) {
        return createButton(text, EXPENSE, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        JButton btn = createButton(text, new Color(226, 232, 240), TEXT_PRIMARY);
        return btn;
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(inputBorder());
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(12, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CARD_BORDER));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static Color parseHexColor(String hex, Color fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }
        try {
            return Color.decode(hex.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
