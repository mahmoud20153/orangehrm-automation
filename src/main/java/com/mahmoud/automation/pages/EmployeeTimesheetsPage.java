package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/** Page Object for Time > Timesheets > Employee Timesheets. */
public class EmployeeTimesheetsPage extends TimeBasePage {

    /** Scoped to the form so it can never match the "View" buttons inside table rows. */
    private final By viewButton = By.xpath("//form//button[normalize-space()='View']");
    private final By employeeNameInput = By.xpath(
            "//label[contains(normalize-space(),'Employee Name')]/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By validationMessages = By.cssSelector(".oxd-input-field-error-message");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    public EmployeeTimesheetsPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeTimesheetsPage waitUntilLoaded() {
        wait.withMessage(() -> "Employee Timesheets not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/time/"),
                        ExpectedConditions.visibilityOfElementLocated(viewButton)));
        waitForLoaderToDisappear();
        wait.until(d -> readRecordsCount() >= 0);
        return this;
    }

    public boolean isSelectEmployeeDisplayed() {
        return isDisplayed(employeeNameInput) && isDisplayed(viewButton);
    }

    /** Clicks View with no employee selected — the required-field validation path. */
    public EmployeeTimesheetsPage clickView() {
        click(viewButton);
        return this;
    }

    public List<String> getValidationMessages() {
        waitForLoaderToDisappear();
        List<String> messages = new ArrayList<>();
        for (WebElement element : driver.findElements(validationMessages)) {
            String text = element.getText().trim();
            if (!text.isEmpty()) {
                messages.add(text);
            }
        }
        return messages;
    }

    public int getRecordsCount() {
        return readRecordsCount();
    }

    public int getPendingRowCount() {
        waitForLoaderToDisappear();
        return driver.findElements(resultRows).size();
    }

    public List<String> getPendingEmployeeNames() {
        waitForLoaderToDisappear();
        return readColumnByHeader("Employee Name");
    }
}