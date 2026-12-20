package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object for Time > Attendance > My Records (read-only). */
public class AttendanceMyRecordsPage extends TimeBasePage {

    /** Tolerant anchor: the filter's Search button or the records table. */
    private final By pageAnchor = By.xpath(
            "//button[normalize-space()='Search'] | //div[contains(@class,'oxd-table')]");

    public AttendanceMyRecordsPage(WebDriver driver) {
        super(driver);
    }

    public AttendanceMyRecordsPage waitUntilLoaded() {
        wait.withMessage(() -> "Attendance My Records not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/attendance/"),
                        ExpectedConditions.visibilityOfElementLocated(pageAnchor)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isAttendanceDisplayed() {
        return isDisplayed(pageAnchor);
    }

    public int getRecordsCount() {
        return readRecordsCount();
    }
}