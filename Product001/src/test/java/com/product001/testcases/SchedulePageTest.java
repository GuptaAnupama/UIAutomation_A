package com.product001.testcases;

import java.awt.AWTException;
import java.io.IOException;
import java.util.Map;
import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;
import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.DashboardPage;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;
import com.product001.pageobjects.SchedulePage;

public final class SchedulePageTest extends BaseTest {

	private SchedulePageTest() {}
		
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyImportScheduleButtonPresence(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnScheduleMenu();
		
		boolean flag= new SchedulePage().checkImportScheduleButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "Functional" })
	public void verifyScheduleCSVImport(Map<String, String> data) throws InterruptedException, AWTException, IOException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
		.clickContinueBtn();
		
		new ProjectPage().performExistingProjectSearch(data.get("Project Name"));
		new DashboardPage().clickOnScheduleMenu();
		String scheduleNameA = "Test_Schedule_01";
		String scheduleNameB = new SchedulePage().importSchedule(scheduleNameA);
		
		Assertions.assertThat(scheduleNameA).isEqualTo(scheduleNameB);
		
		new SchedulePage().deleteSchedule(scheduleNameA);
	}

}