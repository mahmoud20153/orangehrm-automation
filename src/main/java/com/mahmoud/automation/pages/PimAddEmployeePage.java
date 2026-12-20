
package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class PimAddEmployeePage extends BasePage {

    private final By firstNameInput =
            By.cssSelector("input[placeholder='First Name']");

    private final By lastNameInput =
            By.cssSelector("input[placeholder='Last Name']");

    private final By saveButton =
            By.xpath("//button[normalize-space()='Save']");

    private final By validationMessage =
            By.cssSelector(".oxd-input-field-error-message");

    private final By employeeIdInput =
            By.xpath("//label[normalize-space()='Employee Id']/following::input[1]");

    private final By employeeIdError =
            By.xpath(
                    "//label[normalize-space()='Employee Id']" +
                            "/following::span[contains(@class,'oxd-input-field-error-message')][1]"
            );

    public PimAddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public String getEmployeeIdError() {
        return getText(employeeIdError);
    }

    public boolean isAddEmployeePageDisplayed() {
        return isDisplayed(firstNameInput) && isDisplayed(lastNameInput);
    }

    public PimAddEmployeePage enterFirstName(String name) {
        type(firstNameInput, name);
        return this;
    }

    public PimAddEmployeePage enterLastName(String name) {
        type(lastNameInput, name);
        return this;
    }

    /**
     * Raw click — stays on the same page.
     * Used by negative tests.
     */
    public PimAddEmployeePage clickSave() {
        click(saveButton);
        return this;
    }

    public PimPersonalDetailsPage save() {
        click(saveButton);

        wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails"));

        return new PimPersonalDetailsPage(driver).waitUntilReady();
    }

    public PimAddEmployeePage enterEmployeeId(String employeeId) {

        waitForLoaderToDisappear();

        WebElement field = wait.until(
                ExpectedConditions.elementToBeClickable(employeeIdInput)
        );

        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        field.sendKeys(Keys.BACK_SPACE);
        field.sendKeys(employeeId);

        return this;
    }

    public List<String> getValidationMessages() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(validationMessage)
        );

        return driver.findElements(validationMessage)
                .stream()
                .map(e -> e.getText().trim())
                .toList();
    }

    /**
     * Page is ready when the loader is gone
     * and the server-generated ID has arrived.
     */
    public PimAddEmployeePage waitUntilReady() {
        waitForLoaderToDisappear();

        wait.until(d -> {
            String value = d.findElement(employeeIdInput)
                    .getDomProperty("value");

            return value != null && !value.isEmpty();
        });

        return this;
    }
}
