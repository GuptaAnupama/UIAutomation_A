package com.product001.testcases;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.product001.base.BaseClass;
import com.product001.pageobjects.LoginPage;

public class LoginPageTest extends BaseClass {
	LoginPage lp;
	
	@BeforeMethod
	public void setup() {
		launchApp();
	}
	
	@AfterMethod
	public void teardown() {
		driver.quit();
	}
	
	
	@Test(description = "To verify the tile of the login page", alwaysRun = true)
	public void verifyLoginPageTitle() {
		lp = new LoginPage(driver);
		Assert.assertEquals(lp.loginPageTitle(), "Login");
		
	}
	
	/*
	 * @Test public void loginWithCorrectCredentials() { lp = new LoginPage(driver);
	 * lp.login(prop.getProperty("username"),prop.getProperty("password"));
	 * 
	 * 
	 * }
	 */
	 

}
