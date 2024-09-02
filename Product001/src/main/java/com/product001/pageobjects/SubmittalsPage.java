package com.product001.pageobjects;

import org.openqa.selenium.By;
import com.product001.enums.WaitStrategy;
import com.product001.Utils.DecodeUtils;

public final class SubmittalsPage extends BasePage {
	
	private final By submittalSearch = By.xpath("//input[@placeholder='Search Submittals']");
	
	
	public boolean checkSubmittalSearchPresence() throws InterruptedException {
		checkPresence(submittalSearch, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	
	
	
}