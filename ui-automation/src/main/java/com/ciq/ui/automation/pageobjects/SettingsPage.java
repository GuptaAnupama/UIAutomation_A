package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.microsoft.playwright.Locator;

public final class SettingsPage extends BasePage {
	
	 private final String randomEmail = generateEmail();
	 private final String randomLastName = randomName(4);
	 private final String nameOfCompany = randomValues();
	 
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final String inviteUserButton = "//button[@title='Invite User']//span[contains(text(),'Invite User')]";
	private final String userCompanySearch = "//div[contains(@class,'ant-select-show-search') and @data-testid='company-select']";
	//private final String userCompanyDropdwn   = "//div[@class='ant-select-item-option-content']";
	private final String userFirstName = "//input[@data-testid='input-firstName' and @id='first_name']";
    private final String userLastName = "//input[@data-testid='input-lastName' and @id='last_name']";
    private final String userEmail = "//input[@data-testid='input-email' and @id='email']";
    private final String SendInvite = "//button[@form='inviteUserForm' or @class='ant-btn ant-btn-primary' and @data-testid='send-invite-button']"; 
    private final String projectRoleSearch = "//div[contains(@class,'ant-select-in-form-item') and @data-testid='project-role-select']";
    private final String projectRoleDropdwn   = "//div[@id='project_role_id_list']/following::div[@class='ant-select-item-option-content']";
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
    private final String RoleDropdown = "//div[@data-testid='company-type-form-item']//child::div[@class='ant-form-item-control-input-content']";
    private final String RoleDropdownOptions = "//div[@id='companies_0_company_type_list']//following::div[@class='ant-select-item-option-content']";
    
    private final String moduleSettingsTab = "//div[@class='ant-tabs-tab-btn' and contains(text(),'Module Settings')]";
    private final String submittalsTab = "//div[@class='ant-tabs-tab-btn' and contains(text(),'Submittals')]";
    private final String milestoneActionsTab = "//div[contains(@class,'ant-tabs-tab')]//span[contains(text(),'Milestone Actions')]";
    private final String renameFieldsTab = "//div[contains(@class,'ant-tabs-tab')]//span[contains(text(),'Rename Fields')]";
    private final String riskTab = "//div[contains(@class,'ant-tabs-tab')]//span[contains(text(),'Risk Threshold')]";
    private final String submittalNumberingTab = "//div[contains(@class,'ant-tabs-tab')]//span[contains(text(),'Submittal Numbering')]";
    private final String dateBlockDurationTabHeader = "//div[contains(text(),'Dateblock Duration')]";
    private final String editButton = "//button[contains(@data-testid,'edit') and @type='button']";
    private final String prepDurationTextBox = "//input[@data-testid='submittal-dateblock-duration-input-SC Submittal Prep' and @type='text']";
    private final String saveButton = "//button[contains(@data-testid,'save') and @type='submit']";
    private final String successMessage = "//div[@class='ant-message-custom-content ant-message-success']";
    private final String milestoneActionsTabHeader = "//div[contains(text(),'Milestone Actions')]";
    private final String submittedBySCMilestoneAction = "//textarea[@data-testid='milestone-actions-name-input-1']";
    private final String renameFieldsTabHeader = "//div[contains(text(),'Rename Fields')]";
    private final String submittalIDField = "//input[@data-testid='rename-fields-settings-input-itemsubmittal_id' and @type='text']";
    private final String riskTabHeader = "//div[contains(text(),'Risk Threshold')]";
    private final String highRiskField = "//input[@data-testid='high-risk-threshold' and @type='text']";
    private final String submittalNumberingTabHeader = "//div[contains(text(),'Submittal Numbering')]";
    private final String submittalSpecRadioButton = "//input[@class='ant-radio-input' and @value='%s']";
    
