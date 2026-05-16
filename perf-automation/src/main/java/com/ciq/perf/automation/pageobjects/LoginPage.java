package com.ciq.perf.automation.pageobjects;

import com.ciq.perf.automation.pageobjects.LoginPage;
import com.ciq.perf.automation.utils.WaitUtils;
import com.ciq.perf.automation.driver.PlaywrightManager;
import com.microsoft.playwright.Page;

public final class LoginPage extends BasePage {
	
	private final Page page;

    // ============================================= PAGE LOCATORS =========================================== //

    private final String textboxUsername = "#email";
    private final String textboxPassword = "#password";
    private final String buttonLogin = "//button[@type='submit']//span[text()='Login']";  
    private final String subscrptionSearch = "//label[@title='Choose a subscription']//following::div[@class='ant-form-item-control-input']";
    private final String subscriptionDropdwn = "//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[contains(@class,'ant-select-item-option-content')]";

    // ============================================= CONSTRUCTOR =========================================== //

    public LoginPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

    // ============================================= PAGE METHODS =========================================== //

    
    public LoginPage doLogin(String username, String password, String subscription) {
    	doInputWithClear(textboxUsername, username, "Username");
    	doClickByRoleAndText("Continue", "Continue Button");
    	doInputWithClear(textboxPassword, password, "Password");
    	doClick(buttonLogin, "Login Button");
    	doClick(subscrptionSearch, "Subscription Search");
        selectDropdownOption(subscriptionDropdwn, subscription, "Subscription Select");
    	//doClickByRoleAndText("Continue", "Continue Button");
        WaitUtils.waitForNetworkIdle(page);
        return this;
    }
    
    public void clickContinueBtn() {
    	doClickByRoleAndText("Continue", "Continue Button");
    }

    public LoginPage selectSubscription(String subscription) {
        doClick(subscrptionSearch, "Subscription Search");
        selectDropdownOption(subscriptionDropdwn, subscription, "Subscription Select");
        return this;
    }

}