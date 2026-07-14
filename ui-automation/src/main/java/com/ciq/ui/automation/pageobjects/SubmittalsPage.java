package com.ciq.ui.automation.pageobjects;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ciq.ui.automation.constants.FrameworkConstants;
import com.ciq.ui.automation.exceptions.InvalidExcelPathException;
import com.ciq.ui.automation.reports.ExtentLogger;
import com.ciq.ui.automation.utils.CSVUtils;
import com.ciq.ui.automation.utils.WaitUtils;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

public final class SubmittalsPage extends BasePage {
	

//============================================= PAGE LOCATORS ===========================================// 
	
	String submittalTitle = randomValues(); 
	
	private final String submittalSearch = "//input[@class='ant-input'][@placeholder='Search Submittals']";
	// Per-row selection checkbox in the Submittals ag-grid.
	// The earlier selector relied on chained class names that change with
	// every ag-grid theme bump and also matched checkboxes whose own
	// receive-click region was covered by sticky overlays — clicks would
	// resolve to the element but the click event timed out at 60s
	// (verified failure mode 2026-06-03). The new selector targets the
	// stable per-row data-testid (`ag-selection-checkbox:row-id=<uuid>`)
	// which only the selectable rows expose.
	private final String submittalCheckbox =
		"//*[starts-with(@data-testid,'ag-selection-checkbox:row-id=')]";
	private final String allSubmittalCheckbox = "//div[@col-id='ag-Grid-SelectionColumn']//input[@aria-label='Column with Header Selection']";
	private final String bulkEditButton = "//button[@title='Actions']";
	private final String bulkEditDetailsButton = "//span[contains(text(),'Details')]";
	private final String bulkEditDurationButton = "//span[@data-testid='bulk-edit-durations-button' and contains(text(),'Durations')]";
	private final String bulkEditLinks = "//span[contains(text(),'Links')]";
	private final String bulkEditDetailsTitle = "//div[@class='ant-modal-title']";
	private final String durationEditButton = "//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']";
	private final String durationSaveButton = "//button[contains(@class,'ant-btn-sm px-4')]//span[contains(text(),'Save')]";
	private final String durationXbutton = "//span[@class='anticon anticon-close ant-modal-close-icon']";
	private final String submittalStatus = "//div[@col-id='status']//div[@class='leading-normal']";
	private final String submittalState = "//div[@col-id='state']//span[@class='ag-cell-value']";
	private final String addSubmittalButton = "//button[@data-testid='new-submittal-button' and @title='Add Submittal']";
	private final String individualSubmittalCreation = "//div[@class='font-medium text-black text-opacity-90' and contains(text(),'Create Individually')]";
	private final String newSubmittalTitle = "//input[@placeholder='Enter Submittal title']";
	private final String newSubmittalDescription = "//textarea[@placeholder='Fill the Description']";
	private final String createSubmittalButton = "//button[@type='submit' or @data-testid='button-create-submittal']";
	private final String nextDeadlineDates = "//div[@col-id='next_planned_deadline']//span[@class='ag-cell-value']//child::div//div";
	private final String editSubmittalTitle = "//span[@class='anticon anticon-edit cell-edit-icon px-2' and @aria-label='edit']";
	private final String updateMessage = "//div[@class='ant-message-custom-content ant-message-success']//span[2]";
	private final String inlineEditSubmittalTitle = "//div[@col-id='title']//div[@class='ag-cell-edit-wrapper']//input[contains(@class,'ag-text-field-input')]";
	private final String editSubmittalFloat = "//div[@col-id='planned_float']//span[@class='anticon anticon-edit cell-edit-icon']";
	private final String inlineEditSubmittalFloat = "//div[@col-id='planned_float']//div[contains(@class,'ag-number-field-input-wrapper')]//input[contains(@type,'number')]";

	private final String submittalId = "//a[@class='gridIdLink']";
	private final String submittalTitleColumn = "//div[@data-testid='title' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String submittalSpecification = "//div[@col-id='custom_spec_section']//div[@class='truncated-text-container truncate max-w-full w-full ' or @data-testid='custom_spec_section']";
	private final String submittalType = "//div[@col-id='type']//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='type']";
	private final String submittalResponsibleContractor = "//div[@col-id='responsible_contractor']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String submittalSubmitter = "//div[@col-id='submitter']//div[@class='truncated-text-container truncate max-w-full w-full ' or @data-testid='submitter']";
	private final String submittalGC = "//div[@col-id='gc_reviewer']//div[@class='truncated-text-container truncate max-w-full w-full ' or @data-testid='gc_reviewer']";
	private final String submittalDesignReviewer = "//div[@col-id='design_reviewer']//div[@class='truncated-text-container truncate max-w-full w-full ' or @data-testid='design_reviewer']";
	private final String submittalPrep = "//div[@col-id='name_offset_1']//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='name_offset_1' and contains(text(),'SC Submittal Prep')]";
	private final String submittalGCDuration = "//div[@col-id='name_offset_2']//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='name_offset_2' and contains(text(),'GC Review')]";
	private final String submittalPlannedFloatDuration = "//div[@col-id='planned_float']//div[@class='truncated-text-container truncate max-w-full w-full ' or @data-testid='planned_float']";

	private final String bulkEditSpecification = "//label[@title='Spec Section']//following::div[1]//span[@class='ant-select-selection-item']";
	private final String newSpecificationsList = "//span[@class='ant-select-item-option-state']//preceding::div[1][contains(@class,'ant-select-item-option-content')]";
	private final String applyButton = "//span[contains(text(),'Apply')]";
	private final String notificationMessage = "//span[contains(@class,'notification-title')]";
	private final String completeSubmittalText = "//div[contains(text(),'Closed submittals will not be updated.')]";
	private final String completeSubmittalDurationText = "//div[contains(text(),'Durations for completed milestones will not be updated')]";

