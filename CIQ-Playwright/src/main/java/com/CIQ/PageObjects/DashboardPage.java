package com.CIQ.PageObjects;

import com.microsoft.playwright.Page;
import com.CIQ.Driver.PlaywrightManager;
import com.CIQ.Reports.ExtentLogger;

public final class DashboardPage extends BasePage {
	private final Page page;
	
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final String projectNameLabel = "//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String submittalsMenu   = "//div[@class='font-medium' and contains(text(),'Submittals')]";
	private final String materialsMenu    = "//div[@class='font-medium' and contains(text(),'Materials')]";
	private final String schedulesMenu    = "//div[@class='font-medium' and contains(text(),'Schedules')]";
	private final String reportsMenu      = "//div[@class='pl-1' and contains(text(),'Reports')]";
	private final String settingsMenu     = "//div[@class='pl-1' and contains(text(),'Settings')]";

	
// ============================================= CONSTRUCTOR =========================================== //
	  
    public DashboardPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

//============================================= PAGE LOCATORS ===========================================// 

	    public String getProjectName() {
	        String name = getText(projectNameLabel);
	        ExtentLogger.pass("Project name fetched successfully: " + name, true);
	        return name;
	    }

	    public boolean isSubmittalsMenuVisible() {
	        boolean visible = isElementVisible(submittalsMenu);
	        ExtentLogger.pass("Submittals menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isMaterialsMenuVisible() {
	        boolean visible = isElementVisible(materialsMenu);
	        ExtentLogger.pass("Materials menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isSchedulesMenuVisible() {
	        boolean visible = isElementVisible(schedulesMenu);
	        ExtentLogger.pass("Schedules menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isReportsMenuVisible() {
	        boolean visible = isElementVisible(reportsMenu);
	        ExtentLogger.pass("Reports menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isSettingsMenuVisible() {
	        boolean visible = isElementVisible(settingsMenu);
	        ExtentLogger.pass("Settings menu visibility: " + visible, true);
	        return visible;
	    }

	   /* public SubmittalsPage clickOnSubmittalsMenu() {
	        doClick(submittalsMenu, "Submittals Menu");
	        return new SubmittalsPage(page);
	    }

	    public MaterialsPage clickOnMaterialsMenu() {
	        doClick(materialsMenu, "Materials Menu");
	        return new MaterialsPage(page);
	    }*/

	    public SchedulePage clickOnSchedulesMenu() {
	        doClick(schedulesMenu, "Schedules Menu");
	        return new SchedulePage();
	    }
}