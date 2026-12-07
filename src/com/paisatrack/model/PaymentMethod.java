package com.paisatrack.model;

/**
 * Supported payment methods for transactions.
 */
public enum PaymentMethod {
    UPI("UPI"),
    CASH("Cash"),
    DEBIT_CARD("Debit Card"),
    CREDIT_CARD("Credit Card"),
    NET_BANKING("Net Banking"),
    WALLET("Digital Wallet"),
    OTHER("Other");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PaymentMethod fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        for (PaymentMethod method : values()) {
            if (method.name().equalsIgnoreCase(value.trim()) ||
                method.displayName.equalsIgnoreCase(value.trim())) {
                return method;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
