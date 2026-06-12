package com.ciq.ui.automation.listeners;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.ciq.ui.automation.frameworkannotation.FrameworkAnnotations;
import com.ciq.ui.automation.reports.ExtentLogger;
import com.ciq.ui.automation.reports.ExtentReport;
import com.ciq.ui.automation.utils.LibreOfficeRefresher;

/**
 * Handles extent report logging
 */
public class ListenersClass implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        // Refresh xlsx oracle files via headless LibreOffice BEFORE
        // ExtentReport init so any reporting captures the fresh state. If
        // soffice isn't installed this is a no-op with one log line; tests
        // run against the previously cached values, same as before.
        LibreOfficeRefresher.refreshAll();
        ExtentReport.initReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReport.flushReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentReport.creatTest(result.getMethod().getDescription());
        ExtentReport.addAuthor(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotations.class).author());
        ExtentReport.addCategories(result.getMethod().getConstructorOrMethod().getMethod().getAnnotation(FrameworkAnnotations.class).category());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentLogger.pass(result.getMethod().getMethodName() + " passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentLogger.fail(result.getMethod().getMethodName() + " failed", true);
        ExtentLogger.fail(result.getThrowable().toString());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentLogger.skip(result.getMethod().getMethodName() + " skipped");
    }
}
