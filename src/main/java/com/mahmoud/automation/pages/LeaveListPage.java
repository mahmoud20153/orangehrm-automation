package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class LeaveListPage extends LeaveBasePage {

    private final By searchButton =
            By.xpath("//button[normalize-space()='Search']");

    private final By leaveTypeSelect = By.xpath(
            "//label[normalize-space()='Leave Type']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]"
                    + "//div[contains(@class,'oxd-select')]"
    );

    private final By dropdownOptions =
            By.cssSelector("[role='listbox'] [role='option']");

    private final By listBox =
            By.cssSelector("[role='listbox']");

    private final By resultRows =
            By.cssSelector(".oxd-table-body .oxd-table-card");

    public LeaveListPage(WebDriver driver) {
        super(driver);
    }

    public LeaveListPage waitUntilLoaded() {

        wait.withMessage(() ->
                        "Leave List not loaded. Current URL: "
                                + driver.getCurrentUrl())
                .until(ExpectedConditions.and(
                        ExpectedConditions.urlContains("/leave/viewLeaveList"),
                        ExpectedConditions.visibilityOfElementLocated(searchButton)
                ));

        waitForLoaderToDisappear();

        return this;
    }

    /**
     * Returns the number of records displayed in the Leave List.
     */
    public int getRecordsCount() {

        return readRecordsCount();
    }

    /**
     * Opens the Leave Type dropdown and returns available options.
     */
    public List<String> getAvailableLeaveTypes() {

        List<String> types = new ArrayList<>();

        click(leaveTypeSelect);

        try {

            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(
                            ExpectedConditions.visibilityOfElementLocated(dropdownOptions)
                    );

            for (WebElement option : driver.findElements(dropdownOptions)) {

                String text = option.getText().trim();

                if (isRealOption(text)) {
                    types.add(text);
                }
            }

        } catch (TimeoutException e) {

            // No options were displayed in the dropdown.

        } finally {

            closeDropdownIfOpen();
        }

        return types;
    }

    private boolean isRealOption(String text) {

        return text != null
                && !text.isBlank()
                && !text.startsWith("--")
                && !text.equalsIgnoreCase("No Records Found")
                && !text.equalsIgnoreCase("No leave types defined");
    }

    private void closeDropdownIfOpen() {

        List<WebElement> listBoxes = driver.findElements(listBox);

        if (!listBoxes.isEmpty() && listBoxes.get(0).isDisplayed()) {

            click(leaveTypeSelect);

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(listBox)
            );
        }
    }

    /**
     * Selects the first available Leave Type.
     */
    public String selectFirstAvailableLeaveType() {

        List<String> types = getAvailableLeaveTypes();

        if (types.isEmpty()) {
            throw new IllegalStateException(
                    "No leave types available in the filter dropdown."
            );
        }

        String selectedType = types.get(0);

        selectOxdDropdownValue(leaveTypeSelect, selectedType);

        return selectedType;
    }

    /**
     * Applies the Search filter.
     */
    public LeaveListPage search() {

        clickSearchAndSettle(searchButton);

        return this;
    }

    /**
     * Returns all Leave Type values displayed in the results table.
     */
    public List<String> getLeaveTypeColumn() {

        waitForLoaderToDisappear();

        return readColumnByHeader("Leave Type");
    }

    /**
     * Filters the Leave List by the specified Leave Type.
     *
     * @return number of matching records
     */
    public int filterByType(String leaveType) {

        selectOxdDropdownValue(leaveTypeSelect, leaveType);

        clickSearchAndSettle(searchButton);

        return getRecordsCount();
    }
}