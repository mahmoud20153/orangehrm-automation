# OrangeHRM Test Automation Framework

Professional UI test automation framework for the OrangeHRM demo application, built with Java 17, Selenium 4 and TestNG, following the Page Object Model design pattern.

**Author:** Mahmoud Reda - [github.com/mahmoud20153](https://github.com/mahmoud20153)

## Tech Stack

| Tool | Purpose |
|---|---|
| Java 17 (LTS) | Language |
| Selenium WebDriver 4.46 | Browser automation |
| TestNG 7.10 | Test framework and suite management |
| Maven | Build and dependency management |
| Selenium Manager | Automatic browser-driver resolution |
| Allure | Reporting |
| SLF4J | Logging |

## Architecture

- **Page Object Model (POM):** one page class per screen. `BasePage` provides wait-safe interactions (no `Thread.sleep`, no implicit waits) and waits for OrangeHRM's form-loader overlay to disappear before clicking or typing.
- **State-transition POM:** navigation methods return the destination page object (`login()` returns `DashboardPage`), giving compile-time safety. Methods that stay on the same page return `this`, enabling fluent chaining.
- **ThreadLocal driver management:** `DriverFactory` stores the WebDriver in a `ThreadLocal`, so each thread owns its own browser. The suite runs sequentially by default and is ready for parallel execution. Supports Chrome, Firefox and Edge.
- **Config-driven execution:** `config.properties` with JVM system-property override, for example `mvn test -Dbrowser=firefox -Dheadless=true`.
- **Data-driven testing:** `@DataProvider` classes keep test data separate from test logic. Each case has a name that appears in logs and screenshot filenames.
- **Failure evidence:** a TestNG `ITestListener` captures a screenshot on every failure, saves it to `target/screenshots` and attaches it to the Allure report.

## Project Structure

```text
src/
├── main/
│   ├── java/com/mahmoud/automation/
│   │   ├── config/     ConfigReader
│   │   ├── drivers/    DriverFactory (ThreadLocal)
│   │   ├── pages/      BasePage, LoginPage, DashboardPage,
│   │   │               PimEmployeeListPage, PimAddEmployeePage,
│   │   │               PimPersonalDetailsPage
│   │   └── utils/      ScreenshotUtil, TestDataUtil
│   └── resources/      config.properties
└── test/
    └── java/com/mahmoud/automation/
        ├── base/       BaseTest (driver lifecycle, loginAsAdmin)
        ├── data/       LoginData, PimData (DataProviders)
        ├── listeners/  TestListener (screenshot on failure, Allure attachment)
        └── tests/      SmokeTest, LoginTest, PimTest
testng.xml              Suite definition (root)
```

## Current Test Coverage

16 automated UI tests.

- **Smoke:** login page loads with the correct title.
- **Login:**
  - valid login lands on the Dashboard
  - logout returns to the Login page
  - data-driven validation cases (empty username, empty password, both empty) show "Required"
  - data-driven invalid-credential cases show "Invalid credentials"
- **PIM:**
  - navigation from the Dashboard to the Employee List
  - add an employee with mandatory fields and verify the saved name on the Personal Details page
  - data-driven Add Employee validation (empty first name, empty last name, both empty)
  - duplicate Employee Id is rejected with an error message
  - search an employee by Employee Id, delete it, and verify it no longer appears

## How to Run

### Option 1: IntelliJ IDEA (recommended for local development)
1. Open the project in IntelliJ IDEA (JDK 17).
2. Right-click `testng.xml` and choose **Run 'testng.xml'**.

### Option 2: Command line (CI/CD style)
Requires Maven 3.6+ on the PATH:
```bash
mvn clean test
```

Override configuration without editing any file:
```bash
mvn clean test -Dbrowser=chrome -Dheadless=true
```

## Reports

### Allure report
```bash
mvn allure:serve
```

### Failure screenshots
Saved to `target/screenshots` as `<testName>[<caseName>]_<timestamp>.png` (the case name is included for data-driven tests).

## Configuration

Settings live in `src/main/resources/config.properties`:

| Key | Description |
|---|---|
| `app.url` | Application base URL |
| `browser` | `chrome`, `firefox` or `edge` |
| `headless` | Run without a visible browser window |
| `explicit.wait` | Explicit wait timeout in seconds |
| `valid.username` / `valid.password` | Credentials used by `loginAsAdmin()` |

Any key can be overridden from the command line with `-Dkey=value`.

## Roadmap

- [x] Page Object Model with `BasePage` and fluent navigation
- [x] Data-driven login tests via TestNG DataProvider
- [x] PIM: add employee, including negative and duplicate-Id cases
- [x] PIM: search and delete employee
- [ ] PIM: edit employee
- [ ] Admin module: user search and creation
- [ ] Leave module: apply-leave flow
- [ ] Test data cleanup after each test
- [ ] Retry analyzer for demo-site flakiness
- [ ] GitHub Actions CI workflow

## Key Design Decisions

- Explicit waits only: deterministic, flake-resistant tests.
- Locators are private to page classes; tests contain no locators.
- Test data is separated from test logic (DataProviders), and credentials come from configuration rather than test code.
- Unique, timestamp-based test data so reruns never collide.
- `.gitignore` excludes build output (`target/`), IDE state (`.idea/`) and report folders.

## Notes

Tests run against the public OrangeHRM demo site. Its data is reset periodically and shared with other users, so occasional slowness is expected.