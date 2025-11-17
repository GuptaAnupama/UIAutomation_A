package com.CIQ.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.Map;
import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;
import com.CIQ.FrameworkAnnotation.FrameworkAnnotations;
import com.CIQ.Enums.CategoryType;
import com.CIQ.PageObjects.DashboardPage;
import com.CIQ.PageObjects.LoginPage;
import com.CIQ.PageObjects.ProjectPage;
import com.CIQ.PageObjects.SchedulePage;

public final class SchedulePageTest extends BaseTest {

	private SchedulePageTest() {}
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyImportScheduleButtonPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		
		boolean flag= new SchedulePage().checkImportScheduleButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "Functional" })
	public void verifyScheduleCSVImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnSchedulesMenu();
		String scheduleNameA = "Test_Schedule_01";
		String scheduleNameB = new SchedulePage().importSchedule(scheduleNameA);
		
		Assertions.assertThat(scheduleNameA).isEqualTo(scheduleNameB);
		
		new SchedulePage().deleteSchedule(scheduleNameA);
	}

}