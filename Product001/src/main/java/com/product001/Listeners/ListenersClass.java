package com.product001.Listeners;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.product001.FrameworkAnnotation.FrameworkAnnotations;
import com.product001.Reports.ExtentLogger;
import com.product001.Reports.ExtentReport;

/**
 * 
 * Implements {@link org.testng.ITestListener} and {@link org.testng.ISuiteListener} to leverage the abstract methods
 * Mostly used to help in extent report generation
 * 
 * <pre>Please make sure to add the listener details in the testng.xml file</pre>
 */
public class ListenersClass implements ITestListener, ISuiteListener {

	/**
	 * Initialize the reports with the file name
	 * @see com.testnepal.reports.ExtentReport
	 */
	@Override
	public void onStart(ISuite suite) {
		ExtentReport.initReports();
	}

	/**
	 * Terminate the reports
	 * @see com.product001.reports.ExtentReport
	 */
	@Override
	public void onFinish(ISuite suite) {
			ExtentReport.flushReports();
	}

	/**
	 * Starts a test node for each testng test
	 * @see com.product001.reports.ExtentReport
	 * @see com.product001.FrameworkAnnotation.FrameworkAnnotations
	 */
	@Override
	public void onTestStart(ITestResult result) {
		ExtentReport.creatTest(result.getMethod().getDescription());
		ExtentReport.addAuthor(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotations.class)
			.author());
		ExtentReport.addCategories(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotations.class)
			.category());
	}

	/**
	 * Marks the test as pass and logs it in the report
	 * @see com.product001.reports.ExtentLogger
	 */
	@Override
	public void onTestSuccess(ITestResult result) {
		ExtentLogger.pass(result.getMethod().getMethodName() + " is passed =======");
	}

	/**
	 * Marks the test as fail,append base64 screenshot and logs it in the report
	 * @see com.product001.reports.ExtentLogger
	 * @see com.product001.utils.ScreenshotUtils
	 */
	@Override
	public void onTestFailure(ITestResult result) {
		ExtentLogger.fail(result.getMethod().getMethodName() + " is failed !!!!!!!", true);
		ExtentLogger.fail(result.getThrowable().toString());
	}

	/**
	 * Marks the test as skip and logs it in the report
	 * @see com.product001.reports.ExtentLogger
	 */
	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentLogger.skip(result.getMethod().getMethodName() + " is skipped =======");
	}

}