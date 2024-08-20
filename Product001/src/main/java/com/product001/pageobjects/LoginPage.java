package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.DecodeUtils;

public final class LoginPage extends BasePage {
	
	private final By textboxUsername = By.id("email");
	private final By textboxPassword = By.id("password");
	private final By buttonLogin = By.xpath("//button[@type='submit']");
	private final By forgetPassword = By.linkText("Forgot password?");
	private final By loginLabel = By.xpath("//h3[@class='ant-typography mt-3']");
	private final By unSignedUserErrMsgB = By.xpath("//span[contains(text(),'User does not exist')]");
	private final By unSignedUserErrMsgA = By.xpath("//span[contains(text(),'User not signed up. Please setup account using the link sent to your email')]");
	private final By successEmailMsg = By.xpath("//span[contains(text(),'An email with a link to reset your password, has b')]");
	private final By subscrptionSearch = By.xpath("//span[@title='Integration']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	private final By invalidUsername = By.xpath("//div[@class='ant-modal-confirm-content']");
	private final By errorOKBtn = By.xpath("//span[normalize-space()='OK']");
	private final By invalidPassword = By.xpath("//div[@class='ant-modal-confirm-content']");
	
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
	
	public LoginPage clickContinueBtn() {
		doClick(continueButton, WaitStrategy.CLICKABLE, "Continue Button");
		return this;
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		doClick(subscrptionSearch, WaitStrategy.CLICKABLE, "Subscription Search");
		Thread.sleep(1000);
		doSelectDropdownValue(subscriptionDropdwn,subscription,WaitStrategy.VISIBLE,"Subscription Select");
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
	
		
	public String errorMsgUserNotSigned() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(unSignedUserErrMsgA, WaitStrategy.PRESENCE, "Error Message - User not signed up");
	}
	
	
	public String errorMsgUserNotExist() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(unSignedUserErrMsgB, WaitStrategy.PRESENCE, "Error Message - User does not exists");
	}
	
	
	public String successMsg() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(successEmailMsg, WaitStrategy.VISIBLE, "An email with a link to reset your password, has been sent");
	}
	
	
	public String loginPageLabel() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(loginLabel, WaitStrategy.VISIBLE, "Login Label");
	}
	
	public String errorMsgInvalidUsername() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(invalidUsername, WaitStrategy.VISIBLE, "Error Message - Invalid username");
	}
	
	
	public String errorMsgInvalidPassword() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(invalidPassword, WaitStrategy.VISIBLE, "Error Message - Invalid Password");
	}
	
	
}