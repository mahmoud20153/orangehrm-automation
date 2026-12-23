package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import java.time.Duration;

import java.util.List;

/** Page Object for Leave > My Leave. */
public class LeaveMyLeavePage extends LeaveBasePage {

    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");


    private final By successToast =
            By.cssSelector(".oxd-toast--success");

    /**
     * Cancels only the leave request created by this test,
     * identified by its unique comment.
     */
    public LeaveMyLeavePage cancelLeaveByComment(String comment) {

        // Find the exact row using the unique test comment.
        wait.withMessage(() ->
                        "Leave request not found for comment: " + comment)
                .until(d -> findRowByComment(comment) != null);

        WebElement row = findRowByComment(comment);

        // Make sure this row has a Cancel action.
        By cancelButton = By.xpath(".//button[normalize-space()='Cancel']");

        WebElement cancel = row.findElement(cancelButton);

        wait.until(ExpectedConditions.elementToBeClickable(cancel))
                .click();

        // Verify that OrangeHRM reports a successful update.
        wait.withMessage(() -> "Cancel success toast did not appear")
                .until(ExpectedConditions.visibilityOfElementLocated(successToast));

        // Verify that the same request now has Cancelled status.
        wait.withMessage(() ->
                        "Leave request was not updated to Cancelled. Comment: " + comment)
                .until(d -> {
                    WebElement updatedRow = findRowByComment(comment);

                    return updatedRow != null
                            && updatedRow.getText().contains("Cancelled");
                });

        return this;
    }

    private WebElement findRowByComment(String comment) {
        return driver.findElements(resultRows)
                .stream()
                .filter(row -> row.getText().contains(comment))
                .findFirst()
                .orElse(null);
    }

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