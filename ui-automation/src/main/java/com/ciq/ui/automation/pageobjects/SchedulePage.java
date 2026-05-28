package com.ciq.ui.automation.pageobjects;

import java.io.IOException;

import com.ciq.ui.automation.constants.FrameworkConstants;
import com.ciq.ui.automation.reports.ExtentLogger;
import com.ciq.ui.automation.utils.WaitUtils;


public final class SchedulePage extends BasePage {


// ============================================= PAGE LOCATORS =========================================== //
    
    private final String importScheduleButton = "//button[@class='ant-btn ant-btn-primary']//*[contains(text(),'Import Schedule')]";
    private final String attachmentAddButton = "//input[@type='file' or @data-testid='upload-file-schedule']";
    private final String scheduleNameText = "//input[@id='scheduleName']";
    private final String scheduleDate = "//div[@data-testid='schedule-date']//input[@placeholder='Select schedule date']";
    private final String selectDate = "(//td[contains(@class,'ant-picker-cell') and not(contains(@class,'ant-picker-cell-disabled'))])[1]";
    private final String scheduleImport = "//button[@data-testid='import-button' or @type='submit']/span";
    private final String scheduleImportedText = "//span[contains(text(),'Schedule imported successfully')]";
    private final String scheduleNameColumn = "//a[@class='gridNameLink truncate']//div[@class='truncated-text-container truncate max-w-full w-full ']";
    private final String scheduleDeleteButton = "//div[@col-id='action']//span[@aria-label='delete']";
    private final String scheduleDeleteOk = "//div[@class='ant-modal-confirm-btns']//button[@class='ant-btn ant-btn-primary']/span";
    private final String scheduleDeletedText = "//div[@class='ant-message-custom-content ant-message-success']//span[contains(text(),'Schedule deleted')]";

    private final String submittalLinkingMenu = "//div[@class='flex items-center' and contains(text(),'Submittal Linking')]";
    private final String materialLinkingMenu = "//div[@class='flex items-center' and contains(text(),'Material Linking')]";
    private final String submittalLinkingHeader = "//div[@data-testid='headertitleui-title-text']";  
    private final String materialLinkingHeader = "//div[@data-testid='headertitleui-title-text']";
    private final String selectSubmittalDropdown = "//button[@data-testid='dropdownentitynames-button' and contains(@class,'ant-btn-default ant-dropdown-trigger')]";
    private final String searchSubmittalFromDropdown = "//input[@data-testid='dropdownentitynames-search' and @placeholder='Search Submittal Here']";
    private final String searchMaterialFromDropdown = "//input[@data-testid='dropdownentitynames-search' and @placeholder='Search Material Here']";
    private final String selectSubmittalForLink = "//div[contains(@data-testid,'dropdownentitynames-option') and contains(@class,'ant-space-align-center linking-container')]";
    private final String addAssociatedMaterial = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button";
	private final String searchMaterialID = "//input[@data-testid='materiallisting-search-material-name-id' or @placeholder='Search Material Name or ID']";
	private final String materialIDCheckbox = "//input[@data-testid='materiallisting-checkbox-item']";
	private final String materialUnlink = "//div[@data-testid='featurerowmaterialcard-actions']//child::div[@data-testid='featurerowmaterialcard-unlink-button']";
	private final String linkMaterialSave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String successLinkMessage = "//span[contains(text(),'Successfully Updated!')]";
    private final String materialAssociatedActivity = "//div[@class='flex flex-col w-full features-card'][2]//button[@data-testid='featurerowmaterialcard-button-associate-activity']";
    private final String searchActivityID = "//input[@data-testid='activitylisting-search-activity-name-id' or @placeholder='Search Activity Name or ID']";
    private final String activityDateCheckbox = "//div[@col-id='%s']//input[@data-testid='activitylisting-checkbox-date' and @type='checkbox']";
    private final String unlinkAssociatedActivity = "//div[@data-testid='unlink-button']";
    private final String submittalMenu = "//div[@class='flex items-center space-x-2']/div[contains(text(),'Submittals')]";
    private final String submittalSearch = "//input[@class='ant-input'][@placeholder='Search Submittals']";
    private final String linkedMaterial = "//div[@data-testid='linked_materials']";
    private final String materialSearch = "//input[@placeholder='Search Materials']";
    private final String linkedActivity = "//div[@data-testid='linked_tasks']";
    private final String materialMenu = "//div[@class='flex items-center space-x-2 ']//div[contains(text(),'Materials')]";
    private final String schedulesMenu = "//div[@class='flex items-center space-x-2']//div[contains(text(),'Schedules')]";
    
    
	private final String addAssociatedSubmittal = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button";
	private final String addAssociatedActivity = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button";
	private final String searchSubmittalID = "//input[@data-testid='submittallisting-search-submittal-name-id' or @placeholder='Search Submittal Name or ID']";
	private final String submittalIDCheckbox = "//input[@data-testid='submittallisting-checkbox-item-checkbox' and @type='checkbox']";
	private final String submittalUnlink = "//div[@data-testid='linked-feature-items-content']//child::div[@data-testid='featurerowsubmittalcard-unlink-button']";
	private final String linkSubmittalSave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String linkedSubmittal = "//div[@col-id='linked_submittals']//a[@data-testid='index-link-linked-submittal-entity-with-popover-2']";
	private final String advancedMaterialLinkingSettings = "//span[@data-testid='activity-card-setting-trigger-icon' and @title='Advanced Settings']";
	private final String offsetButton = "//button[@data-testid='activity-card-setting-button-add-offset' and @type='button']";
	private final String reverseDependencyButton = "//button[@data-testid='activity-card-setting-button-reverse-dependency' and @type='button']";
	private final String offsetValue = "//input[@data-testid='offset-input' and @type='number']";
	private final String offsetTextOnLog = "//span[@class='flex items-center font-normal text-xs']";
	private final String reverseDependencyText = "//div[@data-testid='predecessor-badge']/div[3]";
	private final String skipForNowButton = "//button[@data-testid='activation-steps-do-later']";
    
// ============================================= CONSTRUCTOR =========================================== //
   
