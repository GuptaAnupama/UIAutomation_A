package com.product001.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;

/**
 * <p>Contains the tests related to Project page.</p>
 * 
 */
public final class ProjectPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private ProjectPageTest() {}

	/**
	 * Test Name mentioned here should match the column name "TestName" in excel sheet.
	 * This is mandatory to run this test. Otherwise it will be ignored.
	 * The match has to be there in both of the RUNMANAGER and DATA sheet
	 * Set the authors who have the created the test which will be logged to the reports
	 * Set the category which this particular test case belongs to
	 * 
	 * @param data HashMap containing all the values of test data needed to run the tests
	 * @throws InterruptedException 
	 */
	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyUsersLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkUserMenuPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyCompaniesLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkCompaniesMenuPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyProjectsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkProjectMenuPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifySettingsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkSettingsMenuPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifyProjectSearchPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkProjectSearchPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifyAddProjectBtnPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		boolean flag= new ProjectPage().checkAddProjectBtnPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifyNewProjectWithWorkflowMode(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		String projectName = new ProjectPage().createProject(data.get("SubmittalMode"));
		Assertions.assertThat(projectName).isEqualTo(new DashboardPage().checkProjectName());
		
		new ProjectPage().clickOnConstructivIQ();
		String deleteMessage = new ProjectPage().deleteProject(projectName);
		Assertions.assertThat(deleteMessage).isEqualTo("Project deleted successfully.");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 8, groups = { "UITest" })
	public void verifyNewProjectWithIntegrationMode(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		String projectName = new ProjectPage().createProject(data.get("SubmittalMode"));
		Assertions.assertThat(projectName).isEqualTo(new DashboardPage().checkProjectName());
		
		new ProjectPage().clickOnConstructivIQ();
		String deleteMessage = new ProjectPage().deleteProject(projectName);
		Assertions.assertThat(deleteMessage).isEqualTo("Project deleted successfully.");
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 9, groups = { "UITest" })
	public void verifyProjectPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		String projectname = new ProjectPage().performExistingProjectSearch(data.get("Project Name"));		
		Assertions.assertThat(projectname).isEqualTo(new DashboardPage().checkProjectName());
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 10, groups = { "UITest" })
	public void verifySyncACCIntegration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 9, groups = { "UITest" })
	public void verifyUserSubscriptionCompanyChange(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().clickUserMenu();
		
		String oldCompany = new ProjectPage().fetchUserCompany("Chinmay");
		String newCompany = new ProjectPage().changeUserCompany("Chinmay");
		
		Assertions.assertThat(oldCompany).isNotEqualTo(newCompany);
	}
		
		
		
		
		
		
		
		
}
