package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class DashboardPage extends BasePage {

    // Use the CSS class instead of text - much more stable in SPAs
    private final By dashboardTitle = By.cssSelector(".oxd-topbar-header-breadcrumb-module");
    private final By userDropdown = By.cssSelector(".oxd-userdropdown-tab");
    private final By logoutLink =
            By.xpath("//a[@class='oxd-userdropdown-link' and normalize-space()='Logout']");
    private final By pimMenu = By.cssSelector("a.oxd-main-menu-item[href*='viewPimModule']");
    private final By adminMenuLink =
            By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='Admin']]");
    private final By recruitmentMenuLink = By.xpath(
            "//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='Recruitment']]");
    private final By myInfoMenuLink = By.xpath(
            "//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='My Info']]");

    public MyInfoPage openMyInfo() {
        click(myInfoMenuLink);
        return new MyInfoPage(driver).waitUntilLoaded();
    }

    public RecruitmentCandidatesPage openRecruitment() {
        click(recruitmentMenuLink);
        return new RecruitmentCandidatesPage(driver).waitUntilLoaded();
    }

    public DashboardPage(WebDriver driver) {
        super(driver);
    }
    private final By leaveMenuLink =
            By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='Leave']]");

    private final By timeMenuLink =
            By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='Time']]");

    public EmployeeTimesheetsPage openTime() {
        click(timeMenuLink);
        return new EmployeeTimesheetsPage(driver).waitUntilLoaded();
    }

    public boolean isDashboardDisplayed() {
        return isDisplayed(dashboardTitle);
    }

    public String getDashboardTitle() {
        return getText(dashboardTitle);
    }

    public DashboardPage openUserMenu() {
        By dropdown = By.cssSelector(".oxd-userdropdown");
        // Use JavaScript click to bypass any overlay or click-interception issues
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(dropdown));

        // Wait for the menu to expand
        By logoutLink = By.xpath("//a[normalize-space()='Logout']");
        wait.withMessage(() -> "User menu did not expand. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(logoutLink));
        return this;
    }

    public LoginPage logout() {
        openUserMenu();                       // reuse your fluent method
        click(logoutLink);                    // your locator
        wait.until(ExpectedConditions.urlContains("/auth/login"));  // prove navigation
        return new LoginPage(driver);         // user is now on Login page
    }

    public PimEmployeeListPage openPimEmployeeList() {
        click(pimMenu);
        wait.until(ExpectedConditions.urlContains("/pim/viewEmployeeList"));
        return new PimEmployeeListPage(driver).waitUntilLoaded();
    }

    public AdminUserManagementPage openAdminUserManagement() {
        click(adminMenuLink);
        return new AdminUserManagementPage(driver).waitUntilLoaded();
    }

    public LeaveListPage openLeaveList() {
        click(leaveMenuLink);
        return new LeaveListPage(driver).waitUntilLoaded();
    }


}

