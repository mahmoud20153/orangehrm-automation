package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for My Info — used to read the LOGGED-IN user's employee name.
 * The admin account maps to a different employee across demo resets, so this
 * must be read at runtime, never hardcoded.
 */
public class MyInfoPage extends BasePage {

    private final By employeeNameHeader = By.cssSelector(".orangehrm-edit-employee-name h6");
    private final By firstNameInput = By.cssSelector("input[placeholder='First Name']");
    private final By middleNameInput = By.cssSelector("input[placeholder='Middle Name']");
    private final By lastNameInput = By.cssSelector("input[placeholder='Last Name']");

    public MyInfoPage(WebDriver driver) {
        super(driver);
    }

    public MyInfoPage waitUntilLoaded() {
        wait.withMessage(() -> "My Info not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/pim/viewPersonalDetails"),
                        ExpectedConditions.visibilityOfElementLocated(firstNameInput)));
        waitForLoaderToDisappear();
        return this;
    }

    /** Full name as displayed in the employee header. */
    public String getLoggedInEmployeeName() {
        String header = getText(employeeNameHeader).trim();
        if (!header.isEmpty()) {
            return header;
        }
        // Fallback: compose from the form inputs
        String composed = (getFirstName() + " " + getMiddleName() + " " + getLastName())
                .replaceAll("\\s+", " ").trim();
        if (composed.isEmpty()) {
            throw new IllegalStateException(
                    "Could not determine logged-in employee name. URL=" + driver.getCurrentUrl());
        }
        return composed;
    }

    public String getFirstName() {
        return waitForVisible(firstNameInput).getAttribute("value");
    }

    public String getMiddleName() {
        return waitForVisible(middleNameInput).getAttribute("value");
    }

    public String getLastName() {
        return waitForVisible(lastNameInput).getAttribute("value");
    }
}