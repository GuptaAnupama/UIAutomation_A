package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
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
import com.product001.Utils.DecodeUtils;
import com.product001.Utils.ExcelUtils;

public final class SubmittalsPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {
	
	private final By submittalSearchBox = By.xpath("//input[@placeholder='Search Submittals']");
	private final By checkboxID = By.xpath("//span[contains(text(),'ID')]/preceding::input[@type='checkbox']");
	private final By allCheckboxes = By.xpath("//input[contains(@aria-label,'Press Space')]");
	private final By bulkEditButton = By.xpath("//button[@title='Bulk Edit']");
	private final By bulkEditDetails = By.xpath("//span[contains(text(),'Bulk Edit Details')]");
	private final By titleBulkEditDetails = By.xpath("//div[@class='ant-modal-title']");
	private final By pendingstatus = By.xpath("//div[@class='grow truncate status-col']");
	private final By submittalId = By.xpath("//a[@class='gridIdLink']");
	private final By specification = By.xpath("//div[@class='w-full max-w-full truncate']");
	private final By type = By.xpath("//div[@class='grow truncate text-left']");
	private final By responsibleContractor = By.xpath("//div[@class='grow truncate']");
	private final By submitter = By.xpath("//div[@col-id='submitter']//div[@class='grow']//p[@class='colFirstValue']");
	private final By specSection = By.xpath("//label[@title='SPEC SECTION']//following::div[3]");
	private final By typeSection = By.xpath("//label[@title='TYPE']//following::div[1]");
	private final By rcSection = By.xpath("//label[@title='RESPONSIBLE CONTRACTOR']//following::div[3]");
	private final By submitterSection = By.xpath("//label[@title='SUBMITTER']//following::div[3]");
	private final By submitterLabel = By.xpath("//label[@title='SUBMITTER']//following::span[@class='ant-select-selection-item'][1]//div[1]");
	private final By specList = By.xpath("//div[contains(@class,'ant-select-item-option-content')]");
	private final By typeList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By rcList = By.xpath("//div[contains(@class,'ant-select-item')]//child::div[1]");
	private final By submitterList = By.xpath("//div[contains(@class,'ant-select-item-option')]//child::div[@class='ant-select-item-option-content']//child::div[1]");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By statusFilter = By.xpath("//span[@class='ag-icon ag-icon-menu']/following::span[contains(text(),'STATUS')]");
	private final By columnsButton = By.xpath("//button[@class='ag-side-button-button']");
	private final By searchColumnCheckboxes = By.xpath("//input[@placeholder='Search...']");
	private final By columnLabels = By.xpath("//span[@class='ag-column-select-column-label']");
	private final By columnCheckboxes = By.xpath("//span[contains(@class,'ag-column-select-column-drag-handle')]//following::input[@type='checkbox']");
	private final By headerCheckbox = By.xpath("//div[@ref='eSelect']//input");
	private final By allColumnSelect = By.xpath("//input[@aria-label='Toggle Select All Columns']");
	
	
	public boolean checkSubmittalSearchBoxPresence() throws InterruptedException {
		checkPresence(submittalSearchBox, WaitStrategy.VISIBLE, "Submittal is present");
		return true;
	}
	
	public void clickCheckbox() throws InterruptedException {
		doSelectCheckboxeswithCondition(pendingstatus, allCheckboxes, WaitStrategy.VISIBLE, "Checkbox selected");
	}
	
	public boolean sBulkEditButtonPresence() {
		checkPresence(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is present");
		return true;	
	}
	
	public boolean sBulkEditDetailsButtonPresence() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Click Edit button");
		Thread.sleep(1000);
		checkPresence(bulkEditDetails, WaitStrategy.VISIBLE, "Edit details button is present");
		return true;	
	}
	
