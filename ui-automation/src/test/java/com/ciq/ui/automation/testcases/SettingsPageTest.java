package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;
import com.ciq.ui.automation.pageobjects.SettingsPage;

@TestGraph(pageUnderTest = "SettingsPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SettingsPage"}, consumes = {"project"})
public final class SettingsPageTest extends BaseTest {

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyAddNewSubcontractorAdminInProject(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String invitedUserName = sp.inviteUserToProject("Contractor Ltd", "SC Project Admin/Manager/Engineer");
		String addedUserName = sp.searchUser(invitedUserName);
		
		Assertions.assertThat(invitedUserName).isEqualTo(addedUserName);	
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyAddNewArchitectInProject(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String invitedUserName = sp.inviteUserToProject("Architect Ltd", "Architect");
		String addedUserName = sp.searchUser(invitedUserName);
		
		Assertions.assertThat(invitedUserName).isEqualTo(addedUserName);	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyAddNewSubcontractorCompanyInProject(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		sp.clickProjectCompanyMenu();
		
		String projectCompanyCreated = sp.clickAddCompanyButton("Subcontractor");		
		String projectCompanySearched = sp.searchCompany(projectCompanyCreated);
		
		Assertions.assertThat(projectCompanyCreated).isEqualTo(projectCompanySearched);	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifyAddNewArchitectCompanyInProject(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		sp.clickProjectCompanyMenu();
		
		String projectCompanyCreated = sp.clickAddCompanyButton("Architect");		
		String projectCompanySearched = sp.searchCompany(projectCompanyCreated);
		
		Assertions.assertThat(projectCompanyCreated).isEqualTo(projectCompanySearched);	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifySubmittalDefaultDurationChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeSubmittalDefaultDuration("10");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Default Settings are updated successfully.");
		
		sp.changeSubmittalDefaultDuration("5");		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifySubmittalMilestoneActionUpdate(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeSubmittalMilestoneAction("Test message");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Default Settings are updated successfully.");
		
		sp.changeSubmittalMilestoneAction("Follow up with the SC to provide all necessary information and comply with specs.");		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifySubmittalFieldRename(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.renameSubmittalFields("Test message");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Default Settings are updated successfully.");
		
		sp.renameSubmittalFields("ID");		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "UITest" })
	public void verifySubmittalRiskThresholdChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeSubmittalRiskThreshold("1");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Risk Threshold updated successfully");
		
		sp.changeSubmittalRiskThreshold("0");		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "UITest" })
	public void verifySubmittalNumberingChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeSubmittalnumbering("true");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Default Settings are updated successfully.");
		sp.changeSubmittalnumbering("false");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "UITest" })
	public void verifyMaterialDefaultTemplateChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		sp.changeDefaultMaterialTemplate();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "UITest" })
	public void verifyMaterialFieldRename(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.renameMaterialFields("Test message");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Default Settings are updated successfully.");
		
		sp.renameMaterialFields("ID");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 12, groups = { "UITest" })
	public void verifyMaterialRiskThresholdChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeMaterialRiskThreshold("1");
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Risk Threshold updated successfully");
		
		sp.changeMaterialRiskThreshold("0");		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 13, groups = { "UITest" })
	public void verifyMaterialMilestoneDurationChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		String sucessMessage = sp.changeMaterialMilestoneDuration();
		
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Template updated successfully.");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 14, groups = { "UITest" })
	public void verifyMaterialOnsiteStorageDeleteAndAdd(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSettingsMenu();
		
		SettingsPage sp = new SettingsPage();
		
		String sucessMessage = sp.deleteOnsiteStorageMilestone();
		Assertions.assertThat(sucessMessage).containsIgnoringCase("Template updated successfully.");
		
		boolean flag = sp.addOnsiteStorageMilestone();
		Assertions.assertThat(flag).isEqualTo(true);
		
	}
}