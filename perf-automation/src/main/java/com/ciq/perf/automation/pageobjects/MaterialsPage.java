package com.ciq.perf.automation.pageobjects;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ciq.perf.automation.constants.FrameworkConstants;
import com.ciq.perf.automation.exceptions.InvalidExcelPathException;
import com.ciq.perf.automation.utils.CSVUtils;
import com.ciq.perf.automation.utils.WaitUtils;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

public final class MaterialsPage extends BasePage   {
	
//============================================= PAGE LOCATORS ===========================================// 
	
	public String materialTitle = randomValues();
	private final String materialSearch = "//input[@placeholder='Search Materials']";
	private final String newMaterialButton = "//button[@data-testid='material-header-add-materials' and @title='Add Material']";
	private final String individualMaterial = "//div[@class='font-medium text-black text-opacity-90' and contains(text(),'Manually create a Material')]";
	private final String mBulkEditButton = "//button[@title='Actions']";
	private final String mBulkEditDetailsButton = "//div[@title='Bulk Edit']//following::span[contains(text(),'Details')]";
	private final String mBulkEditDurationButton = "//div[@title='Bulk Edit']//following::span[contains(text(),'Durations')]";
	private final String mBulkEditLinksButton = "//div[@title='Bulk Edit']//following::span[contains(text(),'Links')]";
	private final String mBulkEditDetailsTitle = "//div[@class='ant-modal-title']";
	private final String materialStatus = "//div[@col-id='status']//child::span[@class='ag-cell-value']";
	private final String materialCheckbox = "//div[@class='ag-labeled ag-label-align-right ag-checkbox ag-input-field']";
	private final String allMaterialCheckbox = "//span[@class='ag-header-cell-text'][contains(text(),'ID')]//preceding::div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']";
	private final String nextDeadlineDates = "//div[@col-id='next_planned_deadline']//div[contains(@class,'truncated-text-container truncate max-w-full w-full')]";
	private final String editMaterialName = "//span[@class='anticon anticon-edit cell-edit-icon px-2']";
	private final String updateMessage = "//div[@class='ant-message-custom-content ant-message-success']//span[2]";
	private final String bulkRequestLeadTimesButton = "//span[@class='ant-dropdown-menu-title-content' and text()='Request Lead Times']";
	
	private final String inlineEditMaterialName = "//div[@class='ag-cell-edit-wrapper']//input[contains(@class,'ag-text-field-input')]";
	private final String materialFloatColumn = "//div[@col-id='planned_float']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String editMaterialFloat = "//div[@col-id='planned_float']//span[@class='anticon anticon-edit cell-edit-icon']";
	private final String inlineEditMaterialFloat = "//div[@col-id='planned_float']//div[contains(@class,'ag-number-field-input-wrapper')]//input[contains(@type,'number')]";
	private final String materialEarlyStartIcon = "//div[contains(@class,'min-w-0 pl-1 items-center flex')]";
	private final String earlyStartReason = "//textarea[@placeholder='Please enter reason to start early.']";
	private final String earlyCalendar = "//div[@class='ant-modal-body']//div[3]//child::div//child::div[@class='form-item-required']//following::div[2]//button//span[@class='anticon anticon-calendar']";
	private final String selectDate = "//td[contains(@class,'ant-picker-cell') and contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell-disabled'))]";
	private final String confirmButton = "//button[@class='ant-btn ant-btn-primary w-24']";
	private final String clearButton = "//span[contains(text(),'Clear All')]";
	private final String actualCalendar = "//div[contains(@class,'min-w-0 pl-1 items-center flex')]";
	
	private final String newMaterialTitle = "//input[@id='title']";
	private final String newMaterialDiscription = "//textarea[@placeholder='Enter material description']";
	private final String createMaterialButton = "//span[contains(text(),'Create Material')]";
	private final String materialTitleColumn = "//a[@class='gridIdLink grow truncate text-left']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String successNotification = "//span[@class='notification-title']";
	
	private final String searchColumnsButton = "//span[@class='ag-side-button-label' and contains(text(),'Columns')]";	
	private final String searchColumnCheckboxes = "//div[@data-ref='eFilterTextField']//input[@placeholder='Search...']";	
	private final String columnCheckboxes = "//div[@class='ag-virtual-list-item ag-column-select-virtual-list-item']//div[contains(@class,'ag-checkbox-input-wrapper')]//input[contains(@data-testid,'ag-column-select-list-item-checkbox')]";
	private final String materialId = "//a[@class='gridIdLink']";
	private final String applyButton = "//span[contains(text(),'Apply')]";
	private final String materialSpecification = "//div[@col-id='custom_spec_section']//div[contains(@class,'truncated-text-container truncate max-w-full w-full ') or @data-testid='custom_spec_section']";
	private final String materialQuantity = "//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='quantity_unit']";
	private final String bulkEditQuantity = "//input[@placeholder='Enter Quantity' and @data-testid='quantity-input']";
	private final String bulkEditQuantityUnit = "//label[@title='Quantity Unit']//following::div[3]";
	private final String quantityUnitList = "//span[@class='ant-select-tree-title']";
	private final String materialRC = "//div[@col-id='trade_partner']//following::div[@data-testid='trade_partner' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String materialAssignee = "//div[@col-id='assignee']//div[@data-testid='assignee' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String materialGC = "//div[@col-id='gc_representative']//div[@data-testid='gc_representative' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String materialtemplate = "//div[@col-id='date_block_template_name']//div[@data-testid='date_block_template_name' and @class='truncated-text-container truncate max-w-full w-full ']";
	private final String materialOrderDuration = "//div[@col-id='name_offset_1']//div[@class='truncated-text-container truncate max-w-full w-full ' and @data-testid='name_offset_1' and contains(text(),'Order Duration')]";
	private final String materialFloatDuration = "//div[@col-id='planned_float']//child::div//span[@class='ag-cell-value']";
	private final String manufacturerLabel = "//label[@title='Manufacturer']";

