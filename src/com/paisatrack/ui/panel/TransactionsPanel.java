package com.paisatrack.ui.panel;

import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.service.DataManager;
import com.paisatrack.service.TransactionService.SortOption;
import com.paisatrack.ui.MainFrame;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.RoundedPanel;
import com.paisatrack.util.CurrencyFormatter;
import com.paisatrack.util.DateUtils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Full CRUD, search, filter, sort, and CSV export screen for Transactions.
 */
public class TransactionsPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;
    private final MainFrame mainFrame;

    private JTextField searchField;
    private JComboBox<String> typeFilterCombo;
    private JComboBox<String> categoryFilterCombo;
    private JComboBox<String> methodFilterCombo;
    private JComboBox<String> monthFilterCombo;
    private JComboBox<SortOption> sortCombo;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusLabel;
    private List<Transaction> currentRows = new ArrayList<>();

    public TransactionsPanel(DataManager dataManager, MainFrame mainFrame) {
        this.dataManager = dataManager;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        // Top Action & Filter Card
        RoundedPanel topCard = new RoundedPanel(new BorderLayout(0, 12));
        topCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        JButton addIncBtn = Theme.incomeButton("+ Add Income");
        addIncBtn.addActionListener(e -> addTransaction(TransactionType.INCOME));

        JButton addExpBtn = Theme.expenseButton("+ Add Expense");
        addExpBtn.addActionListener(e -> addTransaction(TransactionType.EXPENSE));

        JButton editBtn = Theme.primaryButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = Theme.secondaryButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        leftActions.add(addIncBtn);
        leftActions.add(addExpBtn);
        leftActions.add(editBtn);
        leftActions.add(deleteBtn);

        JButton exportBtn = Theme.secondaryButton("Export CSV");
        exportBtn.addActionListener(e -> exportCsv());

        actionRow.add(leftActions, BorderLayout.WEST);
        actionRow.add(exportBtn, BorderLayout.EAST);
        topCard.add(actionRow, BorderLayout.NORTH);

        // Filter row
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterRow.setOpaque(false);

        searchField = new JTextField(16);
        Theme.styleTextField(searchField);
        searchField.setToolTipText("Search description, category, notes, or ID");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });

        typeFilterCombo = new JComboBox<>(new String[]{"All Types", "Income", "Expense"});
        Theme.styleComboBox(typeFilterCombo);
        typeFilterCombo.addActionListener(e -> applyFilters());

        categoryFilterCombo = new JComboBox<>(new String[]{"All"});
        Theme.styleComboBox(categoryFilterCombo);
        categoryFilterCombo.addActionListener(e -> applyFilters());

        methodFilterCombo = new JComboBox<>();
        Theme.styleComboBox(methodFilterCombo);
        methodFilterCombo.addItem("All Methods");
        for (PaymentMethod pm : PaymentMethod.values()) {
            methodFilterCombo.addItem(pm.getDisplayName());
        }
        methodFilterCombo.addActionListener(e -> applyFilters());

        monthFilterCombo = new JComboBox<>(new String[]{"All Months"});
        Theme.styleComboBox(monthFilterCombo);
        monthFilterCombo.addActionListener(e -> applyFilters());

        sortCombo = new JComboBox<>(SortOption.values());
        Theme.styleComboBox(sortCombo);
        sortCombo.addActionListener(e -> applyFilters());

        JButton resetFilterBtn = Theme.secondaryButton("Reset");
        resetFilterBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilterCombo.setSelectedIndex(0);
            categoryFilterCombo.setSelectedIndex(0);
            methodFilterCombo.setSelectedIndex(0);
            monthFilterCombo.setSelectedIndex(0);
            sortCombo.setSelectedIndex(0);
            applyFilters();
        });

        filterRow.add(new JLabel("Search:"));
        filterRow.add(searchField);
        filterRow.add(typeFilterCombo);
        filterRow.add(categoryFilterCombo);
        filterRow.add(methodFilterCombo);
        filterRow.add(monthFilterCombo);
        filterRow.add(sortCombo);
        filterRow.add(resetFilterBtn);

        topCard.add(filterRow, BorderLayout.SOUTH);
        add(topCard, BorderLayout.NORTH);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Date", "Description", "Category", "Type", "Payment Method", "Amount", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                String text = value == null ? "" : value.toString();
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(Theme.FONT_BODY_BOLD);
                if (!isSelected) {
                    setForeground(text.startsWith("+") ? Theme.INCOME : Theme.EXPENSE);
                }
                return c;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        statusLabel = new JLabel("Showing 0 transactions");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_SECONDARY);
        tableCard.add(statusLabel, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    private void addTransaction(TransactionType type) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        TransactionDialog dialog = new TransactionDialog(owner, dataManager, null, type);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            mainFrame.refreshAll();
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to edit.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Transaction tx = currentRows.get(row);
        Window owner = SwingUtilities.getWindowAncestor(this);
        TransactionDialog dialog = new TransactionDialog(owner, dataManager, tx, tx.getType());
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            mainFrame.refreshAll();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Transaction tx = currentRows.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete transaction '" + tx.getDescription() + "' (" + CurrencyFormatter.format(tx.getAmount()) + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.getTransactionService().delete(tx.getId());
            mainFrame.refreshAll();
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("paisatrack_transactions.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                dataManager.getTransactionService().exportToCsv(chooser.getSelectedFile().toPath());
                JOptionPane.showMessageDialog(this, "Exported " + dataManager.getTransactionService().getAll().size() + " transactions.",
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void reloadFilterOptions() {
        Object selectedCat = categoryFilterCombo.getSelectedItem();
        DefaultComboBoxModel<String> catModel = new DefaultComboBoxModel<>();
        catModel.addElement("All");
        dataManager.getCategoryService().getAll().stream()
                .map(c -> c.getName())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(catModel::addElement);
        categoryFilterCombo.setModel(catModel);
        if (selectedCat != null) {
            categoryFilterCombo.setSelectedItem(selectedCat);
        }

        Object selectedMonth = monthFilterCombo.getSelectedItem();
        DefaultComboBoxModel<String> monthModel = new DefaultComboBoxModel<>();
        monthModel.addElement("All Months");
        for (YearMonth ym : dataManager.getReportService().getAvailableMonths()) {
            monthModel.addElement(ym.toString());
        }
        monthFilterCombo.setModel(monthModel);
        if (selectedMonth != null) {
            monthFilterCombo.setSelectedItem(selectedMonth);
        }
    }

    private void applyFilters() {
        if (tableModel == null) return;
        String query = searchField.getText();
        TransactionType typeFilter = switch (typeFilterCombo.getSelectedIndex()) {
            case 1 -> TransactionType.INCOME;
            case 2 -> TransactionType.EXPENSE;
            default -> null;
        };
        String catFilter = (String) categoryFilterCombo.getSelectedItem();
        PaymentMethod methodFilter = methodFilterCombo.getSelectedIndex() <= 0
                ? null
                : PaymentMethod.fromString((String) methodFilterCombo.getSelectedItem());
        String monthStr = (String) monthFilterCombo.getSelectedItem();
        YearMonth monthFilter = (monthStr == null || monthStr.equals("All Months"))
                ? null
                : YearMonth.parse(monthStr);
        SortOption sort = (SortOption) sortCombo.getSelectedItem();

        currentRows = dataManager.getTransactionService().searchAndFilter(
                query, typeFilter, catFilter, methodFilter, monthFilter, sort
        );

        tableModel.setRowCount(0);
        double totalFilteredInc = 0;
        double totalFilteredExp = 0;
        for (Transaction tx : currentRows) {
            if (tx.getType() == TransactionType.INCOME) totalFilteredInc += tx.getAmount();
            else totalFilteredExp += tx.getAmount();

            tableModel.addRow(new Object[]{
                    tx.getId(),
                    DateUtils.formatDisplay(tx.getDate()),
                    tx.getDescription(),
                    tx.getCategory(),
                    tx.getType().getDisplayName(),
                    tx.getPaymentMethod().getDisplayName(),
                    tx.getDisplayPrefix() + " " + CurrencyFormatter.format(tx.getAmount()),
                    tx.getNotes()
            });
        }
        statusLabel.setText(String.format("Showing %d transaction(s)  |  Filtered Income: %s  |  Filtered Expense: %s",
                currentRows.size(),
                CurrencyFormatter.format(totalFilteredInc),
                CurrencyFormatter.format(totalFilteredExp)));
    }

    @Override
    public void refresh() {
        reloadFilterOptions();
        applyFilters();
    }
}