    public SchedulePage() {
    	super();
    }

// ============================================= PAGE METHODS =========================================== //

    public boolean checkImportScheduleButtonPresence() {
        boolean visible = isElementVisible(importScheduleButton);
        ExtentLogger.pass("Import Schedule button is present: " + visible);
        return visible;
    }

    public String importSchedule(String scheduleName) throws IOException, InterruptedException {
    	ExtentLogger.pass("Importing schedule: " + scheduleName);
        doClick(importScheduleButton, "Import Schedule Button");
        uploadFileDirect(attachmentAddButton, FrameworkConstants.getScheduleImportCSVPath());
        doInputWithClear(scheduleNameText, scheduleName, "Schedule Name");
        doClick(scheduleDate, "Calendar Icon");
        doClick(selectDate, "Select Date");
        doClick(scheduleImport, "Import Schedule Button");
        page.waitForSelector(scheduleImportedText);
        doClick(skipForNowButton, "Skip for now Button");
        String scheduleTitle = getText(scheduleNameColumn);
        ExtentLogger.pass("Schedule imported with title: " + scheduleTitle);
        return scheduleTitle;
    }

    public void deleteSchedule(String scheduleName) {
    	ExtentLogger.pass("Deleting schedule: " + scheduleName);
    	isElementVisible(scheduleDeleteButton);
        doClick(scheduleDeleteButton, "Delete Button");
        isElementVisible(scheduleDeleteOk);
        doClick(scheduleDeleteOk, "Confirm Delete");
        page.waitForSelector(scheduleDeletedText);
        ExtentLogger.pass("Schedule deleted successfully");
    }
    
