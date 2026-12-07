package com.paisatrack.ui.component;

import com.paisatrack.ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * KPI Summary Card used on the Dashboard and Reports screens.
 */
public class SummaryCard extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;
    private final JPanel accentStrip;

    public SummaryCard(String title, String initialValue, String subtitle, Color accentColor) {
        super(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SMALL_BOLD);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        accentStrip = new JPanel();
        accentStrip.setPreferredSize(new Dimension(10, 10));
        accentStrip.setBackground(accentColor);

        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(accentStrip, BorderLayout.EAST);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(Theme.FONT_KPI);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.FONT_SMALL);
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        add(topRow, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);
    }

    public void updateData(String value, String subtitle, Color valueColor) {
        valueLabel.setText(value);
        valueLabel.setForeground(valueColor != null ? valueColor : Theme.TEXT_PRIMARY);
        subtitleLabel.setText(subtitle);
    }
}
