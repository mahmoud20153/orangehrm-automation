package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for Admin > User Management (System Users).
 *
 * Cell indexes inside a row (0-based, checkbox included):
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
    private final By recordsFoundLabel = By.xpath("//span[contains(normalize-space(),'Records Found')]");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    public AdminUserManagementPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Row-scoped locators (business-key targeting) ----------

    private By rowLocator(String employeeId) {
        return By.xpath("//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][normalize-space()='" + employeeId + "']]");
    }

    private By editButtonInRow(String employeeId) {
        return By.xpath("//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][normalize-space()='" + employeeId + "']]"
                + "//button[.//i[contains(@class,'bi-pencil-fill')]]");
    }

    private By deleteButtonInRow(String employeeId) {
        return By.xpath("//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][normalize-space()='" + employeeId + "']]"
                + "//button[.//i[contains(@class,'bi-trash')]]");
    }

    // ---------- State / navigation ----------

    public boolean isEmployeeListDisplayed() {
        return isDisplayed(addButton);
    }

    public AdminUserManagementPage waitUntilLoaded() {
        wait.withMessage(() -> "Employee List not loaded. Current URL: " + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/admin/viewSystemUsers"),
                        ExpectedConditions.visibilityOfElementLocated(addButton)));
        waitForLoaderToDisappear();
        return this;
    }

    // ---------- Filters ----------

    private void selectDropdownValue(By selectLocator, String value) {
        click(selectLocator);
        By option = By.xpath("//div[@role='option'][normalize-space()='" + value + "']");
        wait.withMessage(() -> "Option '" + value + "' not visible in dropdown. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(option));
        click(option);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[role='listbox']")));
    }


    private void triggerSearch() {
        click(searchButton);
        try {
            Thread.sleep(500); // Allow AJAX request to initiate and loader to mount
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
        type(usernameSearch, username);triggerSearch();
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

    /** Parses "(17) Records Found" into 17. */
    public int getRecordsCount() {
        return Integer.parseInt(getText(recordsFoundLabel).replaceAll("[^0-9]", ""));
    }

    public AdminUserManagementPage waitForRecordsCount(int expected) {
        wait.withMessage(() -> "Records label never reached " + expected + ". URL=" + driver.getCurrentUrl())
                .until(d -> getRecordsCount() == expected);
        return this;
    }

    @SuppressWarnings("unchecked")
    public List<String> getColumnValues(int cellIndex) {
        String script = String.format(
                "var rows = document.querySelectorAll('.oxd-table-body .oxd-table-card');" +
                        "var results = [];" +
                        "for (var i = 0; i < rows.length; i++) {" +
                        "  var cells = rows[i].querySelectorAll('.oxd-table-cell');" +
                        "  if (cells.length > %d) {" +
                        "    results.push(cells[%d].innerText.trim());" +
                        "  }" +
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

    public AdminUserManagementPage waitForAnyResult() {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Table shows no rows after search. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(resultRows).isEmpty());
        return this;
    }

}
//    public AdminUserManagementPage filterByUserRole(String role) {
//        selectDropdownValue(userRoleSelect, role);
//        triggerSearch();   // <--- CHANGED
//        return this;
//    }
//
//    public AdminUserManagementPage filterByStatus(String status) {
//        selectDropdownValue(statusSelect, status);
//        triggerSearch();   // <--- CHANGED
//        return this;
//    }
//
//    public AdminUserManagementPage searchByUsername(String username) {
//        type(usernameSearch, username);
//        triggerSearch();   // <--- CHANGED
//        return this;
//    }
//
//    public AdminUserManagementPage resetFilters() {
//        click(resetButton);
//        triggerSearch();   // <--- CHANGED (Click Search after Reset to apply empty filter)
//        return this;
//    }