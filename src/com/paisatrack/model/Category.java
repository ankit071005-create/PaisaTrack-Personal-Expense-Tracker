package com.paisatrack.model;

import com.paisatrack.util.CsvUtils;

/**
 * Represents an income or expense category.
 */
public class Category extends FinancialRecord {

    private String name;
    private TransactionType type;
    private String colorHex;
    private boolean defaultCategory;

    public Category(String id, String name, TransactionType type, String colorHex, boolean defaultCategory) {
        super(id);
        setName(name);
        this.type = type == null ? TransactionType.EXPENSE : type;
        this.colorHex = (colorHex == null || colorHex.isBlank()) ? "#6366F1" : colorHex.trim();
        this.defaultCategory = defaultCategory;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.name = name.trim();
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public boolean isDefaultCategory() {
        return defaultCategory;
    }

    public void setDefaultCategory(boolean defaultCategory) {
        this.defaultCategory = defaultCategory;
    }

    @Override
    public String toCsvRow() {
        return CsvUtils.joinRow(
                getId(),
                name,
                type.name(),
                colorHex,
                Boolean.toString(defaultCategory)
        );
    }

    @Override
    public String toString() {
        return name;
    }
}