	private final String submittalPrepEdit = "//span[@aria-label='SC Submittal Prep']//following-sibling::div//span[@aria-label='edit']";
	private final String submittalPrepBox = "//span[@aria-label='SC Submittal Prep']//following::input[@id='name'][1]";
	private final String submittalPrepCheck = "//span[@aria-label='SC Submittal Prep']//following::span[@aria-label='check'][1]";
	private final String submittalGCReviewEdit = "//span[@aria-label='GC Review']//following-sibling::div//span[@aria-label='edit']";
	private final String submittalGCReviewBox = "//span[@aria-label='GC Review']//following::input[@id='name'][1]";
	private final String submittalGCReviewCheck = "//span[@aria-label='GC Review']//following::span[@aria-label='check'][1]";
	private final String submittalPlannedFloatEdit = "//span[@aria-label='Submittal Planned Float']//following-sibling::div//span[@aria-label='edit']";
	private final String submittalPlannedFloatBox = "//span[@aria-label='Submittal Planned Float']//following::input[@id='name'][1]";
	private final String submittalPlannedFloatCheck = "//span[@aria-label='Submittal Planned Float']//following::span[@aria-label='check'][1]";

	private final String columnsSideButton = "//span[@class='ag-side-button-label' and contains(text(),'Columns')]";
	private final String searchColumnCheckboxes = "//input[@placeholder='Search...' and @aria-label='Filter Columns Input']";
	private final String columnCheckboxes = "//div[@class='ag-virtual-list-item ag-column-select-virtual-list-item']//input[@class='ag-input-field-input ag-checkbox-input']";
	private final String statusColumnLabel = "//span[@class='ag-header-cell-text'][contains(text(),'Status')]";
	private final String statusFilterIcon = "//div[@col-id='status']//span[@class='ag-icon ag-icon-menu']";
	private final String statusFilterAll = "//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'(Select')]";
	private final String statusFilterClosedDistributed = "//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Closed')]";
	private final String statusFilterImg = "//span[@aria-label='filter']//span";
	private final String filterButton = "//button[contains(@class,'custom-filter-bar')]//span[contains(text(),'Filter')]";
	private final String filterClearButton = "//button[contains(@class,'ant-btn ant-btn-default') or @data-testid='index-button-clear-all']/span[contains(text(),'Clear')]";
	private final String stateColumnLabel = "//div[@col-id='state' and @role='columnheader']";
	private final String stateFilterIcon = "//div[@col-id='state']//span[@class='ag-icon ag-icon-menu']";
	private final String stateFilterOpen = "//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Open')]";

	private final String viewButton = "//span[contains(text(),'Views')]";
	private final String saveView = "//button[contains(@data-testid,'index-button' )and @class='ant-btn ant-btn-primary']/span[contains(text(),'Save')]";
	private final String viewName = "//input[@placeholder='Enter name' and @data-testid='index-view-name-input']";
	private final String viewSelect = "//div[contains(@class,'w-full flex items-center')][1]//div[contains(@class,'truncated-text-container truncate max-w-full w-full text-sm')]";
	private final String viewSuccessMessage = "//span[contains(text(),'Successfully added')]";
	private final String viewOptions = "//div[contains(@class,'w-full flex items-center px-4 py-3 justify-between')][2]//span[@data-testid='button-view-actions' and contains(@class,'ant-dropdown-trigger cursor-pointer text')]";
	private final String viewDelete = "//span[@class='ant-dropdown-menu-title-content']/span[contains(text(),'Delete') and @data-testid='button-delete']";
	private final String viewDeleteOk = "//button//span[contains(text(),'Delete')]";
	private final String viewRemoveMessage = "//span[contains(text(),'Successfully removed')]";
	
	private final String submittalTitleHeader = "//div[@col-id='title' and @role='columnheader']";
	private final String submittalIdHeader = "//div[@col-id='submittal_sequence_id' and @role='columnheader']";
	private final String gIsubmittalNumber = "//label[@title='Submittal Number']/following::div[1]//input[@type='text' or @data-testid='sgi-input-number']";
	private final String gIsubmittalNumberLabel = "//label[@title='Submittal Number']";
	private final String submittalMenu = "//div[@class='flex items-center space-x-2']/div[contains(text(),'Submittals')]";
	private final String gIspecSection = "//div[contains(text(),'Spec Section')]/following::div[1]//span[@class='ant-select-selection-item']";
	private final String workflowHistoryLabel = "//div[@class='ant-card-head-title'][contains(text(),'Workflow History')]";
	private final String attachmentsTab = "//div[@class='ant-segmented-item-label'][contains(text(),'Attachments')]";
	private final String submittalDetailsTab = "//div[@class='ant-segmented-item-label'][contains(text(),'Details')]";
	private final String submittalDetailsHeader = "//div[@class='text-xl font-semibold'][contains(text(),'Submittal Details') and @data-testid='submittal-header-title']";
	private final String attachmentAddButton = "//input[@type='file']";
	private final String attachmentDeleteButton = "//span[@aria-label='delete']";
	private final String newVersionButton = "//span[contains(text(),'+ New version')]";
	
