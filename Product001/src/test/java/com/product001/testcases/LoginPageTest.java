package com.product001.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;

/**
 * <p>Contains the tests related to Login page.</p>
 * 
 */
public final class LoginPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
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
	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION, CategoryType.SMOKE })	
	@Test(priority = 1, groups = { "UITest" })
	public void verifyLoginPageTitle(Map<String, String> data) throws InterruptedException {
		String expectedLoginPageTitle = new LoginPage().getTitle();
		Assertions.assertThat(expectedLoginPageTitle).isEqualTo("ConstructivIQ");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 2, groups = { "UITest" })
	public void verifyEmailFieldVisibility(Map<String, String> data) throws InterruptedException {
		boolean flag= new LoginPage().checkEmailPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 3, groups = { "UITest" })
	public void verifyPasswordFieldVisibility(Map<String, String> data) throws InterruptedException {
		boolean flag= new LoginPage().checkPasswordPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 4, groups = { "UITest" })
	public void verifyLoginButtonVisibility(Map<String, String> data) throws InterruptedException {
		boolean flag= new LoginPage().checkLoginButtonPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 5, groups = { "UITest" })
	public void verifyForgotPasswordVisibilty(Map<String, String> data) throws InterruptedException {
		boolean flag= new LoginPage().checkForgotPasswordPresence(); 
		Assertions.assertThat(flag).isEqualTo(true);
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 6, groups = { "UITest" })
	public void verifyForgotPasswordErrorMsgA(Map<String, String> data) throws InterruptedException {
		String message = new LoginPage().clickForgotPasswordLink().enterUsername("test.test01@test.com")
				.clickLoginBtn().errorMsgUserNotSigned();
		Assertions.assertThat(message).containsIgnoringCase("Email link to reset the password will be sent if a valid and registered email address is entered");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 7, groups = { "UITest" })
	public void verifyForgotPasswordErrorMsgB(Map<String, String> data) throws InterruptedException {
		String message = new LoginPage().clickForgotPasswordLink().enterUsername("test@test.com")
				.clickLoginBtn().errorMsgUserNotExist();
		Assertions.assertThat(message).isEqualTo("User does not exist");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test(priority = 8, groups = { "UITest" })
	public void verifyForgotPasswordSuccessMsg(Map<String, String> data) throws InterruptedException {
		String message = new LoginPage().clickForgotPasswordLink().enterUsername(data.get("Username"))
				.clickLoginBtn().successMsg();
		Assertions.assertThat(message).containsIgnoringCase("Email link to reset the password will be sent if a valid and registered email address is entered");
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION})
	@Test(priority = 9, groups = { "UITest" })
	public void loginTestWithValidCredentials(Map<String, String> data) throws InterruptedException {
		new LoginPage().enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
			.clickContinueBtn();
		
		String label = new ProjectPage().clickOnLoggedinUserIcon().clickOnLogout().loginPageLabel();
		Assertions.assertThat(label).isEqualTo("Login");
	}

	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION})
	@Test(priority = 10, groups = { "UITest" })
	public void loginTestWithInvalidUsername(Map<String, String> data) throws InterruptedException {
		String errorMsg = new LoginPage().enterUsername("ragi@constructiviq.com").enterPassword(data.get("Password"))
						.clickLoginBtn().errorMsgInvalidUsername();
		
		Assertions.assertThat(errorMsg).isEqualTo("Invalid Email address or password");
		
	}
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION})
	@Test(priority = 11, groups = { "UITest" })
	public void loginTestWithInvalidPassword(Map<String, String> data) throws InterruptedException {
		String errorMsg = new LoginPage().enterUsername(data.get("Username")).enterPassword("1234567")
						.clickLoginBtn().errorMsgInvalidUsername();
		
		Assertions.assertThat(errorMsg).isEqualTo("Incorrect username or password.");
	}
	
	
	/*@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })
	
	@Test
	public void loginTest(Map<String, String> data) throws InterruptedException {
		String expectedHomePageURL = new LoginPage()
				.enterUsername(data.get("Username")).enterPassword(data.get("Password")).clickLoginBtn()
				.clickSubscriptionDropdwn(data.get("Subscription")).clickContinueBtn().getTitle();
		
		System.out.println(expectedHomePageURL);
		//Condition to handle validation based on valid and invalid test data
		if(data.get("Username").equalsIgnoreCase("ragini@constructivIQ.com") && data.get("Password").equalsIgnoreCase("Mypassword@001")) {
			Assertions.assertThat(expectedHomePageURL)
			.isEqualTo(URLConstants.getHomepageUrl());
			new ProjectPage().clickOnLoggedinUserIcon().clickOnLogout();
		} 
		else {
			System.out.println("Invalid credentials");
		}
	}*/
}