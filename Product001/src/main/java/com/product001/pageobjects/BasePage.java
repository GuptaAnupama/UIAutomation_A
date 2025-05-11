package com.product001.pageobjects;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import com.product001.Driver.DriverManager;
import com.product001.Factories.ExplicitWaitFactory;
import com.product001.Factories.FluentWaitFactory;
import com.product001.Reports.ExtentLogger;
import com.product001.enums.WaitStrategy;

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

	
	protected void doFluentClick(By locator, String elementName) {
		WebElement elem = FluentWaitFactory.performFluentWaitForClick(locator,20,2);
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
	 * @throws InterruptedException 
	 */
	protected void doInput(By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		WebElement elem = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		elem.clear();
		elem.sendKeys(inputText);
			ExtentLogger.pass("Entered '" + inputText + "' successfully in "+ elementName, true);
	}
	
	
	/**
	 * Locates element by given wait strategy, sends the value to located webelement and
	 * writes the pass even to the extent report.
	 * 
	 * @param locator : By Locator of the webelement
	 * @param inputText : value to be send the text box
	 * @param waitStrategy : Strategy to find webelement.
	 * @param elementName : Name of the element that needs to be logged in the report.
	 * @throws InterruptedException 
	 */
	protected void doInputValue(By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		WebElement elem = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		elem.sendKeys(inputText);
		ExtentLogger.pass("Entered '" + inputText + "' successfully in "+ elementName, true);
	}
	
	
	/**
	 * Clears element by given wait strategy
	 * writes the pass even to the extent report.
	 * 
	 * @param locator : By Locator of the webelement
	 * @param inputText : value to be send the text box
	 * @param waitStrategy : Strategy to find webelement.
	 * @param elementName : Name of the element that needs to be logged in the report.
	 */	
	@SuppressWarnings("deprecation")
	protected void doClear(By locator, WaitStrategy waitStrategy, String elementName) {
		WebElement element = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
			while(!element.getAttribute("value").isEmpty()) {
				element.sendKeys(Keys.BACK_SPACE);
			}
			ExtentLogger.pass("Text '" + "' is successfully cleared of "+ elementName, true);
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

	
	protected void doSelectFromDropdownList (By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> subOptions = DriverManager.getDriver().findElements(locator);
			for(WebElement elm: subOptions) {
				if(elm.getText().contains(inputText)) {
					Thread.sleep(2000);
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
	
	
	protected boolean checkPresence(By locator, WaitStrategy waitStrategy, String elementName) {
		try{
			DriverManager.getDriver().findElement(locator).isDisplayed();
			return true;
		} 
		catch (NoSuchElementException e){			
		return false;
		}
	}
	
	
	protected boolean checkFluentVisibilty(By locator, String elementName) {
		try{
			WebElement element = FluentWaitFactory.performFluentWaitForVisibility(locator, 20, 2);
			element.isDisplayed();
			return true;
		}
		catch (NoSuchElementException e){			
			return false;
			}		
	}
	
	
	protected void checkPresenceFromMultiple(By locator, String inputText, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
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
	
	/*
	 * protected void doSelectCheckboxeswithCondition(By locator, By locator1,
	 * String condition, WaitStrategy waitStrategy, String elementName) throws
	 * InterruptedException { List<WebElement> status =
	 * DriverManager.getDriver().findElements(locator); List<WebElement> checkboxes
	 * = DriverManager.getDriver().findElements(locator1); int counter =0; for(int
	 * i=0;i<status.size();i++) { if((status.get(i).getText().contains(condition))
	 * && counter<3) { checkboxes.get(i).click(); Thread.sleep(1000); } counter++; }
	 * ExtentLogger.pass(elementName +" is checked", true); }
	 */
	
	protected void doSelectCheckboxeswithConditions(By locator, By locator1, String condition, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> status = DriverManager.getDriver().findElements(locator);
		List<WebElement> checkboxes = DriverManager.getDriver().findElements(locator1);
		int counter=0;
		for(int i=0;i<status.size();i++) {	
			if((status.get(i).getText().contains(condition)) && counter<3) {
				checkboxes.get(i).click();
				Thread.sleep(1000);
					if(checkboxes.get(i).isSelected()) {
						counter++;
						Thread.sleep(1000);
				}
			} 

		}
		ExtentLogger.pass(elementName +" is checked", true);	
	}
	
	protected Map<String, String> doRetrieveValues(By status, By checkboxes, By Id, By column, String value, WaitStrategy waitStrategy, String elementName) throws InterruptedException {
		List<WebElement> allStatus = DriverManager.getDriver().findElements(status);
		//List<WebElement> allID = DriverManager.getDriver().findElements(Id);
		//List<WebElement> allColumn = DriverManager.getDriver().findElements(column);
		List<WebElement> allCheckboxes = DriverManager.getDriver().findElements(checkboxes);
		Map<String,String> hm = new HashMap<String,String>();
		int counter = 0;
		for(int i=0;i<allStatus.size();i++) {				
			if((allStatus.get(i).getText().contains(value)) && counter<3) {
				allCheckboxes.get(i).click();					
				Thread.sleep(1000);
				counter++;
			} 				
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
	
	protected void doMouseHover(By locator, WaitStrategy waitStrategy) throws InterruptedException {
		Actions action = new Actions(DriverManager.getDriver());
		WebElement element = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		action.moveToElement(element).build().perform();
		Thread.sleep(1000);		
	}
	
	protected void doScrollView(By locator, WaitStrategy waitStrategy) {
		JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
		WebElement element = DriverManager.getDriver().findElement(locator);
		js.executeScript("arguments[0].scrollIntoView(true);", element);		
	}
	
	
	protected void doZoom() {
		JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
		js.executeScript("document.body.style.zoom='90%'");		
	}
	
	protected void doMove(By locator, WaitStrategy waitStrategy) throws InterruptedException {
		Actions action = new Actions(DriverManager.getDriver());
		WebElement element = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		action.moveToElement(element).click();
		Thread.sleep(1000);		
	}
	
	protected List<WebElement> doStoreList(By locator,WaitStrategy waitStrategy) {
		List<WebElement> element = DriverManager.getDriver().findElements(locator);
		return element;
	}
	
	protected List<WebElement> filteredList(By locator,WaitStrategy waitStrategy, String value){
		List<WebElement> element = DriverManager.getDriver().findElements(locator);
		List<WebElement> filteredList = element.stream().filter(ele->ele.getText().contains(value)).collect(Collectors.toList());
		return filteredList;
	}
	
	protected List<String> textList(By locator,WaitStrategy waitStrategy, String value){
		List<WebElement> element = DriverManager.getDriver().findElements(locator);
		List<String> ls = new ArrayList<String>();
		for(WebElement e : element) {
			ls.add(e.getText());
		}
		return ls;	
	}
	
	protected void doEnter(By locator, WaitStrategy waitStrategy, String elementName) {
		WebElement element = ExplicitWaitFactory.performExplicitWait(waitStrategy, locator);
		element.sendKeys(Keys.ENTER);
	}
	
	protected void doUpload(String fileInputStream) throws AWTException, InterruptedException {
		Robot rb = new Robot();
		StringSelection str = new StringSelection(fileInputStream);
	    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(str, null);
	    	rb.setAutoDelay(100);
		    rb.keyPress(KeyEvent.VK_CONTROL);
		    rb.keyPress(KeyEvent.VK_V);
		    rb.keyRelease(KeyEvent.VK_CONTROL);
		    rb.keyRelease(KeyEvent.VK_V);
		    rb.keyPress(KeyEvent.VK_ENTER);
		    rb.keyRelease(KeyEvent.VK_ENTER);
		 Thread.sleep(1000);
	}
	
	protected void switchWindowHandle(int index) {
		Object[] windowHandles=DriverManager.getDriver().getWindowHandles().toArray();
		DriverManager.getDriver().switchTo().window((String) windowHandles[index]);
	}
	
}
	
