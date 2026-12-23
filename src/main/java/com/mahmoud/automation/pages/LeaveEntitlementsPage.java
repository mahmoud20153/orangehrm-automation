package com.mahmoud.automation.pages;

import com.mahmoud.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeaveEntitlementsPage extends LeaveBasePage {

    // Supports OrangeHRM's yyyy-dd-MM format and dd-MM-yyyy.
    private static final Pattern PERIOD = Pattern.compile(
            "(\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})"
    );

    private static final DateTimeFormatter PERIOD_YEAR_DAY_MONTH =
            DateTimeFormatter.ofPattern("uuuu-dd-MM");

    private static final DateTimeFormatter PERIOD_DAY_MONTH_YEAR =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private static final Duration SAVE_TIMEOUT = Duration.ofSeconds(30);

    private enum Outcome {
        SAVED, CONFIRM_DIALOG, REJECTED
    }

    private final Set<String> toastsSeen = new LinkedHashSet<>();

    private final By employeeNameInput = By.xpath(
            "//label[contains(normalize-space(),'Employee Name')]"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By leaveTypeSelect = By.xpath(
            "//label[normalize-space()='Leave Type']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]"
    );

    private final By leavePeriodSelect = By.xpath(
            "//label[normalize-space()='Leave Period']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select')]"
    );

    private final By entitlementInput = By.xpath(
            "//label[normalize-space()='Entitlement']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//input"
    );

    private final By saveButton =
            By.xpath("//button[normalize-space()='Save']");

    private final By successToast =
            By.cssSelector(".oxd-toast--success");

    private final By errorToast =
            By.cssSelector(".oxd-toast--error");

    private final By anyToast =
            By.cssSelector(".oxd-toast");

    private final By confirmButton = By.xpath(
            "//*[contains(@class,'oxd-dialog')]//button[normalize-space()='Confirm']"
    );

    private final By validationMessages =
            By.cssSelector(".oxd-input-field-error-message");

    private final By dropdownOptions =
            By.cssSelector("[role='listbox'] [role='option']");

    private final By listBox =
            By.cssSelector("[role='listbox']");

    public LeaveEntitlementsPage(WebDriver driver) {
        super(driver);
    }

    public LeaveEntitlementsPage waitUntilLoaded() {

        awaitWithMessage(
                () -> "Add Leave Entitlement not loaded. URL=" + driver.getCurrentUrl(),
                d -> d.getCurrentUrl().contains("/leave/")
                        && isShown(d, entitlementInput)
                        && isShown(d, saveButton)
        );

        waitForLoaderToDisappear();

        return this;
    }

    public String grantEntitlement(
            String employeeName,
            LocalDate forDate,
            String days
    ) {

        String sanitizedName = employeeName
                .replaceAll("[^a-zA-Z0-9\\s\\-\\.]", "")
                .trim();

        if (sanitizedName.isEmpty()) {
            throw new IllegalStateException(
                    "Employee name contains no usable characters: " + employeeName
            );
        }

        String firstNameHint = sanitizedName.split("\\s+")[0];

        selectAutocompleteOption(
                employeeNameInput,
                firstNameHint,
                sanitizedName
        );

        String leaveType = firstRealOption(leaveTypeSelect);

        selectOxdDropdownValue(leaveTypeSelect, leaveType);

        String period = periodCovering(forDate);

        selectOxdDropdownValue(leavePeriodSelect, period);

        type(entitlementInput, days);

        saveAndConfirm();

        return leaveType;
    }

    private void saveAndConfirm() {

        click(saveButton);

        Outcome outcome = awaitOutcome(Duration.ofSeconds(15), "Save");

        if (outcome == Outcome.CONFIRM_DIALOG) {
            confirmUpdate();
            outcome = awaitOutcome(SAVE_TIMEOUT, "Confirm");
        }

        if (outcome != Outcome.SAVED) {
            throw new AssertionError(
                    "Entitlement was not saved (" + outcome + "). "
                            + describeFormState()
            );
        }
    }

    private Outcome awaitOutcome(Duration timeout, String stage) {

        return new WebDriverWait(driver, timeout)
                .withMessage(() ->
                        "Nothing conclusive happened after " + stage + ". "
                                + describeFormState())
                .until(d -> {

                    recordToasts(d);

                    if (isSaved(d)) {
                        return Outcome.SAVED;
                    }

                    if (anyShown(d, confirmButton)) {
                        return Outcome.CONFIRM_DIALOG;
                    }

                    if (anyShown(d, validationMessages)
                            || anyShown(d, errorToast)) {
                        return Outcome.REJECTED;
                    }

                    return null;
                });
    }

    private void confirmUpdate() {

        for (int attempt = 1; attempt <= 3; attempt++) {

            if (attempt > 1
                    && (isSaved(driver) || !anyShown(driver, confirmButton))) {
                return;
            }

            WebElement confirm = awaitWithMessage(
                    () -> "Confirm button is not clickable. " + describeFormState(),
                    ExpectedConditions.elementToBeClickable(confirmButton)
            );

            if (attempt == 1) {
                try {
                    confirm.click();
                } catch (ElementClickInterceptedException
                         | StaleElementReferenceException e) {
                    jsClick(confirm);
                }
            } else {
                jsClick(confirm);
            }

            if (dialogClosedOrSaved(Duration.ofSeconds(5))) {
                return;
            }
        }

        throw new AssertionError(
                "Confirm was clicked 3 times but the update dialog stayed open. "
                        + describeFormState()
        );
    }

    private boolean dialogClosedOrSaved(Duration timeout) {

        try {
            new WebDriverWait(driver, timeout).until(d -> {
                recordToasts(d);
                return isSaved(d) || !anyShown(d, confirmButton);
            });

            return true;

        } catch (TimeoutException e) {
            return false;
        }
    }

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", element);
    }

    private boolean isSaved(WebDriver d) {
        return anyShown(d, successToast)
                || d.getCurrentUrl().contains("/leave/viewLeaveEntitlements");
    }

    private void recordToasts(WebDriver d) {

        try {
            for (WebElement toast : d.findElements(anyToast)) {

                String text = toast.getText()
                        .replaceAll("\\s+", " ")
                        .trim();

                if (!text.isEmpty()) {
                    toastsSeen.add(text);
                }
            }
        } catch (StaleElementReferenceException ignored) {
        }
    }

    private String describeFormState() {

        return "URL=" + driver.getCurrentUrl()
                + " | validation=" + textsOf(validationMessages)
                + " | toastsSeen=" + toastsSeen
                + " | dialogButtons=" + textsOf(By.cssSelector(
                ".oxd-dialog-sheet button, .oxd-dialog button, [role='dialog'] button"))
                + " | dialogText=" + textsOf(By.cssSelector(".oxd-dialog-sheet"))
                + " | employee='" + valueOf(employeeNameInput) + "'"
                + " | entitlement='" + valueOf(entitlementInput) + "'"
                + " | leaveType='" + selectedText(leaveTypeSelect) + "'"
                + " | leavePeriod='" + selectedText(leavePeriodSelect) + "'";
    }

    private List<String> textsOf(By locator) {

        List<String> texts = new ArrayList<>();

        for (WebElement element : driver.findElements(locator)) {

            String text = element.getText()
                    .replaceAll("\\s+", " ")
                    .trim();

            if (!text.isEmpty()) {
                texts.add(text);
            }
        }

        return texts;
    }

    private String valueOf(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        return elements.isEmpty()
                ? "<missing>"
                : elements.get(0).getAttribute("value");
    }

    private String selectedText(By locator) {

        List<WebElement> elements = driver.findElements(locator);

        return elements.isEmpty()
                ? "<missing>"
                : elements.get(0).getText().trim();
    }

    private String firstRealOption(By selectLocator) {

        List<String> labels = readOptionLabels(selectLocator);

        return labels.stream()
                .filter(this::isRealOption)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No selectable option available. Options: " + labels
                ));
    }

    private LocalDate parsePeriodDate(String value) {

        DateTimeFormatter formatter = value.matches("\\d{4}-\\d{2}-\\d{2}")
                ? PERIOD_YEAR_DAY_MONTH
                : PERIOD_DAY_MONTH_YEAR;

        try {
            return LocalDate.parse(value, formatter);
        } catch (RuntimeException ex) {
            throw new IllegalStateException(
                    "Could not parse leave-period date '" + value
                            + "' using format " + formatter, ex
            );
        }
    }

    private String periodCovering(LocalDate date) {

        List<String> realPeriods = readOptionLabels(leavePeriodSelect).stream()
                .filter(this::isRealOption)
                .toList();

        for (String label : realPeriods) {

            Matcher matcher = PERIOD.matcher(label);

            List<LocalDate> dates = new ArrayList<>();

            while (matcher.find()) {
                dates.add(parsePeriodDate(matcher.group(1)));
            }

            if (dates.size() >= 2) {

                LocalDate startDate = dates.get(0);
                LocalDate endDate = dates.get(1);

                if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                    return label;
                }
            }
        }

        throw new IllegalStateException(
                "No leave period covers " + date
                        + ". Available periods: " + realPeriods
        );
    }

    private boolean isRealOption(String label) {

        return label != null
                && !label.isBlank()
                && !label.startsWith("--")
                && !label.equalsIgnoreCase("No Records Found")
                && !label.equalsIgnoreCase("No leave types defined");
    }

    private List<String> readOptionLabels(By selectLocator) {

        click(selectLocator);

        awaitWithMessage(
                () -> "Dropdown shows no options. URL=" + driver.getCurrentUrl(),
                ExpectedConditions.visibilityOfElementLocated(dropdownOptions)
        );

        List<String> labels = new ArrayList<>();

        for (WebElement option : driver.findElements(dropdownOptions)) {
            labels.add(option.getText().trim());
        }

        List<WebElement> listBoxes = driver.findElements(listBox);

        if (!listBoxes.isEmpty() && listBoxes.get(0).isDisplayed()) {
            click(selectLocator);

            awaitWithMessage(
                    () -> "Dropdown list did not close. URL=" + driver.getCurrentUrl(),
                    ExpectedConditions.invisibilityOfElementLocated(listBox)
            );
        }

        return labels;
    }

    private <T> T awaitWithMessage(
            Supplier<String> message,
            Function<WebDriver, T> condition
    ) {
        return new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait"))
        ).withMessage(message).until(condition);
    }

    private static boolean isShown(WebDriver d, By locator) {

        try {
            List<WebElement> found = d.findElements(locator);

            return !found.isEmpty() && found.get(0).isDisplayed();

        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private static boolean anyShown(WebDriver d, By locator) {

        try {
            for (WebElement element : d.findElements(locator)) {
                if (element.isDisplayed()) {
                    return true;
                }
            }

        } catch (StaleElementReferenceException ignored) {
        }

        return false;
    }
}