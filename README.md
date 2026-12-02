OrangeHRM Test Automation Framework

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-green?style=flat-square&logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.10-blue?style=flat-square)
![GitHub Workflow Status](https://img.shields.io/github/actions/workflow/status/mahmoud20153/orangehrm-automation/ci.yml?branch=main&label=CI%20Build&style=flat-square)

Professional UI test automation framework for the OrangeHRM demo application, built with Java 17, Selenium 4, and TestNG, strictly following the Page Object Model (POM) design pattern.

**Author:** Mahmoud Reda — [github.com/mahmoud20153](https://github.com/mahmoud20153)

Tech Stack

| Tool | Purpose |
|---|---|
| **Java 17 (LTS)** | Core programming language |
| **Selenium WebDriver 4.46** | Browser automation and DOM interaction |
| **TestNG 7.10** | Test execution, assertions, and suite management |
| **Maven** | Build automation and dependency management |
| **Allure** | Rich HTML test reporting with attachments |
| **SLF4J + Logback** | Structured console logging |
| **GitHub Actions** | CI/CD pipeline for headless test execution |

Architecture & Design Patterns

- **State-Transition POM:** Navigation methods return the destination page object (e.g., `login()` returns `DashboardPage`), enforcing compile-time safety. Methods that stay on the same page return `this`, enabling fluent method chaining.
- **Thread-Safe Execution:** `DriverFactory` utilizes `ThreadLocal<WebDriver>` to guarantee complete test isolation, making the suite 100% safe for parallel execution.
- **Explicit Waits Only:** Zero `Thread.sleep()` and zero implicit waits. Interactions rely on `WebDriverWait` and `ExpectedConditions` to ensure deterministic, flake-resistant tests.
- **Data-Driven Testing:** TestNG `@DataProvider` classes decouple test data from test logic. Each data set has a unique name that appears in logs, Allure reports, and failure screenshot filenames.
- **Row-Scoped Table Interactions:** Table actions (Edit/Delete) are scoped by business keys (e.g., Employee ID) rather than row indexes, eliminating race conditions caused by asynchronous table refreshes.
- **SPA & Async UI Handling:** Uses `JavascriptExecutor` for atomic table column reads (preventing `StaleElementReferenceException` during Vue/React re-renders) and explicit overlay invisibility waits to prevent dropdown animations from intercepting clicks (Phantom Clicks).
- **Automated Failure Evidence:** A custom `ITestListener` automatically captures a screenshot at the exact moment of failure, saves it locally, and attaches it to the Allure report.

Project Structure

```text
src/
├── main/
│   ├── java/com/mahmoud/automation/
│   │   ├── config/       ConfigReader (properties mapping)
│   │   ├── drivers/      DriverFactory (ThreadLocal WebDriver management)
│   │   ├── pages/        BasePage, LoginPage, DashboardPage, 
│   │   │                 PimEmployeeListPage, PimAddEmployeePage, PimPersonalDetailsPage,
│   │   │                 AdminUserManagementPage
│   │   └── utils/        ScreenshotUtil, TestDataUtil
│   └── resources/        config.properties
└── test/
    └── java/com/mahmoud/automation/
        ├── base/         BaseTest (driver lifecycle, loginAsAdmin fixture)
        ├── data/         LoginData, PimData, AdminData (TestNG DataProviders)
        ├── listeners/    TestListener (screenshot on failure, Allure attachment)
        └── tests/        SmokeTest, LoginTest, PimTest, AdminTest
testng.xml                Suite definition and listener registration