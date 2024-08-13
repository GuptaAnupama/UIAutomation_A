package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage {

	private final By userIcon = By.xpath("//span[@class='ant-avatar ant-avatar-circle flex items-center justify-center']");
	private final By logout = By.xpath("//div[contains(text(),'Logout')]");
	private final By projectMenuLink = By.linkText("projects");

	public ProjectPage clickOnLoggedinUserIcon() {
		doClick(userIcon, WaitStrategy.CLICKABLE, "User Icon");
		return this;
	}

	public LoginPage clickOnLogout() {
		doClick(logout, WaitStrategy.CLICKABLE, "Logout Button");
		return new LoginPage();
	}
	
	public boolean checkProjectsMenuPresence() throws InterruptedException {
		checkPresence(projectMenuLink, WaitStrategy.VISIBLE, "Projects Menu");
		return true;
	}
		

}
