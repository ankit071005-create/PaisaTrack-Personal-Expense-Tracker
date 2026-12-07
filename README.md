# PaisaTrack – Personal Expense Tracker

**Tagline:** *Take Control of Your Money.*

PaisaTrack is a modern, offline-first personal finance and expense tracking desktop application built in **Java 17** using **Java Swing**, **Java 2D Graphics API**, and **local CSV storage**. Developed as an **Advanced Programming** college project by a six-member student team.

---

## Features

- **Interactive Dashboard**: Real-time Total Balance, Total Income, Total Expenses, Monthly Savings KPI cards, Quick Action buttons (`+ Add Income`, `+ Add Expense`, `View Reports`, `Export CSV`), Recent Transactions table, and dynamic Java 2D charts.
- **Full Transaction Management (CRUD)**: Add, edit, and delete Income/Expense transactions with ID, Description, Amount, Type, Category, Date, Payment Method, and Notes. Includes live search, multi-criteria filtering (Type, Category, Payment Method, Month), and multi-mode sorting.
- **Category Management**: Pre-seeded default income and expense categories with support for adding custom categories, renaming categories (automatically propagating to transactions and budgets), deleting unused categories, and case-insensitive duplicate prevention.
- **Monthly Budget Management**: Set monthly category-wise spending limits with real-time utilization percentages, remaining budget calculations, color-coded progress bars (healthy / near-limit / exceeded), and prominent **Budget Exceeded** alert banners.
- **Reports & Analytics**: Monthly Income, Monthly Expenses, Net Savings, Highest Expense Category, Category Breakdown table, and three dynamic **Java 2D** charts (Donut Chart, 6-Month Grouped Bar Chart, Daily Spending Trend Area Chart).
- **Persistent Local CSV Storage**: Automatic creation and persistence of `data/transactions.csv`, `data/categories.csv`, `data/budgets.csv`, and `data/settings.csv` using safe RFC-4180 CSV escaping/parsing, plus one-click CSV export.
- **Settings & Demo Mode**: Customize profile name, currency symbol (`₹`, `$`, `€`, `£`), monthly savings goal, and load realistic sample demo data for presentations.

---

## Screenshots

| Dashboard | Transactions |
| :---: | :---: |
| ![Dashboard](docs/screenshots/01_dashboard.png) | ![Transactions](docs/screenshots/02_transactions.png) |

| Budgets | Reports & Analytics |
| :---: | :---: |
| ![Budgets](docs/screenshots/04_budgets.png) | ![Reports](docs/screenshots/05_reports.png) |

---

## Technologies & Java Libraries Used

- **Java 17+ (SE)**
- **Java Swing (`javax.swing.*`)** – Desktop GUI framework, `CardLayout`, `JTable`, `JDialog`, `JProgressBar`, `JFileChooser`
- **Java AWT & Java 2D Graphics API (`java.awt.*`, `java.awt.geom.*`)** – Custom anti-aliased donut, grouped bar, and area trend charts
- **Java Time API (`java.time.LocalDate`, `java.time.YearMonth`)** – Date & monthly period handling
- **Java Collections Framework (`List`, `ArrayList`, `Map`, `LinkedHashMap`, `TreeMap`)** – In-memory data structures and aggregations
- **Java File I/O (`java.nio.file.*`, `BufferedReader`, `BufferedWriter`)** – Persistent local CSV storage

---

## Requirements

- **JDK 17 or later** (`javac` and `java` on PATH)
- Compatible with **VS Code**, **IntelliJ IDEA**, **Eclipse**, or command line.

---

## How to Compile and Run

### Using Command Line (Windows PowerShell)

```powershell
# 1. Compile all source files (Java 17 compatible)
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $files

# 2. Run the application
java -cp out com.paisatrack.Main
```

### Using Automated Test Suite

```powershell
New-Item -ItemType Directory -Force -Path out_test | Out-Null
$testFiles = Get-ChildItem -Path test -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -cp out -d out_test $testFiles
java -cp "out;out_test" com.paisatrack.PaisaTrackTestSuite
```

---

## Project Structure

