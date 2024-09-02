package com.product001.Reports;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.product001.Constants.FrameworkConstants;
import com.product001.enums.CategoryType;
import com.product001.enums.ConfigProperties;
import com.product001.Utils.PropertyUtils;

/**
 * Perform initialisation and termination of {@link com.aventstack.extentreports.ExtentReports}
 * After creating an instance for {@link com.aventstack.extentreports.ExtentTest}, it is delegated to ThreadLocal 
 * variable for providing thread safety.
 * 
 * @see com.product001.listeners.ListenersClass
 * @see com.product001.FrameworkAnnotation.FrameworkAnnotations
 */
public class ExtentReport {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private ExtentReport() {}
	
	private static ExtentReports extent;

	/**
	 * Set the initial configuration for the Extent Reports and decides the report generation path.
	 * 
	 */
	public static void initReports() {
		if(Objects.isNull(extent)) {
			extent = new ExtentReports();
			ExtentSparkReporter spark = new ExtentSparkReporter(FrameworkConstants.getExtentReportFilePath());
			extent.attachReporter(spark);
			spark.config().setTheme(Theme.STANDARD);
			spark.config().setDocumentTitle("CIQ - UI Automation Report");
			spark.config().setReportName("CIQ - UI Automation Report");
		}
	}

	/**
	 * Flushing the reports ensures extent logs are reflected properly. 
	 * Opens the report in the default desktop browser.
	 * Sets the ThreadLocal variable to default value
	 * 
	 */
	public static void flushReports()  {
		if(Objects.nonNull(extent)) {
			extent.flush();
		}
		ExtentManager.unload();

		if(PropertyUtils.getValue(ConfigProperties.AUTOREPORTOPEN).equalsIgnoreCase("yes")) {
			try {
				Desktop.getDesktop().browse(new File(FrameworkConstants.getExtentReportFilePath()).toURI());
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * Creates a test node in the extent report. Delegates to {@link ExtentManager} for providing thread safety
	 * 
	 * @param testname : Test Name that needs to be reflected in the report
	 */
	public static void creatTest(String testname) {
		ExtentManager.setExtentTest(extent.createTest(testname));
	}

	/**
	 * Logs the authors details in the authors view in the extent report.
	 * Gives an clear idea of Authors Vs Percentage success metrics
	 * 
	 * @param authors : Authors who created a particular test case
	 */
	public static void addAuthor(String[] authors) {
		for (String author: authors) {
			ExtentManager.getExtentTest().assignAuthor(author);
		}
	}

	/**
	 * Adds the category a particular test case belongs to.
	 * Gives an clear idea of Group Vs Percentage success metrics.
	 * 
	 * @param categories : category a particular test case belongs to.
	 */
	public static void addCategories(CategoryType[] categories) {
		for (CategoryType category: categories) {
			ExtentManager.getExtentTest().assignCategory(category.toString());
		}
	}

}