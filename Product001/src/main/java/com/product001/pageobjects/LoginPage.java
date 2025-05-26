package com.product001.pageobjects;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.testng.IAnnotationTransformer;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;
import org.testng.annotations.ITestAnnotation;

import com.product001.enums.WaitStrategy;
import com.product001.Constants.FrameworkConstants;
import com.product001.Listeners.RetryFailedTests;
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.DecodeUtils;
import com.product001.Utils.ExcelUtils;

public final class LoginPage extends BasePage {
//public final class LoginPage extends BasePage implements IMethodInterceptor, IAnnotationTransformer  {
	
	
//============================================= PAGE LOCATORS ===========================================// 
	
	private final By textboxUsername = By.id("email");
	private final By textboxPassword = By.id("password");
	private final By buttonLogin = By.xpath("//button[@type='submit']");
	private final By forgetPassword = By.linkText("Forgot password?");
	private final By loginLabel = By.xpath("//h3[contains(text(),'Login')]");
	private final By unSignedUserErrMsgB = By.xpath("//*[contains(text(),'User does not exist')]");
	private final By unSignedUserErrMsgA = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By successEmailMsg = By.xpath("//*[contains(text(),'Email link to reset the password will be sent if a valid and registered email address is entered')]");
	private final By subscrptionSearch = By.xpath("//label[@title='Choose a subscription']//following::div[@class='ant-form-item-control-input']");
	private final By subscriptionDropdwn = By.xpath("//div[contains(@class,'rc-virtual-list-holder-inner')]//child::div[contains(@class,'ant-select-item-option-content')]");
	private final By continueButton = By.xpath("//*[contains(text(),'Continue')]");
	private final By invalidUsername = By.xpath("//div[@class='ant-modal-confirm-content']");
	private final By okButton = By.xpath("//button[@class='ant-btn ant-btn-primary']//span[contains(text(),'OK')]");
	private final By subscriptionIntegration = By.xpath("//div[@class='ant-select-item-option-content'][contains(text(),'Integration')]");
	
//============================================= PAGE METHODS ===========================================// 
	
	
	public LoginPage enterUsername(String username) throws InterruptedException {
		doInputWithClear(textboxUsername, username, WaitStrategy.PRESENCE, "Username");
		return this;
	}
	
	public LoginPage enterPassword(String password) throws InterruptedException {
		doInputWithClear(textboxPassword, DecodeUtils.getDecodedString(password), WaitStrategy.PRESENCE, "Password");
		//doInputWithClear(textboxPassword, password, WaitStrategy.PRESENCE, "Password");
		return this;
	}
	
	public LoginPage clickLoginBtn() throws InterruptedException {
		doFluentClick(buttonLogin, "Login Button");
		return this;
	}
	
	public boolean checkEmailPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(textboxUsername,"Email field");
		return b;		
	}
	
	public boolean checkPasswordPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(forgetPassword,"Password field");
		return b;
	}
		
	public boolean checkLoginButtonPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(buttonLogin,"Login Button");
		return b;
	}
		
	public boolean checkForgotPasswordPresence() throws InterruptedException {
		boolean b = checkFluentElementDisplay(forgetPassword,"ForgotPassword Link");
		return b;
	}
	
	public LoginPage clickForgotPasswordLink() {
		checkFluentElementDisplay(forgetPassword,"ForgotPassword Link");
		doFluentClick(forgetPassword, "ForgotPassword Link");
		return this;
	}
	
	public void clickContinueBtn() throws InterruptedException {
		checkFluentElementDisplay(continueButton,"Continue Button");
		doFluentClick(continueButton, "Continue Button");
	}
	
	public LoginPage clickSubscriptionDropdwn(String subscription) throws InterruptedException {
		checkFluentElementDisplay(continueButton,"Continue Button");
		doFluentClick(subscrptionSearch, "Subscription Search");
		doSelectFromDropdownWithBreak(subscriptionDropdwn,subscription,WaitStrategy.CLICKABLE,"Subscription Select");
		//doFluentClick(subscriptionIntegration, "Subscription Search");
		checkFluentElementDisplay(continueButton,"Continue Button");
		return this;
	}
	
	public String getTitle() {
		return getPageTitle();
	}
			
	public String errorMsgUserNotSigned() throws InterruptedException {
		checkFluentElementDisplay(unSignedUserErrMsgA,"Message");
		return fetchText(unSignedUserErrMsgA, WaitStrategy.VISIBLE, "Error Message - User not signed up");
	}
	
	public String errorMsgUserNotExist() throws InterruptedException {
		checkFluentElementDisplay(unSignedUserErrMsgB,"Message");
		return fetchText(unSignedUserErrMsgB, WaitStrategy.VISIBLE, "Error Message - User does not exists");
	}
		
	public String successMsg() throws InterruptedException {
		checkFluentElementDisplay(successEmailMsg,"Message");
		return fetchText(successEmailMsg, WaitStrategy.VISIBLE, "An email with a link to reset your password, has been sent");
	}
		
	public String loginPageLabel() throws InterruptedException {
		return fetchText(loginLabel, WaitStrategy.VISIBLE, "Login Label");
	}
	
	public String errorMsgInvalidUsername() throws InterruptedException {
		checkFluentElementDisplay(invalidUsername,"Message");
		doFluentClick(okButton,"Ok button is clicked");
		return fetchText(invalidUsername, WaitStrategy.VISIBLE, "Error Message - Invalid username");
	}
	
	
	//********************************************************************************************
	
	
	public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
			List<Map<String, String>> list = ExcelUtils.getExcelData(FrameworkConstants.getRunnerManagerSheetName());
			List<IMethodInstance> result = new ArrayList<>();

			for(int i=0; i<methods.size(); i++) {
				for(int j=0; j<list.size(); j++) {
					if(methods.get(i).getMethod().getMethodName().equalsIgnoreCase(list.get(j).get("TestName")) && 
							list.get(j).get("Execute").equalsIgnoreCase("yes")) {
						methods.get(i).getMethod().setDescription(list.get(j).get("TestDescription"));
						methods.get(i).getMethod().setInvocationCount(Integer.parseInt(list.get(j).get("Count")));
						methods.get(i).getMethod().setPriority(Integer.parseInt(list.get(j).get("Priority")));
						result.add(methods.get(i));
					}
				}
			}
			return result;
		}

	@SuppressWarnings("rawtypes")
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setDataProvider("getData");
		annotation.setDataProviderClass(DataProviderUtils.class);
		annotation.setRetryAnalyzer(RetryFailedTests.class);
	}
	
}