	private final String userName = "//div[@data-testid='feature-history-item-wrapper'][1]//div[@data-testid='feature-history-item-description']//span[@class='font-semibold'][1]";
	private final String userId = "//div[@data-testid='feature-history-item-wrapper'][1]//div[@data-testid='feature-history-item-description']//span[@class='text-neutral-600 text-xs']";
	private final String attachmentTitle = "//div[@data-testid='feature-history-item-wrapper'][1]//div[@data-testid='feature-history-item-description']//span[@class='font-semibold'][2]";
	private final String submittalImportLogButton = "//div[@class='font-medium text-black text-opacity-90' and contains(text(),'Import Submittals')]";
	private final String submittalExportButton = "//button[@data-testid='export-button']/span[contains(text(),'Export')]";
	//private final String submittalExportCSV = "//li[@data-testid='export-csv-button']/span[contains(text(),'Export CSV')]";
	private final String submittalImport = "//button[@class='ant-btn ant-btn-primary']/span[contains(text(),'Import CSV')]";
	private final String submittalImportedText = "//thead[@class='ant-table-thead']//th[contains(text(),'Import status')]";
	private final String submittalDelete = "//button[@class='ant-btn ant-btn-default bottomBarBtn'][@title='Delete']/span[contains(text(),'Delete')]";
	private final String modalTitle = "//span[@class='ant-modal-confirm-title'][contains(text(),'delete the selected submittal(s)?')]";
	private final String yesModalButton = "//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Yes')]";
	private final String submittalDeleteSuccessfully = "//span[contains(text(),'Deleted successfully')]";

	private final String specSectionDropdown = "//label[@title='Spec Section']/following::div[contains(@class,'ant-select')][1]";
	private final String specSectionSelectedValue = "//div[@data-testid='select-spec-section']//following-sibling::span[@class='ant-select-selection-item']";
	private final String specSectionOptions = "//div[contains(@class,'ant-select-item-option')]//div[@class='ant-select-item-option-content']";
	private final String typeDropdown = "//label[.='Type']/ancestor::div[@class='ant-form-item']//div[contains(@class,'ant-select-selector')]";
	private final String typeSelectedValue = "//label[.='Type']/ancestor::div[@class='ant-form-item']//span[@class='ant-select-selection-item']";
	private final String rcDropdown = "//label[.='Responsible Contractor']/ancestor::div[@class='ant-form-item']//div[contains(@class,'ant-select-selector')]";
	private final String rcSelectedValue = "//label[.='Responsible Contractor']/ancestor::div[@class='ant-form-item']//span[@class='ant-select-selection-item']";
	private final String submitterDropdown = "//label[.='Submitter']/ancestor::div[@class='ant-form-item']//div[contains(@class,'ant-select-selector')]";
	private final String submitterSelectedValue = "//label[.='Submitter']/ancestor::div[@class='ant-form-item']//span[@class='ant-select-selection-item']/div[1]";
	private final String submitterOptions = "//div[contains(@class,'ant-select-item-option')]//div[@class='ant-select-item-option-content']/div[1]";
	private final String gcDropdown = "//label[.='GC Reviewer']/ancestor::div[@class='ant-form-item']//div[contains(@class,'ant-select-selector')]";
	private final String gcSelectedValue = "//label[.='GC Reviewer']/ancestor::div[@class='ant-form-item']//span[@class='ant-select-selection-item']/div[1]";
	private final String designReviewerDropdown = "//label[.='Design Reviewer']/ancestor::div[@class='ant-form-item']//div[contains(@class,'ant-select-selector')]";
	private final String designReviewerSelectedValue = "//label[.='Design Reviewer']/ancestor::div[@class='ant-form-item']//span[@class='ant-select-selection-item']/div[1]";
	
	private final String submittalLinkingHeader = "//div[@data-testid='headertitleui-title-text']";
	private final String addAssociatedMaterial = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button";
	private final String searchMaterialID = "//input[@data-testid='materiallisting-search-material-name-id' or @placeholder='Search Material Name or ID']";
	private final String materialIDCheckbox = "//input[@data-testid='materiallisting-checkbox-item']";
	private final String materialUnlink = "//div[@data-testid='featurerowmaterialcard-actions']//child::div[@data-testid='featurerowmaterialcard-unlink-button']";
	private final String linkMaterialSave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String successLinkMessage = "//span[contains(text(),'Successfully Updated!')]";
	private final String linkedMaterial = "//div[@data-testid='linked_materials']";
	private final String unlinkAssociatedMaterial = "//div[@data-testid='featurerowmaterialcard-unlink-button' or contains(@class,'unlink-button')]";
	private final String linkedActivity = "//div[@data-testid='linked_tasks']";
	private final String linkSubmittalToActivityCheckbox = "//input[@data-testid='activitytrackingchechbox-checkbox' and @type='checkbox']";
	private final String addAssociatedActivity = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button";
	private final String searchActivityID = "//input[@data-testid='activitylisting-search-activity-name-id' or @placeholder='Search Activity Name or ID']";
	private final String activityIDCheckbox = "//div[@col-id='start_date']//input[@data-testid='activitylisting-checkbox-date' and @type='checkbox']";
	private final String unlinkAssociatedActivity = "//div[contains(@class,'unlink-button grow-none')]//div";
	private final String linkActivitySave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button[@data-testid='linkedfeatureitems-button-save']";
	
	private final String manageLabel = "//div[@class='ant-card-head-title'][contains(text(),'Links')]//following::a[@data-testid='submittal-cards-manage-link']"; 
	private final String logItemsCount = "//div[@data-testid='log-items-count' and contains(text(),'1 of')]";
	private final String submittalImportLogHeader = "//div[@class='ant-modal-title' and contains(text(),'Import Submittal Log')]";
	
// ============================================= CONSTRUCTOR =========================================== //
	   
    public SubmittalsPage() {
    	super();
    }

	
//============================================= COMMON METHODS ====================================================================================// 
	
	private Map<String, String> validateColumn(String columnLocator) {
        return doRetrieveValues(submittalStatus,submittalCheckbox,submittalId,columnLocator,"Pending SC Assignment");
    }
	
