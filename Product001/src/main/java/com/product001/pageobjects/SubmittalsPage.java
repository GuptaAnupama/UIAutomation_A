package com.product001.pageobjects;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import com.product001.enums.WaitStrategy;
import com.product001.Driver.DriverManager;

public final class SubmittalsPage extends BasePage {
	

//============================================= PAGE LOCATORS ===========================================// 
	
	String submittalTitle = randomValues(); 
	private final By submittalSearch = By.xpath("//input[@placeholder='Search Submittals']");
	private final By allSubmittalCheckbox = By.xpath("//input[contains(@aria-label,'Press Space')]");
	private final By bulkEditButton = By.xpath("//button[@title='Actions']");
	private final By bulkEditDetailsButton = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By bulkEditDurationButton = By.xpath("//span[contains(text(),'Bulk Edit Durations')]");
	private final By bulkEditDetailsTitle = By.xpath("//div[@class='ant-modal-title']");
	private final By durationEditButton = By.xpath("//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']");
	private final By durationSaveButton = By.xpath("//span[contains(text(),'Save')]");
	private final By durationXbutton = By.xpath("//span[@class='anticon anticon-close ant-modal-close-icon']");
	private final By submittalStatus = By.xpath("//div[@col-id='status']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By submittalState = By.xpath("//div[@col-id='state']//span[@class='ag-cell-value']");
	private final By newSubmittalButton = By.xpath("//button[@data-testid='new-submittal-button']");
	private final By newSubmittalTitle = By.xpath("//input[@placeholder='Enter Submittal title']");
	private final By newSubmittalDiscription = By.xpath("//textarea[@placeholder='Fill the Description']");
	private final By createSubmittalButton = By.xpath("//button[@type='submit']");
	private final By nextDeadlineDates = By.xpath("//div[@col-id='next_planned_deadline']//span[@class='ag-cell-value']//child::div//div");
	private final By editSubmittalTitle = By.xpath("//span[@class='anticon anticon-edit cell-edit-icon px-2']");
	private final By updateMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[2]");
	private final By inlineEditSubmittalTitle = By.xpath("//div[@class='ag-cell-edit-wrapper']//input[contains(@class,'ag-text-field-input')]");
	private final By editSubmittalFloat = By.xpath("//div[@col-id='planned_float']//span[@class='anticon anticon-edit cell-edit-icon']");
	private final By inlineEditSubmittalFloat = By.xpath("//div[@col-id='planned_float']//div[@class='h-full flex items-end']//input[contains(@type,'number')]");
		
	private final By submittalId = By.xpath("//a[@class='gridIdLink']");
	private final By submittalTitleColumn = By.xpath("//a[@class='gridIdLink grow truncate text-left']");
	private final By submittalSpecification = By.xpath("//div[@col-id='custom_spec_section']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By submittalType = By.xpath("//div[@class='grow truncate text-left']");
	private final By submittalResponsibleContractor = By.xpath("//div[@class='grow truncate']");
	private final By submittalSubmitter = By.xpath("//div[@col-id='submitter']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalGC = By.xpath("//div[@col-id='gc_reviewer']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalDesignReviewer = By.xpath("//div[@col-id='design_reviewer']//div[@class='grow']//p[@class='colFirstValue']");
	private final By submittalPrep = By.xpath("//div[@col-id='offset_1']//child::span[@class='ag-cell-value']");
	private final By submittalGCDuration = By.xpath("//div[@col-id='offset_2']//child::span[@class='ag-cell-value']");
	private final By submittalDesignDuration = By.xpath("//div[@col-id='offset_3']//child::span[@class='ag-cell-value']");
	private final By submittalPlannedFloatDuration = By.xpath("//div[@col-id='planned_float']//child::div[@class='grow overflow-hidden truncate']");
		
	private final By bulkEditSpecification = By.xpath("//label[@title='SPEC SECTION']//following::div[3]");
	private final By bulkEditType = By.xpath("//label[@title='TYPE']//following::div[1]");
	private final By bulkEditRC = By.xpath("//label[@title='RESPONSIBLE CONTRACTOR']//following::div[3]");
	private final By bulkEditSubmitterValue = By.xpath("//label[@title='SUBMITTER']//following::div[3]//div//div//span[2]//div[1]");
	private final By bulkEditSubmitter = By.xpath("//label[@title='SUBMITTER']//following::div[3]");
	private final By bulkEditGC = By.xpath("//label[@title='GC REVIEWER']//following::div[3]//child::span[@class='ant-select-selection-item']//div[1]");
	private final By bulkEditDesignReviewer = By.xpath("//label[@title='DESIGN REVIEWER']//following::div[3]//child::span[@class='ant-select-selection-item']//div[1]");
	
	private final By specificationsList = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By newSpecificationsList = By.xpath("//span[@class='ant-select-item-option-state']//preceding::div[1][contains(@class,'ant-select-item-option-content')]");
	private final By typeList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By rcList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By submitterList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By designReviewerList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//div//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By gcList = By.xpath("//div[contains(@class,'ant-select-item-option')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By completeSubmittalText = By.xpath("//div[contains(text(),'Closed submittals will not be updated.')]");
	private final By completeSubmittalDurationText = By.xpath("//div[contains(text(),'Durations cannot be edited as all the selected submittals are closed.')]");
	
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
	
	private final By searchColumnsButton = By.xpath("//button[@class='ag-side-button-button']");
	private final By searchColumnCheckboxes = By.xpath("//input[@placeholder='Search...']");	
	private final By columnCheckboxes = By.xpath("//span[contains(@class,'ag-column-select-column-drag-handle')]//following::input[@type='checkbox']");
	private final By reponsibleContractorCheckbox = By.xpath("//div[@aria-label='RESPONSIBLE CONTRACTOR Column']//child::div[1]//child::div[2]//input[@type='checkbox']");
	private final By submitterCheckbox = By.xpath("//div[@aria-label='SUBMITTER Column']//child::div[1]//child::div[2]//input[@type='checkbox']");
	private final By colHeaderCheckbox = By.xpath("//div[@ref='eSelect']//input");
	private final By allColumnSelect = By.xpath("//input[@aria-label='Toggle Select All Columns']");

	private final By statusColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'STATUS')]");
	private final By statusFilterIcon = By.xpath("//div[@col-id='status']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By statusFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Select')]");
	private final By statusFilterClosedDistributed = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Closed')]");
	private final By statusFilterImg = By.xpath("//span[@aria-label='filter']//span");
	private final By filterButton = By.xpath("//div[contains(@class,'custom-filter-bar')]");
	private final By filterClearButton = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear')]");
	
	private final By stateColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'STATE')]");
	private final By stateFilterIcon = By.xpath("//div[@col-id='state']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By stateFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Select')]");
	private final By stateFilterOpen = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Open')]");
	private final By stateFilterImg = By.xpath("//span[@aria-label='filter']//span");
	
	private final By viewButton = By.xpath("//span[contains(text(),'Views')]");
	private final By saveView = By.xpath("//span[contains(text(),'Save Current View')]");
	private final By viewName = By.xpath("//input[@placeholder='Enter View Name here']");
	private final By viewSave = By.xpath("//span[contains(text(),'SAVE')]");
	private final By viewSuccessMessage = By.xpath("//span[contains(text(),'Successfully added a view')]");
	private final By viewDelete = By.xpath("//span[@aria-label='delete']");
	private final By viewDeleteOk = By.xpath("//span[contains(text(),'OK')]");
	
	private final By submittalTitleHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'SUBMITTAL TITLE')]");
	private final By submittalIdHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]");
	private final By gIsubmittalNumber = By.xpath("//label[@title='SUBMITTAL NUMBER']/following::div[1]//input[@type='text']");
	private final By gIsubmittalNumberLabel = By.xpath("//label[@title='SUBMITTAL NUMBER']");
	private final By submittalMenu = By.xpath("//div[@class='flex items-center ml-4 border-solid border-[black] border-x-0 border-t-0 border-b-2 font-semibold'][contains(text(),'Submittals')]");
	private final By gIspecSection = By.xpath("//div[contains(text(),'SPEC SECTION')]//following::div[1]");
	private final By descriptionLabel = By.xpath("//label[@title='DESCRIPTION']");
	
	private final By attachmentsTab = By.xpath("//div[@role='tab'][contains(text(),'Attachments')]");
	private final By submittalDetailsTab = By.xpath("//div[@role='tab'][contains(text(),'Submittal Details')]");
	private final By attachmentAddButton = By.xpath("//button[@class='ant-btn ant-btn-default ant-btn-block']");
	private final By attachmentDeleteButton = By.xpath("//span[@aria-label='delete']");

	
