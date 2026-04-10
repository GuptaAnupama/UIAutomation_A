package com.ciq.perf.automation.testcases;

import java.io.IOException;
import java.net.URISyntaxException;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.ciq.perf.automation.driver.PlaywrightManager;
import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.microsoft.playwright.Page;

/**
 * <p>Acts as a parent class for all the test classes in this framework.
 * All the test classes needs to extend this class.
 * This class is responsible for invoking and terminating browser under test. </p>
 * 
 */

public class BaseTest {
	
	protected Page page;
	/**
	 * Private constructor to avoid external instantiation
	 */
	protected BaseTest() {}
	
	
	
	@BeforeMethod
	protected void setUp() throws URISyntaxException, IOException {
	    // 1️⃣ Read browser from property file
	    String browser = PropertyUtils.getValue(ConfigProperties.BROWSER);

	    // 2️⃣ Initialize Playwright, browser, context, and page
	    PlaywrightManager.initPlaywright(browser);

	    // 3️⃣ Fetch the thread-safe page instance
	    page = PlaywrightManager.getPage();
	}

	
	
	/**
	 * Terminates the browser instance
	 */
	
	@AfterMethod
	protected void tearDown(ITestResult result) {
	    // Close only if test is really done, not retrying
	    if (!result.wasRetried() && PlaywrightManager.getPage() != null) {
	        PlaywrightManager.closePlaywright();
	    }
	}


}