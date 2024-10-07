package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

public final class MaterialsPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {
	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	private final By MaterialSearch = By.xpath("//input[@placeholder='Search Materials']");
	private final By mBulkEditButton = By.xpath("//button[@title='Bulk Edit']");
	private final By mBulkEditDetailsButton = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By mBulkEditDurationButton = By.xpath("//span[contains(text(),'Bulk Edit Durations')]");
	private final By mBulkEditDetailsTitle = By.xpath("//div[@class='ant-modal-title']");
	private final By materialStatus = By.xpath("//div[@col-id='status']//child::span[@class='ag-cell-value']");
	private final By allMaterialCheckbox = By.xpath("//input[contains(@aria-label,'Press Space')]");
	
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
	
	
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public boolean checkMaterialSearchBoxPresence() throws InterruptedException {
		checkPresence(MaterialSearch, WaitStrategy.VISIBLE, "Material is present");
		return true;
	}
	
	public boolean mBulkEditButtonPresence() {
		checkPresence(mBulkEditButton, WaitStrategy.VISIBLE, "Edit button is present");
		return true;	
	}
	
	public boolean mBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(mBulkEditDetailsButton, WaitStrategy.VISIBLE, "Edit details button is present");
		return true;	
	}
	
	public boolean mBulkEditDurationsButtonPresence() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(mBulkEditDurationButton, WaitStrategy.VISIBLE, "Edit details button is present");
		return true;	
	}
	
	public String clickMBulkEditDetails() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(mBulkEditDetailsButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Title is fetched");
	}
	
	public String clickMBulkEditDurations() throws InterruptedException {
		doClick(mBulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(mBulkEditDurationButton, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(2000);
		return fetchText(mBulkEditDetailsTitle, WaitStrategy.VISIBLE, "Title is fetched");
	}
	
	public void clickNotStartedMaterialsCheckbox() throws InterruptedException {
		doSelectCheckboxeswithConditions(materialStatus, allMaterialCheckbox,"Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void selectMaterialGridColumn(String columnName) throws InterruptedException {
		doClick(searchColumnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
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
		doClick(searchColumnsButton, WaitStrategy.VISIBLE, "Column section is clicked");
	}	
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialSpecification, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public void bulkEditMaterialSpecifications(String value) throws InterruptedException {
		doClick(bulkEditSpecification,WaitStrategy.VISIBLE, "Spec section is clicked");	
		doSelectFromDropdownList(specificationsList,value, WaitStrategy.VISIBLE, "Item selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(2000);
	}
	
	public Map<String, String> validateQuantity() throws InterruptedException {
		return doRetrieveValues(materialStatus, allMaterialCheckbox, materialId, materialQuantity, "Not Started", WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public void bulkEditMaterialQuantity(String quantity, String unit ) throws InterruptedException {
		doInput(bulkEditQuantity, quantity, WaitStrategy.VISIBLE, "Material Quantity Entered");
		doClick(bulkEditQuantityUnit,WaitStrategy.VISIBLE, "Field is clicked");
		doSelectFromMultipleLinks(quantityUnitList,unit, WaitStrategy.VISIBLE, "Item selected");
		Thread.sleep(1000);
		doMove(applyButton, WaitStrategy.VISIBLE);
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(2000);
	}
	
//************************************************************************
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
	



}