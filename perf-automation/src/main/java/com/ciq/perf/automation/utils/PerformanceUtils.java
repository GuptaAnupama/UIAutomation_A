package com.ciq.perf.automation.utils;

public final class PerformanceUtils {

    private PerformanceUtils() {}

    public static long measureActionTime(String actionName, Runnable action) {
        long start = System.currentTimeMillis();
        action.run();
        long durationMs = System.currentTimeMillis() - start;

        //long durationSec = durationMs / 1000; // convert to seconds

        MetricsLogger.log(actionName, durationMs);
        return durationMs;
    }
}