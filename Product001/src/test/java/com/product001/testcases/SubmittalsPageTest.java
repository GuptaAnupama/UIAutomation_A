package com.product001.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SubmittalsPage;

import junit.framework.Assert;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
public final class SubmittalsPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private SubmittalsPageTest() {}

	/**
	 * Test Name mentioned here should match the column name "TestName" in excel sheet.
	 * This is mandatory to run this test. Otherwise it will be ignored.
	 * The match has to be there in both of the RUNMANAGER and DATA sheet
	 * Set the authors who have the created the test which will be logged to the reports
	 * Set the category which this particular test case belongs to
	 * 
	 * @param data HashMap containing all the values of test data needed to run the tests
	 * @throws InterruptedException 
	 */
	
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifySBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditButtonPresence();
		Assertions.assertThat(flag);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifySBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditDetailsButtonPresence();
		Assertions.assertThat(flag);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifySBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickCheckbox();
		
		String text = new SubmittalsPage().clickSBulkEditDetails();
		Assertions.assertThat(text).isEqualTo("BULK EDIT DETAILS");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifySBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		Map<String,String> map1 = new SubmittalsPage().validateSpecifications();
		new SubmittalsPage().clickSBulkEditDetails();
		new SubmittalsPage().editSpecifications("83323 - OVERHEAD COILING DOORS");
		Map<String,String> map2 = new SubmittalsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "83323 - OVERHEAD COILING DOORS";
			Assert.assertTrue(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(value));
		}		
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifySBulkEditType(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		Map<String,String> map1 = new SubmittalsPage().validateSpecifications();
		new SubmittalsPage().clickSBulkEditDetails();
		new SubmittalsPage().editSpecifications("83323 - OVERHEAD COILING DOORS");
		Map<String,String> map2 = new SubmittalsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "83323 - OVERHEAD COILING DOORS";
			Assert.assertTrue(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(value));
		}		
	}
	
	
	
	
	
}