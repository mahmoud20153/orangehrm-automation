# OrangeHRM Test Automation Framework

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-green?style=flat-square&logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.10-blue?style=flat-square)
![GitHub Workflow Status](https://img.shields.io/github/actions/workflow/status/mahmoud20153/orangehrm-automation/ci.yml?branch=main&label=CI%20Build&style=flat-square)
[![Live Allure Report](https://img.shields.io/badge/Allure-Live%20Report-green?style=flat-square)](https://mahmoud20153.github.io/orangehrm-automation/)

Professional UI test automation framework for the OrangeHRM demo application, built with Java 17, Selenium 4, and TestNG, strictly following the Page Object Model (POM) design pattern.

**Author:** Mahmoud Reda — [github.com/mahmoud20153](https://github.com/mahmoud20153)

##  Tech Stack

| Tool | Purpose |
|---|---|
| **Java 17 (LTS)** | Core programming language |
| **Selenium WebDriver 4.46** | Browser automation and DOM interaction |
| **TestNG 7.10** | Test execution, assertions, and suite management |
| **Maven** | Build automation and dependency management |
| **Allure** | Rich HTML test reporting with attachments |
| **SLF4J + Logback** | Structured console logging |
| **GitHub Actions** | CI/CD pipeline: headless execution + published reports |

##  Architecture & Design Patterns

- **State-Transition POM:** Navigation methods return the destination page object (e.g., `login()` returns `DashboardPage`), enforcing compile-time safety. Methods that stay on the same page return `this`, enabling fluent chaining.
- **Thread-Safe Execution:** `DriverFactory` uses `ThreadLocal<WebDriver>` for complete test isolation; the suite is parallel-ready and supports Chrome, Firefox and Edge.
- **Explicit Waits Only:** Zero `Thread.sleep()` in test logic and zero implicit waits. Every wait carries a message supplier that prints the live URL on failure.
- **Structural Page-Load Anchors:** Load waits anchor on URL + a stable control — never on data. A records-count label or table row is data, and data may legitimately be absent.
- **Multi-Step Widget Handling:** OXD selects (open → option → overlay-invisible), autocomplete (type hint → wait options → click option), and two-step top-nav dropdowns are each modeled once in shared code.
- **SPA & Async UI Handling:** `JavascriptExecutor` performs atomic table column reads (immune to `StaleElementReferenceException` during Vue re-renders); clicks are stale-safe and interception-safe with automatic re-location.
- **Precondition-Aware Tests:** When a shared-environment precondition is unmet (e.g., no leave balance), tests throw `SkipException` with a clear reason instead of misreporting an environment issue as a product defect.
- **Global Resilience:** An `IRetryAnalyzer` applied via `IAnnotationTransformer` retries environment-induced failures up to twice, keeping the suite honest about real bugs and tolerant of demo-site blips.
- **CI/CD with Public Reporting:** A two-job pipeline — `regression` runs the headless suite and builds the Allure report; `publish-report` (the only job holding `pages: write`) deploys it to GitHub Pages after a green `main` build.
- **Automated Failure Evidence:** A TestNG `ITestListener` captures a screenshot at the exact moment of failure; results, screenshots and the HTML report are uploaded as artifacts on every run — including failed ones.

##  Project Structure

```text
src/
├── main/
│   ├── java/com/mahmoud/automation/
│   │   ├── config/       ConfigReader (properties mapping)
│   │   ├── drivers/      DriverFactory (ThreadLocal WebDriver management)
│   │   ├── pages/        BasePage, LoginPage, DashboardPage,
│   │   │                 PimEmployeeListPage, PimAddEmployeePage, PimPersonalDetailsPage,
│   │   │                 AdminUserManagementPage,
│   │   │                 LeaveBasePage, LeaveListPage, LeaveApplyPage, LeaveMyLeavePage,
│   │   │                 TimeBasePage, EmployeeTimesheetsPage, EmployeeTimesheetDetailPage,
│   │   │                 MyTimesheetsPage, AttendanceMyRecordsPage
│   │   └── utils/        ScreenshotUtil, TestDataUtil
│   └── resources/        config.properties
└── test/
    └── java/com/mahmoud/automation/
        ├── base/         BaseTest (driver lifecycle, loginAsAdmin fixture)
        ├── data/         LoginData, PimData, AdminData (TestNG DataProviders)
        ├── listeners/    TestListener (screenshot on failure), RetryTransformer (global retry)
        └── tests/        SmokeTest, LoginTest, PimTest, AdminTest, LeaveTest, TimeTest
testng.xml                Suite definition and listener registration
.github/workflows/ci.yml  CI pipeline (regression + Pages publish)
```

##  Current Test Coverage (31 Automated UI Tests)

###  Smoke (1)
- Login page loads with the correct title.

###  Authentication (8)
- Valid login lands on the Dashboard; logout returns to Login.
- Data-driven invalid credentials (3 cases) show "Invalid credentials".
- Data-driven empty-field validation (3 cases) show "Required".

###  PIM (8)
- Navigation to Employee List; add employee and verify saved values from form inputs.
- Data-driven missing-name validation (3 cases); duplicate Employee Id rejection.
- Search by Id, delete, and verify disappearance; edit last name and verify persistence after reload.

###  Admin (5)
- Navigation to System Users; data-driven User Role filter (Admin/ESS) asserting every row matches.
- Username search; Reset restores the baseline record count.

###  Leave (3)
- Leave List opens; type filter asserts every row matches the selected type.
- Apply-leave end-to-end (dynamic leave type, ISO/`yyyy-dd-MM` tolerant dates) verified in My Leave — **skips with a reason** when the employee has no leave balance.

###  Time (6)
- Employee Timesheets opens; empty employee name shows "Required".
- Pending-timesheets count matches rendered rows and column reads.
- My Timesheets and Attendance → My Records open via two-step top-nav dropdowns.
- Autocomplete-select an employee (derived from the pending table, never hardcoded) and open their timesheet.

##  How to Run

### Option 1: IntelliJ IDEA (recommended for local development)
1. Open the project in IntelliJ IDEA (JDK 17).
2. Right-click `testng.xml` → **Run 'testng.xml'**.

### Option 2: Command line (CI/CD style)
```bash
mvn clean test
mvn clean test -Dbrowser=edge -Dheadless=true
```

##  Reports & Evidence

 **Live report:** [mahmoud20153.github.io/orangehrm-automation](https://mahmoud20153.github.io/orangehrm-automation/) — refreshed automatically on every green `main` build.

Locally:
```bash
mvn allure:serve
```

- Failure screenshots are saved to `target/screenshots` as `<testName>[<caseName>]_<timestamp>.png`.
- Every CI run uploads `allure-results`, `failure-screenshots` and the built `allure-report` as downloadable artifacts — including failed runs.

##  Configuration

Settings live in `src/main/resources/config.properties`; any key can be overridden with `-Dkey=value`.

| Key | Description |
|---|---|
| `app.url` | Application base URL |
| `browser` | `chrome`, `firefox` or `edge` |
| `headless` | Run without a visible browser window |
| `explicit.wait` | Explicit wait timeout in seconds |
| `valid.username` / `valid.password` | Credentials used by `loginAsAdmin()` |

##  Roadmap

- [x] Page Object Model with fluent state transitions and ThreadLocal drivers
- [x] Data-driven Auth, PIM and Admin coverage with cleanup hooks
- [x] Leave module with dynamic reference data and precondition-aware skipping
- [x] Time module: dropdown navigation, autocomplete selection, attendance records
- [x] Global retry analyzer for shared-demo flakiness
- [x] GitHub Actions CI workflow with Allure report artifacts
- [x] Allure report published to GitHub Pages (live public URL)
- [ ] Parallel test execution via TestNG `parallel` + ThreadLocal drivers
- [ ] Punch In/Out as a self-restoring state machine
- [ ] Leave entitlement seeding for guaranteed apply-leave coverage

##  Key Design Decisions

1. **Waits assert contracts, not presence:** after a filter, the suite polls until *every row matches the filter*, because stale unfiltered rows can still be on screen.
2. **Reads are atomic:** table columns are read via JavaScript by header text, immune to reordering and re-render races.
3. **Load anchors are structural:** URL + stable control; data-dependent waits caused false timeouts on empty result sets.
4. **Tests own their data:** unique timestamped ids, dynamic leave types, and employees derived from live tables — never hardcoded reference data.
5. **Skip ≠ fail:** unmet environment preconditions raise `SkipException` with a reason; product defects fail.
6. **Evidence survives failure:** CI artifacts and screenshots are uploaded with `if: always()`, because evidence matters most when the build is red.
7. **Least privilege in CI:** only the publish job holds `pages: write`; the regression job runs with read-only contents access.

##  Notes

Tests run against the public OrangeHRM demo site — a shared environment with periodic resets and concurrent users. The framework's structural anchors, atomic reads, precondition skips, and global retry are specifically engineered for that volatility.