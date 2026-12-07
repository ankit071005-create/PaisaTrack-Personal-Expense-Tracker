package com.paisatrack.ui.component;

import com.paisatrack.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Navigation button for the left sidebar with active indicator bar.
 */
public class SidebarButton extends JButton {

    private boolean active = false;
    private boolean hovered = false;

    public SidebarButton(String text) {
        super(text);
        setFont(Theme.FONT_BODY_BOLD);
        setForeground(Theme.SIDEBAR_TEXT);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 16));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? Theme.SIDEBAR_TEXT_ACTIVE : Theme.SIDEBAR_TEXT);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (active) {
            g2.setColor(Theme.SIDEBAR_ACTIVE);
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(10, 8, 4, getHeight() - 16, 4, 4);
        } else if (hovered) {
            g2.setColor(Theme.SIDEBAR_HOVER);
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
