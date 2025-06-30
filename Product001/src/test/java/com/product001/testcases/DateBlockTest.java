package com.product001.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.DateBlockPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;

public final class DateBlockTest extends BaseTest {

	
	private DateBlockTest() {}

		
/*	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedA(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		
		
		new LoginPage().enterUsername("ragini@constructivIQ.com").enterPassword("Ciq@12345678").clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		new ProjectPage().performExistingProjectSearch("Date-Block Scenarios v 2.1 (DO NOT EDIT/DELETE)");
		
		new DashboardPage().clickOnSubmittalsMenu();
		SubmittalsPage submittalPage = new SubmittalsPage();		
		submittalPage.clickSubmittalTitle("S1");
		submittalPage.materialOnsiteStorageScroll();
		submittalPage.selectDatefromDatePicker(20);
		submittalPage.submittalScheduleScroll();
				
		List<String> uiSubmittalPlannedDates = submittalPage.submittalPlannedDate();
		List<String> excelSubmittalPlannedDates = submittalPage.validateSubmittalExcelDates(5);
		
		List<String> uiSubmittalProjectedDates = submittalPage.submittalProjectedDate();
		List<String> excelSubmittalProjectedDates = submittalPage.validateSubmittalExcelDates(7);

		List<String> uiMaterialPlannedDates = submittalPage.materialPlannedDate();
		List<String> excelMaterialPlannedDates = submittalPage.validateMaterialExcelDates(5);
		
		List<String> uiMaterialProjectedDates = submittalPage.materialProjectedDate();
		List<String> excelMaterialProjectedDates = submittalPage.validateMaterialExcelDates(7);
		
		Assertions.assertThat(uiSubmittalPlannedDates).isEqualTo(excelSubmittalPlannedDates);	
		Assertions.assertThat(uiSubmittalProjectedDates).isEqualTo(excelSubmittalProjectedDates);	
		Assertions.assertThat(uiMaterialPlannedDates).isEqualTo(excelMaterialPlannedDates);
		Assertions.assertThat(uiMaterialProjectedDates).isEqualTo(excelMaterialProjectedDates);	
		
		submittalPage.materialOnsiteStorageScroll();
		submittalPage.clearCalanderDate();
	}*/
	

	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void RefreshExcel(Map<String, String> data) throws InterruptedException, IOException {
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.excelRefresh();		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStarted(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario31");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(5));	
		Assertions.assertThat(dateBlockPage.submittalProjectedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(7));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(11, 1));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(5));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(7));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(7));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("Scenario32");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(18));	
		Assertions.assertThat(dateBlockPage.validateSubmittalExcelDates(20)).containsAll(dateBlockPage.submittalProjectedDate());
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(24, 3));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(18));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(20));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(20));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM2Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM3Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM3CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 8, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM4CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 9, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("38");

		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(96));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(100));
		
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(96));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(98));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(98));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 10, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("39");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(109));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(113));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(115,11));
				
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(109));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(111));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(111));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 11, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM5Completedwith(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("40");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(122));	
		Assertions.assertThat(dateBlockPage.submittalActualDate()).isEqualTo(dateBlockPage.validateExcelActualDate(126));
						
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(122));
		Assertions.assertThat(dateBlockPage.materialProjectedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(124));	
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(124));
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 12, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM1Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("41");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(135));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(135));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(137)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(137));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(139));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 13, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM1CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("42");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(148));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(148));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(150)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(150));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(154,13));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(152));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 14, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM2CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("43");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(161));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(161));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(163)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(163));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(167,15));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(165));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 15, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM3CompletedwithCD(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("44");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(174));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(174));
		Assertions.assertThat(dateBlockPage.validateMaterialExcelDates(176)).containsAll(dateBlockPage.materialProjectedDate());
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(176));
		Assertions.assertThat(dateBlockPage.currentDelay()).isEqualTo(dateBlockPage.validateExcelCurrentDelay(180,17));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(178));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 16, groups = { "DateBlock" })
	public void verifyDateBlockWhenMM4Completed(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("45");
		
		Assertions.assertThat(dateBlockPage.submittalPlannedDate()).isEqualTo(dateBlockPage.validateSubmittalExcelDates(187));	
					
		dateBlockPage.materialOnsiteStorageScroll();
		
		Assertions.assertThat(dateBlockPage.materialPlannedDate()).isEqualTo(dateBlockPage.validateMaterialExcelDates(187));
		Assertions.assertThat(dateBlockPage.materialDeadline()).isEqualTo(dateBlockPage.validateExcelMaterialDeadline(189));

		List<String> UIActualDates = Stream.concat((dateBlockPage.submittalActualDate()).stream(), (dateBlockPage.materialActualDate()).stream()).collect(Collectors.toList());  
		
		Assertions.assertThat(UIActualDates).isEqualTo(dateBlockPage.validateExcelActualDate(191));		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 16, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("46");
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 17, groups = { "DateBlock" })
	public void verifyDateBlockWhenSM1CompletedDurationChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("47");
		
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
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 18, groups = { "DateBlock" })
	public void verifyDateBlockWhenWorkflowNotStartedFDChanged(Map<String, String> data) throws InterruptedException, AWTException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickSubscriptionDropdwn("Integration").clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSubmittalsMenu();
		
		DateBlockPage dateBlockPage = new DateBlockPage();
		dateBlockPage.clickSubmittalTitle("48");
		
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
}