package com.product001.testcases;

import java.io.IOException;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.MaterialsPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SubmittalsPage;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
public final class DashboardPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private DashboardPageTest() {}

	/**
	 * Test Name mentioned here should match the column name "TestName" in excel sheet.
	 * This is mandatory to run this test. Otherwise it will be ignored.
	 * The match has to be there in both of the RUNMANAGER and DATA sheet
	 * Set the authors who have the created the test which will be logged to the reports
	 * Set the category which this particular test case belongs to
	 * 
	 * @param data HashMap containing all the values of test data needed to run the tests
	 * @throws InterruptedException 
	 * @throws IOException 
	 */
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyDSubmittalsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().checkSubmittalsMenuPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyDMaterialsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().checkMaterialsMenuPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyDSchedulesLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().checkSchedulesMenuPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifyDReportsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().checkReportsMenuPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifyDSettingsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().checkSettingsMenuPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifyDSubmittalsPageNavigation(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		boolean flag = new SubmittalsPage().checkSubmittalSearchBoxPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifyDMaterialsPageNavigation(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		boolean flag = new MaterialsPage().checkMaterialSearchBoxPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	
	
}