package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Page Object for Leave > My Leave. */
public class LeaveMyLeavePage extends LeaveBasePage {

    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");

    public LeaveMyLeavePage(WebDriver driver) {
        super(driver);
    }

    public LeaveMyLeavePage waitUntilLoaded() {
        wait.withMessage(() -> "My Leave not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/leave/viewMyLeave"),
                        ExpectedConditions.visibilityOfElementLocated(resultRows)));
        waitForLoaderToDisappear();
        return this;
    }

    /** True if any row matches BOTH the leave type and the comment prefix we applied. */
    public boolean hasLeaveRow(String leaveType, String commentPrefix) {
        wait.withMessage(() -> "My Leave shows no rows. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(resultRows).isEmpty());

        List<String> types = readColumnByHeader("Leave Type");
        List<String> comments = readColumnByHeader("Comments");

        for (int i = 0; i < types.size(); i++) {
            boolean typeMatches = types.get(i).equals(leaveType);
            boolean commentMatches = i < comments.size() && comments.get(i).contains(commentPrefix);
            if (typeMatches && commentMatches) {
                return true;
            }
        }
        return false;
    }
}