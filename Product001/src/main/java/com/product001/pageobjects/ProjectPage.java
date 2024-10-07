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
		doClick(addProjectButton, WaitStrategy.CLICKABLE, "Add Project button");
		Thread.sleep(1000);
		doInput(projectName, nameOfProject, WaitStrategy.VISIBLE, "Project Number");
		doInput(projectDetails, "Test Project", WaitStrategy.VISIBLE, "Project Details");	
		doRandomInput(projectNumber, WaitStrategy.VISIBLE, "Project Number");
		doSelectFromDropdownList(managementMode,submittalMode,WaitStrategy.VISIBLE,"Submittal Management Mode select");
		doClick(createProjectButton, WaitStrategy.CLICKABLE, "Create Project button");
		Thread.sleep(2000);
		return nameOfProject;		
	}
		
	public ProjectPage clickOnLoggedinUserIcon() {
		doClick(userIcon, WaitStrategy.CLICKABLE, "User Icon");
		return this;
	}

	public LoginPage clickOnLogout() throws InterruptedException {
		doClick(logout, WaitStrategy.CLICKABLE, "Logout Button");
		Thread.sleep(2000);
		return new LoginPage();
	}

}
