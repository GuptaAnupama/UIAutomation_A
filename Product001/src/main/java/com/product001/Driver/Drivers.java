package com.product001.Driver;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Objects;

import org.openqa.selenium.JavascriptExecutor;

import com.product001.enums.ConfigProperties;
import com.product001.Exceptions.BrowserInovkationFailedException;
import com.product001.Factories.DriverFactory;
import com.product001.Utils.PropertyUtils;

/**
 * <p>Driver class is responsible for invoking and closing the browser. </p>
 * <p>It is also responsible for setting the driver variable to DriverManager
 * which handles the thread safety for the webdriver instance.</p>
 * 
 * @see DriverManager
 * @see com.product001.tests.BaseTest
 */

public final class Drivers {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private Drivers() {

	}
	
	/**
	 * @param browser value will be passed from {@link com.product001.tests.BaseTest}.
	 * Values can be chrome, firefox and edge.
	 * @throws URISyntaxException 
	 * @throws IOException 
	 */
	
	public static void initDriver(String browser) throws URISyntaxException, IOException {
		if(Objects.isNull(DriverManager.getDriver())) {
			try {
				DriverManager.setDriver(DriverFactory.getDriver(browser));
			} catch (MalformedURLException e) {
				throw new BrowserInovkationFailedException("Browser invocation failed, please check capabilities!!");
			}
				DriverManager.getDriver().get(PropertyUtils.getValue(ConfigProperties.URL));
				DriverManager.getDriver().manage().window().maximize();
				DriverManager.getDriver().manage().deleteAllCookies();
				//DriverManager.getDriver().navigate().refresh();
				JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
				DriverManager.getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		}
	}

	public static void quitDriver() {
		if(Objects.nonNull(DriverManager.getDriver())) {
			DriverManager.getDriver().quit();
			DriverManager.unload();
		}
	}
}