    private final String materialsTab = "//div[@class='ant-tabs-tab-btn' and contains(text(),'Materials')]";
    private final String materialTemplateTabHeader = "//div[contains(@class,'flex text-ciq-gray')]";
    private final String materialIDField = "//input[@data-testid='rename-fields-settings-input-itemmaterial_id' and @type='text']";
    private final String madeToOrderTemplateButton = "//button[@data-testid='index-button-feature-template-name' and contains(text(),'Made-to-order')]";
    private final String madeToStockTemplateButton = "//button[@data-testid='index-button-feature-template-name' and contains(text(),'Made-to-stock')]";
    private final String editOrderDuration = "//div[@class='pb-5 shrink-0 flex-col relative'][1]//div[@class='w-full flex justify-end']//span[@data-testid='btn-edit']";
    private final String orderDurationTextBox = "//input[@class='text-edit-offset' and @data-testid='input-name']";
    private final String saveOrderDuration = "//button[@data-testid='button-submit']//span[@class='anticon anticon-check']";
    private final String saveMaterialTemplate = "//button[@data-testid='index-button-save' and @type='button']";
    private final String deleteOnsiteStorageIcon = "//span[contains(@class,'anticon anticon-delete cursor-pointer px-1')]";
    private final String yesModalButton = "//div[@class='ant-modal-confirm-btns']//button[@class='ant-btn ant-btn-primary w-24']";
    private final String addOnsiteStorageIcon = "//div[@class='flex items-center ']//span[contains(@class,'anticon anticon-plus cursor-pointer')]";
    private final String offsetName = "//input[@id='OffsetName' and @type='text']";
    private final String offsetDuration = "//input[@id='duration' and @type='text']";
    private final String addModalButton = "//button[@data-testid='index-button-add']";
    
    
    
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
    	page.waitForTimeout(1000);
    	doClick(companyNameDropdown, "Company dropdown");
    	isElementVisible(addNewCompany);
    	doClick(addNewCompany, "New company button");
    	doInputWithClear(companyName, nameOfCompany , "Company name entered");
    	doInputWithClear(firstName, "Ragini" , "Contact First name entered");
    	doInputWithClear(lastName, "One" , "Contact Last name entered");
    	doClick(createCompanyButton, "Add Company Button clicked");
    	page.waitForTimeout(3000);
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
    	waitForElementVisible(companyLogName,40000);
    	return getText(companyLogName);	    	
    }
    
    public String inviteUserToProject(String companyDropdownOption, String roleDropdownOption) {
    	isElementVisible(inviteUserButton);
    	doClick(inviteUserButton, "Invite user button clicked");
    	page.waitForTimeout(5000);
    	//doClick(userCompanySearch, "User company Search");
    	selectDropdownOptionWithText(userCompanySearch, companyDropdownOption, "User company Select");
    	page.waitForTimeout(1000);
    	doInputWithClear(userFirstName, "Ragini" , "User First name entered");
    	doInputWithClear(userLastName, randomLastName , "User Last name entered");
    	doInputWithClear(userEmail, randomEmail, "User email entered");
    	doClick(projectRoleSearch, "User role Search");
    	page.waitForTimeout(1000);
    	selectDropdownOption(projectRoleDropdwn, roleDropdownOption, "User Role Select");
    	page.waitForTimeout(500);
    	doClick(SendInvite, "Send Invite Button clicked");
    	waitForElementVisible(successMessage,40000);
    	refreshPage();
    	return randomEmail;
    }

    public String searchUser(String userName) {
    	page.waitForTimeout(3000);
    	isElementVisible(searchUser);
    	doInputWithClear(searchUser, userName, "Search User");
    	waitForElementVisible(userEmailLog,40000);
    	return getText(userEmailLog);	    	
    }
    
    public String changeSubmittalDefaultDuration(String duration) {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(submittalsTab, "Submittals Tab is clicked");
    	isElementVisible(dateBlockDurationTabHeader);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(prepDurationTextBox, duration , "SC prep Duration is entered");
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }

    public String changeSubmittalMilestoneAction(String text) {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(submittalsTab, "Submittals Tab is clicked");
    	isElementVisible(milestoneActionsTab);
    	doClick(milestoneActionsTab, "MilestoneActions Tab is clicked");
    	page.waitForTimeout(2000);
    	isElementVisible(milestoneActionsTabHeader);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(submittedBySCMilestoneAction, text , "Submitted by SC milestone action is entered");
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }

    public String renameSubmittalFields(String text) {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(submittalsTab, "Submittals Tab is clicked");
    	isElementVisible(renameFieldsTab);
    	doClick(renameFieldsTab, "Rename Fields Tab is clicked");
    	page.waitForTimeout(2000);
    	isElementVisible(renameFieldsTabHeader);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(submittalIDField, text , "ID is entered");
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }
	
    public String changeSubmittalRiskThreshold(String text) {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(submittalsTab, "Submittals Tab is clicked");
    	isElementVisible(riskTab);
    	doClick(riskTab, "Risk Tab is clicked");
    	page.waitForTimeout(2000);
    	isElementVisible(riskTabHeader);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(highRiskField, text , "ID is entered");
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }
    
    public String changeSubmittalnumbering(String value) {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(submittalsTab, "Submittals Tab is clicked");
    	isElementVisible(submittalNumberingTab);
    	doClick(submittalNumberingTab, "Submittal Numbering Tab is clicked");
    	page.waitForTimeout(2000);
    	isElementVisible(submittalNumberingTabHeader);
    	isElementVisible(editButton);
    	doClick(editButton, "Edit button is clicked");
    	String dynamicLocator = String.format(submittalSpecRadioButton, value);
        Locator radio = page.locator(dynamicLocator);
        radio.click();
        isElementVisible(saveButton);
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }
    
    public String changeDefaultMaterialTemplate() {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(materialsTab, "Materials Tab is clicked");
    	page.waitForTimeout(1000);
    	isElementVisible(materialTemplateTabHeader);
    	page.waitForTimeout(500);
    	Locator currentDefaultRow = page.locator("//span[contains(@class,'ant-tag') and normalize-space()='Default']");
    	String currentDefaultTemplate = currentDefaultRow.locator("xpath=.//button[@data-testid='index-button-feature-template-name']").innerText().trim();
    	
    	page.waitForTimeout(500);
    	System.out.println(currentDefaultTemplate);
    	Locator allRows = page.locator("//div[@class='ag-center-cols-container']//div[@role='row']");
        Locator targetRow = null;
        page.waitForTimeout(500);
        for (int i = 0; i < allRows.count(); i++) {
            Locator row = allRows.nth(i);
            if (row.locator(".//span[contains(@class,'ant-tag') and normalize-space()='Default']").count() == 0) {
                targetRow = row;
                break;
            }
        }
        targetRow.locator(".//div[@col-id='default']//input[@type='radio']").click();
        waitForElementVisible(successMessage,40000);
        return getText(successMessage);	
    }	
    	
    public String renameMaterialFields(String text) {
    	isElementVisible(moduleSettingsTab);
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	isElementVisible(materialsTab);
    	doClick(materialsTab, "Submittals Tab is clicked");
    	isElementVisible(renameFieldsTab);
    	doClick(renameFieldsTab, "Rename Fields Tab is clicked");
    	//page.waitForTimeout(2000);
    	isElementVisible(renameFieldsTabHeader);
    	isElementVisible(editButton);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(materialIDField, text , "ID is entered");
    	isElementVisible(saveButton);
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }
    
    public String changeMaterialRiskThreshold(String text) {
    	isElementVisible(moduleSettingsTab);
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	isElementVisible(materialsTab);
    	doClick(materialsTab, "Submittals Tab is clicked");
    	isElementVisible(riskTab);
    	doClick(riskTab, "Risk Tab is clicked");
    	//page.waitForTimeout(2000);
    	isElementVisible(riskTabHeader);
    	isElementVisible(editButton);
    	doClick(editButton, "Edit button is clicked");
    	doInputWithClear(highRiskField, text , "ID is entered");
    	isElementVisible(saveButton);
    	doClick(saveButton, "Save button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);	
    }
    
    public String changeMaterialMilestoneDuration() {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	doClick(materialsTab, "Materials Tab is clicked");
    	//page.waitForTimeout(1000);
    	waitForElementVisible(materialTemplateTabHeader,40000);
    	//page.waitForTimeout(500);
    	waitForElementVisible(madeToOrderTemplateButton,40000);
    	doClick(madeToOrderTemplateButton, "Materials template name button is clicked");
    	waitForElementVisible(editButton,40000);
    	doClick(editButton, "Edit button is clicked");
    	//page.waitForTimeout(500);
    	waitForElementVisible(editOrderDuration,40000);
    	doClick(editOrderDuration, "Edit duration is clicked");
    	setRandomValue1To20Different(orderDurationTextBox);
    	isElementVisible(saveOrderDuration);
    	doClick(saveOrderDuration, "Save duration is clicked");
    	isElementVisible(saveMaterialTemplate);
    	doClick(saveMaterialTemplate, "Save Material Template button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);
    }
    
    public String deleteOnsiteStorageMilestone() {
    	doClick(moduleSettingsTab, "Module settings Tab is clicked");
    	page.waitForURL(url->url.contains("settings/modules"));
    	doClick(materialsTab, "Materials Tab is clicked");
    	page.waitForURL(url->url.contains("settings/modules/materials"));
    	waitForElementVisible(madeToStockTemplateButton,40000);
    	doClick(madeToStockTemplateButton, "Materials template name button is clicked");
    	isElementVisible(materialTemplateTabHeader);
    	isElementVisible(editButton);
    	doClick(editButton, "Edit button is clicked");
    	waitForElementVisible(deleteOnsiteStorageIcon,40000);
    	scrollIntoView(deleteOnsiteStorageIcon);
    	doClick(deleteOnsiteStorageIcon, "Delete Onsite storage button is clicked");
    	isElementVisible(yesModalButton);
    	doClick(yesModalButton, "Save duration is clicked");
    	isElementVisible(saveMaterialTemplate);
    	doClick(saveMaterialTemplate, "Save Material Template button is clicked");
    	waitForElementVisible(successMessage,40000);
    	return getText(successMessage);
    }
    
    public boolean addOnsiteStorageMilestone() {
    	waitForElementVisible(editButton,40000);
    	doClick(editButton, "Edit button is clicked");
    	scrollIntoView(addOnsiteStorageIcon);
    	waitForElementVisible(addOnsiteStorageIcon,40000);
    	doClick(addOnsiteStorageIcon, "Add Onsite storage button is clicked");
    	doInputWithClear(offsetName, "Onsite Storage" , "Offset name is entered");
    	doInputWithClear(offsetDuration, "5" , "Offset duration is entered");
    	isElementVisible(addModalButton);
    	doClick(addModalButton, "Add button is clicked");
    	isElementVisible(saveMaterialTemplate);
    	doClick(saveMaterialTemplate, "Save Material Template button is clicked");
    	return waitForElementVisible(successMessage,40000);
    }
}