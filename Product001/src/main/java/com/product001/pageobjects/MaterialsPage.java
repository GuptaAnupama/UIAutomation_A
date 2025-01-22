package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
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
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.ExcelUtils;

public final class MaterialsPage extends BasePage   {
//public final class MaterialsPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	String materialTitle = randomValues();
	private final By materialSearch = By.xpath("//input[@placeholder='Search Materials']");
	private final By newMaterialButton = By.xpath("//button[@data-testid='new-material-button']");
	private final By mBulkEditButton = By.xpath("//button[@title='Actions']");
	private final By mBulkEditDetailsButton = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By mBulkEditDurationButton = By.xpath("//span[contains(text(),'Bulk Edit Durations')]");
	private final By mBulkEditDetailsTitle = By.xpath("//div[@class='ant-modal-title']");
	private final By materialStatus = By.xpath("//div[@col-id='status']//child::span[@class='ag-cell-value']");
	private final By allMaterialCheckbox = By.xpath("//input[contains(@aria-label,'Press Space')]");
	private final By completedMaterialStatus = By.xpath("//div[@class='flex space-x-2 items-center justify-between']//span");
	
	private final By newMaterialTitle = By.xpath("//input[@id='name']");
	private final By newMaterialDiscription = By.xpath("//textarea[@placeholder='Enter material description']");
	private final By createMaterialButton = By.xpath("//span[contains(text(),'Create Material')]");
	private final By materialTitleColumn = By.xpath("//a[@class='gridIdLink grow truncate']");
	
	private final By searchColumnsButton = By.xpath("//button[@class='ag-side-button-button']");
	private final By searchColumnCheckboxes = By.xpath("//input[@placeholder='Search...']");	
	private final By columnCheckboxes = By.xpath("//div[contains(@class,'ag-column-select-checkbox')]//child::input[contains(@class,'ag-checkbox-input')]");
	private final By colHeaderCheckbox = By.xpath("//div[@ref='eSelect']//input");
	private final By allColumnSelect = By.xpath("//input[@aria-label='Toggle Select All Columns']");
	
