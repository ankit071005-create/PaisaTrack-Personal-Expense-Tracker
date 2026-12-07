package com.paisatrack.ui.panel;

import com.paisatrack.model.Category;
import com.paisatrack.model.TransactionType;
import com.paisatrack.service.DataManager;
import com.paisatrack.ui.MainFrame;
import com.paisatrack.ui.Theme;
import com.paisatrack.ui.component.RoundedPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Category Management screen: add, rename, delete unused, and prevent duplicates.
 */
public class CategoriesPanel extends JPanel implements Refreshable {

    private final DataManager dataManager;
    private final MainFrame mainFrame;

    private JTextField nameField;
    private JComboBox<TransactionType> typeCombo;
    private DefaultTableModel expenseModel;
    private DefaultTableModel incomeModel;
    private JTable expenseTable;
    private JTable incomeTable;
    private List<Category> expenseCategories;
    private List<Category> incomeCategories;

    public CategoriesPanel(DataManager dataManager, MainFrame mainFrame) {
        this.dataManager = dataManager;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUi();
        refresh();
    }

    private void initUi() {
        // Add Category Card
        RoundedPanel addCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        addCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lbl = new JLabel("New Category:");
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.TEXT_PRIMARY);

        nameField = new JTextField(18);
        Theme.styleTextField(nameField);

        typeCombo = new JComboBox<>(TransactionType.values());
        Theme.styleComboBox(typeCombo);

        JButton addBtn = Theme.primaryButton("+ Add Category");
        addBtn.addActionListener(e -> onAddCategory());

        addCard.add(lbl);
        addCard.add(nameField);
        addCard.add(typeCombo);
        addCard.add(addBtn);

        add(addCard, BorderLayout.NORTH);

        // Two-column tables: Expense Categories | Income Categories
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        expenseModel = new DefaultTableModel(new String[]{"Category Name", "Type", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        expenseTable = new JTable(expenseModel);
        Theme.styleTable(expenseTable);
        grid.add(buildCategoryCard("Expense Categories", expenseTable, true));

        incomeModel = new DefaultTableModel(new String[]{"Category Name", "Type", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        incomeTable = new JTable(incomeModel);
        Theme.styleTable(incomeTable);
        grid.add(buildCategoryCard("Income Categories", incomeTable, false));

        add(grid, BorderLayout.CENTER);
    }

    private RoundedPanel buildCategoryCard(String title, JTable tbl, boolean isExpense) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_SECTION);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton renameBtn = Theme.secondaryButton("Rename");
        renameBtn.addActionListener(e -> onRename(isExpense));
        JButton deleteBtn = Theme.secondaryButton("Delete Unused");
        deleteBtn.addActionListener(e -> onDelete(isExpense));

        btns.add(renameBtn);
        btns.add(deleteBtn);
        header.add(titleLbl, BorderLayout.WEST);
        header.add(btns, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void onAddCategory() {
        try {
            String name = nameField.getText();
            TransactionType type = (TransactionType) typeCombo.getSelectedItem();
            String color = type == TransactionType.INCOME ? "#10B981" : "#6366F1";
            dataManager.getCategoryService().addCategory(name, type, color);
            nameField.setText("");
            mainFrame.refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Category Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onRename(boolean isExpense) {
        JTable tbl = isExpense ? expenseTable : incomeTable;
        List<Category> list = isExpense ? expenseCategories : incomeCategories;
        int row = tbl.getSelectedRow();
        if (row < 0 || row >= list.size()) {
            JOptionPane.showMessageDialog(this, "Please select a category to rename.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Category selected = list.get(row);
        String newName = JOptionPane.showInputDialog(this, "Enter new name for '" + selected.getName() + "':", selected.getName());
        if (newName == null) return;
        try {
            dataManager.getCategoryService().renameCategory(
                    selected.getId(),
                    newName,
                    dataManager.getTransactionService(),
                    dataManager.getBudgetService()
            );
            mainFrame.refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rename Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onDelete(boolean isExpense) {
        JTable tbl = isExpense ? expenseTable : incomeTable;
        List<Category> list = isExpense ? expenseCategories : incomeCategories;
        int row = tbl.getSelectedRow();
        if (row < 0 || row >= list.size()) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Category selected = list.get(row);
        try {
            dataManager.getCategoryService().deleteUnusedCategory(
                    selected.getId(),
                    dataManager.getTransactionService(),
                    dataManager.getBudgetService()
            );
            mainFrame.refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete Category", JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        var catService = dataManager.getCategoryService();
        var txService = dataManager.getTransactionService();

        expenseCategories = catService.getByType(TransactionType.EXPENSE);
        incomeCategories = catService.getByType(TransactionType.INCOME);

        expenseModel.setRowCount(0);
        for (Category c : expenseCategories) {
            boolean used = txService.isCategoryUsed(c.getName(), TransactionType.EXPENSE);
            expenseModel.addRow(new Object[]{c.getName(), c.isDefaultCategory() ? "Default" : "Custom", used ? "In Use" : "Unused"});
        }

        incomeModel.setRowCount(0);
        for (Category c : incomeCategories) {
            boolean used = txService.isCategoryUsed(c.getName(), TransactionType.INCOME);
            incomeModel.addRow(new Object[]{c.getName(), c.isDefaultCategory() ? "Default" : "Custom", used ? "In Use" : "Unused"});
        }
    }
}
