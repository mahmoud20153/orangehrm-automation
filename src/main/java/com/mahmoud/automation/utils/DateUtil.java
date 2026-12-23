package com.mahmoud.automation.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * OrangeHRM renders dates as yyyy-dd-MM in this demo's locale, while ISO
 * (yyyy-MM-dd) is used elsewhere. One tolerant parser keeps every page consistent.
 */
public final class DateUtil {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter APP_LOCALE = DateTimeFormatter.ofPattern("yyyy-dd-MM");

    private DateUtil() {
    }

    public static LocalDate parseAppDate(String text) {
        String value = text.trim();
        try {
            return LocalDate.parse(value, ISO);
        } catch (DateTimeParseException ignored) {
            return LocalDate.parse(value, APP_LOCALE);
        }
    }
}