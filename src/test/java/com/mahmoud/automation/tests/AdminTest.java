
package com.mahmoud.automation.tests;

import com.mahmoud.automation.base.BaseTest;
import com.mahmoud.automation.data.AdminData;
import com.mahmoud.automation.pages.AdminUserManagementPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class AdminTest extends BaseTest {

    @Test(description = "Admin module is accessible from the Dashboard sidebar")
    public void verifyAdminUserManagementOpens() {

        AdminUserManagementPage admin =
                loginAsAdmin().openAdminUserManagement();

        Assert.assertTrue(
                admin.getRecordsCount() >= 1,
                "System Users page loaded without any records"
        );

        log.info("Successfully navigated to Admin > User Management");
    }

    @Test(
            dataProvider = "userRoles",
            dataProviderClass = AdminData.class,
            description = "Filtering by User Role shows only users with that role"
    )
    public void filterByUserRoleShowsOnlyThatRole(String role) {

        AdminUserManagementPage admin =
                loginAsAdmin().openAdminUserManagement();

        admin.filterByUserRole(role);

        admin.waitForRoleFilter(role);

        List<String> roles = admin.getUserRoleColumn();

        Assert.assertFalse(
                roles.isEmpty(),
                "No users returned for role: " + role
        );

        for (String actual : roles) {
            Assert.assertEquals(
                    actual.trim(),
                    role,
                    "Expected role: " + role + ", but found: " + actual
            );
        }
    }

    @Test(description = "Searching by username returns only matching users")
    public void searchByUsernameReturnsMatchingUsers() {

        AdminUserManagementPage admin =
                loginAsAdmin().openAdminUserManagement();

        admin.searchByUsername("Admin");
        admin.waitForAnyResult();

        List<String> usernames = admin.getUsernameColumn();

        Assert.assertFalse(
                usernames.isEmpty(),
                "No users returned for username search 'Admin'"
        );

        for (String username : usernames) {

            Assert.assertTrue(
                    username.contains("Admin"),
                    "Username '" + username +
                            "' does not match the search term"
            );
        }

        log.info(
                "Username search returned {} matching row(s)",
                usernames.size()
        );
    }

    @Test(description = "Reset restores the unfiltered user list")
    public void resetRestoresFullList() {

        AdminUserManagementPage admin =
                loginAsAdmin().openAdminUserManagement();

        int baseline = admin.getRecordsCount();

        admin.filterByUserRole("Admin");
        admin.resetFilters();

        admin.waitForRecordsCount(baseline);

        Assert.assertEquals(
                admin.getRecordsCount(),
                baseline,
                "Reset did not restore the original record count"
        );

        log.info(
                "Reset restored the full list: {} record(s)",
                baseline
        );
    }
}
