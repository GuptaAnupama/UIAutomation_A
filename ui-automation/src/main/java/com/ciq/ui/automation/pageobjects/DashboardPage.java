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

	// "Planning Due" dashboard panel — the section header has no data-testid, so
	// it's located via XPath. The Materials sub-block only renders when there is
	// at least one planning-due material; the "View in log" button does carry a
	// data-testid (the older "create-plan-mnpd" id is kept for compatibility
	// even though the rendered label is now "View in log").
	private final String planningDueSectionHeader        = "//div[contains(@class,'box-header') and normalize-space()='Planning Due']";
	private final String planningDueMaterialsBlockHeader = "//*[@data-testid='index-button-create-plan-mnpd']/ancestor::div[contains(@class,'box-border')][1]//div[contains(@class,'box-header') and normalize-space()='Materials']";
	private final String planningDueMaterialsCount       = planningDueMaterialsBlockHeader + "/following-sibling::div[1]";
	private final String planningDueMaterialsViewBtn     = "//*[@data-testid='index-button-create-plan-mnpd']";

	// Cluster A: navigation/module-access locators.
	// CIQ logo carries a data-testid; the Design&Preconstruction dropdown
	// and its two options do not, so they're located by text via XPath.
	private final String ciqLogo                          = "//*[@data-testid='projectdashboardnavbar-link-app-logo']";
	private final String designPreconstructionTab         = "//div[normalize-space(text())='Design & Preconstruction']";
	private final String designModuleOption               = "//div[@class='font-medium' and normalize-space()='Design']";
	private final String preconstructionModuleOption      = "//div[@class='font-medium' and normalize-space()='Preconstruction']";

	// Cluster B: profile / account-menu locators (all data-testid'd).
	private final String loggedInUserAvatar               = "//*[@data-testid='account-menu-trigger']";
	private final String changePasswordOption             = "//*[@data-testid='change-password-button']";
	private final String logoutOption                     = "//*[@data-testid='logout-button']";

	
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

	    public boolean isPlanningDueSectionVisible() {
	        boolean visible = waitForElementVisible(planningDueSectionHeader, 40000);
	        ExtentLogger.pass("Planning Due section visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isPlanningDueMaterialsTabVisible() {
	        boolean visible = isElementVisible(planningDueMaterialsBlockHeader);
	        ExtentLogger.pass("Planning Due Materials block visibility: " + visible, true);
	        return visible;
	    }

	    public int getPlanningDueMaterialsCount() {
	        String raw = getText(planningDueMaterialsCount);
	        int count = Integer.parseInt(raw.replaceAll("\\D", ""));
	        ExtentLogger.pass("Planning Due Materials count: " + count, true);
	        return count;
	    }

	    public MaterialsPage clickCreatePlanForPlanningDueMaterials() {
	        doClick(planningDueMaterialsViewBtn, "Planning Due Materials View-in-log button");
	        return new MaterialsPage();
	    }

	    // --- Cluster A: project-dashboard navigation helpers ---

	    public boolean isProjectNameVisible() {
	        boolean visible = waitForElementVisible(projectNameLabel, 40000);
	        ExtentLogger.pass("Project name label visibility: " + visible, true);
	        return visible;
	    }

	    public ProjectPage clickCIQLogo() {
	        doClick(ciqLogo, "CIQ Logo");
	        return new ProjectPage();
	    }

	    public boolean isDesignPreconstructionTabVisible() {
	        boolean visible = waitForElementVisible(designPreconstructionTab, 40000);
	        ExtentLogger.pass("Design & Preconstruction tab visibility: " + visible, true);
	        return visible;
	    }

	    public void clickOnDesignModule() {
	        doClick(designPreconstructionTab, "Design & Preconstruction Tab");
	        doClick(designModuleOption, "Design Module Option");
	    }

	    public void clickOnPreconstructionModule() {
	        doClick(designPreconstructionTab, "Design & Preconstruction Tab");
	        doClick(preconstructionModuleOption, "Preconstruction Module Option");
	    }

	    public void clickOnReportsMenu() {
	        doClick(reportsMenu, "Reports Menu");
	    }

	    // Expose the current page URL so tests can assert post-click
	    // navigation landed on the expected module (the underlying
	    // page.url() helper is protected in BasePage).
	    public String currentUrl() {
	        return page.url();
	    }

	    // --- Cluster B: profile / account-menu helpers ---

	    public boolean isLoggedInUserAvatarVisible() {
	        boolean visible = waitForElementVisible(loggedInUserAvatar, 40000);
	        ExtentLogger.pass("Logged-in user avatar visibility: " + visible, true);
	        return visible;
	    }

	    public DashboardPage clickLoggedInUserAvatar() {
	        doClick(loggedInUserAvatar, "Logged-in User Avatar");
	        return this;
	    }

	    public boolean isChangePasswordOptionVisible() {
	        boolean visible = isElementVisible(changePasswordOption);
	        ExtentLogger.pass("Change Password option visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isLogoutOptionVisible() {
	        boolean visible = isElementVisible(logoutOption);
	        ExtentLogger.pass("Logout option visibility: " + visible, true);
	        return visible;
	    }

}
