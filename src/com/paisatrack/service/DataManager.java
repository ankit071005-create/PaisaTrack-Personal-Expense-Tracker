package com.paisatrack.service;

import com.paisatrack.model.AppSettings;
import com.paisatrack.model.Budget;
import com.paisatrack.model.PaymentMethod;
import com.paisatrack.model.Transaction;
import com.paisatrack.model.TransactionType;
import com.paisatrack.storage.BudgetCsvRepository;
import com.paisatrack.storage.CategoryCsvRepository;
import com.paisatrack.storage.SettingsRepository;
import com.paisatrack.storage.TransactionCsvRepository;
import com.paisatrack.util.CurrencyFormatter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Central application service coordinator managing repositories, services, and settings.
 */
public class DataManager {

    private final Path dataDir;
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final BudgetService budgetService;
    private final ReportService reportService;
    private final SettingsRepository settingsRepository;
    private AppSettings settings;

    public DataManager() {
        this(Paths.get("data"));
    }

    public DataManager(Path dataDir) {
        this.dataDir = dataDir;
        TransactionCsvRepository txRepo = new TransactionCsvRepository(dataDir.resolve("transactions.csv"));
        CategoryCsvRepository catRepo = new CategoryCsvRepository(dataDir.resolve("categories.csv"));
        BudgetCsvRepository budgetRepo = new BudgetCsvRepository(dataDir.resolve("budgets.csv"));
        this.settingsRepository = new SettingsRepository(dataDir.resolve("settings.csv"));

        this.settings = settingsRepository.load();
        CurrencyFormatter.setCurrencySymbol(this.settings.getCurrencySymbol());

        this.transactionService = new TransactionService(txRepo);
        this.categoryService = new CategoryService(catRepo);
        this.budgetService = new BudgetService(budgetRepo);
        this.reportService = new ReportService(transactionService);
    }

