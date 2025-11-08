package com.product001.pageobjects;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import com.product001.enums.WaitStrategy;
import com.product001.Constants.FrameworkConstants;
import com.product001.Driver.DriverManager;
import com.product001.Utils.CSVUtils;
import com.product001.Utils.ExcelUtils;

public final class SubmittalsPage extends BasePage {
	

//============================================= PAGE LOCATORS ===========================================// 
	
	String submittalTitle = randomValues(); 
	
	private final By submittalSearch = By.xpath("//input[@class='ant-input'][@placeholder='Search Submittals']");
	private final By submittalCheckbox = By.xpath("//div[@class='ag-labeled ag-label-align-right ag-checkbox ag-input-field']//div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By allSubmittalCheckbox = By.xpath("//div[@class='ag-labeled ag-label-align-right ag-checkbox ag-input-field ag-header-select-all']//div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By bulkEditButton = By.xpath("//button[@title='Actions']");
	private final By bulkEditDetailsButton = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By bulkEditDurationButton = By.xpath("//span[contains(text(),'Bulk Edit Durations')]");
	private final By bulkEditDetailsTitle = By.xpath("//div[@class='ant-modal-title']");
	private final By durationEditButton = By.xpath("//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']");
	private final By durationSaveButton = By.xpath("//button[contains(@class,'ant-btn-sm px-4')]//span[contains(text(),'Save')]");
	private final By durationXbutton = By.xpath("//span[@class='anticon anticon-close ant-modal-close-icon']");
	private final By submittalStatus = By.xpath("//div[@col-id='status']//div[@class='leading-normal']");
	private final By submittalState = By.xpath("//div[@col-id='state']//span[@class='ag-cell-value']");
	private final By newSubmittalButton = By.xpath("//button[@data-testid='new-submittal-button']//span");
	private final By newSubmittalTitle = By.xpath("//input[@placeholder='Enter Submittal title']");
	private final By newSubmittalDiscription = By.xpath("//textarea[@placeholder='Fill the Description']");
	private final By createSubmittalButton = By.xpath("//button[@type='submit']");
	private final By nextDeadlineDates = By.xpath("//div[@col-id='next_planned_deadline']//span[@class='ag-cell-value']//child::div//div");
	private final By editSubmittalTitle = By.xpath("//span[@class='anticon anticon-edit cell-edit-icon px-2']");
	private final By updateMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[2]");
	private final By inlineEditSubmittalTitle = By.xpath("//div[@class='ag-cell-edit-wrapper']//input[contains(@class,'ag-text-field-input')]");
	private final By editSubmittalFloat = By.xpath("//div[@col-id='planned_float']//span[@class='anticon anticon-edit cell-edit-icon']");
	private final By inlineEditSubmittalFloat = By.xpath("//div[@col-id='planned_float']//div[contains(@class,'ag-number-field-input-wrapper')]//input[contains(@type,'number')]");
		
	private final By submittalId = By.xpath("//a[@class='gridIdLink']");
	private final By submittalTitleColumn = By.xpath("//a[@class='gridIdLink grow truncate text-left']//div");
	private final By submittalSpecification = By.xpath("//div[@col-id='custom_spec_section']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By submittalType = By.xpath("//div[@class='grow truncate text-left']");
	private final By submittalResponsibleContractor = By.xpath("//div[@class='grow truncate']");
	private final By submittalSubmitter = By.xpath("//div[@col-id='submitter']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalGC = By.xpath("//div[@col-id='gc_reviewer']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalDesignReviewer = By.xpath("//div[@col-id='design_reviewer']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalPrep = By.xpath("//div[@col-id='offset_1']//child::span[@class='ag-cell-value']");
	private final By submittalGCDuration = By.xpath("//div[@col-id='offset_2']//child::span[@class='ag-cell-value']");
	private final By submittalDesignDuration = By.xpath("//div[@col-id='offset_3']//child::span[@class='ag-cell-value']");
	private final By submittalPlannedFloatDuration = By.xpath("//div[@col-id='planned_float']//child::div[@class='truncated-text-container truncate max-w-full w-full ']");
		
	private final By bulkEditSpecification = By.xpath("//label[@title='Spec Section']//following::div[1]//span[@class='ant-select-selection-item']");
	private final By bulkEditType = By.xpath("//label[@title='Type']//following::div[1]//span[@class='ant-select-selection-item']");
	private final By bulkEditRC = By.xpath("//label[@title='Responsible Contractor']//following::div[3]");
	private final By bulkEditSubmitterValue = By.xpath("//label[@title='Submitter']//following::div[3]//div//div//span[2]//div[1]");
	private final By bulkEditSubmitter = By.xpath("//label[@title='Submitter']//following::div[3]");
	private final By bulkEditGC = By.xpath("//label[@title='GC Reviewer']//following::div[3]//child::span[@class='ant-select-selection-item']//div[1]");
	private final By bulkEditDesignReviewer = By.xpath("//label[@title='Design Reviewer']//following::div[3]//child::span[@class='ant-select-selection-item']//div[1]");
	private final By specificationsList = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By newSpecificationsList = By.xpath("//span[@class='ant-select-item-option-state']//preceding::div[1][contains(@class,'ant-select-item-option-content')]");
	private final By typeList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By rcList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By submitterList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By designReviewerList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//div//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By gcList = By.xpath("//div[contains(@class,'ant-select-item-option')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By completeSubmittalText = By.xpath("//div[contains(text(),'Closed submittals will not be updated.')]");
	private final By completeSubmittalDurationText = By.xpath("//div[contains(text(),'Durations for completed milestones will not be updated')]");
	
	private final By submittalPrepEdit = By.xpath("//span[@aria-label='SC Submittal Prep']//following-sibling::div//span[@aria-label='edit']");
	private final By submittalPrepBox=By.xpath("//span[@aria-label='SC Submittal Prep']//following::input[@id='name'][1]");
	private final By submittalPrepCheck = By.xpath("//span[@aria-label='SC Submittal Prep']//following::span[@aria-label='check'][1]");
	private final By submittalGCReviewEdit = By.xpath("//span[@aria-label='GC Review']//following-sibling::div//span[@aria-label='edit']");
	private final By submittalGCReviewBox=By.xpath("//span[@aria-label='GC Review']//following::input[@id='name'][1]");
	private final By submittalGCReviewCheck = By.xpath("//span[@aria-label='GC Review']//following::span[@aria-label='check'][1]");
	private final By submittalDesignEdit = By.xpath("//span[@aria-label='Design Review']//following-sibling::div//span[@aria-label='edit']");
	private final By submittalDesignBox=By.xpath("//span[@aria-label='Design Review']//following::input[@id='name'][1]");
	private final By submittalDesignCheck = By.xpath("//span[@aria-label='Design Review']//following::span[@aria-label='check'][1]");
	private final By submittalPlannedFloatEdit = By.xpath("//span[@aria-label='Submittal Planned Float']//following-sibling::div//span[@aria-label='edit']");
	private final By submittalPlannedFloatBox=By.xpath("//span[@aria-label='Submittal Planned Float']//following::input[@id='name'][1]");
	private final By submittalPlannedFloatCheck = By.xpath("//span[@aria-label='Submittal Planned Float']//following::span[@aria-label='check'][1]");
	
	
	//private final By bulkEditType = By.xpath("//label[@title='Type']//following::div[1]");
	//private final By bulkEditSpecification = By.xpath("//label[@title='Spec Section']//following::div[3]");
	//private final By allSubmittalCheckbox = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]//preceding::input[@class='ag-input-field-input ag-checkbox-input']");
	//private final By submittalCheckbox = By.xpath("//input[contains(@aria-label,'Press Space')]");
	//private final By searchColumnsButton = By.xpath("//button[@class='ag-side-button-button']");
	//private final By searchColumnCheckboxes = By.xpath("//div[@class='ag-wrapper ag-input-wrapper ag-text-field-input-wrapper']");
	//private final By columnCheckboxes = By.xpath("//span[contains(@class,'ag-column-select-column-drag-handle')]//following::input[@type='checkbox']");
	//private final By colHeaderCheckbox = By.xpath("//div[@ref='eSelect']//input");
	//private final By allColumnSelect = By.xpath("//input[@aria-label='Toggle Select All Columns']");
	//private final By stateFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'(Select')]");
	//private final By stateFilterImg = By.xpath("//span[@aria-label='filter']//span");
	//private final By allColumnSelect = By.xpath("//div[@class='ag-column-select-header-checkbox ag-labeled ag-label-align-right ag-checkbox ag-input-field']//div[contains(@class,'ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper')]");
	//private final By viewDelete = By.xpath("//span[@class='anticon anticon-delete cursor-pointer']");
	//private final By typeLabel = By.xpath("//label[@title='Type']");
	
	private final By columnsSideButton = By.xpath("//div[@class='ag-side-button-icon-wrapper']");
	private final By searchColumnCheckboxes = By.xpath("//input[@placeholder='Search...']");
	private final By columnCheckboxes = By.xpath("//div[@class='ag-virtual-list-item ag-column-select-virtual-list-item']//div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By reponsibleContractorCheckbox = By.xpath("//div[@aria-label='RESPONSIBLE CONTRACTOR Column']//child::div[1]//child::div[2]//input[@type='checkbox']");
	private final By submitterCheckbox = By.xpath("//div[@aria-label='SUBMITTER Column']//child::div[1]//child::div[2]//input[@type='checkbox']");
	private final By statusColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'Status')]");
	//private final By statusFilterIcon = By.xpath("//div[@col-id='status']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By statusFilterIcon = By.xpath("//div[@col-id='status']//span[@class='ag-icon ag-icon-menu']");
	private final By statusFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'(Select')]");
	private final By statusFilterClosedDistributed = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Closed')]");
	private final By statusFilterImg = By.xpath("//span[@aria-label='filter']//span");
	private final By filterButton = By.xpath("//button[contains(@class,'custom-filter-bar')]//span[contains(text(),'Filter')]");
	private final By filterClearButton = By.xpath("//button[@class='ant-btn ant-btn-default']/span[contains(text(),'Clear')]");
	private final By stateColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'State')]");
	//private final By stateFilterIcon = By.xpath("//div[@col-id='state']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By stateFilterIcon = By.xpath("//div[@col-id='state']//span[@class='ag-icon ag-icon-menu']");
	private final By stateFilterOpen = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Open')]");
	
	private final By viewButton = By.xpath("//span[contains(text(),'Views')]");
	private final By saveView = By.xpath("//span[contains(text(),'Save Current View')]");
	private final By viewName = By.xpath("//input[@placeholder='Enter View Name here']");
	private final By viewSave = By.xpath("//span[contains(text(),'SAVE')]");
	private final By viewSelect = By.xpath("//div[contains(@class,'ant-space ant-space-horizontal ant-space-align-center w-full space-x-1')][1]/div[1]");
	private final By viewSuccessMessage = By.xpath("//span[contains(text(),'Successfully added a view')]");
	private final By viewDelete = By.xpath("//div[contains(@class,'ant-space ant-space-horizontal ant-space-align-center w-full space-x-1')][2]//span[@class='anticon anticon-delete cursor-pointer']");
	private final By viewDeleteOk = By.xpath("//span[contains(text(),'OK')]");
	private final By viewRemoveMessage = By.xpath("//span[contains(text(),'Successfully removed')]");
	
	private final By submittalTitleHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'Submittal Title')]");
	private final By submittalIdHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]");
	private final By gIsubmittalNumber = By.xpath("//label[@title='Submittal Number']/following::div[1]//input[@type='text']");
	private final By gIsubmittalNumberLabel = By.xpath("//label[@title='Submittal Number']");
	private final By submittalMenu = By.xpath("//div[@class='flex items-center space-x-2']/div[contains(text(),'Submittals')]");
	private final By gIspecSection = By.xpath("//div[contains(text(),'Spec Section')]/following::div[1]//span[@class='ant-select-selection-item']");
	private final By workflowHistoryLabel = By.xpath("//div[@class='ant-card-head-title'][contains(text(),'Workflow History')]");
	private final By attachmentsTab = By.xpath("//div[@class='ant-segmented-item-label'][contains(text(),'Attachments')]");
	private final By submittalDetailsTab = By.xpath("//div[@class='ant-segmented-item-label'][contains(text(),'Details')]");
	private final By attachmentAddButton = By.xpath("//input[@type='file']");
	private final By attachmentDeleteButton = By.xpath("//span[@aria-label='delete']");
	private final By newVersionButton = By.xpath("//span[contains(text(),'+ New version')]");
	
	//private final By userName = By.xpath("//div[@class='w-full mb-1 border border-solid border-[#00000033] text-three !text-black  px-2 py-2 bg-white'][1]//child::span[@class='font-semibold'][1]");
	//private final By userId = By.xpath("//div[@class='w-full mb-1 border border-solid border-[#00000033] text-three !text-black  px-2 py-2 bg-white'][1]//child::span[@class='text-neutral-600 text-xs']");
	//private final By attachmentTitle = By.xpath("//div[@class='w-full mb-1 border border-solid border-[#00000033] text-three !text-black  px-2 py-2 bg-white'][1]//child::span[@class='font-semibold'][2]");
	
	private final By userName = By.xpath("//div[@class='border border-solid border-[#00000033] p-2 my-1 text-xs'][1]//child::span[@class='font-semibold'][1]");
	private final By userId = By.xpath("//div[@class='border border-solid border-[#00000033] p-2 my-1 text-xs'][1]//child::span[@class='text-neutral-600 text-xs']");
	private final By attachmentTitle = By.xpath("//div[@class='border border-solid border-[#00000033] p-2 my-1 text-xs'][1]//child::span[@class='font-semibold'][2]");
	private final By submittalImportLogButton = By.xpath("//button[@data-testid='import-log-button'][@class='ant-btn ant-btn-default']/span[contains(text(),'Import Log')]");
	private final By submittalExportButton = By.xpath("//button[@data-testid='export-button']/span[contains(text(),'Export')]");
	private final By submittalImport = By.xpath("//button[@class='ant-btn ant-btn-primary']/span[contains(text(),'Import CSV')]");
	private final By submittalImportedText = By.xpath("//thead[@class='ant-table-thead']//th[contains(text(),'Import status')]");
	private final By submittalDelete = By.xpath("//button[@class='ant-btn ant-btn-default bottomBarBtn'][@title='Delete']/span[contains(text(),'Delete')]");
	private final By modalTitle = By.xpath("//span[@class='ant-modal-confirm-title'][contains(text(),'delete the selected submittal(s)?')]");
	private final By yesModalButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Yes')]");
	private final By submittalDeleteSuccessfully = By.xpath("//span[contains(text(),'Deleted successfully')]");

	private final By materialCalendarIcon = By.xpath("//div[@class='pr-2']//button[@type='button']//span[contains(@class,'anticon anticon-ca')]");
	private final By datePickerTitleValue = By.xpath("//div[@class='ant-picker-header-view']");
	private final By calendarNextButton = By.xpath("//button[@type='button'][@class='ant-picker-header-next-btn']");
	private final By pickerDate = By.xpath("//td[contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell ant-picker-cell-disabled'))]//div[@class='ant-picker-cell-inner']");
	private final By submittalPlannedDates = By.xpath("//div[@class='pr-4']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1']/span");
	private final By materialPlannedDates = By.xpath("//div[@class='pr-2']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1']/span");
	private final By submittalProjectedDates = By.xpath("//div[@class='pr-4']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1 pt-2']/span");
	private final By materialProjectedDates = By.xpath("//div[@class='pr-2']//div[@class='flex items-center relative pt-16']//div[@class='p-2 box-content']//child::div[@class='flex-1 pt-2']/span");
	private final By submittalSchedule = By.xpath("//div[@class='uppercase text-xs font-bold tracking-wider h-8 flex items-center']");
	private final By clearDate = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear Date')]");
	private final By materialOnsiteStorage = By.xpath("//div[@class='duration-box bl-above-text-div']//div[contains(text(),'On-site Storage')]");
	

