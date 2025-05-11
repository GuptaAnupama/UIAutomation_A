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
	private final By unSignedUserErrMsgA = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By successEmailMsg = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By subscrptionSearch = By.xpath("//span[@title='Integration']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	private final By invalidUsername = By.xpath("//div[@class='ant-modal-confirm-content']");
	private final By okButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'OK')]");
	
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public LoginPage enterUsername(String username) throws InterruptedException {
		doInput(textboxUsername, username, WaitStrategy.PRESENCE, "Username");
		return this;
	}
	
	public LoginPage enterPassword(String password) throws InterruptedException {
		doInput(textboxPassword, DecodeUtils.getDecodedString(password), WaitStrategy.PRESENCE, "Password");
		return this;
	}
	
	public LoginPage clickLoginBtn() throws InterruptedException {
		doFluentClick(buttonLogin, "Login Button");
		return this;
	}
	
	public boolean checkEmailPresence() throws InterruptedException {
		boolean b = checkFluentVisibilty(textboxUsername,"Email field");
		return b;
		
	}
	
	public boolean checkPasswordPresence() throws InterruptedException {
		boolean b = checkFluentVisibilty(forgetPassword,"Password field");
		return b;
	}
	
	
	public boolean checkLoginButtonPresence() throws InterruptedException {
		boolean b = checkFluentVisibilty(buttonLogin,"Login Button");
		return b;
	}
	
	
	public boolean checkForgotPasswordPresence() throws InterruptedException {
		checkPresence(forgetPassword, WaitStrategy.VISIBLE, "ForgotPassword Link");
		boolean b = checkFluentVisibilty(forgetPassword,"ForgotPassword Link");
		return b;
	}
	
	public LoginPage clickForgotPasswordLink() {
		checkFluentVisibilty(forgetPassword,"ForgotPassword Link");
		doFluentClick(forgetPassword, "ForgotPassword Link");
		return this;
	}
	
	public void clickContinueBtn() throws InterruptedException {
		checkFluentVisibilty(continueButton,"Continue Button");
		doFluentClick(continueButton, "Continue Button");
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		doClick(subscrptionSearch, WaitStrategy.CLICKABLE, "Subscription Search");
		doSelectFromDropdownList(subscriptionDropdwn,subscription,WaitStrategy.CLICKABLE,"Subscription Select");
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
	
		
	public String errorMsgUserNotSigned() throws InterruptedException {
		checkFluentVisibilty(unSignedUserErrMsgA,"Message");
		return fetchText(unSignedUserErrMsgA, WaitStrategy.VISIBLE, "Error Message - User not signed up");
	}
	
	
	public String errorMsgUserNotExist() throws InterruptedException {
		checkFluentVisibilty(unSignedUserErrMsgB,"Message");
		return fetchText(unSignedUserErrMsgB, WaitStrategy.VISIBLE, "Error Message - User does not exists");
	}
	
	
	public String successMsg() throws InterruptedException {
		checkFluentVisibilty(successEmailMsg,"Message");
		return fetchText(successEmailMsg, WaitStrategy.VISIBLE, "An email with a link to reset your password, has been sent");
	}
	
	
	public String loginPageLabel() throws InterruptedException {
		return fetchText(loginLabel, WaitStrategy.VISIBLE, "Login Label");
	}
	
	public String errorMsgInvalidUsername() throws InterruptedException {
		checkFluentVisibilty(invalidUsername,"Message");
		doFluentClick(okButton,"Ok button is clicked");
		return fetchText(invalidUsername, WaitStrategy.VISIBLE, "Error Message - Invalid username");
	}
	
	
	
}