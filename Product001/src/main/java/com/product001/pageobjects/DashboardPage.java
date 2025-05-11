package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.enums.WaitStrategy;

public final class DashboardPage extends BasePage {
	
	
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final By projectNameLabel = By.xpath("//a[contains(@href,'projects')]//following::span[2]");
	private final By submittalsMenu = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Submittals')]");
	private final By materialsMenu = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Materials')]");
	private final By schedulesMenu = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Schedules')]");
	private final By reportsMenu = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Reports')]");
	private final By settingsMenu = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Settings')]");
	
	
	
//============================================= PAGE METHODS ===========================================// 

	
	public String checkProjectName() throws InterruptedException {
		Thread.sleep(2000);
		return fetchText(projectNameLabel, WaitStrategy.CLICKABLE, "Project Name");
	}
	
	public boolean checkSubmittalsMenuPresence() throws InterruptedException {
		checkPresence(submittalsMenu, WaitStrategy.PRESENCE, "User menu is present");
		return true;
	}
	
	public boolean checkMaterialsMenuPresence() throws InterruptedException {
		checkPresence(materialsMenu, WaitStrategy.PRESENCE, "User menu is present");
		return true;
	}

	public boolean checkSchedulesMenuPresence() throws InterruptedException {
		checkPresence(schedulesMenu, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	public boolean checkReportsMenuPresence() throws InterruptedException {
		checkPresence(reportsMenu, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkPresence(settingsMenu, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	public SubmittalsPage clickOnSubmittalsMenu() throws InterruptedException {
		doClick(submittalsMenu, WaitStrategy.CLICKABLE, "Submittal Menu");
		return new SubmittalsPage();
	}
	
	public MaterialsPage clickOnMaterialsMenu() throws InterruptedException {
		doClick(materialsMenu, WaitStrategy.CLICKABLE, "Materials Menu");
		Thread.sleep(1000);
		return new MaterialsPage();
	}
	
	public SubmittalsPage clickOnSettingsMenu() throws InterruptedException {
		doClick(settingsMenu, WaitStrategy.CLICKABLE, "Materials Menu");
		return new SubmittalsPage();
	}
}