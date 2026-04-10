package com.ciq.perf.automation.listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;

import com.ciq.perf.automation.driver.PlaywrightManager;
import com.ciq.perf.automation.utils.MetricsLogger;

import com.microsoft.playwright.*;

import java.nio.file.Paths;

public class ListenersClass implements ITestListener {

	private ThreadLocal<Long> startTime = ThreadLocal.withInitial(() -> 0L);

    @Override
    public void onTestStart(ITestResult result) {
        //startTime.set(System.currentTimeMillis());

        // Start tracing
        PlaywrightManager.getContext().tracing().start(
            new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true)
        );
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        //long duration = System.currentTimeMillis() - startTime.get();

        //MetricsLogger.log(result.getName() + "_FullTest", duration);

        // Optional: Run Lighthouse only for specific tests
       /* if (result.getName().contains("Login")) {
            String currentUrl = PlaywrightManager.getPage().url();
            LighthouseUtils.runAudit(currentUrl, result.getName());
        }
*/
        stopTracing(result, "success");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        //long duration = System.currentTimeMillis() - startTime.get();

        //MetricsLogger.log(result.getName(), duration);

        stopTracing(result, "failure");
    }

    private void stopTracing(ITestResult result, String status) {
        try {
            PlaywrightManager.getContext().tracing().stop(
            		new Tracing.StopOptions().setPath(Paths.get("reports/traces/" + result.getName() + "-" + status + ".zip")));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}