package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class PimEmployeeListPage extends BasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");

    private final By employeeIdSearch = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    private final By firstRowDeleteButton = By.xpath(
            "(//div[contains(@class,'oxd-table-card')])[1]"
                    + "//div[contains(@class,'oxd-table-cell-actions')]"
                    + "//button[.//i[contains(@class,'bi-trash')]]");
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

    /** Waits until the table shows exactly the expected number of rows. */
    public boolean hasResults(int expected) {
        try {
            return wait.until(d -> d.findElements(resultRows).size() == expected);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public PimEmployeeListPage deleteFirstResult() {
        click(firstRowDeleteButton);
        click(confirmDeleteButton);
        return this;
    }
}