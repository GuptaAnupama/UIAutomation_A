package com.ciq.perf.automation.testcases;

import org.testng.annotations.Test;

import com.ciq.perf.automation.enums.CategoryType;
import com.ciq.perf.automation.utils.PerformanceUtils;
import com.ciq.perf.automation.utils.WaitUtils;
import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.perf.automation.pageobjects.DashboardPage;
import com.ciq.perf.automation.pageobjects.LoginPage;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.ciq.perf.automation.enums.ConfigProperties;


public final class LoginPageTest extends BaseTest {

	private LoginPageTest() {}

	// Read test data from config file
	private static final String USERNAME = PropertyUtils.getValue(ConfigProperties.USERNAME);
	private static final String PASSWORD = PropertyUtils.getValue(ConfigProperties.PASSWORD);
	private static final String SUBSCRIPTION = PropertyUtils.getValue(ConfigProperties.SUBSCRIPTION);
	private static final String PROJECT_NAME = PropertyUtils.getValue(ConfigProperties.PROJECT_NAME);
	private static final String SUBMITTAL_SEARCH = PropertyUtils.getValue(ConfigProperties.SUBMITTAL_SEARCH);
	private static final String MATERIAL_SEARCH = PropertyUtils.getValue(ConfigProperties.MATERIAL_SEARCH);

	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 1, groups = {"Perf Test" })
	public void loginTest() throws InterruptedException {
		PerformanceUtils.measureActionTime("Login_LoadTime", () -> {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();
		
		WaitUtils.waitForURL(page, "**/projects");
		WaitUtils.waitForElementVisible(page, "[data-testid='feature-entity-name']");
		WaitUtils.waitForNetworkIdle(page);
		});
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 2, groups = {"Perf Test" })
	public void viewDashboardPageTest() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		PerformanceUtils.measureActionTime("DashboardPage_LoadTime", () -> {		
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		
		WaitUtils.waitForURL(page, "**/dashboard");
		WaitUtils.waitForElementVisible(page, "text=Dashboards");	
		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 3, groups = {"Perf Test" })
	public void viewSubmittalLogPage() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		
		PerformanceUtils.measureActionTime("SubmittalLogPage_LoadTime", () -> {		
		new DashboardPage().clickOnSubmittalsMenu();
		WaitUtils.waitForURL(page, "**/submittals");	
		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 4, groups = {"Perf Test" })
	public void viewSubmittalDetailsPage()  {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		
		PerformanceUtils.measureActionTime("SubmittalDetailsPage_LoadTime", () -> {		
		new DashboardPage().clickOnSubmittalsMenu();
		try {
			new DashboardPage().searchSubmittal(SUBMITTAL_SEARCH);
			new DashboardPage().clickSubmittalTitle();
		} catch (InterruptedException e) {}

		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 5, groups = {"Perf Test" })
	public void viewMaterialLogPage() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		
		PerformanceUtils.measureActionTime("MaterialLogPage_LoadTime", () -> {		
		new DashboardPage().clickOnMaterialsMenu();
		WaitUtils.waitForURL(page, "**/materials");	
		WaitUtils.waitForNetworkIdle(page);
		
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 6, groups = {"Perf Test" })
	public void viewMaterialDetailsPage()  {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		
		PerformanceUtils.measureActionTime("MaterialDetailsPage_LoadTime", () -> {		
		new DashboardPage().clickOnMaterialsMenu();
		try {
			new DashboardPage().searchMaterial(MATERIAL_SEARCH);
			new DashboardPage().clickMaterialTitle();
		} catch (InterruptedException e) {}

		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	
}