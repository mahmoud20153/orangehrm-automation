package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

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
        wait.withMessage(() -> "System Users page not loaded. Current URL: " + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/admin/viewSystemUsers"),
                        ExpectedConditions.visibilityOfElementLocated(addButton)));
        waitForLoaderToDisappear();
        return this;
    }

    /** Inherits readRecordsText() / readRecordsCount() from BasePage — no local copy. */
    public int getRecordsCount() {
        return readRecordsCount();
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
    /**
     * Waits until the table actually REFLECTS the applied role filter:
     * rows exist AND every User Role cell equals the expected role.
     * Presence alone is not enough — stale unfiltered rows can still be on screen.
     */
    public AdminUserManagementPage waitForRoleFilter(String expectedRole) {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Table never reflected role filter '" + expectedRole
                        + "'. URL=" + driver.getCurrentUrl())
                .until(d -> {
                    List<String> roles = getUserRoleColumn();
                    return !roles.isEmpty() && roles.stream().allMatch(expectedRole::equals);
                });
        return this;
    }

    /** Same content contract for username search: every returned username contains the term. */
    public AdminUserManagementPage waitForUsernameFilter(String username) {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Table never reflected username search '" + username
                        + "'. URL=" + driver.getCurrentUrl())
                .until(d -> {
                    List<String> names = getUsernameColumn();
                    return !names.isEmpty() && names.stream().allMatch(n -> n.contains(username));
                });
        return this;
    }
}