package com.ciq.perf.automation.pageobjects;

import com.ciq.perf.automation.driver.PlaywrightManager;

public final class DashboardPage extends BasePage {
	
	
//============================================= PAGE LOCATORS ===========================================// 	
	
	private final String submittalHeader = "//span[@class='text-black text-xl font-semibold' and contains(text(),'Submittals')]";
	private final String submittalsMenu   = "//div[@class='font-medium' and contains(text(),'Submittals')]";
	private final String materialsMenu    = "//div[@class='font-medium' and contains(text(),'Materials')]";
	private final String materialHeader    = "//span[@class='text-black text-xl font-semibold' and contains(text(),'Materials')]";
	private final String schedulesMenu    = "//div[@class='font-medium' and contains(text(),'Schedules')]";
	private final String schedulesHeader    = "//div[@class='text-black text-xl font-semibold pl-1' and contains(text(),'Schedules')]";
	private final String submittalSearch = "//input[@class='ant-input'][@placeholder='Search Submittals']";
	private final String submittalTitle = "//div[@data-testid='title' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String submittalLogItems = "//div[@data-testid='log-items-count' and contains(text(),'1 of')]";
	private final String submittalDetailsHeader = "//div[@data-testid='submittal-header-title' and contains(text(),'Submittal Details')]";
	private final String materialSearch = "//input[@placeholder='Search Materials']";
	private final String materialLogItems = "//div[@data-testid='material-header-stats']//div[contains(@class,'flex-wrap items-center')]";
	private final String materialDetailsHeader = "//div[@data-testid='feature-header-title' and contains(text(),'Material Details')]";
	private final String materialTitle = "//div[@data-testid='name' and @class='truncated-text-container truncate max-w-full w-full ']";
	
// ============================================= CONSTRUCTOR =========================================== //
	  
    public DashboardPage() {
        this.page = PlaywrightManager.getPage(); // thread-local
    }

//============================================= PAGE LOCATORS ===========================================// 

    public void clickOnSubmittalsMenu() {
        doClick(submittalsMenu, "Submittals Menu");
        isElementVisible(submittalHeader);
    }

    public void clickOnMaterialsMenu() {
        doClick(materialsMenu, "Materials Menu");
        isElementVisible(materialHeader);
    }
    
    public void clickOnSchedulesMenu() {
        doClick(schedulesMenu, "Materials Menu");
        isElementVisible(schedulesHeader);
    }

	public void clickSubmittalTitle() throws InterruptedException {
		doClick(submittalTitle, "Submittal title header is clicked");
		isElementVisible(submittalDetailsHeader);
	}
	
	public void searchSubmittal(String submittal) throws InterruptedException {
		doInputWithClear(submittalSearch, submittal,"Text to search is entered");
		isElementVisible(submittalLogItems);
	}
	
	public void clickMaterialTitle() throws InterruptedException {	
		doClick(materialTitle,"Material title is clicked");
		isElementVisible(materialDetailsHeader);
	}
	
	public void searchMaterial(String material) throws InterruptedException {
		doInputWithClear(materialSearch, material, "Search text is entered");
		isElementVisible(materialLogItems);
	}
}
