package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.testng.IAnnotationTransformer;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;
import org.testng.annotations.ITestAnnotation;

import com.product001.enums.WaitStrategy;
import com.product001.Constants.FrameworkConstants;
import com.product001.Listeners.RetryFailedTests;
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.DecodeUtils;
import com.product001.Utils.ExcelUtils;

public final class SubmittalsPage extends BasePage  {
	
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
	private final By specSection = By.xpath("//div[@class='ant-form-item-control-input-content']");
	private final By specList = By.xpath("//div[@class='ant-select-item-option-content']");
	private final By typeList = By.xpath("//div[@class='ant-form-item-control-input-content']");
	private final By applyButton = By.xpath("//span[contains(text(),'Apply')]");
	private final By statusFilter = By.xpath("//span[@class='ag-icon ag-icon-menu']/following::span[contains(text(),'STATUS')]");

	
	
	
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
		return doRetrieveSpecifications(pendingstatus, allCheckboxes, submittalId, specification, WaitStrategy.VISIBLE, "Checkbox selected");		
	}
	
	public void editSpecifications(String value) throws InterruptedException {
		doClick(specSection,WaitStrategy.VISIBLE, "Spec section is clicked");
		doSelectFromMultiple(specList,value, WaitStrategy.VISIBLE, "Item selected");
		doClick(applyButton,WaitStrategy.VISIBLE, "Apply is clicked");
		Thread.sleep(2000);
		pageRefresh();
		Thread.sleep(1000);
	}
	
	
	
	
	
	
	
	
	
	
	
	
//************************************************************************
	/*@Override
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
	
	implements IMethodInterceptor, IAnnotationTransformer*/


}