	private final String durationEditButton = "//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']";
	private final String durationXbutton = "//span[@class='anticon anticon-close ant-modal-close-icon']";
	private final String materialOrderEdit = "//span[@aria-label='Order Duration']//following-sibling::div//span[@aria-label='edit']";
	private final String materialOrderBox="//span[@aria-label='Order Duration']//following::input[@id='name'][1]";
	private final String materialOrderCheck = "//span[@aria-label='Order Duration']//following::span[@aria-label='check'][1]";
	private final String materialFloatEdit = "//span[@aria-label='Material Planned Float']//following-sibling::div//span[@aria-label='edit']";
	private final String materialFloatBox="//span[@aria-label='Material Planned Float']//following::input[@id='name'][1]";
	private final String materialFloatCheck = "//span[@aria-label='Material Planned Float']//following::span[@aria-label='check'][1]";
	private final String completeMaterialDurationText = "//div[contains(text(),'Durations for completed milestones will not be updated.')]";
	
	private final String statusColumnLabel = "//span[@class='ag-header-cell-text'][contains(text(),'Status')]";
	private final String statusFilterIcon = "//div[@col-id='status']//span[@class='ag-icon ag-icon-menu']";
	private final String statusFilterAll = "//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Select')]";
	private final String statusFilterMaterialDelievered = "//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Material Delivered')]";
	private final String statusFilterImg = "//span[@aria-label='filter']//span";
	private final String filterButton = "//button[contains(@class,'custom-filter-bar')]/span[contains(text(),'Filter')]";
	private final String filterClearButton = "//button[@class='ant-btn ant-btn-default text-ciq-red-800 border-ciq-red-800' and @data-testid='index-button-clear-all']//span[contains(text(),'Clear')]";
	private final String materialTitleHeader = "//span[@class='ag-header-cell-text'][contains(text(),'Material Title')]";
	private final String materialIdHeader = "//span[@class='ag-header-cell-text'][contains(text(),'ID')]";
	
	private final String viewButton = "//span[contains(text(),'Views')]";
	private final String viewSelect = "//div[contains(@class,'w-full flex items-center')][1]//div[contains(@class,'truncated-text-container truncate max-w-full w-full text-sm')]";
	private final String saveView = "//button[contains(@data-testid,'index-button' )and @class='ant-btn ant-btn-primary']/span[contains(text(),'Save')]";
	private final String viewName = "//input[@placeholder='Enter name' and @data-testid='index-view-name-input']";
	private final String viewSuccessMessage = "//span[contains(text(),'Successfully added')]";
	private final String viewOptions = "//div[contains(@class,'w-full flex items-center px-4 py-3 justify-between')][2]//span[@data-testid='button-view-actions' and contains(@class,'ant-dropdown-trigger cursor-pointer text')]";
	private final String viewDelete = "//span[@class='ant-dropdown-menu-title-content']//span[contains(text(),'Delete') and @data-testid='button-delete']";
	private final String viewDeleteOk = "//div[@class='ant-modal-confirm-btns']//span[contains(text(),'Delete')]";
	private final String viewRemoveMessage = "//span[contains(text(),'Successfully removed')]";
	
	private final String materialImportLogButton = "//div[@class='font-medium text-black text-opacity-90' and contains(text(),'Import Materials')]";
	private final String materialExportButton = "//button[@class='ant-btn ant-btn-default ant-dropdown-trigger ant-dropdown-open' or @data-testid='material-header-export']/span[contains(text(),'Export')]";
	//private final String materialExportCSV = "//li[@data-testid='material-header-export-csv']/span[contains(text(),'Export CSV')]";
	private final String importUpload = "//input[@type='file']";
	private final String materialImport = "//div[@class='flex justify-center']//button[@class='ant-btn ant-btn-primary']/span";
	private final String materialAddedText = "//div[@class='w-18 font-semibold'][contains(text(),'Materials Added')]";
	private final String materialDelete = "//button[@class='ant-btn ant-btn-default bottomBarBtn'][@title='Delete']";
	private final String modalTitle = "//span[@class='ant-modal-confirm-title'][contains(text(),'delete the selected material(s)?')]";
	private final String yesModalButton = "//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Yes')]";
	private final String materialDeleteSuccessfully = "//span[contains(text(),'Deleted successfully')]";	
	
	private final String gIspecSectionValue = "//div[@data-testid='select-spec-section' and contains(@class,'ant-select-single ant-select-allow-clear')]//following-sibling::span[@class='ant-select-selection-item']";
	private final String descriptionLabel = "//label[@title='Material Description']";
	private final String submittalsLink = "//div[@class='flex items-center ml-4'][contains(text(),'Submittals')]";
	private final String materialsLink = "//div[@class='flex items-center ml-4'][contains(text(),'Materials')]";
	private final String giPurchaseOrder = "//input[@placeholder='Enter Purchase Order' and @data-testid='material-general-info-purchase-order-input']";
	private final String logPurchaseOrder = "//div[@col-id='purchase_order']//div[@class='truncated-text-container truncate max-w-full w-full ']";
	private final String materialMenu = "//div[@class='flex items-center space-x-2 ']//div[contains(text(),'Materials')]";
	
