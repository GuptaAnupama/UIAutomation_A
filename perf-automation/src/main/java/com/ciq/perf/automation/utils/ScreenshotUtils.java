package com.ciq.perf.automation.utils;

import java.util.Base64;

import com.ciq.perf.automation.driver.PlaywrightManager;

/**
 * Utility to take base64 screenshot.
 */
public final class ScreenshotUtils {

    private ScreenshotUtils() {}

    /**
     * Captures screenshot of the current page, constructs a base64 string from the image and returns it.
     * If the Page is not initialized (null), returns null instead of throwing exception.
     *
     * @return Image in Base64 String or null if page is not available.
     */
    public static String getBase64Image() {
        if (PlaywrightManager.getPage() == null) {
            return ""; // return empty string instead of null
        }
        byte[] screenshotBytes = PlaywrightManager.getPage().screenshot();
        return Base64.getEncoder().encodeToString(screenshotBytes);
    }

}
