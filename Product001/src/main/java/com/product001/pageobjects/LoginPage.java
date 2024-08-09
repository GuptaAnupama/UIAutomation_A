package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.DecodeUtils;

public final class LoginPage extends BasePage {
	
	private final By textboxUsername = By.id("email");
	private final By textboxPassword = By.id("password");
	private final By buttonLogin = By.xpath("//button[@type='submit']");
	private final By forgetPassword = By.linkText("Forgot password?");
	private final By subscrptionSearch = By.xpath("//span[@title='Integration']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	
	
	public LoginPage enterUsername(String username) {
		doInput(textboxUsername, username, WaitStrategy.PRESENCE, "Username");
		return this;
	}
	
	public LoginPage enterPassword(String password) {
		doInput(textboxPassword, DecodeUtils.getDecodedString(password), WaitStrategy.PRESENCE, "Password");
		return this;
	}
	
	public LoginPage clickLoginBtn() throws InterruptedException {
		doClick(buttonLogin, WaitStrategy.CLICKABLE, "Login Button");
		//Thread.sleep(2000);
		return this;
	}
	
	public boolean checkEmailPresence() throws InterruptedException {
		checkPresence(textboxUsername, WaitStrategy.VISIBLE, "Email field");
		return true;
		
	}
	
	public boolean checkPasswordPresence() throws InterruptedException {
		checkPresence(forgetPassword, WaitStrategy.VISIBLE, "Password field");
		return true;
	}
	
	
	public boolean checkLoginButtonPresence() throws InterruptedException {
		checkPresence(buttonLogin, WaitStrategy.VISIBLE, "Login Button");
		return true;
	}
	
	
	public boolean checkForgotPasswordPresence() throws InterruptedException {
		checkPresence(buttonLogin, WaitStrategy.VISIBLE, "ForgotPassword Link");
		return true;
	}
	
	
	
	public LoginPage clickContinueBtn() {
		doClick(continueButton, WaitStrategy.CLICKABLE, "Continue Button");
		return this;
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		doClick(subscrptionSearch, WaitStrategy.CLICKABLE, "Subscription Search");
		doSelectDropdownValue(subscriptionDropdwn,subscription,WaitStrategy.VISIBLE,"Subscription Select");
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
}