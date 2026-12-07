package com.paisatrack.ui.component;

import com.paisatrack.ui.Theme;
import com.paisatrack.util.CurrencyFormatter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Dynamic Java 2D area/line chart visualizing daily spending trends.
 */
public class SpendingTrendChart extends JPanel {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("dd MMM");
    private Map<LocalDate, Double> data = Collections.emptyMap();

    public SpendingTrendChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
    }

    public void setData(Map<LocalDate, Double> data) {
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

        if (data.isEmpty()) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String msg = "No daily spending trend data for this month.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int padLeft = 56;
        int padRight = 24;
        int padTop = 20;
        int padBottom = 32;
        int chartW = Math.max(10, w - padLeft - padRight);
        int chartH = Math.max(10, h - padTop - padBottom);

        double maxVal = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(100.0) * 1.15;
        if (maxVal <= 0) maxVal = 100.0;

        // Gridlines
        g2.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        for (int i = 0; i <= 3; i++) {
            int y = padTop + chartH - (int) ((double) i / 3 * chartH);
            g2.setColor(new Color(226, 232, 240));
            g2.drawLine(padLeft, y, padLeft + chartW, y);
            String lbl = CurrencyFormatter.formatCompact((maxVal / 3) * i);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(lbl, padLeft - fm.stringWidth(lbl) - 8, y + 4);
        }

        List<Map.Entry<LocalDate, Double>> entries = new ArrayList<>(data.entrySet());
        int n = entries.size();

        Path2D.Double linePath = new Path2D.Double();
        Path2D.Double areaPath = new Path2D.Double();

        int[] xs = new int[n];
        int[] ys = new int[n];

        for (int i = 0; i < n; i++) {
            double xRatio = n == 1 ? 0.5 : (double) i / (n - 1);
            xs[i] = padLeft + (int) (xRatio * chartW);
            ys[i] = padTop + chartH - (int) ((entries.get(i).getValue() / maxVal) * chartH);
            if (i == 0) {
                linePath.moveTo(xs[i], ys[i]);
                areaPath.moveTo(xs[i], padTop + chartH);
                areaPath.lineTo(xs[i], ys[i]);
            } else {
                linePath.lineTo(xs[i], ys[i]);
                areaPath.lineTo(xs[i], ys[i]);
            }
        }
        areaPath.lineTo(xs[n - 1], padTop + chartH);
        areaPath.closePath();

        // Gradient fill under line
        GradientPaint gp = new GradientPaint(
                0, padTop, new Color(79, 70, 229, 65),
                0, padTop + chartH, new Color(79, 70, 229, 5)
        );
        g2.setPaint(gp);
        g2.fill(areaPath);

        // Line
        g2.setColor(Theme.PRIMARY);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(linePath);

        // Data points & X-axis labels
        int step = Math.max(1, n / 6);
        for (int i = 0; i < n; i++) {
            g2.setColor(Theme.PRIMARY);
            g2.fill(new Ellipse2D.Double(xs[i] - 4, ys[i] - 4, 8, 8));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(xs[i] - 2, ys[i] - 2, 4, 4));

            if (i % step == 0 || i == n - 1) {
                String dLbl = entries.get(i).getKey().format(DAY_FMT);
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString(dLbl, xs[i] - fm.stringWidth(dLbl) / 2, padTop + chartH + 18);
            }
        }

        g2.dispose();
    }
}
