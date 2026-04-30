package com.ciq.perf.automation.testcases;

import org.testng.annotations.Test;
import com.ciq.perf.automation.enums.CategoryType;
import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.perf.automation.pageobjects.DashboardPage;
import com.ciq.perf.automation.pageobjects.LoginPage;
import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.pageobjects.SubmittalsPage;
import com.ciq.perf.automation.utils.PerformanceUtils;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.ciq.perf.automation.utils.WaitUtils;

public final class SubmittalsPageTest extends BaseTest {
	private SubmittalsPageTest() {}

	// Read test data from config file
	private static final String USERNAME = PropertyUtils.getValue(ConfigProperties.USERNAME);
	private static final String PASSWORD = PropertyUtils.getValue(ConfigProperties.PASSWORD);
	private static final String SUBSCRIPTION = PropertyUtils.getValue(ConfigProperties.SUBSCRIPTION);
	private static final String PROJECT_NAME = PropertyUtils.getValue(ConfigProperties.PROJECT_NAME);
	private static final String SUBMITTAL_SEARCH = PropertyUtils.getValue(ConfigProperties.SUBMITTAL_SEARCH);


	
	/*@FrameworkAnnotations(author = { "Ragini" }, category = {CategoryType.Submittals })
	@Test(priority = 1, groups = { "Perf Test" }) 
	
	public void verifySubmittalBulkEditSpecifications() throws InterruptedException { 
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn(); 
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME); 
		new DashboardPage().clickOnSubmittalsMenu(); 
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SPEC SECTION"); 
		new SubmittalsPage().filterForStatusPendingAssignment();
		new SubmittalsPage().validateSpecifications();

		PerformanceUtils.measureActionTime("SubmittalBulkEditDetails_LoadTime", () -> { 
			try { 
				new SubmittalsPage().clickSBulkEditDetails(); 
				} 
			catch(InterruptedException e) { // TODO Auto-generated catch block
			e.printStackTrace(); 
			} 
			new SubmittalsPage().bulkEditSpecSection();
			WaitUtils.waitForURL(page, "/submittals");
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
		
		new SubmittalsPage().clearFilter();
	}*/

	@FrameworkAnnotations(author = { "Ragini" }, category = { CategoryType.Submittals })
	@Test(priority = 2, groups = { "Perf Test" })
	public void verifySubmittalBulkEditFloatDuration() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SUBMITTAL PLANNED FLOAT");
		new SubmittalsPage().filterForStatusPendingAssignment();
		new SubmittalsPage().validateSubmittalFloatDuration();

		PerformanceUtils.measureActionTime("SubmittalBulkEditFloatDuration_LoadTime", () -> {
			try {
				new SubmittalsPage().clickSBulkEditDurations();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				new SubmittalsPage().bulkEditSubmittalFloatDuration();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			WaitUtils.waitForURL(page, "**/submittals");
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 3, groups = { "Perf Test" })
	public void verifySubmittalInlineEditDeadlineDate() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("Deadline Date");
		new SubmittalsPage().searchSubmittal("1260");
		
		PerformanceUtils.measureActionTime("SubmittalInlineEditDeadlineDate_LoadTime", () -> {
		try {
			new SubmittalsPage().submittalInlineEditDeadlineDate();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		new SubmittalsPage().clearSubmittalInlineEditDeadlineDate();

		WaitUtils.waitForURL(page, "**/submittals");	
		WaitUtils.waitForNetworkIdle(page);
		WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 4, groups = { "Perf Test" })
	public void verifyManualDeadlineForSubmittalLinkedWithEightMaterials() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSubmittalsMenu();
		
		new SubmittalsPage().searchSubmittal("1403");
		new SubmittalsPage().clickSubmittalTitle();
		
		PerformanceUtils.measureActionTime("ManualDateForSubmittalLinkedWithEightMaterial_LoadTime", () -> { 
			try {
				new SubmittalsPage().addSubmittalDeadlineManually();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
		
		PerformanceUtils.measureActionTime("ClearManualDateForSubmittalLinkedWithEightMaterial_LoadTime", () -> { 
		new SubmittalsPage().clearSubmittalDeadlineManually();
		WaitUtils.waitForNetworkIdle(page);
		WaitUtils.waitForPageLoad(page);
		});
		
		PerformanceUtils.measureActionTime("ChangeMileStone2Duration_LoadTime", () -> { 
			new SubmittalsPage().changeMilestoneDuration();
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
			});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 5, groups = { "Perf Test" })
	public void verifyManualDeadlineForSubmittalLinkedWithNoMaterials() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSubmittalsMenu();
		
		new SubmittalsPage().searchSubmittal("1259");
		new SubmittalsPage().clickSubmittalTitle();
		
		PerformanceUtils.measureActionTime("ManualDateForSubmittalLinkedWithEightMaterial_LoadTime", () -> { 
			try {
				new SubmittalsPage().addSubmittalDeadlineManually();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});

		new SubmittalsPage().clearSubmittalDeadlineManually();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 6, groups = { "Perf Test" })
	public void verifyManualDeadlineForSubmittalLinkedWithTwoMaterials() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnSubmittalsMenu();
		
		new SubmittalsPage().searchSubmittal("1239");
		new SubmittalsPage().clickSubmittalTitle();
		
		PerformanceUtils.measureActionTime("ManualDateForSubmittalLinkedWithEightMaterial_LoadTime", () -> { 
			try {
				new SubmittalsPage().addSubmittalDeadlineManually();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});

		new SubmittalsPage().clearSubmittalDeadlineManually();
	}

}