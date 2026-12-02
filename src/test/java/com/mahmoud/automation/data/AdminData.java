package com.mahmoud.automation.data;

import org.testng.annotations.DataProvider;

public class AdminData {

    @DataProvider(name = "userRoles")
    public Object[][] userRoles() {
        return new Object[][]{
                {"Admin"},
                {"ESS"}
        };
    }
}