package com.product001.base;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.testng.annotations.BeforeTest;

import com.product001.actiondriver.CommonAction;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseClass {
	
	public static Properties prop;
	public static WebDriver driver;
	
	
	@BeforeTest
	public void loadConfig() {
		
		try {
			prop = new Properties();
			FileInputStream ip = new FileInputStream(System.getProperty("user.dir") 
					+ "\\Configuration\\Config.properties");
			prop.load(ip);				
		}
		
		catch (FileNotFoundException e) {
			e.printStackTrace();
		} 
		
		catch (IOException e) {
			e.printStackTrace();
		}				
	}
	
	
	public static void launchApp() {
		WebDriverManager.chromedriver().setup();
		
		String browsername = prop.getProperty("browser");
		
		if (browsername.contains("Chrome")) {
			driver = new ChromeDriver();			
		}
		else if (browsername.contains("Firefox")) {
			driver = new FirefoxDriver();
		}
		else if (browsername.contains("IE")) {
			driver = new InternetExplorerDriver();
		}
		
		CommonAction.implicitWait(driver,10);
		CommonAction.pageLoadTimeout(driver,10);
		
		driver.get(prop.getProperty("url"));
		
		
	}
	
	

}

