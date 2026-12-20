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
}