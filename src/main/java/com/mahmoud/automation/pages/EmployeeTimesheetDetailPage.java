package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Read-only Page Object for a single employee's timesheet. */
public class EmployeeTimesheetDetailPage extends TimeBasePage {

    private static final Logger log = LoggerFactory.getLogger(EmployeeTimesheetDetailPage.class);

    private final By periodLabel = By.xpath("//*[contains(normalize-space(),'Timesheet Period')]");

    public EmployeeTimesheetDetailPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Anchors on URL + either:
     *  - the employee name appears anywhere on the page (flexible matching), or
     *  - the Timesheet Period label is visible (fallback for when name format varies).
     */
    public EmployeeTimesheetDetailPage waitUntilLoaded(String employeeName) {
        wait.withMessage(() -> "Timesheet for '" + employeeName + "' not loaded. URL=" + driver.getCurrentUrl())
                .until(d -> d.getCurrentUrl().contains("/time/viewTimesheet")
                        && (pageContainsName(employeeName) || isDisplayed(periodLabel)));
        waitForLoaderToDisappear();
        return this;
    }

    /**
     * Checks if the page contains the employee name. Tolerant of:
     * - Case differences
     * - Name split across elements
     * - "LastName, FirstName" vs "FirstName LastName"
     */
    private boolean pageContainsName(String fullName) {
        String pageText = getPageText();

        // Try exact match first (case-insensitive)
        if (pageText.toLowerCase().contains(fullName.toLowerCase())) {
            return true;
        }

        // Split name into parts and check if ALL parts are present
        String[] parts = fullName.trim().split("\\s+");
        long matchingParts = 0;
        for (String part : parts) {
            if (pageText.toLowerCase().contains(part.toLowerCase())) {
                matchingParts++;
            }
        }

        // Require at least 2/3 of the name parts to be present
        return matchingParts >= Math.max(2, parts.length * 2 / 3);
    }

    /**
     * Gets all visible text from the page body.
     */
    private String getPageText() {
        Object body = ((JavascriptExecutor) driver)
                .executeScript("return document.body.innerText;");
        return body != null ? body.toString() : "";
    }

    /**
     * Checks if this is the timesheet for the given employee.
     * Uses flexible name matching (see pageContainsName).
     */
    public boolean isTimesheetFor(String employeeName) {
        boolean contains = pageContainsName(employeeName);
        if (!contains) {
            String pageText = getPageText();
            log.warn("Employee name '{}' not found on page. Page text (first 500 chars): {}",
                    employeeName, pageText.substring(0, Math.min(500, pageText.length())));
        }
        return contains;
    }

    public boolean hasPeriodLabel() {
        return isDisplayed(periodLabel);
    }
}