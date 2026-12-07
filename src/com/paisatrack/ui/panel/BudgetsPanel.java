package com.paisatrack.ui.panel;

import com.paisatrack.model.TransactionType;
import com.paisatrack.service.BudgetService.BudgetStatus;
import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.RoundedPanel;
import com.paisatrack.util.CurrencyFormatter;
import com.paisatrack.util.DateUtils;
import com.paisatrack.util.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.util.List;

/**
 * Monthly category-wise Budget Management screen with utilization progress bars
 * and exceeded warnings.
 */
public class BudgetsPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;
    private final MainFrame mainFrame;

    private JComboBox<String> monthCombo;
    private JComboBox<String> categoryCombo;
    private JTextField limitField;
    private RoundedPanel warningBanner;
    private JLabel warningLabel;
    private JPanel budgetListPanel;

    public BudgetsPanel(DataManager dataManager, MainFrame mainFrame) {
        this.dataManager = dataManager;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        // Top form & warning container
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);

        RoundedPanel formCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        formCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        monthCombo = new JComboBox<>();
        Theme.styleComboBox(monthCombo);
        monthCombo.addActionListener(e -> reloadBudgetCards());

        categoryCombo = new JComboBox<>();
        Theme.styleComboBox(categoryCombo);

        limitField = new JTextField(10);
        Theme.styleTextField(limitField);

        JButton setBtn = Theme.primaryButton("Set / Update Budget");
        setBtn.addActionListener(e -> onSetBudget());

        formCard.add(new JLabel("Month:"));
        formCard.add(monthCombo);
        formCard.add(new JLabel("Expense Category:"));
        formCard.add(categoryCombo);
        formCard.add(new JLabel("Monthly Limit:"));
        formCard.add(limitField);
        formCard.add(setBtn);

        northPanel.add(formCard, BorderLayout.NORTH);

        warningBanner = new RoundedPanel(10, Theme.EXPENSE_SOFT);
        warningBanner.setBorderColor(Theme.EXPENSE);
        warningBanner.setLayout(new BorderLayout());
        warningBanner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        warningLabel = new JLabel();
        warningLabel.setFont(Theme.FONT_BODY_BOLD);
        warningLabel.setForeground(Theme.EXPENSE);
        warningBanner.add(warningLabel, BorderLayout.CENTER);
        warningBanner.setVisible(false);
        northPanel.add(warningBanner, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);

        // Scrollable list of budget cards
        budgetListPanel = new JPanel();
        budgetListPanel.setLayout(new BoxLayout(budgetListPanel, BoxLayout.Y_AXIS));
        budgetListPanel.setBackground(Theme.CANVAS_BG);

        JScrollPane scroll = new JScrollPane(budgetListPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CANVAS_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void onSetBudget() {
        try {
            String monthStr = (String) monthCombo.getSelectedItem();
            YearMonth ym = monthStr == null ? YearMonth.now() : YearMonth.parse(monthStr);
            String category = (String) categoryCombo.getSelectedItem();
            double limit = ValidationUtils.parsePositiveAmount(limitField.getText(), "Budget Limit");
            dataManager.getBudgetService().setBudget(category, ym, limit);
            limitField.setText("");
            mainFrame.refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Budget Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void reloadBudgetCards() {
        if (budgetListPanel == null || monthCombo.getSelectedItem() == null) return;
        YearMonth selectedMonth = YearMonth.parse((String) monthCombo.getSelectedItem());
        List<BudgetStatus> statuses = dataManager.getBudgetService().getBudgetStatuses(selectedMonth, dataManager.getTransactionService());

        budgetListPanel.removeAll();
        long exceededCount = statuses.stream().filter(BudgetStatus::isExceeded).count();
        if (exceededCount > 0) {
            warningLabel.setText("Budget Alert: " + exceededCount + " category budget(s) exceeded for " + DateUtils.formatMonth(selectedMonth) + "!");
            warningBanner.setVisible(true);
        } else {
            warningBanner.setVisible(false);
        }

        if (statuses.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(new BorderLayout());
            empty.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
            JLabel msg = new JLabel("No budgets configured for " + DateUtils.formatMonth(selectedMonth) + ". Set a monthly limit above.", SwingConstants.CENTER);
            msg.setFont(Theme.FONT_BODY);
            msg.setForeground(Theme.TEXT_MUTED);
            empty.add(msg, BorderLayout.CENTER);
            budgetListPanel.add(empty);
        } else {
            for (BudgetStatus bs : statuses) {
                budgetListPanel.add(createBudgetCard(bs));
                budgetListPanel.add(Box.createVerticalStrut(12));
            }
        }
        budgetListPanel.revalidate();
        budgetListPanel.repaint();
    }

    private RoundedPanel createBudgetCard(BudgetStatus bs) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        if (bs.isExceeded()) {
            card.setBorderColor(Theme.EXPENSE);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel catLabel = new JLabel(bs.getBudget().getCategoryName());
        catLabel.setFont(Theme.FONT_SECTION);
        catLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTop.setOpaque(false);

        double pct = bs.getUtilizationPercent();
        JLabel statusBadge = new JLabel(bs.isExceeded()
                ? String.format("EXCEEDED (%.0f%%)", pct)
                : (bs.isNearLimit() ? String.format("NEAR LIMIT (%.0f%%)", pct) : String.format("%.0f%% Used", pct)));
        statusBadge.setFont(Theme.FONT_SMALL_BOLD);
        statusBadge.setForeground(bs.isExceeded() ? Theme.EXPENSE : (bs.isNearLimit() ? Theme.WARNING : Theme.INCOME));

        JButton delBtn = Theme.secondaryButton("Remove");
        delBtn.addActionListener(e -> {
            dataManager.getBudgetService().deleteBudget(bs.getBudget().getId());
            mainFrame.refreshAll();
        });

        rightTop.add(statusBadge);
        rightTop.add(delBtn);
        top.add(catLabel, BorderLayout.WEST);
        top.add(rightTop, BorderLayout.EAST);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.min(100, Math.round(pct)));
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(0, 12));
        bar.setBackground(new Color(226, 232, 240));
        bar.setForeground(bs.isExceeded() ? Theme.EXPENSE : (bs.isNearLimit() ? Theme.WARNING : Theme.INCOME));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel spentLbl = new JLabel("Spent: " + CurrencyFormatter.format(bs.getSpent()) + "  /  Limit: " + CurrencyFormatter.format(bs.getBudget().getLimitAmount()));
        spentLbl.setFont(Theme.FONT_BODY);
        spentLbl.setForeground(Theme.TEXT_SECONDARY);

        double rem = bs.getRemaining();
        JLabel remLbl = new JLabel(rem >= 0
                ? "Remaining: " + CurrencyFormatter.format(rem) + " "
                : "Over Budget by: " + CurrencyFormatter.format(Math.abs(rem)) + " ");
        remLbl.setFont(Theme.FONT_BODY_BOLD);
        remLbl.setForeground(rem >= 0 ? Theme.INCOME : Theme.EXPENSE);

        bottom.add(spentLbl, BorderLayout.WEST);
        bottom.add(remLbl, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(bar, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refresh() {
        Object selMonth = monthCombo.getSelectedItem();
        DefaultComboBoxModel<String> mModel = new DefaultComboBoxModel<>();
        for (YearMonth ym : dataManager.getReportService().getAvailableMonths()) {
            mModel.addElement(ym.toString());
        }
        monthCombo.setModel(mModel);
        if (selMonth != null) {
            monthCombo.setSelectedItem(selMonth);
        }

        Object selCat = categoryCombo.getSelectedItem();
        List<String> expCats = dataManager.getCategoryService().getNamesByType(TransactionType.EXPENSE);
        categoryCombo.setModel(new DefaultComboBoxModel<>(expCats.toArray(new String[0])));
        if (selCat != null) {
            categoryCombo.setSelectedItem(selCat);
        }

        reloadBudgetCards();
    }
}
