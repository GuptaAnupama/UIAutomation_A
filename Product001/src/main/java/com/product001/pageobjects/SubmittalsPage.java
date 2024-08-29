package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.DecodeUtils;

public final class SubmittalsPage extends BasePage {
	
	private final By submittalMenu = By.xpath("//div[contains(text(),'Submittals')]");
	
	
	public SubmittalsPage clickOnSubmittalsMenu() {
		doClick(submittalMenu, WaitStrategy.CLICKABLE, "Submittal Menu");
		return new SubmittalsPage();
	}
	
	
	
	
}