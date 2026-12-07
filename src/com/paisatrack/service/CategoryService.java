package com.paisatrack.service;

import com.paisatrack.exception.ValidationException;
import com.paisatrack.model.Category;
import com.paisatrack.model.TransactionType;
import com.paisatrack.storage.CategoryCsvRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages default and user-defined income/expense categories.
 */
public class CategoryService {

    private final CategoryCsvRepository repository;
    private final List<Category> categories;

    public CategoryService(CategoryCsvRepository repository) {
        this.repository = repository;
        this.categories = new ArrayList<>(repository.loadAll());
        if (this.categories.isEmpty()) {
            seedDefaultCategories();
        }
    }

    public void seedDefaultCategories() {
        categories.clear();
        // Default Expense Categories
        categories.add(new Category(null, "Food & Dining", TransactionType.EXPENSE, "#EF4444", true));
        categories.add(new Category(null, "Groceries", TransactionType.EXPENSE, "#F97316", true));
        categories.add(new Category(null, "Transport", TransactionType.EXPENSE, "#3B82F6", true));
        categories.add(new Category(null, "Rent & Housing", TransactionType.EXPENSE, "#8B5CF6", true));
        categories.add(new Category(null, "Utilities & Bills", TransactionType.EXPENSE, "#06B6D4", true));
        categories.add(new Category(null, "Education", TransactionType.EXPENSE, "#6366F1", true));
        categories.add(new Category(null, "Healthcare", TransactionType.EXPENSE, "#EC4899", true));
        categories.add(new Category(null, "Entertainment", TransactionType.EXPENSE, "#F59E0B", true));
        categories.add(new Category(null, "Shopping", TransactionType.EXPENSE, "#14B8A6", true));
        categories.add(new Category(null, "Other Expense", TransactionType.EXPENSE, "#64748B", true));

        // Default Income Categories
        categories.add(new Category(null, "Salary", TransactionType.INCOME, "#10B981", true));
        categories.add(new Category(null, "Allowance", TransactionType.INCOME, "#22C55E", true));
        categories.add(new Category(null, "Freelance", TransactionType.INCOME, "#0EA5E9", true));
        categories.add(new Category(null, "Scholarship", TransactionType.INCOME, "#6366F1", true));
        categories.add(new Category(null, "Investments", TransactionType.INCOME, "#14B8A6", true));
        categories.add(new Category(null, "Other Income", TransactionType.INCOME, "#64748B", true));

        repository.saveAll(categories);
    }

    public List<Category> getAll() {
        return new ArrayList<>(categories);
    }

    public List<Category> getByType(TransactionType type) {
        return categories.stream()
                .filter(c -> c.getType() == type)
                .collect(Collectors.toList());
    }

    public List<String> getNamesByType(TransactionType type) {
        return categories.stream()
                .filter(c -> c.getType() == type)
                .map(Category::getName)
                .collect(Collectors.toList());
    }

    public Category addCategory(String name, TransactionType type, String colorHex) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Category name cannot be empty.");
        }
        String trimmed = name.trim();
        if (exists(trimmed, type, null)) {
            throw new ValidationException("Category '" + trimmed + "' already exists for " + type.getDisplayName() + ".");
        }
        Category category = new Category(null, trimmed, type, colorHex, false);
        categories.add(category);
        repository.saveAll(categories);
        return category;
    }

    public void renameCategory(String id, String newName, TransactionService txService, BudgetService budgetService) {
        if (newName == null || newName.isBlank()) {
            throw new ValidationException("New category name cannot be empty.");
        }
        Category target = categories.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Category not found."));

        String trimmed = newName.trim();
        if (exists(trimmed, target.getType(), id)) {
            throw new ValidationException("Category '" + trimmed + "' already exists.");
        }
        String oldName = target.getName();
        target.setName(trimmed);
        repository.saveAll(categories);

        if (txService != null) {
            txService.renameCategoryInTransactions(oldName, trimmed, target.getType());
        }
        if (budgetService != null && target.getType() == TransactionType.EXPENSE) {
            budgetService.renameCategoryInBudgets(oldName, trimmed);
        }
    }

    public void deleteUnusedCategory(String id, TransactionService txService, BudgetService budgetService) {
        Category target = categories.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ValidationException("Category not found."));

        if (txService != null && txService.isCategoryUsed(target.getName(), target.getType())) {
            throw new ValidationException("Cannot delete '" + target.getName() + "' because it is used by existing transactions.");
        }
        if (budgetService != null && target.getType() == TransactionType.EXPENSE
                && budgetService.isCategoryUsedInBudgets(target.getName())) {
            throw new ValidationException("Cannot delete '" + target.getName() + "' because it has active budgets.");
        }
        categories.remove(target);
        repository.saveAll(categories);
    }

    public String getColorForCategory(String name, TransactionType type) {
        return categories.stream()
                .filter(c -> c.getType() == type && c.getName().equalsIgnoreCase(name))
                .map(Category::getColorHex)
                .findFirst()
                .orElse("#64748B");
    }

    private boolean exists(String name, TransactionType type, String excludeId) {
        return categories.stream().anyMatch(c ->
                c.getType() == type
                        && c.getName().equalsIgnoreCase(name)
                        && (excludeId == null || !c.getId().equals(excludeId))
        );
    }
}