	private final String specSectionDropdown = "//label[@title='Spec Section']/following::div[contains(@class,'ant-select') or data-testid='select-spec-section'][1]";
	private final String specSectionSelectedValue = "//div[@data-testid='spec-section-no-form-item']//following-sibling::span[@class='ant-select-selection-item']";
	private final String specSectionOptions = "//div[@class='ant-select-item-option-content']";
	private final String rcDropdown = "//label[@title='Responsible Contractor']/following::div[contains(@class,'ant-select')][1]";
	private final String rcSelectedValue = "//div[@data-testid='trade-partner-form-item']//following-sibling::span[@class='ant-select-selection-item']";
	private final String assigneeDropdown = "//label[@title='Assignee']/following::div[contains(@class,'ant-select')][1]";
	private final String assigneeSelectedValue = "//div[@data-testid='assignee-dropdown']//following-sibling::span[@class='ant-select-selection-item']/div[1]";
	private final String assigneeOptions = "//div[contains(@class,'ant-select-item-option')]//div[@class='ant-select-item-option-content']/div[1]";
	private final String gcDropdown = "//label[@title='GC Representative']/following::div[contains(@class,'ant-select')][1]";
	private final String gcSelectedValue = "//div[@data-testid='gc-representative-dropdown']//following-sibling::span[@class='ant-select-selection-item']/div[1]";
	private final String templateDropdown = "//label[@title='Material Template']/following::div[contains(@class,'ant-select')][1]";
	private final String templateSelectedValue = "//div[@data-testid='workflow-template-dropdown']//following-sibling::span[@class='ant-select-selection-item']";

	private final String materialLinkingHeader = "//div[@data-testid='headertitleui-title-text']";
	private final String addAssociatedSubmittal = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button";
	private final String searchSubmittalID = "//input[@data-testid='submittallisting-search-submittal-name-id' or @placeholder='Search Submittal Name or ID']";
	private final String submittalIDCheckbox = "//input[@data-testid='submittallisting-checkbox-item-checkbox' and @type='checkbox']";
	private final String submittalUnlink = "//div[@data-testid='linked-feature-items-content']//child::div[@data-testid='featurerowsubmittalcard-unlink-button']";
	private final String linkSubmittalSave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][2]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String successLinkMessage = "//span[contains(text(),'Successfully Updated!')]";
	private final String linkedSubmittal = "//div[@col-id='linked_submittals']//div[contains(@class,'flex items-stretch')]";
	private final String unlinkAssociatedMaterial = "//div[@data-testid='featurerowmaterialcard-unlink-button' or contains(@class,'unlink-button')]";
	private final String linkedActivity = "//div[@data-testid='linked_tasks']";
	private final String addAssociatedActivity = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button";
	private final String searchActivityID = "//input[@data-testid='activitylisting-search-activity-name-id' or @placeholder='Search Activity Name or ID']";
	private final String activityIDCheckbox = "//div[@col-id='end_date']//input[@data-testid='activitylisting-checkbox-date' and @type='checkbox']";
	private final String unlinkAssociatedActivity = "//div[contains(@class,'unlink-button grow-none')]//div";
	private final String linkActivitySave = "//div[contains(@class,'flex flex-col relative w-full transition-all duration')][1]//button[@data-testid='linkedfeatureitems-button-save']";
	private final String requestLeadTimeHeader = "//div[@class='ant-modal-header']//div[@class='font-semibold text-sm']";
	private final String materialLeadTimeList = "//div[contains(@data-testid,'material-list-item')]";
	private final String bulkSendRequestLeadTimeButton = "//button[@data-testid='send-requests-btn' and @class='ant-btn ant-btn-primary']";
	private final String sendRequestLeadActionButton = "//button[contains(@class,'ciq-icon-button') and @data-testid='index-button-person-check-request-duration']";
	private final String singleSendRequestLeadTimeButton = "//button[@data-testid='send-request-button' and @class='ant-btn ant-btn-primary']";
	
	private final String materialDeadlineDate = "//div[@col-id='manual_entry_date' and @role='gridcell']";
	private final String editMaterialDeadlineDate = "//div[@col-id='manual_entry_date']//span[@class='anticon anticon-edit cell-edit-icon']";
	private final String materialDetailsHeader = "//div[@data-testid='feature-header-title' and contains(text(), 'Material Details')]";
	private final String materialTemplateDropdown = "//div[@data-testid='index-select-template']";
	private final String materialTemplateValue = "//div[@data-testid='index-select-template']//span[@class='truncate']";
	private final String templateInfoIcon = "//span[@data-testid='compute-strategy-tag-info' and @aria-label='info-circle']";
	private final String materialTemplateOptions = "//div[@class='ant-select-item-option-content']//span[@class='truncate']";
	private final String templateChangeMessage = "//span[contains(text(),'Template applied successfully')]";
	
	private final String materialDeadline = "//div[@data-testid='dsme-material-section']//button[@data-testid='datepickerwithicon-button']//span[contains(@class,'anticon anticon')]";
	private final String materialDeadlineClearButton = "//button[@data-testid='index-button-clear-date']//span[contains(text(),'Clear Date')]";
	private final String materialMilestoneDurationEditButton = "//div[@data-testid='dsme-material-section']//div[contains(@data-testid,'timeline-durations-milestone-block')][2]//span[@aria-label='edit']";
	private final String materialMilestoneDurationInput = "//input[@data-testid='rename-popup-input' and @id='duration']";
	private final String materialMilestoneDurationSave = "//button[@data-testid='rename-popup-ok-btn' and @class='ant-btn ant-btn-primary']";
	private final String logItemsCountText = "//div[@data-testid='material-header-stats'] //div[contains(text(),'1 of')]";
	
