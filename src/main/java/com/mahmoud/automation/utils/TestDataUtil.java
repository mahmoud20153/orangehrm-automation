package com.mahmoud.automation.utils;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

public final class TestDataUtil {

    private static final AtomicLong LAST_ID = new AtomicLong();
    private static final AtomicLong LAST_SUFFIX = new AtomicLong();

    private TestDataUtil() {
    }

    /**
     * 9 digits, never repeated within one run, ASCII digits on any machine locale.
     * Based on the clock, so separate runs get different values too.
     */
    public static String generateEmployeeId() {
        long candidate = System.currentTimeMillis() % 1_000_000_000L;
        long next = LAST_ID.updateAndGet(previous -> Math.max(previous + 1, candidate));
        return String.format(Locale.ROOT, "%09d", next);
    }

    /**
     * Short suffix for names, never repeated within one run.
     */
    public static String uniqueSuffix() {
        long candidate = System.currentTimeMillis() % 100_000L;
        long next = LAST_SUFFIX.updateAndGet(previous -> Math.max(previous + 1, candidate));
        return Long.toString(next);
    }
}