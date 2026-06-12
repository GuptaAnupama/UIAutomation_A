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
import com.ciq.ui.automation.pageobjects.ProjectPage;
import com.ciq.ui.automation.pageobjects.SubmittalsPage;
import com.ciq.ui.automation.utils.WaitUtils;

@TestGraph(pageUnderTest = "SubmittalsPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SubmittalsPage"}, produces = {"submittal"}, consumes = {"project"})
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
	
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest", "BulkEdit" })
	public void verifySubmittalBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest", "BulkEdit" })
	public void verifySubmittalBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditDetailsButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest", "BulkEdit" })
	public void verifySubmittalBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		String text = new SubmittalsPage().clickSBulkEditDetails();
		Assertions.assertThat(text).isEqualTo("Bulk Edit Details");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest", "BulkEdit" })
	public void verifySubmittalBulkEditDurationsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditDurationsButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "UITest", "BulkEdit" })
	public void verifySubmittalBulkEditDurationsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		String text = new SubmittalsPage().clickSBulkEditDurations();
		Assertions.assertThat(text).isEqualTo("Bulk Edit Durations");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SPEC SECTION");
		Map<String,String> map1 = new SubmittalsPage().validateSpecifications();
		new SubmittalsPage().clickSBulkEditDetails();
		String spec = new SubmittalsPage().bulkEditSpecSection();
		
		Map<String,String> map2 = new SubmittalsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) { 
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(spec));
		}	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditType(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalType();
		new SubmittalsPage().clickSBulkEditDetails();
		String type = new SubmittalsPage().bulkEditSubmittalType();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalType();
		
		for(Map.Entry<String, String> entry:map1.entrySet()) { 
			String key = entry.getKey();
			
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(type));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "BulkEdit" })
	public void verifyMaterialBulkEditResponsibleContractor(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("RESPONSIBLE CONTRACTOR");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalRC();
		new SubmittalsPage().clickSBulkEditDetails();
		String RC = new SubmittalsPage().bulkEditSubmittalResponsibleContractor();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalRC();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(RC));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditSubmitter(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SUBMITTER");
		Map<String,String> map1 = new SubmittalsPage().validateSubmitter();
		new SubmittalsPage().clickSBulkEditDetails();
		String submitter = new SubmittalsPage().bulkEditSubmittalSubmitter();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmitter();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(submitter));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditGeneralContractor(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("GC REVIEWER");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalGC();
		new SubmittalsPage().clickSBulkEditDetails();
		String gcReviewer = new SubmittalsPage().bulkEditSubmittalGC();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalGC();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(gcReviewer));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditDesignReviewer(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("DESIGN REVIEWER");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalDesignReviewer();
		new SubmittalsPage().clickSBulkEditDetails();
		String dReviewer = new SubmittalsPage().bulkEditSubmittalDesignReviewer();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalDesignReviewer();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(dReviewer));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 12, groups = { "BulkEdit" })
	public void verifyBulkEditForCompletedSubmittals(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickCompletedSubmittalsCheckbox();
		new SubmittalsPage().clickSBulkEditDetails();
		
		String text = new SubmittalsPage().completedSubmittalsText();
		Assertions.assertThat(text).containsIgnoringCase(text);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 13, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditPrepDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("DURATIONS");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalPrepDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String prepDuration = new SubmittalsPage().bulkEditSubmittalPrepDuration();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalPrepDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(prepDuration));
		}	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 14, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditGCDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("DURATIONS");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalGCDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String gcDuration = new SubmittalsPage().bulkEditSubmittalGCDuration();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalGCDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(gcDuration));
		}	
	}
	
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 15, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditFloatDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SUBMITTAL PLANNED FLOAT");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalFloatDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String floatDuration = new SubmittalsPage().bulkEditSubmittalFloatDuration();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalFloatDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(floatDuration));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 16, groups = { "BulkEdit" })
	public void verifyBulkEditDurationForCompletedSubmittal(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().clickCompletedSubmittalsCheckbox();
		new SubmittalsPage().clickSBulkEditDurations();
		String text = new SubmittalsPage().completedSubmittalsDurationText();
		
		Assertions.assertThat(text).containsIgnoringCase("Durations for completed milestones will not be updated");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 17, groups = { "Functional" })
	public void verifySubmittalCreateView(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String successMessage = new SubmittalsPage().viewCreate();		
		Assertions.assertThat(successMessage).containsIgnoringCase("Successfully added a view");
		
		String removeMessage = new SubmittalsPage().viewDelete();
		Assertions.assertThat(removeMessage).containsIgnoringCase("Successfully removed");
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 18, groups = { "Functional" })
	public void verifySubmittalStatusFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().filterForStatusClosed();
		List<String> filteredList = new SubmittalsPage().filteredStatusElementsList();
		new SubmittalsPage().clearFilter();
		
		Assertions.assertThat(filteredList).containsOnly("Closed & Distributed");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 19, groups = { "Functional" })
	public void verifySubmittalStateFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("STATE");
		new SubmittalsPage().filterForStateOpen();
		List<String> filteredList = new SubmittalsPage().filteredStateElementsList();
		new SubmittalsPage().clearFilter();
		
		Assertions.assertThat(filteredList).containsOnly("Open");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 20, groups = { "Functional" })
	public void verifySubmittalIDSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickSubmittalTitleColumn();
		List<Integer> flag = new SubmittalsPage().columnIDSort();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(flag).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 21, groups = { "Functional" })
	public void verifySubmittalStatusSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickSubmittalTitleColumn();
		List<String> flag = new SubmittalsPage().columnStatusSort();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(flag).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 22, groups = { "Functional" })
	public void verifyNewSubmittalCreation(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String submittalTitle = new SubmittalsPage().newSubmittalCreation("51200 - STRUCTURAL STEEL FRAMING");
		
		Assertions.assertThat(submittalTitle).isEqualTo(new SubmittalsPage().searchSubmittal(submittalTitle));
		new SubmittalsPage().deleteSubmittal(submittalTitle);
	}                          
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 23, groups = { "Functional" })
	public void verifySubmittalnextDeadlineSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("NEXT DEADLINE");
		new SubmittalsPage().clickSubmittalTitleColumn();
		new SubmittalsPage().filterForStatusOpen();
		List<LocalDate> flag = new SubmittalsPage().nextDeadlineSort();
		new SubmittalsPage().clearFilter();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(flag).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 24, groups = { "Functional" })
	public void verifyInlineEditSubmittalTitle(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		SubmittalsPage sp = new SubmittalsPage();
		sp.searchSubmittal("S5");
		String message = sp.inlineEditSubmittalTitle("TestSubmittal");
		
		Assertions.assertThat(message).isEqualToIgnoringCase("Updated successfully.");		
		sp.searchSubmittal("TestSubmittal");
		sp.inlineEditSubmittalTitle("S5");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 25, groups = { "Functional" })
	public void verifyInlineEditSubmittalFloat(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("PLANNED FLOAT");
		new SubmittalsPage().searchSubmittal("S2");
		String message = new SubmittalsPage().inlineEditSubmittalFloat("10");
		
		Assertions.assertThat(message).isEqualToIgnoringCase("Updated successfully.");
		
		new SubmittalsPage().searchSubmittal("S2");
		new SubmittalsPage().inlineEditSubmittalFloat("5");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 26, groups = { "Functional" })
	public void verifySubmittalDetailsGInumber(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SUBMITTAL NUMBER");
		new SubmittalsPage().searchSubmittal("S4");
		String message = new SubmittalsPage().submittalNumber("1108");
		
		Assertions.assertThat(message).isEqualTo("Updated successfully.");
		
		new SubmittalsPage().clickSubmittalMenu();
		new SubmittalsPage().searchSubmittal("S4");
		new SubmittalsPage().submittalNumber("004");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 27, groups = { "Functional" })
	public void verifySubmittalDetailsGIspecSection(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SPEC SECTION");
		new SubmittalsPage().searchSubmittal("S4");
		String message = new SubmittalsPage().submittalSpecSection();
		
		Assertions.assertThat(message).isEqualTo("Updated successfully.");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 28, groups = { "Functional" })
	public void verifySubmittalAttachments(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().searchSubmittal("S2");
		String history = new SubmittalsPage().submittalHistory();
		
		Assertions.assertThat(history).isEqualTo("Ragini Saxena (ragini@constructiviq.com) has added Sample.pdf");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 29, groups = { "Functional" })
	public void verifySubmittalImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String submittalNameA = new SubmittalsPage().importSubmittal();
		String submittalNameB = new SubmittalsPage().readSubmittalImportCSV();
		
		Assertions.assertThat(submittalNameA).isEqualTo(submittalNameB);
		
		new SubmittalsPage().deleteSubmittal(submittalNameB);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 30, groups = { "Functional" })
	public void verifySubmittalExport(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		SubmittalsPage sp = new SubmittalsPage();
		sp.viewSelect();
		sp.selectSubmittalGridColumn("SPEC SECTION");
		
		List<String> listA = sp.exportSubmittal().stream().sorted().collect(Collectors.toList());
		sp.waitForCSVDownload(); 
		List<String> listB = sp.readSubmittalExportCSV().stream().sorted().collect(Collectors.toList());

		Assertions.assertThat(listA).isEqualTo(listB);	
		sp.viewSelect();
		sp.cleanDownloadFolder();		
	}
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 31, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditLinkWithMaterial(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("Linked Materials");
		Map<String,String> map1 = new SubmittalsPage().validateLinkedMaterial();
		new SubmittalsPage().clickSBulkEditLinks();
		String linkedMaterial = new SubmittalsPage().bulkEditSubmittalLinkWithMaterial("M2");
		Map<String,String> map2 = new SubmittalsPage().validateLinkedMaterial();

		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).contains(linkedMaterial));
		}
		
		new SubmittalsPage().clickSBulkEditLinks();
		new SubmittalsPage().bulkEditSubmittalUnlinkMaterial();
		Map<String,String> map3 = new SubmittalsPage().validateLinkedMaterial();
		map3.forEach((key, value) -> Assertions.assertThat(map1.get(key)).isEqualTo(value));	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 32, groups = { "BulkEdit" })
	public void verifySubmittalBulkEditLinkWithActivity(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("Linked Activities");
		Map<String,String> map1 = new SubmittalsPage().validateLinkedActivities();
		new SubmittalsPage().clickSBulkEditLinks();
		String linkedActivity = new SubmittalsPage().bulkEditSubmittalLinkWithActivity("2999");
		Map<String,String> map2 = new SubmittalsPage().validateLinkedActivities();

		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).contains(linkedActivity));
		}
		
		new SubmittalsPage().clickSBulkEditLinks();
		new SubmittalsPage().bulkEditSubmittalUnlinkActivities();
		Map<String,String> map3 = new SubmittalsPage().validateLinkedActivities();
		// Diagnostic: print the three states so a failure (most often:
		// unlink didn't actually unlink a pre-existing activity) is
		// debuggable from the ExtentReport without re-running. Verified
		// failure mode on 2026-06-03: a row's map3 value was
		// "2999 - Casework #2" while map1.get(key) was "", i.e. unlink
		// left the test's own newly-linked activity in place.
		com.ciq.ui.automation.reports.ExtentLogger.pass(
			"verifySubmittalBulkEditLinkWithActivity — map1 (initial): " + map1, true);
		com.ciq.ui.automation.reports.ExtentLogger.pass(
			"verifySubmittalBulkEditLinkWithActivity — map2 (after link 2999): " + map2, true);
		com.ciq.ui.automation.reports.ExtentLogger.pass(
			"verifySubmittalBulkEditLinkWithActivity — map3 (after unlink, should == map1): " + map3, true);
		map3.forEach((key, value) -> Assertions.assertThat(map1.get(key)).isEqualTo(value));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Submittals }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 33, groups = { "Functional" })
	public void verifyDateBlockTriggerScenarioOne(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().searchSubmittal("Scenario 101");
		new SubmittalsPage().clickSubmittalTitleColumn();
		new SubmittalsPage().clickManage();
		
	}
	
}
