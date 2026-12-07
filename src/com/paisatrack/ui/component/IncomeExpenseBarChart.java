package com.paisatrack.ui.component;

import com.paisatrack.service.ReportService.MonthlyComparison;
import com.paisatrack.ui.Theme;
import com.paisatrack.util.CurrencyFormatter;
import com.paisatrack.util.DateUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Collections;
import java.util.List;

/**
 * Dynamic Java 2D grouped bar chart comparing monthly Income vs Expenses.
 */
public class IncomeExpenseBarChart extends JPanel {

    private List<MonthlyComparison> data = Collections.emptyList();

    public IncomeExpenseBarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 250));
    }

    public void setData(List<MonthlyComparison> data) {
        this.data = data == null ? Collections.emptyList() : data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Legend at top right
        g2.setFont(Theme.FONT_SMALL);
        int legendY = 14;
        g2.setColor(Theme.INCOME);
        g2.fillRoundRect(w - 165, legendY - 9, 10, 10, 3, 3);
        g2.setColor(Theme.TEXT_SECONDARY);
        g2.drawString("Income", w - 150, legendY);

        g2.setColor(Theme.EXPENSE);
        g2.fillRoundRect(w - 85, legendY - 9, 10, 10, 3, 3);
        g2.setColor(Theme.TEXT_SECONDARY);
        g2.drawString("Expense", w - 70, legendY);

        boolean hasAnyValue = data.stream().anyMatch(d -> d.getIncome() > 0 || d.getExpense() > 0);
        if (data.isEmpty() || !hasAnyValue) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String msg = "No monthly income or expense data yet.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int padLeft = 58;
        int padRight = 18;
        int padTop = 28;
        int padBottom = 34;
        int chartW = Math.max(10, w - padLeft - padRight);
        int chartH = Math.max(10, h - padTop - padBottom);

        double maxVal = data.stream()
                .mapToDouble(d -> Math.max(d.getIncome(), d.getExpense()))
                .max()
                .orElse(1000.0);
        if (maxVal <= 0) maxVal = 1000.0;
        maxVal *= 1.15; // 15% headroom

        // Horizontal gridlines
        int gridLines = 4;
        g2.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        for (int i = 0; i <= gridLines; i++) {
            int y = padTop + chartH - (int) ((double) i / gridLines * chartH);
            g2.setColor(new Color(226, 232, 240));
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            double val = (maxVal / gridLines) * i;
            String label = CurrencyFormatter.formatCompact(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(label, padLeft - fm.stringWidth(label) - 8, y + 4);
        }

        int n = data.size();
        double groupWidth = (double) chartW / n;
        int barWidth = Math.max(10, Math.min(24, (int) (groupWidth * 0.28)));
        int gap = 4;

        for (int i = 0; i < n; i++) {
            MonthlyComparison mc = data.get(i);
            int groupCenter = padLeft + (int) ((i + 0.5) * groupWidth);

            int incH = (int) ((mc.getIncome() / maxVal) * chartH);
            int expH = (int) ((mc.getExpense() / maxVal) * chartH);

            int incX = groupCenter - barWidth - gap / 2;
            int expX = groupCenter + gap / 2;

            if (incH > 0) {
                g2.setColor(Theme.INCOME);
                g2.fill(new RoundRectangle2D.Double(incX, padTop + chartH - incH, barWidth, incH, 5, 5));
            }
            if (expH > 0) {
                g2.setColor(Theme.EXPENSE);
                g2.fill(new RoundRectangle2D.Double(expX, padTop + chartH - expH, barWidth, expH, 5, 5));
            }

            // Month label
            String monthLabel = DateUtils.formatMonth(mc.getMonth());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(monthLabel, groupCenter - fm.stringWidth(monthLabel) / 2, padTop + chartH + 18);
        }

        g2.dispose();
    }
}
