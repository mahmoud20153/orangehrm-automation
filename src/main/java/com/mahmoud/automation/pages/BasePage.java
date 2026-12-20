package com.mahmoud.automation.pages;

import com.mahmoud.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Parent of all page objects.
 * Provides wait-safe, stale-safe interactions so pages never use raw findElement loops.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private final By formLoader = By.cssSelector(".oxd-form-loader");
    private final By spinner = By.cssSelector(".oxd-loading-spinner");
    private final By listBox = By.cssSelector("[role='listbox']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    // ---------- Core interactions ----------

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Stale-safe, interception-safe click.
     * Re-locates the element on every attempt, so a Vue re-render between
     * "found" and "clicked" can never break the interaction.
     * NOTE: there must be exactly ONE click(By) method in this class.
     */
    protected void click(By locator) {
        wait.withMessage(() ->
                "Unable to click " + locator + ". URL=" + driver.getCurrentUrl()
        ).until(d -> {
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(formLoader));
                wait.until(ExpectedConditions.invisibilityOfElementLocated(spinner));

                WebElement element = d.findElement(locator);

                if (!element.isDisplayed() || !element.isEnabled()) {
                    return false;
                }

                wait.until(ExpectedConditions.elementToBeClickable(locator));
                d.findElement(locator).click();

                return true;

            } catch (StaleElementReferenceException
                     | ElementClickInterceptedException
                     | NoSuchElementException e) {
                return false;
            }
        });
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------- Shared UI patterns ----------

    /** Waits for OrangeHRM's form overlay / spinner to be gone. */
    protected void waitForLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(formLoader));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(spinner));
    }

    /**
     * OXD selects are two-step: open the control, click the option,
     * then wait for the overlay to vanish so it cannot swallow the next click.
     */
    protected void selectOxdDropdownValue(By selectLocator, String value) {
        click(selectLocator);
        By option = By.xpath("//div[@role='option'][normalize-space()='" + value + "']");
        wait.withMessage(() -> "Option '" + value + "' not visible in dropdown. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(option));
        click(option);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(listBox));
    }

    /**
     * Clicks a Search button and absorbs the Vue AJAX loader-mount window:
     * the spinner is not in the DOM yet at click time, so an immediate
     * invisibility check would pass before the refresh even starts.
     */
    protected void clickSearchAndSettle(By searchButton) {
        click(searchButton);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        waitForLoaderToDisappear();
    }

    /** Reads a table column by HEADER TEXT — immune to column reordering. */
    @SuppressWarnings("unchecked")
    protected List<String> readColumnByHeader(String headerText) {
        String script =
                "var headers = document.querySelectorAll('[role=\"columnheader\"]');" +
                        "if (headers.length === 0) headers = document.querySelectorAll('.oxd-table-header .oxd-table-cell');" +
                        "if (headers.length === 0) headers = document.querySelectorAll('.oxd-table-header-cell');" +
                        "var idx = -1;" +
                        "for (var i = 0; i < headers.length; i++) {" +
                        "  if (headers[i].innerText.trim() === arguments[0]) { idx = i; break; }" +
                        "}" +
                        "if (idx === -1) return [];" +
                        "var rows = document.querySelectorAll('.oxd-table-body .oxd-table-card');" +
                        "var out = [];" +
                        "for (var r = 0; r < rows.length; r++) {" +
                        "  var cells = rows[r].querySelectorAll('.oxd-table-cell');" +
                        "  if (cells.length > idx) out.push(cells[idx].innerText.trim());" +
                        "}" +
                        "return out;";
        return (List<String>) ((JavascriptExecutor) driver).executeScript(script, headerText);
    }

    /** Reads the "(N) Records Found" label via JS. Returns "" when absent — never blocks. */
    protected String readRecordsText() {
        String script =
                "var els = document.querySelectorAll('span, p, div');" +
                        "for (var i = 0; i < els.length; i++) {" +
                        "  var t = els[i].innerText || '';" +
                        "  if (t.indexOf('Records Found') !== -1 && t.length < 60) return t;" +
                        "}" +
                        "return '';";
        Object result = ((JavascriptExecutor) driver).executeScript(script);
        return result == null ? "" : result.toString();
    }

    /**
     * Records count with a safe fallback:
     *   "(N) Records Found" -> N
     *   "No Records Found"  -> 0
     *   label absent (empty result set) -> number of rendered rows
     * Never blocks, never throws.
     */
    protected int readRecordsCount() {
        String text = readRecordsText();
        if (text.contains("No Records Found")) {
            return 0;
        }
        String digits = text.replaceAll("[^0-9]", "");
        if (!digits.isEmpty()) {
            return Integer.parseInt(digits);
        }
        return driver.findElements(By.cssSelector(".oxd-table-body .oxd-table-card")).size();
    }

    /**
     * OXD autocomplete is a three-step widget:
     *   1. type a hint  2. wait for the option list  3. click the matching option.
     * sendKeys alone never selects a value — the model only updates on option click.
     */
    protected void selectAutocompleteOption(By inputLocator, String hint, String labelContains) {
        type(inputLocator, hint);

        By anyOption = By.cssSelector(".oxd-autocomplete-option, [role='option']");
        wait.withMessage(() -> "No autocomplete options for hint '" + hint + "'. URL=" + driver.getCurrentUrl())
                .until(d -> !d.findElements(anyOption).isEmpty());

        By target = By.xpath(
                "//div[contains(@class,'oxd-autocomplete-option')][contains(normalize-space(),'" + labelContains + "')]"
                        + " | //*[@role='option'][contains(normalize-space(),'" + labelContains + "')]");
        wait.withMessage(() -> "Autocomplete option containing '" + labelContains
                        + "' not visible. URL=" + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(target));
        click(target);
    }

}