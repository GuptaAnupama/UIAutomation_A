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

	// Cluster C: "Actions due in 2 weeks" table — tablist + view-in-log button
	// are data-testid'd; individual tabs are identified by their visible text.
	private final String actionsDueTableTitle             = "//div[contains(@class,'box-header') and normalize-space()='Actions due in 2 weeks']";
	private final String actionsDueViewInLogBtn           = "//*[@data-testid='index-button-view-in-log']";
	private final String actionsDueActiveColumnHeaders    = "//*[@data-testid='index-tabs-action-items']//div[contains(@class,'ant-tabs-tabpane-active')]//*[starts-with(@data-testid,'ag-header-cell:colId=')]";

	// Cluster D: "Risk Updates" 2x2x2 matrix (entity × riskLevel × period).
	// Only the High-Risk / Due-soon cells carry data-testids
	// (high-risk-due-soon-button-0 = Submittals row, -1 = Materials row).
	// The other 6 cells share class="text-matrix-box" with no testid, so we
	// locate them positionally relative to the row label.
	private final String riskUpdatesTitle                 = "//div[contains(@class,'box-header') and normalize-space()='Risk Updates']";

	// Cluster E: Alerts section + Planning-Due Submittals sub-block.
	// The Alerts section header has no data-testid (same shape as the
	// Planning Due section header). The Submittals sub-block of Planning
	// Due is anchored on its View-in-log button which carries
	// data-testid="index-button-create-plan-snpd" (parallel to -mnpd
	// for Materials used by CIQ-TC-3370).
	private final String alertsSectionHeader              = "//div[contains(@class,'box-header') and normalize-space()='Alerts']";
	private final String planningDueSubmittalsBlockHeader = "//*[@data-testid='index-button-create-plan-snpd']/ancestor::div[contains(@class,'box-border')][1]//div[contains(@class,'box-header') and normalize-space()='Submittals']";
	private final String planningDueSubmittalsCount       = planningDueSubmittalsBlockHeader + "/following-sibling::div[1]";
	private final String planningDueSubmittalsViewBtn     = "//*[@data-testid='index-button-create-plan-snpd']";

	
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

	    // Live nav labels differ from the stale designPreconstructionTab locator
	    // above: the menu reads "Precon" and reveals a "Design" option on hover.
	    // These text-based locators work both from the project dashboard and from
	    // other log pages (where the nav markup is not the dashboard's font-medium
	    // cards). Captured against qa.constructiviq.com for CIQ-11728.
	    private final String preconMenu           = "//div[normalize-space(text())='Precon']";
	    private final String designMenuItem       = "//div[normalize-space(text())='Design']";
	    private final String preconstructionItem  = "//div[normalize-space(text())='Preconstruction']";
	    private final String submittalsLink       = "//a[contains(@href,'/submittals')]";
	    private final String materialsLink        = "//a[contains(@href,'/materials')]";

	    /** Hover the Precon menu and open the Design Package log. */
	    public DesignPage openDesignPackageLog() {
	        hoverElement(preconMenu, "Precon Menu");
	        doClick(designMenuItem, "Design Menu Option");
	        page.waitForURL(url -> url.contains("design-packages"));
	        return new DesignPage();
	    }

	    /** Hover the Precon menu and open the Preconstruction (Bid Packages) log. */
	    public BidPage openPreconstructionBidLog() {
	        hoverElement(preconMenu, "Precon Menu");
	        doClick(preconstructionItem, "Preconstruction Menu Option");
	        page.waitForURL(url -> url.contains("bid-packages"));
	        return new BidPage();
	    }

	    /** Open the Submittal log via its nav link (works from any log page). */
	    public SubmittalsPage openSubmittalsLog() {
	        doClick(submittalsLink, "Submittals Nav Link");
	        page.waitForURL(url -> url.contains("submittals"));
	        page.waitForTimeout(2000); // let the log settle before navigating away again
	        return new SubmittalsPage();
	    }

	    /** Open the Material log via its nav link (works from any log page). */
	    public MaterialsPage openMaterialsLog() {
	        doClick(materialsLink, "Materials Nav Link");
	        page.waitForURL(url -> url.contains("materials"));
	        page.waitForTimeout(2000); // let the log settle before navigating away again
	        return new MaterialsPage();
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

	    // --- Cluster C: "Actions due in 2 weeks" table helpers ---

	    private String actionsDueTabLocator(String tabName) {
	        // Match a tab whose visible text contains the given tab name.
	        return "//*[@data-testid='index-tabs-action-items']//*[@role='tab'][contains(normalize-space(.), '" + tabName + "')]";
	    }

	    public boolean isActionsDueTableVisible() {
	        boolean visible = waitForElementVisible(actionsDueTableTitle, 40000);
	        ExtentLogger.pass("Actions Due in 2 weeks table visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isActionsDueTabVisible(String tabName) {
	        boolean visible = isElementVisible(actionsDueTabLocator(tabName));
	        ExtentLogger.pass("Actions Due " + tabName + " tab visibility: " + visible, true);
	        return visible;
	    }

	    public DashboardPage clickActionsDueTab(String tabName) {
	        doClick(actionsDueTabLocator(tabName), "Actions Due " + tabName + " tab");
	        return this;
	    }

	    /** Reads the count badge embedded in the tab's text (e.g. "Materials3" -> 3). */
	    public int getActionsDueTabCount(String tabName) {
	        String text = getText(actionsDueTabLocator(tabName));
	        String digits = text.replace(tabName, "").replaceAll("\\D", "");
	        int count = digits.isEmpty() ? 0 : Integer.parseInt(digits);
	        ExtentLogger.pass("Actions Due " + tabName + " tab count: " + count, true);
	        return count;
	    }

	    /** Visible column header texts in the currently-active Actions-Due tabpanel. */
	    public java.util.List<String> getActionsDueActiveColumnHeaders() {
	        java.util.List<String> headers = getTextList(actionsDueActiveColumnHeaders);
	        ExtentLogger.pass("Actions Due active columns: " + headers, true);
	        return headers;
	    }

	    /** Clicks the "View in Log" button next to the Actions-Due tablist. Destination
	     *  page (/materials, /submittals, /bid-packages) depends on the active tab. */
	    public void clickActionsDueViewInLog() {
	        doClick(actionsDueViewInLogBtn, "Actions Due View-in-Log button");
	    }

	    // --- Cluster D: "Risk Updates" matrix helpers ---

	    /** entity: "Submittals" or "Materials"
	     *  riskLevel: "High" or "Low"  (UI label is "High Risk" / "Medium / Low Risk")
	     *  period: "DueSoon" or "DueLater"
	     *
	     *  Cells are laid out row-major in a 2-col grid:
	     *    1 = HighRisk    + DueSoon  (only this column has data-testid)
	     *    2 = HighRisk    + DueLater
	     *    3 = Medium/Low  + DueSoon
	     *    4 = Medium/Low  + DueLater
	     */
	    private int riskCellIndex(String riskLevel, String period) {
	        boolean high = "High".equalsIgnoreCase(riskLevel);
	        boolean soon = "DueSoon".equalsIgnoreCase(period);
	        if (high && soon)   return 1;
	        if (high && !soon)  return 2;
	        if (!high && soon)  return 3;
	        return 4;
	    }

	    private String riskUpdateCellLocator(String entity, String riskLevel, String period) {
	        int idx = riskCellIndex(riskLevel, period);
	        // Cells of the Submittals/Materials row are the first 4 'text-matrix-box'
	        // divs following the entity label in document order.
	        return "(//div[descendant::div[normalize-space()='Risk Updates']]"
	             + "//div[normalize-space()='" + entity + "']"
	             + "/following::div[contains(@class,'text-matrix-box')])[" + idx + "]";
	    }

	    public boolean isRiskUpdatesPanelVisible() {
	        boolean visible = waitForElementVisible(riskUpdatesTitle, 40000);
	        ExtentLogger.pass("Risk Updates panel visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isRiskUpdatesRowVisible(String entity) {
	        String locator = "//div[descendant::div[normalize-space()='Risk Updates']]"
	                       + "//div[normalize-space()='" + entity + "']";
	        boolean visible = isElementVisible(locator);
	        ExtentLogger.pass("Risk Updates " + entity + " row visibility: " + visible, true);
	        return visible;
	    }

	    public int getRiskUpdateCount(String entity, String riskLevel, String period) {
	        String raw = getText(riskUpdateCellLocator(entity, riskLevel, period));
	        int count = Integer.parseInt(raw.replaceAll("\\D", ""));
	        ExtentLogger.pass("Risk Updates " + entity + "/" + riskLevel + "/" + period
	                + " count: " + count, true);
	        return count;
	    }

	    /** Clicks the count cell. Only effective when the count is &gt; 0 (then the cell
	     *  renders as a button that navigates to the corresponding filtered log page);
	     *  zero-count cells render as a plain div and clicking is a no-op. */
	    public void clickRiskUpdateCount(String entity, String riskLevel, String period) {
	        doClick(riskUpdateCellLocator(entity, riskLevel, period),
	                "Risk Updates " + entity + "/" + riskLevel + "/" + period + " count");
	    }

	    // --- Cluster E: Alerts + Planning-Due Submittals helpers ---

	    public boolean isAlertsSectionVisible() {
	        boolean visible = waitForElementVisible(alertsSectionHeader, 40000);
	        ExtentLogger.pass("Alerts section visibility: " + visible, true);
	        return visible;
	    }

	    public boolean isPlanningDueSubmittalsTabVisible() {
	        boolean visible = isElementVisible(planningDueSubmittalsBlockHeader);
	        ExtentLogger.pass("Planning Due Submittals block visibility: " + visible, true);
	        return visible;
	    }

	    public int getPlanningDueSubmittalsCount() {
	        String raw = getText(planningDueSubmittalsCount);
	        int count = Integer.parseInt(raw.replaceAll("\\D", ""));
	        ExtentLogger.pass("Planning Due Submittals count: " + count, true);
	        return count;
	    }

	    public SubmittalsPage clickCreatePlanForPlanningDueSubmittals() {
	        doClick(planningDueSubmittalsViewBtn, "Planning Due Submittals View-in-log button");
	        return new SubmittalsPage();
	    }

}