    public Path getDataDir() {
        return dataDir;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public CategoryService getCategoryService() {
        return categoryService;
    }

    public BudgetService getBudgetService() {
        return budgetService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    public AppSettings getSettings() {
        return settings;
    }

    public void saveSettings(AppSettings updated) {
        this.settings = updated;
        CurrencyFormatter.setCurrencySymbol(updated.getCurrencySymbol());
        settingsRepository.save(updated);
    }

    public void loadSampleDemoData() {
        categoryService.seedDefaultCategories();
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.now();
        YearMonth prevMonth = currentMonth.minusMonths(1);
        YearMonth twoMonthsAgo = currentMonth.minusMonths(2);

        List<Transaction> demo = new ArrayList<>();
        // Current month
        demo.add(Transaction.create("TX1001", TransactionType.INCOME, "Monthly Stipend & Allowance", 18000, "Allowance", today.withDayOfMonth(1), PaymentMethod.NET_BANKING, "Monthly student allowance"));
        demo.add(Transaction.create("TX1002", TransactionType.INCOME, "Freelance Java UI Project", 9500, "Freelance", today.withDayOfMonth(Math.min(5, today.getDayOfMonth())), PaymentMethod.UPI, "Client milestone payment"));
        demo.add(Transaction.create("TX1003", TransactionType.EXPENSE, "Hostel / Room Rent", 6500, "Rent & Housing", today.withDayOfMonth(2), PaymentMethod.UPI, "Monthly rent"));
        demo.add(Transaction.create("TX1004", TransactionType.EXPENSE, "Supermarket Groceries", 2450, "Groceries", today.withDayOfMonth(Math.min(3, today.getDayOfMonth())), PaymentMethod.DEBIT_CARD, "Weekly essentials"));
        demo.add(Transaction.create("TX1005", TransactionType.EXPENSE, "Metro & Bus Pass", 850, "Transport", today.withDayOfMonth(Math.min(4, today.getDayOfMonth())), PaymentMethod.UPI, "Monthly transit"));
        demo.add(Transaction.create("TX1006", TransactionType.EXPENSE, "Campus Canteen & Coffee", 1620, "Food & Dining", today.withDayOfMonth(Math.min(6, today.getDayOfMonth())), PaymentMethod.UPI, "Lunch and snacks"));
        demo.add(Transaction.create("TX1007", TransactionType.EXPENSE, "Textbooks & Lab Manual", 1350, "Education", today.withDayOfMonth(Math.min(7, today.getDayOfMonth())), PaymentMethod.CREDIT_CARD, "Semester books"));
        demo.add(Transaction.create("TX1008", TransactionType.EXPENSE, "Electricity & Wi-Fi Bill", 1180, "Utilities & Bills", today.withDayOfMonth(Math.min(7, today.getDayOfMonth())), PaymentMethod.NET_BANKING, "Shared apartment utilities"));

        // Previous month
        demo.add(Transaction.create("TX0901", TransactionType.INCOME, "Monthly Stipend & Allowance", 18000, "Allowance", prevMonth.atDay(1), PaymentMethod.NET_BANKING, "Monthly allowance"));
        demo.add(Transaction.create("TX0902", TransactionType.INCOME, "Merit Scholarship", 5000, "Scholarship", prevMonth.atDay(12), PaymentMethod.NET_BANKING, "Semester award"));
        demo.add(Transaction.create("TX0903", TransactionType.EXPENSE, "Hostel / Room Rent", 6500, "Rent & Housing", prevMonth.atDay(2), PaymentMethod.UPI, "Monthly rent"));
        demo.add(Transaction.create("TX0904", TransactionType.EXPENSE, "Groceries & Snacks", 3100, "Groceries", prevMonth.atDay(8), PaymentMethod.DEBIT_CARD, "Monthly groceries"));
        demo.add(Transaction.create("TX0905", TransactionType.EXPENSE, "Weekend Movie & Dinner", 1850, "Entertainment", prevMonth.atDay(15), PaymentMethod.UPI, "Friends outing"));
        demo.add(Transaction.create("TX0906", TransactionType.EXPENSE, "Cab & Metro Rides", 1120, "Transport", prevMonth.atDay(19), PaymentMethod.WALLET, "City commute"));
        demo.add(Transaction.create("TX0907", TransactionType.EXPENSE, "Pharmacy & Checkup", 940, "Healthcare", prevMonth.atDay(22), PaymentMethod.CASH, "Medical bill"));

        // Two months ago
        demo.add(Transaction.create("TX0801", TransactionType.INCOME, "Monthly Stipend & Allowance", 17500, "Allowance", twoMonthsAgo.atDay(1), PaymentMethod.NET_BANKING, "Monthly allowance"));
        demo.add(Transaction.create("TX0802", TransactionType.EXPENSE, "Hostel / Room Rent", 6500, "Rent & Housing", twoMonthsAgo.atDay(2), PaymentMethod.UPI, "Monthly rent"));
        demo.add(Transaction.create("TX0803", TransactionType.EXPENSE, "Dining & Cafes", 2800, "Food & Dining", twoMonthsAgo.atDay(10), PaymentMethod.UPI, "Meals"));
        demo.add(Transaction.create("TX0804", TransactionType.EXPENSE, "Winter Jacket", 2400, "Shopping", twoMonthsAgo.atDay(16), PaymentMethod.CREDIT_CARD, "Apparel"));
        demo.add(Transaction.create("TX0805", TransactionType.EXPENSE, "Broadband & Mobile", 999, "Utilities & Bills", twoMonthsAgo.atDay(20), PaymentMethod.UPI, "Internet plan"));

        transactionService.replaceAll(demo);

        List<Budget> demoBudgets = new ArrayList<>();
        demoBudgets.add(new Budget("BG1001", "Food & Dining", currentMonth, 2000));
        demoBudgets.add(new Budget("BG1002", "Groceries", currentMonth, 2200)); // Intentionally exceeded for demo!
        demoBudgets.add(new Budget("BG1003", "Transport", currentMonth, 1500));
        demoBudgets.add(new Budget("BG1004", "Rent & Housing", currentMonth, 7000));
        demoBudgets.add(new Budget("BG1005", "Utilities & Bills", currentMonth, 1500));
        budgetService.replaceAll(demoBudgets);
    }

    public void clearAllData() {
        transactionService.replaceAll(new ArrayList<>());
        budgetService.replaceAll(new ArrayList<>());
    }
}