```text
PaisaTrack-Personal-Expense-Tracker/
├── src/com/paisatrack/
│   ├── Main.java                       # Application entry point
│   ├── exception/                      # Custom exceptions (PaisaTrackException, StorageException, ValidationException)
│   ├── model/                          # Domain models (FinancialRecord, Transaction, IncomeTransaction, ExpenseTransaction, Category, Budget, AppSettings)
│   ├── service/                        # Business logic (TransactionService, CategoryService, BudgetService, ReportService, DataManager)
│   ├── storage/                        # CSV repositories (CsvRepository, AbstractCsvRepository, TransactionCsvRepository, etc.)
│   ├── util/                           # Helpers (CsvUtils, DateUtils, CurrencyFormatter, ValidationUtils)
│   └── ui/                             # Theme, MainFrame, custom Java 2D components/, and panels/
├── test/com/paisatrack/                # Automated test suite & screenshot runner
├── docs/                               # PPT, Word Report, Demo/Viva guide, and screenshots/
└── .gitignore
```

---

## UML Class Diagram

```mermaid
classDiagram
    class Identifiable {
        <<interface>>
        +getId() String
    }
    class CsvSerializable {
        <<interface>>
        +toCsvRow() String
    }
    class FinancialRecord {
        <<abstract>>
        -String id
        +getId() String
    }
    class Transaction {
        <<abstract>>
        -String description
        -double amount
        -String category
        -LocalDate date
        -PaymentMethod paymentMethod
        -String notes
        +getType()* TransactionType
        +getSignedAmount()* double
        +getDisplayPrefix()* String
    }
    class IncomeTransaction {
        +getType() TransactionType
        +getSignedAmount() double
        +getDisplayPrefix() String
    }
    class ExpenseTransaction {
        +getType() TransactionType
        +getSignedAmount() double
        +getDisplayPrefix() String
    }
    class Category {
        -String name
        -TransactionType type
        -String colorHex
        -boolean defaultCategory
    }
    class Budget {
        -String categoryName
        -YearMonth yearMonth
        -double limitAmount
    }
    class CsvRepository~T~ {
        <<interface>>
        +loadAll() List~T~
        +saveAll(List~T~) void
        +getFilePath() Path
    }
    class AbstractCsvRepository~T~ {
        <<abstract>>
        -Path filePath
        -String headerRow
        +loadAll() List~T~
        +saveAll(List~T~) void
        #fromCsvFields(List~String~)* T
    }

    Identifiable <|.. FinancialRecord
    CsvSerializable <|.. FinancialRecord
    FinancialRecord <|-- Transaction
    FinancialRecord <|-- Category
    FinancialRecord <|-- Budget
    Transaction <|-- IncomeTransaction
    Transaction <|-- ExpenseTransaction
    CsvRepository <|.. AbstractCsvRepository
```

---

## Data Storage Information

All data is stored locally in the `data/` directory (created automatically on first launch):
- `data/transactions.csv` – All income and expense records
- `data/categories.csv` – Default and custom categories
- `data/budgets.csv` – Monthly category budget limits
- `data/settings.csv` – User profile, currency symbol, and savings goal

---

## Team Members (Group of 6)

> *Update placeholders with your actual team names and roll numbers before final submission.*

| # | Student Name | Roll Number | Primary Module / Responsibility |
| :-: | :--- | :--- | :--- |
| 1 | `[Member 1 - Team Lead]` | `[Roll No. 1]` | Project Planning, Requirements & Core Architecture |
| 2 | `[Member 2]` | `[Roll No. 2]` | Domain Models, OOP Hierarchy & Custom Exceptions |
| 3 | `[Member 3]` | `[Roll No. 3]` | CSV Persistence Layer & Transaction Management Service |
| 4 | `[Member 4]` | `[Roll No. 4]` | Main Swing Frame, Theme & Dashboard UI |
| 5 | `[Member 5]` | `[Roll No. 5]` | Budgets, Reports & Java 2D Custom Charts |
| 6 | `[Member 6]` | `[Roll No. 6]` | Automated Testing, Documentation, PPT & Demo Prep |

---

## GitHub Repository

- **Repository URL:** https://github.com/ankit071005-create/PaisaTrack-Personal-Expense-Tracker
