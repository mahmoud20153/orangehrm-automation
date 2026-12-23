
package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.pages.DashboardPage;
import com.mahmoud.automation.pages.LeaveApplyPage;
import com.mahmoud.automation.pages.LeaveListPage;
import com.mahmoud.automation.pages.LeaveMyLeavePage;
import com.mahmoud.automation.utils.TestDataUtil;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public class LeaveTest extends BaseTest {

    @Test(description = "Leave module is accessible and the Leave List shows a records count")
    public void verifyLeaveListOpens() {

        LeaveListPage leaveList = loginAsAdmin().openLeaveList();

        int count = leaveList.getRecordsCount();

        Assert.assertTrue(
                count >= 0,
                "Records count could not be read"
        );

        log.info(
                "Successfully navigated to Leave List ({} records)",
                count
        );
    }

    @Test(description = "Apply leave, verify it in My Leave, and cancel the request")
    public void userCanApplyLeaveAndSeeItInMyLeave() {

        LocalDate leaveDate = nextWorkingDay(
                LocalDate.now().plusDays(1)
        );

        DashboardPage dashboard = loginAsAdmin();

        LeaveApplyPage applyPage = dashboard
                .openLeaveList()
                .openApplyTab();

        String grantedType = null;

        // Create an entitlement only when no leave balance is available.
        if (!applyPage.isApplyFormAvailable()) {

            Assert.assertTrue(
                    applyPage.hasNoLeaveBalance(),
                    "Apply page shows neither the form nor the no-balance notice"
            );

            String employeeName = dashboard
                    .openMyInfo()
                    .getLoggedInEmployeeName();

            grantedType = dashboard
                    .openLeaveList()
                    .openAddEntitlements()
                    .grantEntitlement(employeeName, leaveDate, "5");

            log.info(
                    "Seeded {} day(s) of '{}' for {}",
                    5,
                    grantedType,
                    employeeName
            );

            applyPage = dashboard
                    .openLeaveList()
                    .openApplyTab();

            if (!applyPage.isApplyFormAvailable()) {
                throw new AssertionError(
                        "Entitlement was granted but the Apply Leave form is still unavailable"
                );
            }
        }

        // Select a Leave Type that has an actual positive balance.
        String leaveType;

        if (grantedType != null && !grantedType.isBlank()) {

            applyPage.selectLeaveType(grantedType);
            leaveType = grantedType;

        } else {

            leaveType = applyPage.selectFirstAvailableLeaveType();
        }

        double availableBalance = applyPage.getLeaveBalanceDays();

        Assert.assertTrue(
                availableBalance > 0,
                "Selected Leave Type has no available balance. "
                        + "Leave Type: " + leaveType
                        + ", Balance: " + applyPage.getLeaveBalance()
        );

        log.info(
                "Selected Leave Type [{}] with balance [{}]",
                leaveType,
                applyPage.getLeaveBalance()
        );

        // Generate a unique comment.
        String commentPrefix =
                "AutoLeave" + TestDataUtil.uniqueSuffix();

        // Fill the form and submit.
        applyPage
                .setFromDate(leaveDate)
                .setToDate(leaveDate)
                .enterComments(commentPrefix)
                .apply();

        // Verify the request in My Leave.
        LeaveMyLeavePage myLeave = applyPage.openMyLeaveTab();

        Assert.assertTrue(
                myLeave.hasLeaveRow(leaveType, commentPrefix),
                "Applied leave was not found in My Leave. "
                        + "Leave Type: " + leaveType
                        + ", Comment: " + commentPrefix
        );

        // Cancel only the request created by this test.
        myLeave.cancelLeaveByComment(commentPrefix);

        log.info(
                "Leave [{}] applied for {}, verified and cancelled successfully",
                leaveType,
                leaveDate
        );
    }

    @Test(description = "Leave list filter returns only records matching the selected leave type")
    public void leaveListFilterByTypeShowsOnlyThatType() {

        LeaveListPage leaveList = loginAsAdmin().openLeaveList();

        List<String> availableTypes =
                leaveList.getAvailableLeaveTypes();

        if (availableTypes.isEmpty()) {
            throw new SkipException(
                    "No leave types available in the Leave List filter"
            );
        }

        String selectedLeaveType = availableTypes.get(0);

        int rows = leaveList.filterByType(selectedLeaveType);

        List<String> displayedTypes =
                leaveList.getLeaveTypeColumn();

        log.info(
                "Leave type filter [{}] returned {} row(s)",
                selectedLeaveType,
                rows
        );

        Assert.assertEquals(
                displayedTypes.size(),
                rows,
                "Displayed rows do not match the records count"
        );

        for (String actualType : displayedTypes) {

            Assert.assertEquals(
                    actualType,
                    selectedLeaveType,
                    "Unexpected leave type found in filtered results"
            );
        }

        log.info(
                "Leave type filter verified successfully for [{}]",
                selectedLeaveType
        );
    }

    /**
     * Returns the next weekday, skipping Saturday and Sunday.
     */
    private static LocalDate nextWorkingDay(LocalDate date) {

        LocalDate day = date;

        while (day.getDayOfWeek() == DayOfWeek.SATURDAY
                || day.getDayOfWeek() == DayOfWeek.SUNDAY) {

            day = day.plusDays(1);
        }

        return day;
    }
}
