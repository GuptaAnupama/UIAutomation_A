package com.ciq.perf.automation.driver;

import java.nio.file.Paths;
import java.util.Objects;

import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.exceptions.BrowserInovkationFailedException;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.microsoft.playwright.*;


public final class PlaywrightManager {

    private PlaywrightManager() {}

    private static ThreadLocal<Playwright> playwright = new ThreadLocal<>();
    private static ThreadLocal<Browser> browser = new ThreadLocal<>();
    private static ThreadLocal<BrowserContext> context = new ThreadLocal<>();
    private static ThreadLocal<Page> page = new ThreadLocal<>();

    // ================================
    // 🔹 GETTERS
    // ================================

    public static Playwright getPlaywright() { return playwright.get(); }
    public static Browser getBrowser() { return browser.get(); }
    public static BrowserContext getContext() { return context.get(); }
    public static Page getPage() { return page.get(); }

    public static void setPlaywright(Playwright pw) { playwright.set(pw); }
    public static void setBrowser(Browser b) { browser.set(b); }
    public static void setContext(BrowserContext c) { context.set(c); }
    public static void setPage(Page p) { page.set(p); }

    // ================================
    // 🚀 INIT
    // ================================

    public static void initPlaywright(String browserTypeParam) {
        try {

            // -------------------------
            // 1. Browser (CLI > Config > Default)
            // -------------------------
            String browserName = System.getProperty("browser");

            if (browserName == null || browserName.isEmpty()) {
                browserName = PropertyUtils.getValue(ConfigProperties.BROWSER);
            }

            if (browserName == null || browserName.isEmpty()) {
                browserName = browserTypeParam != null ? browserTypeParam : "chromium";
            }

            // -------------------------
            // 2. Headless
            // -------------------------
            String headlessMode = System.getProperty("headless");

            if (headlessMode == null || headlessMode.isEmpty()) {
                headlessMode = PropertyUtils.getValue(ConfigProperties.HEADMODE);
            }

            boolean isHeadless = headlessMode != null &&
                    (headlessMode.equalsIgnoreCase("true") || headlessMode.equalsIgnoreCase("yes"));

            // -------------------------
            // 3. URL
            // -------------------------
            String url = System.getProperty("baseUrl");

            if (url == null || url.isEmpty()) {
                url = PropertyUtils.getValue(ConfigProperties.PERF_URL);
            }

            if (url == null || url.isEmpty()) {
                throw new RuntimeException("Base URL is not configured!");
            }

            // -------------------------
            // 4. Playwright
            // -------------------------
            Playwright pw = Playwright.create();
            setPlaywright(pw);

            BrowserType browserType = getBrowserType(pw, browserName);

            // -------------------------
            // 5. Launch Browser
            // -------------------------
            Browser browserInstance = browserType.launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(isHeadless)
                            .setArgs(java.util.Arrays.asList(
                            		"--start-maximized",
                            		"--window-size=1920,1080",
                                    "--no-sandbox",
                                    "--disable-dev-shm-usage"                           
                            ))
            );

            setBrowser(browserInstance);

            // -------------------------
            // 6. Context (HAR Enabled)
            // -------------------------
            Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                    .setAcceptDownloads(true)
                    .setRecordHarPath(Paths.get("reports/har/network-" + System.currentTimeMillis() + ".har"));

            contextOptions.setViewportSize(null);

            BrowserContext contextInstance = browserInstance.newContext(contextOptions);
            setContext(contextInstance);

            // -------------------------
            // 7. Page
            // -------------------------
            Page pageInstance = contextInstance.newPage();
            setPage(pageInstance);

            // -------------------------
            // 8. Navigate
            // -------------------------
            pageInstance.navigate(url);

        } catch (Exception e) {
            throw new BrowserInovkationFailedException(
                    "Browser invocation failed: " + e.getMessage(), e);
        }
    }

    // ================================
    // 🔍 TRACING (Hook from Listener)
    // ================================

    public static void startTracing(String testName) {
        if (Objects.nonNull(getContext())) {
            getContext().tracing().start(
                    new Tracing.StartOptions()
                            .setScreenshots(true)
                            .setSnapshots(true)
                            .setSources(true)
            );
        }
    }

    public static void stopTracing(String testName, String status) {
        try {
            if (Objects.nonNull(getContext())) {
                String path = "reports/traces/" + testName + "-" + status + ".zip";

                getContext().tracing().stop(
                        new Tracing.StopOptions().setPath(Paths.get(path))
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================================
    // ⚡ PERFORMANCE HELPER
    // ================================

    public static long measure(String actionName, Runnable action) {
        long start = System.currentTimeMillis();
        action.run();
        long duration = System.currentTimeMillis() - start;

        System.out.println("⏱ " + actionName + " took: " + duration + " ms");

        return duration;
    }

    // ================================
    // 🔹 BROWSER TYPE
    // ================================

    private static BrowserType getBrowserType(Playwright pw, String browser) {
        String b = browser.toLowerCase();

        switch (b) {
            case "chrome":
            case "chromium":
                return pw.chromium();
            case "firefox":
                return pw.firefox();
            case "edge":
            case "webkit":
                return pw.webkit();
            default:
                return pw.chromium();
        }
    }

    // ================================
    // 🔚 CLEANUP
    // ================================

    public static void closePlaywright() {

        if (Objects.nonNull(page.get())) {
            page.get().close();
            page.remove();
        }

        if (Objects.nonNull(context.get())) {
            context.get().close();
            context.remove();
        }

        if (Objects.nonNull(browser.get())) {
            browser.get().close();
            browser.remove();
        }

        if (Objects.nonNull(playwright.get())) {
            playwright.get().close();
            playwright.remove();
        }
    }

    public static void unload() {
        page.remove();
        context.remove();
        browser.remove();
        playwright.remove();
    }
}