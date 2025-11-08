package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.IAnnotationTransformer;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;
import org.testng.annotations.ITestAnnotation;

import com.product001.Constants.FrameworkConstants;
import com.product001.Driver.DriverManager;
import com.product001.Listeners.RetryFailedTests;
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.ExcelUtils;
import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage  {
	//public final class ProjectPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {	
	
//============================================= PAGE LOCATORS ===========================================// 

	private final String nameOfProject = randomValues();
	private final By userIcon = By.xpath("//span[@class='ant-avatar ant-avatar-circle flex items-center justify-center']");
	private final By logout = By.xpath("//div[contains(text(),'Logout')]");
	private final By usersMenu = By.linkText("Users");
	private final By companiesMenu = By.linkText("Companies");
	private final By projectsMenu = By.xpath("//div[normalize-space()='Projects']");
	private final By settingsMenu = By.linkText("Settings");
	private final By searchProjects = By.xpath("//input[@placeholder='Search Projects']");
	private final By addProjectButton = By.xpath("//span[normalize-space()='Add Project']");
	private final By inviteUserButton = By.xpath("//button[@title='Invite User']//span[contains(text(),'Invite User')]");
	private final By projectName = By.xpath("//input[@id='name']");
	private final By projectDetails = By.xpath("//textarea[@id='details']");
	private final By projectNumber = By.xpath("//input[@id='number']");
	private final By managementMode = By.xpath("//span[@class='form-field-heading-2']");
	private final By createProjectButton = By.xpath("//button[@type='submit']");
	//private final By listOfProjects = By.xpath("//div[@col-id='name']//a");
	private final By listOfProjects = By.xpath("//div[@col-id='name']//a//div");
	private final By deleteProjectIcon = By.xpath("//span[@aria-label='delete']");
	private final By deleteProjectButton = By.xpath("//span[normalize-space()='Delete']");
	private final By projectDeleteMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']");
	private final By projectListing = By.xpath("//a[@href='/projects']");
	private final By timeZone = By.xpath("//label[@title='Select Time Zone']//following::span[@class='ant-select-selection-item']");
	private final By timeZoneValue = By.xpath("//div[@class='rc-virtual-list-holder-inner']//div[@class='ant-select-item-option-content']//span[3]");
	private final By integrationsTab = By.xpath("//div[@class='ant-tabs-tab-btn' and (contains(text(),'Integrations'))]");
	private final By addIntegrationButton = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'ADD INTEGRATION')]");
	private final By integrationName = By.id("integrationName");
	private final By sourceApplicationDropdown = By.xpath("//label[@title='Source Application']//following::div[@class='ant-form-item-control-input']");
	private final By accSourceIntegration = By.xpath("//div[contains(@class,'ant-select-item ant-select-item-option' )and @label='Autodesk Construction Cloud']");
	private final By nextButton = By.xpath("//button[@type='submit']//span[contains(text(),'Next')]");
	private final By accAPIintegrationMethod = By.xpath("//div[contains(@class,'font-medium')]//preceding::span[@class='ant-radio-inner']//preceding::span[@class='ant-radio']");
	private final By accUsername = By.id("userName");
	private final By accPassword = By.id("password");
	private final By accNextButton = By.id("verify_user_btn");
	private final By accSignInButton = By.id("btnSubmit");
	private final By accAllowButton = By.id("allow_btn");
	private final By accAccountNameLabel = By.xpath("//span[contains(text(),'ACCOUNT NAME')]");
	private final By accAccountName = By.id("account_id");
	private final By accProjectName = By.id("project_id");
	private final By accNotificationRecipient = By.id("alert_email");	
	private final By accSaveButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Save')]");
	private final By accIntegrationSuccessMessage = By.xpath("//span[contains(text(),'Integration created successfully.')]");
	private final By accIntegrationName = By.xpath("//div[@class='space-x-1']//span");
	private final By sourceApplication = By.xpath("//div[@class='flex items-center space-x-2']//div[2]");
	private final By accountName = By.xpath("//span[@class='ag-cell-value' and (contains(text(),'Constructiviq'))]");
	private final By projectACCName = By.xpath("//span[@class='ag-cell-value' and (contains(text(),'Blue Ridge Conclave'))]");
	private final By loginLabel = By.xpath("//h3[contains(text(),'Login')]");
	
	private final By searchUsers = By.xpath("//input[@placeholder='Search Users']");
	private final By userCompanyName = By.xpath("//div[@col-id='company']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By companyInlineEdit = By.xpath("//div[@col-id='company']//span[@aria-label='edit']");
	private final By userCompanyList = By.xpath("//div[@class='ant-select-item-option-content']");
	private final By userCompanyYes = By.xpath("");
	
	
			
//============================================= PAGE METHODS ===========================================// 	
	
	
	public boolean checkUserMenuPresence() throws InterruptedException {
		checkFluentElementDisplay(usersMenu, "User menu is present");
		return true;
	}
	
	public boolean checkCompaniesMenuPresence() throws InterruptedException {
		checkFluentElementDisplay(companiesMenu, "Companies menu is present");
		return true;
	}
	
	public boolean checkProjectMenuPresence() throws InterruptedException {
		checkFluentElementDisplay(projectsMenu, "Projects menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkFluentElementDisplay(settingsMenu, "Settings menu is present");
		return true;
	}
	
	public boolean checkProjectSearchPresence() throws InterruptedException {
		checkFluentElementDisplay(searchProjects, "Project Search is present");
		return true;
	}
	
	public boolean checkAddProjectBtnPresence() throws InterruptedException {
		checkFluentElementDisplay(addProjectButton, "Add Project button is present");
		return true;
	}
	
	public String performNewProjectSearch() throws InterruptedException {
		doInputWithClear(searchProjects, nameOfProject, WaitStrategy.VISIBLE, "Search");
		doSelectFromDropdownList(listOfProjects, nameOfProject, WaitStrategy.VISIBLE,"Project is present");
		return nameOfProject;
	}
	
	public String performExistingProjectSearch(String project) throws InterruptedException {
		doSelectFromDropdownWithBreak(listOfProjects, project, WaitStrategy.CLICKABLE,"Project is present");
		return project;
	}
	
	public void clickUserMenu() throws InterruptedException {
		checkFluentElementDisplay(usersMenu, "User menu is present");
		doFluentClick(usersMenu, "Add project button is clicked");
	}
	
	public String createProject(String submittalMode) throws InterruptedException {
		Thread.sleep(2000);
		doFluentClick(addProjectButton, "Add project button is clicked");
		doInputWithClear(projectName, nameOfProject, WaitStrategy.CLICKABLE, "Project Number");
		doInputWithClear(projectDetails, "Test Project", WaitStrategy.CLICKABLE, "Project Details");	
		doRandomInput(projectNumber, WaitStrategy.CLICKABLE, "Project Number");
		doScrollView(managementMode, WaitStrategy.CLICKABLE);
		Thread.sleep(1000);
		doClick(timeZone, WaitStrategy.CLICKABLE, "Time zone dropdown is clicked");
		checkFluentElementDisplay(timeZoneValue,"Timezone dropdown values are visible");
		doSelectFromDropdownList(timeZoneValue,"Alaska Time",WaitStrategy.CLICKABLE,"Time zone value is selected");
		doSelectFromDropdownList(managementMode,submittalMode,WaitStrategy.CLICKABLE,"Submittal Management Mode select");
		doFluentClick(createProjectButton, "Create Project button");
		checkFluentElementDisplay(inviteUserButton,"Add project button is visible");
		return nameOfProject;		
	}
	
	public String deleteProject(String projectName) throws InterruptedException {
		checkFluentElementDisplay(addProjectButton,"Add project button is visible");
		doInputWithClear(searchProjects, projectName, WaitStrategy.CLICKABLE, "Search Project");
		doClick(deleteProjectIcon, WaitStrategy.CLICKABLE, "Create Project button");
		doClick(deleteProjectButton, WaitStrategy.CLICKABLE, "Create Project button");
		checkFluentElementDisplay(projectDeleteMessage,"Project Delete message is visible");
		return fetchText(projectDeleteMessage, WaitStrategy.PRESENCE, "Project Name");		
	}
		
	public ProjectPage clickOnLoggedinUserIcon() {
		doFluentClick(userIcon,"User Icon");
		checkFluentElementDisplay(logout,"Logout is visible");
		return this;
	}

	public LoginPage clickOnLogout() throws InterruptedException {
		doFluentClick(logout, "Logout Button");
		checkFluentElementDisplay(loginLabel,"Label is visible");
		return new LoginPage();
	}

	public ProjectPage clickOnConstructivIQ() {
		doClick(projectListing, WaitStrategy.CLICKABLE, "ConstructivIQ Icon");
		return this;
	}
	
	public String addACCIntegration() throws InterruptedException {
		doFluentClick(settingsMenu, "Under Settings, Integration tab is clicked");
		doFluentClick(integrationsTab, "Under Settings, Integration tab is clicked");
		checkFluentElementDisplay(addIntegrationButton, "Add Integration button is visible");
		doFluentClick(addIntegrationButton, "Under Settings, Integration tab is clicked");
		doInputWithClear(integrationName, "ACC Integration", WaitStrategy.CLICKABLE, "Integration name is entered");
		doClick(sourceApplicationDropdown, WaitStrategy.CLICKABLE, "Source application dropdown is clicked");
		doFluentClick(accSourceIntegration, "ACC integration is clicked");
		doFluentClick(accAPIintegrationMethod, "API based is clicked");
		doFluentClick(nextButton, "Next button is clicked");
		Thread.sleep(5000);
		switchWindowHandle(1);
		checkFluentElementDisplay(accUsername, "ACC username field is visible");
		doInputWithClear(accUsername, "anupama@constructiviq.com", WaitStrategy.CLICKABLE, "ACC username is entered");
		Thread.sleep(1000);
		doFluentClick(accNextButton, "Next button is clicked");
		doInputWithClear(accPassword, "Test@12345678", WaitStrategy.CLICKABLE, "ACC password is entered");
		doFluentClick(accSignInButton, "SignIn button is clicked");
		checkFluentElementDisplay(accAllowButton, "ACC allow button is visible");
		doFluentClick(accAllowButton, "Allow button is clicked");
		Thread.sleep(2000);
		switchWindowHandle(0);
		checkFluentElementDisplay(accAccountNameLabel, "ACC account name field is visible");
		doInputWithClear(accAccountName, "Constructiviq", WaitStrategy.CLICKABLE, "ACC account name is entered");
		doPressEnterKey(accAccountName, WaitStrategy.CLICKABLE, "ACC account name is added");
		Thread.sleep(2000);
		doInputWithClear(accProjectName, "Blue Ridge Conclave", WaitStrategy.CLICKABLE, "ACC project name is entered");
		doPressEnterKey(accProjectName, WaitStrategy.CLICKABLE, "ACC project name is added");
		doInputWithClear(accNotificationRecipient, "ragini@constructiviq.com", WaitStrategy.CLICKABLE, "ACC project name is entered");
		doFluentClick(accSaveButton, "Save button is clicked");
		doFluentClick(accSaveButton, "Save button is clicked");
		checkFluentElementDisplay(accIntegrationSuccessMessage, "ACC allow button is visible");
		return fetchText(accIntegrationSuccessMessage, WaitStrategy.PRESENCE, "Integration Name");			
	}
	
	public String fetchACCIntegrationName() {
		return fetchText(accIntegrationName, WaitStrategy.PRESENCE, "Integration Name");		
	}
	
	public String fetchACCSourceApplicationName() {
		return fetchText(sourceApplication, WaitStrategy.PRESENCE, "Source Application Name");		
	}
	
	public String fetchACCAccountName() {
		return fetchText(accountName, WaitStrategy.PRESENCE, "ACC account Name");		
	}
	
	public String fetchACCProjectName() {
		return fetchText(projectACCName, WaitStrategy.PRESENCE, "ACC account Name");		
	}
	
	public String fetchUserCompany(String userName) throws InterruptedException {
		checkFluentElementDisplay(searchUsers,"Search is visible");
		doInputWithClear(searchUsers, userName, WaitStrategy.CLICKABLE, "Search User");
		return fetchText(userCompanyName, WaitStrategy.PRESENCE, "ACC account Name");		 
	}
	
	public String changeUserCompany(String userName) throws InterruptedException {
		checkFluentElementDisplay(searchUsers,"Search is visible");
		doInputWithClear(searchUsers, userName, WaitStrategy.CLICKABLE, "Search User");
		String nameOfCompany = fetchText(userCompanyName, WaitStrategy.PRESENCE, "ACC account Name");
		doMouseHover(userCompanyName, WaitStrategy.VISIBLE);
		doClick(companyInlineEdit, WaitStrategy.CLICKABLE, "Time zone dropdown is clicked");
		List<WebElement> options = DriverManager.getDriver().findElements(userCompanyList);
		Thread.sleep(2000);
		String companyName = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(nameOfCompany))) {
					elm.click();
					companyName = elm.getText();
					break;
				}
			}		
		doFluentClick(userCompanyYes, "Save button is clicked");
		checkFluentElementDisplay(companiesMenu, "Companies menu is present");
		return companyName;	
	}
	
	
	//********************************************************************************************
	
	
		public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
				List<Map<String, String>> list = ExcelUtils.getExcelData(FrameworkConstants.getRunnerManagerSheetName());
				List<IMethodInstance> result = new ArrayList<>();

				for(int i=0; i<methods.size(); i++) {
					for(int j=0; j<list.size(); j++) {
						if(methods.get(i).getMethod().getMethodName().equalsIgnoreCase(list.get(j).get("TestName")) && 
								list.get(j).get("Execute").equalsIgnoreCase("yes")) {
							methods.get(i).getMethod().setDescription(list.get(j).get("TestDescription"));
							methods.get(i).getMethod().setInvocationCount(Integer.parseInt(list.get(j).get("Count")));
							methods.get(i).getMethod().setPriority(Integer.parseInt(list.get(j).get("Priority")));
							result.add(methods.get(i));
						}
					}
				}
				return result;
			}

		@SuppressWarnings("rawtypes")
		public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
			annotation.setDataProvider("getData");
			annotation.setDataProviderClass(DataProviderUtils.class);
			annotation.setRetryAnalyzer(RetryFailedTests.class);
		}
		
	
}
