package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage  {
	
	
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
	private final By projectName = By.xpath("//input[@id='name']");
	private final By projectDetails = By.xpath("//textarea[@id='details']");
	private final By projectNumber = By.xpath("//input[@id='number']");
	private final By managementMode = By.xpath("//span[@class='form-field-heading-2']");
	private final By createProjectButton = By.xpath("//button[@type='submit']");
	private final By listOfProjects = By.xpath("//div[@col-id='name']//a");
	private final By deleteProjectIcon = By.xpath("//span[@aria-label='delete']");
	private final By deleteProjectButton = By.xpath("//span[normalize-space()='Delete']");
	private final By projectDeleteMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']");
	private final By projectListing = By.xpath("//a[@href='/projects']");
	
	
//============================================= PAGE METHODS ===========================================// 	
	
	
	public boolean checkUserMenuPresence() throws InterruptedException {
		checkPresence(usersMenu, WaitStrategy.CLICKABLE, "User menu is present");
		return true;
	}
	
	public boolean checkCompaniesMenuPresence() throws InterruptedException {
		checkPresence(companiesMenu, WaitStrategy.CLICKABLE, "Companies menu is present");
		return true;
	}
	
	public boolean checkProjectMenuPresence() throws InterruptedException {
		checkPresence(projectsMenu, WaitStrategy.CLICKABLE, "Projects menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkPresence(settingsMenu, WaitStrategy.CLICKABLE, "Settings menu is present");
		return true;
	}
	
	public boolean checkProjectSearchPresence() throws InterruptedException {
		checkPresence(searchProjects, WaitStrategy.CLICKABLE, "Project Search is present");
		return true;
	}
	
	public boolean checkAddProjectBtnPresence() throws InterruptedException {
		checkPresence(addProjectButton, WaitStrategy.CLICKABLE, "Add Project button is present");
		return true;
	}
	
	public String performNewProjectSearch() throws InterruptedException {
		doInput(searchProjects, nameOfProject, WaitStrategy.VISIBLE, "Search");
		doSelectFromDropdownList(listOfProjects, nameOfProject, WaitStrategy.VISIBLE,"Project is present");
		return nameOfProject;
	}
	
	public String performExistingProjectSearch(String project) throws InterruptedException {
		doSelectFromMultipleLinks(listOfProjects, project, WaitStrategy.CLICKABLE,"Project is present");
		return project;
	}
	
	
	public String createProject(String submittalMode) throws InterruptedException {
		doClick(addProjectButton, WaitStrategy.VISIBLE, "Add Project button");
		Thread.sleep(1000);
		doInput(projectName, nameOfProject, WaitStrategy.CLICKABLE, "Project Number");
		doInput(projectDetails, "Test Project", WaitStrategy.CLICKABLE, "Project Details");	
		doRandomInput(projectNumber, WaitStrategy.CLICKABLE, "Project Number");
		doSelectFromDropdownList(managementMode,submittalMode,WaitStrategy.CLICKABLE,"Submittal Management Mode select");
		doClick(createProjectButton, WaitStrategy.CLICKABLE, "Create Project button");
		Thread.sleep(4000);
		return nameOfProject;		
	}
	
	public String deleteProject(String projectName) throws InterruptedException {
		Thread.sleep(2000);
		doInput(searchProjects, projectName, WaitStrategy.CLICKABLE, "Search Project");
		doClick(deleteProjectIcon, WaitStrategy.CLICKABLE, "Create Project button");
		doClick(deleteProjectButton, WaitStrategy.CLICKABLE, "Create Project button");
		Thread.sleep(1000);
		return fetchText(projectDeleteMessage, WaitStrategy.PRESENCE, "Project Name");		
	}
		
	public ProjectPage clickOnLoggedinUserIcon() {
		doClick(userIcon, WaitStrategy.CLICKABLE, "User Icon");
		return this;
	}

	public LoginPage clickOnLogout() throws InterruptedException {
		doClick(logout, WaitStrategy.CLICKABLE, "Logout Button");
		return new LoginPage();
	}

	public ProjectPage clickOnConstructivIQ() {
		doClick(projectListing, WaitStrategy.CLICKABLE, "ConstructivIQ Icon");
		return this;
	}
	
}