//============================================= PAGE METHODS ===========================================// 
	
	public boolean checkSubmittalSearchBoxPresence() throws InterruptedException {
		checkPresence(submittalSearch, WaitStrategy.VISIBLE, "Submittal is present");
		return true;
	}
	
	public void clickPendingSubmittalCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(submittalStatus, allSubmittalCheckbox,"Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void clickCompletedSubmittalsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(submittalStatus, allSubmittalCheckbox,"Closed & Distributed", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public boolean sBulkEditButtonPresence() {
		checkPresence(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is present");
		return true;	
	}
	
	public boolean sBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(bulkEditDetailsButton, WaitStrategy.VISIBLE, "Edit details button is present");
		return true;	
	}
	
	public boolean sBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(bulkEditDurationButton, WaitStrategy.VISIBLE, "Edit details button is present");
		return true;	
	}
	
	public String clickSBulkEditDetails() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(bulkEditDetailsButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(bulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Details Title is fetched");
	}
	
	public String clickSBulkEditDurations() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(bulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(bulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Duration Title is fetched");
	}
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalSpecification, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalType() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalType, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalRC() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalResponsibleContractor, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmitter() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalSubmitter, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalGC() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalGC, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalDesignReviewer() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalDesignReviewer, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalPrepDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalPrep, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalGCDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalGCDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalDesignDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalDesignDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalFloatDuration() throws InterruptedException {
		return doRetrieveValues(submittalStatus, allSubmittalCheckbox, submittalId, submittalPlannedFloatDuration, "Pending SC Assignment", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
		
	public void bulkEditSubmittalSpecifications(String value) throws InterruptedException {
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");
		Thread.sleep(1000);
		doSelectFromDropdownList(specificationsList,value, WaitStrategy.VISIBLE, "Spec section dropdown value is selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}
	
	public void bulkEditSubmittalType(String value) throws InterruptedException {
		doClick(bulkEditType,WaitStrategy.VISIBLE, "Type section is clicked");
		Thread.sleep(1000);
		doSelectFromDropdownList(typeList,value, WaitStrategy.VISIBLE, "Type section dropdown value selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}
	
	public String bulkEditSubmittalResponsibleContractor() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditRC).getText();
		doClick(bulkEditRC,WaitStrategy.VISIBLE, "RC section is clicked");	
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
			
			doClick(bulkEditSubmitter,WaitStrategy.VISIBLE, "Submitter section is clicked");		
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
		doClick(bulkEditSubmitter,WaitStrategy.VISIBLE, "Submitter section is clicked");		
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
		doClick(bulkEditGC,WaitStrategy.VISIBLE, "Bulk edit GC is clicked");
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
		doClick(bulkEditDesignReviewer,WaitStrategy.VISIBLE, "Bulk edit Desgin reviewer is clicked");	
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
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk Edit Duration is clicked");
		doClick(submittalPrepEdit, WaitStrategy.VISIBLE, "Edit button is clicked");
		Thread.sleep(1000);
		doInput(submittalPrepBox, prep, WaitStrategy.VISIBLE, "Data is entered for Submittal Prep duration entered");
		doClick(submittalPrepCheck, WaitStrategy.VISIBLE, "Check button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return prep;
	}
	
	public String bulkEditSubmittalGCDuration(String gcDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk Edit Duration is clicked");
		doClick(submittalGCReviewEdit, WaitStrategy.VISIBLE, "Edit button is clicked");
		Thread.sleep(1000);
		doInput(submittalGCReviewBox, gcDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal GC review");
		doClick(submittalGCReviewCheck, WaitStrategy.VISIBLE, "Check button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return gcDuration;
	}
	
	public String bulkEditSubmittalDesignDuration(String designDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk Edit Duration is clicked");
		doClick(submittalDesignEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInput(submittalDesignBox, designDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal Design Duration");
		doClick(submittalDesignCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return designDuration;
	}
	
	public String bulkEditSubmittalFloatDuration(String floatDuration) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk Edit Duration Button is clicked");
		Thread.sleep(1000);
		doScrollView(submittalPlannedFloatEdit, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doClick(submittalPlannedFloatEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		doInput(submittalPlannedFloatBox, floatDuration, WaitStrategy.VISIBLE, "Data is entered for Submittal Float");
		doClick(submittalPlannedFloatCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return floatDuration;
	}
		
	public void selectSubmittalGridColumn(String columnName) throws InterruptedException {
		doClick(searchColumnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement allcheckbox = DriverManager.getDriver().findElement(allColumnSelect);
			for(int i=0;i<2;i++) {
				allcheckbox.click();
			}
		doInput(searchColumnCheckboxes, columnName, WaitStrategy.VISIBLE, "Column name searched");
		WebElement checkbox = DriverManager.getDriver().findElement(columnCheckboxes);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				DriverManager.getDriver().findElement(colHeaderCheckbox).click();
			}
		doClick(searchColumnsButton, WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
	}
	
	public void selectRCColumn(String columnName) throws InterruptedException {
		doClick(searchColumnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(reponsibleContractorCheckbox);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				checkbox.click();
			}
		doClick(searchColumnsButton, WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
	}	
	
	public void selectSubmitterColumn(String columnName) throws InterruptedException {
		doClick(searchColumnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(submitterCheckbox);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				checkbox.click();
			}
		doClick(searchColumnsButton, WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
	}
	
	public void filterForStatusClosed() throws InterruptedException {
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		doClick(statusFilterIcon, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterAll, WaitStrategy.VISIBLE, "Status filter is clicked");	
		doClick(statusFilterClosedDistributed, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterImg, WaitStrategy.VISIBLE, "Status filter is clicked");
		Thread.sleep(1000);	
	}
	
	public void filterForStatusOpen() throws InterruptedException {
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		doClick(statusFilterIcon, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterClosedDistributed, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterImg, WaitStrategy.VISIBLE, "Status filter is clicked");
		Thread.sleep(1000);	
	}
	
	public void filterForStateOpen() throws InterruptedException {
		doMouseHover(stateColumnLabel, WaitStrategy.VISIBLE);
		doClick(stateFilterIcon, WaitStrategy.VISIBLE, "State filter is clicked");
		doClick(stateFilterAll, WaitStrategy.VISIBLE, "State filter is clicked");	
		doClick(stateFilterOpen, WaitStrategy.VISIBLE, "State filter is clicked");
		doClick(stateFilterImg, WaitStrategy.VISIBLE, "State filter is clicked");
		Thread.sleep(1000);	
	}
	
	public List<WebElement> elementList() throws InterruptedException {
		List<WebElement> listOfElements= doStoreList(submittalStatus, WaitStrategy.VISIBLE);	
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
		doClick(filterButton, WaitStrategy.VISIBLE, "Filter button is clicked");
		Thread.sleep(1000);	
		doClick(filterClearButton, WaitStrategy.VISIBLE, "Filter is cleared");		
	}
	
	public String completedSubmittalsText() {
		return fetchText(completeSubmittalText, WaitStrategy.VISIBLE, "Text" );		
	}
	
	public String completedSubmittalsDurationText() {
		return fetchText(completeSubmittalDurationText, WaitStrategy.VISIBLE, "Text" );		
	}
	
	public String viewSelection() throws InterruptedException {
		doClick(viewButton, WaitStrategy.VISIBLE, "View button is clicked");
		doClick(saveView, WaitStrategy.VISIBLE, "Save view button is clicked");
		doInput(viewName,"myView",WaitStrategy.VISIBLE, "View name is entered");
		doClick(viewSave, WaitStrategy.VISIBLE, "View name is saved");	
		Thread.sleep(2000);
		return fetchText(viewSuccessMessage, WaitStrategy.VISIBLE, "View success message");		
	}
	
	public void viewDelete() throws InterruptedException {
		doClick(viewButton, WaitStrategy.VISIBLE, "View button is clicked");
		doClick(viewButton, WaitStrategy.VISIBLE, "View button is clicked");
		doClick(viewDelete, WaitStrategy.VISIBLE, "View delete button is clicked");
		doClick(viewDeleteOk, WaitStrategy.VISIBLE, "View button is clicked");	
	}
	
	public void clickSubmittalTitleColumn() throws InterruptedException {
		doClick(submittalTitleHeader, WaitStrategy.VISIBLE, "View button is clicked");
	}
	
	public List<Integer> columnIDSort() {
		doClick(submittalIdHeader, WaitStrategy.VISIBLE, "Submittal header is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(submittalId);
		List<Integer> listBeforeSort= elementList.stream().map(ele->Integer.parseInt(ele.getText())).collect(Collectors.toList());
		List<Integer> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public List<String> columnStatusSort() throws InterruptedException {
		doClick(statusColumnLabel, WaitStrategy.VISIBLE, "Submittal Status coloumn is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(submittalStatus);
		List<String> listBeforeSort= elementList.stream().map(ele->ele.getText()).collect(Collectors.toList());
		List<String> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public String newSubmittalCreation(String spec) throws InterruptedException {
		doClick(newSubmittalButton, WaitStrategy.VISIBLE, "New Submittal button is clicked");
		doInput(newSubmittalTitle,submittalTitle,WaitStrategy.VISIBLE, "Name is entered");
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
		Thread.sleep(1000);	
		doSelectFromDropdownList(newSpecificationsList,spec, WaitStrategy.VISIBLE, "Spec section dropdown value is selected");
		doInput(newSubmittalDiscription,"Test new submittal",WaitStrategy.VISIBLE, "New submittal description is entered");
		doScrollView(createSubmittalButton,WaitStrategy.VISIBLE);
		doClick(createSubmittalButton,WaitStrategy.VISIBLE, "Create submittal button is clicked");
		Thread.sleep(1000);		
		return submittalTitle;		
	}
	
	public String searchSubmittal(String submittal) throws InterruptedException {
		Thread.sleep(2000);
		doClear(submittalSearch,WaitStrategy.VISIBLE, "Float field is cleared");
		doInput(submittalSearch,submittal,WaitStrategy.VISIBLE, "Submittal Title is entered");
		Thread.sleep(1000);
		String submittalName = fetchText(submittalTitleColumn, WaitStrategy.VISIBLE, "Text" );	
		return submittalName;		
	}
	
	public List<LocalDate> nextDeadlineSort() throws InterruptedException {
		doClick(statusColumnLabel, WaitStrategy.VISIBLE, "Submittal Next deadline coloumn is clicked");		
		List<WebElement> elementList = DriverManager.getDriver().findElements(nextDeadlineDates);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
		List<LocalDate> listBeforeSort= elementList.stream().map(ele->LocalDate.parse(ele.getText(),formatter)).collect(Collectors.toList());
		/*for(LocalDate elm: listBeforeSort) {
				System.out.println("before" + elm.toString());			
		}*/
		List<LocalDate> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		/*for(LocalDate elm: listAfterSort) {
			System.out.println("after" + elm.toString());			
		}*/
		Thread.sleep(1000);
		return listAfterSort;		
	}
	
	public String inlineEditSubmittalTitle(String Title) throws InterruptedException {
		doMouseHover(submittalTitleColumn, WaitStrategy.VISIBLE);
		doClick(editSubmittalTitle, WaitStrategy.VISIBLE, "Inline edit of Submittal name is clicked");
		doInputValue(inlineEditSubmittalTitle, Title, WaitStrategy.VISIBLE, "Submittal Title is entered");
		doEnter(inlineEditSubmittalTitle, WaitStrategy.VISIBLE, "Submittal Title is entered");
		Thread.sleep(1000);
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		Thread.sleep(2000);
		pageRefresh();
		Thread.sleep(2000);
		return successMessage;		
	}
	
	public String inlineEditSubmittalFloat(String Title) throws InterruptedException {
		doMouseHover(submittalPlannedFloatDuration, WaitStrategy.VISIBLE);
		doClick(editSubmittalFloat, WaitStrategy.VISIBLE, "Inline edit of Submittal Float is clicked");
		doClear(inlineEditSubmittalFloat,WaitStrategy.VISIBLE, "Float field is cleared");
		doInputValue(inlineEditSubmittalFloat, Title, WaitStrategy.VISIBLE, "Submittal Float is entered");
		doEnter(inlineEditSubmittalFloat, WaitStrategy.VISIBLE, "Enter is clicked");
		Thread.sleep(1000);
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		Thread.sleep(2000);
		return successMessage;		
	}
	
	public String submittalNumber(String number) throws InterruptedException {
		doClick(submittalTitleColumn, WaitStrategy.VISIBLE, "Submittal title is clicked");
		doClear(gIsubmittalNumber,WaitStrategy.VISIBLE, "Submittal number is cleared");
		doInputValue(gIsubmittalNumber, number, WaitStrategy.VISIBLE, "Submittal number is entered");
		doClick(gIsubmittalNumberLabel, WaitStrategy.VISIBLE, "Submittal title is clicked");
		Thread.sleep(1000);
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		Thread.sleep(2000);
		return successMessage;		
	}
	
	public void clickSubmittalMenu() throws InterruptedException {
		doScrollView(submittalMenu, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doClick(submittalMenu, WaitStrategy.VISIBLE, "Submittal menu is clicked");
	}
	
	public String submittalSpecSection() throws InterruptedException {
		String value = fetchText(submittalSpecification, WaitStrategy.VISIBLE, "Submittal spec section text is fetched");
		doClick(submittalTitleColumn, WaitStrategy.VISIBLE, "Submittal title is clicked");
		doScrollView(descriptionLabel, WaitStrategy.VISIBLE);
		doClick(gIspecSection, WaitStrategy.VISIBLE, "Spec section is clicked");
		List<WebElement> options = DriverManager.getDriver().findElements(specificationsList);
		for(WebElement elm : options) {	
				if(!(elm.getText().contains(value))) {
					elm.click();
					break;
				}				
			}
		Thread.sleep(1000);
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;
	}
	
	public String submittalHistory() throws InterruptedException, AWTException {
		doClick(submittalTitleColumn, WaitStrategy.VISIBLE, "Submittal title is clicked");
		doClick(attachmentsTab, WaitStrategy.VISIBLE, "Attchments tab is clicked");
		Thread.sleep(1000);
		doClick(attachmentAddButton, WaitStrategy.VISIBLE, "Add button is clicked");
		Thread.sleep(1000);
		Robot rb = new Robot();
		StringSelection str = new StringSelection("C:\\Users\\Ragini\\ABC.docx");
	    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(str, null);

		    rb.keyPress(KeyEvent.VK_CONTROL);
		    rb.keyPress(KeyEvent.VK_V);
		    rb.keyRelease(KeyEvent.VK_CONTROL);
		    rb.keyRelease(KeyEvent.VK_V);
		    rb.keyPress(KeyEvent.VK_ENTER);
		    rb.keyRelease(KeyEvent.VK_ENTER);
	   
		Thread.sleep(3000);
		doClick(submittalDetailsTab, WaitStrategy.VISIBLE, "Submittal details tab is clicked");
	    doClick(attachmentDeleteButton, WaitStrategy.VISIBLE, "Attchments tab is Deleted");
	    String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
	    return successMessage;
		
	}
}