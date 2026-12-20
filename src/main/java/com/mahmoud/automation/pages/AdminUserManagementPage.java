package com.mahmoud.automation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

/**
 * Page Object for Admin > User Management (System Users).
 *
 * Row cell indexes (0-based, checkbox included):
 * 0 = checkbox, 1 = Username, 2 = User Role, 3 = Employee Name, 4 = Status, 5 = Actions
 */
public class AdminUserManagementPage extends BasePage {

    private static final int CELL_USERNAME = 1;
    private static final int CELL_USER_ROLE = 2;

    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By usernameSearch = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By userRoleSelect = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]");
    private final By statusSelect = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By listBox = By.cssSelector("[role='listbox']");

    public AdminUserManagementPage(WebDriver driver) {
        super(driver);
    }

    // ---------- State ----------

    public boolean isEmployeeListDisplayed() {
        return isDisplayed(addButton);
    }

    public AdminUserManagementPage waitUntilLoaded() {

        wait.withMessage(() ->
                "System Users page URL not reached. Current URL: "
                        + driver.getCurrentUrl()
        ).until(ExpectedConditions.urlContains("/admin/viewSystemUsers"));

        wait.withMessage(() ->
                "System Users search form was not loaded. Current URL: "
                        + driver.getCurrentUrl()
        ).until(d ->
                d.findElements(usernameSearch).stream()
                        .anyMatch(WebElement::isDisplayed)
                        &&
                        d.findElements(searchButton).stream()
                                .anyMatch(WebElement::isDisplayed)
        );

        waitForLoaderToDisappear();

        return this;
    }

    // ---------- Records count (non-blocking) ----------

    private String readRecordsText() {
        String script =
                "var els = document.querySelectorAll('span, p, div');" +
                        "for (var i = 0; i < els.length; i++) {" +
                        "  var t = els[i].innerText || '';" +
                        "  if (t.indexOf('Records Found') !== -1 && t.length < 60) return t;" +
                        "}" +
                        "return '';";
        Object result = ((JavascriptExecutor) driver).executeScript(script);
        return result == null ? "" : result.toString();
    }

    /** -1 means "not rendered yet", so an outer polling wait can safely retry. */
    public int getRecordsCount() {
        String text = readRecordsText();
        if (text.contains("No Records Found")) {
            return 0;
        }
        String digits = text.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? -1 : Integer.parseInt(digits);
    }

    public AdminUserManagementPage waitForRecordsCount(int expected) {
        wait.withMessage(() -> "Records label never reached " + expected + ". URL=" + driver.getCurrentUrl())
                .until(d -> getRecordsCount() == expected);
        return this;
    }

    // ---------- Filters ----------

    private void selectDropdownValue(By selectLocator, String value) {
        click(selectLocator);
        By option = By.xpath("//div[@role='option'][normalize-space()='" + value + "']");
        wait.withMessage(() -> "Option '" + value + "' not visible in dropdown. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(option));
        click(option);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(listBox));
    }

    private void triggerSearch() {
        click(searchButton);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForLoaderToDisappear();
    }

    public AdminUserManagementPage filterByUserRole(String role) {
        selectDropdownValue(userRoleSelect, role);
        triggerSearch();
        return this;
    }

    public AdminUserManagementPage filterByStatus(String status) {
        selectDropdownValue(statusSelect, status);
        triggerSearch();
        return this;
    }

    public AdminUserManagementPage searchByUsername(String username) {
        type(usernameSearch, username);
        triggerSearch();
        return this;
    }

    public AdminUserManagementPage resetFilters() {
        click(resetButton);
        triggerSearch();
        return this;
    }

    // ---------- Results ----------

    public AdminUserManagementPage waitForResults(int expected) {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Expected " + expected + " row(s). Current URL: " + driver.getCurrentUrl())
                .until(d -> d.findElements(resultRows).size() == expected);
        return this;
    }

    public boolean hasResults(int expected) {
        try {
            waitForResults(expected);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public AdminUserManagementPage waitForAnyResult() {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Table shows no rows after search. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(resultRows).isEmpty());
        return this;
    }

    @SuppressWarnings("unchecked")
    public List<String> getColumnValues(int cellIndex) {
        String script = String.format(
                "var rows = document.querySelectorAll('.oxd-table-body .oxd-table-card');" +
                        "var results = [];" +
                        "for (var i = 0; i < rows.length; i++) {" +
                        "  var cells = rows[i].querySelectorAll('.oxd-table-cell');" +
                        "  if (cells.length > %d) { results.push(cells[%d].innerText.trim()); }" +
                        "}" +
                        "return results;", cellIndex, cellIndex);
        return (List<String>) ((JavascriptExecutor) driver).executeScript(script);
    }

    public List<String> getUsernameColumn() {
        return getColumnValues(CELL_USERNAME);
    }

    public List<String> getUserRoleColumn() {
        return getColumnValues(CELL_USER_ROLE);
    }

    public void waitForRoleFilter(String expectedRole) {

        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(10)
        );

        wait.until(d -> {

            List<String> roles = getUserRoleColumn();

            return !roles.isEmpty()
                    && roles.stream().allMatch(
                    role -> role.trim().equals(expectedRole)
            );
        });
    }
}