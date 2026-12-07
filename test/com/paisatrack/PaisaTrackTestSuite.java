package com.paisatrack;

import com.paisatrack.exception.ValidationException;
import com.paisatrack.model.Category;
import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.service.BudgetService.BudgetStatus;
import com.paisatrack.service.DataManager;
import com.paisatrack.service.TransactionService.SortOption;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Automated end-to-end verification suite for PaisaTrack core services and CSV persistence.
 */
public class PaisaTrackTestSuite {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("paisatrack_test_");
        try {
            testCrudAndPersistence(tempDir);
            testSearchFilterSort(tempDir);
            testCategoryManagement(tempDir);
            testBudgetsAndWarnings(tempDir);
            testReportsAndExport(tempDir);
            System.out.println("ALL TESTS PASSED (" + passed + " assertions verified).");
        } finally {
            deleteRecursive(tempDir);
        }
    }

    private static void testCrudAndPersistence(Path dir) {
        DataManager dm1 = new DataManager(dir);
        var txService = dm1.getTransactionService();

        Transaction inc = txService.add(TransactionType.INCOME, "Internship Stipend, Dec", 15000.0,
                "Salary", LocalDate.now(), PaymentMethod.NET_BANKING, "With \"quotes\" and, comma");
        Transaction exp = txService.add(TransactionType.EXPENSE, "Hostel Lunch", 450.50,
                "Food & Dining", LocalDate.now(), PaymentMethod.UPI, "Canteen");

        assertTrue(txService.getAll().size() == 2, "Should have 2 transactions");
        assertClose(txService.getTotalIncome(), 15000.0, "Total income");
        assertClose(txService.getTotalExpenses(), 450.50, "Total expenses");
        assertClose(txService.getTotalBalance(), 14549.50, "Total balance");

        // Edit
        txService.update(exp.getId(), TransactionType.EXPENSE, "Hostel Dinner", 500.0,
                "Food & Dining", LocalDate.now(), PaymentMethod.UPI, "Updated note");
        assertClose(txService.getTotalExpenses(), 500.0, "Updated expense total");

        // Reload in new DataManager instance to verify CSV persistence
        DataManager dm2 = new DataManager(dir);
        assertTrue(dm2.getTransactionService().getAll().size() == 2, "Persisted 2 transactions across restart");
        Transaction reloadedInc = dm2.getTransactionService().findById(inc.getId()).orElseThrow();
        assertTrue("Internship Stipend, Dec".equals(reloadedInc.getDescription()), "CSV comma preservation");
        assertTrue("With \"quotes\" and, comma".equals(reloadedInc.getNotes()), "CSV quote preservation");

        // Delete
        dm2.getTransactionService().delete(exp.getId());
        assertTrue(dm2.getTransactionService().getAll().size() == 1, "Deleted 1 transaction");
    }

    private static void testSearchFilterSort(Path dir) {
        DataManager dm = new DataManager(dir);
        var tx = dm.getTransactionService();
        tx.add(TransactionType.EXPENSE, "Metro Ticket", 120.0, "Transport", LocalDate.now().minusDays(1), PaymentMethod.UPI, "");
        tx.add(TransactionType.EXPENSE, "Java Textbook", 899.0, "Education", LocalDate.now(), PaymentMethod.CREDIT_CARD, "");

        List<Transaction> searchRes = tx.searchAndFilter("Metro", null, "All", null, null, SortOption.DATE_DESC);
        assertTrue(searchRes.size() == 1 && searchRes.get(0).getDescription().equals("Metro Ticket"), "Search query");

        List<Transaction> sortedDesc = tx.searchAndFilter("", TransactionType.EXPENSE, "All", null, null, SortOption.AMOUNT_DESC);
        assertTrue(sortedDesc.get(0).getAmount() >= sortedDesc.get(1).getAmount(), "Sort amount descending");
    }

    private static void testCategoryManagement(Path dir) {
        DataManager dm = new DataManager(dir);
        var catService = dm.getCategoryService();
        var txService = dm.getTransactionService();
        var budgetService = dm.getBudgetService();

        Category added = catService.addCategory("Subscriptions", TransactionType.EXPENSE, "#6366F1");
        assertTrue(catService.getNamesByType(TransactionType.EXPENSE).contains("Subscriptions"), "Added category");

        // Duplicate prevention
        boolean dupThrown = false;
        try {
            catService.addCategory("subscriptions", TransactionType.EXPENSE, "#6366F1");
        } catch (ValidationException e) {
            dupThrown = true;
        }
        assertTrue(dupThrown, "Duplicate category rejected");

        // Delete unused
        catService.deleteUnusedCategory(added.getId(), txService, budgetService);
        assertTrue(!catService.getNamesByType(TransactionType.EXPENSE).contains("Subscriptions"), "Deleted unused category");

        // Prevent deleting used category ('Salary' is used in testCrudAndPersistence)
        Category salary = catService.getByType(TransactionType.INCOME).stream()
                .filter(c -> c.getName().equals("Salary")).findFirst().orElseThrow();
        boolean usedThrown = false;
        try {
            catService.deleteUnusedCategory(salary.getId(), txService, budgetService);
        } catch (ValidationException e) {
            usedThrown = true;
        }
        assertTrue(usedThrown, "Used category cannot be deleted");
    }

    private static void testBudgetsAndWarnings(Path dir) {
        DataManager dm = new DataManager(dir);
        YearMonth ym = YearMonth.now();
        dm.getBudgetService().setBudget("Education", ym, 500.0);
        List<BudgetStatus> statuses = dm.getBudgetService().getBudgetStatuses(ym, dm.getTransactionService());
        BudgetStatus edu = statuses.stream().filter(s -> s.getBudget().getCategoryName().equals("Education")).findFirst().orElseThrow();
        assertTrue(edu.isExceeded(), "Education budget (899 spent / 500 limit) should be exceeded");
        assertClose(edu.getRemaining(), -399.0, "Remaining budget negative when exceeded");
    }

    private static void testReportsAndExport(Path dir) throws Exception {
        DataManager dm = new DataManager(dir);
        YearMonth ym = YearMonth.now();
        String top = dm.getReportService().getHighestExpenseCategory(ym);
        assertTrue("Education".equals(top), "Highest expense category is Education");

        Map<String, Double> breakdown = dm.getReportService().getCategoryWiseSpending(ym);
        assertTrue(breakdown.containsKey("Education") && breakdown.containsKey("Transport"), "Category breakdown populated");

        Path exportPath = dir.resolve("export_test.csv");
        dm.getTransactionService().exportToCsv(exportPath);
        assertTrue(Files.exists(exportPath) && Files.size(exportPath) > 50, "CSV export created non-empty file");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
        passed++;
    }

    private static void assertClose(double actual, double expected, String msg) {
        if (Math.abs(actual - expected) > 0.01) {
            throw new AssertionError("FAILED " + msg + ": expected " + expected + ", got " + actual);
        }
        passed++;
    }

    private static void deleteRecursive(Path p) throws Exception {
        if (Files.isDirectory(p)) {
            try (var s = Files.list(p)) {
                for (Path child : s.toList()) {
                    deleteRecursive(child);
                }
            }
        }
        Files.deleteIfExists(p);
    }
}
