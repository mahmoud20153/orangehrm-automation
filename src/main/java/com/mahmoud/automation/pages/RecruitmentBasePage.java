package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Shared top-navigation for Recruitment (plain tabs, not dropdowns).
 */
public abstract class RecruitmentBasePage extends BasePage {

    protected RecruitmentBasePage(WebDriver driver) {
        super(driver);
    }

    protected void openTopTab(String tab) {
        By link = By.xpath("//a[normalize-space()='" + tab + "']");
        click(link);
    }

    public RecruitmentCandidatesPage openCandidates() {
        openTopTab("Candidates");
        return new RecruitmentCandidatesPage(driver).waitUntilLoaded();
    }

    public RecruitmentVacanciesPage openVacancies() {
        openTopTab("Vacancies");
        return new RecruitmentVacanciesPage(driver).waitUntilLoaded();
    }
}