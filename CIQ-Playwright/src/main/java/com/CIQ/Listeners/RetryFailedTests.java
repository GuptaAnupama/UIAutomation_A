package com.CIQ.Listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.CIQ.Enums.ConfigProperties;
import com.CIQ.Utils.PropertyUtils;

public class RetryFailedTests implements IRetryAnalyzer {

    private int retryCount = 0;

    @Override
    public synchronized boolean retry(ITestResult result) {

        // ✅ If test already passed, DO NOT retry
        if (result.getStatus() == ITestResult.SUCCESS) {
            return false;
        }

        boolean retryEnabled = PropertyUtils.getValue(ConfigProperties.RETRYFAILEDTESTS).equalsIgnoreCase("yes");

        int maxRetries = Integer.parseInt(PropertyUtils.getValue(ConfigProperties.FAILEDTESTRETRYCOUNT));

        if (retryEnabled && retryCount < maxRetries) {
            retryCount++;
            return true;
        }
        return false;
    }
}
