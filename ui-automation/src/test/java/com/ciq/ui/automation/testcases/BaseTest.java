package com.ciq.ui.automation.testcases;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Paths;
import java.util.Map;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.utils.WaitUtils;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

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
	
	/**
	 * Invokes a new browser instance and loads the respective URL.
	 * 
	 * @param data Have all the data feeded to the corresponding test method from data provider.
	 * In our case,it is a hashmap containing all the values from the excel sheet.
	 * @throws URISyntaxException 
	 * @throws IOException 
	 */
	@SuppressWarnings("unchecked")
	@BeforeMethod
	protected void setUp(Object[] data) throws URISyntaxException, IOException {
	    if (data != null && data.length > 0) {
	        Map<String, String> map = (Map<String, String>) data[0];
	        if (PlaywrightManager.getPage() == null) {  // Only init if not already initialized
	            PlaywrightManager.initPlaywright(map.get("Browser"));
	        }
	        page = PlaywrightManager.getPage();
	        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
	        page.waitForLoadState(LoadState.NETWORKIDLE);
	        System.out.println(page.content());
	        page.setDefaultTimeout(60000); 
	        page.setDefaultNavigationTimeout(60000);
	    }
	}
	
	/*@BeforeMethod
	protected void setUp() throws URISyntaxException, IOException {
	    // 1️⃣ Read browser from property file
	    String browser = PropertyUtils.getValue(ConfigProperties.BROWSER);

	    // 2️⃣ Initialize Playwright, browser, context, and page
	    PlaywrightManager.initPlaywright(browser);

	    // 3️⃣ Fetch the thread-safe page instance
	    page = PlaywrightManager.getPage();
	}
*/
	
	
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