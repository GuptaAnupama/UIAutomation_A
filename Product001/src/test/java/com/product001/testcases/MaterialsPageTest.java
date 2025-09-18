package com.product001.testcases;

import java.awt.AWTException;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.annotations.Test;

import com.product001.Driver.DriverManager;
import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.MaterialsPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SubmittalsPage;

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
	@Test(priority = 1, groups = { "UITest", "BulkEdit" })
	public void verifyMBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "UITest", "BulkEdit" })
	public void verifyMBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditDetailsButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "UITest", "BulkEdit" })
	public void verifyMBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		String text = new MaterialsPage().clickMBulkEditDetails();
		
		Assertions.assertThat(text).contains("Bulk Edit Details");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "UITest", "BulkEdit" })
	public void verifyMBulkEditDurationsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditDurationsButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "UITest", "BulkEdit" })
	public void verifyMBulkEditDurationsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		String text = new MaterialsPage().clickMBulkEditDurations();
		
		Assertions.assertThat(text).contains("Bulk Edit Durations");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "BulkEdit" })
	public void verifyMBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION");
		Map<String,String> map1 = new MaterialsPage().validateSpecifications();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialSpecifications();
		
		Map<String,String> map2 = new MaterialsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "83323 - OVERHEAD COILING DOORS";
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(value));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "BulkEdit" })
	public void verifyMBulkEditQuantity(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("QUANTITY");
		Map<String,String> map1 = new MaterialsPage().validateQuantity();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialQuantity("10", "in");
		
		Map<String,String> map2 = new MaterialsPage().validateQuantity();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			String value= "10 sq in";
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(value));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 8, groups = { "BulkEdit" })
	public void verifyMBulkEditResponsibleContractor(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		Map<String,String> map1 = new MaterialsPage().validateResponsibleContractor();
		new MaterialsPage().clickMBulkEditDetails();
		String RC =new MaterialsPage().bulkEditMaterialRC();
		
		Map<String,String> map2 = new MaterialsPage().validateResponsibleContractor();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(RC));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 9, groups = { "BulkEdit" })
	public void verifyMBulkEditAssignee(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		Map<String,String> map1 = new MaterialsPage().validateAssignee();
		new MaterialsPage().clickMBulkEditDetails();
		String assignee =new MaterialsPage().bulkEditMaterialAssignee();
		
		Map<String,String> map2 = new MaterialsPage().validateAssignee();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(assignee));
		}		
	}
		
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 10, groups = { "BulkEdit" })
	public void verifyMBulkEditGC(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("GC");
		Map<String,String> map1 = new MaterialsPage().validateGC();
		new MaterialsPage().clickMBulkEditDetails();
		String gc =new MaterialsPage().bulkEditMaterialGC();
		
		Map<String,String> map2 = new MaterialsPage().validateGC();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(gc));			
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 11, groups = { "BulkEdit" })
	public void verifyMBulkEditMaterialTemplate(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("MATERIAL TEMPLATE");
		Map<String,String> map1 = new MaterialsPage().validateMaterialTemplate();
		new MaterialsPage().clickMBulkEditDetails();
		String template = new MaterialsPage().bulkEditMaterialTemplate();
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialTemplate();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(template));
		}		
	}
	
	
	/*@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyMBulkEditCompletedMaterials() throws InterruptedException {
		new LoginPage().enterUsername("ragini@constructivIQ.com").enterPassword("Mypassword@001").clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch("AutomationProject-002");
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickCompletedMaterialsCheckbox();
		new MaterialsPage().clickMBulkEditDetails();
		boolean flag = new MaterialsPage().checkMaterialTemplatePresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}*/
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 12, groups = { "BulkEdit" })
	public void verifyMBulkEditForMaterialPrepDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("DURATIONS");
		Map<String,String> map1 = new MaterialsPage().validateMaterialPrepDuration();
		new MaterialsPage().clickMBulkEditDurations();
		String orderDuration = new MaterialsPage().bulkEditMaterialPrepDuration("5");
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialPrepDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(orderDuration));
		}		
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 13, groups = { "BulkEdit" })
	public void verifyMBulkEditForMaterialFloatDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("PLANNED FLOAT");
		Map<String,String> map1 = new MaterialsPage().validateMaterialFloatDuration();
		new MaterialsPage().clickMBulkEditDurations();
		String floatDuration = new MaterialsPage().bulkEditMaterialFloatDuration("5");
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialFloatDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(floatDuration));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 14, groups = { "BulkEdit" })
	public void verifyMBulkEditDurationForCompletedMaterial(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickCompletedMaterialsCheckbox();
		new MaterialsPage().clickMBulkEditDurations();
		String text = new MaterialsPage().completedMaterialsDurationText();
		
		Assertions.assertThat(text).containsIgnoringCase("Durations for completed milestones will not be updated.");
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 15, groups = { "Functional" })
	public void verifyMViewSelection(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		String message = new MaterialsPage().viewCreate();
		new MaterialsPage().viewDelete();
		
		Assertions.assertThat(message).contains("Successfully added a view");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 16, groups = { "Functional" })
	public void verifyMStatusFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().filterForStatusClosed();
		List<String> filteredList = new MaterialsPage().FilteredStatusElementsList();
		new MaterialsPage().clearFilter();
		
		Assertions.assertThat(filteredList).containsOnly("Material Delivered");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 17, groups = { "Functional" })
	public void verifyMIDSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickMaterialTitleColumn();
		List<Integer> sortedList = new MaterialsPage().columnIDSort();
		new MaterialsPage().clickMaterialTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 18, groups = { "Functional" })
	public void verifyMStatusSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickMaterialTitleColumn();
		List<String> sortedList = new MaterialsPage().columnStatusSort();
		new MaterialsPage().clickMaterialTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 19, groups = { "Functional" })
	public void verifyNewMaterialCreation(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		MaterialsPage materialPage = new MaterialsPage();
		String materialTitle = materialPage.newMaterialCreation();		
		Assertions.assertThat(materialTitle).isEqualTo(materialPage.searchMaterial(materialTitle));
		materialPage.deleteMaterial(materialTitle);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 20, groups = { "Functional" })
	public void verifyMnextDeadlineSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		MaterialsPage mp = new MaterialsPage();
		mp.viewSelect();
		mp.selectMaterialGridColumn("NEXT DEADLINE");
		mp.clickMaterialTitleColumn();
		mp.filterForStatusOpen();
		List<LocalDate> sortedList = mp.nextDeadlineSort();
		mp.clearFilter();
		mp.clickMaterialTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 21, groups = { "Functional" })
	public void verifyInlineEditMaterialTitle(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().searchMaterial("M1");
		
		String message = new MaterialsPage().inlineEditMaterialTitle("TestMaterial");		
		Assertions.assertThat(message).contains("Updated successfully");		
		
		new MaterialsPage().searchMaterial("TestMaterial");
		new MaterialsPage().inlineEditMaterialTitle("M1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 22, groups = { "Functional" })
	public void verifyInlineEditMaterialFloat(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("MATERIAL PLANNED FLOAT");
		new MaterialsPage().searchMaterial("M1");
		
		String message = new MaterialsPage().inlineEditMaterialFloat("10");
		Assertions.assertThat(message).contains("Updated successfully");
		
		new MaterialsPage().searchMaterial("M1");
		new MaterialsPage().inlineEditMaterialFloat("5");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 23, groups = { "Functional" })
	public void verifyMaterialEarlyStart(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().searchMaterial("M1");
		
		String message = new MaterialsPage().materialEarlyStart("M1");	
		Assertions.assertThat(message).contains("Updated successfully!");		
		new MaterialsPage().clearCalendardate();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 24, groups = { "Functional" })
	public void verifyMaterialDetailsGIspecSection(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION");
		new MaterialsPage().searchMaterial("M4");
		
		String message = new MaterialsPage().materialSpecSection();		
		Assertions.assertThat(message).contains("Updated successfully");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 25, groups = { "Functional" })
	public void verifyMaterialDetailsPurchaseOrder(Map<String, String> data) throws Exception {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("Purchase Order");
		new MaterialsPage().searchMaterial("M4");
		
		String detailsPagePONumber = new MaterialsPage().materialGIPurchaseOrder();
		String logPagePONumber = new MaterialsPage().materialLogPurchaseOrder("M4");
	
		Assertions.assertThat(detailsPagePONumber).isEqualTo(logPagePONumber);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 26, groups = { "Functional" })
	public void verifyMaterialImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		String materialNameA = new MaterialsPage().importMaterial();
		String materialNameB = new MaterialsPage().readMaterialImportCSV();
		
		Assertions.assertThat(materialNameA).isEqualTo(materialNameB);		
		new MaterialsPage().deleteMaterial(materialNameA);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 27, groups = { "Functional" })
	public void verifyMaterialExport(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		MaterialsPage mp = new MaterialsPage();
		
		List<String> listA = mp.exportMaterial().stream().sorted().collect(Collectors.toList());
		List<String> listB = mp.readMaterialExportCSV().stream().sorted().collect(Collectors.toList());
		
		Assertions.assertThat(listA).isEqualTo(listB);
		mp.cleanDownloadFolder();
	}
	
}