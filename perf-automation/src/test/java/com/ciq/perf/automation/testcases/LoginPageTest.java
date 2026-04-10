package com.ciq.perf.automation.testcases;

import org.testng.annotations.Test;

import com.ciq.perf.automation.enums.CategoryType;
import com.ciq.perf.automation.utils.PerformanceUtils;
import com.ciq.perf.automation.utils.WaitUtils;
import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.perf.automation.pageobjects.DashboardPage;
import com.ciq.perf.automation.pageobjects.LoginPage;


public final class LoginPageTest extends BaseTest {

	private LoginPageTest() {}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 1, groups = {"Perf Test" })
	public void loginTest() throws InterruptedException {
		PerformanceUtils.measureActionTime("Login_LoadTime", () -> {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();
		
		WaitUtils.waitForURL(page, "**/projects");
		WaitUtils.waitForElementVisible(page, "[data-testid='feature-entity-name']");
		WaitUtils.waitForNetworkIdle(page);
		});
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 2, groups = {"Perf Test" })
	public void viewDashboardPageTest() throws InterruptedException {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();	
		PerformanceUtils.measureActionTime("DashboardPage_LoadTime", () -> {		
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		
		WaitUtils.waitForURL(page, "**/dashboard");
		WaitUtils.waitForElementVisible(page, "text=Dashboards");	
		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 3, groups = {"Perf Test" })
	public void viewSubmittalLogPage() throws InterruptedException {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		
		PerformanceUtils.measureActionTime("SubmittalLogPage_LoadTime", () -> {		
		new DashboardPage().clickOnSubmittalsMenu();
		WaitUtils.waitForURL(page, "**/submittals");	
		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 4, groups = {"Perf Test" })
	public void viewSubmittalDetailsPage()  {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		
		PerformanceUtils.measureActionTime("SubmittalDetailsPage_LoadTime", () -> {		
		new DashboardPage().clickOnSubmittalsMenu();
		try {
			new DashboardPage().searchSubmittal("S1");
			new DashboardPage().clickSubmittalTitle();
		} catch (InterruptedException e) {}

		WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 5, groups = {"Perf Test" })
	public void viewMaterialLogPage() throws InterruptedException {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		
		PerformanceUtils.measureActionTime("MaterialLogPage_LoadTime", () -> {		
		new DashboardPage().clickOnMaterialsMenu();
		WaitUtils.waitForURL(page, "**/materials");	
		WaitUtils.waitForNetworkIdle(page);
		
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = {CategoryType.Login})
	@Test(priority = 6, groups = {"Perf Test" })
	public void viewMaterialDetailsPage()  {
		new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@87654321","00_UI_TestAutomation").clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		
		PerformanceUtils.measureActionTime("MaterialDetailsPage_LoadTime", () -> {		
		new DashboardPage().clickOnMaterialsMenu();
		try {
			new DashboardPage().searchMaterial("M1");
			new DashboardPage().clickMaterialTitle();
		} catch (InterruptedException e) {}

		WaitUtils.waitForNetworkIdle(page);
		});
	}
}