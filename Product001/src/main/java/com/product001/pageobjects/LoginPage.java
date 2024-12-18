package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.DecodeUtils;

public final class LoginPage extends BasePage {
	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	private final By textboxUsername = By.id("email");
	private final By textboxPassword = By.id("password");
	private final By buttonLogin = By.xpath("//button[@type='submit']");
	private final By forgetPassword = By.linkText("Forgot password?");
	private final By loginLabel = By.xpath("//h3[contains(text(),'Login')]");
	private final By unSignedUserErrMsgB = By.xpath("//*[contains(text(),'User does not exist')]");
	private final By unSignedUserErrMsgA = By.xpath("//*[contains(text(),'User not signed up. Please setup account using the link sent to your email')]");
	private final By successEmailMsg = By.xpath("//*[contains(text(),'An email with a link to reset your password, has b')]");
	private final By subscrptionSearch = By.xpath("//span[@title='Integration']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	private final By invalidUsername = By.xpath("//div[@class='ant-modal-confirm-content']");
	private final By invalidPassword = By.xpath("//div[@class='ant-modal-confirm-content']");
	
	
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public LoginPage enterUsername(String username) throws InterruptedException {
		doInput(textboxUsername, username, WaitStrategy.PRESENCE, "Username");
		return this;
	}
	
	public LoginPage enterPassword(String password) throws InterruptedException {
		doInput(textboxPassword, DecodeUtils.getDecodedString(password), WaitStrategy.PRESENCE, "Password");
		//doInput(textboxPassword, password, WaitStrategy.PRESENCE, "Password");
		return this;
	}
	
	public LoginPage clickLoginBtn() throws InterruptedException {
		doClick(buttonLogin, WaitStrategy.CLICKABLE, "Login Button");
		Thread.sleep(2000);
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
		checkPresence(forgetPassword, WaitStrategy.VISIBLE, "ForgotPassword Link");
		return true;
	}
	
	public LoginPage clickForgotPasswordLink() {
		doClick(forgetPassword, WaitStrategy.CLICKABLE, "ForgotPassword Link");
		return this;
	}
	
	public void clickContinueBtn() throws InterruptedException {
		doClick(continueButton, WaitStrategy.CLICKABLE, "Continue Button");
		Thread.sleep(2000);
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		doClick(subscrptionSearch, WaitStrategy.CLICKABLE, "Subscription Search");
		Thread.sleep(1000);
		doSelectFromDropdownList(subscriptionDropdwn,subscription,WaitStrategy.VISIBLE,"Subscription Select");
		Thread.sleep(1000);
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
	
		
	public String errorMsgUserNotSigned() throws InterruptedException {
		return fetchText(unSignedUserErrMsgA, WaitStrategy.PRESENCE, "Error Message - User not signed up");
	}
	
	
	public String errorMsgUserNotExist() throws InterruptedException {
		return fetchText(unSignedUserErrMsgB, WaitStrategy.PRESENCE, "Error Message - User does not exists");
	}
	
	
	public String successMsg() throws InterruptedException {
		return fetchText(successEmailMsg, WaitStrategy.VISIBLE, "An email with a link to reset your password, has been sent");
	}
	
	
	public String loginPageLabel() throws InterruptedException {
		return fetchText(loginLabel, WaitStrategy.VISIBLE, "Login Label");
	}
	
	public String errorMsgInvalidUsername() throws InterruptedException {
		return fetchText(invalidUsername, WaitStrategy.VISIBLE, "Error Message - Invalid username");
	}
	
	
	public String errorMsgInvalidPassword() throws InterruptedException {
		return fetchText(invalidPassword, WaitStrategy.VISIBLE, "Error Message - Invalid Password");
	}
	
	
}