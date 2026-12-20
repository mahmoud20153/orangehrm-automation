package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.pages.AttendanceMyRecordsPage;
import com.mahmoud.automation.pages.EmployeeTimesheetDetailPage;
import com.mahmoud.automation.pages.EmployeeTimesheetsPage;
import com.mahmoud.automation.pages.MyTimesheetsPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.SkipException;

import java.util.List;

public class TimeTest extends BaseTest {

    @Test(description = "Time module opens Employee Timesheets from the Dashboard sidebar")
    public void verifyTimeModuleOpens() {
        EmployeeTimesheetsPage timesheets = loginAsAdmin().openTime();

        Assert.assertTrue(timesheets.isSelectEmployeeDisplayed(),
                "Select Employee form was not displayed on Employee Timesheets");
        log.info("Time module opened. Pending timesheets: {}", timesheets.getRecordsCount());
    }

    @Test(description = "Viewing a timesheet without selecting an employee shows 'Required'")
    public void employeeNameIsRequiredBeforeViewingTimesheet() {
        EmployeeTimesheetsPage timesheets = loginAsAdmin().openTime();

        timesheets.clickView();

        List<String> messages = timesheets.getValidationMessages();
        Assert.assertTrue(messages.contains("Required"),
                "Expected a 'Required' validation message, actual = " + messages);
        Assert.assertTrue(timesheets.isSelectEmployeeDisplayed(),
                "User should stay on Select Employee when the employee name is empty");
        log.info("Empty employee name correctly rejected with {}", messages);
    }

    @Test(description = "Timesheets Pending Action count matches the rendered table rows")
    public void pendingTimesheetsCountMatchesTableRows() {
        EmployeeTimesheetsPage timesheets = loginAsAdmin().openTime();

        int labelCount = timesheets.getRecordsCount();
        int rowCount = timesheets.getPendingRowCount();

        Assert.assertEquals(rowCount, labelCount,
                "Records label (" + labelCount + ") does not match rendered rows (" + rowCount + ")");

        if (labelCount > 0) {
            List<String> names = timesheets.getPendingEmployeeNames();
            Assert.assertEquals(names.size(), labelCount,
                    "Column read size must match the records label — header reader may be broken");
            for (String name : names) {
                Assert.assertFalse(name.isEmpty(), "Pending timesheet row has an empty employee name");
            }
        }
        log.info("Pending timesheets verified: {} row(s) match the label", rowCount);
    }

    @Test(description = "My Timesheets opens from the Timesheets dropdown (two-step navigation)")
    public void myTimesheetsOpensFromTopNavDropdown() {
        MyTimesheetsPage myTimesheets = loginAsAdmin().openTime().openMyTimesheets();

        Assert.assertTrue(myTimesheets.isMyTimesheetDisplayed(),
                "My Timesheet content was not displayed after dropdown navigation");
        log.info("Navigated to My Timesheets via the Timesheets dropdown");
    }

    @Test(description = "Selecting an employee via autocomplete opens that employee's timesheet")
    public void viewEmployeeTimesheetUsingAutocomplete() {
        EmployeeTimesheetsPage timesheets = loginAsAdmin().openTime();

        List<String> names = timesheets.getPendingEmployeeNames();
        if (names.isEmpty()) {
            throw new SkipException(
                    "No pending timesheets on this shared demo — cannot derive an employee with a timesheet");
        }
        String employeeName = names.get(0);

        EmployeeTimesheetDetailPage detail = timesheets.viewTimesheetFor(employeeName);

        Assert.assertTrue(detail.isTimesheetFor(employeeName),
                "Opened timesheet does not belong to " + employeeName);
        Assert.assertTrue(detail.hasPeriodLabel(),
                "Timesheet Period was not displayed on the timesheet view");
        log.info("Autocomplete selected [{}] and opened their timesheet", employeeName);
    }

    @Test(description = "Attendance > My Records opens from the Attendance dropdown")
    public void attendanceMyRecordsOpensFromDropdown() {
        AttendanceMyRecordsPage attendance = loginAsAdmin().openTime().openAttendanceMyRecords();

        Assert.assertTrue(attendance.isAttendanceDisplayed(),
                "Attendance My Records content was not displayed after dropdown navigation");
        log.info("Attendance My Records opened ({} records)", attendance.getRecordsCount());
    }

}