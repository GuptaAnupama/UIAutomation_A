package com.product001.pageobjects;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.testng.IAnnotationTransformer;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;
import org.testng.annotations.ITestAnnotation;

import com.product001.enums.WaitStrategy;
import com.product001.Constants.FrameworkConstants;
import com.product001.Driver.DriverManager;
import com.product001.Listeners.RetryFailedTests;
import com.product001.Utils.CSVUtils;
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.ExcelUtils;

public final class MaterialsPage extends BasePage   {
//public final class MaterialsPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	public String materialTitle = randomValues();
	private final By materialSearch = By.xpath("//input[@placeholder='Search Materials']");
	private final By newMaterialButton = By.xpath("//button[@title='Create New Material']");
	private final By mBulkEditButton = By.xpath("//button[@title='Actions']");
	private final By mBulkEditDetailsButton = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By mBulkEditDurationButton = By.xpath("//span[contains(text(),'Bulk Edit Durations')]");
	private final By mBulkEditDetailsTitle = By.xpath("//div[@class='ant-modal-title']");
	private final By materialStatus = By.xpath("//div[@col-id='status']//child::span[@class='ag-cell-value']");
	private final By materialCheckbox = By.xpath("//div[@class='ag-labeled ag-label-align-right ag-checkbox ag-input-field']");
	private final By allMaterialCheckbox = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]//preceding::div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By nextDeadlineDates = By.xpath("//div[@col-id='next_planned_deadline']//div[contains(@class,'truncated-text-container truncate max-w-full w-full')]");
	private final By editMaterialName = By.xpath("//span[@class='anticon anticon-edit cell-edit-icon px-2']");
	private final By updateMessage = By.xpath("//div[@class='ant-message-custom-content ant-message-success']//span[2]");
	
	private final By inlineEditMaterialName = By.xpath("//div[@class='ag-cell-edit-wrapper']//input[contains(@class,'ag-text-field-input')]");
	private final By materialFloatColumn = By.xpath("//div[@col-id='planned_float']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By editMaterialFloat = By.xpath("//div[@col-id='planned_float']//span[@class='anticon anticon-edit cell-edit-icon']");
	//private final By inlineEditMaterialFloat = By.xpath("//div[@col-id='planned_float']//div[@class='h-full flex items-end']//input[contains(@type,'number')]");
	private final By inlineEditMaterialFloat = By.xpath("//div[@col-id='planned_float']//div[contains(@class,'ag-number-field-input-wrapper')]//input[contains(@type,'number')]");
	private final By materialEarlyStartIcon = By.xpath("//div[contains(@class,'min-w-0 pl-1 items-center flex')]");
	private final By earlyStartReason = By.xpath("//textarea[@placeholder='Please enter reason to start early.']");
	private final By earlyCalendar = By.xpath("//div[@class='ant-modal-body']//div[3]//child::div//child::div[@class='form-item-required']//following::div[2]//button//span[@class='anticon anticon-calendar']");
	private final By selectDate = By.xpath("//td[contains(@class,'ant-picker-cell-in-view') and not(contains(@class,'ant-picker-cell-disabled'))][1]");
	private final By confirmButton = By.xpath("//button[@class='ant-btn ant-btn-primary w-24']");
	private final By clearButton = By.xpath("//span[contains(text(),'Clear All')]");
	private final By actualCalendar = By.xpath("//div[contains(@class,'min-w-0 pl-1 items-center flex')]");
	
	private final By newMaterialTitle = By.xpath("//input[@id='title']");
	private final By newMaterialDiscription = By.xpath("//textarea[@placeholder='Enter material description']");
	private final By createMaterialButton = By.xpath("//span[contains(text(),'Create Material')]");
	private final By materialTitleColumn = By.xpath("//a[@class='gridIdLink grow truncate text-left']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By successNotification = By.xpath("//span[@class='notification-title']");
	private final By notificationClose = By.xpath("//span[@aria-label='close']");
	
	//private final By durationSaveButton = By.xpath("//span[contains(text(),'Save')]");
	//private final By allMaterialCheckbox = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]//preceding::input[@type='checkbox']");
	//private final By searchColumnsButton = By.xpath("//button[@class='ag-side-button-button']");
	//private final By searchColumnCheckboxes = By.xpath("//input[@placeholder='Search...']");
	//private final By columnCheckboxes = By.xpath("//div[contains(@class,'ag-column-select-checkbox')]//child::input[contains(@class,'ag-checkbox-input')]");
	//private final By colHeaderCheckbox = By.xpath("//div[@ref='eSelect']//input");
	//private final By allColumnSelect = By.xpath("//input[@aria-label='Toggle Select All Columns']");
	//private final By viewDelete = By.xpath("//span[@aria-label='delete']");
	//private final By durationArrow = By.xpath("//span[contains(@class,'anticon anticon-right ant-collapse-arrow')]");
	//private final By logPurchaseOrder = By.xpath("//div[@col-id='purchase_order']//div[@class='w-full max-w-full flex items-center']");
	//private final By allColumnSelect = By.xpath("//div[@data-ref='primaryColsHeaderPanel']//div[contains(@class,'ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper')]");
	//private final By materialsMenu = By.xpath("//div[@class='flex items-center space-x-2 ']//div[contains(text(),'Materials')]");
	
	private final By searchColumnsButton = By.xpath("//div[@class='ag-side-button-icon-wrapper'][@data-ref='eIconWrapper']");	
	private final By searchColumnCheckboxes = By.xpath("//div[@data-ref='eFilterTextField']//input[@placeholder='Search...']");	
	private final By columnCheckboxes = By.xpath("//div[@role='treeitem']//div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By colHeaderCheckbox = By.xpath("//div[@role='treeitem']//div[@class='ag-wrapper ag-input-wrapper ag-checkbox-input-wrapper']");
	private final By materialId = By.xpath("//a[@class='gridIdLink']");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By materialSpecification = By.xpath("//div[@col-id='custom_spec_section']//div[contains(@class,'grow min-w-0')]/div");
	private final By bulkEditSpecification = By.xpath("//label[@title='Spec Section']//following::div[3]");
	private final By specificationsList = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By materialQuantity = By.xpath("//div[@class='grow overflow-hidden truncate h-[40px]']");
	private final By bulkEditQuantity = By.xpath("//input[@placeholder='Enter Quantity']");
	private final By bulkEditQuantityUnit = By.xpath("//label[@title='Quantity Unit']//following::div[3]");
	private final By quantityUnitList = By.xpath("//span[@class='ant-select-tree-title']");
	private final By materialRC = By.xpath("//div[@col-id='trade_partner']//child::div//span//button//div[@class='grow truncate']");
	private final By bulkEditMRC = By.xpath("//label[@title='Responsible Contractor']//following::div[3]");
	private final By mrcList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By materialAssignee = By.xpath("//div[@col-id='assignee']//child::div//span//button//div[@class='grow']//p[@class='colFirstValue']");
	private final By bulkEditAssignee = By.xpath("//label[@title='Assignee']//following::div[3]");
	private final By bulkEditAssigneeValue = By.xpath("//label[@title='Assignee']//following::div[3]//div//div//span[2]//div[1]");
	private final By assigneeList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By materialGC = By.xpath("//div[@col-id='gc_representative']//child::div//span//button//div[@class='grow']//p[@class='colFirstValue']");
	private final By bulkEditGCValue = By.xpath("//label[@title='GC Representative']//following::div[3]//div//div//span[2]//div[1]");
	private final By bulkEditGC = By.xpath("//label[@title='GC Representative']//following::div[3]");
	private final By gcList = By.xpath("//div[contains(@class,'ant-select-item-option')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By materialtemplate = By.xpath("//div[@col-id='date_block_template_name']//div[@class='grow overflow-hidden truncate h-[40px]']");
	private final By materialTemplateLabel = By.xpath("//label[@title='Material Template']");
	private final By bulkEditMaterialTemplate = By.xpath("//label[@title='Material Template']//following::div[3]");
	private final By materialTemplateList = By.xpath("//div[@class='rc-virtual-list-holder-inner']//div//div[contains(@class,'ant-select-item-option-content')]");
	private final By bulkEditTemplateValue = By.xpath("//label[@title='Material Template']//following::div[1]//div/div/div/div/span[2]");
	private final By materialOrderDuration = By.xpath("//div[@col-id='offset_1']//child::span[@class='ag-cell-value']");
	private final By materialFloatDuration = By.xpath("//div[@col-id='planned_float']//child::div//span[@class='ag-cell-value']");
	private final By manufacturerLabel = By.xpath("//label[@title='Manufacturer']");

	private final By durationEditButton = By.xpath("//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']");
	private final By durationXbutton = By.xpath("//span[@class='anticon anticon-close ant-modal-close-icon']");
	private final By materialOrderEdit = By.xpath("//span[@aria-label='Order Duration']//following-sibling::div//span[@aria-label='edit']");
	private final By materialOrderBox=By.xpath("//span[@aria-label='Order Duration']//following::input[@id='name'][1]");
	private final By materialOrderCheck = By.xpath("//span[@aria-label='Order Duration']//following::span[@aria-label='check'][1]");
	private final By materialFloatEdit = By.xpath("//span[@aria-label='Material Planned Float']//following-sibling::div//span[@aria-label='edit']");
	private final By materialFloatBox=By.xpath("//span[@aria-label='Material Planned Float']//following::input[@id='name'][1]");
	private final By materialFloatCheck = By.xpath("//span[@aria-label='Material Planned Float']//following::span[@aria-label='check'][1]");
	private final By completeMaterialDurationText = By.xpath("//div[contains(text(),'Durations for completed milestones will not be updated.')]");
	
	private final By statusColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'Status')]");
	private final By statusFilterIcon = By.xpath("//div[@col-id='status']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By statusFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Select')]");
	private final By statusFilterMaterialDelievered = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Material Delivered')]");
	private final By statusFilterImg = By.xpath("//span[@aria-label='filter']//span");
	private final By filterButton = By.xpath("//button[contains(@class,'custom-filter-bar')]/span[contains(text(),'Filter')]");
	private final By filterClearButton = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear')]");
	private final By materialTitleHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'Material Title')]");
	private final By materialIdHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]");
	
	private final By viewButton = By.xpath("//span[contains(text(),'Views')]");
	private final By viewSelect = By.xpath("//div[contains(@class,'ant-space ant-space-horizontal ant-space-align-center w-full space-x-1')][1]/div[1]");
	private final By saveView = By.xpath("//span[contains(text(),'Save Current View')]");
	private final By viewName = By.xpath("//input[@placeholder='Enter View Name here']");
	private final By viewSave = By.xpath("//span[contains(text(),'SAVE')]");
	private final By viewSuccessMessage = By.xpath("//span[contains(text(),'Successfully added a view')]");
	private final By viewDelete = By.xpath("//div[contains(@class,'ant-space ant-space-horizontal ant-space-align-center w-full space-x-1')][2]//span[@class='anticon anticon-delete cursor-pointer']");
	private final By viewDeleteOk = By.xpath("//span[contains(text(),'OK')]");
	private final By viewRemoveMessage = By.xpath("//span[contains(text(),'Successfully removed')]");
	
	private final By materialTag = By.xpath("//label[@title='Spec Section']");
	private final By materialImportLogButton = By.xpath("//button[@class='ant-btn ant-btn-default']/span[contains(text(),'Import')]");
	private final By materialExportButton = By.xpath("//button[@class='ant-btn ant-btn-default']/span[contains(text(),'Export')]");
	private final By importUpload = By.xpath("//input[@type='file']");
	private final By materialImport = By.xpath("//div[@class='flex justify-center']//button[@class='ant-btn ant-btn-primary']/span");
	private final By materialAddedText = By.xpath("//div[@class='w-18 font-semibold'][contains(text(),'Materials Added')]");
	private final By materialDelete = By.xpath("//button[@class='ant-btn ant-btn-default bottomBarBtn'][@title='Delete']");
	private final By modalTitle = By.xpath("//span[@class='ant-modal-confirm-title'][contains(text(),'delete the selected material(s)?')]");
	private final By yesModalButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'Yes')]");
	private final By materialDeleteSuccessfully = By.xpath("//span[contains(text(),'Deleted successfully')]");	
	
	private final By gIspecSection = By.xpath("//label[@title='Spec Section']//following::div[1]");
	private final By descriptionLabel = By.xpath("//label[@title='Material Description']");
	private final By submittalsLink = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Submittals')]");
	private final By materialsLink = By.xpath("//div[@class='flex items-center ml-4'][contains(text(),'Materials')]");
	private final By giPurchaseOrder = By.xpath("//input[@placeholder='Enter Purchase Order'][@class='ant-input']");
	private final By logPurchaseOrder = By.xpath("//div[@col-id='purchase_order']//div[@class='truncated-text-container truncate max-w-full w-full ']");
	private final By materialDetailsHeader = By.xpath("//div[@class='text-xl font-semibold'][contains(text(),'Material Details')]");
	private final By backToMaterialLog = By.xpath("//button[@data-testid='back-button-materials-details']/span");
	private final By materialMenu = By.xpath("//div[contains(text(),'Materials')]");
	
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public boolean checkMaterialSearchBoxPresence() throws InterruptedException {
		checkElementDisplay(materialSearch, WaitStrategy.VISIBLE, "Material is present");
		return true;
	}
	
	public void clickSubmittalsMenu() throws InterruptedException {
		doClick(submittalsLink, WaitStrategy.CLICKABLE, "Bulk Edit button is clicked");
		Thread.sleep(2000);
	}
	
	public void clickMaterialsMenu() throws InterruptedException {
		doClick(materialsLink, WaitStrategy.CLICKABLE, "Bulk Edit button is clicked");
		checkFluentElementDisplay(createMaterialButton, "Create material button is visible");
	}
	public boolean mBulkEditButtonPresence() {
		checkElementDisplay(mBulkEditButton, WaitStrategy.VISIBLE, "Bulk Edit button is present");
		return true;	
	}
	
	public boolean mBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.CLICKABLE, "Click Edit button");
		Thread.sleep(1000);
		checkElementDisplay(mBulkEditDetailsButton, WaitStrategy.VISIBLE, "Bulk Edit details button is present");
		return true;	
	}
	
	public boolean mBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.CLICKABLE, "Click Edit button");
		Thread.sleep(1000);
		checkElementDisplay(mBulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Durations button is present");
		return true;	
	}
	
	public String clickMBulkEditDetails() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.CLICKABLE, "Bulk Edit button is clicked");
		doClick(mBulkEditDetailsButton, WaitStrategy.CLICKABLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Details Title is fetched");
	}
	
	public String clickMBulkEditDurations() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.CLICKABLE, "Bulk Edit button is clicked");
		doClick(mBulkEditDurationButton, WaitStrategy.CLICKABLE, "Bulk Edit Durations button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk edit durations Title is fetched");
	}
	
	public void clickNotStartedMaterialsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(materialStatus, materialCheckbox,"Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void selectMaterialGridColumn(String columnName) throws InterruptedException {
		checkFluentElementDisplay(searchColumnsButton, "Column button is visible");
		doFluentClick(searchColumnsButton, "Column button is clicked");
		Thread.sleep(1000);
		/*WebElement allcheckbox = DriverManager.getDriver().findElement(allColumnSelect);
			for(int i=0;i<2;i++) {
				allcheckbox.click();
			}*/
		
		doInputWithClear(searchColumnCheckboxes, columnName, WaitStrategy.VISIBLE, "Column name searched");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(columnCheckboxes);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				DriverManager.getDriver().findElement(colHeaderCheckbox).click();
			}
		doFluentClick(searchColumnsButton, "Column button is clicked");
	}	
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialSpecification, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	/*public void bulkEditMaterialSpecifications(String value) throws InterruptedException {
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
		Thread.sleep(1000);
		doSelectFromDropdownList(specificationsList,value, WaitStrategy.VISIBLE, "Sepc section dropdown value is selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}*/
	
	public String bulkEditMaterialSpecifications() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditSpecification).getText();
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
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
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
		return selectedOption;
	}
	
	public Map<String, String> validateQuantity() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialQuantity, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void bulkEditMaterialQuantity(String quantity, String unit ) throws InterruptedException {
		doClear(bulkEditQuantity,WaitStrategy.VISIBLE, "Quantity field is cleared");
		Thread.sleep(1000);
		doInputWithoutClear(bulkEditQuantity, quantity, WaitStrategy.VISIBLE, "Material Quantity Entered");
		doClick(bulkEditQuantityUnit,WaitStrategy.VISIBLE, "Quantity Field is clicked");
		doSelectFromDropdownWithBreak(quantityUnitList,unit, WaitStrategy.VISIBLE, "Quantity unit is selected");
		Thread.sleep(1000);
		doMovetoElement(applyButton, WaitStrategy.VISIBLE);
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(2000);
	}
	
	public Map<String, String> validateResponsibleContractor() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialRC, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public String bulkEditMaterialRC() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditMRC).getText();
		Thread.sleep(1000);
		doClick(bulkEditMRC,WaitStrategy.VISIBLE, "RC section is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(mrcList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().equalsIgnoreCase(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}
			
			doClick(bulkEditAssignee,WaitStrategy.VISIBLE, "Assignee section is clicked");
			List<WebElement> assignee = DriverManager.getDriver().findElements(assigneeList);
			for(WebElement elm : assignee) {
					elm.click();
					break;
				}	
			
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(2000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public Map<String, String> validateAssignee() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialAssignee, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public String bulkEditMaterialAssignee() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditAssigneeValue).getText();
		Thread.sleep(1000);
		doClick(bulkEditAssignee,WaitStrategy.VISIBLE, "Assignee section is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(assigneeList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().equalsIgnoreCase(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(2000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public Map<String, String> validateGC() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialGC, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public String bulkEditMaterialGC() throws InterruptedException {
		doScrollView(manufacturerLabel, WaitStrategy.VISIBLE);
		String value = DriverManager.getDriver().findElement(bulkEditGCValue).getText();
		Thread.sleep(1000);
		doClick(bulkEditGC,WaitStrategy.VISIBLE, "GC section is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(gcList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
			DriverManager.getDriver().findElement(applyButton).click();
			Thread.sleep(2000);
			pageRefresh();
			Thread.sleep(2000);
			return selectedOption;
	}
	
	public Map<String, String> validateMaterialTemplate() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialtemplate, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public String bulkEditMaterialTemplate() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(bulkEditTemplateValue).getText();
		Thread.sleep(1000);
		doClick(bulkEditMaterialTemplate,WaitStrategy.VISIBLE, "Material template is clicked");
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(materialTemplateList);
		String selectedOption = "";
			for(WebElement elm : options) {
				if(!(elm.getText().contains(value))) {
					elm.click();
					selectedOption = elm.getText();
					break;
				}
			}	
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(2000);
		return selectedOption;
	}
	
	public boolean checkMaterialTemplatePresence() throws InterruptedException {		
		boolean flag;
		try {
			checkElementDisplay(materialTemplateLabel, WaitStrategy.VISIBLE, "Element is Present");
			flag = false;
			} 
		catch (NoSuchElementException e) {
			flag = true;
			}
				return flag;
	}
	
	public void clickCompletedMaterialsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(materialStatus, materialCheckbox,"Material Delivered", WaitStrategy.VISIBLE, "Checkbox selected");
	}
		
	public Map<String, String> validateMaterialPrepDuration() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialOrderDuration, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public String bulkEditMaterialPrepDuration(String prep) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk edit duration Button is clicked");
		//doClick(durationArrow, WaitStrategy.VISIBLE, "Arrow is clicked");
		doClick(materialOrderEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInputWithClear(materialOrderBox, prep, WaitStrategy.VISIBLE, "Order duration value entered");
		doClick(materialOrderCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return prep;
	}
	
	public Map<String, String> validateMaterialFloatDuration() throws InterruptedException {
		return doRetrieveValues(materialStatus, materialCheckbox, materialId, materialFloatDuration, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public String bulkEditMaterialFloatDuration(String prep) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk edit duration Button is clicked");
		//doClick(durationArrow, WaitStrategy.VISIBLE, "Arrow is clicked");
		doClick(materialFloatEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInputWithClear(materialFloatBox, prep, WaitStrategy.VISIBLE, "Order duration value entered");
		doClick(materialFloatCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return prep;
	}
	
	public String completedMaterialsDurationText() {
		return fetchText(completeMaterialDurationText, WaitStrategy.VISIBLE, "Text" );		
	}
	
	public void filterForStatusClosed() throws InterruptedException {
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(statusFilterIcon,"Filter icon is visible");
		doFluentClick(statusFilterIcon, "Status filter is clicked");
		doFluentClick(statusFilterAll, "Status filter is clicked");	
		Thread.sleep(1000);
		doFluentClick(statusFilterMaterialDelievered, "Status filter is clicked");
		doFluentClick(statusFilterImg, "Status filter is clicked");
		checkFluentElementDisplay(filterButton, "Filter button is visible");
	}
	
	public void filterForStatusOpen() throws InterruptedException {
		doMouseHover(statusColumnLabel, WaitStrategy.VISIBLE);
		checkFluentElementDisplay(statusFilterIcon,"Filter icon is visible");
		doFluentClick(statusFilterIcon, "Status filter is clicked");	
		doFluentClick(statusFilterMaterialDelievered, "Status filter is clicked");
		doFluentClick(statusFilterImg, "Status filter is clicked");
	}
	
	public void clearFilter() throws InterruptedException {
		checkFluentElementDisplay(filterButton,"Filter button is visible");
		doFluentClick(filterButton, "Filter button is clicked");
		checkFluentElementDisplay(filterClearButton,"Filter clear button is visible");
		doFluentClick(filterClearButton, "Filter is cleared");
		Thread.sleep(1000);
	}
	
	/*public String viewSelection() throws InterruptedException {
		checkFluentElementDisplay(viewButton, "Search is visible");
		doFluentClick(viewButton, "View button is clicked");
		doFluentClick(saveView, "Save view button is clicked");
		doInputWithClear(viewName,"myView",WaitStrategy.VISIBLE, "View name is entered");
		doFluentClick(viewSave, "View name is saved");	
		checkFluentElementDisplay(viewSuccessMessage, "View success message");
		return fetchText(viewSuccessMessage, WaitStrategy.VISIBLE, "View success message");		
	}*/
	
	public void viewSelect() throws InterruptedException {
		checkFluentElementDisplay(viewButton, "View button is visible");
		doFluentClick(viewButton, "View button is clicked");
		Thread.sleep(2000);	
		doFluentClick(viewSelect, "View is clicked");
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
	
	public void viewDelete() throws InterruptedException {
		doClick(viewButton, WaitStrategy.CLICKABLE, "View button is clicked");
		doClick(viewButton, WaitStrategy.CLICKABLE, "View button is clicked");
		doClick(viewDelete, WaitStrategy.CLICKABLE, "View delete button is clicked");
		doClick(viewDeleteOk, WaitStrategy.CLICKABLE, "View delete Ok button is clicked");
		checkFluentElementDisplay(viewRemoveMessage, "Removed view message");
	}
	
	public void clickMaterialTitleColumn() throws InterruptedException {
		Thread.sleep(2000);
		doFluentClick(materialTitleHeader,"Material title is clicked");
	}
	
	public List<String> FilteredStatusElementsList() {
		List<WebElement> element = DriverManager.getDriver().findElements(materialStatus);
		List<String> listOfFilteredElements= element.stream().map(ele->ele.getText()).collect(Collectors.toList());
		return listOfFilteredElements;		
	}
	
	public List<Integer> columnIDSort() throws InterruptedException {
		Thread.sleep(2000);
		doFluentClick(materialIdHeader, "Material header is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(materialId);
		List<Integer> listBeforeSort= elementList.stream().map(ele->Integer.parseInt(ele.getText())).collect(Collectors.toList());
		List<Integer> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public List<String> columnStatusSort() throws InterruptedException {
		doClick(statusColumnLabel, WaitStrategy.VISIBLE, "Material Status coloumn is clicked");
		List<WebElement> elementList = DriverManager.getDriver().findElements(materialStatus);
		List<String> listBeforeSort= elementList.stream().map(ele->ele.getText()).collect(Collectors.toList());
		List<String> listAfterSort= listBeforeSort.stream().sorted().collect(Collectors.toList());	
		return listAfterSort;		
	}
	
	public String newMaterialCreation() throws InterruptedException {
		checkFluentElementDisplay(newMaterialButton, "New Material button is visible");
		Thread.sleep(2000);
		doFluentClick(newMaterialButton, "New Material button is clicked");
		doInputWithClear(newMaterialTitle,materialTitle,WaitStrategy.VISIBLE, "Name is entered");
		doInputWithClear(newMaterialDiscription,"Test new material",WaitStrategy.VISIBLE, "New Material description is entered");
		doScrollView(createMaterialButton,WaitStrategy.VISIBLE);
		doClick(createMaterialButton,WaitStrategy.CLICKABLE, "Create Material button is clicked");
		checkFluentElementDisplay(successNotification, "Notification is visible");
		doFluentClick(notificationClose, "Notification close is clicked");
		//pageRefresh();
		return materialTitle;			
	}
	
	public String searchMaterial(String material) throws InterruptedException {
		//Thread.sleep(2000);
		doFluentClick(materialSearch, "Search Textbox is clicked");
		doClear(materialSearch, WaitStrategy.VISIBLE, "Search Textbox is cleared");
		doInputWithClear(materialSearch,material,WaitStrategy.VISIBLE, "Search text is entered");
		Thread.sleep(1000);
		String materialName = fetchText(materialTitleColumn, WaitStrategy.VISIBLE, "Text" );	
		return materialName;		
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
	
	public String inlineEditMaterialTitle(String Title) throws InterruptedException {
		Thread.sleep(1000);
		doMouseHover(materialTitleColumn, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doFluentClick(editMaterialName, "Inline edit of Material name is clicked");
		doInputWithoutClear(inlineEditMaterialName, Title, WaitStrategy.VISIBLE, "Material Title is entered");
		doPressEnterKey(inlineEditMaterialName, WaitStrategy.VISIBLE, "Material Title is entered");
		Thread.sleep(1000);
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public String inlineEditMaterialFloat(String Title) throws InterruptedException {
		Thread.sleep(1000);
		doMouseHover(materialFloatColumn, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doFluentClick(editMaterialFloat,"Inline edit of Material Float is clicked");
		//doClear(inlineEditMaterialFloat,WaitStrategy.VISIBLE, "Float field is cleared");
		doInputWithoutClear(inlineEditMaterialFloat, Title, WaitStrategy.VISIBLE, "Material Float is entered");
		doPressEnterKey(inlineEditMaterialFloat, WaitStrategy.VISIBLE, "Material Float is entered");
		Thread.sleep(1000);
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public String materialEarlyStart(String material) throws InterruptedException {
		Thread.sleep(2000);
		//doInputWithClear(materialSearch,material,WaitStrategy.VISIBLE, "Search text is entered");
		doFluentClick(materialTitleColumn, "Material is clicked");
		doFluentClick(materialEarlyStartIcon, "Early start icon is clicked");
		doInputWithClear(earlyStartReason,"Material workflow starting early",WaitStrategy.VISIBLE, "Early start reason entered");
		doFluentClick(earlyCalendar, "Calendar icon is clicked");
		doFluentClick(selectDate, "Date is clicked");
		doFluentClick(confirmButton, "Confirm button is clicked");
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;		
	}
	
	public void clearCalendardate() throws InterruptedException {
		pageRefresh();
		Thread.sleep(2000);
		doFluentClick(actualCalendar, "Calendar icon is clicked");
		checkFluentElementDisplay(clearButton, "Calendar is visible");
		doFluentClick(clearButton, "Clear All button is clicked");
		checkFluentElementDisplay(updateMessage, "Calendar is visible");
	}
	
	public String materialSpecSection() throws InterruptedException {
		String value = fetchText(materialSpecification, WaitStrategy.VISIBLE, "material spec section text is fetched");
		doFluentClick(materialId, "material title is clicked");
		doScrollView(materialTag, WaitStrategy.VISIBLE);
		doClick(bulkEditSpecification, WaitStrategy.VISIBLE, "Spec section is clicked");
		List<WebElement> options = DriverManager.getDriver().findElements(specificationsList);
		Thread.sleep(1000);
		for(WebElement elm : options) {	
				if(!(elm.getText().contains(value))) {
					Thread.sleep(1000);
					elm.click();
					break;
				}				
			}
		checkFluentElementDisplay(updateMessage, "Success message is visible");
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		return successMessage;
	}
	
	public String importMaterial() throws InterruptedException, AWTException, IOException {
		Thread.sleep(3000);
		doFluentClick(materialImportLogButton, "Material import log button is clicked");
		doUpload(FrameworkConstants.getMaterialImportCSVPath(),importUpload);
		Thread.sleep(1000);
		doClick(materialImport, WaitStrategy.VISIBLE, "Material import log button is clicked");
		checkFluentElementDisplay(materialAddedText, "Text is visible");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "Material import modal is closed" );
		String materialTitle = fetchText(materialTitleColumn, WaitStrategy.VISIBLE, "Material title is fetched" );
		return materialTitle;				
	}
	
	
	public String readMaterialImportCSV() {
		String materialName = CSVUtils.readDataFromCSV(FrameworkConstants.getMaterialImportCSVPath(), "Material Title");
		return materialName;
	}
	
	public void deleteMaterial(String materialName) throws InterruptedException {
		Thread.sleep(1000);
		doFluentClick(materialCheckbox, "Material Delete button is clicked");
		doFluentClick(materialDelete, "Material Delete button is clicked");
		checkFluentElementDisplay(modalTitle, "Material Delete button is visible");
		doFluentClick(yesModalButton, "Material Delete button is clicked");
		checkFluentElementDisplay(materialDeleteSuccessfully, "Deleted successfully");		
	}
	
	public List<String> exportMaterial() throws InterruptedException {
		checkFluentElementDisplay(materialSearch, "Search is visible");
		List<WebElement> elements = doStoreElementList(materialTitleColumn, WaitStrategy.VISIBLE);
		List<String> textList = new ArrayList<>();
		for(WebElement item : elements) {
			String text = item.getText();
			textList.add(text);
		}		
		doFluentClick(allMaterialCheckbox, "Material checkbox is clicked");
		doFluentClick(materialExportButton, "Material Export button is clicked");
		Thread.sleep(1000);
		return textList;
	}
	
	public List<String> readMaterialExportCSV() throws InterruptedException {
		//Thread.sleep(2000);
		List<String> materialNames = CSVUtils.csvColumnReader(1,FrameworkConstants.DOWNLOAD_FOLDER_PATH+"Materials_log__UIAutomation_Project01.csv", ",");
		List<String> textList = new ArrayList<>();
		for(String item : materialNames) {
			String text = item.replace("\"", "");
			textList.add(text);
		}		
		return textList.stream().sorted().collect(Collectors.toList());
	}
	
	public void cleanDownloadFolder() throws InterruptedException {
		Thread.sleep(2000);
	    File folder = new File(FrameworkConstants.DOWNLOAD_FOLDER_PATH);
	    for (File file : folder.listFiles()) {
	        file.delete();
	    }
	}
	
	public String materialGISpecSection() throws InterruptedException {
		String value = fetchText(materialSpecification, WaitStrategy.VISIBLE, "Material spec section text is fetched");
		doClick(materialTitleColumn, WaitStrategy.CLICKABLE, "Material title is clicked");
		doScrollView(descriptionLabel, WaitStrategy.VISIBLE);
		doClick(gIspecSection, WaitStrategy.CLICKABLE, "Spec section is clicked");
		List<WebElement> options = DriverManager.getDriver().findElements(specificationsList);
		for(WebElement elm : options) {	
				if(!(elm.getText().contains(value))) {
					elm.click();
					break;
				}				
			}
		Thread.sleep(1000);
		String successMessage = fetchText(updateMessage, WaitStrategy.VISIBLE, "Success message is visible" );
		Thread.sleep(1000);
		return successMessage;
	}
	
	public String materialGIPurchaseOrder() throws InterruptedException {
		doClick(materialTitleColumn, WaitStrategy.CLICKABLE, "Material title is clicked");
		doScrollView(descriptionLabel, WaitStrategy.VISIBLE);
		doInputWithClear(giPurchaseOrder, materialTitle,WaitStrategy.CLICKABLE, "Purchase order is entered");
		doClick(descriptionLabel, WaitStrategy.CLICKABLE, "Material title is clicked");
		Thread.sleep(1000);
		return materialTitle;
	}
	
	public String materialLogPurchaseOrder(String material) throws Exception {
		//doScrollView(materialDetailsHeader, WaitStrategy.VISIBLE);
		Thread.sleep(1000);
		doFluentClick(materialMenu, "Back to log page button is clicked");
		Thread.sleep(2000);
		doInputWithoutClear(materialSearch,material,WaitStrategy.VISIBLE, "Search text is entered");		
		Thread.sleep(1000);
		String text = fetchText(logPurchaseOrder,WaitStrategy.VISIBLE, "Purchase order text is fetched");
		return text;
	}

	
/*//************************************************************************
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

	@SuppressWarnings("rawtypes")
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setDataProvider("getData");
		annotation.setDataProviderClass(DataProviderUtils.class);
		annotation.setRetryAnalyzer(RetryFailedTests.class);
	}
	*/



}