//============================================= PAGE METHODS ======================================================================================// 
	
	public boolean checkSubmittalSearchBoxPresence() throws InterruptedException {
		boolean presence = checkFluentElementDisplay(submittalSearch, "Search is visible");
		return presence;
	}
	
	public void clickPendingSubmittalCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(submittalStatus, submittalCheckbox,"Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void clickCompletedSubmittalsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(submittalStatus, submittalCheckbox,"Closed & Distributed", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public boolean sBulkEditButtonPresence() {
		boolean presence = checkFluentElementDisplay(bulkEditButton, "Bulk Edit button is visible");
		return presence;	
	}
	
	public boolean sBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.CLICKABLE, "Click Edit button");
		boolean presence = checkFluentElementDisplay(bulkEditDetailsButton, "Bulk Edit details button is visible");
		return presence;	
	}
	
	public boolean sBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.CLICKABLE, "Click Edit button");
		boolean presence = checkFluentElementDisplay(bulkEditDurationButton, "Bulk Edit duration button is visible");		
		return presence;	
	}
	
	public String clickSBulkEditDetails() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.CLICKABLE, "Edit button is clicked");
		doClick(bulkEditDetailsButton, WaitStrategy.CLICKABLE, "Bulk Edit Details button is clicked");
		checkFluentElementDisplay(bulkEditDetailsTitle, "Bulk Edit Details Title is visible");
		return fetchText(bulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Details Title is fetched");
	}
	
	public String clickSBulkEditDurations() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(bulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		checkFluentElementDisplay(bulkEditDetailsTitle, "Bulk Edit Details Title is visible");
		return fetchText(bulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Duration Title is fetched");
	}
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalSpecification, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalType() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalType, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalRC() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalResponsibleContractor, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmitter() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalSubmitter, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalGC() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalGC, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalDesignReviewer() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalDesignReviewer, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalPrepDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalPrep, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalGCDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalGCDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalDesignDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalDesignDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalFloatDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, submittalCheckbox, submittalId, submittalPlannedFloatDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
		
	/*public void bulkEditSubmittalSpecifications(String value) throws InterruptedException {
		doClick(bulkEditSpecification,WaitStrategy.CLICKABLE, "Spec section is clicked");
		Thread.sleep(1000);
		doSelectFromDropdownList(specificationsList,value, WaitStrategy.VISIBLE, "Spec section dropdown value is selected");
		doClick(applyButton,WaitStrategy.CLICKABLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}*/
	
	public String bulkEditSubmittalSpecifications() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditSpecification).getText();
		doClick(bulkEditSpecification,WaitStrategy.CLICKABLE, "Specification section is clicked");		
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(specificationsList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	/*public void bulkEditSubmittalType(String value) throws InterruptedException {
		doClick(bulkEditType,WaitStrategy.CLICKABLE, "Type section is clicked");
		Thread.sleep(1000);
		doSelectFromDropdownList(typeList,value, WaitStrategy.VISIBLE, "Type section dropdown value selected");
		doClick(applyButton,WaitStrategy.CLICKABLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}*/
	
	public String bulkEditSubmittalType() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditType).getText();
		doClick(bulkEditType,WaitStrategy.CLICKABLE, "Type dropdown is clicked");		
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(typeList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public String bulkEditSubmittalResponsibleContractor() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditRC).getText();
		doClick(bulkEditRC,WaitStrategy.CLICKABLE, "RC section is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(rcList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().equalsIgnoreCase(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}
			
			doClick(bulkEditSubmitter,WaitStrategy.CLICKABLE, "Submitter section is clicked");		
			Thread.sleep(1000);
			List<WebElement> submitter = DriverManager.getDriver().findElements(submitterList);
				for(WebElement elm : submitter) {
						elm.click();
						break;
					}	
			
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public String bulkEditSubmittalSubmitter() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditSubmitterValue).getText();
		doClick(bulkEditSubmitter,WaitStrategy.CLICKABLE, "Submitter section is clicked");		
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(submitterList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public String bulkEditSubmittalGC() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditGC).getText();
		doClick(bulkEditGC,WaitStrategy.CLICKABLE, "Bulk edit GC is clicked");
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(gcList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().equalsIgnoreCase(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
		}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public String bulkEditSubmittalDesignReviewer() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditDesignReviewer).getText();
		doClick(bulkEditDesignReviewer,WaitStrategy.CLICKABLE, "Bulk edit Desgin reviewer is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(designReviewerList);
		String selectedOption = "";
		for(WebElement elm : options) {				
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}				
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(1000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public String bulkEditSubmittalPrepDuration(String prep) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.CLICKABLE, "Bulk Edit Duration is clicked");
		doClick(submittalPrepEdit, WaitStrategy.CLICKABLE, "Edit button is clicked");
		Thread.sleep(1000);
		doInputWithClear(submittalPrepBox, prep, WaitStrategy.VISIBLE, "Data is entered for Submittal Prep duration entered");
		doClick(submittalPrepCheck, WaitStrategy.CLICKABLE, "Check button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.CLICKABLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.CLICKABLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return prep;
	}
	
	public String bulkEditSubmittalGCDuration(String gcDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.CLICKABLE, "Bulk Edit Duration is clicked");
		doClick(submittalGCReviewEdit, WaitStrategy.CLICKABLE, "Edit button is clicked");
		Thread.sleep(1000);
		doInputWithClear(submittalGCReviewBox, gcDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal GC review");
		doClick(submittalGCReviewCheck, WaitStrategy.CLICKABLE, "Check button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.CLICKABLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.CLICKABLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return gcDuration;
	}
	
	public String bulkEditSubmittalDesignDuration(String designDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.CLICKABLE, "Bulk Edit Duration is clicked");
		doClick(submittalDesignEdit, WaitStrategy.CLICKABLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInputWithClear(submittalDesignBox, designDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal Design Duration");
		doClick(submittalDesignCheck, WaitStrategy.CLICKABLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.CLICKABLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.CLICKABLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return designDuration;
	}
	
	public String bulkEditSubmittalFloatDuration(String floatDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.CLICKABLE, "Bulk Edit Duration Button is clicked");
		Thread.sleep(1000);
		doScrollView(submittalPlannedFloatEdit, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doClick(submittalPlannedFloatEdit, WaitStrategy.CLICKABLE, "Edit Button is clicked");
		doInputWithClear(submittalPlannedFloatBox, floatDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal Float");
		doClick(submittalPlannedFloatCheck, WaitStrategy.CLICKABLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.CLICKABLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.CLICKABLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return floatDuration;
	}
		
	public void selectSubmittalGridColumn(String columnName) throws InterruptedException {
		doClick(columnsSideButton,WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
		/*WebElement allcheckbox = DriverManager.getDriver().findElement(allColumnSelect);
			for(int i=0;i<2;i++) {
				allcheckbox.click();
			}*/
		doInputWithClear(searchColumnCheckboxes, columnName, WaitStrategy.VISIBLE, "Column name searched");
		WebElement checkbox = DriverManager.getDriver().findElement(columnCheckboxes);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				DriverManager.getDriver().findElement(columnCheckboxes).click();
			}
		doClick(columnsSideButton, WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
	}
	
	public void selectRCColumn(String columnName) throws InterruptedException {
		doClick(columnsSideButton,WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(reponsibleContractorCheckbox);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				checkbox.click();
			}
		doClick(columnsSideButton, WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
	}	
	
	public void selectSubmitterColumn(String columnName) throws InterruptedException {
		doClick(columnsSideButton,WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(submitterCheckbox);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				checkbox.click();
			}
		doClick(columnsSideButton, WaitStrategy.CLICKABLE, "Column section is clicked");
		Thread.sleep(1000);
	}
	
	public void filterForStatusClosed() throws InterruptedException {
		checkFluentElementDisplay(statusColumnLabel, "Status column is visible");
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(statusFilterIcon, "Filter icon is visible");
		doFluentClick(statusFilterIcon, "Status filter is clicked");
		doFluentClick(statusFilterAll, "All Status is clicked");
		doFluentClick(statusFilterClosedDistributed, "Closed Status is clicked");	
		doFluentClick(statusFilterImg, "Status filter is clicked");
	}
	
	public void filterForStatusOpen() throws InterruptedException {
		checkFluentElementDisplay(statusColumnLabel, "Status column is visible");
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(statusFilterIcon, "Filter icon is visible");
		doFluentClick(statusFilterIcon, "Status filter icon is clicked");
		doFluentClick(statusFilterClosedDistributed, "Status filter closed is clicked");
		doFluentClick(statusFilterImg, "Status filter image is clicked");
	}
	
	public void filterForStateOpen() throws InterruptedException {
		checkFluentElementDisplay(stateColumnLabel, "State column is visible");
		doMouseHover(stateColumnLabel, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(stateFilterIcon, "Filter icon is visible");
		doFluentClick(stateFilterIcon, "State filter icon is clicked");
		doFluentClick(statusFilterAll, "State filter All is clicked");
		doFluentClick(stateFilterOpen, "State filter Open is clicked");
		doFluentClick(statusFilterImg, "State filter image is clicked");
		Thread.sleep(1000);	
	}
	
	public List<WebElement> elementList() throws InterruptedException {
		List<WebElement> listOfElements= doStoreElementList(submittalStatus, WaitStrategy.VISIBLE);	
		Thread.sleep(1000);	
		return listOfElements;
	}
	
	public List<String> FilteredStatusElementsList() {
		List<WebElement> element = DriverManager.getDriver().findElements(submittalStatus);
		List<String> listOfFilteredElements= element.stream().map(ele->ele.getText()).collect(Collectors.toList());
		return listOfFilteredElements;		
	}
	
	public List<String> FilteredStateElementsList() {
		List<WebElement> element = DriverManager.getDriver().findElements(submittalState);
		List<String> listOfFilteredElements= element.stream().map(ele->ele.getText()).collect(Collectors.toList());
		return listOfFilteredElements;		
	}
	
	public void clearFilter() throws InterruptedException {
		Thread.sleep(1000);
		doFluentClick(filterButton, "Filter button is clicked");
		checkFluentElementDisplay(filterClearButton, "Clear filter button is visible");
		doFluentClick(filterClearButton, "Filter is cleared");
		Thread.sleep(1000);
	}
	
	public String completedSubmittalsText() {
		return fetchText(completeSubmittalText, WaitStrategy.VISIBLE, "Text" );		
	}
	
	public String completedSubmittalsDurationText() {
		return fetchText(completeSubmittalDurationText, WaitStrategy.VISIBLE, "Text" );		
	}
	
	public String viewCreate() throws InterruptedException {
		checkFluentElementDisplay(viewButton, "View button is visible");
		doFluentClick(viewButton, "View button is clicked");
		doFluentClick(saveView, "Save view button is clicked");
		doInputWithClear(viewName,"myView",WaitStrategy.VISIBLE, "View name is entered");
		doFluentClick(viewSave, "View name is saved");
		checkFluentElementDisplay(viewSuccessMessage, "View success message");	
		return fetchText(viewSuccessMessage, WaitStrategy.VISIBLE, "View success message");
	}
	
	public void viewSelect() throws InterruptedException {
		checkFluentElementDisplay(viewButton, "View button is visible");
		doFluentClick(viewButton, "View button is clicked");
		Thread.sleep(2000);	
		doFluentClick(viewSelect, "View is clicked");
	}
	
	public void viewDelete() throws InterruptedException {
		doClick(viewButton, WaitStrategy.CLICKABLE, "View button is clicked");
		doClick(viewButton, WaitStrategy.CLICKABLE, "View button is clicked");
		doClick(viewDelete, WaitStrategy.CLICKABLE, "View delete button is clicked");
		doClick(viewDeleteOk, WaitStrategy.CLICKABLE, "View delete Ok button is clicked");
		checkFluentElementDisplay(viewRemoveMessage, "Removed view message");
	}
	
	public void clickSubmittalTitleColumn() throws InterruptedException {
		doFluentClick(submittalTitleHeader, "Submittal title header is clicked");
	}
	
	public List<Integer> columnIDSort() {
		doFluentClick(submittalIdHeader, "Submittal header is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(submittalId);
		List<Integer> listBeforeSort= elementList.stream().map(ele->Integer.parseInt(ele.getText())).collect(Collectors.toList());
		List<Integer> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public List<String> columnStatusSort() throws InterruptedException {
		doFluentClick(statusColumnLabel, "Submittal Status coloumn is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(submittalStatus);
		List<String> listBeforeSort= elementList.stream().map(ele->ele.getText()).collect(Collectors.toList());
		/*for (String elm: listBeforeSort) {
			System.out.println("before" + elm);
		}*/
		List<String> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public String newSubmittalCreation(String spec) throws InterruptedException {
		doClick(newSubmittalButton, WaitStrategy.CLICKABLE, "New Submittal button is clicked");
		doInputWithClear(newSubmittalTitle,submittalTitle,WaitStrategy.VISIBLE, "Name is entered");
		doClick(bulkEditSpecification,WaitStrategy.CLICKABLE, "Spec section is clicked");	
		Thread.sleep(1000);	
		doSelectFromDropdownList(newSpecificationsList,spec, WaitStrategy.CLICKABLE, "Spec section dropdown value is selected");
		doInputWithClear(newSubmittalDiscription,"Test new submittal",WaitStrategy.VISIBLE, "New submittal description is entered");
		doScrollView(createSubmittalButton,WaitStrategy.VISIBLE);
		doClick(createSubmittalButton,WaitStrategy.CLICKABLE, "Create submittal button is clicked");
		Thread.sleep(1000);		
		return submittalTitle;		
	}
	
	public String searchSubmittal(String submittal) throws InterruptedException {
		Thread.sleep(1000);
		doClear(submittalSearch,WaitStrategy.VISIBLE, "Field is cleared");
		doInputWithClear(submittalSearch,submittal,WaitStrategy.VISIBLE, "Text to search is entered");
		Thread.sleep(1000);
		String submittalName = fetchText(submittalTitleColumn, WaitStrategy.VISIBLE, "Text" );	
		return submittalName;		
	}
	
	public List<LocalDate> nextDeadlineSort() throws InterruptedException {
		doFluentClick(statusColumnLabel, "Submittal Status coloumn is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(nextDeadlineDates);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
		List<LocalDate> listBeforeSort= elementList.stream().map(ele->LocalDate.parse(ele.getText(),formatter)).collect(Collectors.toList());
		List<LocalDate> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		Thread.sleep(1000);
		return listAfterSort;		
	}
	
	public String inlineEditSubmittalTitle(String Title) throws InterruptedException {
		doMouseHover(submittalTitleColumn, WaitStrategy.VISIBLE);
		doClick(editSubmittalTitle, WaitStrategy.CLICKABLE, "Inline edit of Submittal name is clicked");
		doClear(inlineEditSubmittalTitle,WaitStrategy.VISIBLE, "Float field is cleared");
		doInputWithoutClear(inlineEditSubmittalTitle, Title, WaitStrategy.VISIBLE, "Submittal Title is entered");
		doPressEnterKey(inlineEditSubmittalTitle, WaitStrategy.VISIBLE, "Submittal Title is entered");
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public String inlineEditSubmittalFloat(String floatValue) throws InterruptedException {
		doMouseHover(submittalPlannedFloatDuration, WaitStrategy.VISIBLE);
		doClick(editSubmittalFloat, WaitStrategy.CLICKABLE, "Inline edit of Submittal Float is clicked");
		doClear(inlineEditSubmittalFloat,WaitStrategy.VISIBLE, "Float field is cleared");
		doInputWithoutClear(inlineEditSubmittalFloat, floatValue, WaitStrategy.VISIBLE, "Submittal Float is entered");
		doPressEnterKey(inlineEditSubmittalFloat, WaitStrategy.VISIBLE, "Enter is clicked");
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public String submittalNumber(String number) throws InterruptedException {
		doClick(submittalTitleColumn, WaitStrategy.CLICKABLE, "Submittal title is clicked");
		doClear(gIsubmittalNumber,WaitStrategy.VISIBLE, "Submittal number is cleared");
		doInputWithClear(gIsubmittalNumber, number, WaitStrategy.CLICKABLE, "Submittal number is entered");
		doClick(gIsubmittalNumberLabel, WaitStrategy.CLICKABLE, "Submittal title is clicked");
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public void clickSubmittalMenu() throws InterruptedException {
		Thread.sleep(1000);
		doClick(submittalMenu, WaitStrategy.CLICKABLE, "Submittal menu is clicked");
	}
	
	public String submittalSpecSection() throws InterruptedException {
		String value = fetchText(submittalSpecification, WaitStrategy.VISIBLE, "Submittal spec section text is fetched");
		doClick(submittalTitleColumn, WaitStrategy.CLICKABLE, "Submittal title is clicked");
		doScrollView(gIsubmittalNumberLabel, WaitStrategy.VISIBLE);
		doClick(gIspecSection,WaitStrategy.CLICKABLE, "Spec section is clicked");
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(newSpecificationsList);
		for(WebElement elm : options) {	
				if(!(elm.getText().contains(value))) {
					elm.click();
					break;
				}				
			}
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;
	}
	
	public String submittalHistory() throws InterruptedException, AWTException, IOException {
		checkFluentElementDisplay(submittalTitleColumn, "Add button is visible");
		doFluentClick(submittalTitleColumn, "Submittal title is clicked");
		doFluentClick(attachmentsTab, "Attachments tab is clicked");
		doUpload(FrameworkConstants.getAttachmentPath(), attachmentAddButton);
		Thread.sleep(1000);
		pageRefresh();
		checkFluentElementDisplay(newVersionButton, "New Version button is visible");
		doFluentClick(submittalDetailsTab, "Submittal details tab is clicked");
		Thread.sleep(1000);
		doScrollView(workflowHistoryLabel, WaitStrategy.CLICKABLE);
		String name = fetchText(userName, WaitStrategy.VISIBLE, "username is fetched" );
		String emailId = fetchText(userId, WaitStrategy.VISIBLE, "user emailid is fetched" );
		String docName = fetchText(attachmentTitle, WaitStrategy.VISIBLE, "user emailid is fetched" );
		String history = name + " ("+ emailId + ") " + "has added" + " " + docName;
		doFluentClick(attachmentsTab, "Attachments tab is clicked");
		Thread.sleep(2000);
		doFluentClick(attachmentDeleteButton, "Attachments is Deleted");
		checkFluentElementDisplay(updateMessage, "Removed message is visible");
		return history;		
	}
	
	public String importSubmittal() throws InterruptedException, AWTException, IOException {
		Thread.sleep(3000);
		doFluentClick(submittalImportLogButton, "Submittal import log is clicked");
		doUpload(FrameworkConstants.getSubmittalImportCSVPath(),attachmentAddButton);
		Thread.sleep(1000);
		doFluentClick(submittalImport, "Submittal import log is uploaded");
		checkFluentElementDisplay(submittalImportedText, "Submittal are added");
		doFluentClick(durationXbutton, "Submittal import modal is closed");
		String submittalTitle = fetchText(submittalTitleColumn, WaitStrategy.VISIBLE, "Submittal title is fetched" );
		return submittalTitle;				
	}
	
	
	public String readSubmittalImportCSV() {
		String submittalName = CSVUtils.readDataFromCSV(FrameworkConstants.getSubmittalImportCSVPath(), "Submittal Title");
		return submittalName;
	}
	
	public void deleteSubmittal(String submittalName) throws InterruptedException {
		checkFluentElementDisplay(submittalSearch, "Deleted successfully");
		doFluentClick(submittalCheckbox, "Submittal checkbox is clicked");
		Thread.sleep(2000);
		doFluentClick(submittalDelete, "Submittal Delete button is clicked");
		checkFluentElementDisplay(modalTitle, "Modal title is visible");
		doFluentClick(yesModalButton, "Submittal Delete button is clicked");
		checkFluentElementDisplay(submittalDeleteSuccessfully, "Deleted successfully");		
	}
	
	public List<String> exportSubmittal() throws InterruptedException {
		checkFluentElementDisplay(submittalSearch, "Search is visible");
		List<WebElement> elements = doStoreElementList(submittalTitleColumn, WaitStrategy.VISIBLE);
		List<String> doStoreElementsTextList = new ArrayList<>();
		for(WebElement item : elements) {
			String text = item.getText();
			doStoreElementsTextList.add(text);
		}		
		doFluentClick(allSubmittalCheckbox, "Submittal checkbox is clicked");
		doFluentClick(submittalExportButton, "Submittal Export button is clicked");
		Thread.sleep(1000);
		return doStoreElementsTextList;
	}
	
	public List<String> readSubmittalExportCSV() {
		List<String> submittalNames = CSVUtils.csvColumnReader(1,FrameworkConstants.DOWNLOAD_FOLDER_PATH +"Submittal log_UIAutomation_Project01.csv", ",");
		List<String> doStoreElementsTextList = new ArrayList<>();
		for(String item : submittalNames) {
			String text = item.replace("\"", "");
			doStoreElementsTextList.add(text);
		}		
		return doStoreElementsTextList.stream().sorted().collect(Collectors.toList());
	}
	
	public void cleanDownloadFolder() throws InterruptedException {
	    File folder = new File(FrameworkConstants.getDownloadPath());
	    if (folder.exists()) {
            for (File file : folder.listFiles()) {
                    file.delete();
                }
            }
    }
	
	public void clickSubmittalTitle(String submittalName) throws InterruptedException {
		checkFluentElementDisplay(submittalSearch, "Search is visible");
		doInputWithClear(submittalSearch,submittalName,WaitStrategy.VISIBLE, "Search text is entered");
		doFluentClick(submittalTitleColumn, "Submittal Title is clicked");
		checkFluentElementDisplay(submittalSchedule, "Submittal Schedule is visible");
	}
	
	public void materialOnsiteStorageScroll() {
		doScrollView(materialOnsiteStorage, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(materialOnsiteStorage, "Material onsite storage text is displayed");
	}
	
	public void submittalScheduleScroll() throws InterruptedException {
		doScrollView(submittalSchedule, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(submittalSchedule, "Submittal schedule text is displayed");	
		Thread.sleep(1000);
	}
	
	public void selectDatefromDatePicker(int cellNum) throws InterruptedException {
		
		doFluentClick(materialCalendarIcon, "Material calendar icon is clicked");
		
		String excelDate = ExcelUtils.getExcelDataValue("Date_Block", 7, cellNum);
		String[] trimDate = excelDate.split("-");
		
		String currentDateValue = fetchText(datePickerTitleValue, WaitStrategy.VISIBLE, "Current month and year is fetched" );
		String currentMonth = currentDateValue.substring(0,3).trim().toString();
		String currentYear = currentDateValue.substring(3, 7).trim().toString();
		
		String month = String.valueOf(Month.of(Integer.parseInt(trimDate[0]))).substring(0,3).toString();
		String date = trimDate[1].replaceAll("^0+", "").trim().toString();
		String year = trimDate[2].trim().toString();

			while(!(currentMonth.equalsIgnoreCase(month) && currentYear.equals(year))) {
				doFluentClick(calendarNextButton, "Next button is clicked");	
				currentDateValue = fetchText(datePickerTitleValue, WaitStrategy.VISIBLE, "Current month and year is fetched" );
				currentMonth = currentDateValue.substring(0,3).trim().toString();
				currentYear = currentDateValue.substring(3, 7).trim().toString();
				}		
		
			doSelectFromDropdownWithBreak(pickerDate, date, WaitStrategy.VISIBLE, "Date is selected");
			checkFluentElementDisplay(updateMessage, "Successful message is displayed");	
			Thread.sleep(2000);
	}
	
	public List<String> submittalPlannedDate() {
		List<String> submittalPlannedDatesList = doStoreElementsTextList(submittalPlannedDates, WaitStrategy.VISIBLE, "List of dates is stored");
		return submittalPlannedDatesList;		
	}
	
	public List<String> materialPlannedDate() {
		List<String> materialPlannedDatesList = doStoreElementsTextList(materialPlannedDates, WaitStrategy.VISIBLE, "List of dates is stored");
		return materialPlannedDatesList;		
	}
	
	public List<String> submittalProjectedDate() {
		List<String> submittalPlannedDatesList = doStoreElementsTextList(submittalProjectedDates, WaitStrategy.VISIBLE, "List of dates is stored");
		return submittalPlannedDatesList;		
	}
	
	public List<String> materialProjectedDate() {
		List<String> materialPlannedDatesList = doStoreElementsTextList(materialProjectedDates, WaitStrategy.VISIBLE, "List of dates is stored");
		return materialPlannedDatesList;		
	}
	
	public List<String> validateSubmittalExcelDates(int rowNum) throws InterruptedException {
		List<String> excelSubmittalDateList = new ArrayList<String>();
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 1));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 3));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 5));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 7));
		excelSubmittalDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 9));	
		return excelSubmittalDateList;		
	}
	
	public List<String> validateMaterialExcelDates(int rowNum) throws InterruptedException {
		List<String> excelMaterialDateList = new ArrayList<String>();
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 11));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 13));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 15));
		excelMaterialDateList.add(ExcelUtils.getExcelCachedValue("Date_Block", rowNum, 17));
		return excelMaterialDateList;		
	}
	
	public void clearCalanderDate() throws InterruptedException {
			doFluentClick(materialCalendarIcon, "Material calendar icon is clicked");
			doFluentClick(clearDate, "Clear Button is clicked");
			checkFluentElementDisplay(updateMessage, "Successful message is displayed");			
	}
		
}