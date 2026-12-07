package com.paisatrack.ui.panel;

import com.paisatrack.service.DataManager;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.CategoryPieChart;
import com.paisatrack.ui.component.IncomeExpenseBarChart;
import com.paisatrack.ui.component.RoundedPanel;
import com.paisatrack.ui.component.SpendingTrendChart;
import com.paisatrack.ui.component.SummaryCard;
import com.paisatrack.util.CurrencyFormatter;
import com.paisatrack.util.DateUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.YearMonth;
import java.util.Map;

/**
 * Reports and Analytics screen with dynamic Java 2D charts and category tables.
 */
public class ReportsPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;

    private JComboBox<String> monthCombo;
    private SummaryCard incomeCard;
    private SummaryCard expenseCard;
    private SummaryCard netSavingsCard;
    private SummaryCard topCatCard;

    private CategoryPieChart pieChart;
    private IncomeExpenseBarChart barChart;
    private SpendingTrendChart trendChart;
    private DefaultTableModel categoryTableModel;

    public ReportsPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        // Top filter & KPIs
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        RoundedPanel filterBar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        filterBar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel lbl = new JLabel("Report Month:");
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        monthCombo = new JComboBox<>();
        Theme.styleComboBox(monthCombo);
        monthCombo.addActionListener(e -> updateReportData());
        filterBar.add(lbl);
        filterBar.add(monthCombo);
        topSection.add(filterBar, BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        incomeCard = new SummaryCard("MONTHLY INCOME", "₹ 0.00", "Selected month", Theme.INCOME);
        expenseCard = new SummaryCard("MONTHLY EXPENSES", "₹ 0.00", "Selected month", Theme.EXPENSE);
        netSavingsCard = new SummaryCard("NET SAVINGS", "₹ 0.00", "Income minus expense", Theme.PRIMARY);
        topCatCard = new SummaryCard("HIGHEST EXPENSE", "None", "Top spending category", Theme.WARNING);
        kpiGrid.add(incomeCard);
        kpiGrid.add(expenseCard);
        kpiGrid.add(netSavingsCard);
        kpiGrid.add(topCatCard);
        topSection.add(kpiGrid, BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);

        // Center 2x2 grid of charts & breakdown table
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);

        RoundedPanel pieCard = new RoundedPanel(new BorderLayout(0, 8));
        pieCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel pieTitle = new JLabel("Category-wise Spending");
        pieTitle.setFont(Theme.FONT_SECTION);
        pieChart = new CategoryPieChart();
        pieCard.add(pieTitle, BorderLayout.NORTH);
        pieCard.add(pieChart, BorderLayout.CENTER);

        RoundedPanel barCard = new RoundedPanel(new BorderLayout(0, 8));
        barCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel barTitle = new JLabel("6-Month Comparison");
        barTitle.setFont(Theme.FONT_SECTION);
        barChart = new IncomeExpenseBarChart();
        barCard.add(barTitle, BorderLayout.NORTH);
        barCard.add(barChart, BorderLayout.CENTER);

        RoundedPanel trendCard = new RoundedPanel(new BorderLayout(0, 8));
        trendCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel trendTitle = new JLabel("Daily Spending Trend");
        trendTitle.setFont(Theme.FONT_SECTION);
        trendChart = new SpendingTrendChart();
        trendCard.add(trendTitle, BorderLayout.NORTH);
        trendCard.add(trendChart, BorderLayout.CENTER);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel tblTitle = new JLabel("Category Breakdown");
        tblTitle.setFont(Theme.FONT_SECTION);
        categoryTableModel = new DefaultTableModel(new String[]{"Category", "Amount Spent", "Share (%)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable catTable = new JTable(categoryTableModel);
        Theme.styleTable(catTable);
        JScrollPane scroll = new JScrollPane(catTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(tblTitle, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        grid.add(pieCard);
        grid.add(barCard);
        grid.add(trendCard);
        grid.add(tableCard);

        add(grid, BorderLayout.CENTER);
    }

    private void updateReportData() {
        if (monthCombo.getSelectedItem() == null) return;
        YearMonth ym = YearMonth.parse((String) monthCombo.getSelectedItem());
        var txService = dataManager.getTransactionService();
        var reportService = dataManager.getReportService();

        double mIncome = txService.getMonthlyIncome(ym);
        double mExpense = txService.getMonthlyExpenses(ym);
        double net = mIncome - mExpense;
        String topCat = reportService.getHighestExpenseCategory(ym);
        double topAmt = reportService.getHighestExpenseCategoryAmount(ym);

        String mLabel = DateUtils.formatMonth(ym);
        incomeCard.updateData(CurrencyFormatter.format(mIncome), mLabel + " income", Theme.INCOME);
        expenseCard.updateData(CurrencyFormatter.format(mExpense), mLabel + " expenses", Theme.EXPENSE);
        netSavingsCard.updateData(CurrencyFormatter.format(net), mLabel + " net savings",
                net >= 0 ? Theme.INCOME : Theme.EXPENSE);
        topCatCard.updateData(topCat, topAmt > 0 ? CurrencyFormatter.format(topAmt) : "No expenses", Theme.TEXT_PRIMARY);

        Map<String, Double> catSpending = reportService.getCategoryWiseSpending(ym);
        pieChart.setData(catSpending);
        barChart.setData(reportService.getMonthlyComparisons(6));
        trendChart.setData(reportService.getDailySpendingTrend(ym));

        categoryTableModel.setRowCount(0);
        for (Map.Entry<String, Double> e : catSpending.entrySet()) {
            double pct = mExpense > 0 ? (e.getValue() / mExpense) * 100.0 : 0.0;
            categoryTableModel.addRow(new Object[]{
                    e.getKey(),
                    CurrencyFormatter.format(e.getValue()),
                    String.format("%.1f%%", pct)
            });
        }
    }

    @Override
    public void refresh() {
        Object sel = monthCombo.getSelectedItem();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (YearMonth ym : dataManager.getReportService().getAvailableMonths()) {
            model.addElement(ym.toString());
        }
        monthCombo.setModel(model);
        if (sel != null) {
            monthCombo.setSelectedItem(sel);
        }
        updateReportData();
    }
}
