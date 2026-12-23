package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.pages.DashboardPage;
import com.mahmoud.automation.pages.RecruitmentAddCandidatePage;
import com.mahmoud.automation.pages.RecruitmentCandidatesPage;
import com.mahmoud.automation.pages.RecruitmentVacanciesPage;
import com.mahmoud.automation.utils.TestDataUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class RecruitmentTest extends BaseTest {

    private final List<String> createdCandidateKeys = new ArrayList<>();

    private void registerForCleanup(String nameKey) {
        createdCandidateKeys.add(nameKey);
    }

    /** Deletes only what this test created; reports deleted / not-present / failed honestly. */
    @AfterMethod(alwaysRun = true)
    public void cleanUpCandidates() {
        for (String key : createdCandidateKeys) {
            try {
                RecruitmentCandidatesPage candidates = new DashboardPage(driver).openRecruitment();
                if (candidates.isCandidateRowPresent(key)) {
                    candidates.deleteCandidateByName(key);
                    log.info("Cleanup: candidate '{}' deleted", key);
                } else {
                    log.warn("Cleanup: candidate '{}' not present — nothing to delete", key);
                }
            } catch (Exception e) {
                log.warn("Cleanup failed for candidate {}: {}", key, e.getMessage());
            }
        }
        createdCandidateKeys.clear();
    }

    @Test(description = "Recruitment module opens Candidates and Vacancies from the Dashboard sidebar")
    public void verifyRecruitmentModuleOpens() {
        RecruitmentCandidatesPage candidates = loginAsAdmin().openRecruitment();
        Assert.assertTrue(candidates.isCandidatesListDisplayed(),
                "Candidates list was not displayed after navigating from Dashboard");
        int candidateCount = candidates.getRecordsCount();

        RecruitmentVacanciesPage vacancies = candidates.openVacancies();
        Assert.assertTrue(vacancies.isVacanciesListDisplayed(),
                "Vacancies list was not displayed from the top navigation");

        log.info("Recruitment module opened (candidates: {}, vacancies: {})",
                candidateCount, vacancies.getRecordsCount());
    }

    @Test(description = "Saving a candidate with empty mandatory fields shows Required and stays on Add")
    public void missingCandidateFieldsShowRequiredValidation() {
        RecruitmentAddCandidatePage addPage = loginAsAdmin().openRecruitment().clickAdd();

        addPage.clickSave();

        List<String> messages = addPage.getValidationMessages();
        Assert.assertTrue(messages.contains("Required"),
                "Expected 'Required' validation messages, actual = " + messages);
        Assert.assertTrue(addPage.isAddCandidatePageDisplayed(),
                "User should stay on Add Candidate when mandatory fields are empty");
        log.info("Empty candidate form correctly rejected with {}", messages);
    }

    @Test(description = "A candidate can be added, verified in the list, and deleted")
    public void addCandidateSearchAndDelete() {
        String suffix = TestDataUtil.uniqueSuffix();
        String lastName = "AutoCand" + suffix;
        String email = "auto" + suffix + "@test.com";

        RecruitmentCandidatesPage candidates = loginAsAdmin().openRecruitment();

        candidates.clickAdd()
                .enterFirstName("Auto")
                .enterLastName(lastName)
                .enterEmail(email)
                .save();
        registerForCleanup(lastName);

        // Creation verified against the table itself — no second fragile widget involved
        candidates.waitForCandidateRow(lastName);

        candidates.deleteCandidateByName(lastName);

        Assert.assertFalse(candidates.isCandidateRowPresent(lastName),
                "Candidate " + lastName + " is still in the list after deletion");
        log.info("Candidate {} created, verified and deleted", lastName);
    }
}