
package com.mahmoud.automation.drivers;

import com.mahmoud.automation.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.Dimension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DriverFactory {

    private static final Logger log =
            LoggerFactory.getLogger(DriverFactory.class);

    private static final ThreadLocal<WebDriver> driverPool =
            new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void createDriver() {

        String browser;

        try {
            browser = ConfigReader.get("browser");
        } catch (IllegalStateException e) {
            browser = "edge";
        }

        if (browser == null || browser.isBlank()) {
            browser = "edge";
        }

        log.info("Initializing browser: {}", browser);

        switch (browser.toLowerCase().trim()) {
            case "chrome":
                driverPool.set(createChromeDriver());
                break;

            case "firefox":
                driverPool.set(createFirefoxDriver());
                break;

            case "edge":
            default:
                driverPool.set(createEdgeDriver());
                break;
        }

        configureDriver(driverPool.get());
    }

    public static WebDriver getDriver() {

        WebDriver driver = driverPool.get();

        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver not initialized for this thread.");
        }

        return driver;
    }

    public static void quitDriver() {

        WebDriver driver = driverPool.get();

        if (driver != null) {
            try {
                driver.quit();
                log.info("Browser closed successfully");
            } finally {
                driverPool.remove();
            }
        }
    }

    // ---------- Private builders ----------

    private static WebDriver createChromeDriver() {

        ChromeOptions options = new ChromeOptions();

        if (ConfigReader.getBoolean("headless")) {
            options.addArguments(
                    "--headless=new",
                    "--window-size=1920,1080"
            );
        }

        options.addArguments(
                "--disable-notifications",
                "--remote-allow-origins=*"
        );

        String driverPath = System.getProperty("webdriver.chrome.driver");

        if (driverPath != null && !driverPath.isBlank()) {

            Path path = Path.of(driverPath);

            if (!Files.isRegularFile(path)) {
                throw new IllegalArgumentException(
                        "ChromeDriver not found: " + driverPath);
            }

            log.info("Using local ChromeDriver: {}", driverPath);
        } else {
            log.info("Using Selenium Manager for ChromeDriver resolution");
        }

        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver() {

        FirefoxOptions options = new FirefoxOptions();

        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless");
        }

        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver() {

        EdgeOptions options = new EdgeOptions();

        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--disable-notifications");

        log.info("Using Selenium Manager for EdgeDriver resolution");

        return new EdgeDriver(options);
    }

    private static void configureDriver(WebDriver driver) {

        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(
                        ConfigReader.getInt("page.load.timeout")
                )
        );

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);

        if (ConfigReader.getBoolean("headless")) {

            driver.manage().window().setSize(
                    new Dimension(1920, 1080)
            );

        } else if (ConfigReader.getBoolean("window.maximize")) {

            driver.manage().window().maximize();
        }
    }
}
