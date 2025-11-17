package com.CIQ.testcases;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.microsoft.playwright.Page;
import com.CIQ.Driver.Drivers;
import com.CIQ.Driver.PlaywrightManager;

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
		Map<String, String> map = (Map<String, String>)data[0];
		PlaywrightManager.initPlaywright(map.get("Browser"));
		page = PlaywrightManager.getPage();
	}
	
	/*@BeforeMethod
	protected void setUp() throws URISyntaxException {
		String browser = PropertyUtils.getValue(ConfigProperties.BROWSER);
		Drivers.initDriver(browser);
	}
	
	
	/**
	 * Terminates the browser instance
	 */
	
	@AfterMethod
	protected void tearDown() {
		Drivers.quitDriver();
	}

}