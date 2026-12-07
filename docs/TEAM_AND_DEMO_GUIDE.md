# PaisaTrack – Team Coordination, Demo Script & Viva Preparation

---

## 1. Six-Member Team Contribution Table (Template)

> **Important:** Replace `[Member Name]` and `[Roll No.]` with your actual teammate details and confirm each member's contribution before submitting.

| # | Name | Roll Number | Assigned Area | Specific Deliverables |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `[Member 1 Name]` | `[Roll No. 1]` | Project Planning & Requirements | Problem definition, scope, evaluation alignment, coordination |
| 2 | `[Member 2 Name]` | `[Roll No. 2]` | Java Models & OOP Architecture | `Identifiable`, `CsvSerializable`, `FinancialRecord`, `Transaction`, `IncomeTransaction`, `ExpenseTransaction`, `Category`, `Budget`, `exception/` |
| 3 | `[Member 3 Name]` | `[Roll No. 3]` | Transaction Management & Storage | `CsvUtils`, `AbstractCsvRepository`, `TransactionCsvRepository`, `TransactionService`, `CategoryService`, CSV Export |
| 4 | `[Member 4 Name]` | `[Roll No. 4]` | GUI & Dashboard | `Theme`, `MainFrame`, `SidebarButton`, `RoundedPanel`, `SummaryCard`, `DashboardPanel`, `TransactionsPanel`, `TransactionDialog` |
| 5 | `[Member 5 Name]` | `[Roll No. 5]` | Budgets, Reports & Java 2D Charts | `BudgetService`, `ReportService`, `BudgetsPanel`, `ReportsPanel`, `IncomeExpenseBarChart`, `CategoryPieChart`, `SpendingTrendChart` |
| 6 | `[Member 6 Name]` | `[Roll No. 6]` | Testing, Docs & Presentation | `PaisaTrackTestSuite`, `README.md`, 8–10 Slide PPT, 4–5 Page Word Report, Demo Script |

---

## 2. Copy-Paste Message for Your Group Chat

> Hey team! Here is our plan for our **Advanced Programming** project: **PaisaTrack – Personal Expense Tracker** (Java 17 + Java Swing + Java 2D + Local CSV Storage).
>
> **Deliverables we are submitting:**
> 1. GitHub Repository (complete Java source code, README, screenshots, docs)
> 2. Project Presentation (PPT, 8–10 slides)
> 3. Project Report (Word DOCX, 4–5 pages)
>
> **Responsibility Split (6 Members):**
> - Member 1: Planning, requirements & coordination
> - Member 2: OOP models & exception handling
> - Member 3: CSV persistence & transaction/category services
> - Member 4: Main Swing UI, Dashboard & Transactions screen
> - Member 5: Budgets, Reports & Java 2D charts
> - Member 6: Testing, documentation, PPT & Word report
>
> **Action needed from everyone right now:**
> Please reply with your **Full Name** and **Roll Number** so we can update the Team Contribution table in the PPT, Word report, and README. Also, let's review the Viva Q&A section before our demo!

---

## 3. Live Project Demonstration Script (5–6 Minutes)

1. **Introduction (Member 1 – 45 sec):**
   - Introduce **PaisaTrack – Personal Expense Tracker** ("Take Control of Your Money.").
   - State the problem: students/individuals lose track of daily UPI/cash spending and manual spreadsheets are error-prone.
   - Highlight that PaisaTrack is 100% offline, privacy-first, built in Java 17 + Swing + Java 2D + CSV.

2. **Dashboard & Quick Demo Setup (Member 4 – 1 min):**
   - Launch `com.paisatrack.Main`.
   - Go to **Settings** → click **Load Sample Demo Data** (if starting fresh) or show existing persisted data.
   - Return to **Dashboard**: point out the 4 KPI cards (Total Balance, Total Income, Total Expenses, Monthly Savings), the Java 2D **Income vs Expense Bar Chart**, the **Category Donut Chart**, and **Recent Transactions**.

3. **Transaction CRUD, Search, Filter & Sort (Member 3 – 1.5 min):**
   - Click **+ Add Expense** from Quick Actions → add e.g. `"Library Printouts"`, `150`, Category `Education`, Method `UPI`.
   - Show that Dashboard KPIs and charts update immediately.
   - Open **Transactions** tab → demonstrate live search (`"Library"`), type/category filters, sorting by Amount, editing the transaction, and exporting to CSV.

