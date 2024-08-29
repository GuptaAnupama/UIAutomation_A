package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.enums.WaitStrategy;

public final class DashboardPage extends BasePage {
	
	private final By projectNameLabel = By.xpath("//a[contains(@href,'projects')]//following::span[2]");
	private final By submittalMenu = By.xpath("//div[contains(text(),'Submittals')]");
	


	public String checkProjectName() throws InterruptedException {
		Thread.sleep(3000);
		return fetchText(projectNameLabel, WaitStrategy.VISIBLE, "Project Name");
	}
	
	public SubmittalsPage clickOnSubmittalsMenu() {
		doClick(submittalMenu, WaitStrategy.CLICKABLE, "Submittal Menu");
		return new SubmittalsPage();
	}
	
	
	
}