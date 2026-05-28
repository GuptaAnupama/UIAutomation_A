package com.ciq.ui.automation.pageobjects;

import com.ciq.ui.automation.driver.PlaywrightManager;
import com.ciq.ui.automation.reports.ExtentLogger;
import com.ciq.ui.automation.utils.WaitUtils;

public final class DashboardPage extends BasePage {
	
	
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
	    	isElementVisible(projectNameLabel);
	        String name = getText(projectNameLabel);
	        ExtentLogger.pass("Project name fetched successfully: " + name, true);
	        return name;
	    }

	    public boolean isSubmittalsMenuVisible() {
	        boolean visible = waitForElementVisible(submittalsMenu,40000);
	        ExtentLogger.pass("Submittals menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isMaterialsMenuVisible() {
	        boolean visible = waitForElementVisible(materialsMenu,40000);
	        ExtentLogger.pass("Materials menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isSchedulesMenuVisible() {
	    	boolean visible = waitForElementVisible(schedulesMenu,40000);
	        ExtentLogger.pass("Schedules menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isReportsMenuVisible() {
	        boolean visible = waitForElementVisible(reportsMenu,40000);
	        ExtentLogger.pass("Reports menu visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isSettingsMenuVisible() {
	        boolean visible = waitForElementVisible(settingsMenu,40000);
	        ExtentLogger.pass("Settings menu visibility: " + visible, true);
	        return visible;
	    }

	    public SubmittalsPage clickOnSubmittalsMenu() {
	    	isElementVisible(submittalsMenu);
	        doClick(submittalsMenu, "Submittals Menu");
	        return new SubmittalsPage();
	    }

	    public MaterialsPage clickOnMaterialsMenu() {
	    	isElementVisible(materialsMenu);
	        doClick(materialsMenu, "Materials Menu");
	        return new MaterialsPage();
	    }

	    public SchedulePage clickOnSchedulesMenu() {
	    	isElementVisible(schedulesMenu);
	        doClick(schedulesMenu, "Schedules Menu");
	        return new SchedulePage();
	    }
	    
	    public SettingsPage clickOnSettingsMenu() {
	    	isElementVisible(settingsMenu);
	        doClick(settingsMenu, "Settings Menu");
	        return new SettingsPage();
	    }

}