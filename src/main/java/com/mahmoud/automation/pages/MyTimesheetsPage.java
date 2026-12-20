package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object for Time > Timesheets > My Timesheets. */
public class MyTimesheetsPage extends TimeBasePage {

    /** Tolerant anchor: matches either the Edit action or the period label. */
    private final By pageAnchor = By.xpath(
            "//button[normalize-space()='Edit'] | //*[contains(normalize-space(),'Timesheet Period')]");

    public MyTimesheetsPage(WebDriver driver) {
        super(driver);
    }

    public MyTimesheetsPage waitUntilLoaded() {
        wait.withMessage(() -> "My Timesheets not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/time/"),
                        ExpectedConditions.visibilityOfElementLocated(pageAnchor)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isMyTimesheetDisplayed() {
        return isDisplayed(pageAnchor);
    }
}