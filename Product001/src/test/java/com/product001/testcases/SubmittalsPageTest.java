package com.product001.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SubmittalsPage;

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
	@Test(priority = 1, groups = { "UITest", "BulkEdit" })
	public void verifySBulkEditPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "UITest", "BulkEdit" })
	public void verifySBulkEditDetailsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditDetailsButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "UITest", "BulkEdit" })
	public void verifySBulkEditDetailsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		String text = new SubmittalsPage().clickSBulkEditDetails();
		Assertions.assertThat(text).isEqualTo("Bulk Edit Details");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "UITest", "BulkEdit" })
	public void verifySBulkEditDurationsPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		boolean flag = new SubmittalsPage().sBulkEditDurationsButtonPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "UITest", "BulkEdit" })
	public void verifySBulkEditDurationsLanding(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickPendingSubmittalCheckbox();
		
		String text = new SubmittalsPage().clickSBulkEditDurations();
		Assertions.assertThat(text).isEqualTo("Bulk Edit Durations");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "BulkEdit" })
	public void verifySBulkEditSpecifications(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SPEC SECTION");
		Map<String,String> map1 = new SubmittalsPage().validateSpecifications();
		new SubmittalsPage().clickSBulkEditDetails();
		String spec = new SubmittalsPage().bulkEditSubmittalSpecifications();
		
		Map<String,String> map2 = new SubmittalsPage().validateSpecifications();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(spec));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "BulkEdit" })
	public void verifySBulkEditType(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalType();
		new SubmittalsPage().clickSBulkEditDetails();
		String type = new SubmittalsPage().bulkEditSubmittalType();
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalType();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(type));
		}
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 8, groups = { "BulkEdit" })
	public void verifySBulkEditSubmittalRC(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 9, groups = { "BulkEdit" })
	public void verifySBulkEditSubmitter(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 10, groups = { "BulkEdit" })
	public void verifySBulkEditGC(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 11, groups = { "BulkEdit" })
	public void verifySBulkEditDesignReviewer(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 12, groups = { "BulkEdit" })
	public void verifySBulkEditForCompletedSubmittals(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickCompletedSubmittalsCheckbox();
		new SubmittalsPage().clickSBulkEditDetails();
		
		String text = new SubmittalsPage().completedSubmittalsText();
		Assertions.assertThat(text).containsIgnoringCase(text);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 13, groups = { "BulkEdit" })
	public void verifySBulkEditForSubmittalPrepDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("DURATIONS");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalPrepDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String prepDuration = new SubmittalsPage().bulkEditSubmittalPrepDuration("12");
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalPrepDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(prepDuration));
		}	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 14, groups = { "BulkEdit" })
	public void verifySBulkEditForSubmittalGCDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("DURATIONS");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalGCDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String gcDuration = new SubmittalsPage().bulkEditSubmittalGCDuration("5");
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalGCDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(gcDuration));
		}	
	}
	
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 15, groups = { "BulkEdit" })
	public void verifySBulkEditForSubmittalFloatDuration(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SUBMITTAL PLANNED FLOAT");
		Map<String,String> map1 = new SubmittalsPage().validateSubmittalFloatDuration();
		new SubmittalsPage().clickSBulkEditDurations();
		String floatDuration = new SubmittalsPage().bulkEditSubmittalFloatDuration("5");
		
		Map<String,String> map2 = new SubmittalsPage().validateSubmittalFloatDuration();
		for(Map.Entry<String, String> entry:map1.entrySet()) {
			String key = entry.getKey();
			Assertions.assertThat(map2.containsKey(key) && map2.get(key).equalsIgnoreCase(floatDuration));
		}		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 16, groups = { "BulkEdit" })
	public void verifySBulkEditDurationForCompletedSubmittal(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().clickCompletedSubmittalsCheckbox();
		new SubmittalsPage().clickSBulkEditDurations();
		String text = new SubmittalsPage().completedSubmittalsDurationText();
		
		Assertions.assertThat(text).containsIgnoringCase("Durations for completed milestones will not be updated");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 17, groups = { "Functional" })
	public void verifySViewSelection(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String message = new SubmittalsPage().viewCreate();		
		
		Assertions.assertThat(message).isEqualTo("Successfully added a view");
		new SubmittalsPage().viewDelete();
	}	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 18, groups = { "Functional" })
	public void verifySStatusFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().filterForStatusClosed();
		List<String> filteredList = new SubmittalsPage().FilteredStatusElementsList();
		new SubmittalsPage().clearFilter();
		
		Assertions.assertThat(filteredList).containsOnly("Closed & Distributed");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 19, groups = { "Functional" })
	public void verifySStateFilter(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("STATE");
		new SubmittalsPage().filterForStateOpen();
		List<String> filteredList = new SubmittalsPage().FilteredStateElementsList();
		new SubmittalsPage().clearFilter();
		
		Assertions.assertThat(filteredList).containsOnly("Open");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 20, groups = { "Functional" })
	public void verifySIDSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickSubmittalTitleColumn();
		List<Integer> sortedList = new SubmittalsPage().columnIDSort();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 21, groups = { "Functional" })
	public void verifySStatusSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().clickSubmittalTitleColumn();
		List<String> sortedList = new SubmittalsPage().columnStatusSort();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 22, groups = { "Functional" })
	public void verifyNewSubmittalCreation(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String submittalTitle = new SubmittalsPage().newSubmittalCreation("101 - CONCRETE");
		
		Assertions.assertThat(submittalTitle).isEqualTo(new SubmittalsPage().searchSubmittal(submittalTitle));
		new SubmittalsPage().deleteSubmittal(submittalTitle);
	}                          
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 23, groups = { "Functional" })
	public void verifySnextDeadlineSort(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("NEXT DEADLINE");
		new SubmittalsPage().clickSubmittalTitleColumn();
		new SubmittalsPage().filterForStatusOpen();
		List<LocalDate> sortedList = new SubmittalsPage().nextDeadlineSort();
		new SubmittalsPage().clearFilter();
		new SubmittalsPage().clickSubmittalTitleColumn();
		
		Assertions.assertThat(sortedList).isSorted();
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 24, groups = { "Functional" })
	public void verifyInlineEditSubmittalTitle(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().searchSubmittal("S1");
		String message = new SubmittalsPage().inlineEditSubmittalTitle("TestSubmittal");
		
		Assertions.assertThat(message).isEqualToIgnoringCase("Updated successfully.");
		
		new SubmittalsPage().searchSubmittal("TestSubmittal");
		new SubmittalsPage().inlineEditSubmittalTitle("S1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 25, groups = { "Functional" })
	public void verifyInlineEditSubmittalFloat(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 26, groups = { "Functional" })
	public void verifySubmittalDetailsGInumber(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 27, groups = { "Functional" })
	public void verifySubmittalDetailsGIspecSection(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().viewSelect();
		new SubmittalsPage().selectSubmittalGridColumn("SPEC SECTION");
		new SubmittalsPage().searchSubmittal("S4");
		String message = new SubmittalsPage().submittalSpecSection();
		
		Assertions.assertThat(message).isEqualTo("Updated successfully.");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 28, groups = { "Functional" })
	public void verifySubmittalAttachments(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		new SubmittalsPage().searchSubmittal("S3");
		String history = new SubmittalsPage().submittalHistory();
		
		Assertions.assertThat(history).isEqualTo("Ragini Saxena (ragini@constructiviq.com) has added Sample.pdf");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 29, groups = { "Functional" })
	public void verifySubmittalImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		String submittalNameA = new SubmittalsPage().importSubmittal();
		String submittalNameB = new SubmittalsPage().readSubmittalImportCSV();
		
		Assertions.assertThat(submittalNameA).isEqualTo(submittalNameB);
		
		new SubmittalsPage().deleteSubmittal(submittalNameB);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 30, groups = { "Functional" })
	public void verifySubmittalExport(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		SubmittalsPage sp = new SubmittalsPage();
		sp.viewSelect();
		sp.selectSubmittalGridColumn("SPEC SECTION");
		
		List<String> listA = sp.exportSubmittal().stream().sorted().collect(Collectors.toList());
		List<String> listB = sp.readSubmittalExportCSV().stream().sorted().collect(Collectors.toList());

		Assertions.assertThat(listA).isEqualTo(listB);	
		sp.viewSelect();
		sp.cleanDownloadFolder();		
	}
	
	
}