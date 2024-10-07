package com.product001.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.MaterialsPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SubmittalsPage;

import junit.framework.Assert;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
public final class MaterialsPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private MaterialsPageTest() {}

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
	public void verifyMBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		
		boolean flag = new MaterialsPage().mBulkEditButtonPresence();
		Assertions.assertThat(flag);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		
		boolean flag = new MaterialsPage().mBulkEditDetailsButtonPresence();
		Assertions.assertThat(flag);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		
		String text = new MaterialsPage().clickMBulkEditDetails();
		Assertions.assertThat(text).isEqualTo("BULK EDIT DETAILS");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditDurationsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		
		boolean flag = new MaterialsPage().mBulkEditDurationsButtonPresence();
		Assertions.assertThat(flag);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditDurationsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		
		String text = new MaterialsPage().clickMBulkEditDurations();
		Assertions.assertThat(text).isEqualTo("BULK EDIT DURATIONS");
	}
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION");
		Map<String,String> map1 = new MaterialsPage().validateSpecifications();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialSpecifications("83323 - OVERHEAD COILING DOORS");
		
		Map<String,String> map2 = new MaterialsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "83323 - OVERHEAD COILING DOORS";
			Assert.assertTrue(map2.containsKey(key) && map2.get(key).contains(value));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditQuantity(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().selectMaterialGridColumn("QUANTITY");
		Map<String,String> map1 = new MaterialsPage().validateQuantity();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialQuantity("10", "in");
		
		Map<String,String> map2 = new MaterialsPage().validateQuantity();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "10 in";
			Assert.assertTrue(map2.containsKey(key) && map2.get(key).contains(value));
		}		
	}
	
	/*@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditResponsibleContractor() throws InterruptedException {
		new LoginPage().enterUsername("ragini@constructivIQ.com").enterPassword("Mypassword@001").clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch("Demo_Project_07/15_4");
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().selectMaterialGridColumn("QUANTITY");
		Map<String,String> map1 = new MaterialsPage().validateQuantity();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialQuantity("10", "in");
		
		Map<String,String> map2 = new MaterialsPage().validateQuantity();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "10 in";
			Assert.assertTrue(map2.containsKey(key) && map2.get(key).contains(value));
		}		
	}*/
		
}