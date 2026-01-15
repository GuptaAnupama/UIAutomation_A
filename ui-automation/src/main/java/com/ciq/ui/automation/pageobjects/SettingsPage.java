package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;

public final class SettingsPage extends BasePage {
	
	 private final String randomEmail = generateEmail();
	 private final String randomLastName = randomName(4);
	 
	 
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final String inviteUserButton = "//button[@title='Invite User']//span[contains(text(),'Invite User')]";
	private final String userCompanySearch = "//div[contains(@class,'ant-select-show-search') and @data-testid='company-select']";
	private final String userCompanyDropdwn   = "//div[@class='ant-select-item-option-content']";
	private final String userFirstName = "//input[@data-testid='input-firstName' and @id='first_name']";
    private final String userLastName = "//input[@data-testid='input-lastName' and @id='last_name']";
    private final String userEmail = "//input[@data-testid='input-email' and @id='email']";
    private final String SendInvite = "//button[@form='inviteUserForm' or @class='ant-btn ant-btn-primary' and @data-testid='send-invite-button']"; 
    private final String projectRoleSearch = "//div[contains(@class,'ant-select-in-form-item') and @data-testid='project-role-select']";
    private final String projectRoleDropdwn   = "//div[@class='ant-select-item-option-content']";
    private final String searchUser = "//input[@type='text' and @data-testid='ciq-ag-search-input' or @placeholder='Search Users']";
    private final String userEmailLog = "//div[@data-testid='user.email' and contains(@class,'truncated-text-container truncate max-w-full w-full ')]";
	
// ============================================= CONSTRUCTOR =========================================== //
	  
    public SettingsPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

//============================================= PAGE LOCATORS ===========================================// 

	    public String InviteUserToProject() {
	    	isElementVisible(inviteUserButton);
	    	doClick(inviteUserButton, "Invite user button clicked");
	    	page.waitForTimeout(2000);
	        doClick(userCompanySearch, "User company Search");
	        selectDropdownOption(userCompanyDropdwn, "Architect Inc", "User company Select");
	        page.waitForTimeout(500);
	        doInputWithClear(userFirstName, "Ragini" , "User First name entered");
	    	doInputWithClear(userLastName, randomLastName , "User Last name entered");
	    	doInputWithClear(userEmail, randomEmail, "User email entered");
	    	doClick(projectRoleSearch, "User role Search");
	        selectDropdownOption(projectRoleDropdwn, "SC Project Admin/Manager/Engineer", "User Role Select");
	        page.waitForTimeout(500);
	        doClick(SendInvite, "Send Invite Button clicked");
	    	return randomEmail;
	    }

	    public String searchUser(String userName) {
	    	page.waitForTimeout(1000);
	    	isElementVisible(searchUser);
	    	doInputWithClear(searchUser, userName, "Search User");
	    	page.waitForTimeout(1000);
	    	return getText(userEmailLog);	    	
	    }
	    

	    
}