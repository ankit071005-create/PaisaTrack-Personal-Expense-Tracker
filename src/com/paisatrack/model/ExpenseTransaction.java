package com.paisatrack.model;

import java.time.LocalDate;

/**
 * Represents an outgoing financial transaction (debit/spending).
 */
public class ExpenseTransaction extends Transaction {

    public ExpenseTransaction(String id, String description, double amount, String category,
                              LocalDate date, PaymentMethod paymentMethod, String notes) {
        super(id, description, amount, category, date, paymentMethod, notes);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }

    @Override
    public double getSignedAmount() {
        return -getAmount();
    }

    @Override
    public String getDisplayPrefix() {
        return "-";
    }
}
