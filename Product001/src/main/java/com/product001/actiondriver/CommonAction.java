package com.product001.actiondriver;

import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.Date;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import com.product001.base.BaseClass;

public class CommonAction extends BaseClass {
	
	
	public static void click(WebDriver driver, WebElement locator) {
		
		Actions act = new Actions(driver);
		act.scrollToElement(locator).click().build().perform();		
		
	}
	
	
	public static void scrollByVisibilityOfElement(WebDriver driver, By locator) {
		
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("arguments[0].scrollIntoView();", locator);
		
	}
	

	public static void insertText(WebDriver driver, By locator, String value) {
		WebElement field = driver.findElement(locator);
		field.clear();
		field.sendKeys(value);
		}

	public static void implicitWait(WebDriver driver, int i) {
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(i));
		
	}

	public static void pageLoadTimeout(WebDriver driver, int i) {
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(i));
		
	}
	
	public static String linkValidation(String hyperLinkUrl) {
		String result = "";
		try {
		URL url = new URL(hyperLinkUrl);

		HttpURLConnection openConnection = (HttpURLConnection) url.openConnection();
		openConnection.setConnectTimeout(5000);
		openConnection.connect();

		if (HttpURLConnection.HTTP_OK == openConnection.getResponseCode()) {
			result = hyperLinkUrl + " : " + openConnection.getResponseCode();
		} 
		else {
			result = hyperLinkUrl + " : " + openConnection.getResponseMessage();
		}
		
	} 
		catch (Exception e) {
			result = "Exception caught: " + e.getMessage();
		}
			return result;
		}
	
	
	public static void selectSearchDropdown(WebDriver driver, By locator, String value){
		driver.findElement(locator).click();
		driver.findElement(locator).sendKeys(value);
		driver.findElement(locator).sendKeys(Keys.TAB);
		}
	
	
	public static void uploadFile(WebDriver driver, By locator, String path){
		driver.findElement(locator).sendKeys(path);
		}
	
	
	public static int getcurrenttime() {
		long currentDateMS = new Date().getTime();
		int seconds = (int) ((currentDateMS / 1000) % 3600);
		return seconds;
	}
	
}

