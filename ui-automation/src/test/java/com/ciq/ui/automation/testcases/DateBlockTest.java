package com.ciq.ui.automation.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.DateBlockPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

@TestGraph(pageUnderTest = "DateBlockPage", pagesTouched = {"LoginPage", "ProjectPage", "DashboardPage", "DateBlockPage"}, consumes = {"project", "schedule"})
public final class DateBlockTest extends BaseTest {

	
	private DateBlockTest() {}


	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void RefreshExcel(Map<String, String> data) throws InterruptedException, IOException {
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.selectDatefromDatePicker(20);		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStarted(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario31");
			
		/*System.out.println( "UI submittalPlannedDate()" + dateBlockPage.submittalPlannedDate());
		System.out.println( "Excel submittalPlannedDate()" + dateBlockPage.validateSubmittalExcelDates(5));
		System.out.println( "UI submittalProjectedDate()" + dateBlockPage.submittalProjectedDate());
		System.out.println( "Excel submittalProjectedDate()" + dateBlockPage.validateSubmittalExcelDates(7));
		System.out.println( "UI delay" + dateBlockPage.currentDelay());
		System.out.println( "Excel delay" + dateBlockPage.validateExcelCurrentDelay(11, 1));*/
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(5));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(7));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(11, 1));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(5));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(7));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(7));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario32");
		

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(18));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(20)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(22));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(24, 3));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(18));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(20));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(20));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM2Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario33");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(31));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(33)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(35));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(37, 5));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(31));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(33));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(33));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM3Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario34");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(44));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(46)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(48));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(44));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(46));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(46));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM3CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario35");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(57));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(59)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(61));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(63, 7));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(57));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(59));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(59));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario36");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(70));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(72)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(74));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(70));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(72));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(72));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 8, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM4CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario37");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(83));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(85)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(87));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(89, 9));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(83));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(85));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(85));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 9, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario38");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(96));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(100));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(96));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(98));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(98));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 10, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario39");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(109));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(113));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(115,11));
				
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(109));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(111));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(111));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 11, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5Completedwith(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario40");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(122));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(126));
						
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(122));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(124));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(124));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 12, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM1Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario41");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(135));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(135));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(137)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(137));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(139));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 13, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM1CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario42");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(148));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(148));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(150)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(150));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(154,13));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(152));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 14, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM2CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario43");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(161));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(161));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(163)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(163));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(167,15));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(165));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 15, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM3CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario44");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(174));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(174));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(176)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(176));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(180,17));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(178));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 16, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario45");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(187));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(187));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(189));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(191));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 17, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario46");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(200));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(202));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(206, 1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(198));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(198));
			
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(200));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(202));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(202));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(198));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(198));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 18, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario47");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(225));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(227)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(229));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(231, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(223));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(223));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(225));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(227));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(227));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(223));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(223));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 19, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario48");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(250));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(252));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(256, 1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(248));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(248));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(250));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(252));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(252));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(248));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(248));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 20, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario49");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(275));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(277)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(279));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(281, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(273));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(273));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(275));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(277));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(277));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(273));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(273));
	}
	

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 21, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedFDRemoved(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario50");
				
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(300)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(302)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(304));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(306, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(298));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(298));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(302));	
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(298));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(298));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 22, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenWorkflowNotStartedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario51");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(313));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(315));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(319, 1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(311));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(315));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 23, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM1CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario52");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(326));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(328)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(330));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(332, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(324));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(328));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 24, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM2CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario53");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(339));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(341)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(343));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(345, 5));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(337));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(341));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 25, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM3Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario54");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(352));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(354)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(356));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(350));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(354));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 26, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM3CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario55");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(365));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(367)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(369));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(363));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(367));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(371,7));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 27, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario56");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(378));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(380)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(382));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(376));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(380));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 28, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM4CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario57");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(391));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(393)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(395));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(389));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(393));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(397,9));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 29, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM5CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario58");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(404));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(408));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(402));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(406));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 30, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenWorkflowNotStartedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario59");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(417));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(419));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(423, 1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(415));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(415));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(419));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 31, groups = { "DateBlock" })
	public void verifyDateBlockSubmittaWhenSM1CompletedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario60");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(442));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(444)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(446));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(448, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(440));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(440));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(444));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 32, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenWorkflowNotStartedWithFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario61");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(467));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(469)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(473, 1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(465));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(469));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 33, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM1CompletedWithFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario62");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(492));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(494)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(496));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(498, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(490));
		Assertions.assertThat(dateBlockPage.submittalDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(494));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 34, groups = { "DateBlock" })
	public void verifyDateBlockSubmittalWhenSM1CompletedWithFDRemoved(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario63");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(517));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(519)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(521));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(523, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(515));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 35, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenWorkflowNotStartedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material64");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(530));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(532));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(532));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(536, 11));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(528));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 36, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM1CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material65");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(543));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(545)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(545));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(549, 13));
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(547));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(541));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 37, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM2CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material66");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(556));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(558)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(560));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(558));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(562, 15));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(554));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 38, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM3Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material67");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(569));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(571)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(573));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(571));	
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(567));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 39, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM3CompletedWithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material68");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(582));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(584)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(587));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(584));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(588, 17));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(580));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 40, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material69");
			
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(595));
		Assertions.assertThat(dateBlockPage.materialActualDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(599));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(597));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(593));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 41, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenWorkflowNotStartedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material70");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(608));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(610));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(610));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(606));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(606));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(614, 11));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 42, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM1CompletedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material71");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(633));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(635)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(637));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(635));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(631));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(631));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 43, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenWorkflowNotStartedFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material72");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(658));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(660));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(660));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(656));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(664, 11));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 44, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM1CompletedFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material73");
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(683));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(685)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(687));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(685));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(681));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 45, groups = { "DateBlock" })
	public void verifyDateBlockMaterialWhenMM1CompletedFDRemoved(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material74");
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(708)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(710)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(712));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(706));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 46, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedAndMaterialStartedEarly(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material75");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(721)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(723)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(725));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(727, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(719));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(721)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(723)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(725));
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(719));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(723));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 47, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedAndMaterialWithPreActivity(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material76");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(734)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(736)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(738));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(740, 3));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(732));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(734)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(736)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(732));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(736));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 48, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedAndMadeToStock(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material77");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(747)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(749)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(753,1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(745));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(747)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(749)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(745));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(749));
		Assertions.assertThat(dateBlockPage.materialTemplate()).contains("Made-to-stock");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 49, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedAndSixMilestones(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material78");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(760)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(762)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(758));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		/*System.out.println("UI Planned dates - " + dateBlockPage.materialPlannedDate());
		System.out.println("Excel Planned Dates - " + dateBlockPage.validateMaterialExcelDatesA(760));
		System.out.println("UI projected dates - " + dateBlockPage.materialProjectedDate());
		System.out.println("Excel Actual dates - " + dateBlockPage.validateMaterialExcelDatesA(762));
		System.out.println("UI Deadline dates - " + dateBlockPage.materialDeadline());
		System.out.println("Excel Deadline dates - " + dateBlockPage.validateExcelMaterialDeadlineA(762));
		System.out.println("UI Float dates - " + dateBlockPage.materialPlannedFloatDuration());
		System.out.println("Excel Float dates - " + dateBlockPage.validateExcelMaterialPlannedFloatA(758));*/
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDatesA(760)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDatesA(762)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloatA(758));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadlineA(762));
		Assertions.assertThat(dateBlockPage.materialTemplate()).contains("6 Milestones");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 50, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedAndChangedToSixMilestones(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material79");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(786)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(788)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(784));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDatesA(786)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDatesA(788)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloatA(784));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadlineA(788));
		Assertions.assertThat(dateBlockPage.materialTemplate()).contains("6 Milestones");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 51, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedAndDurationOfOnsiteStorageRemoved(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material80");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(799)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(801)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(805,1));
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(797));
		
		dateBlockPage.materialCalendarButtonScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(799)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(801)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(797));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(801));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 52, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedAndChangedProjectedDateOfNextMilestone(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material81");
		
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(824)).containsAll(dateBlockPage.submittalPlannedDate());
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(826)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.submittalPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelSubmittalPlannedFloat(822));
		Assertions.assertThat(dateBlockPage.submittalActualDate()).containsAll(dateBlockPage.validateExcelActualDate(828));
		Assertions.assertThat(dateBlockPage.submittalDuration()).isEqualTo(dateBlockPage.validateSubmittalExcelDuration(822));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(824)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(826)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(822));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(826));
		Assertions.assertThat(dateBlockPage.materialDuration()).isEqualTo(dateBlockPage.validateMaterialExcelDuration(822));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.DateBlock }, suites = { TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 53, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM1CompletedAndChangedProjectedDateOfNextMilestone(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnMaterialsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickMaterialTitle("Material82");
			
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(849)).containsAll(dateBlockPage.materialPlannedDate());
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(851)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialPlannedFloatDuration()).isEqualTo(dateBlockPage.validateExcelMaterialPlannedFloat(847));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(851));
		Assertions.assertThat(dateBlockPage.materialActualDate()).containsAll(dateBlockPage.validateExcelActualDate(853));
	}
}