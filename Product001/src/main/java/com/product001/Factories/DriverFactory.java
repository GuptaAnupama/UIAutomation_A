package com.product001.Factories;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.Browser;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.product001.enums.ConfigProperties;
import com.product001.Constants.FrameworkConstants;
import com.product001.Utils.PropertyUtils;

import io.github.bonigarcia.wdm.WebDriverManager;

		/**
		 * This class is responsible for setting the remote or local driver variable
		 * @see com.product001.driver.Drivers
		 */
	public final class DriverFactory {

		/**
		 * Private constructor to avoid external instantiation
		 */
		private DriverFactory() {}

	/**
	 * @param browser : pass the desired browser and return the webdriver for the same
	 * @return WebDriver varible based on run mode provided in {@link com.testnepal.enums.ConfigProperties}
	 * @throws MalformedURLException  : Thrown to indicate that a malformed URL has occurred.
	 * Either nolegal protocol could be found in a specification string or thestring could not be parsed.
	 * @throws URISyntaxException 
	 */
	public static WebDriver getDriver(String browser) throws MalformedURLException, URISyntaxException {
		String runmode = PropertyUtils.getValue(ConfigProperties.RUNMODE);
		String remoteHubURL = "http://localhost:4444/wd/hub";
		WebDriver driver = null;

		if(browser.equalsIgnoreCase("chrome")) {	
			if(runmode.equalsIgnoreCase("remote")) {
				DesiredCapabilities cap = new DesiredCapabilities();
				cap.setCapability(browser, Browser.CHROME);
				driver = new RemoteWebDriver((new URI(remoteHubURL)).toURL(), cap);
				
			}
			else {
				WebDriverManager.chromedriver().setup();
				Map<String, Object> prefs = new HashMap<>();
		        prefs.put("download.default_directory", FrameworkConstants.DOWNLOAD_FILE_PATH);
		        prefs.put("download.prompt_for_download", false);
		        prefs.put("safebrowsing.enabled", true);
				ChromeOptions options = new ChromeOptions();
				options.addArguments("--headless");
				options.setExperimentalOption("prefs", prefs);
				driver = new ChromeDriver(options);
			}
		} 
		else if(browser.equalsIgnoreCase("firefox")) {	
			if(runmode.equalsIgnoreCase("remote")) {
				//DesiredCapabilities cap = new DesiredCapabilities();
				//cap.setBrowserName(BrowserType.FIREFOX);
				//driver = new RemoteWebDriver(new URL(remoteHubURL), cap);
			}
			else {
				WebDriverManager.firefoxdriver().setup();
				driver = new FirefoxDriver();
			}
		} 
		else if(browser.equalsIgnoreCase("edge")) {	
			if(runmode.equalsIgnoreCase("remote")) {
				//DesiredCapabilities cap = new DesiredCapabilities();
				//cap.setBrowserName(BrowserType.EDGE);
				//driver = new RemoteWebDriver(new URL(remoteHubURL), cap);
			} 
			else {
				WebDriverManager.edgedriver().setup();
				driver = new EdgeDriver();
			}
		}
			return driver;
	}
}
