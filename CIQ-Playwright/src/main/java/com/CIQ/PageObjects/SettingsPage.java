package com.CIQ.PageObjects;

import com.CIQ.Driver.PlaywrightManager;

public final class SettingsPage extends BasePage {
	
	 private final String randomEmail = generateEmail();
	 private final String randomLastName = randomName(4);
	 
	 
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final String inviteUserButton = "//button[@title='Invite User']//span[contains(text(),'Invite User')]";
	private final String userCompanySearch = "//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String userCompanyDropdwn   = "//div[@class='font-medium' and contains(text(),'Submittals')]";

	
// ============================================= CONSTRUCTOR =========================================== //
	  
    public SettingsPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

//============================================= PAGE LOCATORS ===========================================// 

	    public String InviteUserToProject() {
	    	isElementVisible(inviteUserButton);
	    	doClick(inviteUserButton, "Invite user button clicked");
	        doClick(userCompanySearch, "User company Search");
	        selectDropdownOption(userCompanyDropdwn, "Architect Inc", "User company Select");

	    	return null;
	    }

	    

	    
}