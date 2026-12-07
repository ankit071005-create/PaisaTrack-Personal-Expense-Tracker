package com.paisatrack;

import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;

import javax.swing.*;

/**
 * Application entry point for PaisaTrack – Personal Expense Tracker.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default Swing Look and Feel
            }

            DataManager dataManager = new DataManager();
            MainFrame frame = new MainFrame(dataManager);
            frame.setVisible(true);
        });
    }
}
