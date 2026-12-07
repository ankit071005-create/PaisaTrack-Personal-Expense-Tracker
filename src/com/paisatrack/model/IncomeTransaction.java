package com.paisatrack.model;

import java.time.LocalDate;

/**
 * Represents an incoming financial transaction (credit/earnings).
 */
public class IncomeTransaction extends Transaction {

    public IncomeTransaction(String id, String description, double amount, String category,
                             LocalDate date, PaymentMethod paymentMethod, String notes) {
        super(id, description, amount, category, date, paymentMethod, notes);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }

    @Override
    public double getSignedAmount() {
        return getAmount();
    }

    @Override
    public String getDisplayPrefix() {
        return "+";
    }
}
