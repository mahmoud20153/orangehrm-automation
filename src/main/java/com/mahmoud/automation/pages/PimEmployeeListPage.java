package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for PIM > Employee List.
 * <p>
 * Design rules:
 * - "Loaded" is anchored on URL + a stable control (Add button), NOT on row count,
 * because zero rows is a legitimate business state (empty filter / no records).
 * - Row actions are scoped to the row whose Id cell matches a business key,
 * never "first row", because the table refreshes asynchronously after Search.
 * - Every wait carries a message supplier that prints the live URL on failure.
 */
public class PimEmployeeListPage extends BasePage {

    // ---------- Stable locators ----------
    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By employeeIdSearch = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By confirmDeleteButton = By.xpath("//button[normalize-space()='Yes, Delete']");

    public PimEmployeeListPage(WebDriver driver) {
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

    /**
     * Waits until the list screen is truly ready: correct URL + Add button visible + loader gone.
     * Independent of how many rows the current filter returns.
     */
    public PimEmployeeListPage waitUntilLoaded() {
        wait.withMessage(() -> "Employee List not loaded. Current URL: " + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/pim/viewEmployeeList"),
                        ExpectedConditions.visibilityOfElementLocated(addButton)));
        waitForLoaderToDisappear();
        return this;
    }

    public PimAddEmployeePage clickAdd() {
        click(addButton);
        return new PimAddEmployeePage(driver).waitUntilReady();
    }

    // ---------- Search ----------

    public PimEmployeeListPage searchByEmployeeId(String employeeId) {
        type(employeeIdSearch, employeeId);
        click(searchButton);
        waitForLoaderToDisappear();
        return this;
    }

    /**
     * Explicit row-count expectation, used AFTER a search. Settles the loader first.
     */
    public PimEmployeeListPage waitForResults(int expected) {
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

    // ---------- Row actions (scoped by Id, race-free) ----------

    /**
     * Opens ONLY the employee with this Id — immune to refresh races and row order.
     */
    public PimPersonalDetailsPage editEmployeeById(String employeeId) {
        wait.withMessage(() -> "Edit button for Id " + employeeId + " not visible. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(editButtonInRow(employeeId)));
        click(editButtonInRow(employeeId));
        return new PimPersonalDetailsPage(driver).waitUntilReady();
    }

    /**
     * Deletes ONLY the employee with this Id, then waits until its row is gone.
     */
    public PimEmployeeListPage deleteEmployeeById(String employeeId) {
        wait.withMessage(() -> "Delete button for Id " + employeeId + " not visible. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(deleteButtonInRow(employeeId)));
        click(deleteButtonInRow(employeeId));
        click(confirmDeleteButton);
        wait.withMessage(() -> "Row for Id " + employeeId + " still present after delete. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.invisibilityOfElementLocated(rowLocator(employeeId)));
        return this;
    }

    public int getVisibleResultsCount() {
        return driver.findElements(resultRows).size();
    }

}