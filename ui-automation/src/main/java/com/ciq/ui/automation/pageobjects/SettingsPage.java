package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;

public final class SettingsPage extends BasePage {
	
	 private final String randomEmail = generateEmail();
	 private final String randomLastName = randomName(4);
	 private final String nameOfCompany = randomValues();
	 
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
    private final String projectCompanyMenu = "//div[@class='ant-tabs-tab-btn' and text()='Project Companies']";
    private final String addCompanyButton = "//button[@title='Add Company' and @data-testid='index-button-add-company']";
    private final String addCompanieButton = "//button[@type='submit' and @data-testid='add-companies-button']";
    private final String companyNameDropdown = "//div[@data-testid='company-name-form-item']//child::div[@data-testid='company-name-select']";
    private final String addNewCompany = "//button[@data-testid='index-button-addnewcompany']";
    private final String companyName = "//input[@type='text' and @data-testid='company-name-input']";
    private final String firstName = "//input[@type='text' and @data-testid='company-poc-first-name-input' or @id='trade_partner_pocs_0_first_name']";
    private final String lastName = "//input[@type='text' and @data-testid='company-poc-last-name-input' or @id='trade_partner_pocs_0_last_name']";
    private final String createCompanyButton = "//button[@type='submit' and @data-testid='add-company-button']";
    private final String searchCompanies = "//input[@type='text' and @data-testid='ciq-ag-search-input' and @placeholder='Search Project Companies']";
    private final String companyLogName = "//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='subscription_vendor.name']";
    private final String RoleDropdown = "//div[@data-testid='company-type-select']";
    private final String RoleDropdownOptions = "//div[@id='companies_0_company_type_list']//following::div[@class='ant-select-item-option-content']";
    
// ============================================= CONSTRUCTOR =========================================== //
	  
    public SettingsPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

//============================================= PAGE LOCATORS ===========================================// 

    public void clickProjectCompanyMenu() {
    	doClick(projectCompanyMenu, "Project company menu");
    }
    
    public String clickAddCompanyButton(String roleDropdownOption) {
    	doClick(addCompanyButton, "Add company button");
    	isElementVisible(companyNameDropdown);
    	doClick(companyNameDropdown, "Company dropdown");
    	doClick(addNewCompany, "New company button");
    	doInputWithClear(companyName, nameOfCompany , "Company name entered");
    	doInputWithClear(firstName, "Ragini" , "Contact First name entered");
    	doInputWithClear(lastName, "One" , "Contact Last name entered");
    	doClick(createCompanyButton, "Add Company Button clicked");
    	page.waitForTimeout(1000);
    	doClick(RoleDropdown, "Company role dropdown clicked");
    	selectDropdownOption(RoleDropdownOptions,roleDropdownOption, "Select Company role");
    	page.waitForTimeout(500);
    	doClick(addCompanieButton, "Add Companies Button clicked");
		return nameOfCompany;
    }
    
    public String searchCompany(String companyName) {
    	page.waitForTimeout(1000);
    	isElementVisible(searchCompanies);
    	doInputWithClear(searchCompanies, nameOfCompany, "Search Company");
    	page.waitForTimeout(1000);
    	isElementVisible(companyLogName);
    	page.waitForTimeout(1000);
    	return getText(companyLogName);	    	
    }
    
    public String InviteUserToProject(String companyDropdownOption, String roleDropdownOption) {
    	isElementVisible(inviteUserButton);
    	doClick(inviteUserButton, "Invite user button clicked");
    	page.waitForTimeout(2000);
    	doClick(userCompanySearch, "User company Search");
    	selectDropdownOption(userCompanyDropdwn, companyDropdownOption, "User company Select");
    	page.waitForTimeout(500);
    	doInputWithClear(userFirstName, "Ragini" , "User First name entered");
    	doInputWithClear(userLastName, randomLastName , "User Last name entered");
    	doInputWithClear(userEmail, randomEmail, "User email entered");
    	doClick(projectRoleSearch, "User role Search");
    	selectDropdownOption(projectRoleDropdwn, roleDropdownOption, "User Role Select");
    	page.waitForTimeout(1000);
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