package com.ciq.perf.automation.pageobjects;

import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.driver.PlaywrightManager;
import com.microsoft.playwright.Page;


public final class ProjectPage extends BasePage  {
	
	 private final Page page;
	    private final String nameOfProject = randomValues();
	    private final String randomEmail = generateEmail();
	    private final String randomLastName = randomName(4);

//============================================= PAGE LOCATORS =========================================== //

	    private final String userIcon = "//span[@class='ant-avatar ant-avatar-circle flex items-center justify-center']";
	    private final String logout = "//div[contains(text(),'Logout')]";
	    private final String usersMenu = "//a[@href='/users' and text()='Users']";
	    private final String subscriptionSettingsMenu = "//a[@href='/settings' and text()='Settings']";
	    private final String subscriptionModuleSettingsMenu = "text=Module Settings";
	    private final String companiesMenu = "//a[@href='/companies' and text()='Companies']";
	    private final String projectsMenu = "//a[@href='/projects' and text()='Projects']";
	    private final String settingsMenu = "//a[@href='/settings' and text()='Settings']";
	    private final String searchProjects = "//input[@placeholder='Search Projects']";
	    private final String addProjectButton = "//span[normalize-space()='Add Project']";
	    
	    private final String projectLogo = "//a[@data-testid='navbar-link-project-logo']//div[@class = 'truncated-text-container truncate max-w-full w-full ']";
	    private final String projectName = "#name";
	    private final String projectDetails = "#details";
	    private final String projectNumber = "#number";
	    private final String managementMode = "text=Submittal Management Mode";
	    private final String createProjectButton = "//button[@type='submit']";
	    private final String listOfProjects = "//a[@data-testid='index-link-project-submittal-list']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	    private final String deleteProjectIcon = "//span[@aria-label='delete']/*[@data-icon='delete']";
	    private final String deleteProjectButton = "//div[@class='ant-modal-body']//button[@class='ant-btn ant-btn-primary']";
	    private final String projectDeleteMessage = "//div[@class='ant-message-custom-content ant-message-success']";
	    private final String projectListing = "//a[@href='/projects']";
	    private final String timeZone = "//label[@title='Select Time Zone']//following::span[@class='ant-select-selection-item']";
	    private final String timeZoneValue = "//div[@class='rc-virtual-list-holder-inner']//div[@class='ant-select-item-option-content']//span[3]";
	    private final String integrationsTab = "//div[@class='ant-tabs-tab-btn' and contains(text(),'Integrations')]";
	    private final String addIntegrationButton = "//button[@class='ant-btn ant-btn-default']//span[contains(text(),'ADD INTEGRATION')]";
	    private final String integrationName = "#integrationName";
	    private final String sourceApplicationDropdown = "//label[@title='Source Application']//following::div[@class='ant-form-item-control-input']";
	    private final String accSourceIntegration = "//div[contains(@class,'ant-select-item ant-select-item-option' )and @label='Autodesk Construction Cloud']";
	    private final String nextButton = "//button[@type='submit']//span[contains(text(),'Next')]";
	    private final String accAPIintegrationMethod = "//div[contains(@class,'font-medium')]//preceding::span[@class='ant-radio-inner']//preceding::span[@class='ant-radio']";
	    private final String accUsername = "#userName";
	    private final String accPassword = "#password";
	    private final String accNextButton = "#verify_user_btn";
	    private final String accSignInButton = "#btnSubmit";
	    private final String accAllowButton = "#allow_btn";
	    private final String accAccountName = "#account_id";
	    private final String accProjectName = "#project_id";
	    private final String accNotificationRecipient = "#alert_email";
	    private final String accSaveButton = "//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Save')]";
	    private final String accIntegrationSuccessMessage = "//span[contains(text(),'Integration created successfully.')]";
	    private final String accIntegrationName = "//div[@class='space-x-1']//span";
	    private final String sourceApplication = "//div[@class='flex items-center space-x-2']//div[2]";
	    private final String accountName = "//span[@class='ag-cell-value' and contains(text(),'Constructiviq')]";
	    private final String projectACCName = "//span[@class='ag-cell-value' and contains(text(),'Blue Ridge Conclave')]";
	    private final String loginLabel = "//h3[contains(text(),'Login')]";

	    private final String searchUsers = "//input[@placeholder='Search Users']";
	    private final String userCompanyName = "//div[@col-id='company']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	    private final String companyInlineEdit = "//div[@col-id='company']//span[@aria-label='edit']";
	    private final String userCompanyList = "//div[@class='ant-select-item-option-content']";
	    private final String userCompanyYes = "//button[@class='ant-btn ant-btn-primary']//span[normalize-space()='Yes']";
	    private final String addCompanyButton = "//button[@class='ant-btn ant-btn-primary' and @data-testid='add-company-button']";
	    private final String companyName = "//input[@type='text' and @data-testid='company-name-input']";
	    private final String firstName = "//input[@type='text' and @data-testid='company-poc-first-name-input' or @id='trade_partner_pocs_0_first_name']";
	    private final String lastName = "//input[@type='text' and @data-testid='company-poc-last-name-input' or @id='trade_partner_pocs_0_last_name']";
	    private final String createCompanyButton = "//button[@type='submit' and @data-testid='add-company-button']";
	    
