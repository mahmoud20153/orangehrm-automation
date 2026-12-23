package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object for Recruitment > Vacancies (read-only for now). */
public class RecruitmentVacanciesPage extends RecruitmentBasePage {

    private final By addButton = By.xpath("//button[normalize-space()='Add']");

    public RecruitmentVacanciesPage(WebDriver driver) {
        super(driver);
    }

    public RecruitmentVacanciesPage waitUntilLoaded() {
        wait.withMessage(() -> "Vacancies list not loaded. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/recruitment/viewJobVacancy"),
                        ExpectedConditions.visibilityOfElementLocated(addButton)));
        waitForLoaderToDisappear();
        return this;
    }

    public boolean isVacanciesListDisplayed() {
        return isDisplayed(addButton);
    }

    public int getRecordsCount() {
        return readRecordsCount();
    }
}