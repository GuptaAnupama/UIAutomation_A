package com.product001.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.product001.actiondriver.CommonAction;

public class LoginPage extends CommonAction {
	
	private WebDriver driver;
	private CommonAction ac;
	
	private By loginPageTitle = By.xpath("//div[@class='login-logo']");
	private By email = By.id("email");
	private By pswd = By.id("password");
	private By loginBtn = By.xpath("//button[@type='submit]");
	
	
	
	
	public LoginPage(WebDriver driver) {
		this.driver = driver;
	}

	
	public String loginPageTitle() {
		String title = driver.findElement(loginPageTitle).getText();
		return title;
	}
	
	public void login(String emailId, String password) {
		driver.findElement(email).sendKeys(emailId);
		CommonAction.implicitWait(driver, 10);
		driver.findElement(pswd).sendKeys(password);
		CommonAction.implicitWait(driver, 10);
		driver.findElement(loginBtn).click();
		CommonAction.implicitWait(driver, 10);
		
	}
	
	
}
