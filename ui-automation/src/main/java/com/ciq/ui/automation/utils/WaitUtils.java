package com.ciq.ui.automation.utils;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

public final class WaitUtils {

    private WaitUtils() {}

    // ✅ Wait for element visible
    public static void waitForElementVisible(Page page, String locator) {
        page.locator(locator).first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(50000));
    }

    // ✅ Wait for element clickable (visible + enabled)
    public static void waitForElementClickable(Page page, String locator) {

        Locator element = page.locator(locator).first();
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(50000));
        if (!element.isEnabled()) {
            throw new RuntimeException("Element is not clickable: " + locator);
        }
    }

    // ✅ Wait for element hidden
    public static void waitForElementHidden(Page page, String locator) {
        page.locator(locator).first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(50000));
    }

    // ✅ Wait for URL
    public static void waitForURL(Page page, String urlPattern) {
        page.waitForURL(urlPattern, new Page.WaitForURLOptions().setTimeout(50000));
    }

    public static void waitForAPIResponse(Page page, String apiUrl, Runnable action) {
    	page.waitForResponse(apiUrl, action);
    }

    // ✅ Wait for page load (safe alternative)
    public static void waitForPageLoad(Page page) {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    // ✅ Wait for network idle (use carefully)
    public static void waitForNetworkIdle(Page page) {
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }
    
    public static void waitForLoader(Page page) {
    	page.locator(".loader").waitFor(
    		    new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }
}
