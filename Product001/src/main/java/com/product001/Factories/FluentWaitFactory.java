package com.product001.Factories;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import com.product001.Driver.DriverManager;

	/**
	 * Fluent wait factory produces different waits before operating on webelement
	 */
	public final class FluentWaitFactory {
	
		/**
		 * Private constructor to avoid external instantiation
		 */
		private FluentWaitFactory() {}
		
		/**
		 * @param locator : By locator of the webelement
		 * @return webelement Locates and return the webelement
		 */
		@SuppressWarnings({ "unchecked", "rawtypes" })
		public static WebElement performFluentWaitForVisibility(By locator, int timeOut, int pollingTime) {
			FluentWait element = new FluentWait(DriverManager.getDriver()).withTimeout(Duration.ofSeconds(timeOut))
						.pollingEvery(Duration.ofSeconds(pollingTime)).ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
			return (WebElement) element.until(ExpectedConditions.visibilityOfElementLocated(locator));					
		} 
			
		
		@SuppressWarnings({ "unchecked", "rawtypes" })
		public static WebElement performFluentWaitForPresence(By locator, int timeOut, int pollingTime) {
			FluentWait element = new FluentWait(DriverManager.getDriver()).withTimeout(Duration.ofSeconds(timeOut))
						.pollingEvery(Duration.ofSeconds(pollingTime)).ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
			return (WebElement) element.until(ExpectedConditions.presenceOfElementLocated(locator));					
		} 
		
		@SuppressWarnings({ "unchecked", "rawtypes" })
		public static WebElement performFluentWaitForClick(By locator, int timeOut, int pollingTime) {
			FluentWait element = new FluentWait<WebDriver>(DriverManager.getDriver()).withTimeout(Duration.ofSeconds(timeOut))
						.pollingEvery(Duration.ofSeconds(pollingTime)).ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
			return (WebElement) element.until(ExpectedConditions.elementToBeClickable(locator));	
		} 
	}