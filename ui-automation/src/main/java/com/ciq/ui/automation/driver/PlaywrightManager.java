package com.ciq.ui.automation.driver;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

import com.ciq.ui.automation.enums.ConfigProperties;
import com.ciq.ui.automation.exceptions.BrowserInovkationFailedException;
import com.ciq.ui.automation.frameworkannotation.FrameworkConfig;
import com.ciq.ui.automation.utils.FeatureFlagInterceptor;
import com.ciq.ui.automation.utils.PropertyUtils;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;

public final class PlaywrightManager {

	private PlaywrightManager() {}

	private static ThreadLocal<Playwright> playwright = new ThreadLocal<>();
	private static ThreadLocal<Browser> browser = new ThreadLocal<>();
	private static ThreadLocal<BrowserContext> context = new ThreadLocal<>();
	private static ThreadLocal<Page> page = new ThreadLocal<>();

	public static Playwright getPlaywright() { return playwright.get(); }
	public static Browser getBrowser() { return browser.get(); }
	public static BrowserContext getContext() { return context.get(); }
	public static Page getPage() { return page.get(); }

	public static void setPlaywright(Playwright pw) { playwright.set(pw); }
	public static void setBrowser(Browser b) { browser.set(b); }
	public static void setContext(BrowserContext c) { context.set(c); }
	public static void setPage(Page p) { page.set(p); }

	public static void initPlaywright(String browserTypeInput) {
		try {

			// ---------------- Browser selection ----------------
			String browserType = System.getProperty("browser");
			if (browserType == null || browserType.isEmpty()) {
				browserType = browserTypeInput;
			}

			// ---------------- Headless mode ----------------
			String headlessMode = System.getProperty("headless");
			if (headlessMode == null || headlessMode.isEmpty()) {
				try {
					headlessMode = PropertyUtils.getValue(ConfigProperties.HEADMODE);
				} catch (Exception e) {
					headlessMode = "true"; // safer default for CI
				}
			}
			boolean isHeadless = headlessMode.equalsIgnoreCase("true");

			// ---------------- Playwright init ----------------
			Playwright pw = Playwright.create();
			setPlaywright(pw);

			// ---------------- Test-id attribute (configurable; default data-testid) ----------------
			// Page objects prefer getByTestId() against this attribute, falling back to
			// XPath when an element has no test id. Change the key in config.properties
			// (testidattribute) if the app adopts a different attribute name.
			String testIdAttribute;
			try {
				testIdAttribute = PropertyUtils.getValue(ConfigProperties.TESTIDATTRIBUTE);
			} catch (Exception e) {
				testIdAttribute = null;
			}
			if (testIdAttribute == null || testIdAttribute.isEmpty()) {
				testIdAttribute = "data-testid";
			}
			pw.selectors().setTestIdAttribute(testIdAttribute);

			BrowserType browserTypeObj = getBrowserType(pw, browserType);

			// ---------------- Browser launch ----------------
			Browser browserInstance = browserTypeObj.launch(
			        new BrowserType.LaunchOptions()
			                .setHeadless(isHeadless)
			                .setArgs(Arrays.asList(
			                        "--disable-gpu",
			                        "--no-sandbox",
			                        "--disable-dev-shm-usage",
			                        "--disable-blink-features=AutomationControlled",
			                        "--start-maximized"
			                ))
			);
			setBrowser(browserInstance);

			// ---------------- Context (IMPORTANT FIX) ----------------
			BrowserContext contextInstance =  browserInstance.newContext(
				    new Browser.NewContextOptions()
			        .setViewportSize(null)
			        .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122 Safari/537.36")
			        .setExtraHTTPHeaders(Map.of(
			            "Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8"
			        ))
			);

			setContext(contextInstance);

			// ---------------- Page ----------------
			Page pageInstance = contextInstance.newPage();
			pageInstance.setDefaultTimeout(60000);
			pageInstance.setDefaultNavigationTimeout(60000);
			setPage(pageInstance);
			
			/*pageInstance.onConsoleMessage(msg -> {
			    System.out.println("BROWSER LOG: " + msg.type() + " → " + msg.text());
			});
			
			pageInstance.onRequestFailed(req -> {
			    System.out.println("REQUEST FAILED: " + req.url() + " → " + req.failure());
			});
			
			pageInstance.onResponse(r -> {
			    if (r.url().contains("config.js") || r.url().contains("assets")) {
			        System.out.println("ASSET: " + r.url() +
			            " | Status: " + r.status() +
			            " | Content-Type: " + r.headers().get("content-type"));
			    }
			});*/

			// ---------------- Navigation ----------------
			String url = FrameworkConfig.baseUrl();
			if (url == null || url.isEmpty()) {
				url = PropertyUtils.getValue(ConfigProperties.URL);
			}

			//pageInstance.navigate(url);
			pageInstance.navigate(url,new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED).setTimeout(60000));

			// ---------------- CRITICAL STABILITY FIX ----------------
			//pageInstance.waitForLoadState(LoadState.DOMCONTENTLOADED);
			//pageInstance.waitForLoadState(LoadState.NETWORKIDLE);

			// ---------------- Debug logs (pipeline visibility) ----------------
			/*System.out.println("Navigated URL: " + pageInstance.url());
			System.out.println("Page Title: " + pageInstance.title());
			System.out.println("HTML Size: " + pageInstance.content().length());*/
			

		} catch (Exception e) {
			throw new BrowserInovkationFailedException(
				"Browser invocation failed: " + e.getMessage(), e
			);
		}
	}

	private static BrowserType getBrowserType(Playwright pw, String browser) {
		if (browser == null) return pw.chromium();

		switch (browser.toLowerCase()) {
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

	/**
	 * Attach feature-flag overrides to the current thread's page. Intercepts the
	 * upstream ProductEntitlementsQuery response and rewrites the {@code enabled}
	 * field for the named flags. See {@link FeatureFlagInterceptor} for the full
	 * contract; this is the convenience entry point most tests use.
	 *
	 * <p>Must be called BEFORE the action that triggers the entitlements fetch
	 * (typically immediately after login, before clicking into the project). The
	 * test should drive the flagged screen via navigation that the interceptor
	 * can observe — meaning either reload after login, or call this before
	 * navigating to any project page.</p>
	 *
	 * <p>Live-validated 2026-06-03 against CIQ-10767 / MATERIAL_CSI_CLASSIFICATION:
	 * flipping the flag false→true makes the Group By side button and Division
	 * column render on the Material log.</p>
	 */
	public static void withFeatureFlags(Map<String, Boolean> overrides) {
		Page p = getPage();
		if (p == null) {
			throw new IllegalStateException(
				"PlaywrightManager.withFeatureFlags called before initPlaywright; "
				+ "ensure setUp ran first.");
		}
		FeatureFlagInterceptor.attach(p, overrides);
	}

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