	public void selectCheckboxes(String condition) {
	    doSelectCheckboxeswithConditions(submittalStatus,submittalCheckbox,submittalId, condition);
	}


//============================================= PAGE METHODS ======================================================================================// 
	
	public boolean checkSubmittalSearchBoxPresence() throws InterruptedException {
		return isElementVisible(submittalSearch);
	}
	
	public void clickPendingSubmittalCheckbox() {
		selectCheckboxes("Pending SC Assignment");
	}
	
	public void clickCompletedSubmittalsCheckbox() {
		selectCheckboxes("Closed & Distributed");
	}
		
	public boolean sBulkEditButtonPresence() {
		return isElementVisible(bulkEditButton);	
	}
	
	public boolean sBulkEditDetailsButtonPresence() throws InterruptedException {
		isElementVisible(bulkEditButton);
		doClick(bulkEditButton, "Click Edit button");
		return isElementVisible(bulkEditDetailsButton);	
	}
	
	public boolean sBulkEditDurationsButtonPresence() throws InterruptedException {
		isElementVisible(bulkEditButton);
		doClick(bulkEditButton, "Click Edit button");	
		return isElementVisible(bulkEditDurationButton);	
	}
	
	public String clickSBulkEditDetails() throws InterruptedException {
		isElementVisible(bulkEditButton);
		doClick(bulkEditButton, "Edit button is clicked");
		isElementVisible(bulkEditDetailsButton);
		doClick(bulkEditDetailsButton, "Bulk Edit Details button is clicked");
		isElementVisible(bulkEditDetailsTitle);
		return getText(bulkEditDetailsTitle);
	}
	
	public String clickSBulkEditDurations() throws InterruptedException {
		isElementVisible(bulkEditButton);
		doClick(bulkEditButton, "Edit button is clicked");
		isElementVisible(bulkEditDurationButton);
		doClick(bulkEditDurationButton, "Bulk Edit Duration button is clicked");
		isElementVisible(bulkEditDetailsTitle);
		return getText(bulkEditDetailsTitle);
	}
	
	public void clickSBulkEditLinks() throws InterruptedException {
		isElementVisible(bulkEditButton);
		doClick(bulkEditButton, "Edit button is clicked");
		isElementVisible(bulkEditLinks);
		doClick(bulkEditLinks, "Bulk Edit Links is clicked");
		isElementVisible(submittalLinkingHeader);
	}
	
	public Map<String, String> validateSpecifications() {
        return validateColumn(submittalSpecification);
    }

    public Map<String, String> validateSubmittalType() {
        return validateColumn(submittalType);
    }

    public Map<String, String> validateSubmittalRC() {
        return validateColumn(submittalResponsibleContractor);
    }

    public Map<String, String> validateSubmitter() {
        return validateColumn(submittalSubmitter);
    }

    public Map<String, String> validateSubmittalGC() {
    	WaitUtils.waitForPageLoad(page);
        return validateColumn(submittalGC);
    }

    public Map<String, String> validateSubmittalDesignReviewer() {
        return validateColumn(submittalDesignReviewer);
    }

    public Map<String, String> validateSubmittalPrepDuration() {
        return validateColumn(submittalPrep);
    }

    public Map<String, String> validateSubmittalGCDuration() {
        return validateColumn(submittalGCDuration);
    }

    public Map<String, String> validateSubmittalFloatDuration() {
        return validateColumn(submittalPlannedFloatDuration);
    }
    
    public String bulkEditSpecSection() {
    	WaitUtils.waitForElementVisible(page, specSectionSelectedValue);
        String selectedSpecification = selectFirstDifferentOption(specSectionDropdown, specSectionSelectedValue, specSectionOptions);
        WaitUtils.waitForElementVisible(page, applyButton);
        doClick(applyButton, "Apply button is clicked");
	    return selectedSpecification;
    }

    public String bulkEditSubmittalType() {
    	WaitUtils.waitForElementVisible(page, typeSelectedValue);
        String selectedType = selectFirstDifferentOption(typeDropdown, typeSelectedValue, specSectionOptions);
        WaitUtils.waitForElementVisible(page, applyButton);
        doClick(applyButton, "Apply button is clicked");
	    return selectedType;
    }
	
