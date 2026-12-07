package com.paisatrack.ui.panel;

import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.CategoryPieChart;
import com.paisatrack.ui.component.IncomeExpenseBarChart;
import com.paisatrack.ui.component.RoundedPanel;
import com.paisatrack.ui.component.SummaryCard;
import com.paisatrack.util.CurrencyFormatter;
import com.paisatrack.util.DateUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.YearMonth;
import java.util.List;

/**
 * Main Dashboard screen showing KPIs, quick actions, dynamic Java 2D charts,
 * and recent transactions.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;
    private final MainFrame mainFrame;

    private SummaryCard balanceCard;
    private SummaryCard incomeCard;
    private SummaryCard expenseCard;
    private SummaryCard savingsCard;

    private IncomeExpenseBarChart barChart;
    private CategoryPieChart pieChart;
    private DefaultTableModel recentModel;
    private JTable recentTable;
    private JLabel emptyRecentLabel;

    public DashboardPanel(DataManager dataManager, MainFrame mainFrame) {
        this.dataManager = dataManager;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        // Top: KPI cards + Quick Actions
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        balanceCard = new SummaryCard("TOTAL BALANCE", "₹ 0.00", "Net all-time balance", Theme.PRIMARY);
        incomeCard = new SummaryCard("TOTAL INCOME", "₹ 0.00", "All-time earnings", Theme.INCOME);
        expenseCard = new SummaryCard("TOTAL EXPENSES", "₹ 0.00", "All-time spending", Theme.EXPENSE);
        savingsCard = new SummaryCard("MONTHLY SAVINGS", "₹ 0.00", "This month net", Theme.WARNING);
        kpiGrid.add(balanceCard);
        kpiGrid.add(incomeCard);
        kpiGrid.add(expenseCard);
        kpiGrid.add(savingsCard);
        topSection.add(kpiGrid, BorderLayout.CENTER);

        // Quick Actions Bar
        RoundedPanel quickBar = new RoundedPanel(new BorderLayout());
        quickBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel quickTitle = new JLabel("Quick Actions");
        quickTitle.setFont(Theme.FONT_BODY_BOLD);
        quickTitle.setForeground(Theme.TEXT_SECONDARY);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);

        JButton addIncomeBtn = Theme.incomeButton("+ Add Income");
        addIncomeBtn.addActionListener(e -> openAddDialog(TransactionType.INCOME));

        JButton addExpenseBtn = Theme.expenseButton("+ Add Expense");
        addExpenseBtn.addActionListener(e -> openAddDialog(TransactionType.EXPENSE));

        JButton reportsBtn = Theme.primaryButton("View Reports");
        reportsBtn.addActionListener(e -> mainFrame.navigateTo("REPORTS"));

        JButton exportBtn = Theme.secondaryButton("Export CSV");
        exportBtn.addActionListener(e -> exportCsv());

        btnGroup.add(addIncomeBtn);
        btnGroup.add(addExpenseBtn);
        btnGroup.add(reportsBtn);
        btnGroup.add(exportBtn);

        quickBar.add(quickTitle, BorderLayout.WEST);
        quickBar.add(btnGroup, BorderLayout.EAST);
        topSection.add(quickBar, BorderLayout.SOUTH);

        add(topSection, BorderLayout.NORTH);

        // Center: Charts row + Recent transactions
        JPanel centerSplit = new JPanel(new BorderLayout(0, 16));
        centerSplit.setOpaque(false);

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsRow.setOpaque(false);

        RoundedPanel barCard = new RoundedPanel(new BorderLayout(0, 8));
        barCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel barTitle = new JLabel("Income vs Expense (Last 6 Months)");
        barTitle.setFont(Theme.FONT_SECTION);
        barTitle.setForeground(Theme.TEXT_PRIMARY);
        barChart = new IncomeExpenseBarChart();
        barCard.add(barTitle, BorderLayout.NORTH);
        barCard.add(barChart, BorderLayout.CENTER);

        RoundedPanel pieCard = new RoundedPanel(new BorderLayout(0, 8));
        pieCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel pieTitle = new JLabel("Category-wise Expenses (" + DateUtils.formatMonth(YearMonth.now()) + ")");
        pieTitle.setFont(Theme.FONT_SECTION);
        pieTitle.setForeground(Theme.TEXT_PRIMARY);
        pieChart = new CategoryPieChart();
        pieCard.add(pieTitle, BorderLayout.NORTH);
        pieCard.add(pieChart, BorderLayout.CENTER);

        chartsRow.add(barCard);
        chartsRow.add(pieCard);
        centerSplit.add(chartsRow, BorderLayout.NORTH);

        // Recent Transactions Card
        RoundedPanel recentCard = new RoundedPanel(new BorderLayout(0, 10));
        recentCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        recentCard.setPreferredSize(new Dimension(0, 220));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(Theme.FONT_SECTION);
        recentTitle.setForeground(Theme.TEXT_PRIMARY);
        JButton viewAllBtn = Theme.secondaryButton("View All Transactions");
        viewAllBtn.addActionListener(e -> mainFrame.navigateTo("TRANSACTIONS"));
        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAllBtn, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(new String[]{"Date", "Description", "Category", "Method", "Amount"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new JTable(recentModel);
        Theme.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String text = value == null ? "" : value.toString();
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(Theme.FONT_BODY_BOLD);
                if (!isSelected) {
                    setForeground(text.startsWith("+") ? Theme.INCOME : Theme.EXPENSE);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        emptyRecentLabel = new JLabel("No transactions recorded yet. Use '+ Add Income' or '+ Add Expense' to get started.", SwingConstants.CENTER);
        emptyRecentLabel.setFont(Theme.FONT_BODY);
        emptyRecentLabel.setForeground(Theme.TEXT_MUTED);
        emptyRecentLabel.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));

        recentCard.add(scroll, BorderLayout.CENTER);
        recentCard.add(emptyRecentLabel, BorderLayout.SOUTH);

        centerSplit.add(recentCard, BorderLayout.CENTER);
        add(centerSplit, BorderLayout.CENTER);
    }

    private void openAddDialog(TransactionType type) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        TransactionDialog dialog = new TransactionDialog(owner, dataManager, null, type);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            mainFrame.refreshAll();
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("paisatrack_transactions.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                dataManager.getTransactionService().exportToCsv(chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Transactions exported successfully to:\n" + chooser.getSelectedFile().getAbsolutePath(),
                        "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void refresh() {
        var txService = dataManager.getTransactionService();
        var reportService = dataManager.getReportService();
        YearMonth currentMonth = YearMonth.now();

        double balance = txService.getTotalBalance();
        double income = txService.getTotalIncome();
        double expense = txService.getTotalExpenses();
        double monthlySavings = txService.getMonthlySavings(currentMonth);

        balanceCard.updateData(CurrencyFormatter.format(balance), "Net all-time balance",
                balance >= 0 ? Theme.TEXT_PRIMARY : Theme.EXPENSE);
        incomeCard.updateData(CurrencyFormatter.format(income), "All-time earnings", Theme.INCOME);
        expenseCard.updateData(CurrencyFormatter.format(expense), "All-time spending", Theme.EXPENSE);
        savingsCard.updateData(CurrencyFormatter.format(monthlySavings),
                DateUtils.formatMonth(currentMonth) + " net savings",
                monthlySavings >= 0 ? Theme.INCOME : Theme.EXPENSE);

        barChart.setData(reportService.getMonthlyComparisons(6));
        pieChart.setData(reportService.getCategoryWiseSpending(currentMonth));

        recentModel.setRowCount(0);
        List<Transaction> recent = txService.getRecentTransactions(8);
        for (Transaction tx : recent) {
            recentModel.addRow(new Object[]{
                    DateUtils.formatDisplay(tx.getDate()),
                    tx.getDescription(),
                    tx.getCategory(),
                    tx.getPaymentMethod().getDisplayName(),
                    tx.getDisplayPrefix() + " " + CurrencyFormatter.format(tx.getAmount())
            });
        }
        emptyRecentLabel.setVisible(recent.isEmpty());
    }
}
