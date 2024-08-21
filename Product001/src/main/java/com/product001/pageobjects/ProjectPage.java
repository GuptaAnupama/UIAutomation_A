package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.Utils.DecodeUtils;
import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage {

	private final By userIcon = By.xpath("//span[@class='ant-avatar ant-avatar-circle flex items-center justify-center']");
	private final By logout = By.xpath("//div[contains(text(),'Logout')]");
	private final By usersMenu = By.linkText("Users");
	private final By companiesMenu = By.linkText("Companies");
	private final By projectsMenu = By.linkText("Projects");
	private final By settingsMenu = By.linkText("Settings");
	private final By searchProjects = By.xpath("//input[@placeholder='Search Projects']");
	private final By addProjectButton = By.xpath("//span[normalize-space()='Add Project']");
	private final By projectName = By.xpath("//input[@id='name']");
	private final By projectDetails = By.xpath("//textarea[@id='details']");
	private final By projectNumber = By.xpath("//input[@id='number']");
	
	public boolean checkUserMenuPresence() throws InterruptedException {
		checkPresence(usersMenu, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	public boolean checkCompaniesMenuPresence() throws InterruptedException {
		checkPresence(companiesMenu, WaitStrategy.VISIBLE, "Companies menu is present");
		return true;
	}
	
	public boolean checkProjectMenuPresence() throws InterruptedException {
		checkPresence(projectsMenu, WaitStrategy.VISIBLE, "Projects menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkPresence(settingsMenu, WaitStrategy.VISIBLE, "Settings menu is present");
		return true;
	}
	
	public ProjectPage performProjectSearch(String projectName) {
		doInput(searchProjects, projectName, WaitStrategy.VISIBLE, "Search");
		return this;
	}
	
	public ProjectPage createProject(String nameOfProject, String input) {
		doClick(addProjectButton, WaitStrategy.CLICKABLE, "Add Project button");
		doInput(projectName, nameOfProject, WaitStrategy.VISIBLE, "Project Name");
		doInput(projectDetails, input, WaitStrategy.VISIBLE, "Project Details");
		
		return this;
		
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
