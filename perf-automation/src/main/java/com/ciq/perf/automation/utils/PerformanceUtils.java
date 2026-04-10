package com.ciq.perf.automation.utils;

public final class PerformanceUtils {

    private PerformanceUtils() {}

    public static long measureActionTime(String actionName, Runnable action) {
        long start = System.currentTimeMillis();
        action.run();
        long duration = System.currentTimeMillis() - start;

        MetricsLogger.log(actionName, duration); // ✅ central logging
        return duration;
    }
}