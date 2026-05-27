package com.ciq.ui.automation.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.Map;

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
import com.ciq.ui.automation.pageobjects.SchedulePage;

@TestGraph(pageUnderTest = "SchedulePage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "SchedulePage"}, produces = {"schedule"}, consumes = {"project"})
public final class SchedulePageTest extends BaseTest {

	private SchedulePageTest() {}
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyImportScheduleButtonPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		
		boolean flag= new SchedulePage().checkImportScheduleButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "Functional" })
	public void verifyScheduleCSVImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		String scheduleNameA = "Test_Schedule_01";
		String scheduleNameB = new SchedulePage().importSchedule(scheduleNameA);
		
		Assertions.assertThat(scheduleNameA).isEqualTo(scheduleNameB);
		
		new SchedulePage().deleteSchedule(scheduleNameA);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "Functional" })
	public void verifySubmittalToMaterialLinkingWithActivityStartDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));		
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		sp.submittalToMaterialAndActivityWithStartDateLinking("S1","M1","2999","start_date");

		String linkedmaterial = sp.searchLinkedMaterial("S1");
		Assertions.assertThat(linkedmaterial).containsIgnoringCase("M1");
		
		String linkedActivity = sp.searchLinkedActivity("M1");
		Assertions.assertThat(linkedActivity).containsIgnoringCase("2999");

		sp.unlinkMaterialAndActivity("S1");	
	}
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "Functional" })
	public void verifySubmittalToMaterialLinkingWithActivityEndDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		sp.submittalToMaterialAndActivityWithStartDateLinking("S1","M1","2999","end_date");
		
		String linkedmaterial = sp.searchLinkedMaterial("S1");
		Assertions.assertThat(linkedmaterial).containsIgnoringCase("M1");
		
		String linkedActivity = sp.searchLinkedActivity("M1");
		Assertions.assertThat(linkedActivity).containsIgnoringCase("2999");

		sp.unlinkMaterialAndActivity("S1");	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "Functional" })
	public void verifyMaterialToSubmittalLinkingWithActivityStartDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		sp.materialToSubmittalAndActivityWithStartDateLinking("S1","M1","2999","start_date");
		
		String linkedSubmittal = sp.searchLinkedSubmittal("M1");
		Assertions.assertThat(linkedSubmittal).containsIgnoringCase("S1");
		
		String linkedActivity = sp.searchLinkedActivity("M1");
		Assertions.assertThat(linkedActivity).containsIgnoringCase("2999");

		sp.unlinkSubmittalAndActivity("M1");	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "Functional" })
	public void verifyMaterialToSubmittalLinkingWithActivityEndDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		sp.materialToSubmittalAndActivityWithStartDateLinking("S1","M1","2999","end_date");
		
		String linkedSubmittal = sp.searchLinkedSubmittal("M1");
		Assertions.assertThat(linkedSubmittal).containsIgnoringCase("S1");
		
		String linkedActivity = sp.searchLinkedActivity("M1");
		Assertions.assertThat(linkedActivity).containsIgnoringCase("2999");

		sp.unlinkSubmittalAndActivity("M1");	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "Functional" })
	public void verifyOffsetLinkedWithMaterialActivity(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		
		String offset = sp.offsetLinking("M1", "1999", "start_date");
		String logOffset = sp.logOffsetValidation("M1");
		Assertions.assertThat(offset).containsIgnoringCase(logOffset);
		
		sp.unlinkActivity("M1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "Functional" })
	public void verifyMToSLinkingReverseDependencyWithActivityStartDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		
		String scheduleText = sp.materialReverseDependencyLinking("M1", "1999", "start_date");
		String logText = sp.materialLogRDValidation("M1");
		Assertions.assertThat(scheduleText).containsIgnoringCase(logText);
		
		sp.unlinkActivity("M1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "Functional" })
	public void verifyMToSLinkingReverseDependencyWithActivityEndDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		
		String scheduleText = sp.materialReverseDependencyLinking("M1", "1999", "end_date");
		String logText = sp.materialLogRDValidation("M1");
		Assertions.assertThat(scheduleText).containsIgnoringCase(logText);
		
		sp.unlinkActivity("M1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "Functional" })
	public void verifySToMLinkingReverseDependencyWithActivityStartDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		
		String scheduleText = sp.submittalReverseDependency("S1", "M1", "1999", "start_date");
		String logText = sp.materialLogRDValidation("M1");
		Assertions.assertThat(scheduleText).containsIgnoringCase(logText);
		
		sp.unlinkMaterialAndActivity("S1");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.Schedule }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "Functional" })
	public void verifySToMLinkingReverseDependencyWithActivityEndDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		
		String scheduleText = sp.submittalReverseDependency("S1", "M1", "1999", "end_date");
		String logText = sp.materialLogRDValidation("M1");
		Assertions.assertThat(scheduleText).containsIgnoringCase(logText);
		
		sp.unlinkMaterialAndActivity("S1");
	}
}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	