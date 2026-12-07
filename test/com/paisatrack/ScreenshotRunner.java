package com.paisatrack;

import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility runner that launches PaisaTrack with sample demo data and captures
 * screenshots of every main screen for documentation and presentation.
 */
public class ScreenshotRunner {

    public static void main(String[] args) throws Exception {
        Path tempData = Files.createTempDirectory("paisatrack_demo_");
        Path outDir = Paths.get("docs", "screenshots");
        Files.createDirectories(outDir);

        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            DataManager dm = new DataManager(tempData);
            dm.loadSampleDemoData();
            MainFrame frame = new MainFrame(dm);
            frame.setSize(1280, 800);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            String[][] screens = {
                    {"DASHBOARD", "01_dashboard.png"},
                    {"TRANSACTIONS", "02_transactions.png"},
                    {"CATEGORIES", "03_categories.png"},
                    {"BUDGETS", "04_budgets.png"},
                    {"REPORTS", "05_reports.png"},
                    {"SETTINGS", "06_settings.png"}
            };

            try {
                for (String[] s : screens) {
                    frame.navigateTo(s[0]);
                    frame.validate();
                    frame.repaint();

                    BufferedImage img = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = img.createGraphics();
                    frame.paint(g2);
                    g2.dispose();
                    ImageIO.write(img, "png", outDir.resolve(s[1]).toFile());
                    System.out.println("Captured " + s[1]);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                frame.dispose();
            }
        });
        System.exit(0);
    }
}