	public String clickSBulkEditDetails() throws InterruptedException {
		doClick(bulkEditButton, WaitStrategy.VISIBLE, "Edit button is clicked");
		doClick(bulkEditDetails, WaitStrategy.VISIBLE, "Bulk Edit Details button is clicked");
		Thread.sleep(1000);
		return fetchText(titleBulkEditDetails, WaitStrategy.VISIBLE, "Title is fetched");
	}
	
	public Map<String, String> validateSpecifications() throws InterruptedException {
		return doRetrieveValues(pendingstatus, allCheckboxes, submittalId, specification, WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalType() throws InterruptedException {
		return doRetrieveValues(pendingstatus, allCheckboxes, submittalId, type, WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmittalRC() throws InterruptedException {
		return doRetrieveValues(pendingstatus, allCheckboxes, submittalId, responsibleContractor, WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public Map<String, String> validateSubmitter() throws InterruptedException {
		return doRetrieveValues(pendingstatus, allCheckboxes, submittalId, submitter, WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	
	public void editSpecifications(String value) throws InterruptedException {
		doClick(specSection,WaitStrategy.VISIBLE, "Spec section is clicked");
		doSelectFromMultiple(specList,value, WaitStrategy.VISIBLE, "Item selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(1000);
		pageRefresh();
		Thread.sleep(1000);
	}
	
	public void editTypes(String value) throws InterruptedException {
		doClick(typeSection,WaitStrategy.VISIBLE, "Type section is clicked");
		Thread.sleep(1000);
		doSelectFromMultiple(typeList,value, WaitStrategy.VISIBLE, "Item selected");
		Thread.sleep(1000);
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(2000);
		pageRefresh();
		Thread.sleep(1000);
	}
	
	public String editRC() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(rcSection).getText();
		Thread.sleep(1000);
		doClick(rcSection,WaitStrategy.VISIBLE, "RC section is clicked");	
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(rcList);
		String selectedOption = "";
			for(WebElement elm : options) {
				Thread.sleep(1000);
				if(!(elm.getText().contains(value))) {
					Thread.sleep(1000);
					elm.click();
					selectedOption = elm.getText();
					break;
				}
		}	
			DriverManager.getDriver().findElement(applyButton).click();
			pageRefresh();
			Thread.sleep(1000);
			return selectedOption;
	}
	
	public String editSubmitter() throws InterruptedException {
		String value = DriverManager.getDriver().findElement(submitterSection).getText();
		Thread.sleep(1000);
		doClick(submitterSection,WaitStrategy.VISIBLE, "Submitter section is clicked");		
		Thread.sleep(1000);
		List<WebElement> options = DriverManager.getDriver().findElements(submitterList);
		String selectedOption = "";
			for(WebElement elm : options) {
				Thread.sleep(1000);
				if(!(elm.getText().contains(value))) {
					Thread.sleep(1000);
					elm.click();
					selectedOption = elm.getText();
					break;
				}

				else {
					Thread.sleep(1000);
					elm.click();
					selectedOption = elm.getText();
					break;				
				}
		}	
			DriverManager.getDriver().findElement(applyButton).click();
			pageRefresh();
			Thread.sleep(1000);
			return selectedOption;
	}
	
	
	
	
	public void viewSelection(String columnName) throws InterruptedException {
		doClick(columnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
		Thread.sleep(1000);
		WebElement allcheckbox = DriverManager.getDriver().findElement(allColumnSelect);
		for(int i=0;i<2;i++) {
			allcheckbox.click();
			/*if(allcheckbox.isSelected()) {
				Thread.sleep(1000);
				allcheckbox.click();	
				}*/
			}
		doInput(searchColumnCheckboxes, columnName, WaitStrategy.VISIBLE, "Column name searched");
		WebElement checkbox = DriverManager.getDriver().findElement(columnCheckboxes);
			if(!(checkbox.isSelected())) {
				Thread.sleep(1000);
				DriverManager.getDriver().findElement(headerCheckbox).click();
			}
		doClick(columnsButton,WaitStrategy.VISIBLE, "Column section is clicked");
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