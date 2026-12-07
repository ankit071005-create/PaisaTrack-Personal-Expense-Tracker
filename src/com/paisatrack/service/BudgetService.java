package com.paisatrack.service;

import com.paisatrack.exception.ValidationException;
import com.paisatrack.model.Budget;
import com.paisatrack.storage.BudgetCsvRepository;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages monthly category-wise budgets, utilization, and exceeded warnings.
 */
public class BudgetService {

    public static class BudgetStatus {
        private final Budget budget;
        private final double spent;

        public BudgetStatus(Budget budget, double spent) {
            this.budget = budget;
            this.spent = spent;
        }

        public Budget getBudget() {
            return budget;
        }

        public double getSpent() {
            return spent;
        }

        public double getRemaining() {
            return budget.getLimitAmount() - spent;
        }

        public double getUtilizationPercent() {
            if (budget.getLimitAmount() <= 0) return 0;
            return (spent / budget.getLimitAmount()) * 100.0;
        }

        public boolean isExceeded() {
            return spent > budget.getLimitAmount();
        }

        public boolean isNearLimit() {
            double pct = getUtilizationPercent();
            return pct >= 80.0 && pct <= 100.0;
        }
    }

    private final BudgetCsvRepository repository;
    private final List<Budget> budgets;

    public BudgetService(BudgetCsvRepository repository) {
        this.repository = repository;
        this.budgets = new ArrayList<>(repository.loadAll());
    }

    public Budget setBudget(String categoryName, YearMonth yearMonth, double limitAmount) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new ValidationException("Category is required.");
        }
        if (limitAmount <= 0) {
            throw new ValidationException("Budget limit must be greater than zero.");
        }
        YearMonth targetMonth = yearMonth == null ? YearMonth.now() : yearMonth;
        for (Budget b : budgets) {
            if (b.getCategoryName().equalsIgnoreCase(categoryName.trim()) && b.getYearMonth().equals(targetMonth)) {
                b.setLimitAmount(limitAmount);
                repository.saveAll(budgets);
                return b;
            }
        }
        Budget created = new Budget(null, categoryName.trim(), targetMonth, limitAmount);
        budgets.add(created);
        repository.saveAll(budgets);
        return created;
    }

    public void deleteBudget(String id) {
        budgets.removeIf(b -> b.getId().equals(id));
        repository.saveAll(budgets);
    }

    public List<BudgetStatus> getBudgetStatuses(YearMonth month, TransactionService txService) {
        YearMonth targetMonth = month == null ? YearMonth.now() : month;
        return budgets.stream()
                .filter(b -> b.getYearMonth().equals(targetMonth))
                .map(b -> new BudgetStatus(b, txService.getCategoryExpenseForMonth(b.getCategoryName(), targetMonth)))
                .collect(Collectors.toList());
    }

    public void renameCategoryInBudgets(String oldName, String newName) {
        boolean changed = false;
        for (Budget b : budgets) {
            if (b.getCategoryName().equalsIgnoreCase(oldName)) {
                b.setCategoryName(newName);
                changed = true;
            }
        }
        if (changed) {
            repository.saveAll(budgets);
        }
    }

    public boolean isCategoryUsedInBudgets(String categoryName) {
        return budgets.stream().anyMatch(b -> b.getCategoryName().equalsIgnoreCase(categoryName));
    }

    public void replaceAll(List<Budget> newBudgets) {
        budgets.clear();
        budgets.addAll(newBudgets);
        repository.saveAll(budgets);
    }
}
