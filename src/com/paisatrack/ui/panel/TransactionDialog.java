package com.paisatrack.ui.panel;

import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.service.DataManager;
import com.paisatrack.ui.Theme;
import com.paisatrack.util.DateUtils;
import com.paisatrack.util.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Modal dialog for adding or editing an Income or Expense transaction.
 */
public class TransactionDialog extends JDialog {

    private final DataManager dataManager;
    private final Transaction existing;
    private boolean saved = false;

    private JComboBox<TransactionType> typeCombo;
    private JTextField descriptionField;
    private JTextField amountField;
    private JComboBox<String> categoryCombo;
    private JTextField dateField;
    private JComboBox<PaymentMethod> methodCombo;
    private JTextField notesField;

    public TransactionDialog(Window owner, DataManager dataManager, Transaction existing, TransactionType defaultType) {
        super(owner, existing == null ? "Add Transaction" : "Edit Transaction", ModalityType.APPLICATION_MODAL);
        this.dataManager = dataManager;
        this.existing = existing;

        initUi(defaultType);
        pack();
        setMinimumSize(new Dimension(460, 440));
        setLocationRelativeTo(owner);
    }

    private void initUi(TransactionType defaultType) {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel(existing == null ? "New Financial Transaction" : "Update Transaction (" + existing.getId() + ")");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        typeCombo = new JComboBox<>(TransactionType.values());
        Theme.styleComboBox(typeCombo);
        if (existing != null) {
            typeCombo.setSelectedItem(existing.getType());
        } else if (defaultType != null) {
            typeCombo.setSelectedItem(defaultType);
        }

        descriptionField = new JTextField(existing != null ? existing.getDescription() : "", 22);
        Theme.styleTextField(descriptionField);

        amountField = new JTextField(existing != null ? String.format(java.util.Locale.US, "%.2f", existing.getAmount()) : "", 22);
        Theme.styleTextField(amountField);

        categoryCombo = new JComboBox<>();
        Theme.styleComboBox(categoryCombo);
        reloadCategories();
        if (existing != null) {
            categoryCombo.setSelectedItem(existing.getCategory());
        }

        typeCombo.addActionListener(e -> reloadCategories());

        dateField = new JTextField(existing != null ? DateUtils.formatIso(existing.getDate()) : DateUtils.formatIso(LocalDate.now()), 22);
        Theme.styleTextField(dateField);

        methodCombo = new JComboBox<>(PaymentMethod.values());
        Theme.styleComboBox(methodCombo);
        if (existing != null) {
            methodCombo.setSelectedItem(existing.getPaymentMethod());
        }

        notesField = new JTextField(existing != null ? existing.getNotes() : "", 22);
        Theme.styleTextField(notesField);

        addRow(form, gbc, 0, "Type *", typeCombo);
        addRow(form, gbc, 1, "Description *", descriptionField);
        addRow(form, gbc, 2, "Amount *", amountField);
        addRow(form, gbc, 3, "Category *", categoryCombo);
        addRow(form, gbc, 4, "Date (YYYY-MM-DD) *", dateField);
        addRow(form, gbc, 5, "Payment Method", methodCombo);
        addRow(form, gbc, 6, "Notes", notesField);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton cancelBtn = Theme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = Theme.primaryButton(existing == null ? "Save Transaction" : "Update Transaction");
        saveBtn.addActionListener(e -> onSave());

        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void reloadCategories() {
        TransactionType type = (TransactionType) typeCombo.getSelectedItem();
        List<String> names = dataManager.getCategoryService().getNamesByType(type);
        categoryCombo.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
    }

    private void onSave() {
        try {
            TransactionType type = (TransactionType) typeCombo.getSelectedItem();
            String desc = ValidationUtils.requireNonBlank(descriptionField.getText(), "Description");
            double amount = ValidationUtils.parsePositiveAmount(amountField.getText(), "Amount");
            String category = (String) categoryCombo.getSelectedItem();
            if (category == null || category.isBlank()) {
                throw new IllegalArgumentException("Please select a category.");
            }
            LocalDate date = DateUtils.parseDate(dateField.getText());
            PaymentMethod method = (PaymentMethod) methodCombo.getSelectedItem();
            String notes = notesField.getText();

            if (existing == null) {
                dataManager.getTransactionService().add(type, desc, amount, category, date, method, notes);
            } else {
                dataManager.getTransactionService().update(existing.getId(), type, desc, amount, category, date, method, notes);
            }
            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
