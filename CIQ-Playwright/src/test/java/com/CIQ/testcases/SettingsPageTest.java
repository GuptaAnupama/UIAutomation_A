package com.CIQ.testcases;

import java.util.Map;
import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;
import com.CIQ.FrameworkAnnotation.FrameworkAnnotations;
import com.CIQ.Enums.CategoryType;
import com.CIQ.PageObjects.DashboardPage;
import com.CIQ.PageObjects.LoginPage;
import com.CIQ.PageObjects.ProjectPage;
import com.CIQ.PageObjects.SettingsPage;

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