	public String bulkEditSubmittalResponsibleContractor() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, rcSelectedValue);
	    String selectedRC = selectFirstDifferentOption(rcDropdown, rcSelectedValue,specSectionOptions);

	    doClick(submitterDropdown, "Apply button is clicked");
	    Locator submitter = page.locator(submitterOptions);
	    submitter.first().click();
	    WaitUtils.waitForElementVisible(page, applyButton);
	    doClick(applyButton, "Apply button is clicked");
	    page.waitForLoadState(LoadState.NETWORKIDLE);
	    return selectedRC;
	}

	public String bulkEditSubmittalSubmitter() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, submitterSelectedValue);
		String selectedSubmitter = selectFirstDifferentOption(submitterDropdown, submitterSelectedValue, submitterOptions);
		WaitUtils.waitForElementVisible(page, applyButton);
		doClick(applyButton, "Apply button is clicked");
	    return selectedSubmitter;
	}
	
	public String bulkEditSubmittalGC() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, gcSelectedValue);
		String selectedGC = selectFirstDifferentOption(gcDropdown, gcSelectedValue, submitterOptions);
		WaitUtils.waitForElementVisible(page, applyButton);
		doClick(applyButton, "Apply button is clicked");
	    return selectedGC;
	}
	
	public String bulkEditSubmittalDesignReviewer() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, designReviewerSelectedValue);
		String selectedDR = selectFirstDifferentOption(designReviewerDropdown, designReviewerSelectedValue, submitterOptions);
		WaitUtils.waitForElementVisible(page, applyButton);
		doClick(applyButton, "Apply button is clicked");
	    return selectedDR;
	}

	public String bulkEditSubmittalPrepDuration() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, durationEditButton);
		doClick(durationEditButton, "Bulk Edit Duration is clicked");
		WaitUtils.waitForElementVisible(page, submittalPrepEdit);
		doClick(submittalPrepEdit, "Edit button is clicked");
		String value = setRandomValue1To20Different(submittalPrepBox);
		doClick(submittalPrepCheck, "Check button is clicked");
		doClick(durationSaveButton, "Save Button is clicked");
		doClick(durationXbutton, "X Button is clicked");
		return value;
	}
	
	public String bulkEditSubmittalGCDuration() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, durationEditButton);
		doClick(durationEditButton, "Bulk Edit Duration is clicked");
		doClick(submittalGCReviewEdit, "Edit button is clicked");
		String value = setRandomValue1To20Different(submittalGCReviewBox);
		doClick(submittalGCReviewCheck, "Check button is clicked");
		doClick(durationSaveButton, "Save Button is clicked");
		doClick(durationXbutton, "X Button is clicked");
		return value;
	}
	
	public String bulkEditSubmittalFloatDuration() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, durationEditButton);
		doClick(durationEditButton, "Bulk Edit Duration Button is clicked");
		scrollIntoView(submittalPlannedFloatEdit);
		doClick(submittalPlannedFloatEdit, "Edit Button is clicked");
		String value = setRandomValue1To20Different(submittalPlannedFloatBox);
		doClick(submittalPlannedFloatCheck, "Check Button is clicked");
		doClick(durationSaveButton, "Save Button is clicked");
		doClick(durationXbutton, "X Button is clicked");
		return value;
	}
		
	/*public void selectSubmittalGridColumn(String columnName) {
		page.waitForTimeout(500);
	    doClick(columnsSideButton, "Column section is clicked");
	    
	    Locator searchBox = page.locator(searchColumnCheckboxes);
	    searchBox.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(30000));

	    doInputWithClear(searchColumnCheckboxes, columnName, "Column name searched");

	    // ✅ Wait AFTER search
	    Locator firstCheckbox = page.locator(columnCheckboxes).first();

	    firstCheckbox.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(30000));
	    if (!firstCheckbox.isChecked()) {
	        firstCheckbox.click();
	    }
	    doClick(columnsSideButton, "Column section is clicked");
	}*/
	
	public void selectSubmittalGridColumn(String columnName) throws InterruptedException {
	    page.waitForSelector(columnsSideButton, new Page.WaitForSelectorOptions().setTimeout(30000).setState(WaitForSelectorState.VISIBLE));
	    doClick(columnsSideButton, "Column section is clicked");

	    page.locator(searchColumnCheckboxes).waitFor(new Locator.WaitForOptions().setTimeout(30000).setState(WaitForSelectorState.VISIBLE));
	    doInputWithClear(searchColumnCheckboxes, columnName, "Column name searched");
	    page.waitForTimeout(500);
	    Locator allCheckboxes = page.locator(columnCheckboxes);
	    allCheckboxes.first().waitFor(new Locator.WaitForOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
	   
	    int total = allCheckboxes.count();
	    for (int i = 0; i < total; i++) {
	        Locator chk = allCheckboxes.nth(i);
	        if (chk.isVisible()) {
	            chk.waitFor(new Locator.WaitForOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
	            page.waitForCondition(() -> chk.isEnabled());
	            if (!chk.isChecked()) {
	                chk.click(new Locator.ClickOptions().setTimeout(10000));
	            }
	            break;
	        }
	    }
	    doClick(columnsSideButton, "Column section is clicked");
	    WaitUtils.waitForPageLoad(page);
	}
	
	public void filterForStatusClosed() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, statusColumnLabel);
		hoverElement(statusColumnLabel, "Hover on column header");
		isElementVisible(statusFilterIcon);
		doClick(statusFilterIcon, "Status filter is clicked");
		WaitUtils.waitForElementVisible(page, statusFilterClosedDistributed);
		doClick(statusFilterAll, "All Status is clicked");
		doClick(statusFilterClosedDistributed, "Closed Status is clicked");	
		doClick(statusFilterImg, "Status filter is clicked");
		//page.waitForTimeout(1000);
	}
	
	public void filterForStatusOpen() throws InterruptedException {
		isElementVisible(statusColumnLabel);
		hoverElement(statusColumnLabel, "Hover on column header");
		isElementVisible(statusFilterIcon);
		doClick(statusFilterIcon, "Status filter icon is clicked");
		isElementVisible(statusFilterClosedDistributed);
		doClick(statusFilterClosedDistributed, "Status filter closed is clicked");
		isElementVisible(statusFilterImg);
		doClick(statusFilterImg, "Status filter image is clicked");
	}
	
	public void filterForStateOpen() throws InterruptedException {
		page.waitForTimeout(500);
		hoverElement(stateColumnLabel, "Hover on column header");
		isElementVisible(stateFilterIcon);
		doClick(stateFilterIcon, "State filter icon is clicked");
		isElementVisible(statusFilterAll);
		doClick(statusFilterAll, "State filter All is clicked");
		isElementVisible(stateFilterOpen);
		doClick(stateFilterOpen, "State filter Open is clicked");
		isElementVisible(statusFilterImg);
		doClick(statusFilterImg, "State filter image is clicked");
	}
	
	public List<String> filteredStatusElementsList() {
	    return getTextList(submittalStatus);
	}
	
	public List<String> filteredStateElementsList() {
	    return getTextList(submittalState);
	}

	public void clearFilter() throws InterruptedException {
		isElementVisible(filterButton);
		doClick(filterButton, "Filter button is clicked");
		isElementVisible(filterClearButton);
		doClick(filterClearButton, "Filter is cleared");
		page.waitForTimeout(1000);
	}
	
	public String completedSubmittalsText() {
		return getText(completeSubmittalText);		
	}
	
	public String completedSubmittalsDurationText() {
		return getText(completeSubmittalDurationText);		
	}
	
	public String viewCreate() throws InterruptedException {
		isElementVisible(viewButton);
		doClick(viewButton, "View button is clicked");
		isElementVisible(saveView);
		doClick(saveView, "Save view button is clicked");
		isElementVisible(viewName);
		doInputWithClear(viewName,"myView","View name is entered");
		doClick(saveView, "View name is saved");
		isElementVisible(viewSuccessMessage);	
		return getText(viewSuccessMessage);
	}
	
	public void viewSelect() throws InterruptedException {
		isElementVisible(viewButton);
		doClick(viewButton, "View button is clicked");
		isElementVisible(viewSelect);
		doClick(viewSelect, "View is clicked");
	}
	
	public String viewDelete() throws InterruptedException {
		isElementVisible(viewOptions);
		doClick(viewOptions, "View delete button is clicked");
		isElementVisible(viewDelete);
		doClick(viewDelete, "View delete button is clicked");
		isElementVisible(viewDeleteOk);
		doClick(viewDeleteOk, "View delete Ok button is clicked");
		isElementVisible(viewRemoveMessage);
		return getText(viewRemoveMessage);
	}
	
	public void clickSubmittalTitleColumn() throws InterruptedException {
		isElementVisible(submittalTitleHeader);
		doClick(submittalTitleHeader, "Submittal title header is clicked");
	}
	
	public List<Integer> columnIDSort() {	
		List<Integer> ID= validateSort(submittalIdHeader, submittalId, Integer::parseInt);
		return ID;
	}
	
	public List<String> columnStatusSort() {	
		List<String> status = validateSort(statusColumnLabel, submittalStatus, String::toString);
		return status;
	}
	
	public List<LocalDate> nextDeadlineSort() {	
		List<LocalDate> date = validateSort(statusColumnLabel, nextDeadlineDates, d -> LocalDate.parse(d, DateTimeFormatter.ofPattern("MM-dd-yyyy")));
		return date;
	}
	
	public String newSubmittalCreation(String spec) throws InterruptedException {
		hoverElement(addSubmittalButton, "New Submittal button is clicked");
		page.waitForSelector(individualSubmittalCreation, new Page.WaitForSelectorOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
		moveToAndClick(individualSubmittalCreation,"Spec section is clicked");
		page.waitForSelector(newSubmittalTitle, new Page.WaitForSelectorOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
		doInputWithClear(newSubmittalTitle,submittalTitle,"Name is entered");
		doClick(bulkEditSpecification,"Spec section is clicked");	
		selectDropdownOption(newSpecificationsList,spec, "Spec section dropdown value is selected");
		doInputWithClear(newSubmittalDescription,"Test new submittal", "New submittal description is entered");
		scrollIntoView(createSubmittalButton);
		isElementVisible(createSubmittalButton);
		doClick(createSubmittalButton,"Create submittal button is clicked");
		WaitUtils.waitForElementVisible(page, notificationMessage);
		return submittalTitle;		
	}
	
	public String searchSubmittal(String submittal) throws InterruptedException {
		WaitUtils.waitForElementVisible(page, submittalSearch);
		doInputWithClear(submittalSearch,submittal,"Text to search is entered");
		waitForElementVisible(logItemsCount, 10000);
		return getText(submittalTitleColumn);
	}

	// --- Search-text retention (CIQ-11728 / CIQ-TC-5871) ---
	// The Submittal log search box carries placeholder 'Search Submittals'.

	/** Type the given text into the Submittal log search field. */
	public SubmittalsPage searchSubmittalLog(String text) {
		typeSearch(submittalSearch, text);
		return this;
	}

	/** Clear the Submittal log search field. */
	public SubmittalsPage clearSearchText() {
		clearSearch(submittalSearch);
		return this;
	}

	/** Current value of the search input (single read; used to assert cleared). */
	public String getSearchText() {
		return getInputValue(submittalSearch);
	}

	/** Retained value of the Submittal log search field (polls for async restore). */
	public String getRetainedSearchText() {
		return readRetainedInputValue(submittalSearch);
	}
	
	public String inlineEditSubmittalTitle(String Title) throws InterruptedException {
		waitForElementVisible(submittalTitleHeader,10000);
		hoverElement(submittalTitleColumn, "Mouse hover on Title column");
		waitForElementVisible(editSubmittalTitle,10000);
		doClick(editSubmittalTitle, "Inline edit of Submittal name is clicked");
		doInputWithClear(inlineEditSubmittalTitle, Title,"Submittal Title is entered");
		page.waitForTimeout(500);
		pressEnterKey(inlineEditSubmittalTitle);		
		waitForElementVisible(updateMessage, 40000);
		return getText(updateMessage);
	}
	
	public String inlineEditSubmittalFloat(String floatValue) throws InterruptedException {
		waitForElementVisible(submittalPlannedFloatDuration,10000);
		hoverElement(submittalPlannedFloatDuration, "Mouse hover");
		waitForElementVisible(editSubmittalFloat,10000);
		doClick(editSubmittalFloat, "Inline edit of Submittal Float is clicked");
		doInputWithClear(inlineEditSubmittalFloat, floatValue, "Submittal Float is entered");
		page.waitForTimeout(500);
		pressEnterKey(inlineEditSubmittalFloat);
		waitForElementVisible(updateMessage, 40000);
		return getText(updateMessage);	
	}
	
	public String submittalNumber(String number) throws InterruptedException {
		waitForElementVisible(submittalTitleColumn,10000);
		doClick(submittalTitleColumn, "Submittal title is clicked");
		waitForElementVisible(gIsubmittalNumber,10000);
		//doClear(gIsubmittalNumber, "Submittal number is cleared");
		doInputWithClear(gIsubmittalNumber, number, "Submittal number is entered");
		doClick(gIsubmittalNumberLabel, "Submittal title is clicked");
		waitForElementVisible(updateMessage, 40000);
		String successMessage = getText(updateMessage);
		return successMessage;		
	}
	
	public void clickSubmittalMenu() throws InterruptedException {
		doClick(submittalMenu, "Submittal menu is clicked");
	}
	
	public String submittalSpecSection() throws InterruptedException {
		doClick(submittalTitleColumn, "Submittal title is clicked");
		scrollIntoView(gIsubmittalNumberLabel);
		selectFirstDifferentOption(gIspecSection, specSectionSelectedValue, specSectionOptions);
		waitForElementVisible(updateMessage, 30000);
		String successMessage = getText(updateMessage);
		return successMessage;
	}
	
	public String submittalHistory() throws InterruptedException, AWTException, IOException {
		isElementVisible(submittalTitleColumn);
		doClick(submittalTitleColumn, "Submittal title is clicked");
		isElementVisible(attachmentsTab);
		doClick(attachmentsTab, "Attachments tab is clicked");
		uploadFileDirect(attachmentAddButton, FrameworkConstants.getAttachmentPath());
		isElementVisible(newVersionButton);
		doClick(submittalDetailsTab, "Submittal details tab is clicked");
		scrollIntoView(workflowHistoryLabel);
		isElementVisible(userName);
		String name = getText(userName);
		String emailId = getText(userId);
		String docName = getText(attachmentTitle);
		String history = name + " ("+ emailId + ") " + "has added" + " " + docName;
		doClick(attachmentsTab, "Attachments tab is clicked");
		doClick(attachmentDeleteButton, "Attachments is Deleted");
		waitForElementVisible(updateMessage, 40000);
		return history;		
	}
	
	public String importSubmittal() throws InterruptedException, AWTException, IOException {
		isElementVisible(addSubmittalButton);
		hoverElement(addSubmittalButton, "New Submittal button is clicked");
		isElementVisible(submittalImportLogButton);
		moveToAndClick(submittalImportLogButton,"Spec section is clicked");
		isElementVisible(submittalImportLogHeader);
		uploadFileDirect(attachmentAddButton, FrameworkConstants.getSubmittalImportCSVPath());
		isElementVisible(submittalImport);
		doClick(submittalImport, "Submittal import log is uploaded");
		isElementVisible(submittalImportedText);
		doClick(durationXbutton, "Submittal import modal is closed");
		return getText(submittalTitleColumn);			
	}
		
	public String readSubmittalImportCSV() {
		String submittalName = CSVUtils.readDataFromCSV(FrameworkConstants.getSubmittalImportCSVPath(), "Submittal Title");
		return submittalName;
	}
	
	public void deleteSubmittal(String submittalName) throws InterruptedException {
		isElementVisible(allSubmittalCheckbox);
		doClick(allSubmittalCheckbox, "Submittal checkbox is clicked");
		isElementVisible(submittalDelete);
		doClick(submittalDelete, "Submittal Delete button is clicked");
		isElementVisible(modalTitle);
		doClick(yesModalButton, "Submittal Delete button is clicked");
		isElementVisible(submittalDeleteSuccessfully);		
	}
	
	public List<String> exportSubmittal1() {
	    isElementVisible(submittalSearch);
	    List<String> textList = getTextList(submittalTitleColumn);
	    doClick(allSubmittalCheckbox, "Submittal checkbox is clicked");
	    //hoverElement(submittalExportButton,"Hover on Submittal Export button");
	    WaitUtils.waitForPageLoad(page);
	    // Wait for the download event
	    Download download = page.waitForDownload(() -> {doClick(submittalExportButton, "Submittal Export CSV button is clicked");});

	    // Save the file to the download folder
	    String downloadedFilePath = FrameworkConstants.DOWNLOAD_FOLDER_PATH + download.suggestedFilename();
	    download.saveAs(Paths.get(downloadedFilePath));
	    return textList;
	}
	
	public List<String> exportSubmittal() {
		page.waitForTimeout(500);
	    List<String> textList = getTextList(submittalTitleColumn);
	    isElementVisible(allSubmittalCheckbox);
	    doClick(allSubmittalCheckbox, "Submittal checkbox is clicked");
	    // ensure UI stabilizes after selection
	    isElementVisible(submittalExportButton);
	    // download handling
	    Download download = page.waitForDownload(() -> {doClick(submittalExportButton, "Submittal Export CSV button is clicked");});

	    String downloadedFilePath =FrameworkConstants.DOWNLOAD_FOLDER_PATH + download.suggestedFilename();
	    download.saveAs(Paths.get(downloadedFilePath));
	    return textList;
	}
	
	public void waitForCSVDownload() throws InterruptedException {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    int retry = 50; // ~50 seconds wait
	    while (retry-- > 0) {
	        File[] files = folder.listFiles((d, name) -> name.endsWith(".csv"));
	        if (files != null && files.length > 0) {
	            //Thread.sleep(1000); // buffer to ensure write completed
	            page.waitForTimeout(1000);
	            return;
	        }
	        page.waitForTimeout(1000);
	    }
	    throw new InvalidExcelPathException("CSV file not found in download folder after waiting!");
	}

	public List<String> readSubmittalExportCSV1() {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    //Filter to find the CSV file
	    File[] files = folder.listFiles((dir, name) -> name.contains("Submittal_Log_UIAutomation_Project01"));
	    if (files == null || files.length == 0) {
	        throw new InvalidExcelPathException("No CSV file found in download folder!");
	    }
	    File csvFile = files[0]; // first CSV found
	    List<String> submittalNames = CSVUtils.csvColumnReader(1, csvFile.getAbsolutePath(), ",");
	    return submittalNames.stream().map(s -> s.replace("\"", "")).sorted().collect(Collectors.toList());
	}
	
	public List<String> readSubmittalExportCSV() {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    File[] files = folder.listFiles((dir, name) -> name.contains("Submittal_Log_UIAutomation_Project01") && name.endsWith(".csv"));

	    if (files == null || files.length == 0) {
	        throw new RuntimeException("No CSV file found in download folder!");
	    }
	    // pick latest file (IMPORTANT for suite runs)
	    File csvFile = Arrays.stream(files).max(Comparator.comparingLong(File::lastModified)).orElseThrow(() -> new RuntimeException("CSV file not found"));
	    List<String> submittalNames = CSVUtils.csvColumnReader(1, csvFile.getAbsolutePath(), ",");
	    return submittalNames.stream().map(s -> s.replace("\"", "").trim()).sorted().collect(Collectors.toList());
	}
	
	public void cleanDownloadFolder() {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    if (folder.exists()) {
	        for (File file : folder.listFiles()) {
	            file.delete();
	        }
	    }
	}

	public Map<String, String> validateLinkedMaterial() {
	        return validateColumn(linkedMaterial);
	 }
	 
	public String bulkEditSubmittalLinkWithMaterial(String material) throws InterruptedException {
		isElementVisible(submittalLinkingHeader);
		doClick(addAssociatedMaterial, "Add associated Material is clicked");
		isElementVisible(searchMaterialID);
		doInputWithClear(searchMaterialID, material, "Material ID is searched");
		Locator checkbox = page().locator(materialIDCheckbox).first();
		checkbox.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(30000));
		checkbox.click();
		isElementVisible(materialUnlink);
		doClick(linkMaterialSave, "Link Material Save button is clicked");
		WaitUtils.waitForPageLoad(page);
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(500);
		doClick(submittalMenu, "Submittal menu is clicked");
		WaitUtils.waitForNetworkIdle(page);
		return material;
	}
	
	public void bulkEditSubmittalUnlinkMaterial() throws InterruptedException {
		isElementVisible(submittalLinkingHeader);
		doClick(addAssociatedMaterial, "Edit associated Material is clicked");
		isElementVisible(unlinkAssociatedMaterial);
		doClick(unlinkAssociatedMaterial, "Unlink associated Material is clicked");
		isElementVisible(linkMaterialSave);
		doClick(linkMaterialSave, "Link Material Save button is clicked");
		WaitUtils.waitForPageLoad(page);
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(500);
		doClick(submittalMenu, "Submittal menu is clicked");
		WaitUtils.waitForNetworkIdle(page);
	}
	
	public Map<String, String> validateLinkedActivities() {
        return validateColumn(linkedActivity);
	}
 
	public String bulkEditSubmittalLinkWithActivity(String activity) throws InterruptedException {
		isElementVisible(submittalLinkingHeader);
		isElementVisible(linkSubmittalToActivityCheckbox);
		doClick(linkSubmittalToActivityCheckbox, "Associated Activity checkbox is clicked");
		isElementVisible(addAssociatedActivity);
		doClick(addAssociatedActivity, "Add associated Activity button is clicked");
		WaitUtils.waitForNetworkIdle(page);
		isElementVisible(searchActivityID);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		doClick(activityIDCheckbox, "Activity ID is clicked");
		isElementVisible(unlinkAssociatedActivity);
		doClick(linkActivitySave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,40000);
		page.waitForTimeout(500);
		doClick(submittalMenu, "Submittal menu is clicked");
		WaitUtils.waitForNetworkIdle(page);
		return activity;
	}
	
	public void bulkEditSubmittalUnlinkActivities() throws InterruptedException {
		isElementVisible(submittalLinkingHeader);
		doClick(addAssociatedActivity, "Edit associated Activity is clicked");
		doClick(unlinkAssociatedActivity, "Unlink associated Activity is clicked");
		isElementVisible(linkActivitySave);
		doClick(linkActivitySave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(500);
		doClick(submittalMenu, "Submittal menu is clicked");
		WaitUtils.waitForNetworkIdle(page);
	}
	
	public void clickManage() {
		isElementVisible(submittalDetailsHeader);
		scrollIntoView(manageLabel);
		doClick(manageLabel, "Manage link is clicked");
		switchToWindow(1);
		isElementVisible(submittalLinkingHeader);
	}

	// Planning-Due Submittals log assertion (mirror of MaterialsPage.areAllListedMaterialsWithoutDeadline
	// used by CIQ-TC-3370). Verifies every row's "Planned Date Of Next Milestone" cell is empty;
	// the dashboard's "View in log" routes here with a "Planning due" filter chip already applied.
	private final String plannedNextMilestoneDateCells =
		"//*[starts-with(@data-testid,'ag-cell:row-id=') and contains(@data-testid,'colId=planned_next_milestone_date')]";

	public boolean areAllListedSubmittalsWithoutDeadline() {
		java.util.List<String> deadlines = getTextList(plannedNextMilestoneDateCells);
		boolean allEmpty = deadlines.stream().allMatch(s -> s == null || s.trim().isEmpty());
		ExtentLogger.pass("All listed Submittals without Deadline: " + allEmpty
			+ " (sampled " + deadlines.size() + " rows)", true);
		return allEmpty;
	}

}
