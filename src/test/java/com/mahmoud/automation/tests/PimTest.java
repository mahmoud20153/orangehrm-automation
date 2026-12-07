package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.data.PimData;
import com.mahmoud.automation.pages.DashboardPage;
import com.mahmoud.automation.pages.PimAddEmployeePage;
import com.mahmoud.automation.pages.PimEmployeeListPage;
import com.mahmoud.automation.pages.PimPersonalDetailsPage;
import com.mahmoud.automation.utils.TestDataUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

public class PimTest extends BaseTest {

    private final List<String> createdEmployeeIds = new ArrayList<>();

    /**
     * Employees registered here are deleted after the test, after any failure screenshot.
     */
    private void registerForCleanup(String employeeId) {
        createdEmployeeIds.add(employeeId);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUpEmployees() {
        for (String id : createdEmployeeIds) {
            try {
                new DashboardPage(driver).openPimEmployeeList()
                        .searchByEmployeeId(id)
                        .deleteEmployeeById(id);
                log.info("Cleanup done for employee {}", id);
            } catch (Exception e) {
                log.warn("Cleanup failed for employee {}: {}", id, e.getMessage());
            }
        }
        createdEmployeeIds.clear();
    }

    @Test(description = "PIM module is accessible from the Dashboard sidebar")
    public void verifyPimEmployeeListOpens() {
        DashboardPage dashboard = loginAsAdmin();
        PimEmployeeListPage pimList = dashboard.openPimEmployeeList();

        Assert.assertTrue(pimList.isEmployeeListDisplayed(),
                "PIM employee list was not displayed after navigating from Dashboard");
        log.info("Successfully navigated to PIM employee list");
    }

    @Test(dataProvider = "missingNameCases", dataProviderClass = PimData.class,
            description = "Missing mandatory names show 'Required' and keep the user on Add Employee")
    public void missingNamesShowRequiredValidation(String caseName, String firstName,
                                                   String lastName, List<String> expectedMessages) {
        PimAddEmployeePage addPage = loginAsAdmin()
                .openPimEmployeeList()
                .clickAdd();

        addPage.enterFirstName(firstName)
                .enterLastName(lastName)
                .enterEmployeeId(TestDataUtil.generateEmployeeId())
                .clickSave();

        List<String> actual = addPage.getValidationMessages();
        Assert.assertEquals(actual, expectedMessages,
                "Unexpected validation messages for case: " + caseName + " | actual = " + actual);
        Assert.assertTrue(addPage.isAddEmployeePageDisplayed(),
                "User should stay on Add Employee for case: " + caseName);
        log.info("Case [{}] rejected with {}", caseName, expectedMessages);
    }

    @Test(description = "Adding an employee with mandatory fields opens Personal Details")
    public void userCanAddNewEmployee() {
        String firstName = "AutoFirst";
        String lastName = "Auto" + TestDataUtil.uniqueSuffix();
        String employeeId = TestDataUtil.generateEmployeeId();

        DashboardPage dashboard = loginAsAdmin();

        PimPersonalDetailsPage detailPage = dashboard.openPimEmployeeList()
                .clickAdd()
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .enterEmployeeId(employeeId)
                .save();
        registerForCleanup(employeeId);

        Assert.assertTrue(detailPage.isOnPersonalDetailsPage(),
                "Personal Details page was not displayed after saving");
        Assert.assertTrue(detailPage.getDisplayedEmployeeName().contains(firstName),
                "First name not in displayed employee name");
        Assert.assertTrue(detailPage.getDisplayedEmployeeName().contains(lastName),
                "Last name not in displayed employee name");

        log.info("Employee created successfully: {} {} (ID: {})", firstName, lastName, employeeId);
    }

    @Test(description = "Adding an employee with an existing Employee Id shows an error and is not saved")
    public void duplicateEmployeeIdIsRejected() {
        String employeeId = TestDataUtil.generateEmployeeId();
        String lastName = "Dup" + TestDataUtil.uniqueSuffix();

        DashboardPage dashboard = loginAsAdmin();

        // 1. Create the first employee with a known Id
        dashboard.openPimEmployeeList()
                .clickAdd()
                .enterFirstName("First")
                .enterLastName(lastName)
                .enterEmployeeId(employeeId)
                .save();
        registerForCleanup(employeeId);

        // 2. Try to create a second employee with the same Id
        PimAddEmployeePage addPage = dashboard.openPimEmployeeList().clickAdd();
        addPage.enterFirstName("Second")
                .enterLastName(lastName)
                .enterEmployeeId(employeeId);

        Assert.assertEquals(addPage.getEmployeeIdError(), "Employee Id already exists",
                "Unexpected error message for a duplicate Employee Id");

        // 3. It must not be saved
        addPage.clickSave();
        Assert.assertTrue(addPage.isAddEmployeePageDisplayed(),
                "User should stay on Add Employee when the Employee Id is duplicated");

        log.info("Duplicate Employee Id {} correctly rejected", employeeId);
    }

    @Test(description = "An employee can be found by Employee Id and then deleted")
    public void userCanSearchAndDeleteEmployee() {
        String employeeId = TestDataUtil.generateEmployeeId();
        String lastName = "Del" + TestDataUtil.uniqueSuffix();

        DashboardPage dashboard = loginAsAdmin();

        // 1. Create an employee with a known Id (once)
        PimPersonalDetailsPage details = dashboard.openPimEmployeeList()
                .clickAdd()
                .enterFirstName("ToDelete")
                .enterLastName(lastName)
                .enterEmployeeId(employeeId)
                .save();
        registerForCleanup(employeeId);

        Assert.assertTrue(details.isOnPersonalDetailsPage(),
                "Employee creation did not navigate to Personal Details");

        // 2. Search for the employee: exactly one result
        PimEmployeeListPage list = dashboard.openPimEmployeeList();
        list.searchByEmployeeId(employeeId);
        list.waitForResults(1);

        Assert.assertEquals(list.getVisibleResultsCount(), 1,
                "Expected exactly one employee for Id " + employeeId);

        // 3. Delete the employee, then stop tracking it: nothing is left to clean up
        list.deleteEmployeeById(employeeId);
        createdEmployeeIds.remove(employeeId);

        // 4. Search again: nothing should be found
        list.searchByEmployeeId(employeeId);
        list.waitForResults(0);

        Assert.assertEquals(list.getVisibleResultsCount(), 0,
                "Employee " + employeeId + " should not be found after deletion");

        log.info("Employee {} created, found and deleted", employeeId);
    }

    @Test(description = "An employee's last name can be edited and the change is persisted")
    public void userCanEditEmployeeLastName() {
        String employeeId = TestDataUtil.generateEmployeeId();
        String suffix = TestDataUtil.uniqueSuffix();
        String originalLastName = "Edit" + suffix;
        String updatedLastName = "Edited" + suffix;

        DashboardPage dashboard = loginAsAdmin();

        // 1. Create an employee with a known Id
        dashboard.openPimEmployeeList()
                .clickAdd()
                .enterFirstName("ToEdit")
                .enterLastName(originalLastName)
                .enterEmployeeId(employeeId)
                .save();
        registerForCleanup(employeeId);

        // 2. Find it by Id and open THAT row for editing (never "first row")
        PimPersonalDetailsPage details = dashboard.openPimEmployeeList()
                .searchByEmployeeId(employeeId)
                .editEmployeeById(employeeId);

        Assert.assertEquals(details.getLastName(), originalLastName,
                "The opened employee is not the one we created");

        // 3. Change the last name and save
        details.changeLastName(updatedLastName).save();
        Assert.assertTrue(details.isUpdateConfirmed(),
                "Success message was not shown after saving the change");

        // 4. Reload: the new value must come from the server
        Assert.assertEquals(details.reload().getLastName(), updatedLastName,
                "Last name was not persisted after reload");

        log.info("Employee {} edited and verified: {} -> {}",
                employeeId, originalLastName, updatedLastName);
    }
}