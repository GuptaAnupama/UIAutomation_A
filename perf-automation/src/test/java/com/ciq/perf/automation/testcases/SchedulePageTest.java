package com.ciq.perf.automation.testcases;

import java.awt.AWTException;
import java.io.IOException;
import org.testng.annotations.Test;

import com.ciq.perf.automation.enums.CategoryType;
import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.perf.automation.pageobjects.DashboardPage;
import com.ciq.perf.automation.pageobjects.LoginPage;
import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.pageobjects.SchedulePage;
import com.ciq.perf.automation.utils.PerformanceUtils;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.ciq.perf.automation.utils.WaitUtils;

public final class SchedulePageTest extends BaseTest {

	private SchedulePageTest() {}
	
	private static final String USERNAME = PropertyUtils.getValue(ConfigProperties.USERNAME);
	private static final String PASSWORD = PropertyUtils.getValue(ConfigProperties.PASSWORD);
	private static final String SUBSCRIPTION = PropertyUtils.getValue(ConfigProperties.SUBSCRIPTION);
	private static final String PROJECT_NAME = PropertyUtils.getValue(ConfigProperties.PROJECT_NAME);
	private static final String SUBMITTAL_SEARCH = PropertyUtils.getValue(ConfigProperties.SUBMITTAL_SEARCH);
	private static final String MATERIAL_SEARCH = PropertyUtils.getValue(ConfigProperties.MATERIAL_SEARCH);
	private static final String ACTIVITY_SEARCH = PropertyUtils.getValue(ConfigProperties.ACTIVITY_SEARCH);
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule })	
	@Test(priority = 1, groups = { "Functional" })
	public void verifySubmittalToMaterialLinkingAndUnlinking() throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSchedulesMenu();

		SchedulePage sp = new SchedulePage();
		
		PerformanceUtils.measureActionTime("SubmittalLinkingDropdownList_LoadTime", () -> {	
			sp.openSubmittalListDropdown();
			WaitUtils.waitForNetworkIdle(page);
		});
		
		sp.selectSubmittalForLinking("1260");
		
		PerformanceUtils.measureActionTime("SubmittalLinkingActivityList_LoadTime", () -> {	
			sp.openActivityListDropdown();
			WaitUtils.waitForNetworkIdle(page);
		});
		
		sp.clickCancel();
		
		PerformanceUtils.measureActionTime("SubmittalwithMaterialLinking_LoadTime", () -> {	
			sp.submittalToMaterialLinking("1820");
			WaitUtils.waitForNetworkIdle(page);
		});
		
		PerformanceUtils.measureActionTime("SubmittalwithMaterialUnlinking_LoadTime", () -> {	
			sp.submittalToMaterialUnlinking();
			WaitUtils.waitForNetworkIdle(page);
		});		
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule })	
	@Test(priority = 2, groups = { "Functional" })
	public void verifySubmittalToMaterialAndActivityLinkingAndUnlinking() throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSchedulesMenu();

		SchedulePage sp = new SchedulePage();
		
		PerformanceUtils.measureActionTime("SubmittalToMaterialAndActivityLinking_LoadTime", () -> {	
			sp.submittalToMaterialAndActivityWithStartDateLinking("1260", "1820", "ICM.B2.2026","start_date");
			WaitUtils.waitForNetworkIdle(page);
		});
		
		PerformanceUtils.measureActionTime("SubmittalToMaterialAndActivityUnLinking_LoadTime", () -> {	
			sp.unlinkMaterialAndActivity();
			WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule })	
	@Test(priority = 3, groups = { "Functional" })
	public void verifyMaterialToActivityLinkingAndUnlinking() throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSchedulesMenu();

		SchedulePage sp = new SchedulePage();
		
		PerformanceUtils.measureActionTime("MaterialListDropdown_LoadTime", () -> {	
			sp.openMaterialListDropdown();
			WaitUtils.waitForNetworkIdle(page);
		});
		
		sp.selectMaterialForLinking("1852");
		
		PerformanceUtils.measureActionTime("MaterialActivity_LoadTime", () -> {	
			sp.openMaterialActivityListDropdown();
			WaitUtils.waitForNetworkIdle(page);
		});
		
		PerformanceUtils.measureActionTime("MaterialToActivityLinking_LoadTime", () -> {	
			sp.materialToActivityLinking("ICM.B2.2026","start_date");
			WaitUtils.waitForNetworkIdle(page);
		});
		
		PerformanceUtils.measureActionTime("MaterialToActivityUnlinking_LoadTime", () -> {	
			sp.materialToActivityUnlinking();
			WaitUtils.waitForNetworkIdle(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule })	
	@Test(priority = 4, groups = { "Functional" })
	public void verifyMaterialToSubmittalLinkingAndUnlinking() throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSchedulesMenu();

		SchedulePage sp = new SchedulePage();
		sp.openMaterialListDropdown();
		sp.selectMaterialForLinking("1852");
		
		PerformanceUtils.measureActionTime("MaterialToSubmittalLinking_LoadTime", () -> {	
			sp.materialToSubmittalLinking("1321");
			WaitUtils.waitForNetworkIdle(page);
		});
		
		PerformanceUtils.measureActionTime("MaterialToSubmittalUnlinking_LoadTime", () -> {	
			sp.unlinkMaterialToSubmittal();
			WaitUtils.waitForNetworkIdle(page);
		});
	} 
}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	