package com.product001.testcases;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.enums.CategoryType;
import com.product001.pageobjects.LoginPage;
import com.product001.pageobjects.ProjectPage;

/**
 * <p>Contains the tests related to Project page.</p>
 * 
 */
public final class ProjectPageTest extends BaseTest {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private ProjectPageTest() {}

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
	
	
	
	@FrameworkAnnotations(author = {"Ragini"}, category = { CategoryType.REGRESSION })	
	@Test
	public void verifyUsersLinkPresence(Map<String, String> data) throws InterruptedException {
		boolean flag= new ProjectPage().checkUserMenuPresence(); 
		Assertions.assertThat(flag);
	}
	
	
	



	

	
	
	

}
