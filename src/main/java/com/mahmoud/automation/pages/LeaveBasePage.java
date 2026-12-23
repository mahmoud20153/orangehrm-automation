package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Shared sub-navigation for all Leave screens (Apply / My Leave / Leave List).
 * Modeling the tab bar once keeps every Leave page consistent.
 */
public abstract class LeaveBasePage extends BasePage {

    protected final By applyTab = By.xpath("//a[normalize-space()='Apply']");
    protected final By myLeaveTab = By.xpath("//a[normalize-space()='My Leave']");
    protected final By leaveListTab = By.xpath("//a[normalize-space()='Leave List']");

    protected LeaveBasePage(WebDriver driver) {
        super(driver);
    }

    public LeaveApplyPage openApplyTab() {
        click(applyTab);
        return new LeaveApplyPage(driver).waitUntilReady();
    }

    public LeaveMyLeavePage openMyLeaveTab() {
        click(myLeaveTab);
        return new LeaveMyLeavePage(driver).waitUntilLoaded();
    }

    public LeaveListPage openLeaveListTab() {
        click(leaveListTab);
        return new LeaveListPage(driver).waitUntilLoaded();
    }

    public LeaveEntitlementsPage openAddEntitlements() {
        By trigger = By.xpath("//span[normalize-space()='Entitlements']");
        click(trigger);

        // Label varies by version: "Add Leave Entitlement" vs "Add Entitlements"
        By addLink = By.xpath("//a[contains(normalize-space(),'Add')"
                + " and contains(normalize-space(),'Entitlement')]");
        try {
            wait.withMessage(() -> "Add-entitlement menu item not visible. URL=" + driver.getCurrentUrl())
                    .until(org.openqa.selenium.support.ui.ExpectedConditions
                            .visibilityOfElementLocated(addLink));
        } catch (org.openqa.selenium.TimeoutException e) {
            java.util.List<String> links = new java.util.ArrayList<>();
            for (org.openqa.selenium.WebElement a : driver.findElements(By.xpath("//nav//a"))) {
                String text = a.getText().trim();
                if (!text.isEmpty()) {
                    links.add(text);
                }
            }
            throw new IllegalStateException(
                    "Entitlements menu opened but no 'Add … Entitlement' item found. "
                            + "Visible nav links: " + links, e);
        }
        click(addLink);
        return new LeaveEntitlementsPage(driver).waitUntilLoaded();
    }

}