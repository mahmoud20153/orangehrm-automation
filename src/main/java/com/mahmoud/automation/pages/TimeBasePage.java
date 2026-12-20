package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Shared top-navigation for all Time screens.
 * Two-step dropdown navigation: click trigger, wait for item, click item.
 */
public abstract class TimeBasePage extends BasePage {

    protected TimeBasePage(WebDriver driver) {
        super(driver);
    }

    protected void openTopMenu(String menu, String item) {
        By trigger = By.xpath("//span[normalize-space()='" + menu + "']");
        By link = By.xpath("//a[normalize-space()='" + item + "']");

        click(trigger);
        wait.withMessage(() -> "Menu item '" + item + "' not visible under '" + menu
                        + "'. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(link));
        click(link);
    }

    public MyTimesheetsPage openMyTimesheets() {
        openTopMenu("Timesheets", "My Timesheets");
        return new MyTimesheetsPage(driver).waitUntilLoaded();
    }

    public EmployeeTimesheetsPage openEmployeeTimesheets() {
        openTopMenu("Timesheets", "Employee Timesheets");
        return new EmployeeTimesheetsPage(driver).waitUntilLoaded();
    }

    public AttendanceMyRecordsPage openAttendanceMyRecords() {
        openTopMenu("Attendance", "My Records");
        return new AttendanceMyRecordsPage(driver).waitUntilLoaded();
    }
}