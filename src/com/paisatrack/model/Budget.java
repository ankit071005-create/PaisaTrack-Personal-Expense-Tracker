package com.paisatrack.model;

import com.paisatrack.util.CsvUtils;

import java.time.YearMonth;
import java.util.Locale;

/**
 * Represents a monthly spending budget for a specific expense category.
 */
public class Budget extends FinancialRecord {

    private String categoryName;
    private YearMonth yearMonth;
    private double limitAmount;

    public Budget(String id, String categoryName, YearMonth yearMonth, double limitAmount) {
        super(id);
        setCategoryName(categoryName);
        setYearMonth(yearMonth);
        setLimitAmount(limitAmount);
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Budget category cannot be empty.");
        }
        this.categoryName = categoryName.trim();
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(YearMonth yearMonth) {
        this.yearMonth = yearMonth == null ? YearMonth.now() : yearMonth;
    }

    public double getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(double limitAmount) {
        if (limitAmount <= 0) {
            throw new IllegalArgumentException("Budget limit must be greater than zero.");
        }
        this.limitAmount = Math.round(limitAmount * 100.0) / 100.0;
    }

    @Override
    public String toCsvRow() {
        return CsvUtils.joinRow(
                getId(),
                categoryName,
                yearMonth.toString(),
                String.format(Locale.US, "%.2f", limitAmount)
        );
    }
}
