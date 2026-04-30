package com.ciq.perf.automation.testcases;

import org.testng.annotations.Test;

import com.ciq.perf.automation.enums.CategoryType;
import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.perf.automation.pageobjects.DashboardPage;
import com.ciq.perf.automation.pageobjects.LoginPage;
import com.ciq.perf.automation.pageobjects.MaterialsPage;
import com.ciq.perf.automation.pageobjects.ProjectPage;
import com.ciq.perf.automation.utils.PerformanceUtils;
import com.ciq.perf.automation.utils.PropertyUtils;
import com.ciq.perf.automation.utils.WaitUtils;

public final class MaterialsPageTest extends BaseTest {

	private MaterialsPageTest() {}

	// Read test data from config file
	private static final String USERNAME = PropertyUtils.getValue(ConfigProperties.USERNAME);
	private static final String PASSWORD = PropertyUtils.getValue(ConfigProperties.PASSWORD);
	private static final String SUBSCRIPTION = PropertyUtils.getValue(ConfigProperties.SUBSCRIPTION);
	private static final String PROJECT_NAME = PropertyUtils.getValue(ConfigProperties.PROJECT_NAME);
	private static final String MATERIAL_SEARCH = PropertyUtils.getValue(ConfigProperties.MATERIAL_SEARCH);


		
	@FrameworkAnnotations(author = { "Ragini" }, category = {CategoryType.Materials })
	@Test(priority = 1, groups = { "Perf Test" }) 
	
	public void verifyMaterialBulkEditSpecifications() throws InterruptedException { 
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn(); 
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME); 
		new DashboardPage().clickOnMaterialsMenu(); 
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION"); 
		new MaterialsPage().validateSpecifications();

		PerformanceUtils.measureActionTime("MaterialsBulkEditDetails_LoadTime", () -> { 
			try { 
				new MaterialsPage().clickMBulkEditDetails(); 
				} 
			catch(InterruptedException e) { // TODO Auto-generated catch block
			e.printStackTrace(); 
			} 
			new MaterialsPage().bulkEditMaterialSpecifications();
			WaitUtils.waitForURL(page, "**/materials");
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = { "Ragini" }, category = {CategoryType.Materials })
	@Test(priority = 2, groups = { "Perf Test" }) 

	public void verifyMaterialBulkEditForPrepDuration() throws InterruptedException { 
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn(); 
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME); 
		new DashboardPage().clickOnMaterialsMenu(); 
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("DURATIONS"); 
		new MaterialsPage().validateMaterialOrderDuration();

		PerformanceUtils.measureActionTime("MaterialsBulkEditDuration_LoadTime", () -> { 
			try {
				new MaterialsPage().clickMBulkEditDurations();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				new MaterialsPage().bulkEditMaterialPrepDuration("5");
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForURL(page, "**/materials");
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = { "Ragini" }, category = {CategoryType.Materials })
	@Test(priority = 3, groups = { "Perf Test" }) 

	public void verifyMaterialBulkEditForFloatDuration() throws InterruptedException { 
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn(); 
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME); 
		new DashboardPage().clickOnMaterialsMenu(); 
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("PLANNED FLOAT"); 
		new MaterialsPage().validateMaterialFloatDuration();

		PerformanceUtils.measureActionTime("MaterialsBulkEditFloatDuration_LoadTime", () -> { 
			try {
				new MaterialsPage().clickMBulkEditDurations();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				new MaterialsPage().bulkEditMaterialFloatDuration("5");
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForURL(page, "**/materials");
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 4, groups = { "Perf Test" })
	public void verifyMaterialInlineEditDeadlineDate() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("Deadline Date");
		new MaterialsPage().searchMaterial("690");
		
		PerformanceUtils.measureActionTime("MaterialInlineEditDeadlineDate_LoadTime", () -> {
		try {
			new MaterialsPage().materialInlineEditDeadlineDate();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//new MaterialsPage().clearMaterialInlineEditDeadlineDate();
	
		WaitUtils.waitForNetworkIdle(page);
		WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 5, groups = { "Perf Test" })
	public void verifyMaterialDetailsTemplateChange() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().searchMaterial("1816");
		new MaterialsPage().clickMaterialTitle();
		
		PerformanceUtils.measureActionTime("MaterialDetailsTemplateChange_LoadTime", () -> {
		try {
			new MaterialsPage().changeMaterialTemplate();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		WaitUtils.waitForNetworkIdle(page);
		WaitUtils.waitForPageLoad(page);
		});
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Submittals })	
	@Test(priority = 6, groups = { "Perf Test" })
	public void verifyManualDeadlineForMaterial() throws InterruptedException {
		new LoginPage().doLogin(USERNAME, PASSWORD, SUBSCRIPTION).clickContinueBtn();	
		new ProjectPage().performExistingProjectSearch(PROJECT_NAME);
		new DashboardPage().clickOnMaterialsMenu();
		
		new MaterialsPage().searchMaterial("1816");
		new MaterialsPage().clickMaterialTitle();
		
		PerformanceUtils.measureActionTime("ManualDateForMaterial_LoadTime", () -> { 
			try {
				new MaterialsPage().addMaterialDeadlineManually();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
		
		PerformanceUtils.measureActionTime("ClearManualDateForMaterial_LoadTime", () -> {
			new MaterialsPage().clearMaterialDeadlineManually();
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
		
		PerformanceUtils.measureActionTime("UpdateMileStoneDurationOfMaterial_LoadTime", () -> {
			new MaterialsPage().changeMaterialMilestoneDuration();
			WaitUtils.waitForNetworkIdle(page);
			WaitUtils.waitForPageLoad(page);
		});
	}
}	


