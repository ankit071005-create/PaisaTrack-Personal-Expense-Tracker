package com.paisatrack.ui.component;

import com.paisatrack.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom JPanel with anti-aliased rounded corners and subtle card border.
 */
public class RoundedPanel extends JPanel {

    private int cornerRadius = 14;
    private Color borderColor = Theme.CARD_BORDER;

    public RoundedPanel() {
        setOpaque(false);
        setBackground(Theme.CARD_BG);
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(Theme.CARD_BG);
    }

    public RoundedPanel(int cornerRadius, Color bgColor) {
        this.cornerRadius = cornerRadius;
        setOpaque(false);
        setBackground(bgColor);
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Shape shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.setColor(getBackground());
        g2.fill(shape);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
