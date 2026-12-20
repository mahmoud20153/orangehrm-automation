# OrangeHRM Test Automation Framework

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-green?style=flat-square&logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.10-blue?style=flat-square)
![GitHub Workflow Status](https://img.shields.io/github/actions/workflow/status/mahmoud20153/orangehrm-automation/ci.yml?branch=main&label=CI%20Build&style=flat-square)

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
| **GitHub Actions** | CI/CD pipeline for headless test execution |

##  Architecture & Design Patterns

- **State-Transition POM:** Navigation methods return the destination page object (e.g., `login()` returns `DashboardPage`), enforcing compile-time safety. Methods that stay on the same page return `this`, enabling fluent chaining.
- **Thread-Safe Execution:** `DriverFactory` uses `ThreadLocal<WebDriver>` for complete test isolation; the suite is parallel-ready and supports Chrome, Firefox and Edge.
- **Explicit Waits Only:** Zero `Thread.sleep()` in test logic and zero implicit waits. Every wait carries a message supplier that prints the live URL on failure.
- **Structural Page-Load Anchors:** Load waits anchor on URL + a stable control — never on data. A records-count label or table row is data, and data may legitimately be absent.
- **Multi-Step Widget Handling:** OXD selects (open → option → overlay-invisible), autocomplete (type hint → wait options → click option), and two-step top-nav dropdowns are each modeled once in shared code.
- **SPA & Async UI Handling:** `JavascriptExecutor` performs atomic table column reads (immune to `StaleElementReferenceException` during Vue re-renders); clicks are stale-safe and interception-safe with automatic re-location.
- **Precondition-Aware Tests:** When a shared-environment precondition is unmet (e.g., no leave balance), tests throw `SkipException` with a clear reason instead of misreporting an environment issue as a product defect.
- **Global Resilience:** An `IRetryAnalyzer` applied via `IAnnotationTransformer` retries environment-induced failures up to twice, keeping the suite honest about real bugs and tolerant of demo-site blips.
- **Automated Failure Evidence:** A TestNG `ITestListener` captures a screenshot at the exact moment of failure and attaches it to the Allure report.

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