    public void submittalToMaterialAndActivityWithStartDateLinking(String submittal, String material, String activity, String colId) {
    	doClick(submittalLinkingMenu, "Submittal linking menu is selected");
    	isElementVisible(submittalLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Submittal dropdown is clicked");
    	doInputWithClear(searchSubmittalFromDropdown, submittal, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Submittal for Linking from dropdown");
    	
    	doClick(addAssociatedMaterial, "Add associated Material is clicked");
		isElementVisible(searchMaterialID);
		doInputWithClear(searchMaterialID, material, "Material ID is searched");
		page.waitForTimeout(1000);
		isElementVisible(materialIDCheckbox);
		doClick(materialIDCheckbox, "Material ID is clicked");
		isElementVisible(materialUnlink);
		
		doClick(materialAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		String checkboxLocator = String.format(activityDateCheckbox, colId);
		doClick(checkboxLocator, colId + " checkbox is clicked");
		isElementVisible(unlinkAssociatedActivity);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(1000);
		doClick(submittalMenu, "Submittal menu is clicked");
		WaitUtils.waitForLoader(page);
    }
    
    public void unlinkMaterialAndActivity(String submittal) {
    	doClick(schedulesMenu, "Schedules Menu");
    	waitForElementVisible(submittalLinkingMenu,20000);
    	doClick(submittalLinkingMenu, "Submittal linking menu is selected");
    	isElementVisible(submittalLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Submittal dropdown is clicked");
    	doInputWithClear(searchSubmittalFromDropdown, submittal, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Submittal for Linking from dropdown");
    	doClick(addAssociatedMaterial, "Edit associated Activity is clicked");  	
    	doClick(unlinkAssociatedActivity, "Select Submittal for Linking from dropdown");
    	doClick(materialUnlink, "Select Submittal for Linking from dropdown");
    	doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(1000);
    }
    
    public String searchLinkedMaterial(String submittal) throws InterruptedException {
    	doClick(submittalMenu, "Submittal menu is clicked");
    	new SubmittalsPage().viewSelect();
		WaitUtils.waitForNetworkIdle(page);
		doInputWithClear(submittalSearch,submittal,"Text to search is entered");
		page.waitForTimeout(500);
		return getText(linkedMaterial);
    }
    
    public String searchLinkedSubmittal(String material) throws InterruptedException {
    	doClick(materialMenu, "Submittal menu is clicked");
    	new MaterialsPage().viewSelect();
    	WaitUtils.waitForNetworkIdle(page);
		doInputWithClear(materialSearch,material,"Text to search is entered");
		page.waitForTimeout(1000);
		return getText(linkedSubmittal);
    }
    
    public String searchLinkedActivity(String material) throws InterruptedException {
    	doClick(materialMenu, "Material menu is clicked");
    	new MaterialsPage().viewSelect();
    	WaitUtils.waitForNetworkIdle(page);
		doInputWithClear(materialSearch,material,"Text to search is entered");
		page.waitForTimeout(1000);
		return getText(linkedActivity);
    }
    
    public void materialToSubmittalAndActivityWithStartDateLinking(String submittal, String material, String activity, String colId ) {
    	doClick(materialLinkingMenu, "Material linking menu is selected");
    	isElementVisible(materialLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Material dropdown is clicked");
    	doInputWithClear(searchMaterialFromDropdown, material, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Material for Linking from dropdown");
    	doClick(addAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		page.waitForTimeout(1000);
		String checkboxLocator = String.format(activityDateCheckbox, colId);
		doClick(checkboxLocator, colId + " checkbox is clicked");
		isElementVisible(unlinkAssociatedActivity);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(500);
		
    	doClick(addAssociatedSubmittal, "Add associated Material is clicked");
    	isElementVisible(searchSubmittalID);
		doInputWithClear(searchSubmittalID, submittal, "Submittal ID is searched");
		page.waitForTimeout(1000);
		isElementVisible(submittalIDCheckbox);
		doClick(submittalIDCheckbox, "SUbmittal ID is clicked");
		isElementVisible(submittalUnlink);
		doClick(linkSubmittalSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(1000);
    }
    
    public void unlinkSubmittalAndActivity(String material) {
    	doClick(schedulesMenu, "Schedules Menu");
    	page.waitForTimeout(500);
    	doClick(materialLinkingMenu, "Material linking menu is selected");
    	isElementVisible(materialLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Material dropdown is clicked");
    	page.waitForTimeout(1000);
    	doInputWithClear(searchMaterialFromDropdown, material, "Submittal searched");
    	page.waitForTimeout(500);
    	doClick(selectSubmittalForLink, "Select Material for Linking from dropdown");
    	page.waitForTimeout(1000);
    	doClick(addAssociatedActivity, "Link Material Save button is clicked");
    	page.waitForTimeout(500);
    	doClick(unlinkAssociatedActivity, "Select Submittal for Linking from dropdown");
    	doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(1000);
		
		doClick(addAssociatedSubmittal, "Add associated Submittal is clicked");
		isElementVisible(submittalUnlink);
		doClick(submittalUnlink, "Unlink Submittal is clicked");
		doClick(linkSubmittalSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(500);
    }
    
    public String offsetLinking(String material, String activity, String colId) {
    	doClick(materialLinkingMenu, "Material linking menu is selected");
    	isElementVisible(materialLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Material dropdown is clicked");
    	doInputWithClear(searchMaterialFromDropdown, material, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Material for Linking from dropdown");
    	page.waitForTimeout(1000);
    	doClick(addAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		String checkboxLocator = String.format(activityDateCheckbox, colId);
		doClick(checkboxLocator, colId + " checkbox is clicked");
		isElementVisible(unlinkAssociatedActivity);
		
		doClick(advancedMaterialLinkingSettings, "Advanced settings is clicked");
		doClick(offsetButton, "Offset button is clicked");
		String offset = setRandomValue1To20Different(offsetValue);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(500);
		return ("Offset: +" + offset + " Days");
    }
    
    public String logOffsetValidation(String material) throws InterruptedException {
    	doClick(materialMenu, "Material menu is clicked");
    	new MaterialsPage().viewSelect();
    	WaitUtils.waitForNetworkIdle(page);
		doInputWithClear(materialSearch,material,"Text to search is entered");
		page.waitForTimeout(500);
		hoverElement(linkedActivity, "Hover on element");
		String offset = getText(offsetTextOnLog);
    	return offset;  	
    }
    
    public void unlinkActivity(String material) {
    	doClick(schedulesMenu, "Schedules Menu");
    	//page.waitForTimeout(2000);
    	WaitUtils.waitForNetworkIdle(page);
    	doClick(materialLinkingMenu, "Material linking menu is selected");
    	isElementVisible(materialLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Material dropdown is clicked");
    	doInputWithClear(searchMaterialFromDropdown, material, "Submittal searched");
    	page.waitForTimeout(2000);
    	doClick(selectSubmittalForLink, "Select Material for Linking from dropdown");
    	doClick(addAssociatedActivity, "Link Material Save button is clicked");
    	doClick(unlinkAssociatedActivity, "Select Submittal for Linking from dropdown");
    	doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		//page.waitForTimeout(2000);
    }
    
    public String materialReverseDependencyLinking(String material, String activity, String colId) {
    	doClick(materialLinkingMenu, "Material linking menu is selected");
    	isElementVisible(materialLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Material dropdown is clicked");
    	doInputWithClear(searchMaterialFromDropdown, material, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Material for Linking from dropdown");
    	page.waitForTimeout(1000);
    	doClick(addAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		page.waitForTimeout(1000);
		String checkboxLocator = String.format(activityDateCheckbox, colId);
		doClick(checkboxLocator, colId + " checkbox is clicked");
		isElementVisible(unlinkAssociatedActivity);
		
		doClick(advancedMaterialLinkingSettings, "Advanced settings is clicked");
		doClick(reverseDependencyButton, "Reverse Dependency button is clicked");
		String text = getText(reverseDependencyText);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(2000);
		return text;
    }
    
    public String materialLogRDValidation(String material) throws InterruptedException {
    	doClick(materialMenu, "Material menu is clicked");
    	new MaterialsPage().viewSelect();
    	WaitUtils.waitForNetworkIdle(page);
		doInputWithClear(materialSearch,material,"Text to search is entered");
		page.waitForTimeout(1000);
		hoverElement(linkedActivity, "Hover on element");
		String text = getText(offsetTextOnLog);
    	return text;  	
    }
    
    public String submittalReverseDependency(String submittal, String material, String activity, String colId) {
    	doClick(submittalLinkingMenu, "Submittal linking menu is selected");
    	isElementVisible(submittalLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Submittal dropdown is clicked");
    	doInputWithClear(searchSubmittalFromDropdown, submittal, "Submittal searched");
    	page.waitForTimeout(1000);
    	doClick(selectSubmittalForLink, "Select Submittal for Linking from dropdown");
    	page.waitForTimeout(1000);
    	doClick(addAssociatedMaterial, "Add associated Material is clicked");
		isElementVisible(searchMaterialID);
		doInputWithClear(searchMaterialID, material, "Material ID is searched");
		page.waitForTimeout(1000);
		isElementVisible(materialIDCheckbox);
		doClick(materialIDCheckbox, "Material ID is clicked");
		isElementVisible(materialUnlink);
		
		doClick(materialAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		page.waitForTimeout(1000);
		String checkboxLocator = String.format(activityDateCheckbox, colId);
		doClick(checkboxLocator, colId + " checkbox is clicked");
		isElementVisible(unlinkAssociatedActivity);
		
		doClick(advancedMaterialLinkingSettings, "Advanced settings is clicked");
		doClick(reverseDependencyButton, "Reverse Dependency button is clicked");
		String text = getText(reverseDependencyText);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(2000);
		return text;		
    }
    
}
