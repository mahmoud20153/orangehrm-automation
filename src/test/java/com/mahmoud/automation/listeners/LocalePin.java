package com.mahmoud.automation.listeners;

import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.util.Locale;

/**
 * Pins the JVM default locale for the whole run.
 * <p>
 * On a machine whose locale is Arabic, String.format("%d") produces Arabic-Indic digits.
 * Scripts and locators built at runtime then contain characters the browser cannot parse
 * (for example "cells[٢]"), and the test fails with "Invalid or unexpected token".
 */
public class LocalePin implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        Locale.setDefault(Locale.ROOT);
    }
}