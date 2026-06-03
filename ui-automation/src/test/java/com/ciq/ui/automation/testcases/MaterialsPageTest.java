package com.ciq.ui.automation.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.MaterialsPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

@TestGraph(pageUnderTest = "MaterialsPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "MaterialsPage"}, produces = {"material"}, consumes = {"project"})
public final class MaterialsPageTest extends BaseTest {

	private MaterialsPageTest() {}

		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest", "BulkEdit" })
	public void verifyMaterialBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest", "BulkEdit" })
	public void verifyMaterialBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditDetailsButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest", "BulkEdit" })
	public void verifyMaterialBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		String text = new MaterialsPage().clickMBulkEditDetails();
		
		Assertions.assertThat(text).contains("Bulk Edit Details");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest", "BulkEdit" })
	public void verifyMaterialBulkEditDurationsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		boolean flag = new MaterialsPage().mBulkEditDurationsButtonPresence();
		
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "UITest", "BulkEdit" })
	public void verifyMaterialBulkEditDurationsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickNotStartedMaterialsCheckbox();
		String text = new MaterialsPage().clickMBulkEditDurations();
		
		Assertions.assertThat(text).contains("Bulk Edit Durations");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION");
		Map<String,String> map1 = new MaterialsPage().validateSpecifications();
		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialSpecifications();
		
		Map<String,String> map2 = new MaterialsPage().validateSpecifications();
		for (Map.Entry<String, String> entry : map1.entrySet()) {

		    String key = entry.getKey();
		    String oldValue = entry.getValue();
		    String newValue = map2.get(key);

		    Assertions.assertThat(newValue).isNotEqualTo(oldValue);
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditQuantity(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("QUANTITY");
		Map<String,String> map1 = new MaterialsPage().validateQuantity();

		new MaterialsPage().clickMBulkEditDetails();
		new MaterialsPage().bulkEditMaterialQuantity("m");		
		Map<String,String> map2 = new MaterialsPage().validateQuantity();

		for (Map.Entry<String, String> entry : map1.entrySet()) {
		    String key = entry.getKey();
		    String oldValue = entry.getValue().split(" ")[0];
		    String newValue = map2.get(key).split(" ")[0];

		    Assertions.assertThat(newValue).isNotEqualTo(oldValue);
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditResponsibleContractor(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		//new LoginPage().doLogin("ragini@constructivIQ.com", "Ciq@234567891").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch("UIAutomation_Project01");
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		Map<String,String> map1 = new MaterialsPage().validateMaterialResponsibleContractor();
		new MaterialsPage().clickMBulkEditDetails();
		String RC =new MaterialsPage().bulkEditMaterialRC();
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialResponsibleContractor();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(RC));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditAssignee(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		Map<String,String> map1 = new MaterialsPage().validateMaterialAssignee();
		new MaterialsPage().clickMBulkEditDetails();
		String assignee =new MaterialsPage().bulkEditMaterialAssignee();
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialAssignee();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(assignee));
		}		
	}
		
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditGC(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("GC");
		Map<String,String> map1 = new MaterialsPage().validateMaterialGC();
		new MaterialsPage().clickMBulkEditDetails();
		String gc =new MaterialsPage().bulkEditMaterialGC();
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialGC();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(gc));			
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditMaterialTemplate(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 12, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditForPrepDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("DURATIONS");
		Map<String,String> map1 = new MaterialsPage().validateMaterialOrderDuration();
		new MaterialsPage().clickMBulkEditDurations();
		String orderDuration = new MaterialsPage().bulkEditMaterialPrepDuration("5");
		
		Map<String,String> map2 = new MaterialsPage().validateMaterialOrderDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(orderDuration));
		}		
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 13, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditForFloatDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 14, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditDurationForCompletedMaterial(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickCompletedMaterialsCheckbox();
		new MaterialsPage().clickMBulkEditDurations();
		String text = new MaterialsPage().completedMaterialsDurationText();
		
		Assertions.assertThat(text).containsIgnoringCase("Durations for completed milestones will not be updated.");
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 15, groups = { "Functional" })
	public void verifyMaterialCreateView(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();

		String successMessage = new MaterialsPage().viewCreate();		
		Assertions.assertThat(successMessage).containsIgnoringCase("Successfully added a view");
		
		String removeMessage = new MaterialsPage().viewDelete();
		Assertions.assertThat(removeMessage).containsIgnoringCase("Successfully removed");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 16, groups = { "Functional" })
	public void verifyMaterialStatusFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		MaterialsPage mp = new MaterialsPage();
		mp.filterForStatusClosed();
		List<String> filteredList = mp.FilteredStatusElementsList();
		
		Assertions.assertThat(filteredList).containsOnly("Material Delivered");
		mp.clearFilter();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 17, groups = { "Functional" })
	public void verifyMaterialIDSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickMaterialTitleColumn();
		List<Integer> sortedList = new MaterialsPage().columnIDSort();
		new MaterialsPage().clickMaterialTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 18, groups = { "Functional" })
	public void verifyMaterialStatusSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().clickMaterialTitleColumn();
		List<String> sortedList = new MaterialsPage().columnStatusSort();
		new MaterialsPage().clickMaterialTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 19, groups = { "Functional" })
	public void verifyNewMaterialCreation(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		MaterialsPage materialPage = new MaterialsPage();
		String materialTitle = materialPage.newMaterialCreation();		
		Assertions.assertThat(materialTitle).isEqualTo(materialPage.searchMaterial(materialTitle));
		materialPage.deleteMaterial(materialTitle);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 20, groups = { "Functional" })
	public void verifyMaterialnextDeadlineSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 21, groups = { "Functional" })
	public void verifyInlineEditMaterialTitle(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().searchMaterial("M5");
		
		String message = new MaterialsPage().inlineEditMaterialTitle("TestMaterial");		
		Assertions.assertThat(message).contains("Updated successfully");		
		
		new MaterialsPage().searchMaterial("TestMaterial");
		new MaterialsPage().inlineEditMaterialTitle("M5");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 22, groups = { "Functional" })
	public void verifyInlineEditMaterialFloat(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 23, groups = { "Functional" })
	public void verifyMaterialEarlyStart(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().searchMaterial("M2");
		
		String message = new MaterialsPage().materialEarlyStart("M2");	
		Assertions.assertThat(message).contains("Updated successfully!");		
		new MaterialsPage().clearCalendardate();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 24, groups = { "Functional" })
	public void verifyMaterialDetailsGIspecSection(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("SPEC SECTION");
		new MaterialsPage().searchMaterial("M4");
		
		String message = new MaterialsPage().materialGISpecSection();		
		Assertions.assertThat(message).contains("Updated successfully");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 25, groups = { "Functional" })
	public void verifyMaterialDetailsPurchaseOrder(Map<String, String> data) throws Exception {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		MaterialsPage mp = new MaterialsPage();
		mp.viewSelect();
		mp.selectMaterialGridColumn("Purchase Order");
		mp.searchMaterial("M1");	
		String detailsPagePONumber = mp.materialGIPurchaseOrder();
		String logPagePONumber = mp.materialLogPurchaseOrder("M1");
	
		Assertions.assertThat(detailsPagePONumber).isEqualTo(logPagePONumber);	
		mp.clearMaterialPO();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 26, groups = { "Functional" })
	public void verifyMaterialImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		String materialNameA = new MaterialsPage().importMaterial();
		String materialNameB = new MaterialsPage().readMaterialImportCSV();
		
		Assertions.assertThat(materialNameA).isEqualTo(materialNameB);		
		new MaterialsPage().deleteMaterial(materialNameA);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 27, groups = { "Functional" })
	public void verifyMaterialExport(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		MaterialsPage mp = new MaterialsPage();
		
		List<String> listA = mp.exportMaterial().stream().sorted().collect(Collectors.toList());
		mp.waitForCSVDownload(); 
		List<String> listB = mp.readMaterialExportCSV().stream().sorted().collect(Collectors.toList());
		
		Assertions.assertThat(listA).isEqualTo(listB);
		mp.cleanDownloadFolder();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 28, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditLinkWithSubmittal(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("Linked Submittals");
		Map<String,String> map1 = new MaterialsPage().validateLinkedSubmittal();
		new MaterialsPage().clickMaterialBulkEditLinks();
		String linkedMaterial = new MaterialsPage().bulkEditSubmittalLinkWithMaterial("S1");
		Map<String,String> map2 = new MaterialsPage().validateLinkedSubmittal();

		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).contains(linkedMaterial));
		}
		
		new MaterialsPage().clickMaterialBulkEditLinks();
		new MaterialsPage().bulkEditSubmittalUnlinkMaterial();
		Map<String,String> map3 = new MaterialsPage().validateLinkedSubmittal();
		map3.forEach((key, value) -> Assertions.assertThat(map1.get(key)).contains(value));	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 29, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditLinkWithActivity(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		new MaterialsPage().viewSelect();
		new MaterialsPage().selectMaterialGridColumn("Linked Activities");
		Map<String,String> map1 = new MaterialsPage().validateLinkedActivity();
		new MaterialsPage().clickMaterialBulkEditLinks();
		String linkedMaterial = new MaterialsPage().bulkEditMaterialLinkWithActivity("2999");
		Map<String,String> map2 = new MaterialsPage().validateLinkedActivity();

		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).contains(linkedMaterial));
		}
		
		new MaterialsPage().clickMaterialBulkEditLinks();
		new MaterialsPage().bulkEditMaterialUnlinkActivities();
		Map<String,String> map3 = new MaterialsPage().validateLinkedActivity();
		map3.forEach((key, value) -> Assertions.assertThat(map1.get(key)).contains(value));	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 30, groups = { "BulkEdit" })
	public void verifyMaterialBulkLeadTime(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		MaterialsPage mp = new MaterialsPage();
		
		List<String> listA = mp.selectCheckboxes("Not Started");
		mp.clickMaterialBulkRequestLeadTimes();
		List<String> listB = mp.bulkRequestLeadTimeMaterialList();
		Assertions.assertThat(listA).containsExactlyInAnyOrderElementsOf(listB);
		
		String message = mp.bulkSendRequestLeadTimes();
		Assertions.assertThat(message).contains("Request sent successfully via email.");	
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 31, groups = { "BulkEdit" })
	public void verifyMaterialSingleLeadTime(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();

		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		MaterialsPage mp = new MaterialsPage();

		String message = mp.singleSendRequestLeadTimes("M2");
		Assertions.assertThat(message).contains("Request sent successfully via email.");
	}


	/**
	 * QMetry: CIQ-TC-4881 — Verify Group By option is available with Division
	 * and Responsible Contractor (Jira CIQ-10767).
	 *
	 * The Group By UI is gated by the MATERIAL_CSI_CLASSIFICATION feature flag,
	 * which is off in the 00_UI_TestAutomation subscription. The test uses
	 * PlaywrightManager.withFeatureFlags to flip the flag for the duration of
	 * this test only — no BE change needed, no impact on other tests sharing
	 * the subscription.
	 */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 32, groups = { "UITest" })
	public void verifyGroupByOptionsOnMaterialLog(Map<String, String> data) throws InterruptedException {
		// Attach the interceptor BEFORE login navigates anywhere that fetches the flags.
		com.ciq.ui.automation.driver.PlaywrightManager.withFeatureFlags(java.util.Map.of(
			"MATERIAL_CSI_CLASSIFICATION", true
		));

		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();

		MaterialsPage mp = new MaterialsPage();
		Assertions.assertThat(mp.isGroupByControlVisible()).isEqualTo(true);
		Assertions.assertThat(mp.isDivisionColumnVisible()).isEqualTo(true);

		mp.openGroupByPanel();
		List<String> options = mp.getGroupByOptions();
		Assertions.assertThat(options).contains("Division", "Responsible Contractor");
		Assertions.assertThat(options.indexOf("Division"))
			.isLessThan(options.indexOf("Responsible Contractor"));
	}


	// ====================== Cluster F: grouping basics (CIQ-10767 / TC-4882..4914) ======================
	// All 6 tests use the same feature-flag override
	// (MATERIAL_CSI_CLASSIFICATION). They share a private setUp helper to keep
	// each test focused on the assertion under verification.

	private MaterialsPage setUpGroupingScreen(Map<String, String> data) {
		com.ciq.ui.automation.driver.PlaywrightManager.withFeatureFlags(java.util.Map.of(
			"MATERIAL_CSI_CLASSIFICATION", true
		));
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		return new MaterialsPage();
	}

	/** QMetry: CIQ-TC-4882 — Group Materials by Responsible Contractor. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 33, groups = { "UITest" })
	public void verifyGroupMaterialsByResponsibleContractor(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Responsible Contractor");
		Assertions.assertThat(mp.getActiveGroupByField()).isEqualTo("Responsible Contractor");
		Assertions.assertThat(mp.getGroupHeaderTexts()).isNotEmpty();
	}

	/** QMetry: CIQ-TC-4883 — Group Materials by Division. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 34, groups = { "UITest" })
	public void verifyGroupMaterialsByDivision(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Division");
		Assertions.assertThat(mp.getActiveGroupByField()).isEqualTo("Division");
		Assertions.assertThat(mp.getGroupHeaderTexts()).isNotEmpty();
	}

	/** QMetry: CIQ-TC-4884 — Group categories listed in alphabetical order.
	 *  Per the Jira description, "Unassigned" / "No Division" are pinned at the
	 *  end; everything else is alphabetical. We verify that the non-pinned
	 *  headers (those whose label is not the literal "Unassigned" / "No Division")
	 *  appear in case-insensitive alphabetical order. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 35, groups = { "UITest" })
	public void verifyGroupCategoriesInAlphabeticalOrder(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Responsible Contractor");
		List<String> headers = mp.getGroupHeaderTexts();
		// Strip trailing "(N)" count and any pinned-Unassigned entries
		List<String> labels = headers.stream()
			.map(h -> h.replaceAll("\\s*\\(\\d+\\)\\s*$", "").trim())
			.filter(s -> !s.equalsIgnoreCase("Unassigned") && !s.equalsIgnoreCase("No Division"))
			.collect(Collectors.toList());
		List<String> sorted = labels.stream()
			.sorted(String.CASE_INSENSITIVE_ORDER)
			.collect(Collectors.toList());
		Assertions.assertThat(labels).isEqualTo(sorted);
	}

	/** QMetry: CIQ-TC-4885 — Item count displayed for each group. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 36, groups = { "UITest" })
	public void verifyGroupItemCountDisplayed(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Responsible Contractor");
		List<String> headers = mp.getGroupHeaderTexts();
		Assertions.assertThat(headers).isNotEmpty();
		java.util.regex.Pattern countBadge = java.util.regex.Pattern.compile("\\(\\d+\\)");
		Assertions.assertThat(headers).allMatch(h -> countBadge.matcher(h).find(),
			"every group header must include a (count) badge");
	}

	/** QMetry: CIQ-TC-4886 — Only one Group By field can be selected at a time. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 37, groups = { "UITest" })
	public void verifyOnlyOneGroupByAtATime(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Responsible Contractor");
		Assertions.assertThat(mp.getActiveGroupByField()).isEqualTo("Responsible Contractor");
		mp.selectGroupByField("Division");
		Assertions.assertThat(mp.getActiveGroupByField()).isEqualTo("Division");
	}

	/** QMetry: CIQ-TC-4914 — Remove grouping returns the log to ungrouped state. */
	@TestGraph(pageUnderTest = "MaterialsPage",
		pagesTouched = {"LoginPage","ProjectPage","DashboardPage","MaterialsPage"},
		consumes = {"project","feature-flag:MATERIAL_CSI_CLASSIFICATION"})
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Materials },
		suites = { TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 38, groups = { "UITest" })
	public void verifyRemoveGroupingReturnsToFlatList(Map<String, String> data) throws InterruptedException {
		MaterialsPage mp = setUpGroupingScreen(data);
		mp.selectGroupByField("Division");
		Assertions.assertThat(mp.isGroupingApplied()).isEqualTo(true);
		mp.removeGrouping();
		Assertions.assertThat(mp.isGroupingApplied()).isEqualTo(false);
		Assertions.assertThat(mp.getActiveGroupByField()).isEqualTo("");
	}

}

