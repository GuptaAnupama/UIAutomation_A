package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

@TestGraph(pageUnderTest = "ProjectPage", pagesTouched = {"LoginPage", "ProjectPage"}, produces = {"project"})
public final class ProjectPageTest extends BaseTest {

	private ProjectPageTest() {}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyUsersLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();	
		boolean flag= new ProjectPage().checkUserMenuPresence(); 
		
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyCompaniesLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();	
		boolean flag= new ProjectPage().checkCompaniesMenuPresence(); 
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyProjectsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();	
		boolean flag= new ProjectPage().checkProjectMenuPresence(); 
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifySettingsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();		
		boolean flag= new ProjectPage().checkSettingsMenuPresence(); 
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifyProjectSearchPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();		
		boolean flag= new ProjectPage().checkProjectSearchPresence(); 
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifyAddProjectBtnPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		boolean flag= new ProjectPage().checkAddProjectBtnPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifyNewProjectWithWorkflowMode(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		ProjectPage pp = new ProjectPage();
		String projectName = pp.createProject(data.get("SubmittalMode"));
		Assertions.assertThat(projectName).isEqualTo(pp.fetchProjectName());
		
		pp.clickOnConstructivIQ();
		String deleteMessage = pp.deleteProject(projectName);
		Assertions.assertThat(deleteMessage).isEqualTo("Project deleted successfully.");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Integration }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "UITest" })
	public void verifyNewProjectWithIntegrationMode(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		ProjectPage pp = new ProjectPage();
		String projectName = pp.createProject(data.get("SubmittalMode"));
		Assertions.assertThat(projectName).isEqualTo(pp.fetchProjectName());
		
		pp.clickOnConstructivIQ();
		String deleteMessage = pp.deleteProject(projectName);
		Assertions.assertThat(deleteMessage).isEqualTo("Project deleted successfully.");
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Integration }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "UITest" })
	public void verifySyncACCIntegration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		String projectName = new ProjectPage().createProject(data.get("SubmittalMode"));
		
		String accIntegrationSuccessMessaage = new ProjectPage().addACCIntegration();
		Assertions.assertThat(accIntegrationSuccessMessaage).isEqualTo("Integration created successfully.");
		
		String accIntegrationName = new ProjectPage().fetchACCIntegrationName();
		Assertions.assertThat(accIntegrationName).isEqualTo("ACC Integration");
		
		String sourceApplicationName = new ProjectPage().fetchACCSourceApplicationName();
		Assertions.assertThat(sourceApplicationName).isEqualTo("Autodesk Construction Cloud");
		
		String accountName = new ProjectPage().fetchACCAccountName();
		Assertions.assertThat(accountName).isEqualTo("Constructiviq");
		
		String accprojectName = new ProjectPage().fetchACCProjectName();
		Assertions.assertThat(accprojectName).isEqualTo("Blue Ridge Conclave");
		
		new ProjectPage().clickOnConstructivIQ();
		String deleteMessage = new ProjectPage().deleteProject(projectName);
		
		Assertions.assertThat(deleteMessage).isEqualTo("Project deleted successfully.");
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "UITest" })
	public void verifyUserSubscriptionCompanyChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();	
		new ProjectPage().clickUserMenu();
		
		String oldCompany = new ProjectPage().fetchUserCompany("User");
		String newCompany = new ProjectPage().changeUserCompany("User");
		
		Assertions.assertThat(oldCompany).isNotEqualTo(newCompany);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "UITest" })
	public void verifyAddNewSubscriptionCompany(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		ProjectPage pp = new ProjectPage();
		pp.clickCompaniesMenu();
		String createdCompanyName = pp.createSubscriptionCompany();
		String searchedCompanyName = pp.searchCompany(createdCompanyName);
		
		Assertions.assertThat(createdCompanyName).isEqualTo(searchedCompanyName);
	}
		
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Settings }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 12, groups = { "UITest" })
	public void verifyAddNewSubscriptionUser(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		ProjectPage pp = new ProjectPage();
		pp.clickUserMenu();
		String createdUserName = pp.createSubscriptionUser();
		String searchedUserName = pp.searchUser(createdUserName);
		
		Assertions.assertThat(createdUserName).isEqualTo(searchedUserName);
	}
		
		
		
		
		
}