4. **Categories & Monthly Budgets (Member 5 – 1.5 min):**
   - Open **Categories** tab → add a custom category, show duplicate prevention, and show that an in-use category cannot be deleted.
   - Open **Budgets** tab → point out the **Budget Alert** banner for `Groceries` (exceeded at 111% in red), near-limit amber bars, and healthy green bars.

5. **Reports, Persistence & Architecture Wrap-up (Member 2 & 6 – 1 min):**
   - Open **Reports & Analytics** → show monthly net savings, highest expense category, and the **Daily Spending Trend** Java 2D area chart.
   - Close and reopen the app to prove **CSV persistence**.
   - Briefly mention `PaisaTrackTestSuite` (20 assertions passing) and the modular OOP package structure.

---

## 4. Viva Preparation Questions & Answers (Grounded in Actual Code)

**Q1. How does PaisaTrack demonstrate Inheritance and Polymorphism?**
- **Answer:** `FinancialRecord` is an abstract base class. `Transaction` extends `FinancialRecord`, and two concrete subclasses—`IncomeTransaction` and `ExpenseTransaction`—extend `Transaction`. Both override `getType()`, `getSignedAmount()` (returning `+amount` for income and `-amount` for expense), and `getDisplayPrefix()` (`"+"` or `"-"`). When `TransactionService.getTotalBalance()` sums `Transaction::getSignedAmount`, Java dispatches the method polymorphically at runtime.

**Q2. Where are Abstraction and Interfaces used?**
- **Answer:** We defined `Identifiable` (`getId()`) and `CsvSerializable` (`toCsvRow()`) interfaces, plus the generic `CsvRepository<T>` interface. `FinancialRecord`, `Transaction`, and `AbstractCsvRepository<T>` are abstract classes that define shared contracts and template logic while delegating specialized behavior to subclasses.

**Q3. How is Encapsulation implemented?**
- **Answer:** All model fields (`amount`, `description`, `category`, `date`, `limitAmount`) are `private` and accessed via getters/setters that enforce invariants (for example, `Transaction.setAmount()` and `Budget.setLimitAmount()` reject non-positive values).

**Q4. How does your CSV persistence handle commas or quotes in descriptions/notes?**
- **Answer:** `CsvUtils.escape()` and `CsvUtils.parseRow()` implement RFC-4180 style quoting. Fields containing commas or double quotes are wrapped in `"..."`, and internal quotes are escaped as `""`. On startup, `AbstractCsvRepository.loadAll()` reads UTF-8 lines safely and skips malformed rows without crashing.

**Q5. Why did you use `CardLayout` in `MainFrame`?**
- **Answer:** `CardLayout` lets us switch cleanly between Dashboard, Transactions, Categories, Budgets, Reports, and Settings inside a single window without opening multiple frames, and each panel implements `Refreshable` so its data stays synchronized whenever a transaction or budget changes.

**Q6. How are the charts drawn without external charting libraries?**
- **Answer:** We used the **Java 2D Graphics API** (`Graphics2D`, `RenderingHints.KEY_ANTIALIASING`, `RoundRectangle2D`, `Arc2D`, `Ellipse2D`, `Path2D`, `GradientPaint`) inside custom `JPanel` subclasses (`IncomeExpenseBarChart`, `CategoryPieChart`, `SpendingTrendChart`) that repaint dynamically from `ReportService` data.

**Q7. Which Java Collections are used and why?**
- **Answer:** `ArrayList` stores ordered lists of transactions, categories, and budgets; `LinkedHashMap` preserves sorted descending order for category-wise spending; `TreeMap` keeps daily spending dates sorted chronologically for the trend line chart.

**Q8. How does Exception Handling work in PaisaTrack?**
- **Answer:** We created a custom hierarchy: `PaisaTrackException` (base), `ValidationException` (thrown by `ValidationUtils` and services on invalid inputs or duplicate categories), and `StorageException` (thrown by `AbstractCsvRepository` on I/O failures). UI dialogs catch exceptions and display clear `JOptionPane` messages.

---

## 5. Deadline 1 (60%) vs Deadline 2 (100%) Progress Status

- **Deadline 1 (60% Milestone):** Architecture, OOP models, CSV storage, Main GUI, Dashboard, and Transaction CRUD.
- **Deadline 2 (100% Complete):** Category Management, Monthly Budgets with progress bars & exceeded alerts, Reports & Analytics with 3 Java 2D charts, Settings & Demo Data loader, UI polishing, Automated Test Suite (20 assertions passing), Screenshots, README, PPT, and Word Report.
- Since all features are now implemented, compiled (`javac --release 17`), and verified, you can submit the complete 100% version if Deadline 1 has passed or if you are submitting the final project.
