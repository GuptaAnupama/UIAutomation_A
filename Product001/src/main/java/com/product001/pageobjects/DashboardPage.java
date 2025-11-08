package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.enums.WaitStrategy;

public final class DashboardPage extends BasePage {
	
	
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final By projectNameLabel = By.xpath("//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By submittalsMenu = By.xpath("//div[@class='font-medium'][contains(text(),'Submittals')]");
	private final By materialsMenu = By.xpath("//div[@class='font-medium'][contains(text(),'Materials')]");
	private final By schedulesMenu = By.xpath("//div[@class='font-medium'][contains(text(),'Schedules')]");
	private final By reportsMenu = By.xpath("//div[@class='pl-1'][contains(text(),'Reports')]");
	private final By settingsMenu = By.xpath("//div[@class='pl-1'][contains(text(),'Settings')]");
	
	
	
//============================================= PAGE METHODS ===========================================// 

	
	public String checkProjectName() throws InterruptedException {
		Thread.sleep(2000);
		return fetchText(projectNameLabel, WaitStrategy.CLICKABLE, "Project Name");
	}
	
	public boolean checkSubmittalsMenuPresence() throws InterruptedException {
		boolean presence = checkFluentElementDisplay(submittalsMenu, "Submittal menu is present");
		return presence;
	}
	
	public boolean checkMaterialsMenuPresence() throws InterruptedException {
		boolean presence = checkFluentElementDisplay(materialsMenu, "Material menu is present");
		return presence;
	}

	public boolean checkSchedulesMenuPresence() throws InterruptedException {
		boolean presence = checkFluentElementDisplay(schedulesMenu, "Schedule menu is present");
		return presence;
	}
	
	public boolean checkReportsMenuPresence() throws InterruptedException {
		boolean presence = checkFluentElementDisplay(reportsMenu, "Reports menu is present");
		return presence;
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
	
	public SchedulePage clickOnScheduleMenu() throws InterruptedException {
		doFluentClick(schedulesMenu, "Schedule Menu");
		return new SchedulePage();
	}
}