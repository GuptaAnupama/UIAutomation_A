package com.ciq.ui.automation.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.ciq.ui.automation.enums.CategoryType;
import com.ciq.ui.automation.enums.Environment;
import com.ciq.ui.automation.enums.TestSuite;
import com.ciq.ui.automation.frameworkannotation.TestGraph;
import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.pageobjects.LoginPage;
import com.ciq.ui.automation.pageobjects.ProjectPage;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
@TestGraph(pageUnderTest = "LoginPage", pagesTouched = {"LoginPage", "ProjectPage"})
public final class LoginPageTest extends BaseTest {

	private LoginPageTest() {}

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
	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login}, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyLoginPageTitle(Map<String, String> data) throws InterruptedException {
		String expectedLoginPageTitle = new LoginPage().getTitle();
		Assertions.assertThat(expectedLoginPageTitle).isEqualTo("ConstructivIQ");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyEmailFieldVisibility(Map<String, String> data) throws InterruptedException {
		boolean flag= new LoginPage().checkEmailPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyPasswordFieldVisibility(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn(); 
		boolean flag= new LoginPage().checkPasswordPresence();
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifyLoginButtonVisibility(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn(); 
		boolean flag= new LoginPage().checkLoginButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifyForgotPasswordVisibilty(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn(); 
		boolean flag= new LoginPage().checkForgotPasswordPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifyForgotPasswordErrorMsg(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn(); 
		String message = new LoginPage().clickForgotPasswordLink().enterUsername("test1@test.com").clickSubmitBtn().successMsg();
		Assertions.assertThat(message).isEqualTo("Email link to reset the password will be sent if a valid and registered email address is entered");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login }, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifyForgotPasswordSuccessMsg(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn(); 
		String message = new LoginPage().clickForgotPasswordLink().enterUsername(data.get("Username")).clickSubmitBtn().successMsg();
		Assertions.assertThat(message).containsIgnoringCase("Email link to reset the password will be sent if a valid and registered email address is entered");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login}, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 8, groups = { "UITest" })
	public void loginTestWithValidCredentials(Map<String, String> data) throws InterruptedException {
		new LoginPage().doLogin(data.get("Username"), data.get("Password"), data.get("Subscription")).clickContinueBtn();
		String label = new ProjectPage().clickOnLoggedinUserIcon().clickOnLogout().loginPageLabel();
		
		Assertions.assertThat(label).isEqualTo("Login");
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login}, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 9, groups = { "UITest" })
	public void loginTestWithInvalidUsername(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername("ragi@constructiviq.com").clickContinueBtn();
		String errorMsg = new LoginPage().enterPassword("1234567").clickLoginBtn().errorMsgInvalidCredentials();
		
		Assertions.assertThat(errorMsg).containsIgnoringCase("Incorrect Email ID or password.");	
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.Login}, suites = { TestSuite.SANITY, TestSuite.REGRESSION }, environments = { Environment.QA })
	@Test(priority = 10, groups = { "UITest" })
	public void loginTestWithInvalidPassword(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).clickContinueBtn();
		String errorMsg = new LoginPage().enterPassword("1234567").clickLoginBtn().errorMsgInvalidCredentials();
		
		Assertions.assertThat(errorMsg).containsIgnoringCase("Incorrect Email ID or Password");
		boolean flag= new LoginPage().checkForgotPasswordPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
}