	    private final String searchCompanies = "//input[@type='text' and @data-testid='ciq-ag-search-input' or @placeholder='Search Companies']";
	    private final String companyLogName = "//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='name']";
	    private final String addUserButton = "//button[@title='Add User' and @class='ant-btn ant-btn-primary']";
	    private final String userFirstName = "//input[@data-testid='input-firstName' and @id='first_name']";
	    private final String userLastName = "//input[@data-testid='input-lastName' and @id='last_name']";
	    private final String userEmail = "//input[@data-testid='input-email' and @id='email']";
	    private final String SendInvite = "//button[@form='inviteSubscriptionUserForm' and @class='ant-btn ant-btn-primary']";
	    private final String searchUser = "//input[@type='text' and @data-testid='ciq-ag-search-input' or @placeholder='Search Users']";
	    private final String userEmailLog = "//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='email']";
	    private final String successMessage = "//div[@class='ant-message-custom-content ant-message-success']";
	   
//============================================= CONSTRUCTOR =========================================== //

	    public ProjectPage() {
	    	this.page = PlaywrightManager.getPage(); // thread-local
	    }

//============================================= PAGE METHODS =========================================== //

	    public boolean checkUserMenuPresence() {
	        return isElementVisible(usersMenu);
	    }

	    public boolean checkCompaniesMenuPresence() {
	        return isElementVisible(companiesMenu);
	    }

	    public boolean checkProjectMenuPresence() {
	        return isElementVisible(projectsMenu);
	    }

	    public boolean checkSettingsMenuPresence() {
	        return isElementVisible(settingsMenu);
	    }

	    public boolean checkProjectSearchPresence() {
	        return isElementVisible(searchProjects);
	    }

	    public boolean checkAddProjectBtnPresence() {
	        return isElementVisible(addProjectButton);
	    }

	    public String performNewProjectSearch() {
	    	doInputWithClear(searchProjects, nameOfProject, "Search Project");
	    	selectDropdownOption(listOfProjects, nameOfProject, "Project is present");
	        return nameOfProject;
	    }

	    public String performExistingProjectSearch(String project) {
	    	selectDropdownOption(listOfProjects, project, "Project is present");
	        return project;
	    }

	    public void clickUserMenu() {
	        doClick(usersMenu, "Users Menu");
	    }
	    
	    public void clickCompaniesMenu() {
	        doClick(companiesMenu, "Companies Menu");
	    }
	    	    
	    public void clickSubscritptionSettingsMenu() {
	        doClick(subscriptionSettingsMenu, "Subscription Settings Menu");
	    }

	    public void clickSubscritptionModuleSettingsMenu() {
	        doClick(subscriptionModuleSettingsMenu, "Subscription Module Settings Menu");
	    }

	    public String createProject(String submittalMode) throws InterruptedException {
	        doClick(addProjectButton, "Add Project Button");
	        page.waitForURL(url -> url.contains("new-project"));
	        doInputWithClear(projectName, nameOfProject, "Project Name");
	        doInputWithClear(projectDetails, "Test Project", "Project Details");
	        doInputWithClear(projectNumber,nameOfProject, "Project Number");
	        page.waitForTimeout(2000);
	        doClick(timeZone, "Time zone dropdown");
	        selectDropdownOption(timeZoneValue,"Alaska Time", "Select Alaska Time");
	        scrollIntoView(managementMode);
	        doClickRadioButton(submittalMode, "Submittal Management Mode");
	        doClick(createProjectButton, "Create Project");
	        page.waitForURL(url -> url.contains("project-users"));
	        page.waitForSelector(projectLogo);
	        waitForElementVisible(projectLogo,40000);
	        return nameOfProject;
	    }
	    
	    public String fetchProjectName() {
			return getText(projectLogo);    	
	    }

	    public String deleteProject(String projectName) {
	    	isElementVisible(searchProjects);
	    	doInputWithoutClear(searchProjects, projectName, "Search Project");
	    	page.waitForTimeout(2000);
	        doClick(deleteProjectIcon, "Delete Icon");
	        isElementVisible(deleteProjectButton);
	        doClick(deleteProjectButton, "Delete Confirm Button");
	        waitForElementVisible(projectDeleteMessage,10000);
	        return getText(projectDeleteMessage);
	    }

	    public ProjectPage clickOnLoggedinUserIcon() {
	        doClick(userIcon, "User Icon");
	        isElementVisible(logout);
	        return this;
	    }

	    public LoginPage clickOnLogout() {
	        doClick(logout, "Logout Button");
	        isElementVisible(loginLabel);
	        return new LoginPage();
	    }

	    public ProjectPage clickOnConstructivIQ() {
	    	isElementVisible(projectLogo);
	        doClick(projectListing, "ConstructivIQ Icon");
	        page.waitForURL(url -> url.contains("projects"));
	        return this;
	    }

	   
}
	   
