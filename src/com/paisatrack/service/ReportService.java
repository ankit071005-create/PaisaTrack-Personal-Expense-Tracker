package com.paisatrack.service;

import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Generates financial summaries, category breakdowns, and monthly trend analytics.
 */
public class ReportService {

    public static class MonthlyComparison {
        private final YearMonth month;
        private final double income;
        private final double expense;

        public MonthlyComparison(YearMonth month, double income, double expense) {
            this.month = month;
            this.income = income;
            this.expense = expense;
        }

        public YearMonth getMonth() {
            return month;
        }

        public double getIncome() {
            return income;
        }

        public double getExpense() {
            return expense;
        }

        public double getNetSavings() {
            return income - expense;
        }
    }

    private final TransactionService transactionService;

    public ReportService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public Map<String, Double> getCategoryWiseSpending(YearMonth month) {
        Map<String, Double> raw = new LinkedHashMap<>();
        for (Transaction tx : transactionService.getAll()) {
            if (tx.getType() == TransactionType.EXPENSE &&
                    (month == null || YearMonth.from(tx.getDate()).equals(month))) {
                raw.merge(tx.getCategory(), tx.getAmount(), Double::sum);
            }
        }
        return raw.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    public String getHighestExpenseCategory(YearMonth month) {
        Map<String, Double> breakdown = getCategoryWiseSpending(month);
        if (breakdown.isEmpty()) {
            return "None";
        }
        return breakdown.entrySet().iterator().next().getKey();
    }

    public double getHighestExpenseCategoryAmount(YearMonth month) {
        Map<String, Double> breakdown = getCategoryWiseSpending(month);
        if (breakdown.isEmpty()) {
            return 0.0;
        }
        return breakdown.entrySet().iterator().next().getValue();
    }

    public List<MonthlyComparison> getMonthlyComparisons(int numberOfMonths) {
        YearMonth current = YearMonth.now();
        List<MonthlyComparison> list = new ArrayList<>();
        for (int i = numberOfMonths - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            double inc = transactionService.getMonthlyIncome(ym);
            double exp = transactionService.getMonthlyExpenses(ym);
            list.add(new MonthlyComparison(ym, inc, exp));
        }
        return list;
    }

    public Map<LocalDate, Double> getDailySpendingTrend(YearMonth month) {
        Map<LocalDate, Double> daily = new TreeMap<>();
        YearMonth target = month == null ? YearMonth.now() : month;
        for (Transaction tx : transactionService.getAll()) {
            if (tx.getType() == TransactionType.EXPENSE && YearMonth.from(tx.getDate()).equals(target)) {
                daily.merge(tx.getDate(), tx.getAmount(), Double::sum);
            }
        }
        return daily;
    }

    public List<YearMonth> getAvailableMonths() {
        List<YearMonth> months = transactionService.getAll().stream()
                .map(tx -> YearMonth.from(tx.getDate()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        YearMonth now = YearMonth.now();
        if (!months.contains(now)) {
            months.add(0, now);
        }
        return months;
    }
}
