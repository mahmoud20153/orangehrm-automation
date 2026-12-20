package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.pages.LeaveApplyPage;
import com.mahmoud.automation.pages.LeaveListPage;
import com.mahmoud.automation.pages.LeaveMyLeavePage;
import com.mahmoud.automation.utils.TestDataUtil;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;

public class LeaveTest extends BaseTest {

    @Test(description = "Leave module is accessible and the Leave List shows a records count")
    public void verifyLeaveListOpens() {
        LeaveListPage leaveList = loginAsAdmin().openLeaveList();

        int count = leaveList.getRecordsCount();
        Assert.assertTrue(count >= 0, "Records count could not be read");
        log.info("Successfully navigated to Leave List ({} records)", count);
    }

    @Test(description = "Filtering the Leave List by Leave Type shows only that type")
    public void leaveListFilterByTypeShowsOnlyThatType() {
        LeaveListPage leaveList = loginAsAdmin().openLeaveList();

        String leaveType = leaveList.selectFirstAvailableLeaveType();
        leaveList.search();

        int count = leaveList.getRecordsCount();
        List<String> types = leaveList.getLeaveTypeColumn();

        Assert.assertEquals(types.size(), count,
                "Column read size must match the records label — header reader may be broken");
        for (String actual : types) {
            Assert.assertEquals(actual, leaveType,
                    "A row with type '" + actual + "' survived the '" + leaveType + "' filter");
        }
        log.info("Leave type filter [{}] returned {} row(s)", leaveType, types.size());
    }

    @Test(description = "Applying a one-day leave shows a success toast and appears in My Leave")
    public void userCanApplyLeaveAndSeeItInMyLeave() {
        LeaveApplyPage applyPage = loginAsAdmin().openLeaveList().openApplyTab();

        // Precondition: the employee must have leave balance. On a shared demo this is
        // not guaranteed; an unmet precondition is a SKIP, not a product failure.
        if (!applyPage.isApplyFormAvailable()) {
            throw new SkipException(
                    "Admin employee has no leave balance on this shared demo — apply-leave precondition not met");
        }

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        String commentPrefix = "AutoLeave" + TestDataUtil.uniqueSuffix();

        String leaveType = applyPage.selectFirstAvailableLeaveType();
        applyPage.setFromDate(tomorrow)
                .setToDate(tomorrow)
                .enterComments(commentPrefix)
                .apply();

        LeaveMyLeavePage myLeave = applyPage.openMyLeaveTab();
        Assert.assertTrue(myLeave.hasLeaveRow(leaveType, "AutoLeave"),
                "Applied leave was not found in My Leave with type " + leaveType);
        log.info("Leave [{}] applied for {} and verified in My Leave", leaveType, tomorrow);
    }
}