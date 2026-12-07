package com.paisatrack.ui.component;

import com.paisatrack.ui.Theme;
import com.paisatrack.util.CurrencyFormatter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.Collections;
import java.util.Map;

/**
 * Dynamic Java 2D donut chart displaying category-wise expense distribution.
 */
public class CategoryPieChart extends JPanel {

    private static final Color[] PALETTE = {
            new Color(79, 70, 229),   // Indigo
            new Color(239, 68, 68),   // Rose
            new Color(245, 158, 11),  // Amber
            new Color(16, 185, 129),  // Emerald
            new Color(59, 130, 246),  // Blue
            new Color(139, 92, 246),  // Violet
            new Color(20, 184, 166),  // Teal
            new Color(236, 72, 153)   // Pink
    };

    private Map<String, Double> data = Collections.emptyMap();

    public CategoryPieChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 250));
    }

    public void setData(Map<String, Double> data) {
        this.data = data == null ? Collections.emptyMap() : data;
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
        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();

        if (data.isEmpty() || total <= 0) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String msg = "No expense data for this period.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int diameter = Math.max(80, Math.min(h - 24, (int) (w * 0.45)));
        int pieX = 16;
        int pieY = (h - diameter) / 2;

        double startAngle = 90.0;
        int colorIndex = 0;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double angle = (entry.getValue() / total) * 360.0;
            g2.setColor(PALETTE[colorIndex % PALETTE.length]);
            g2.fill(new Arc2D.Double(pieX, pieY, diameter, diameter, startAngle, -angle, Arc2D.PIE));
            startAngle -= angle;
            colorIndex++;
        }

        // Donut hole
        int holeSize = (int) (diameter * 0.56);
        int holeX = pieX + (diameter - holeSize) / 2;
        int holeY = pieY + (diameter - holeSize) / 2;
        g2.setColor(Theme.CARD_BG);
        g2.fill(new Ellipse2D.Double(holeX, holeY, holeSize, holeSize));

        // Center total
        g2.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        g2.setColor(Theme.TEXT_MUTED);
        String totalLbl = "Total";
        FontMetrics fmSmall = g2.getFontMetrics();
        g2.drawString(totalLbl, pieX + (diameter - fmSmall.stringWidth(totalLbl)) / 2, pieY + diameter / 2 - 4);

        g2.setFont(Theme.FONT_BODY_BOLD);
        g2.setColor(Theme.TEXT_PRIMARY);
        String valLbl = CurrencyFormatter.formatCompact(total);
        FontMetrics fmBold = g2.getFontMetrics();
        g2.drawString(valLbl, pieX + (diameter - fmBold.stringWidth(valLbl)) / 2, pieY + diameter / 2 + 14);

        // Legend on right
        int legendX = pieX + diameter + 22;
        int legendY = Math.max(22, (h - Math.min(data.size(), 7) * 24) / 2 + 12);
        int idx = 0;
        g2.setFont(Theme.FONT_SMALL);
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            if (idx >= 7) {
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("+ " + (data.size() - 7) + " more categories", legendX, legendY + idx * 24);
                break;
            }
            Color c = PALETTE[idx % PALETTE.length];
            int y = legendY + idx * 24;
            g2.setColor(c);
            g2.fillRoundRect(legendX, y - 9, 10, 10, 3, 3);

            double pct = (entry.getValue() / total) * 100.0;
            String label = String.format("%s (%.0f%%)", entry.getKey(), pct);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString(label, legendX + 16, y);
            idx++;
        }

        g2.dispose();
    }
}
