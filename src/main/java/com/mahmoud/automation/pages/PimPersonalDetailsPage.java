package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the employee's Personal Details screen.
 * Landing page after a successful employee creation, and the edit form.
 */
public class PimPersonalDetailsPage extends BasePage {

    // IMPORTANT: keep the locator you already have if your add-employee test passes with it.
    private final By employeeNameHeader = By.cssSelector(".orangehrm-edit-employee-name h6");

    private final By lastNameInput = By.name("lastName");
    private final By saveButton = By.xpath("(//button[normalize-space()='Save'])[1]");
    private final By toastMessage = By.cssSelector(".oxd-toast-content-text");

    public PimPersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isOnPersonalDetailsPage() {
        try {
            return wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getDisplayedEmployeeName() {
        wait.until(d -> !d.findElement(employeeNameHeader).getText().trim().isEmpty());
        return getText(employeeNameHeader);
    }

    /**
     * Ready when the loader is gone and the server has filled the last name.
     */
    public PimPersonalDetailsPage waitUntilReady() {
        waitForLoaderToDisappear();
        wait.until(d -> {
            String value = d.findElement(lastNameInput).getAttribute("value");
            return value != null && !value.isEmpty();
        });
        return this;
    }

    public PimPersonalDetailsPage changeLastName(String newLastName) {
        waitForLoaderToDisappear();
        WebElement field = waitForVisible(lastNameInput);
        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        field.sendKeys(newLastName);
        return this;
    }

    public PimPersonalDetailsPage save() {
        click(saveButton);
        return this;
    }

    public boolean isUpdateConfirmed() {
        return getText(toastMessage).contains("Success");
    }

    /**
     * Reloads the page so the next read comes from the server, not from the form.
     */
    public PimPersonalDetailsPage reload() {
        driver.navigate().refresh();
        return waitUntilReady();
    }

    public String getLastName() {
        return waitForVisible(lastNameInput).getAttribute("value");
    }
}