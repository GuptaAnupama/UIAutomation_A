package com.CIQ.Driver;

import java.util.Objects;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.CIQ.Utils.PropertyUtils;
import com.CIQ.Enums.ConfigProperties;
import com.CIQ.Exceptions.BrowserInovkationFailedException;

/**
 * <p>PlaywrightManager class is responsible for handling thread safety for Playwright instances.</p>
 * <p>Manages Playwright, Browser, BrowserContext, and Page objects using ThreadLocal for thread safety.</p>
 */
public final class PlaywrightManager {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private PlaywrightManager() {}

	private static ThreadLocal<Playwright> playwright = new ThreadLocal<>();
	private static ThreadLocal<Browser> browser = new ThreadLocal<>();
	private static ThreadLocal<BrowserContext> context = new ThreadLocal<>();
	private static ThreadLocal<Page> page = new ThreadLocal<>();

	/**
	 * @return {@link com.microsoft.playwright.Playwright} instance fetched from ThreadLocal variable.
	 */
	public static Playwright getPlaywright() {
		return playwright.get();
	}

	/**
	 * @return {@link com.microsoft.playwright.Browser} instance fetched from ThreadLocal variable.
	 */
	public static Browser getBrowser() {
		return browser.get();
	}

	/**
	 * @return {@link com.microsoft.playwright.BrowserContext} instance fetched from ThreadLocal variable.
	 */
	public static BrowserContext getContext() {
		return context.get();
	}

	/**
	 * @return {@link com.microsoft.playwright.Page} instance fetched from ThreadLocal variable.
	 */
	public static Page getPage() {
		return page.get();
	}

	/**
	 * Sets the Playwright instance in ThreadLocal
	 * 
	 * @param playwrightInstance Playwright instance
	 */
	public static void setPlaywright(Playwright playwrightInstance) {
		playwright.set(playwrightInstance);
	}

	/**
	 * Sets the Browser instance in ThreadLocal
	 * 
	 * @param browserInstance Browser instance
	 */
	public static void setBrowser(Browser browserInstance) {
		browser.set(browserInstance);
	}

	/**
	 * Sets the BrowserContext instance in ThreadLocal
	 * 
	 * @param contextInstance BrowserContext instance
	 */
	public static void setContext(BrowserContext contextInstance) {
		context.set(contextInstance);
	}

	/**
	 * Sets the Page instance in ThreadLocal
	 * 
	 * @param pageInstance Page instance
	 */
	public static void setPage(Page pageInstance) {
		page.set(pageInstance);
	}

	/**
	 * Initializes Playwright, Browser, Context, and Page based on browser type
	 * 
	 * @param browserType Browser type (chromium, firefox, webkit)
	 * @throws BrowserInovkationFailedException if browser initialization fails
	 */
	public static void initPlaywright(String browserType) {
	    try {
	        // -------------------------
	        // 1. Read browser name
	        // -------------------------
	        String browser = System.getProperty("browser");
	        if (browser == null || browser.isEmpty()) {
	            browser = browserType; // fallback to parameter
	        }

	        // -------------------------
	        // 2. Read HEADLESS mode
	        // -------------------------
	        String headlessMode = System.getProperty("headless");
	        if (headlessMode == null || headlessMode.isEmpty()) {
	            try {
	                headlessMode = PropertyUtils.getValue(ConfigProperties.HEADMODE);
	            } catch (Exception e) {
	                headlessMode = "false"; // default
	            }
	        }
	        boolean isHeadless = headlessMode.equalsIgnoreCase("true") 
	                           || headlessMode.equalsIgnoreCase("yes");

	        // -------------------------
	        // 3. Create Playwright
	        // -------------------------
	        Playwright pw = Playwright.create();
	        setPlaywright(pw);

	        BrowserType browserTypeObj = getBrowserType(pw, browser);

	        // -------------------------
	        // 4. Launch browser
	        // -------------------------
	        Browser browserInstance = browserTypeObj.launch(
	                new BrowserType.LaunchOptions()
	                        .setHeadless(isHeadless)
	                        .setArgs(java.util.Arrays.asList(
	                        		"--start-maximized",
	                                "--no-sandbox",
	                                "--disable-dev-shm-usage", 
	                                "--window-size=1920,1080"   // IMPORTANT for headless
	                        ))
	        );
	        setBrowser(browserInstance);

	        // -------------------------
	        // 5. Create BrowserContext
	        // -------------------------
	        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
	                .setAcceptDownloads(true);

	        if (isHeadless) {
	            // Headless requires explicit viewport
	            contextOptions.setViewportSize(1920, 1080);
	        } else {
	            // Headed: let the browser window define size
	            contextOptions.setViewportSize(null);
	        }

	        BrowserContext contextInstance = browserInstance.newContext(contextOptions);
	        setContext(contextInstance);

	        // -------------------------
	        // 6. Create page
	        // -------------------------
	        Page pageInstance = contextInstance.newPage();
	        setPage(pageInstance);

	        // -------------------------
	        // 7. Navigate to URL
	        // -------------------------
	        String url = System.getProperty("baseUrl");
	        if (url == null || url.isEmpty()) {
	            url = PropertyUtils.getValue(ConfigProperties.URL);
	        }

	        pageInstance.navigate(url);

	    } catch (Exception e) {
	        throw new BrowserInovkationFailedException(
	                "Browser invocation failed: " + e.getMessage(), e);
	    }
	}


	/**
	 * Gets the BrowserType based on browser string
	 * 
	 * @param pw Playwright instance
	 * @param browser Browser name (chrome/chromium, firefox, edge/webkit)
	 * @return BrowserType instance
	 */
	private static BrowserType getBrowserType(Playwright pw, String browser) {
		String browserLower = browser.toLowerCase();
		
		if (browserLower.equals("chrome") || browserLower.equals("chromium")) {
			return pw.chromium();
		} else if (browserLower.equals("firefox")) {
			return pw.firefox();
		} else if (browserLower.equals("edge") || browserLower.equals("webkit")) {
			// Edge uses Chromium in Playwright, but webkit is available
			return pw.webkit();
		} else {
			// Default to chromium
			return pw.chromium();
		}
	}

	/**
	 * Closes the browser context, browser, and playwright instances
	 */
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

	/**
	 * Calling remove method on ThreadLocal variables ensures to set the default value to ThreadLocal variable.
	 * It is much safer than assigning null value to ThreadLocal variable.
	 */
	public static void unload() {
		page.remove();
		context.remove();
		browser.remove();
		playwright.remove();
	}
}

