package com.product001.pageobjects;

import org.openqa.selenium.By;

import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage {

	private final By linkLoginIcon = By.id("welcome");
	private final By linkLogout = By.linkText("Logout");

	public ProjectPage clickOnLoggedinUserIcon() {
		doClick(linkLoginIcon, WaitStrategy.CLICKABLE, "Welcome Link");
		return this;
	}

	public LoginPage clickOnLogout() {
		doClick(linkLogout, WaitStrategy.CLICKABLE, "Logout Button");
		return new LoginPage();
	}
	
	public String getUrl() {
		return getPageUrl();
	}
}
