package com.ciq.ui.automation.testcases;

import java.io.IOException;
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
import com.ciq.ui.automation.pageobjects.MaterialsPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage"}, consumes = {"project"})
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyDSubmittalsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().isSubmittalsMenuVisible();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyDMaterialsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().isMaterialsMenuVisible();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyDSchedulesLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().isSchedulesMenuVisible();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifyDReportsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		boolean flag= new DashboardPage().isReportsMenuVisible();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 5, groups = { "UITest" })
	public void verifyDSettingsLinkPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();

		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		boolean flag= new DashboardPage().isSettingsMenuVisible();
		Assertions.assertThat(flag).isEqualTo(true);
	}


	/**
	 * QMetry: CIQ-TC-3370 — Verify if Planning Due - Materials is present on dashboard.
	 *
	 * Run against a project whose dashboard has at least one planning-due
	 * material (the "View in log" Materials sub-block only renders then).
	 * The "Deadline" assertion in the QMetry step maps to ag-grid's
	 * "Planned Date Of Next Milestone" column being empty for every listed row.
	 */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 6, groups = { "UITest" })
	public void verifyPlanningDueMaterialsOnDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();

		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isPlanningDueSectionVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isPlanningDueMaterialsTabVisible()).isEqualTo(true);
		Assertions.assertThat(dash.getPlanningDueMaterialsCount()).isGreaterThan(0);

		MaterialsPage materials = dash.clickCreatePlanForPlanningDueMaterials();
		Assertions.assertThat(materials.areAllListedMaterialsWithoutDeadline()).isEqualTo(true);
	}


}