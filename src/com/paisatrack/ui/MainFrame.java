package com.paisatrack.ui;

import com.paisatrack.service.DataManager;
import com.paisatrack.ui.component.SidebarButton;
import com.paisatrack.ui.panel.BudgetsPanel;
import com.paisatrack.ui.panel.CategoriesPanel;
import com.paisatrack.ui.panel.DashboardPanel;
import com.paisatrack.ui.panel.Refreshable;
import com.paisatrack.ui.panel.ReportsPanel;
import com.paisatrack.ui.panel.SettingsPanel;
import com.paisatrack.ui.panel.TransactionsPanel;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application window with left navigation sidebar, top header bar,
 * and CardLayout content area.
 */
public class MainFrame extends JFrame {

    private final DataManager dataManager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private final Map<String, Refreshable> panels = new LinkedHashMap<>();

    private JLabel headerTitleLabel;
    private JLabel userBadgeLabel;

    public MainFrame(DataManager dataManager) {
        this.dataManager = dataManager;
        setTitle("PaisaTrack – Personal Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);

        initUi();
        navigateTo("DASHBOARD");
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());

        // Left Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel brandPanel = new JPanel(new BorderLayout(0, 4));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 22, 16));
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel brandTitle = new JLabel("PaisaTrack");
        brandTitle.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 22));
        brandTitle.setForeground(Color.WHITE);
        JLabel brandTag = new JLabel("Take Control of Your Money.");
        brandTag.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        brandTag.setForeground(Theme.TEXT_MUTED);
        brandPanel.add(brandTitle, BorderLayout.NORTH);
        brandPanel.add(brandTag, BorderLayout.SOUTH);
        sidebar.add(brandPanel);

        addNavItem(sidebar, "DASHBOARD", "Dashboard", new DashboardPanel(dataManager, this));
        addNavItem(sidebar, "TRANSACTIONS", "Transactions", new TransactionsPanel(dataManager, this));
        addNavItem(sidebar, "CATEGORIES", "Categories", new CategoriesPanel(dataManager, this));
        addNavItem(sidebar, "BUDGETS", "Budgets", new BudgetsPanel(dataManager, this));
        addNavItem(sidebar, "REPORTS", "Reports & Analytics", new ReportsPanel(dataManager));
        addNavItem(sidebar, "SETTINGS", "Settings", new SettingsPanel(dataManager, this));

        sidebar.add(Box.createVerticalGlue());

        JLabel footerLbl = new JLabel("Offline CSV Storage • v1.0");
        footerLbl.setFont(new Font(Theme.FONT_FAMILY, Font.PLAIN, 11));
        footerLbl.setForeground(Theme.TEXT_MUTED);
        footerLbl.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 12));
        sidebar.add(footerLbl);

        root.add(sidebar, BorderLayout.WEST);

        // Right Main Area (Header + Content)
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(Theme.CANVAS_BG);

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Color.WHITE);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.CARD_BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        headerTitleLabel = new JLabel("Dashboard");
        headerTitleLabel.setFont(Theme.FONT_TITLE);
        headerTitleLabel.setForeground(Theme.TEXT_PRIMARY);

        userBadgeLabel = new JLabel();
        userBadgeLabel.setFont(Theme.FONT_BODY_BOLD);
        userBadgeLabel.setForeground(Theme.PRIMARY);
        updateUserBadge();

        headerBar.add(headerTitleLabel, BorderLayout.WEST);
        headerBar.add(userBadgeLabel, BorderLayout.EAST);

        mainArea.add(headerBar, BorderLayout.NORTH);
        mainArea.add(contentArea, BorderLayout.CENTER);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addNavItem(JPanel sidebar, String key, String label, JPanel panel) {
        SidebarButton btn = new SidebarButton(label);
        btn.addActionListener(e -> navigateTo(key));
        navButtons.put(key, btn);
        panels.put(key, (Refreshable) panel);
        contentArea.add(panel, key);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    public void navigateTo(String key) {
        cardLayout.show(contentArea, key);
        for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
            boolean isTarget = entry.getKey().equals(key);
            entry.getValue().setActive(isTarget);
            if (isTarget) {
                headerTitleLabel.setText(entry.getValue().getText());
            }
        }
        Refreshable panel = panels.get(key);
        if (panel != null) {
            panel.refresh();
        }
    }

    public void refreshAll() {
        updateUserBadge();
        for (Refreshable panel : panels.values()) {
            panel.refresh();
        }
    }

    private void updateUserBadge() {
        userBadgeLabel.setText("Profile: " + dataManager.getSettings().getUserName()
                + " (" + dataManager.getSettings().getCurrencySymbol() + ")");
    }
}
