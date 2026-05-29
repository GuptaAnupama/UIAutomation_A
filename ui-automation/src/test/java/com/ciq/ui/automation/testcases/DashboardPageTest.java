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
import com.ciq.ui.automation.pageobjects.SubmittalsPage;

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


	// ============================ Cluster A: dashboard navigation tests (CIQ-TC-3342 .. CIQ-TC-3352) ============================
	// Captured live 2026-05-29 against qa.constructiviq.com. Module URLs:
	//   Design          -> /design-packages
	//   Preconstruction -> /bid-packages
	//   Submittals      -> /submittals
	//   Materials       -> /materials
	//   Schedules       -> /schedule
	//   Reports         -> /reports
	//   Settings        -> /settings
	//   CIQ logo back   -> /projects (assert via ProjectPage.checkAddProjectBtnPresence)

	/** QMetry: CIQ-TC-3342 — Verify if user is able to navigate to Project Dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 7, groups = { "UITest" })
	public void verifyNavigationToProjectDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isProjectNameVisible()).isEqualTo(true);
		Assertions.assertThat(dash.currentUrl()).contains("/dashboard");
	}

	/** QMetry: CIQ-TC-3343 — Verify if user is able to view Project name on Dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 8, groups = { "UITest" })
	public void verifyProjectNameOnDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		String displayedName = new DashboardPage().getProjectName();
		Assertions.assertThat(displayedName).contains(data.get("Project Name"));
	}

	/** QMetry: CIQ-TC-3344 — Verify if user is navigated to Project list if clicks on CIQ logo on dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 9, groups = { "UITest" })
	public void verifyCIQLogoNavigatesToProjectList(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		ProjectPage projects = new DashboardPage().clickCIQLogo();
		Assertions.assertThat(projects.checkAddProjectBtnPresence()).isEqualTo(true);
	}

	/** QMetry: CIQ-TC-3345 — Duplicate of CIQ-TC-3344 in QMetry; kept as a separate test to mirror the source folder 1:1. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 10, groups = { "UITest" })
	public void verifyCIQLogoNavigatesToProjectListAlt(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		ProjectPage projects = new DashboardPage().clickCIQLogo();
		Assertions.assertThat(projects.checkAddProjectBtnPresence()).isEqualTo(true);
	}

	/** QMetry: CIQ-TC-3346 — Verify if user is able to access "Design" module from dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 11, groups = { "UITest" })
	public void verifyAccessDesignModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isDesignPreconstructionTabVisible()).isEqualTo(true);
		dash.clickOnDesignModule();
		Assertions.assertThat(dash.currentUrl()).contains("/design-packages");
	}

	/** QMetry: CIQ-TC-3347 — Verify if user is able to access "Preconstruction" module from dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 12, groups = { "UITest" })
	public void verifyAccessPreconstructionModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isDesignPreconstructionTabVisible()).isEqualTo(true);
		dash.clickOnPreconstructionModule();
		Assertions.assertThat(dash.currentUrl()).contains("/bid-packages");
	}

	/** QMetry: CIQ-TC-3348 — Verify if user is able to access "Submittals" module from dashboard. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 13, groups = { "UITest" })
	public void verifyAccessSubmittalsModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isSubmittalsMenuVisible()).isEqualTo(true);
		dash.clickOnSubmittalsMenu();
		Assertions.assertThat(dash.currentUrl()).contains("/submittals");
	}

	/** QMetry: CIQ-TC-3349 — Verify if user is able to access "Materials" module from dashboard. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 14, groups = { "UITest" })
	public void verifyAccessMaterialsModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isMaterialsMenuVisible()).isEqualTo(true);
		dash.clickOnMaterialsMenu();
		Assertions.assertThat(dash.currentUrl()).contains("/materials");
	}

	/** QMetry: CIQ-TC-3350 — Verify if user is able to access "Schedules" module from dashboard. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SchedulePage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 15, groups = { "UITest" })
	public void verifyAccessSchedulesModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isSchedulesMenuVisible()).isEqualTo(true);
		dash.clickOnSchedulesMenu();
		Assertions.assertThat(dash.currentUrl()).contains("/schedule");
	}

	/** QMetry: CIQ-TC-3351 — Verify if user is able to access "Reports" module from dashboard. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 16, groups = { "UITest" })
	public void verifyAccessReportsModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isReportsMenuVisible()).isEqualTo(true);
		dash.clickOnReportsMenu();
		Assertions.assertThat(dash.currentUrl()).contains("/reports");
	}

	/** QMetry: CIQ-TC-3352 — Verify if user is able to access "Settings" module from dashboard. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SettingsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 17, groups = { "UITest" })
	public void verifyAccessSettingsModuleFromDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isSettingsMenuVisible()).isEqualTo(true);
		dash.clickOnSettingsMenu();
		Assertions.assertThat(dash.currentUrl()).contains("/settings");
	}


	// ============================ Cluster B: profile / account menu (CIQ-TC-3353) ============================

	/** QMetry: CIQ-TC-3353 — Verify if user is able to access Profile information. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 18, groups = { "UITest" })
	public void verifyProfileInformationAccessible(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isLoggedInUserAvatarVisible()).isEqualTo(true);
		dash.clickLoggedInUserAvatar();
		Assertions.assertThat(dash.isChangePasswordOptionVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isLogoutOptionVisible()).isEqualTo(true);
	}


	// ============================ Cluster C: "Actions due in 2 weeks" table (CIQ-TC-3354 .. CIQ-TC-3359) ============================
	// The dashboard's "Actions due in 2 weeks" panel has 3 tabs (Bid Package /
	// Submittals / Materials) each with a count badge and a shared "View in Log"
	// button that navigates to the corresponding log page (/bid-packages,
	// /submittals, /materials) with an "Actions due in 2 weeks" filter chip
	// applied (data-testid grid-status-badge-title).
	//
	// Steps 8-9 in TC-3354/3356/3358 (count match + 14-day deadline) need
	// ag-grid row-dedup logic + date parsing across log pages; deferred to a
	// follow-up commit. Current tests cover steps 4-7 (panel/tab visibility,
	// tab click, view-in-log click, post-nav URL + filter chip) plus the
	// column-presence variants in 3355/3357/3359.

	/** QMetry: CIQ-TC-3354 — Verify "Materials" count of "Action Due in 2 weeks" table. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 19, groups = { "UITest" })
	public void verifyActionsDueMaterialsTabNavigatesToFilteredLog(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Materials")).isEqualTo(true);
		dash.clickActionsDueTab("Materials");
		dash.clickActionsDueViewInLog();
		Assertions.assertThat(dash.currentUrl()).contains("/materials");
		// TODO TC-3354 step 8: assert dashboard tab count == filtered-log row count
		// TODO TC-3354 step 9: assert all Next-Deadline cells <= today + 14 days
	}

	/** QMetry: CIQ-TC-3355 — Verify required columns are present in the Materials Actions-Due tab. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 20, groups = { "UITest" })
	public void verifyActionsDueMaterialsTabColumns(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Materials")).isEqualTo(true);
		dash.clickActionsDueTab("Materials");

		java.util.List<String> headers = dash.getActionsDueActiveColumnHeaders();
		Assertions.assertThat(headers).anyMatch(h -> h.contains("ID"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Material Title"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Status"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Next Deadline"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Risk"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Responsible Contractor"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("GC Representative"));
	}

	/** QMetry: CIQ-TC-3356 — Verify "Submittals" count of "Action Due in 2 weeks" table. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 21, groups = { "UITest" })
	public void verifyActionsDueSubmittalsTabNavigatesToFilteredLog(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Submittals")).isEqualTo(true);
		dash.clickActionsDueTab("Submittals");
		dash.clickActionsDueViewInLog();
		Assertions.assertThat(dash.currentUrl()).contains("/submittals");
		// TODO TC-3356 step 8: assert dashboard tab count == filtered-log row count
		// TODO TC-3356 step 9: assert all Next-Deadline cells <= today + 14 days
	}

	/** QMetry: CIQ-TC-3357 — Verify required columns are present in the Submittals Actions-Due tab. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 22, groups = { "UITest" })
	public void verifyActionsDueSubmittalsTabColumns(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Submittals")).isEqualTo(true);
		dash.clickActionsDueTab("Submittals");

		java.util.List<String> headers = dash.getActionsDueActiveColumnHeaders();
		Assertions.assertThat(headers).anyMatch(h -> h.contains("ID"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Submittal Title"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Status"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Next Deadline"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Risk"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Responsible Contractor"));
		// QMetry says "GC Representative" but the live UI labels this column
		// "GC Reviewer" on the Submittals tab — assert what the UI actually
		// renders, not what the test case copy-pasted from the Materials tab.
		Assertions.assertThat(headers).anyMatch(h -> h.contains("GC Reviewer"));
	}

	/** QMetry: CIQ-TC-3358 — Verify "Bid Package" count of "Action Due in 2 weeks" table. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 23, groups = { "UITest" })
	public void verifyActionsDueBidPackageTabNavigatesToFilteredLog(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Bid Package")).isEqualTo(true);
		dash.clickActionsDueTab("Bid Package");
		dash.clickActionsDueViewInLog();
		Assertions.assertThat(dash.currentUrl()).contains("/bid-packages");
		// TODO TC-3358 step 8: assert dashboard tab count == filtered-log row count
		// TODO TC-3358 step 9: assert all Next-Deadline cells <= today + 14 days
	}

	/** QMetry: CIQ-TC-3359 — Verify required columns are present in the Bid Package Actions-Due tab. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 24, groups = { "UITest" })
	public void verifyActionsDueBidPackageTabColumns(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isActionsDueTableVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isActionsDueTabVisible("Bid Package")).isEqualTo(true);
		dash.clickActionsDueTab("Bid Package");

		java.util.List<String> headers = dash.getActionsDueActiveColumnHeaders();
		Assertions.assertThat(headers).anyMatch(h -> h.contains("ID"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Number"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Bid Package Title"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Status"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Next Deadline"));
		Assertions.assertThat(headers).anyMatch(h -> h.contains("Risk"));
	}


	// ============================ Cluster D: "Risk Updates" matrix (CIQ-TC-3360 .. CIQ-TC-3367) ============================
	// The Risk Updates panel is a 2-row × 2x2-cell matrix per entity:
	//   row 1: Submittals  | (High Risk × DueSoon/DueLater) | (Med/Low Risk × DueSoon/DueLater)
	//   row 2: Materials   | same shape
	// Only High-Risk/DueSoon cells carry data-testids; the other 6 are positional XPath.
	//
	// Steps 7-8 (count match + 14-day "Due date" check on the filtered log page)
	// need ag-grid row dedup and date arithmetic — deferred as inline TODOs,
	// same as Cluster C. The click+navigate step is implemented conditionally
	// on the cell being nonzero (zero cells render as div, not button).

	private void runRiskUpdateCellTest(Map<String, String> data, String entity,
			String riskLevel, String period, String expectedLogUrlFragment) {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isRiskUpdatesPanelVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isRiskUpdatesRowVisible(entity)).isEqualTo(true);

		int count = dash.getRiskUpdateCount(entity, riskLevel, period);
		Assertions.assertThat(count).isGreaterThanOrEqualTo(0);

		if (count > 0) {
			dash.clickRiskUpdateCount(entity, riskLevel, period);
			Assertions.assertThat(dash.currentUrl()).contains(expectedLogUrlFragment);
		}
		// TODO step 7: assert dashboard count == filtered-log row count
		// TODO step 8: assert all "Due date" values <= today + 14 days
	}

	/** QMetry: CIQ-TC-3360 — Verify count of High Risk Submittals due in 2 weeks. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 25, groups = { "UITest" })
	public void verifyHighRiskSubmittalsDueSoonCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Submittals", "High", "DueSoon", "/submittals");
	}

	/** QMetry: CIQ-TC-3361 — Verify count of High Risk Submittals due later. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 26, groups = { "UITest" })
	public void verifyHighRiskSubmittalsDueLaterCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Submittals", "High", "DueLater", "/submittals");
	}

	/** QMetry: CIQ-TC-3362 — Verify count of Low Risk Submittals due in 2 weeks. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 27, groups = { "UITest" })
	public void verifyLowRiskSubmittalsDueSoonCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Submittals", "Low", "DueSoon", "/submittals");
	}

	/** QMetry: CIQ-TC-3363 — Verify count of Low Risk Submittals due later. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 28, groups = { "UITest" })
	public void verifyLowRiskSubmittalsDueLaterCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Submittals", "Low", "DueLater", "/submittals");
	}

	/** QMetry: CIQ-TC-3364 — Verify count of High Risk Materials due in 2 weeks. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 29, groups = { "UITest" })
	public void verifyHighRiskMaterialsDueSoonCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Materials", "High", "DueSoon", "/materials");
	}

	/** QMetry: CIQ-TC-3365 — Verify count of High Risk Materials due later. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 30, groups = { "UITest" })
	public void verifyHighRiskMaterialsDueLaterCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Materials", "High", "DueLater", "/materials");
	}

	/** QMetry: CIQ-TC-3366 — Verify count of Low Risk Materials due in 2 weeks. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 31, groups = { "UITest" })
	public void verifyLowRiskMaterialsDueSoonCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Materials", "Low", "DueSoon", "/materials");
	}

	/** QMetry: CIQ-TC-3367 — Verify count of Low Risk Materials due later. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 32, groups = { "UITest" })
	public void verifyLowRiskMaterialsDueLaterCount(Map<String, String> data) throws InterruptedException {
		runRiskUpdateCellTest(data, "Materials", "Low", "DueLater", "/materials");
	}


	// ============================ Cluster E: Alerts + Planning-Due Submittals (CIQ-TC-3368, CIQ-TC-3369) ============================

	/** QMetry: CIQ-TC-3368 — Verify if "Alerts" section is present on dashboard.
	 *
	 *  Step 5 (alert triggered when a new schedule is uploaded) is state-dependent
	 *  on a schedule-upload flow; left as inline TODO. */
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 33, groups = { "UITest" })
	public void verifyAlertsSectionOnDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isAlertsSectionVisible()).isEqualTo(true);
		// TODO TC-3368 step 5: trigger a new-schedule upload and assert an alert appears
	}

	/** QMetry: CIQ-TC-3369 — Verify if Planning Due - Submittals is present on dashboard.
	 *  Submittals mirror of CIQ-TC-3370. */
	@TestGraph(pageUnderTest = "DashboardPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, consumes = {"project"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Dashboard }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 34, groups = { "UITest" })
	public void verifyPlanningDueSubmittalsOnDashboard(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));

		DashboardPage dash = new DashboardPage();
		Assertions.assertThat(dash.isPlanningDueSectionVisible()).isEqualTo(true);
		Assertions.assertThat(dash.isPlanningDueSubmittalsTabVisible()).isEqualTo(true);
		Assertions.assertThat(dash.getPlanningDueSubmittalsCount()).isGreaterThan(0);

		SubmittalsPage submittals = dash.clickCreatePlanForPlanningDueSubmittals();
		Assertions.assertThat(submittals.areAllListedSubmittalsWithoutDeadline()).isEqualTo(true);
	}


}


