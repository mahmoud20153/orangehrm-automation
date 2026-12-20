package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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
 * The Apply screen has TWO valid ready states:
 *   1. the form (employee has leave balance), or
 *   2. the "No Leave Types with Leave Balance" notice (no entitlement).
 * waitUntilReady accepts either; the TEST decides whether to proceed or skip.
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
    private final By applyButton = By.xpath("//button[@type='submit']");
    private final By successToast = By.cssSelector(".oxd-toast--success");
    private final By dropdownOptions = By.cssSelector("[role='listbox'] [role='option']");
    private final By listBox = By.cssSelector("[role='listbox']");

    public LeaveApplyPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Ready state: form OR no-balance notice ----------

    public LeaveApplyPage waitUntilReady() {
        wait.withMessage(() -> "Apply Leave not ready. URL=" + driver.getCurrentUrl())
                .until(d -> d.getCurrentUrl().contains("/leave/applyLeave")
                        && (!d.findElements(leaveTypeSelect).isEmpty() || hasNoLeaveBalance()));
        waitForLoaderToDisappear();
        return this;
    }

    /** True when the employee has no entitlement and the form is not rendered. */
    public boolean hasNoLeaveBalance() {
        Object body = ((JavascriptExecutor) driver).executeScript("return document.body.innerText;");
        return body != null && body.toString().contains("No Leave Types with Leave Balance");
    }

    /** True only when the actual apply form is present. */
    public boolean isApplyFormAvailable() {
        return !hasNoLeaveBalance() && !driver.findElements(leaveTypeSelect).isEmpty();
    }

    // ---------- Leave type ----------

    public LeaveApplyPage selectLeaveType(String leaveType) {
        selectOxdDropdownValue(leaveTypeSelect, leaveType);
        return this;
    }

    public String selectFirstAvailableLeaveType() {
        click(leaveTypeSelect);
        wait.withMessage(() -> "Leave Type dropdown shows no options. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(dropdownOptions));

        List<String> labels = new ArrayList<>();
        for (WebElement option : driver.findElements(dropdownOptions)) {
            labels.add(option.getText().trim());
        }
        click(leaveTypeSelect);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(listBox));

        String chosen = labels.stream()
                .filter(s -> !s.isEmpty() && !s.startsWith("--") && !s.equalsIgnoreCase("No Records Found"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No leave types available. Options: " + labels));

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
        String iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String alt = date.format(DateTimeFormatter.ofPattern("yyyy-dd-MM"));
        type(inputLocator, iso);
        waitForVisible(inputLocator).sendKeys(Keys.ENTER);
        wait.withMessage(() -> "Date input did not commit " + iso + ". URL=" + driver.getCurrentUrl())
                .until(d -> {
                    String v = d.findElement(inputLocator).getAttribute("value");
                    return iso.equals(v) || alt.equals(v);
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