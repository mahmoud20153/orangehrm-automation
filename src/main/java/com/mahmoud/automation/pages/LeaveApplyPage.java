package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for Leave > Apply.
 *
 * Date strategy: type the ISO value, commit with ENTER, then verify the input holds
 * the date in EITHER ISO (yyyy-MM-dd) or the demo's display format (yyyy-dd-MM).
 */
public class LeaveApplyPage extends LeaveBasePage {

    private final By leaveTypeSelect = By.xpath(
            "//label[normalize-space()='Leave Type']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]");
    private final By fromDateInput = By.xpath(
            "//label[normalize-space()='From Date']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By toDateInput = By.xpath(
            "//label[normalize-space()='To Date']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By commentsArea = By.xpath(
            "//label[normalize-space()='Comments']/ancestor::div[contains(@class,'oxd-input-group')]//textarea");

    /** Markup-stable anchor: the primary form action is always type=submit. */
    private final By applyButton = By.xpath("//button[@type='submit']");
    private final By successToast = By.cssSelector(".oxd-toast--success");
    private final By dropdownOptions = By.cssSelector("[role='listbox'] [role='option']");
    private final By listBox = By.cssSelector("[role='listbox']");

    public LeaveApplyPage(WebDriver driver) {
        super(driver);
    }

    public LeaveApplyPage waitUntilReady() {
        wait.withMessage(() -> "Apply Leave page not ready. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/leave/applyLeave"),
                        ExpectedConditions.visibilityOfElementLocated(applyButton)));
        waitForLoaderToDisappear();
        return this;
    }

    // ---------- Leave type ----------

    public LeaveApplyPage selectLeaveType(String leaveType) {
        selectOxdDropdownValue(leaveTypeSelect, leaveType);
        return this;
    }

    /**
     * Picks the first leave type this user is actually entitled to.
     * Hardcoding a type breaks on a shared demo where entitlements change.
     */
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
                        "No leave types available for this user. Options were: " + labels));

        selectOxdDropdownValue(leaveTypeSelect, chosen);
        return chosen;
    }

    // ---------- Dates ----------

    public LeaveApplyPage setFromDate(LocalDate date) {
        return setDate(fromDateInput, date);
    }

    public LeaveApplyPage setToDate(LocalDate date) {
        return setDate(toDateInput, date);
    }

    private LeaveApplyPage setDate(By inputLocator, LocalDate date) {
        String iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE);            // 2026-12-03
        String alt = date.format(DateTimeFormatter.ofPattern("yyyy-dd-MM"));   // 2026-03-12

        type(inputLocator, iso);
        waitForVisible(inputLocator).sendKeys(Keys.ENTER);

        wait.withMessage(() -> "Date input did not commit " + iso + ". URL=" + driver.getCurrentUrl())
                .until(d -> {
                    String value = d.findElement(inputLocator).getAttribute("value");
                    return iso.equals(value) || alt.equals(value);
                });
        return this;
    }

    // ---------- Submit ----------

    public LeaveApplyPage enterComments(String comments) {
        type(commentsArea, comments);
        return this;
    }

    public LeaveApplyPage apply() {
        click(applyButton);
        wait.withMessage(() -> "Success toast not shown after Apply. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(successToast));
        return this;
    }
}