	private final By materialId = By.xpath("//a[@class='gridIdLink']");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By materialSpecification = By.xpath("//div[contains(@class,'grow truncate  items-center')]");
	private final By bulkEditSpecification = By.xpath("//label[@title='SPEC SECTION']//following::div[3]");
	private final By specificationsList = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By materialQuantity = By.xpath("//div[@class='grow overflow-hidden truncate h-[40px]']");
	private final By bulkEditQuantity = By.xpath("//input[@placeholder='Enter Quantity']");
	private final By bulkEditQuantityUnit = By.xpath("//label[@title='QUANTITY UNIT']//following::div[3]");
	private final By quantityUnitList = By.xpath("//span[@class='ant-select-tree-title']");
	private final By materialRC = By.xpath("//div[@col-id='trade_partner']//child::div//span//button//div[@class='grow truncate']");
	private final By bulkEditMRC = By.xpath("//label[@title='RESPONSIBLE CONTRACTOR']//following::div[3]");
	private final By mrcList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By materialAssignee = By.xpath("//div[@col-id='assignee']//child::div//span//button//div[@class='grow']//p[@class='colFirstValue']");
	private final By bulkEditAssignee = By.xpath("//label[@title='ASSIGNEE']//following::div[3]");
	private final By bulkEditAssigneeValue = By.xpath("//label[@title='ASSIGNEE']//following::div[3]//div//div//span[2]//div[1]");
	private final By assigneeList = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By materialGC = By.xpath("//div[@col-id='gc_representative']//child::div//span//button//div[@class='grow']//p[@class='colFirstValue']");
	private final By bulkEditGCValue = By.xpath("//label[@title='GC REPRESENTATIVE']//following::div[3]//div//div//span[2]//div[1]");
	private final By bulkEditGC = By.xpath("//label[@title='GC REPRESENTATIVE']//following::div[3]");
	private final By gcList = By.xpath("//div[contains(@class,'ant-select-item-option')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By materialtemplate = By.xpath("//div[@col-id='date_block_template_name']//div[@class='grow overflow-hidden truncate h-[40px]']");
	private final By materialTemplateLabel = By.xpath("//label[@title='MATERIAL TEMPLATE']");
	private final By bulkEditMaterialTemplate = By.xpath("//label[@title='MATERIAL TEMPLATE']//following::div[3]");
	private final By materialTemplateList = By.xpath("//div[@class='rc-virtual-list-holder-inner']//div//div[contains(@class,'ant-select-item-option-content')]");
	private final By bulkEditTemplateValue = By.xpath("//label[@title='MATERIAL TEMPLATE']//following::div[1]//div/div/div/div/span[2]");
	private final By materialOrderDuration = By.xpath("//div[@col-id='offset_1']//child::span[@class='ag-cell-value']");
	private final By materialFloatDuration = By.xpath("//div[@col-id='planned_float']//child::div//span[@class='ag-cell-value']");
	
	private final By durationEditButton = By.xpath("//button[@class='ant-btn ant-btn-primary ant-btn-sm px-4']");
	private final By durationSaveButton = By.xpath("//span[contains(text(),'Save')]");
	private final By durationXbutton = By.xpath("//span[@class='anticon anticon-close ant-modal-close-icon']");
	private final By durationArrow = By.xpath("//span[contains(@class,'anticon anticon-right ant-collapse-arrow')]");
	private final By materialOrderEdit = By.xpath("//span[@aria-label='Order Duration']//following-sibling::div//span[@aria-label='edit']");
	private final By materialOrderBox=By.xpath("//span[@aria-label='Order Duration']//following::input[@id='name'][1]");
	private final By materialOrderCheck = By.xpath("//span[@aria-label='Order Duration']//following::span[@aria-label='check'][1]");
	private final By materialFloatEdit = By.xpath("//span[@aria-label='Material Planned Float']//following-sibling::div//span[@aria-label='edit']");
	private final By materialFloatBox=By.xpath("//span[@aria-label='Material Planned Float']//following::input[@id='name'][1]");
	private final By materialFloatCheck = By.xpath("//span[@aria-label='Material Planned Float']//following::span[@aria-label='check'][1]");
	private final By completeMaterialDurationText = By.xpath("//div[contains(text(),'Durations cannot be edited as all the selected materials are closed.')]");
	
	private final By statusColumnLabel = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'STATUS')]");
	private final By statusFilterIcon = By.xpath("//div[@col-id='status']//child::div[3]//child::span[@class='ag-icon ag-icon-menu']");
	private final By statusFilterAll = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Select')]");
	private final By statusFilterMaterialDelievered = By.xpath("//div[contains(@class,'ag-input-field-label ag-label ag-checkbox-label')][contains(text(),'Material Delivered')]");
	private final By statusFilterImg = By.xpath("//span[@aria-label='filter']//span");
	private final By filterButton = By.xpath("//div[contains(@class,'custom-filter-bar')]");
	private final By filterClearButton = By.xpath("//button[@class='ant-btn ant-btn-default']//span[contains(text(),'Clear')]");
	private final By materialTitleHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'MATERIAL TITLE')]");
	private final By materialIdHeader = By.xpath("//span[@class='ag-header-cell-text'][contains(text(),'ID')]");
	
	private final By viewButton = By.xpath("//span[contains(text(),'Views')]");
	private final By saveView = By.xpath("//span[contains(text(),'Save Current View')]");
	private final By viewName = By.xpath("//input[@placeholder='Enter View Name here']");
	private final By viewSave = By.xpath("//span[contains(text(),'SAVE')]");
	private final By viewSuccessMessage = By.xpath("//span[contains(text(),'Successfully added a view')]");
	private final By viewDelete = By.xpath("//span[@aria-label='delete']");
	private final By viewDeleteOk = By.xpath("//span[contains(text(),'OK')]");
	
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public boolean checkMaterialSearchBoxPresence() throws InterruptedException {
		checkPresence(materialSearch, WaitStrategy.VISIBLE, "Material is present");
		return true;
	}
	
	public boolean mBulkEditButtonPresence() {
		checkPresence(mBulkEditButton, WaitStrategy.VISIBLE, "Bulk Edit button is present");
		return true;	
	}
	
	public boolean mBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(mBulkEditDetailsButton, WaitStrategy.VISIBLE, "Bulk Edit details button is present");
		return true;	
	}
	
	public boolean mBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(mBulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Durations button is present");
		return true;	
	}
	
	public String clickMBulkEditDetails() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Bulk Edit button is clicked");
		doClick(mBulkEditDetailsButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk Edit Details Title is fetched");
	}
	
	public String clickMBulkEditDurations() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Bulk Edit button is clicked");
		doClick(mBulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Durations button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Bulk edit durations Title is fetched");
	}
	
	public void clickNotStartedMaterialsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(materialStatus, allMaterialCheckbox,"Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void selectMaterialGridColumn(String columnName) throws InterruptedException {
		doClick(searchColumnsButton,WaitStrategy.VISIBLE, "Column button is clicked");
		Thread.sleep(1000);
		WebElement allcheckbox = DriverManager.getDriver().findElement(allColumnSelect);
			for(int i=0;i<2;i++) {
				allcheckbox.click();
			}
		
		doInput(searchColumnCheckboxes, columnName, WaitStrategy.VISIBLE, "Column name searched");
		Thread.sleep(1000);
		WebElement checkbox = DriverManager.getDriver().findElement(columnCheckboxes);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				DriverManager.getDriver().findElement(colHeaderCheckbox).click();
			}
		doClick(searchColumnsButton, WaitStrategy.VISIBLE, "Column button is clicked");
	}	
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialSpecification, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public void bulkEditMaterialSpecifications(String value) throws InterruptedException {
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
		Thread.sleep(1000);
		doSelectFromDropdownList(specificationsList,value, WaitStrategy.VISIBLE, "Sepc section dropdown value is selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(3000);
	}
	
	public Map<String, String> validateQuantity() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialQuantity, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void bulkEditMaterialQuantity(String quantity, String unit ) throws InterruptedException {
		doClear(bulkEditQuantity,WaitStrategy.VISIBLE, "Qunatity field is cleared");
		Thread.sleep(1000);
		doInputValue(bulkEditQuantity, quantity, WaitStrategy.VISIBLE, "Material Quantity Entered");
		doClick(bulkEditQuantityUnit,WaitStrategy.VISIBLE, "Quantity Field is clicked");
		doSelectFromMultipleLinks(quantityUnitList,unit, WaitStrategy.VISIBLE, "Quantity unit is selected");
		Thread.sleep(1000);
		doMove(applyButton, WaitStrategy.VISIBLE);
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(2000);
	}
	
	public Map<String, String> validateResponsibleContractor() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialRC, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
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
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialAssignee, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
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
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialGC, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public String bulkEditMaterialGC() throws InterruptedException {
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
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialtemplate, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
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
			checkPresence(materialTemplateLabel, WaitStrategy.VISIBLE, "Element is Present");
			flag = false;
			} 
		catch (NoSuchElementException e) {
			flag = true;
			}
				return flag;
	}
	
	public void clickCompletedMaterialsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(completedMaterialStatus, allMaterialCheckbox,"Material Delivered", WaitStrategy.VISIBLE, "Checkbox selected");
	}
		
	public Map<String, String> validateMaterialPrepDuration() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialOrderDuration, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public String bulkEditMaterialPrepDuration(String prep) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk edit duration Button is clicked");
		doClick(durationArrow, WaitStrategy.VISIBLE, "Arrow is clicked");
		doClick(materialOrderEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInput(materialOrderBox, prep, WaitStrategy.VISIBLE, "Order duration value entered");
		doClick(materialOrderCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
		doClick(durationXbutton, WaitStrategy.VISIBLE, "X Button is clicked");
		pageRefresh();
		Thread.sleep(3000);
		return prep;
	}
	
	public Map<String, String> validateMaterialFloatDuration() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialFloatDuration, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public String bulkEditMaterialFloatDuration(String prep) throws InterruptedException {
		doClick(durationEditButton, WaitStrategy.VISIBLE, "Bulk edit duration Button is clicked");
		doClick(durationArrow, WaitStrategy.VISIBLE, "Arrow is clicked");
		doClick(materialFloatEdit, WaitStrategy.VISIBLE, "Edit Button is clicked");
		Thread.sleep(1000);
		doInput(materialFloatBox, prep, WaitStrategy.VISIBLE, "Order duration value entered");
		doClick(materialFloatCheck, WaitStrategy.VISIBLE, "Check Button is clicked");
		Thread.sleep(1000);
		doClick(durationSaveButton, WaitStrategy.VISIBLE, "Save Button is clicked");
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
		doClick(statusFilterIcon, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterAll, WaitStrategy.VISIBLE, "Status filter is clicked");	
		doClick(statusFilterMaterialDelievered, WaitStrategy.VISIBLE, "Status filter is clicked");
		doClick(statusFilterImg, WaitStrategy.VISIBLE, "Status filter is clicked");
		Thread.sleep(2000);	
	}
	
	public void clearFilter() throws InterruptedException {
		doClick(filterButton, WaitStrategy.VISIBLE, "Filter button is clicked");
		doClick(filterClearButton, WaitStrategy.VISIBLE, "Filter is cleared");
		Thread.sleep(2000);	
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
	
	public void clickMaterialTitleColumn() throws InterruptedException {
		doClick(materialTitleHeader, WaitStrategy.VISIBLE, "View button is clicked");
	}
	
	public List<String> FilteredStatusElementsList() {
		List<WebElement> element = DriverManager.getDriver().findElements(materialStatus);
		List<String> listOfFilteredElements= element.stream().map(ele->ele.getText()).collect(Collectors.toList());
		return listOfFilteredElements;		
	}
	
	public List<Integer> columnIDSort() {
		doClick(materialIdHeader, WaitStrategy.VISIBLE, "Material header is clicked");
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
	
	public String newMaterialCreation(String spec) throws InterruptedException {
		doClick(newMaterialButton, WaitStrategy.VISIBLE, "New Material button is clicked");
		doInput(newMaterialTitle,materialTitle,WaitStrategy.VISIBLE, "Name is entered");
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
		Thread.sleep(1000);	
		doSelectFromDropdownList(specificationsList,spec, WaitStrategy.VISIBLE, "Spec section dropdown value is selected");
		doInput(newMaterialDiscription,"Test new material",WaitStrategy.VISIBLE, "New Material description is entered");
		doScrollView(createMaterialButton,WaitStrategy.VISIBLE);
		doClick(createMaterialButton,WaitStrategy.VISIBLE, "Create Material button is clicked");
		Thread.sleep(1000);	
		return materialTitle;			
	}
	
	public String searchMaterial(String material) throws InterruptedException {
		Thread.sleep(2000);
		doInput(materialSearch,material,WaitStrategy.VISIBLE, "Material Title is entered");
		Thread.sleep(1000);
		String materialName = fetchText(materialTitleColumn, WaitStrategy.VISIBLE, "Text" );	
		return materialName;		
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