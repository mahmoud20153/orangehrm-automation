package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the employee's Personal Details screen.
 * Landing page after a successful employee creation or edit.
 */
public class PimPersonalDetailsPage extends BasePage {

    /** Employee name block — NOT the topbar breadcrumb (that shows the module name). */
    private final By employeeNameHeader = By.cssSelector(".orangehrm-edit-employee-name h6");

    private final By firstNameInput = By.cssSelector("input[placeholder='First Name']");
    private final By lastNameInput = By.cssSelector("input[placeholder='Last Name']");

    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By successToast = By.cssSelector(".oxd-toast--success");

    public PimPersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    public PimPersonalDetailsPage waitUntilReady() {
        wait.withMessage(() -> "Personal Details not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/pim/viewPersonalDetails"),
                        ExpectedConditions.visibilityOfElementLocated(employeeNameHeader)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isOnPersonalDetailsPage() {
        return driver.getCurrentUrl().contains("/pim/viewPersonalDetails");
    }

    public String getDisplayedEmployeeName() {
        return getText(employeeNameHeader);
    }

    // ---------- Form values (the real data contract) ----------

    public String getFirstName() {
        return waitForVisible(firstNameInput).getAttribute("value");
    }

    public String getLastName() {
        return waitForVisible(lastNameInput).getAttribute("value");
    }

    // ---------- Actions ----------

    public PimPersonalDetailsPage changeLastName(String lastName) {
        WebElement input = waitForVisible(lastNameInput);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = '';" +
                        "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));",
                input);
        type(lastNameInput, lastName);
        return this;
    }

    public PimPersonalDetailsPage save() {
        click(saveButton);
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isUpdateConfirmed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(successToast));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public PimPersonalDetailsPage reload() {
        driver.navigate().refresh();
        return waitUntilReady();
    }
}