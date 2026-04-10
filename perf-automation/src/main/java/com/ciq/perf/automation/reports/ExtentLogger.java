package com.ciq.perf.automation.reports;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.ciq.perf.automation.utils.ScreenshotUtils;

public class ExtentLogger {

    private ExtentLogger() {}

    private static boolean isTestAvailable() {
        return ExtentManager.getExtentTest() != null;
    }

    public static void pass(String msg) {
        if (isTestAvailable()) {
            ExtentManager.getExtentTest().pass(msg);
        }
    }

    public static void fail(String msg) {
        if (isTestAvailable()) {
            ExtentManager.getExtentTest().fail(msg);
        }
    }

    public static void skip(String msg) {
        if (isTestAvailable()) {
            ExtentManager.getExtentTest().skip(msg);
        }
    }

    public static void pass(String message, boolean isScreenshotNeed) {
        if (!isTestAvailable()) return;

        if (PropertyUtils.getValue(ConfigProperties.PASSEDSTEPSCREENSHOTS).equalsIgnoreCase("yes") 
                && isScreenshotNeed) {
            ExtentManager.getExtentTest().pass(
                message, 
                MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build()
            );
        } else {
            pass(message);
        }
    }

    public static void fail(String message, boolean isScreenshotNeed) {
        String base64 = "";
        if (isScreenshotNeed) {
            base64 = ScreenshotUtils.getBase64Image();
        }
        if (base64 != null && !base64.isEmpty()) {
            ExtentManager.getExtentTest().fail(message,
                MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
        } else {
            ExtentManager.getExtentTest().fail(message);
        }
    }


    public static void skip(String message, boolean isScreenshotNeed) {
        if (!isTestAvailable()) return;

        if (PropertyUtils.getValue(ConfigProperties.SKIPPEDSTEPSCREENSHOTS).equalsIgnoreCase("yes") 
                && isScreenshotNeed) {
            ExtentManager.getExtentTest().skip(
                message, 
                MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build()
            );
        } else {
            skip(message);
        }
    }
}
