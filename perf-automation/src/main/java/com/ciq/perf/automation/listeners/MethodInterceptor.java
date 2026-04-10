package com.ciq.perf.automation.listeners;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

import com.ciq.perf.automation.constants.FrameworkConstants;
import com.ciq.perf.automation.utils.ExcelUtils;

/**
 * Implements {@link org.testng.IMethodInterceptor} to leverage the abstract methods
 * Mostly used to read the data from excel and decides on which tests needs to run.
 * <pre>Please make sure to add the listener details in the testng.xml file</pre>
 */
public class MethodInterceptor implements IMethodInterceptor {

	/**
	 * Intercepts the existing test methods and changes the annotation value at the run time
	 * Values are fetched from the excel sheet.
	 * User has to choose yes/No in the RunManager sheet.
	 * Suppose if there are 3 tests named a,b,c needs to be run, it reads the excel and understand user wants to 
	 * run only a and c, then it will return the same after performing the comparisons.
	 */
	@Override
	public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {

	    List<Map<String, String>> excelData = ExcelUtils.getExcelData(FrameworkConstants.getRunnerManagerSheetName());

	    // Convert Excel data to Map<TestName, Row>
	    Map<String, Map<String, String>> testConfigMap = new HashMap<>();

	    for (Map<String, String> row : excelData) {
	        String testName = row.get("TestName");
		        if (testConfigMap.containsKey(testName)) {
		            throw new RuntimeException("Duplicate TestName found in Excel: " + testName);
		        }
		        testConfigMap.put(testName, row);
		    }

	    List<IMethodInstance> result = new ArrayList<>();

	    for (IMethodInstance methodInstance : methods) {
	        String methodName = methodInstance.getMethod().getMethodName();
	        Map<String, String> config = testConfigMap.get(methodName);
		        if (config == null) {
		            continue; // test not present in Excel
		        }

		        if (!"yes".equalsIgnoreCase(config.get("Execute"))) {
		            continue; // execution disabled
		        }

	        // Apply metadata
	        methodInstance.getMethod().setDescription(config.get("TestDescription"));
	        methodInstance.getMethod().setPriority(Integer.parseInt(config.get("Priority")));
	        methodInstance.getMethod().setInvocationCount(Integer.parseInt(config.get("Count")));
	        result.add(methodInstance); // ✅ added ONCE
	    }
	    return result;
	}


}