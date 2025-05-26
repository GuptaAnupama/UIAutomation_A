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
		//checkElementDisplay(submittalsMenu, WaitStrategy.PRESENCE, "Submittal menu is present");
		Thread.sleep(2000);
		return fetchText(projectNameLabel, WaitStrategy.CLICKABLE, "Project Name");
	}
	
	public boolean checkSubmittalsMenuPresence() throws InterruptedException {
		checkElementDisplay(submittalsMenu, WaitStrategy.PRESENCE, "Submittal menu is present");
		return true;
	}
	
	public boolean checkMaterialsMenuPresence() throws InterruptedException {
		checkElementDisplay(materialsMenu, WaitStrategy.PRESENCE, "Material menu is present");
		return true;
	}

	public boolean checkSchedulesMenuPresence() throws InterruptedException {
		checkElementDisplay(schedulesMenu, WaitStrategy.VISIBLE, "Schedule menu is present");
		return true;
	}
	
	public boolean checkReportsMenuPresence() throws InterruptedException {
		checkElementDisplay(reportsMenu, WaitStrategy.VISIBLE, "Reports menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkElementDisplay(settingsMenu, WaitStrategy.VISIBLE, "Settings menu is present");
		return true;
	}
	
	public SubmittalsPage clickOnSubmittalsMenu() throws InterruptedException {
		doFluentClick(submittalsMenu, "Submittal Menu");
		return new SubmittalsPage();
	}
	
	public MaterialsPage clickOnMaterialsMenu() throws InterruptedException {
		doFluentClick(materialsMenu, "Materials Menu");
		Thread.sleep(1000);
		return new MaterialsPage();
	}
	
	public SubmittalsPage clickOnSettingsMenu() throws InterruptedException {
		doFluentClick(settingsMenu, "Settings Menu");
		return new SubmittalsPage();
	}
}