package com.product001.pageobjects;

import java.awt.AWTException;
import java.io.IOException;

import org.openqa.selenium.By;

import com.product001.Constants.FrameworkConstants;
import com.product001.enums.WaitStrategy;

public final class SchedulePage extends BasePage  {
	
//============================================= PAGE LOCATORS ===========================================// 

	private final By importScheduleButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//*[contains(text(),'Import Schedule')]");
	private final By attachmentAddButton = By.xpath("//input[@type='file' or @data-testid='upload-file-schedule']");
	private final By scheduleNameText = By.xpath("//input[@id='scheduleName']");
	private final By scheduleDate = By.xpath("//div[@data-testid='schedule-date']//input[@placeholder='Select schedule date']");
	private final By selectDate = By.xpath("//td[contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell-disabled'))][1]");
	private final By scheduleImport = By.xpath("//button[@data-testid='import-button' or @type='submit']/span");
	private final By scheduleImportedText = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[contains(text(),'Schedule ')]");
	private final By scheduleNameColumn = By.xpath("//a[@class='gridNameLink truncate']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By scheduleDeleteButton = By.xpath("//div[@col-id='action']//span[@aria-label='delete']");
	private final By scheduleDeleteOk = By.xpath("//div[@class='ant-modal-confirm-btns']//button[@class='ant-btn ant-btn-primary']/span");
	private final By scheduleDeletedText = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[contains(text(),'Schedule deleted')]");
	
			
//============================================= PAGE METHODS ===========================================// 	
	
	
	public boolean checkImportScheduleButtonPresence() throws InterruptedException {
		checkFluentElementDisplay(importScheduleButton, "User menu is present");
		return true;
	}
	
	public String importSchedule(String scheduleName) throws InterruptedException, AWTException, IOException {
		doFluentClick(importScheduleButton, "Schedule import log is clicked");
		doUpload(FrameworkConstants.getScheduleImportCSVPath(),attachmentAddButton);
		Thread.sleep(1000);
		doInputWithoutClear(scheduleNameText,scheduleName, WaitStrategy.VISIBLE, "Data is entered");
		doFluentClick(scheduleDate, "Calendar icon is clicked");
		doFluentClick(selectDate, "Date is clicked");
		doFluentClick(scheduleImport, "Schedule import log is uploaded");
		Thread.sleep(4000);
		checkFluentElementDisplay(scheduleImportedText, "Schedule are added");
		String scheduleTitle = fetchText(scheduleNameColumn, WaitStrategy.VISIBLE, "Schedule title is fetched" );
		return scheduleTitle;				
	}
	
	public void deleteSchedule(String scheduleName) {
		doFluentClick(scheduleDeleteButton, "Schedule delete button in Actions column is clicked");
		doFluentClick(scheduleDeleteOk, "Ok button is clicked");
		checkFluentElementDisplay(scheduleDeletedText, "Schedule is deleted");
	}

}