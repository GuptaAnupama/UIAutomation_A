package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.Utils.DecodeUtils;
import com.product001.enums.WaitStrategy;

public final class LoginPage extends BasePage {
	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	private final By textboxUsername = By.id("email");
	private final By textboxPassword = By.id("password");
	private final By buttonLogin = By.xpath("//button[@type='submit']");
	private final By forgetPassword = By.linkText("Forgot password?");
	private final By loginLabel = By.xpath("//h3[contains(text(),'Login')]");
	private final By unSignedUserErrMsgB = By.xpath("//*[contains(text(),'User does not exist')]");
	private final By unSignedUserErrMsgA = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By successEmailMsg = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By subscrptionSearch = By.xpath("//label[@title='Choose a subscription']//following::div[@class='ant-form-item-control-input']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	//private final By continueButton = By.xpath("//button[@type='submit'][@class='ant-btn ant-btn-default w-full']");
	private final By invalidUsername = By.xpath("//div[@class='ant-modal-confirm-content']");
	private final By okButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'OK')]");
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public LoginPage enterUsername(String username) throws InterruptedException {
		doInputWithClear(textboxUsername, username, WaitStrategy.PRESENCE, "Username");
		return this;
	}
	
	public LoginPage enterPassword(String password) throws InterruptedException {
		doInputWithClear(textboxPassword, DecodeUtils.getDecodedString(password), WaitStrategy.PRESENCE, "Password");
		//doInputWithClear(textboxPassword, password, WaitStrategy.PRESENCE, "Password");
		return this;
	}
	
	public LoginPage clickLoginBtn() throws InterruptedException {
		doFluentClick(buttonLogin, "Login Button");
		return this;
	}
	
	public boolean checkEmailPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(textboxUsername,"Email field");
		return b;		
	}
	
	public boolean checkPasswordPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(forgetPassword,"Password field");
		return b;
	}
		
	public boolean checkLoginButtonPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(buttonLogin,"Login Button");
		return b;
	}
		
	public boolean checkForgotPasswordPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(forgetPassword,"ForgotPassword Link");
		return b;
	}
	
	public LoginPage clickForgotPasswordLink() {
		checkFluentElementDisplay(forgetPassword,"ForgotPassword Link");
		doFluentClick(forgetPassword, "ForgotPassword Link");
		return this;
	}
	
	public void clickContinueBtn() throws InterruptedException {
		checkFluentElementDisplay(continueButton,"Continue Button");
		doFluentClick(continueButton, "Continue Button");
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		checkFluentElementDisplay(continueButton,"Continue Button");
		doFluentClick(subscrptionSearch, "Subscription Search");
		doSelectFromDropdownWithBreak(subscriptionDropdwn,subscription,WaitStrategy.CLICKABLE,"Subscription Select");
		//doFluentClick(subscriptionIntegration, "Subscription Search");
		checkFluentElementDisplay(continueButton,"Continue Button");
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
			
	public String errorMsgUserNotSigned() throws InterruptedException {
		checkFluentElementDisplay(unSignedUserErrMsgA,"Message");
		return fetchText(unSignedUserErrMsgA, WaitStrategy.VISIBLE, "Error Message - User not signed up");
	}
	
	public String errorMsgUserNotExist() throws InterruptedException {
		checkFluentElementDisplay(unSignedUserErrMsgB,"Message");
		return fetchText(unSignedUserErrMsgB, WaitStrategy.VISIBLE, "Error Message - User does not exists");
	}
		
	public String successMsg() throws InterruptedException {
		checkFluentElementDisplay(successEmailMsg,"Message");
		return fetchText(successEmailMsg, WaitStrategy.VISIBLE, "An email with a link to reset your password, has been sent");
	}
		
	public String loginPageLabel() throws InterruptedException {
		return fetchText(loginLabel, WaitStrategy.VISIBLE, "Login Label");
	}
	
	public String errorMsgInvalidUsername() throws InterruptedException {
		checkFluentElementDisplay(invalidUsername,"Message");
		doFluentClick(okButton,"Ok button is clicked");
		return fetchText(invalidUsername, WaitStrategy.VISIBLE, "Error Message - Invalid username");
	}
	
	
	
}