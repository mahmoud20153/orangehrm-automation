package com.mahmoud.automation.utils;

public final class TestDataUtil {

    private TestDataUtil() {
    }

    /**
     * 9 digits, unique per run, fits the Employee Id length limit.
     */
    public static String generateEmployeeId() {
        return String.valueOf(System.currentTimeMillis()).substring(4);
    }

    /**
     * Short unique suffix for names, so reruns never collide.
     */
    public static String uniqueSuffix() {
        return String.valueOf(System.currentTimeMillis() % 100000);
    }
}