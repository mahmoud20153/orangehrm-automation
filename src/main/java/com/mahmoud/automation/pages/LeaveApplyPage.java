package com.mahmoud.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeaveApplyPage extends LeaveBasePage {

    // OrangeHRM expects yyyy-dd-MM (example: 2026-24-12).
    private static final DateTimeFormatter APP_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-dd-MM");

    private final By leaveTypeSelect = By.xpath(
            "//label[normalize-space()='Leave Type']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]"
    );

    private final By leaveBalance = By.xpath(
            "//label[normalize-space()='Leave Balance']/ancestor::div[contains(@class,'oxd-input-group')]//p"
    );

    private final By fromDateInput = By.xpath(
            "//label[normalize-space()='From Date']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By toDateInput = By.xpath(
            "//label[normalize-space()='To Date']/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By commentsArea = By.xpath(
            "//label[normalize-space()='Comments']/ancestor::div[contains(@class,'oxd-input-group')]//textarea"
    );

    private final By applyButton = By.xpath("//button[@type='submit']");

    private final By successToast = By.cssSelector(".oxd-toast");

    private final By validationMessages = By.cssSelector(
            ".oxd-input-field-error-message"
    );

    private final By dropdownOptions = By.cssSelector(
            "[role='listbox'] [role='option']"
    );

    private final By listBox = By.cssSelector("[role='listbox']");

    private final By dialog = By.cssSelector(
            ".oxd-dialog-sheet, .oxd-dialog, [role='dialog']"
    );

    private final By confirmButton = By.xpath(
            "//button[normalize-space()='Confirm']"
    );

    public LeaveApplyPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Ready state ----------

    public LeaveApplyPage waitUntilReady() {

        wait.withMessage(
                () -> "Apply Leave page not ready. URL=" + driver.getCurrentUrl()
        ).until(d ->
                d.getCurrentUrl().contains("/leave/applyLeave")
                        && (
                        !d.findElements(leaveTypeSelect).isEmpty()
                                || hasNoLeaveBalance()
                )
        );

        waitForLoaderToDisappear();

        return this;
    }

    public boolean hasNoLeaveBalance() {

        Object body = ((JavascriptExecutor) driver)
                .executeScript("return document.body.innerText;");

        return body != null
                && body.toString().contains("No Leave Types with Leave Balance");
    }

    public boolean isApplyFormAvailable() {

        return !hasNoLeaveBalance()
                && !driver.findElements(leaveTypeSelect).isEmpty();
    }

    // ---------- Leave type and balance ----------

    public LeaveApplyPage selectLeaveType(String leaveType) {

        String previousBalance = getLeaveBalance();

        selectOxdDropdownValue(leaveTypeSelect, leaveType);

        wait.withMessage(
                () -> "Leave Balance was not updated after selecting "
                        + leaveType
                        + ". Previous balance: " + previousBalance
                        + ", Current balance: " + safeLeaveBalance()
        ).until(d -> {

            List<WebElement> balances = d.findElements(leaveBalance);

            if (balances.isEmpty()) {
                return false;
            }

            String currentBalance = balances.get(0).getText().trim();

            return !currentBalance.equals(previousBalance);
        });

        return this;
    }

    public String getLeaveBalance() {

        return waitForVisible(leaveBalance).getText().trim();
    }

    public double getLeaveBalanceDays() {

        String balanceText = getLeaveBalance();

        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)?)")
                .matcher(balanceText);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Could not read Leave Balance. Actual text: " + balanceText
            );
        }

        return Double.parseDouble(matcher.group(1));
    }

    public String selectFirstAvailableLeaveType() {

        click(leaveTypeSelect);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(dropdownOptions)
        );

        List<String> labels = new ArrayList<>();

        for (WebElement option : driver.findElements(dropdownOptions)) {

            String label = option.getText().trim();

            if (isRealOption(label)) {
                labels.add(label);
            }
        }

        closeDropdownIfOpen();

        if (labels.isEmpty()) {
            throw new IllegalStateException(
                    "No leave types available. Options: " + labels
            );
        }

        for (String leaveType : labels) {

            selectLeaveType(leaveType);

            double balance = getLeaveBalanceDays();

            if (balance > 0) {
                return leaveType;
            }
        }

        throw new IllegalStateException(
                "No Leave Type has a positive balance. Available types: "
                        + labels
                        + ". Last balance: "
                        + getLeaveBalance()
        );
    }

    private boolean isRealOption(String label) {

        return label != null
                && !label.isBlank()
                && !label.startsWith("--")
                && !label.equalsIgnoreCase("No Records Found")
                && !label.equalsIgnoreCase("No leave types defined");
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

    // ---------- Dates ----------

    public LeaveApplyPage setFromDate(LocalDate date) {

        return setDate(fromDateInput, date);
    }

    public LeaveApplyPage setToDate(LocalDate date) {

        return setDate(toDateInput, date);
    }

    private LeaveApplyPage setDate(By locator, LocalDate date) {

        String dateStr = date.format(APP_DATE_FORMAT);

        WebElement field = waitForVisible(locator);

        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        field.sendKeys(Keys.DELETE);
        field.sendKeys(dateStr);
        field.sendKeys(Keys.TAB);

        wait.withMessage(
                () -> "Date input did not commit " + dateStr
                        + ". Actual value: "
                        + driver.findElement(locator).getAttribute("value")
        ).until(d -> {

            String actualValue = d.findElement(locator).getAttribute("value");

            return dateStr.equals(actualValue);
        });

        return this;
    }

    // ---------- Comments ----------

    public LeaveApplyPage enterComments(String comments) {

        type(commentsArea, comments);

        return this;
    }

    // ---------- Submit ----------

    public LeaveApplyPage apply() {

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(applyButton)
        );

        button.click();

        boolean dialogAppeared = false;
        boolean successAppeared = false;

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d ->
                            (!d.findElements(dialog).isEmpty()
                                    && d.findElement(dialog).isDisplayed())
                                    ||
                                    (!d.findElements(successToast).isEmpty()
                                            && d.findElement(successToast).isDisplayed())
                    );

            dialogAppeared = !driver.findElements(dialog).isEmpty()
                    && driver.findElement(dialog).isDisplayed();

            successAppeared = !driver.findElements(successToast).isEmpty()
                    && driver.findElement(successToast).isDisplayed();

        } catch (TimeoutException ignored) {
            // No dialog or success toast detected.
        }

        if (dialogAppeared) {

            WebElement confirm = new WebDriverWait(
                    driver, Duration.ofSeconds(5)
            ).until(
                    ExpectedConditions.elementToBeClickable(confirmButton)
            );

            confirm.click();
        }

        if (!successAppeared) {
            try {
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(
                                ExpectedConditions.or(
                                        ExpectedConditions.visibilityOfElementLocated(successToast),
                                        ExpectedConditions.urlContains("/leave/viewLeaveList")
                                )
                        );
            } catch (TimeoutException e) {
                throw new AssertionError(
                        "Leave application success was not detected. "
                                + describeFormState(), e
                );
            }
        }

        if (!driver.findElements(validationMessages).isEmpty()) {
            throw new AssertionError(
                    "Leave application was rejected by validation. "
                            + describeFormState()
            );
        }

        return this;
    }

    // ---------- Diagnostics ----------

    private String describeFormState() {

        return "URL=" + driver.getCurrentUrl()
                + " | validation=" + textsOf(validationMessages)
                + " | toasts=" + textsOf(By.cssSelector(".oxd-toast"))
                + " | dialog=" + textsOf(dialog)
                + " | dialogButtons=" + textsOf(
                By.cssSelector(
                        ".oxd-dialog-sheet button, .oxd-dialog button, [role='dialog'] button"
                )
        )
                + " | leaveType='" + selectedText(leaveTypeSelect) + "'"
                + " | leaveBalance='" + safeLeaveBalance() + "'"
                + " | fromDate='" + getInputValue(fromDateInput) + "'"
                + " | toDate='" + getInputValue(toDateInput) + "'";
    }

    private String safeLeaveBalance() {

        try {
            return getLeaveBalance();
        } catch (Exception e) {
            return "<unavailable>";
        }
    }

    private String getInputValue(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        return elements.isEmpty()
                ? "<missing>"
                : elements.get(0).getAttribute("value");
    }

    private List<String> textsOf(By locator) {

        List<String> texts = new ArrayList<>();

        for (WebElement element : driver.findElements(locator)) {

            String text = element.getText().trim();

            if (!text.isEmpty()) {
                texts.add(text);
            }
        }

        return texts;
    }

    private String selectedText(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        return elements.isEmpty()
                ? "<missing>"
                : elements.get(0).getText().trim();
    }
}