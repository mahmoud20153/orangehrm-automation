package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/** Page Object for Recruitment > Candidates. */
public class RecruitmentCandidatesPage extends RecruitmentBasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By candidateNameSearch = By.xpath(
            "//label[contains(normalize-space(),'Candidate Name')]"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resultRows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By confirmDeleteButton = By.xpath("//button[normalize-space()='Yes, Delete']");
    private final By anyAutocompleteOption = By.cssSelector(".oxd-autocomplete-option, [role='option']");

    public RecruitmentCandidatesPage(WebDriver driver) {
        super(driver);
    }

    // ---------- State ----------

    public RecruitmentCandidatesPage waitUntilLoaded() {
        wait.withMessage(() -> "Candidates list not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/recruitment/viewCandidates"),
                        ExpectedConditions.visibilityOfElementLocated(addButton)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isCandidatesListDisplayed() {
        return isDisplayed(addButton);
    }

    public int getRecordsCount() {
        return readRecordsCount();
    }

    public int getRowCount() {
        waitForLoaderToDisappear();
        return driver.findElements(resultRows).size();
    }

    public List<String> getCandidateNames() {
        waitForLoaderToDisappear();
        return readColumnByHeader("Candidate Name");
    }

    // ---------- Row locators (scoped by unique name, never "first row") ----------

    private By rowLocator(String nameKey) {
        return By.xpath("//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][contains(normalize-space(),'" + nameKey + "')]]");
    }

    private By deleteButtonInRow(String nameKey) {
        return By.xpath("//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][contains(normalize-space(),'" + nameKey + "')]]"
                + "//button[.//i[contains(@class,'bi-trash')]]");
    }

    // ---------- Verification against the table (the data contract) ----------

    public RecruitmentCandidatesPage waitForCandidateRow(String nameKey) {
        wait.withMessage(() -> "Candidate row '" + nameKey + "' never appeared. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(rowLocator(nameKey)).isEmpty());
        return this;
    }

    public boolean isCandidateRowPresent(String nameKey) {
        return !driver.findElements(rowLocator(nameKey)).isEmpty();
    }

    public RecruitmentCandidatesPage waitForResults(int expected) {
        waitForLoaderToDisappear();
        wait.withMessage(() -> "Expected " + expected + " candidate row(s). URL=" + driver.getCurrentUrl())
                .until(d -> d.findElements(resultRows).size() == expected);
        return this;
    }

    public boolean hasResults(int expected) {
        try {
            waitForResults(expected);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------- Actions ----------

    public RecruitmentAddCandidatePage clickAdd() {
        click(addButton);
        return new RecruitmentAddCandidatePage(driver).waitUntilReady();
    }

    /** Autocomplete filter; reports the ACTUAL dropdown contents when nothing matches. */
    public RecruitmentCandidatesPage searchByName(String name) {
        type(candidateNameSearch, name);
        wait.withMessage(() -> "No autocomplete options rendered for '" + name + "'. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(anyAutocompleteOption).isEmpty());

        By target = By.xpath("//div[contains(@class,'oxd-autocomplete-option')][contains(normalize-space(),'" + name + "')]"
                + " | //*[@role='option'][contains(normalize-space(),'" + name + "')]");

        if (driver.findElements(target).isEmpty()) {
            List<String> labels = new ArrayList<>();
            for (WebElement e : driver.findElements(anyAutocompleteOption)) {
                labels.add(e.getText().trim());
            }
            throw new IllegalStateException(
                    "Autocomplete for '" + name + "' offered no match. Options were: " + labels);
        }
        click(target);
        clickSearchAndSettle(searchButton);
        return this;
    }

    public RecruitmentCandidatesPage deleteCandidateByName(String nameKey) {
        wait.withMessage(() -> "Delete button for candidate '" + nameKey + "' not visible. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(deleteButtonInRow(nameKey)));
        click(deleteButtonInRow(nameKey));
        click(confirmDeleteButton);
        wait.withMessage(() -> "Row for candidate '" + nameKey + "' still present after delete. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.invisibilityOfElementLocated(rowLocator(nameKey)));
        return this;
    }
}