// ============================================= CONSTRUCTOR =========================================== //
	   
    public MaterialsPage() {
    	super();
    }
	
	
//============================================= COMMON METHODS ====================================================================================//	

	private Map<String, String> validateColumn(String columnLocator) {
        return doRetrieveValues(materialStatus, materialCheckbox, materialId, columnLocator, "Not Started");
    }
	
	public List<String> selectCheckboxes(String condition ) {
	    return doSelectCheckboxeswithConditions(materialStatus, materialCheckbox, materialTitleColumn, condition);
	}
	
//============================================= PAGE METHODS ===========================================// 
	
	public boolean checkMaterialSearchBoxPresence() throws InterruptedException {
		return isElementVisible(materialSearch);
	}
	
	public void clickSubmittalsMenu() throws InterruptedException {
		doClick(submittalsLink,  "Submittal Menu is clicked");		
	}
	
	public void clickMaterialsMenu() throws InterruptedException {
		doClick(materialsLink,  "Bulk Edit button is clicked");
		isElementVisible(createMaterialButton);
	}
	
	public boolean mBulkEditButtonPresence() {
		return isElementVisible(mBulkEditButton);	
	}
	
	public boolean mBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton,  "Click Edit button");		
		return isElementVisible(mBulkEditDetailsButton);	
	}
	
	public boolean mBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton,  "Click Edit button");		
		return isElementVisible(mBulkEditDurationButton);
	}
	
	public String clickMBulkEditDetails() throws InterruptedException {
		doClick(mBulkEditButton,  "Bulk Edit button is clicked");
		doClick(mBulkEditDetailsButton,  "Bulk Edit Details button is clicked");		
		return getText(mBulkEditDetailsTitle);
	}
	
	public String clickMBulkEditDurations() throws InterruptedException {
		page.waitForSelector(mBulkEditButton, new Page.WaitForSelectorOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
		doClick(mBulkEditButton,  "Bulk Edit button is clicked");
		doClick(mBulkEditDurationButton,  "Bulk Edit Durations button is clicked");	
		return getText(mBulkEditDetailsTitle);
	}
	
	public void clickMaterialBulkEditLinks() {
		isElementVisible(mBulkEditButton);
		doClick(mBulkEditButton,  "Actions button is clicked");
		doClick(mBulkEditLinksButton,  "Bulk Edit Durations button is clicked");		
	}
	
	public void clickMaterialBulkRequestLeadTimes() {
		isElementVisible(mBulkEditButton);
		doClick(mBulkEditButton,  "Actions button is clicked");
		doClick(bulkRequestLeadTimesButton,  "Bulk Request Lead times button is clicked");		
	}
	
	public void clickNotStartedMaterialsCheckbox() throws InterruptedException {
		selectCheckboxes("Not Started");
	}
	
	/*public void selectMaterialGridColumn(String columnName) throws InterruptedException {
		page.waitForTimeout(1000);
	    doClick(searchColumnsButton, "Column section is clicked");

	    page.locator(searchColumnCheckboxes).waitFor(new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE));
	    doInputWithClear(searchColumnCheckboxes, columnName, "Column name searched");

	    Locator allCheckboxes = page.locator(columnCheckboxes);
	    allCheckboxes.first().waitFor(new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE));
	   
	    int total = allCheckboxes.count();
	    for (int i = 0; i < total; i++) {
	        Locator chk = allCheckboxes.nth(i);
	        if (chk.isVisible()) {
	            chk.waitFor(new Locator.WaitForOptions().setTimeout(5000).setState(WaitForSelectorState.VISIBLE));
	            page.waitForCondition(() -> chk.isEnabled());
	            if (!chk.isChecked()) {
	                chk.click(new Locator.ClickOptions().setTimeout(5000));
	            }
	            break;
	        }
	    }
	    doClick(searchColumnsButton, "Column section is clicked");
	}*/	
	
	public void selectMaterialGridColumn(String columnName) throws InterruptedException {
	    page.waitForSelector(searchColumnsButton, new Page.WaitForSelectorOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
	    doClick(searchColumnsButton, "Column section is clicked");

	    page.locator(searchColumnCheckboxes).waitFor(new Locator.WaitForOptions().setTimeout(10000).setState(WaitForSelectorState.VISIBLE));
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
	    doClick(searchColumnsButton, "Column section is clicked");
	    WaitUtils.waitForPageLoad(page);
	}
	
	public Map<String, String> validateSpecifications() {
        return validateColumn(materialSpecification);
    }
	
	public String bulkEditMaterialSpecifications() throws InterruptedException {
        String selectedSpecification = selectFirstDifferentOptionLogic(specSectionDropdown,specSectionSelectedValue, specSectionOptions);
        isElementVisible(applyButton);
        doClick(applyButton, "Apply button is clicked");
	    return selectedSpecification;
    }
		
	public Map<String, String> validateQuantity() {
        return validateColumn(materialQuantity);
    }
	
	public void bulkEditMaterialQuantity(String unit) {
		page.waitForTimeout(1000);
	    setRandomValue1To20Different(bulkEditQuantity);
	    doClick(bulkEditQuantityUnit, "Quantity Unit dropdown clicked");
	    selectDropdownOption(quantityUnitList, unit, "Quantity unit selected");
	    scrollIntoView(applyButton);
	    doClick(applyButton, "Apply clicked");
	    page.waitForTimeout(3000);
	}
	
	public Map<String, String> validateMaterialResponsibleContractor() {
        return validateColumn(materialRC);
	}
	
	public String bulkEditMaterialRC() throws InterruptedException {
		String selectedRC = selectFirstDifferentOption(rcDropdown, rcSelectedValue,specSectionOptions);	    
		doClick(assigneeDropdown, "Apply button is clicked");
	    Locator submitter = page.locator(assigneeOptions);
	    submitter.first().click();	    
	    doClick(applyButton, "Apply button is clicked");
	    return selectedRC;
	}
	
	public Map<String, String> validateMaterialAssignee() {
        return validateColumn(materialAssignee);
	}
	
	public String bulkEditMaterialAssignee() {
        String selectedAssignee = selectFirstDifferentOption(assigneeDropdown, assigneeSelectedValue, assigneeOptions);
        doClick(applyButton, "Apply button is clicked");
	    return selectedAssignee;
    }
	
	public Map<String, String> validateMaterialGC() {
        return validateColumn(materialGC);
	}
	
	public String bulkEditMaterialGC() throws InterruptedException {
		scrollIntoView(manufacturerLabel);
		String selectedGC = selectFirstDifferentOption(gcDropdown, gcSelectedValue, assigneeOptions);
        doClick(applyButton, "Apply button is clicked");
	    return selectedGC;
	}
	
	public Map<String, String> validateMaterialTemplate() {
        return validateColumn(materialtemplate);
	}
	
	public String bulkEditMaterialTemplate() throws InterruptedException {
		String selectedTemplate = selectFirstDifferentOption(templateDropdown, templateSelectedValue, specSectionOptions);
        doClick(applyButton, "Apply button is clicked");
	    return selectedTemplate;
	}
	
	public void clickCompletedMaterialsCheckbox() throws InterruptedException {
		selectCheckboxes("Material Delivered");
	}
		
	public Map<String, String> validateMaterialOrderDuration() {
	        return validateColumn(materialOrderDuration);
	}
	
	public String bulkEditMaterialPrepDuration(String prep) throws InterruptedException {
		doClick(durationEditButton,  "Bulk edit duration Button is clicked");
		doClick(materialOrderEdit,  "Edit Button is clicked");
		setRandomValue1To20Different(materialOrderBox);
		doClick(materialOrderCheck,  "Check Button is clicked");
		doClick(durationEditButton,  "Save Button is clicked");
		doClick(durationXbutton,  "X Button is clicked");
		return prep;
	}

    public Map<String, String> validateMaterialFloatDuration() {
        return validateColumn(materialFloatDuration);
    }
	
	public String bulkEditMaterialFloatDuration(String prep) throws InterruptedException {
		doClick(durationEditButton,  "Bulk edit duration Button is clicked");
		doClick(materialFloatEdit,  "Edit Button is clicked");	
		setRandomValue1To20Different(materialFloatBox);
		doClick(materialFloatCheck,  "Check Button is clicked");	
		doClick(durationEditButton,  "Save Button is clicked");
		doClick(durationXbutton,  "X Button is clicked");
		return prep;
	}
	
	public String completedMaterialsDurationText() {
		return getText(completeMaterialDurationText);		
	}
	
	public void filterForStatusClosed() throws InterruptedException {
		hoverElement(statusColumnLabel, "Hover on header");
		isElementVisible(statusFilterIcon);
		doClick(statusFilterIcon, "Status filter is clicked");
		doClick(statusFilterAll, "Status filter is clicked");
		doClick(statusFilterMaterialDelievered, "Status filter is clicked");
		doClick(statusFilterImg, "Status filter is clicked");
		isElementVisible(filterButton);
		page.waitForTimeout(1000);
	}
	
	public void filterForStatusOpen() throws InterruptedException {
		hoverElement(statusColumnLabel, "Hover on header");
		isElementVisible(statusFilterIcon);
		doClick(statusFilterIcon, "Status filter is clicked");	
		doClick(statusFilterMaterialDelievered, "Status filter is clicked");
		doClick(statusFilterImg, "Status filter is clicked");
	}
	
	public void clearFilter() throws InterruptedException {
		isElementVisible(filterButton);
		doClick(filterButton, "Filter button is clicked");
		isElementVisible(filterClearButton);
		doClick(filterClearButton, "Filter is cleared");
	}
	
	public void viewSelect() throws InterruptedException {
		WaitUtils.waitForElementVisible(page, "(//button[@data-testid='action-button-material-comments'])[1]");
		isElementVisible(viewButton);
		doClick(viewButton, "View button is clicked");			
		doClick(viewSelect, "View is clicked");
		doClick(statusColumnLabel, "Status column is clicked to verify the view is applied");
		doClick(statusColumnLabel, "Status column is clicked to verify the view is applied");
	}
	
	public String viewCreate() throws InterruptedException {
		isElementVisible(viewButton);
		doClick(viewButton, "View button is clicked");
		doClick(saveView, "Save view button is clicked");
		doInputWithClear(viewName,"myView", "View name is entered");
		doClick(saveView, "View name is saved");
		isElementVisible(viewSuccessMessage);	
		return getText(viewSuccessMessage);
	}
	
	public String viewDelete() throws InterruptedException {
		doClick(viewOptions, "View delete button is clicked");
		doClick(viewDelete,  "View delete button is clicked");
		doClick(viewDeleteOk,  "View delete Ok button is clicked");
		isElementVisible(viewRemoveMessage);
		return getText(viewRemoveMessage);
	}
	
	public void clickMaterialTitleColumn() throws InterruptedException {	
		doClick(materialTitleHeader,"Material title is clicked");
		isElementVisible(materialDetailsHeader);
	}
	
	public void clickMaterialTitle() throws InterruptedException {	
		doClick(materialTitleColumn,"Material title is clicked");
		isElementVisible(materialDetailsHeader);
	}
	
	public void changeMaterialTemplate() throws InterruptedException {
		isElementVisible(templateInfoIcon);
		selectFirstDifferentOption(materialTemplateDropdown, materialTemplateValue, materialTemplateOptions);
		waitForElementVisible(templateChangeMessage, 10000);
	}
	
	public List<String> FilteredStatusElementsList() {
		page.waitForTimeout(1000);
		return getTextList(materialStatus);		
	}
	
	public List<Integer> columnIDSort() throws InterruptedException {	
		List<Integer> ID= validateSort(materialIdHeader, materialId, Integer::parseInt);
		return ID;
	}
	
	public List<String> columnStatusSort() throws InterruptedException {
		List<String> status = validateSort(statusColumnLabel, materialStatus, String::toString);
		return status;
	}
	
	public String newMaterialCreation() throws InterruptedException {
		isElementVisible(newMaterialButton);	
		hoverElement(newMaterialButton, "New Material button is clicked");
		page.waitForTimeout(1000);
		moveToAndClick(individualMaterial, "New Material button is clicked");
		page.waitForTimeout(1000);
		doInputWithClear(newMaterialTitle,materialTitle, "Name is entered");
		doInputWithClear(newMaterialDiscription,"Test new material", "New Material description is entered");
		doClick(createMaterialButton, "Create Material button is clicked");
		page.waitForTimeout(1000);
		isElementVisible(successNotification);
		return materialTitle;			
	}
	
	public String searchMaterial(String material) throws InterruptedException {
		doInputWithClear(materialSearch,material, "Search text is entered");
		WaitUtils.waitForElementVisible(page, logItemsCountText);
		String materialName = getText(materialTitleColumn);	
		return materialName;		
	}
	
	
	public void materialInlineEditDeadlineDate() throws InterruptedException {
		page.waitForTimeout(1000);
		hoverElement(materialDeadlineDate, "Mouse hover");
		doClick(editMaterialDeadlineDate, "Inline edit of Material Deadline date is clicked");
		page.locator(selectDate).first().click();
		waitForElementVisible(updateMessage, 40000);
	}
	
	public void clearMaterialInlineEditDeadlineDate() {
		page.waitForTimeout(1000);
		hoverElement(materialDeadlineDate, "Mouse hover");
		doClick(editMaterialDeadlineDate, "Inline edit of Material Deadline date is clicked");
		page.locator("//span[normalize-space()='Clear Date']").click();
	    waitForElementVisible(updateMessage, 40000);
	}
	
	public List<LocalDate> nextDeadlineSort() throws InterruptedException {
		List<LocalDate> date = validateSort(statusColumnLabel, nextDeadlineDates, d -> LocalDate.parse(d, DateTimeFormatter.ofPattern("MM-dd-yyyy")));
		return date;
	}
	
	public String inlineEditMaterialTitle(String Title) throws InterruptedException {	
		page.waitForTimeout(1000);
		hoverElement(materialTitleColumn,"Hover Header" );		
		doClick(editMaterialName, "Inline edit of Material name is clicked");
		doInputWithoutClear(inlineEditMaterialName, Title,  "Material Title is entered");
		pressEnterKey(inlineEditMaterialName);	
		waitForElementVisible(updateMessage,40000);
		String successMessage = getText(updateMessage);
		page.waitForTimeout(1000);
		return successMessage;		
	}
	
	public String inlineEditMaterialFloat(String Title) throws InterruptedException {
		page.waitForTimeout(1000);
		hoverElement(materialFloatColumn, "Hover Header");	
		doClick(editMaterialFloat,"Inline edit of Material Float is clicked");
		doInputWithoutClear(inlineEditMaterialFloat, Title,  "Material Float is entered");
		pressEnterKey(inlineEditMaterialFloat);		
		waitForElementVisible(updateMessage,40000);
		String successMessage = getText(updateMessage);
		page.waitForTimeout(1000);
		return successMessage;		
	}
	
	public String materialEarlyStart(String material) throws InterruptedException {
		doClick(materialTitleColumn, "Material is clicked");
		doClick(materialEarlyStartIcon, "Early start icon is clicked");
		doInputWithClear(earlyStartReason,"Material workflow starting early", "Early start reason entered");
		doClick(earlyCalendar, "Calendar icon is clicked");
		page.locator(selectDate).first().click();
		doClick(confirmButton, "Confirm button is clicked");
		page.waitForTimeout(1000);
		isElementVisible(updateMessage);
		String successMessage = getText(updateMessage);
		return successMessage;		
	}
	
	public void clearCalendardate() throws InterruptedException {
		doClick(actualCalendar, "Calendar icon is clicked");
		isElementVisible(clearButton);
		doClick(clearButton, "Clear All button is clicked");
		isElementVisible(updateMessage);
	}
	
	public String importMaterial() throws InterruptedException, AWTException, IOException {
		hoverElement(newMaterialButton, "New Material button is clicked");
		page.waitForTimeout(1000);
		moveToAndClick(materialImportLogButton, "New Material button is clicked");
		page.waitForTimeout(1000);
		uploadFileDirect(importUpload, FrameworkConstants.getMaterialImportCSVPath());
		doClick(materialImport,  "Material import log button is clicked");
		isElementVisible(materialAddedText);
		doClick(durationXbutton,  "Material import modal is closed" );
		String materialTitle = getText(materialTitleColumn);
		return materialTitle;				
	}	
	
	public String readMaterialImportCSV() {
		String materialName = CSVUtils.readDataFromCSV(FrameworkConstants.getMaterialImportCSVPath(), "Material Title");
		return materialName;
	}
	
	public void deleteMaterial(String materialName) throws InterruptedException {
		page.waitForTimeout(1000);
		doClick(materialCheckbox, "Material Delete button is clicked");
		doClick(materialDelete, "Material Delete button is clicked");
		isElementVisible(modalTitle);
		doClick(yesModalButton, "Material Delete button is clicked");
		isElementVisible(materialDeleteSuccessfully);		
	}
	
	public List<String> exportMaterial() throws InterruptedException {
		isElementVisible(materialSearch);
	    List<String> textList = getTextList(materialTitleColumn);
	    doClick(allMaterialCheckbox, "Material checkbox is clicked");
	   // hoverElement(materialExportButton,"Hover on Material Export button");
	    // Wait for the download event
	    Download download = page.waitForDownload(() -> {doClick(materialExportButton, "Material Export CSV button is clicked");});
	    // Save the file to the download folder
	    String downloadedFilePath = FrameworkConstants.DOWNLOAD_FOLDER_PATH + download.suggestedFilename();
	    download.saveAs(Paths.get(downloadedFilePath));
		return textList;
	}
	
	public List<String> readMaterialExportCSV() throws InterruptedException {
		File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);

	    //Filter to find the CSV file
	    File[] files = folder.listFiles((dir, name) -> name.contains("Materials_log_UIAutomation_Project01"));
	    if (files == null || files.length == 0) {
	        throw new InvalidExcelPathException("No CSV file found in download folder!");
	    }
	    File csvFile = files[0]; // first CSV found
	    List<String> materialNames = CSVUtils.csvColumnReader(1, csvFile.getAbsolutePath(), ",");
	    return materialNames.stream().map(s -> s.replace("\"", "")).sorted().collect(Collectors.toList());
	}
	
	public void waitForCSVDownload() throws InterruptedException {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    int retry = 50; // ~50 seconds wait
	    while (retry-- > 0) {
	        File[] files = folder.listFiles((d, name) -> name.endsWith(".csv"));
	        if (files != null && files.length > 0) {
	            Thread.sleep(2000); // buffer to ensure write completed
	            return;
	        }
	        Thread.sleep(2000);
	    }
	    throw new InvalidExcelPathException("CSV file not found in download folder after waiting!");
	}
	
	public void cleanDownloadFolder() {
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    if (folder.exists()) {
	        for (File file : folder.listFiles()) {
	            file.delete();
	        }
	    }
	}
	
	public String materialGISpecSection() throws InterruptedException {
		doClick(materialTitleColumn,  "Material title is clicked");
		scrollIntoView(descriptionLabel);
		selectFirstDifferentOption(specSectionDropdown, gIspecSectionValue, specSectionOptions);	
		String successMessage = getText(updateMessage);	
		return successMessage;
	}
	
	public String materialGIPurchaseOrder() throws InterruptedException {
		doClick(materialTitleColumn,  "Material title is clicked");
		scrollIntoView(descriptionLabel);
		page.waitForTimeout(1000);
		String po = doRandomInput(giPurchaseOrder, "Purchase order is entered");
		doClick(descriptionLabel,  "Material title is clicked");
		waitForElementVisible(updateMessage,20000);
		return po;
	}
	
	public String materialLogPurchaseOrder(String material) throws Exception {
		doClick(materialMenu, "Back to log page button is clicked");	
		doInputWithoutClear(materialSearch,material, "Search text is entered");	
		page.waitForTimeout(1000);
		return getText(logPurchaseOrder);
	}
	
	public void clearMaterialPO() {
		doClick(materialTitleColumn,  "Material title is clicked");
		scrollIntoView(descriptionLabel);
		page.waitForTimeout(1000);
		clearInput(giPurchaseOrder, "PO is cleared");
		doClick(descriptionLabel,  "Material title is clicked");
		waitForElementVisible(updateMessage,20000);
		//doClick(materialMenu, "Material menu is clicked");
		page.waitForTimeout(3000);
	}
	
	public Map<String, String> validateLinkedSubmittal() {
	    return validateColumn(linkedSubmittal);
	 }
	 
	public Map<String, String> validateLinkedActivity() {
	    return validateColumn(linkedActivity);
	 }
	
	public String bulkEditSubmittalLinkWithMaterial(String material) throws InterruptedException {
		isElementVisible(materialLinkingHeader);
		doClick(addAssociatedSubmittal, "Add associated Submittal is clicked");
		isElementVisible(searchSubmittalID);
		doInputWithClear(searchSubmittalID, material, "Submittal ID is searched");
		page.waitForTimeout(1000);
		isElementVisible(submittalIDCheckbox);
		doClick(submittalIDCheckbox, "Submittal ID is clicked");
		isElementVisible(submittalUnlink);
		doClick(linkSubmittalSave, "Link Submittal Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
		doClick(materialMenu, "Material menu is clicked");
		page.waitForTimeout(3000);
		return material;
	}
	
	public void bulkEditSubmittalUnlinkMaterial() throws InterruptedException {
		isElementVisible(materialLinkingHeader);
		doClick(addAssociatedSubmittal, "Edit associated Submittal is clicked");
		doClick(unlinkAssociatedMaterial, "Unlink associated Submittal is clicked");
		isElementVisible(linkSubmittalSave);
		doClick(linkSubmittalSave, "Link Submittal Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
		doClick(materialMenu, "Material menu is clicked");
		page.waitForTimeout(3000);
	}

	
	public String bulkEditMaterialLinkWithActivity(String activity) throws InterruptedException {
		isElementVisible(materialLinkingHeader);
		isElementVisible(addAssociatedActivity);
		doClick(addAssociatedActivity, "Add associated Activity button is clicked");
		isElementVisible(searchActivityID);
		page.waitForTimeout(1000);
		doInputWithClear(searchActivityID, activity, "Activity ID is searched");
		doClick(activityIDCheckbox, "Activity ID is clicked");
		isElementVisible(unlinkAssociatedActivity);
		doClick(linkActivitySave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
		doClick(materialMenu, "Material menu is clicked");
		page.waitForTimeout(3000);
		return activity;
	}
	
	public void bulkEditMaterialUnlinkActivities() throws InterruptedException {
		isElementVisible(materialLinkingHeader);
		doClick(addAssociatedActivity, "Edit associated Activity is clicked");
		doClick(unlinkAssociatedActivity, "Unlink associated Activity is clicked");
		isElementVisible(linkActivitySave);
		doClick(linkActivitySave, "Link Activity Save button is clicked");
		waitForElementVisible(successLinkMessage,20000);
		page.waitForTimeout(2000);
		doClick(materialMenu, "Material menu is clicked");
		page.waitForTimeout(3000);
	}
	
	public List<String> bulkRequestLeadTimeMaterialList() {
		isElementVisible(requestLeadTimeHeader);
		List<String> materialList = getTextList(materialLeadTimeList);
		return materialList;
	}
	
	public String bulkSendRequestLeadTimes() {
		isElementVisible(requestLeadTimeHeader);
		doClick(bulkSendRequestLeadTimeButton, "Send Request button is clicked");
		waitForElementVisible(updateMessage,20000);
		return getText(updateMessage);
	}
	
	public String singleSendRequestLeadTimes(String material) {
		doInputWithoutClear(materialSearch,material, "Search text is entered");
		page.waitForTimeout(2000);
		doClick(sendRequestLeadActionButton, "Send Request action button is clicked");
		isElementVisible(requestLeadTimeHeader);
		doClick(singleSendRequestLeadTimeButton, "Send Request button is clicked");
		waitForElementVisible(updateMessage,20000);
		return getText(updateMessage);
	}
	
	public void addMaterialDeadlineManually() throws InterruptedException {
		doClick(materialDeadline, "Edit icon for material deadline is clicked");
		page.locator(selectDate).first().click();
		waitForElementVisible(updateMessage,40000);
	}
    
    public void clearMaterialDeadlineManually()  {
		doClick(materialDeadline, "Edit icon for material deadline is clicked");
		doClick(materialDeadlineClearButton, "Clear button is clicked");
		//page.waitForTimeout(500);
		WaitUtils.waitForPageLoad(page);
		waitForElementVisible(updateMessage,40000);
	}
    
    public void changeMaterialMilestoneDuration() {
    	doClick(materialMilestoneDurationEditButton, "Milestone duration edit button is clicked");
    	setRandomValue1To20Different(materialMilestoneDurationInput);
    	doClick(materialMilestoneDurationSave, "Save button is clicked");
    	WaitUtils.waitForPageLoad(page);
    	waitForElementVisible(updateMessage,40000);
    }
	
	
/*	//************************************************************************
	@Override
	public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
			List<Map<String, String>> list = ExcelUtils.getExcelData(FrameworkConstants.getRunnerManagerSheetName());
			List<IMethodInstance> result = new ArrayList<>();

			for(int i=0; i<methods.size(); i++) {
				for(int j=0; j<list.size(); j++) {
					if(methods.get(i).getMethod().getMethodName().equalsIgnoreCase(list.get(j).get("TestName")) && 
							list.get(j).get("Execute").equalsIgnoreCase("yes")) {
						methods.get(i).getMethod().setDescription(list.get(j).get("TestDescription"));
						methods.get(i).getMethod().setInvocationCount(Integer.parseInt(list.get(j).get("Count")));
						methods.get(i).getMethod().setPriority(Integer.parseInt(list.get(j).get("Priority")));
						result.add(methods.get(i));
					}
				}
			}
			return result;
		}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setDataProvider("getData");
		annotation.setDataProviderClass(DataProviderUtils.class);
		annotation.setRetryAnalyzer((Class<? extends IRetryAnalyzer>) RetryFailedTests.class);
	}
	*/

}
