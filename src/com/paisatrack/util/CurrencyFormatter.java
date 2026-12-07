package com.paisatrack.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats monetary values consistently across the UI.
 */
public final class CurrencyFormatter {

    private static String currencySymbol = "₹";

    private CurrencyFormatter() {
    }

    public static void setCurrencySymbol(String symbol) {
        if (symbol != null && !symbol.isBlank()) {
            currencySymbol = symbol.trim();
        }
    }

    public static String getCurrencySymbol() {
        return currencySymbol;
    }

    public static String format(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        if (amount < 0) {
            return "-" + currencySymbol + " " + nf.format(Math.abs(amount));
        }
        return currencySymbol + " " + nf.format(amount);
    }

    public static String formatCompact(double amount) {
        double abs = Math.abs(amount);
        String prefix = amount < 0 ? "-" + currencySymbol : currencySymbol;
        if (abs >= 1_00_000) {
            return String.format(Locale.US, "%s%.1fL", prefix, abs / 1_00_000.0);
        }
        if (abs >= 1_000) {
            return String.format(Locale.US, "%s%.1fK", prefix, abs / 1_000.0);
        }
        return String.format(Locale.US, "%s%.0f", prefix, abs);
    }
}
