package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class PimEmployeeListPage extends BasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");

    private final By employeeIdSearch = By.xpath("//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    private final By firstRowEditButton = By.xpath("(//div[contains(@class,'oxd-table-card')])[1]" + "//div[contains(@class,'oxd-table-cell-actions')]" + "//button[.//i[contains(@class,'bi-pencil-fill')]]");
    private final By firstRowDeleteButton = By.xpath("(//div[contains(@class,'oxd-table-card')])[1]" + "//div[contains(@class,'oxd-table-cell-actions')]" + "//button[.//i[contains(@class,'bi-trash')]]");
    private final By confirmDeleteButton = By.xpath("//button[normalize-space()='Yes, Delete']");

    public PimEmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public boolean isEmployeeListDisplayed() {
        return isDisplayed(addButton);
    }

    public PimAddEmployeePage clickAdd() {
        click(addButton);
        return new PimAddEmployeePage(driver).waitUntilReady();
    }

    public PimEmployeeListPage searchByEmployeeId(String employeeId) {
        type(employeeIdSearch, employeeId);
        click(searchButton);
        return this;
    }

    /**
     * Waits until the table shows exactly the expected number of rows.
     */
    public boolean hasResults(int expected) {
        try {
            return wait.until(d -> d.findElements(resultRows).size() == expected);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public PimPersonalDetailsPage editFirstResult() {
        waitForSingleResult();
        click(firstRowEditButton);
        return new PimPersonalDetailsPage(driver).waitUntilReady();
    }

    public PimEmployeeListPage deleteFirstResult() {
        waitForSingleResult();
        click(firstRowDeleteButton);
        click(confirmDeleteButton);
        return this;
    }

    /** The list is ready when the loader is gone and the initial table has rows. */
    public PimEmployeeListPage waitUntilLoaded() {
        waitForLoaderToDisappear();
        wait.until(d -> !d.findElements(resultRows).isEmpty());
        return this;
    }

    /**
     * After Search the table refreshes asynchronously, so the old rows can still be on screen.
     * Acting on "the first row" before the refresh finishes could hit a different employee.
     */
    private void waitForSingleResult() {
        wait.until(d -> d.findElements(resultRows).size() == 1);
    }
}