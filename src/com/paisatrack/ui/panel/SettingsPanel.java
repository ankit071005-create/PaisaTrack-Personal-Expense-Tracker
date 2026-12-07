package com.paisatrack.ui.panel;

import com.paisatrack.model.AppSettings;
import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.RoundedPanel;
import com.paisatrack.util.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Settings, Data Management (Demo Data / Export / Reset), and Application Information screen.
 */
public class SettingsPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;
    private final MainFrame mainFrame;

    private JTextField userNameField;
    private JComboBox<String> currencyCombo;
    private JTextField savingsGoalField;
    private JLabel dataPathLabel;

    public SettingsPanel(DataManager dataManager, MainFrame mainFrame) {
        this.dataManager = dataManager;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        // Left: Preferences & Data Tools
        RoundedPanel prefCard = new RoundedPanel(new BorderLayout(0, 16));
        prefCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel prefTitle = new JLabel("User Preferences & Storage");
        prefTitle.setFont(Theme.FONT_SECTION);
        prefTitle.setForeground(Theme.TEXT_PRIMARY);
        prefCard.add(prefTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        userNameField = new JTextField(18);
        Theme.styleTextField(userNameField);

        currencyCombo = new JComboBox<>(new String[]{"₹", "$", "€", "£"});
        Theme.styleComboBox(currencyCombo);

        savingsGoalField = new JTextField(18);
        Theme.styleTextField(savingsGoalField);

        dataPathLabel = new JLabel();
        dataPathLabel.setFont(Theme.FONT_SMALL);
        dataPathLabel.setForeground(Theme.TEXT_SECONDARY);

        addRow(form, gbc, 0, "Profile Name", userNameField);
        addRow(form, gbc, 1, "Currency Symbol", currencyCombo);
        addRow(form, gbc, 2, "Monthly Savings Goal", savingsGoalField);
        addRow(form, gbc, 3, "CSV Data Directory", dataPathLabel);

        prefCard.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        JButton saveBtn = Theme.primaryButton("Save Settings");
        saveBtn.addActionListener(e -> onSaveSettings());

        JButton demoBtn = Theme.incomeButton("Load Sample Demo Data");
        demoBtn.addActionListener(e -> onLoadDemo());

        JButton exportBtn = Theme.secondaryButton("Export CSV");
        exportBtn.addActionListener(e -> onExport());

        JButton clearBtn = Theme.expenseButton("Clear All Data");
        clearBtn.addActionListener(e -> onClearData());

        btnPanel.add(saveBtn);
        btnPanel.add(demoBtn);
        btnPanel.add(exportBtn);
        btnPanel.add(clearBtn);
        prefCard.add(btnPanel, BorderLayout.SOUTH);

        // Right: About PaisaTrack
        RoundedPanel aboutCard = new RoundedPanel(new BorderLayout(0, 12));
        aboutCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel aboutTitle = new JLabel("About PaisaTrack");
        aboutTitle.setFont(Theme.FONT_SECTION);
        aboutTitle.setForeground(Theme.TEXT_PRIMARY);
        aboutCard.add(aboutTitle, BorderLayout.NORTH);

        JTextArea aboutText = new JTextArea(
                "PaisaTrack – Personal Expense Tracker\n" +
                "Tagline: Take Control of Your Money.\n" +
                "Version: 1.0.0\n\n" +
                "Developed as an Advanced Programming College Project (6-Member Team).\n\n" +
                "Technologies Used:\n" +
                "• Java 17+ (Standard Edition)\n" +
                "• Java Swing & AWT\n" +
                "• Java 2D Graphics API (Custom Dynamic Charts)\n" +
                "• Java Time API (java.time.LocalDate / YearMonth)\n" +
                "• Java Collections Framework\n" +
                "• Local CSV File Persistence (java.nio.file)\n\n" +
                "Architecture:\n" +
                "Modular layered design separating Model, Storage, Service, Utility, and UI packages " +
                "with full Encapsulation, Inheritance, Abstraction, Polymorphism, and Exception Handling."
        );
        aboutText.setFont(Theme.FONT_BODY);
        aboutText.setForeground(Theme.TEXT_SECONDARY);
        aboutText.setBackground(Color.WHITE);
        aboutText.setEditable(false);
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutCard.add(aboutText, BorderLayout.CENTER);

        grid.add(prefCard);
        grid.add(aboutCard);
        add(grid, BorderLayout.NORTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void onSaveSettings() {
        try {
            String name = ValidationUtils.requireNonBlank(userNameField.getText(), "Profile Name");
            String symbol = (String) currencyCombo.getSelectedItem();
            double goal = ValidationUtils.parseNonNegativeAmount(savingsGoalField.getText(), "Monthly Savings Goal");
            dataManager.saveSettings(new AppSettings(name, symbol, goal));
            mainFrame.refreshAll();
            JOptionPane.showMessageDialog(this, "Settings saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onLoadDemo() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "This will replace current transactions and budgets with realistic sample data for demonstration. Continue?",
                "Load Sample Demo Data",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.loadSampleDemoData();
            mainFrame.refreshAll();
            JOptionPane.showMessageDialog(this, "Sample demo data loaded!", "Demo Ready", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void onExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("paisatrack_transactions.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                dataManager.getTransactionService().exportToCsv(chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Exported successfully!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onClearData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete ALL transactions and budgets? This cannot be undone.",
                "Confirm Clear All Data",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.clearAllData();
            mainFrame.refreshAll();
        }
    }

    @Override
    public void refresh() {
        AppSettings s = dataManager.getSettings();
        userNameField.setText(s.getUserName());
        currencyCombo.setSelectedItem(s.getCurrencySymbol());
        savingsGoalField.setText(String.format(java.util.Locale.US, "%.2f", s.getMonthlySavingsGoal()));
        dataPathLabel.setText(dataManager.getDataDir().toAbsolutePath().toString());
    }
}
