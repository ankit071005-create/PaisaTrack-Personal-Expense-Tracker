package com.paisatrack.service;

import com.paisatrack.exception.ValidationException;
import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.storage.TransactionCsvRepository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Business logic and CRUD operations for financial transactions.
 */
public class TransactionService {

    public enum SortOption {
        DATE_DESC("Date (Newest First)"),
        DATE_ASC("Date (Oldest First)"),
        AMOUNT_DESC("Amount (High to Low)"),
        AMOUNT_ASC("Amount (Low to High)"),
        CATEGORY_ASC("Category (A-Z)");

        private final String label;

        SortOption(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final TransactionCsvRepository repository;
    private final List<Transaction> transactions;

    public TransactionService(TransactionCsvRepository repository) {
        this.repository = repository;
        this.transactions = new ArrayList<>(repository.loadAll());
    }

    public List<Transaction> getAll() {
        return new ArrayList<>(transactions);
    }

    public Transaction add(TransactionType type, String description, double amount,
                           String category, LocalDate date, PaymentMethod method, String notes) {
        validate(description, amount, category, date);
        Transaction tx = Transaction.create(null, type, description, amount, category, date, method, notes);
        transactions.add(tx);
        persist();
        return tx;
    }

    public Transaction update(String id, TransactionType type, String description, double amount,
                              String category, LocalDate date, PaymentMethod method, String notes) {
        validate(description, amount, category, date);
        int index = findIndexById(id);
        if (index < 0) {
            throw new ValidationException("Transaction not found: " + id);
        }
        Transaction updated = Transaction.create(id, type, description, amount, category, date, method, notes);
        transactions.set(index, updated);
        persist();
        return updated;
    }

    public void delete(String id) {
        int index = findIndexById(id);
        if (index < 0) {
            throw new ValidationException("Transaction not found: " + id);
        }
        transactions.remove(index);
        persist();
    }

    public Optional<Transaction> findById(String id) {
        return transactions.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public void renameCategoryInTransactions(String oldName, String newName, TransactionType type) {
        boolean changed = false;
        for (Transaction tx : transactions) {
            if (tx.getType() == type && tx.getCategory().equalsIgnoreCase(oldName)) {
                tx.setCategory(newName);
                changed = true;
            }
        }
        if (changed) {
            persist();
        }
    }

    public boolean isCategoryUsed(String categoryName, TransactionType type) {
        return transactions.stream().anyMatch(
                tx -> tx.getType() == type && tx.getCategory().equalsIgnoreCase(categoryName)
        );
    }

    public List<Transaction> searchAndFilter(String query, TransactionType typeFilter,
                                             String categoryFilter, PaymentMethod methodFilter,
                                             YearMonth monthFilter, SortOption sortOption) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Transaction> filtered = transactions.stream()
                .filter(tx -> typeFilter == null || tx.getType() == typeFilter)
                .filter(tx -> categoryFilter == null || categoryFilter.equals("All")
                        || tx.getCategory().equalsIgnoreCase(categoryFilter))
                .filter(tx -> methodFilter == null || tx.getPaymentMethod() == methodFilter)
                .filter(tx -> monthFilter == null || YearMonth.from(tx.getDate()).equals(monthFilter))
                .filter(tx -> q.isEmpty()
                        || tx.getDescription().toLowerCase(Locale.ROOT).contains(q)
                        || tx.getCategory().toLowerCase(Locale.ROOT).contains(q)
                        || tx.getNotes().toLowerCase(Locale.ROOT).contains(q)
                        || tx.getPaymentMethod().getDisplayName().toLowerCase(Locale.ROOT).contains(q)
                        || tx.getId().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());

        Comparator<Transaction> comparator = switch (sortOption == null ? SortOption.DATE_DESC : sortOption) {
            case DATE_ASC -> Comparator.comparing(Transaction::getDate).thenComparing(Transaction::getId);
            case AMOUNT_DESC -> Comparator.comparingDouble(Transaction::getAmount).reversed();
            case AMOUNT_ASC -> Comparator.comparingDouble(Transaction::getAmount);
            case CATEGORY_ASC -> Comparator.comparing(Transaction::getCategory, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Transaction::getDate).reversed();
            case DATE_DESC -> Comparator.comparing(Transaction::getDate).reversed()
                    .thenComparing(Transaction::getId);
        };
        filtered.sort(comparator);
        return filtered;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactions.stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpenses() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalBalance() {
        return transactions.stream()
                .mapToDouble(Transaction::getSignedAmount)
                .sum();
    }

    public double getMonthlyIncome(YearMonth month) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME && YearMonth.from(t.getDate()).equals(month))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getMonthlyExpenses(YearMonth month) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE && YearMonth.from(t.getDate()).equals(month))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getMonthlySavings(YearMonth month) {
        return getMonthlyIncome(month) - getMonthlyExpenses(month);
    }

    public double getCategoryExpenseForMonth(String categoryName, YearMonth month) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .filter(t -> YearMonth.from(t.getDate()).equals(month))
                .filter(t -> t.getCategory().equalsIgnoreCase(categoryName))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public void replaceAll(List<Transaction> newTransactions) {
        transactions.clear();
        transactions.addAll(newTransactions);
        persist();
    }

    public void exportToCsv(Path path) {
        repository.exportToCsv(path, searchAndFilter("", null, "All", null, null, SortOption.DATE_DESC));
    }

    private int findIndexById(String id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void validate(String description, double amount, String category, LocalDate date) {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Description is required.");
        }
        if (amount <= 0) {
            throw new ValidationException("Amount must be greater than zero.");
        }
        if (category == null || category.isBlank()) {
            throw new ValidationException("Category is required.");
        }
        if (date == null) {
            throw new ValidationException("Date is required.");
        }
    }

    private void persist() {
        repository.saveAll(transactions);
    }
}
