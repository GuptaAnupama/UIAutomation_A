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
}
