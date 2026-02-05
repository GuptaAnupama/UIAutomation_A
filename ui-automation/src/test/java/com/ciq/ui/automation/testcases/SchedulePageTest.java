package com.ciq.ui.automation.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.DashboardPage;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;
import com.ciq.ui.automation.pageobjects.SchedulePage;
import com.ciq.ui.automation.pageobjects.SubmittalsPage;

public final class SchedulePageTest extends BaseTest {

	private SchedulePageTest() {}
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyImportScheduleButtonPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		
		boolean flag= new SchedulePage().checkImportScheduleButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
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

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "Functional" })
	public void verifySubmittalToMaterialLinkingWithActivityStartDate(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		SchedulePage sp = new SchedulePage();
		sp.submittalToMaterialAndActivityWithStartDateLinking("S1","M1","2999");
		new SubmittalsPage().selectSubmittalGridColumn("Linked Materials");
		
		String linkedmaterial = sp.searchLinkedMaterial("S1");
		Assertions.assertThat(linkedmaterial).containsIgnoringCase("M1");
		
		
		
		
	}
	
}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	