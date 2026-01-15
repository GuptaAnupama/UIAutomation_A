package com.ciq.ui.automation.driver;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;

/**
 * <p>Driver class is responsible for invoking and closing the browser using Playwright. </p>
 * <p>It is also responsible for setting the Playwright instances to PlaywrightManager
 * which handles the thread safety for the Playwright instances.</p>
 */

public final class Drivers {

	private Drivers() {
		}

	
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
