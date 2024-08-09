package com.product001.Factories;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.product001.Constants.FrameworkConstants;
import com.product001.Driver.DriverManager;
import com.product001.enums.WaitStrategy;

	/**
	 * Explicit wait factory produces different waits before operating on webelement
	 */
	public final class ExplicitWaitFactory {
	
		/**
		 * Private constructor to avoid external instantiation
		 */
		private ExplicitWaitFactory() {}
		
		/**
		 * @param waitStrategy : Strategy to be applied to find a webelement {@link com.testnepal.enums.WaitStrategy}
		 * @param locator : By locator of the webelement
		 * @return webelement Locates and return the webelement
		 */
		public static WebElement performExplicitWait(WaitStrategy waitStrategy, By locator) {
			WebElement elem=null;
			if(waitStrategy == WaitStrategy.CLICKABLE) {
				elem = new WebDriverWait(DriverManager.getDriver(), FrameworkConstants.getExplicitWaitTime())
						.until(ExpectedConditions.elementToBeClickable(locator));
			} 
			else if(waitStrategy == WaitStrategy.PRESENCE) {
				elem = new WebDriverWait(DriverManager.getDriver(), FrameworkConstants.getExplicitWaitTime())
						.until(ExpectedConditions.presenceOfElementLocated(locator));
			}
			else if(waitStrategy == WaitStrategy.VISIBLE) {
				elem = new WebDriverWait(DriverManager.getDriver(), FrameworkConstants.getExplicitWaitTime())
						.until(ExpectedConditions.visibilityOfElementLocated(locator));
			}
			else if(waitStrategy == WaitStrategy.NONE) {
				elem = DriverManager.getDriver().findElement(locator);
			}
				return elem; 
		}

		
		@SuppressWarnings("unchecked")
		public static List<WebElement> performExplicitWaits(WaitStrategy waitStrategy, By locator) {
			List<WebElement> elem=null;

			if(waitStrategy == WaitStrategy.PRESENCE) {
				elem = (List<WebElement>) new WebDriverWait(DriverManager.getDriver(), FrameworkConstants.getExplicitWaitTime())
						.until(ExpectedConditions.presenceOfElementLocated(locator));
			}
			else if(waitStrategy == WaitStrategy.VISIBLE) {
				elem = (List<WebElement>) new WebDriverWait(DriverManager.getDriver(), FrameworkConstants.getExplicitWaitTime())
						.until(ExpectedConditions.visibilityOfElementLocated(locator));
			}
			else if(waitStrategy == WaitStrategy.NONE) {
				elem = DriverManager.getDriver().findElements(locator);
			}
				return elem; 
		}

		
	}