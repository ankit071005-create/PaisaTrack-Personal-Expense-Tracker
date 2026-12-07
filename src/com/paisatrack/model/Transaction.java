package com.paisatrack.model;

import com.paisatrack.util.CsvUtils;
import com.paisatrack.util.DateUtils;

import java.time.LocalDate;

/**
 * Abstract base class for financial transactions.
 * Subclassed by IncomeTransaction and ExpenseTransaction to demonstrate
 * inheritance and polymorphism.
 */
public abstract class Transaction extends FinancialRecord {

    private String description;
    private double amount;
    private String category;
    private LocalDate date;
    private PaymentMethod paymentMethod;
    private String notes;

    protected Transaction(String id, String description, double amount, String category,
                          LocalDate date, PaymentMethod paymentMethod, String notes) {
        super(id);
        setDescription(description);
        setAmount(amount);
        setCategory(category);
        setDate(date);
        setPaymentMethod(paymentMethod);
        setNotes(notes);
    }

    public abstract TransactionType getType();

    /**
     * Polymorphic signed amount: positive for income, negative for expense.
     */
    public abstract double getSignedAmount();

    public abstract String getDisplayPrefix();

    public static Transaction create(String id, TransactionType type, String description,
                                     double amount, String category, LocalDate date,
                                     PaymentMethod paymentMethod, String notes) {
        if (type == TransactionType.INCOME) {
            return new IncomeTransaction(id, description, amount, category, date, paymentMethod, notes);
        }
        return new ExpenseTransaction(id, description, amount, category, date, paymentMethod, notes);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive.");
        }
        this.amount = Math.round(amount * 100.0) / 100.0;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = (category == null || category.isBlank()) ? "Other" : category.trim();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date == null ? LocalDate.now() : date;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod == null ? PaymentMethod.OTHER : paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    @Override
    public String toCsvRow() {
        return CsvUtils.joinRow(
                getId(),
                description,
                String.format(java.util.Locale.US, "%.2f", amount),
                getType().name(),
                category,
                DateUtils.formatIso(date),
                paymentMethod.name(),
                notes
        );
    }
}
