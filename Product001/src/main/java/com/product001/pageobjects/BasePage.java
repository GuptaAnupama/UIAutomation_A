package com.product001.pageobjects;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
	
	protected void doSelectCheckboxeswithCondition(By locator, By locator1, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> status = DriverManager.getDriver().findElements(locator);
		List<WebElement> checkboxes = DriverManager.getDriver().findElements(locator1);
		int counter =0;
		for(int i=0;i<checkboxes.size();i++) {	
			if((status.get(i).getText().contains("Pending SC Assignment")) && counter<3) {
				checkboxes.get(i).click();	
				Thread.sleep(1000);
			} 
				counter++;
		}
		ExtentLogger.pass(elementName +" is checked", true);	
	}
		
	
	protected Map<String, String> doRetrieveSpecifications(By slocator, By clocator, By ilocator,By speclocator, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> status = DriverManager.getDriver().findElements(slocator);
		List<WebElement> submittalID = DriverManager.getDriver().findElements(ilocator);
		List<WebElement> specificationValue = DriverManager.getDriver().findElements(speclocator);
		List<WebElement> checkboxes = DriverManager.getDriver().findElements(clocator);
		Map<String,String> hm = new HashMap<String,String>();
		int counter =0;
		for(int i=0;i<checkboxes.size();i++) {	
			if((status.get(i).getText().contains("Pending SC Assignment")) && counter<3) {
				checkboxes.get(i).click();				
				hm.put(submittalID.get(i).getText(),specificationValue.get(i).getText());	
				Thread.sleep(1000);
			} 
				counter++;
		}
		return hm;	
	}
	
	protected void doSelectCheckboxes(By locator, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> checkboxes = DriverManager.getDriver().findElements(locator);
		int counter = 0;
		for(WebElement elm: checkboxes) {	
			if(!elm.isSelected() && counter<3) {
					Thread.sleep(1000);
					elm.click();
					counter++;
				}
			}
		ExtentLogger.pass(elementName +" is checked", true);
	}
	
	protected void pageRefresh() throws InterruptedException {
		DriverManager.getDriver().navigate().refresh();
		Thread.sleep(2000);
	}
		

}
	
