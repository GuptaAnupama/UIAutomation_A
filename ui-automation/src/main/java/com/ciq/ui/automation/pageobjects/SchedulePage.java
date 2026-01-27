package com.ciq.ui.automation.pageobjects;

import java.io.IOException;

import com.ciq.ui.automation.constants.FrameworkConstants;
import com.ciq.ui.automation.reports.ExtentLogger;


public final class SchedulePage extends BasePage {


// ============================================= PAGE LOCATORS =========================================== //
    
    private final String importScheduleButton = "//button[@class='ant-btn ant-btn-primary']//*[contains(text(),'Import Schedule')]";
    private final String attachmentAddButton = "//input[@type='file' or @data-testid='upload-file-schedule']";
    private final String scheduleNameText = "//input[@id='scheduleName']";
    private final String scheduleDate = "//div[@data-testid='schedule-date']//input[@placeholder='Select schedule date']";
    private final String selectDate = "(//td[contains(@class,'ant-picker-cell') and not(contains(@class,'ant-picker-cell-disabled'))])[1]";
    private final String scheduleImport = "//button[@data-testid='import-button' or @type='submit']/span";
    private final String scheduleImportedText = "//div[@class='ant-message-custom-content ant-message-success']//span[contains(text(),'Schedule ')]";
    private final String scheduleNameColumn = "//a[@class='gridNameLink truncate']//div[@class='truncated-text-container truncate max-w-full w-full ']";
    private final String scheduleDeleteButton = "//div[@col-id='action']//span[@aria-label='delete']";
    private final String scheduleDeleteOk = "//div[@class='ant-modal-confirm-btns']//button[@class='ant-btn ant-btn-primary']/span";
    private final String scheduleDeletedText = "//div[@class='ant-message-custom-content ant-message-success']//span[contains(text(),'Schedule deleted')]";

    private final String submittalLinkingMenu = "//div[@class='flex items-center' and contains(text(),'Submittal Linking')]";
    private final String submittalLinkingHeader = "//div[@data-testid='headertitleui-title-text']";
    private final String selectSubmittalDropdown = "//button[@data-testid='dropdownentitynames-button' and contains(@class,'ant-btn-default ant-dropdown-trigger')]";
    private final String searchSubmittalFromDropdown = "//input[@data-testid='dropdownentitynames-search' and @placeholder='Search Submittal Here']";
    private final String selectSubmittalForLink = "//div[contains(@data-testid,'dropdownentitynames-option') and contains(@class,'ant-space-align-center linking-container')]";
    private final String addAssociatedMaterial = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button";
	private final String searchMaterialID = "//input[@data-testid='materiallisting-search-material-name-id' or @placeholder='Search Material Name or ID']";
	private final String materialIDCheckbox = "//input[@data-testid='materiallisting-checkbox-item']";
	private final String materialUnlink = "//div[@data-testid='featurerowmaterialcard-actions']//child::div[@data-testid='featurerowmaterialcard-unlink-button']";
	private final String linkMaterialSave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String successLinkMessage = "//span[contains(text(),'Successfully Updated!')]";
    private final String materialAssociatedActivity = "//div[@class='flex flex-col w-full features-card'][2]//button[@data-testid='featurerowmaterialcard-button-associate-activity']";
    private final String searchActivityID = "//input[@data-testid='activitylisting-search-activity-name-id' or @placeholder='Search Activity Name or ID']";
    private final String activityIDCheckbox = "//div[@col-id='start_date']//input[@data-testid='activitylisting-checkbox-date' and @type='checkbox']";
    private final String unlinkAssociatedActivity = "//div[@data-testid='unlink-button']";
    private final String submittalMenu = "//div[@class='flex items-center space-x-2']/div[contains(text(),'Submittals')]";
    private final String submittalSearch = "//input[@class='ant-input'][@placeholder='Search Submittals']";
    private final String linkedMaterial = "//div[@data-testid='linked_materials']";
    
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
    
    public void submittalToMaterialAndActivityWithStartDateLinking(String submittal, String material, String activity) {
    	doClick(submittalLinkingMenu, "Submittal linking menu is selected");
    	isElementVisible(submittalLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Submittal dropdown is clicked");
    	doInputWithClear(searchSubmittalFromDropdown, submittal, "Submittal searched");
    	doClick(selectSubmittalForLink, "Select Submittal for Linking from dropdown");
    	doClick(addAssociatedMaterial, "Add associated Material is clicked");
		isElementVisible(searchMaterialID);
		doInputWithClear(searchMaterialID, material, "Material ID is searched");
		isElementVisible(materialIDCheckbox);
		doClick(materialIDCheckbox, "Material ID is clicked");
		isElementVisible(materialUnlink);
		doClick(materialAssociatedActivity, "Link Material Save button is clicked");
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		doClick(activityIDCheckbox, "Activity ID is clicked");
		isElementVisible(unlinkAssociatedActivity);
		doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
		doClick(submittalMenu, "Submittal menu is clicked");
		page.waitForTimeout(3000);
    }
    
    public void unlinkMaterialAndActivity(String submittal) {
    	doClick(submittalLinkingMenu, "Submittal linking menu is selected");
    	isElementVisible(submittalLinkingHeader);
    	doClick(selectSubmittalDropdown, "Select Submittal dropdown is clicked");
    	doInputWithClear(searchSubmittalFromDropdown, submittal, "Submittal searched");
    	doClick(selectSubmittalForLink, "Select Submittal for Linking from dropdown");
    	doClick(materialUnlink, "Select Submittal for Linking from dropdown");
    	doClick(unlinkAssociatedActivity, "Select Submittal for Linking from dropdown");
    	doClick(linkMaterialSave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
    }
    
    public String searchLinkedMaterial(String submittal) {
    	doClick(submittalMenu, "Submittal menu is clicked");
		page.waitForTimeout(3000);
		doInputWithClear(submittalSearch,submittal,"Text to search is entered");
		page.waitForTimeout(500);
		return getText(linkedMaterial);
    }
    
    
}
