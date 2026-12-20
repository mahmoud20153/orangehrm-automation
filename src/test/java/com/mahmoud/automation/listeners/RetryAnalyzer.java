package com.mahmoud.automation.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries failed tests up to MAX_RETRY_COUNT times.
 * This absorbs momentary network blips and shared-demo race conditions
 * without masking genuine product bugs.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private static final int MAX_RETRY_COUNT = 2; // 1 initial run + 2 retries = 3 total attempts

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            String errorClass = result.getThrowable() != null && result.getThrowable().getClass() != null
                    ? result.getThrowable().getClass().getSimpleName()
                    : "UnknownError";
            String errorMsg = result.getThrowable() != null
                    ? result.getThrowable().getMessage()
                    : "No message";

            log.warn("⚠️ Retrying failed test '{}' [Attempt {}/{}] due to {}: {}",
                    result.getName(), (retryCount + 1), MAX_RETRY_COUNT, errorClass, errorMsg);

            retryCount++;
            return true;
        }
        return false;
    }
}