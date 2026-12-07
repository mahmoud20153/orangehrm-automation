# OrangeHRM Test Automation Framework

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-green?style=flat-square&logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.10-blue?style=flat-square)
![Browser](https://img.shields.io/badge/Browser-Microsoft%20Edge-blue?style=flat-square&logo=microsoftedge)
![GitHub Workflow Status](https://img.shields.io/github/actions/workflow/status/mahmoud20153/orangehrm-automation/ci.yml?branch=main&label=CI%20Build&style=flat-square)

A professional UI test automation framework for the OrangeHRM demo application, built with Java 17, Selenium WebDriver 4, and TestNG, following the Page Object Model (POM) design pattern.

**Author:** Mahmoud Reda — [github.com/mahmoud20153](https://github.com/mahmoud20153)

## Tech Stack

| Tool | Purpose |
|---|---|
| **Java 17 (LTS)** | Core programming language |
| **Selenium WebDriver 4.46** | Browser automation and DOM interaction |
| **TestNG 7.10** | Test execution, assertions, and suite management |
| **Microsoft Edge** | Browser used for UI automation |
| **Maven** | Build automation and dependency management |
| **Allure** | HTML test reporting with attachments |
| **SLF4J + Logback** | Structured console logging |
| **GitHub Actions** | CI/CD pipeline for automated test execution |

## Application Modules & Test Coverage

### 1. Login Module
- Verify successful login with valid credentials.
- Verify login failure with invalid credentials.
- Validate required username and password fields.
- Verify logout functionality.
- Verify login page elements and navigation.

### 2. PIM Module – Employee Management
- Verify employee list display.
- Add a new employee.
- Validate mandatory employee fields.
- Verify duplicate Employee ID validation.
- Search for employees.
- Edit existing employee information.
- Delete employees.
- Verify employee details and table updates.

### 3. Admin Module – User Management
- Verify access to the User Management page.
- Filter users by User Role (Admin and ESS).
- Verify that filtering displays only users matching the selected role.
- Reset filters and verify that the full user list is restored.
- Search for users by username.
- Verify User Management page navigation.

**Data-Driven Testing:** Role filtering scenarios use TestNG `@DataProvider` to execute the same test with different user roles.

## Architecture & Design Patterns

- **Page Object Model (POM):** Separates page locators and interactions from test logic, improving maintainability and reusability.
- **State-Transition POM:** Navigation methods return the destination page object (e.g., `login()` returns `DashboardPage`), while methods that remain on the same page return `this`, enabling fluent method chaining.
- **Thread-Safe Execution:** `DriverFactory` uses `ThreadLocal<WebDriver>` to maintain isolated WebDriver instances for test execution.
- **Explicit Waits:** Uses `WebDriverWait` and `ExpectedConditions` for synchronization, avoiding hard-coded `Thread.sleep()` calls and implicit waits.
- **Data-Driven Testing:** TestNG `@DataProvider` separates test data from test logic, allowing multiple scenarios to run with different inputs.
- **Row-Scoped Table Interactions:** Table actions such as Edit and Delete are identified using business keys (e.g., Employee ID) rather than fixed row indexes.
- **Dynamic UI Handling:** Uses `JavascriptExecutor` where appropriate for reliable table interactions and handles dropdown overlays with explicit wait conditions.
- **Automated Failure Evidence:** A custom TestNG listener captures screenshots when tests fail and attaches them to Allure reports.

## Project Structure

```text
src/
├── main/
│   ├── java/com/mahmoud/automation/
│   │   ├── config/
│   │   │   └── ConfigReader.java
│   │   ├── drivers/
│   │   │   └── DriverFactory.java
│   │   ├── pages/
│   │   │   ├── BasePage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── DashboardPage.java
│   │   │   ├── PimEmployeeListPage.java
│   │   │   ├── PimAddEmployeePage.java
│   │   │   ├── PimPersonalDetailsPage.java
│   │   │   └── AdminUserManagementPage.java
│   │   └── utils/
│   │       ├── ScreenshotUtil.java
│   │       └── TestDataUtil.java
│   └── resources/
│       └── config.properties
│
└── test/
    └── java/com/mahmoud/automation/
        ├── base/
        │   └── BaseTest.java
        ├── data/
        │   ├── LoginData.java
        │   ├── PimData.java
        │   └── AdminData.java
        ├── listeners/
        │   └── TestListener.java
        └── tests/
            ├── SmokeTest.java
            ├── LoginTest.java
            ├── PimTest.java
            └── AdminTest.java

testng.xml
```

## Test Execution

Run the complete TestNG suite using Maven:

```bash
mvn clean test
```

Run the suite using the TestNG XML configuration:

```bash
mvn test -Dsurefire.suiteXmlFiles=testng.xml
```

## Latest Regression Test Results

| Metric | Result |
|---|---:|
| Total Tests | 22 |
| Passed | 22 |
| Failed | 0 |
| Skipped | 0 |

**Execution Status:** All 22 regression tests passed successfully using Microsoft Edge.

## Reporting

The framework integrates with Allure to provide detailed test execution reports, including test results and failure screenshots.

Generate the Allure report using:

```bash
allure serve target/allure-results
```

## Author

**Mahmoud Reda**

Software Testing Engineer | QA Automation

[GitHub](https://github.com/mahmoud20153) · [Project Repository](https://github.com/mahmoud20153/orangehrm-automation)
