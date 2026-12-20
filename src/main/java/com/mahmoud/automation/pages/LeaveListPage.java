package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/** Page Object for Leave > Leave List. */
public class LeaveListPage extends LeaveBasePage {

    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By leaveTypeSelect = By.xpath(
            "//label[normalize-space()='Leave Type']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]");
    private final By dropdownOptions = By.cssSelector("[role='listbox'] [role='option']");
    private final By listBox = By.cssSelector("[role='listbox']");

    public LeaveListPage(WebDriver driver) {
        super(driver);
    }

    public LeaveListPage waitUntilLoaded() {
        wait.withMessage(() -> "Leave List not loaded. Current URL: " + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/leave/viewLeaveList"),
                        ExpectedConditions.visibilityOfElementLocated(searchButton)));
        waitForLoaderToDisappear();
        return this;
    }

    /** Inherits readRecordsText() / readRecordsCount() from BasePage — no local copy. */
    public int getRecordsCount() {
        return readRecordsCount();
    }

    /** Picks the first real option from the Leave Type dropdown and returns its exact label. */
    public String selectFirstAvailableLeaveType() {
        click(leaveTypeSelect);
        wait.withMessage(() -> "Leave Type dropdown shows no options. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(dropdownOptions));

        List<String> labels = new ArrayList<>();
        for (WebElement option : driver.findElements(dropdownOptions)) {
            labels.add(option.getText().trim());
        }
        click(leaveTypeSelect);   // toggle closed
        wait.until(ExpectedConditions.invisibilityOfElementLocated(listBox));

        String chosen = labels.stream()
                .filter(s -> !s.isEmpty()
                        && !s.startsWith("--")
                        && !s.equalsIgnoreCase("No Records Found"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No leave types available on this environment. Options were: " + labels));

        selectOxdDropdownValue(leaveTypeSelect, chosen);
        return chosen;
    }

    public LeaveListPage search() {
        clickSearchAndSettle(searchButton);
        return this;
    }

    public List<String> getLeaveTypeColumn() {
        waitForLoaderToDisappear();
        return readColumnByHeader("Leave Type");
    }
}