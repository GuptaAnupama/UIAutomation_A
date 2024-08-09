package com.product001.Reports;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.product001.enums.ConfigProperties;
import com.product001.Utils.PropertyUtils;
import com.product001.Utils.ScreenshotUtils;

/**
 * Used for logging the events in the extent report.
 * 
 * Encapsulates the unnecessary methods from users
 */
public class ExtentLogger {
	/**
	 * Private constructor to avoid external instantiation
	 */
	private ExtentLogger() {}

	/**
	 * Logs pass event in the extent report
	 * 
	 * @param msg : custom message that needs to be logged
	 */
	public static void pass(String msg) {
		ExtentManager.getExtentTest().pass(msg);
	}

	/**
	 * Logs fail event in the extent report
	 * 
	 * @param msg : custom message that needs to be logged
	 */
	public static void fail(String msg) {
		ExtentManager.getExtentTest().fail(msg);
	}

	/**
	 * Logs skip event in the extent report
	 * 
	 * @param msg : custom message that needs to be logged
	 */
	public static void skip(String msg) {
		ExtentManager.getExtentTest().skip(msg);
	}

	/**
	 * @param message : custom message that needs to be logged
	 * @param isScreenshotNeed : appends screenshot when true ,ignore otherwise
	 */
	public static void pass(String message, boolean isScreenshotNeed) {
		if(PropertyUtils.getValue(ConfigProperties.PASSEDSTEPSCREENSHOTS).equalsIgnoreCase("yes") 
				&& isScreenshotNeed) {
			ExtentManager.getExtentTest().pass(message, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
		} else {
			pass(message);
		}
	}

	/**
	 * Logs fail event in the extent report based on user input in property file
	 * 
	 * @param message : custom message that needs to be logged
	 * @param isScreenshotNeed : appends screenshot when true ,ignore otherwise
	 */
	public static void fail(String message, boolean isScreenshotNeed) {
		if(PropertyUtils.getValue(ConfigProperties.FAILEDSTEPSCREENSHOTS).equalsIgnoreCase("yes") 
				&& isScreenshotNeed) {
			ExtentManager.getExtentTest().fail(message, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
		} else {
			fail(message);
		}
	}

	/**
	 * Logs skip event in the extent report based on user input in property file
	 * 
	 * @param message : custom message that needs to be logged
	 * @param isScreenshotNeed : appends screenshot when true ,ignore otherwise
	 */
	public static void skip(String message, boolean isScreenshotNeed) {
		if(PropertyUtils.getValue(ConfigProperties.SKIPPEDSTEPSCREENSHOTS).equalsIgnoreCase("yes") 
				&& isScreenshotNeed) {
			ExtentManager.getExtentTest().skip(message, MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtils.getBase64Image()).build());
		} else {
			skip(message);
		}
	}

}
