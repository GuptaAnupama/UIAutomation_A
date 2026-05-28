package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.utils.WaitUtils;
import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.utils.DecodeUtils;
import com.microsoft.playwright.Page;

public final class LoginPage extends BasePage {
	
	private final Page page;

    // ============================================= PAGE LOCATORS =========================================== //

    private final String textboxUsername = "//input[@placeholder='Enter Email' and @id='email']";
    private final String textboxPassword = "//input[@placeholder='Enter Password' and @id='password']";
    private final String buttonLogin = "//button[@type='submit']//span[text()='Login']";
    private final String buttonSubmit = "//button[@type='submit']//span[text()='Submit']";
    private final String forgetPassword = "text=Forgot password?";
    private final String loginLabel = "//h3[contains(text(),'Login')]";
    private final String unSignedUserErrMsgB = "//*[contains(text(),'User does not exist')]";
    private final String unSignedUserErrMsgA = "//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]";
    private final String successEmailMsg = "//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]";
    private final String subscrptionSearch = "//label[@title='Choose a subscription']//following::div[@class='ant-form-item-control-input']";
    private final String subscrptionTitle = "//label[@title='Choose a subscription']";
    private final String subscriptionDropdwn = "//div[contains(@class,'rc-virtual-list-holder')]//child::div[contains(@class,'ant-select-item-option-content')]";
    private final String invalidUsername = "//div[@class='ant-modal-confirm-content']";
    private final String okButton = "//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'OK')]";
    private final String invalidCredentials = "//div[@class='ant-alert-content']/div[@class='ant-alert-message']";

    // ============================================= CONSTRUCTOR =========================================== //

    public LoginPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

    // ============================================= PAGE METHODS =========================================== //

    public LoginPage enterUsername(String username) {
    	WaitUtils.waitForElementVisible(page, textboxUsername);
    	doInputWithClear(textboxUsername, username, "Username");
        return this;
    }

    public LoginPage enterPassword(String password) {
    	WaitUtils.waitForElementVisible(page, textboxPassword);
    	doInputWithClear(textboxPassword, DecodeUtils.getDecodedString(password), "Password");
    	//doInputWithClear(textboxPassword, password, "Password");
        return this;
    }

    public LoginPage clickLoginBtn() {
    	WaitUtils.waitForElementVisible(page, buttonLogin);
    	doClick(buttonLogin, "Login Button");
        return this;
    }
    
    public LoginPage doLogin(String username, String password, String subscription) {
    	waitForElementVisible(textboxUsername,10000);
    	doInputWithClear(textboxUsername, username, "Username");
    	doClickByRoleAndText("Continue", "Continue Button");
    	isElementVisible(textboxPassword);
    	doInputWithClear(textboxPassword, DecodeUtils.getDecodedString(password), "Password");
    	isElementVisible(buttonLogin);
    	doClick(buttonLogin, "Login Button");
    	isElementVisible(subscrptionTitle);
    	doClick(subscrptionSearch, "Subscription Search");
        selectDropdownOption(subscriptionDropdwn, subscription, "Subscription Select");
        WaitUtils.waitForLoader(page);
        return this;
    }
    
    public LoginPage clickSubmitBtn() {
    	WaitUtils.waitForElementVisible(page, buttonSubmit);
    	doClick(buttonSubmit, "Submit Button");
    	return this;
    }
    
    public boolean checkEmailPresence() {
        return isElementVisible(textboxUsername);
    }

    public boolean checkPasswordPresence() {
        return isElementVisible(textboxPassword);
    }

    public boolean checkLoginButtonPresence() {
        return isElementVisible(buttonLogin);
    }

    public boolean checkForgotPasswordPresence() {
        return isElementVisible(forgetPassword);
    }

    public LoginPage clickForgotPasswordLink() {
    	WaitUtils.waitForElementVisible(page, forgetPassword);
        doClick(forgetPassword, "Forgot Password Link");
        return this;
    }

    public void clickContinueBtn() {
    	doClickByRoleAndText("Continue", "Continue Button");
    }

    public LoginPage selectSubscription(String subscription) {
    	WaitUtils.waitForElementVisible(page, subscrptionSearch);
        doClick(subscrptionSearch, "Subscription Search");
        selectDropdownOption(subscriptionDropdwn, subscription, "Subscription Select");
        return this;
    }

    public String getTitle() {
        return page.title();
    }

    public String errorMsgUserNotSigned() {
        return getText(unSignedUserErrMsgA);
    }

    public String errorMsgUserNotExist() {
        return getText(unSignedUserErrMsgB);
    }

    public String successMsg() {
        return getText(successEmailMsg);
    }

    public String loginPageLabel() {
    	WaitUtils.waitForElementVisible(page, loginLabel);
        return getText(loginLabel);
    }

    public String errorMsgInvalidUsername() {
    	isElementVisible(invalidUsername);
        String msg = getText(invalidUsername);
        doClick(okButton, "OK Button");
        return msg;
    }
    
    public String errorMsgInvalidCredentials() {
    	isElementVisible(invalidCredentials);
        String msg = getText(invalidCredentials);
        return msg;
    }
}