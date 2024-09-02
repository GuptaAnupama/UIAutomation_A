package com.product001.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.product001.Driver.DriverManager;
import com.product001.enums.WaitStrategy;
import com.product001.Factories.ExplicitWaitFactory;
import com.product001.Reports.ExtentLogger;

public class BasePage {

	/**
	 * Locates element by given wait strategy, performs the clicking operation on webelement and
	 * writes the pass even to the extent report.
	 * 
	 * @param locator : By Locator of the webelement
	 * @param waitStrategy : Strategy to find webelement. Known  strategies
	 * @param elementName : Name of the element that needs to be logged in the report.
	 */
	protected void doClick(By locator, WaitStrategy waitStrategy, String elementName) {
		WebElement elem = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		elem.click();
		ExtentLogger.pass("Clicked on "+ elementName +" successfully", true);
	}

	
	/**
	 * Locates element by given wait strategy, sends the value to located webelement and
	 * writes the pass even to the extent report.
	 * 
	 * @param locator : By Locator of the webelement
	 * @param inputText : value to be send the text box
	 * @param waitStrategy : Strategy to find webelement.
	 * @param elementName : Name of the element that needs to be logged in the report.
	 */
	protected void doInput(By locator, String inputText, WaitStrategy waitStrategy, String elementName) {
		WebElement elem = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		elem.sendKeys(inputText);
		ExtentLogger.pass("Entered '" + inputText + "' successfully in "+ elementName, true);
	}

	/**
	 * Return page title of webpage in String
	 * @return Page title of the webpage where the selenium is currently interacting.
	 */
	protected String getPageTitle() {
		return DriverManager.getDriver().getTitle();
	}
	
	/**
	 * Return current page url as String
	 * @return Page URL of the webpage where the selenium is currently interacting.
	 */
	protected String getPageUrl() {
		return DriverManager.getDriver().getCurrentUrl();
	}

	
	protected void doSelectFromMultiple (By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> subOptions = DriverManager.getDriver().findElements(locator);
			for(WebElement elm: subOptions) {
				if(elm.getText().equalsIgnoreCase(inputText)) {
					Thread.sleep(1000);
					elm.click();
				}
			}
		ExtentLogger.pass("Selected '" + inputText + "' successfully in "+ elementName, true);
	}
	
	
	protected void doSelectFromMultipleLinks (By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> subOptions = DriverManager.getDriver().findElements(locator);
			for(WebElement elm: subOptions) {
				if(elm.getText().contains(inputText)) {
					Thread.sleep(1000);
					elm.click();
					break;
				}
			}
			
		ExtentLogger.pass("Selected '" + inputText + "' successfully in "+ elementName, true);
	}
	
	
	protected void checkPresence(By locator, WaitStrategy waitStrategy, String elementName) {
		DriverManager.getDriver().findElement(locator).isDisplayed();
		ExtentLogger.pass(elementName + " is displayed", true);
	}
	
	
	protected void checkPresenceInMultiple(By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		boolean flag = false;
		List<WebElement> subOptions = DriverManager.getDriver().findElements(locator);
		for(WebElement elm: subOptions) {
			if(elm.getText().equalsIgnoreCase(inputText)) {
				Thread.sleep(1000);
				flag = true;
			}
		}
		ExtentLogger.pass(elementName +" is displayed", flag);
	}
	
	
	protected String fetchText (By locator, WaitStrategy waitStrategy, String elementName) {
		return DriverManager.getDriver().findElement(locator).getText();
	}
	
	
	protected String randomValues() {
		String text = ("TestName" + "_" + (int)(Math.random()*10000));
		return text;
	}
	
	protected void doRandomInput(By locator, WaitStrategy waitStrategy, String elementName) {
		WebElement elem = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		elem.sendKeys("Testdata" + "_" + (int)(Math.random()*10000));
		ExtentLogger.pass("Entered random text"  + " successfully in "+ elementName, true);
	}
	
}
