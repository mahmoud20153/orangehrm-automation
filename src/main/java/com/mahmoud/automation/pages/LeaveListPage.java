package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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

    /** Reads the records label via JS — works regardless of span/p/div markup. */
    private String readRecordsText() {
        String script =
                "var els = document.querySelectorAll('span, p, div');" +
                        "for (var i = 0; i < els.length; i++) {" +
                        "  var t = els[i].innerText || '';" +
                        "  if (t.indexOf('Records Found') !== -1 && t.length < 60) return t;" +
                        "}" +
                        "return '';";
        Object result = ((JavascriptExecutor) driver).executeScript(script);
        return result == null ? "" : result.toString();
    }

    /** Waits until the label actually contains a number (or 'No Records Found'). */
    public int getRecordsCount() {
        wait.withMessage(() -> "Records label never showed a count. URL=" + driver.getCurrentUrl())
                .until(d -> {
                    String text = readRecordsText();
                    return text.contains("No Records Found")
                            || !text.replaceAll("[^0-9]", "").isEmpty();
                });
        String text = readRecordsText();
        if (text.contains("No Records Found")) {
            return 0;
        }
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    public String selectFirstAvailableLeaveType() {
        click(leaveTypeSelect);

        // Wait for dropdown to fully load with actual options
        wait.withMessage(() -> "Leave type options not loaded. URL=" + driver.getCurrentUrl())
                .until(d -> {
                    List<WebElement> options = d.findElements(By.cssSelector("[role='listbox'] [role='option']"));
                    return options.stream()
                            .map(opt -> opt.getText().trim())
                            .anyMatch(text -> !text.isEmpty()
                                    && !text.equals("-- Select --")
                                    && !text.equals("No Records Found"));
                });

        List<WebElement> options = driver.findElements(By.cssSelector("[role='listbox'] [role='option']"));
        String selected = options.stream()
                .map(opt -> opt.getText().trim())
                .filter(text -> !text.isEmpty() && !text.equals("-- Select --") && !text.equals("No Records Found"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No valid leave types found in dropdown"));

        click(By.xpath("//div[@role='option'][normalize-space()='" + selected + "']"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[role='listbox']")));

        return selected;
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