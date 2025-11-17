package com.CIQ.Driver;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;

/**
 * <p>Driver class is responsible for invoking and closing the browser using Playwright. </p>
 * <p>It is also responsible for setting the Playwright instances to PlaywrightManager
 * which handles the thread safety for the Playwright instances.</p>
 * 
 * @see PlaywrightManager
 * @see com.product001.testcases.BaseTest
 */

public final class Drivers {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private Drivers() {

	}
	
	/**
	 * @param browser value will be passed from {@link com.product001.testcases.BaseTest}.
	 * Values can be chrome/chromium, firefox, edge/webkit.
	 * @throws URISyntaxException 
	 * @throws IOException 
	 */
	
	public static void initDriver(String browser) throws URISyntaxException, IOException {
		if(Objects.isNull(PlaywrightManager.getPage())) {
			PlaywrightManager.initPlaywright(browser);
		}
	}

	public static void quitDriver() {
		if(Objects.nonNull(PlaywrightManager.getPage())) {
			PlaywrightManager.closePlaywright();
			PlaywrightManager.unload();
		}
	}
}
