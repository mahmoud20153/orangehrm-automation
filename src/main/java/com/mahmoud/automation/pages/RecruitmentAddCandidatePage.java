package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/** Page Object for Recruitment > Candidates > Add. */
public class RecruitmentAddCandidatePage extends RecruitmentBasePage {

    /** Name row uses placeholders (same widget as PIM Add Employee), not labels. */
    private final By firstNameInput = By.cssSelector("input[placeholder='First Name']");
    private final By lastNameInput = By.cssSelector("input[placeholder='Last Name']");
    private final By emailInput = By.xpath(
            "//label[normalize-space()='Email']/ancestor::div[contains(@class,'oxd-input-group')]//input"
                    + " | //input[@placeholder='Email']");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By successToast = By.cssSelector(".oxd-toast--success");
    private final By validationMessages = By.cssSelector(".oxd-input-field-error-message");

    public RecruitmentAddCandidatePage(WebDriver driver) {
        super(driver);
    }

    public RecruitmentAddCandidatePage waitUntilReady() {
        wait.withMessage(() -> "Add Candidate form not ready. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/recruitment/addCandidate"),
                        ExpectedConditions.visibilityOfElementLocated(saveButton)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isAddCandidatePageDisplayed() {
        return isDisplayed(saveButton);
    }

    public RecruitmentAddCandidatePage enterFirstName(String value) {
        type(firstNameInput, value);
        return this;
    }

    public RecruitmentAddCandidatePage enterLastName(String value) {
        type(lastNameInput, value);
        return this;
    }

    public RecruitmentAddCandidatePage enterEmail(String value) {
        type(emailInput, value);
        return this;
    }

    /** Stays on the form — used by the validation test. */
    public RecruitmentAddCandidatePage clickSave() {
        click(saveButton);
        return this;
    }

    /** Asserts the save contract (toast), then navigates explicitly — never assumes a redirect. */
    public RecruitmentCandidatesPage save() {
        click(saveButton);
        wait.withMessage(() -> "Success toast not shown after saving candidate. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(successToast));
        return openCandidates();
    }

    public List<String> getValidationMessages() {
        waitForLoaderToDisappear();
        List<String> messages = new ArrayList<>();
        for (WebElement element : driver.findElements(validationMessages)) {
            String text = element.getText().trim();
            if (!text.isEmpty()) {
                messages.add(text);
            }
        }
        return messages;
    }
}