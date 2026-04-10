package com.ciq.perf.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

public class AnnotationTransformer implements IAnnotationTransformer {

	/**
	 * Helps in setting the data provider, data provider class and retry analyzer annotation to all the test methods at run time. 
	 */
	
	@SuppressWarnings("rawtypes")
	@Override
	public void transform(ITestAnnotation annotation, Class testClass,
	                      Constructor testConstructor, Method testMethod) {

	    // ✅ Remove ALL DataProvider behavior
	    annotation.setDataProvider(null);
	    annotation.setDataProviderClass(null);

	    // ✅ Keep retry logic (safe)
	    annotation.setRetryAnalyzer(RetryFailedTests.class);
	}
}