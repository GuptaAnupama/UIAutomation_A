package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.pageobjects.BidPage;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.DesignPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.MaterialsPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;
import com.ciq.ui.automation.pageobjects.SubmittalsPage;

/**
 * <p>CIQ-11728 &mdash; Retain the search text in a log even after the user
 * navigates out and returns; an explicit clear stays cleared.</p>
 *
 * <p>Covers the five linked QMetry cases:</p>
 * <ul>
 *   <li>CIQ-TC-5869 &mdash; Design log retention</li>
 *   <li>CIQ-TC-5871 &mdash; Submittal log retention</li>
 *   <li>CIQ-TC-5873 &mdash; Material log retention</li>
 *   <li>CIQ-TC-5870 &mdash; Bid (Preconstruction) log retention</li>
 *   <li>CIQ-TC-5875 &mdash; searched text can be cleared on every log</li>
 * </ul>
 *
 * <p>Login credentials, subscription and project come from the QMetry cases'
 * shared parameter dataset (data-driven via testdata.xlsx).</p>
 */
@TestGraph(pageUnderTest = "DesignPage",
		pagesTouched = { "LoginPage", "ProjectPage", "DashboardPage", "DesignPage", "BidPage", "SubmittalsPage", "MaterialsPage" },
		consumes = { "project" },
		requirementLinks = { "CIQ-11728" })
public final class SearchRetentionTest extends BaseTest {

	private SearchRetentionTest() {}

	private void login(Map<String, String> data) {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().openProjectFromSearch(data.get("Project Name"));
	}

	// CIQ-TC-5869 — Design log: search, go to Submittals, return, text retained.
	@FrameworkAnnotations(author = { "Anupama" }, category = { CategoryType.REGRESSION, CategoryType.Design }, suites = { TestSuite.REGRESSION })
	@Test(priority = 1, groups = { "UITest" })
	public void verifyDesignSearchTextRetainedAfterNavigation(Map<String, String> data) throws InterruptedException {
		String searchText = "test1";
		login(data);

		new DashboardPage().openDesignPackageLog().searchDesignPackage(searchText);
		new DashboardPage().openSubmittalsLog();
		new DashboardPage().openDesignPackageLog();

		Assertions.assertThat(new DesignPage().getRetainedSearchText()).isEqualTo(searchText);
	}

	// CIQ-TC-5871 — Submittal log: search, go to Materials, return, text retained.
	@FrameworkAnnotations(author = { "Anupama" }, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION })
	@Test(priority = 2, groups = { "UITest" })
	public void verifySubmittalSearchTextRetainedAfterNavigation(Map<String, String> data) throws InterruptedException {
		String searchText = "sample";
		login(data);

		new DashboardPage().openSubmittalsLog();
		new SubmittalsPage().searchSubmittalLog(searchText);
		new DashboardPage().openMaterialsLog();
		new DashboardPage().openSubmittalsLog();

		Assertions.assertThat(new SubmittalsPage().getRetainedSearchText()).isEqualTo(searchText);
	}

	// CIQ-TC-5873 — Material log: search, go to Submittals, return, text retained.
	@FrameworkAnnotations(author = { "Anupama" }, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION })
	@Test(priority = 3, groups = { "UITest" })
	public void verifyMaterialSearchTextRetainedAfterNavigation(Map<String, String> data) throws InterruptedException {
		String searchText = "mat1";
		login(data);

		new DashboardPage().openMaterialsLog();
		new MaterialsPage().searchMaterialLog(searchText);
		new DashboardPage().openSubmittalsLog();
		new DashboardPage().openMaterialsLog();

		Assertions.assertThat(new MaterialsPage().getRetainedSearchText()).isEqualTo(searchText);
	}

	// CIQ-TC-5870 — Bid (Preconstruction) log: search, go to Submittals, return, text retained.
	@FrameworkAnnotations(author = { "Anupama" }, category = { CategoryType.REGRESSION, CategoryType.Design }, suites = { TestSuite.REGRESSION })
	@Test(priority = 4, groups = { "UITest" })
	public void verifyBidSearchTextRetainedAfterNavigation(Map<String, String> data) throws InterruptedException {
		String searchText = "abc";
		login(data);

		new DashboardPage().openPreconstructionBidLog().searchBidPackage(searchText);
		new DashboardPage().openSubmittalsLog();
		new DashboardPage().openPreconstructionBidLog();

		Assertions.assertThat(new BidPage().getRetainedSearchText()).isEqualTo(searchText);
	}

	// CIQ-TC-5875 — an explicit clear on each log leaves the search field empty.
	@FrameworkAnnotations(author = { "Anupama" }, category = { CategoryType.REGRESSION, CategoryType.Design }, suites = { TestSuite.REGRESSION })
	@Test(priority = 5, groups = { "UITest" })
	public void verifyAllLogSearchTextsCanBeCleared(Map<String, String> data) throws InterruptedException {
		login(data);

		DesignPage design = new DashboardPage().openDesignPackageLog();
		design.searchDesignPackage("test1").clearSearchText();
		Assertions.assertThat(design.getSearchText()).isEmpty();

		BidPage bid = new DashboardPage().openPreconstructionBidLog();
		bid.searchBidPackage("abc").clearSearchText();
		Assertions.assertThat(bid.getSearchText()).isEmpty();

		SubmittalsPage submittals = new DashboardPage().openSubmittalsLog();
		submittals.searchSubmittalLog("sample").clearSearchText();
		Assertions.assertThat(submittals.getSearchText()).isEmpty();

		MaterialsPage materials = new DashboardPage().openMaterialsLog();
		materials.searchMaterialLog("mat1").clearSearchText();
		Assertions.assertThat(materials.getSearchText()).isEmpty();
	}
}
