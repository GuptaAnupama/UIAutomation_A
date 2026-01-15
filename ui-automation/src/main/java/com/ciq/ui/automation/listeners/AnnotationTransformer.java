package com.ciq.ui.automation.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import com.ciq.ui.automation.utils.DataProviderUtils;

public class AnnotationTransformer implements IAnnotationTransformer {

	/**
	 * Helps in setting the data provider, data provider class and retry analyzer annotation to all the test methods at run time. 
	 */
	
	@SuppressWarnings("rawtypes")
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		
		annotation.setDataProvider("getData");
		annotation.setDataProviderClass(DataProviderUtils.class);
		annotation.setRetryAnalyzer(RetryFailedTests.class);
	}

}