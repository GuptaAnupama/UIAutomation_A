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

import com.product001.Constants.FrameworkConstants;
import com.product001.Listeners.RetryFailedTests;
import com.product001.Utils.DataProviderUtils;
import com.product001.Utils.ExcelUtils;
import com.product001.enums.WaitStrategy;

public final class ProjectPage extends BasePage implements IMethodInterceptor,IAnnotationTransformer {

	private final String nameOfProject = randomValues();
	private final By userIcon = By.xpath("//span[@class='ant-avatar ant-avatar-circle flex items-center justify-center']");
	private final By logout = By.xpath("//div[contains(text(),'Logout')]");
	private final By usersMenu = By.linkText("Users");
	private final By companiesMenu = By.linkText("Companies");
	private final By projectsMenu = By.xpath("//div[normalize-space()='Projects']");
	private final By settingsMenu = By.linkText("Settings");
	private final By searchProjects = By.xpath("//input[@placeholder='Search Projects']");
	private final By addProjectButton = By.xpath("//span[normalize-space()='Add Project']");
	private final By projectName = By.xpath("//input[@id='name']");
	private final By projectDetails = By.xpath("//textarea[@id='details']");
	private final By projectNumber = By.xpath("//input[@id='number']");
	private final By managementMode = By.xpath("//span[@class='form-field-heading-2']");
	private final By createProjectButton = By.xpath("//button[@type='submit']");
	private final By listOfProjects = By.linkText("a");
	
	
	public boolean checkUserMenuPresence() throws InterruptedException {
		checkPresence(usersMenu, WaitStrategy.VISIBLE, "User menu is present");
		return true;
	}
	
	public boolean checkCompaniesMenuPresence() throws InterruptedException {
		checkPresence(companiesMenu, WaitStrategy.VISIBLE, "Companies menu is present");
		return true;
	}
	
	public boolean checkProjectMenuPresence() throws InterruptedException {
		checkPresence(projectsMenu, WaitStrategy.VISIBLE, "Projects menu is present");
		return true;
	}
	
	public boolean checkSettingsMenuPresence() throws InterruptedException {
		checkPresence(settingsMenu, WaitStrategy.VISIBLE, "Settings menu is present");
		return true;
	}
	
	public boolean checkProjectSearchPresence() throws InterruptedException {
		checkPresence(searchProjects, WaitStrategy.VISIBLE, "Project Search is present");
		return true;
	}
	
	public boolean checkAddProjectBtnPresence() throws InterruptedException {
		checkPresence(addProjectButton, WaitStrategy.VISIBLE, "Add Project button is present");
		return true;
	}
	
	public String performNewProjectSearch() throws InterruptedException {
		doInput(searchProjects, nameOfProject, WaitStrategy.VISIBLE, "Search");
		doSelectFromMultiple(listOfProjects, nameOfProject, WaitStrategy.VISIBLE,"Project is present");
		return nameOfProject;
	}
	
	public String performExistingProjectSearch(String projectName) throws InterruptedException {
		Thread.sleep(5000);
		//doInput(searchProjects, projectName, WaitStrategy.VISIBLE, "Search");
		doSelectFromMultiple(listOfProjects, projectName, WaitStrategy.VISIBLE,"Project is present");
		return projectName;
	}
	
	
	public String createProject(String submittalMode) throws InterruptedException {
		doClick(addProjectButton, WaitStrategy.CLICKABLE, "Add Project button");
		Thread.sleep(1000);
		doInput(projectName, nameOfProject, WaitStrategy.VISIBLE, "Project Number");
		doInput(projectDetails, "Test Project", WaitStrategy.VISIBLE, "Project Details");	
		doRandomInput(projectNumber, WaitStrategy.VISIBLE, "Project Number");
		doSelectFromMultiple(managementMode,submittalMode,WaitStrategy.VISIBLE,"Submittal Management Mode select");
		doClick(createProjectButton, WaitStrategy.CLICKABLE, "Create Project button");
		Thread.sleep(5000);
		return nameOfProject;		
	}
		
	public ProjectPage clickOnLoggedinUserIcon() {
		doClick(userIcon, WaitStrategy.CLICKABLE, "User Icon");
		return this;
	}

	public LoginPage clickOnLogout() throws InterruptedException {
		doClick(logout, WaitStrategy.CLICKABLE, "Logout Button");
		Thread.sleep(2000);
		return new LoginPage();
	}

	@Override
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
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setDataProvider("getData");
		annotation.setDataProviderClass(DataProviderUtils.class);
		annotation.setRetryAnalyzer(RetryFailedTests.class);
	}


		

}
