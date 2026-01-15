package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;
import com.ciq.ui.automation.pageobjects.SettingsPage;

public final class SettingsPageTest extends BaseTest {

	private SettingsPageTest() {}
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyAddNewSubcontractorAdminInProject(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password")).selectSubscription(data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String invitedUserName = sp.InviteUserToProject();
		String addedUserName = sp.searchUser(invitedUserName);
		
		Assertions.assertThat(invitedUserName).isEqualTo(addedUserName);	
	}

	
	
}