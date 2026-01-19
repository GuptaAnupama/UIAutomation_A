package com.ciq.ui.automation.utils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;

import com.ciq.ui.automation.constants.FrameworkConstants;

/**
 * Holds the data provider for all the test cases in the framework.
 * 
 */
public final class DataProviderUtils {

	/**
	 * Private constructor to avoid external instantiation
	 */
	private DataProviderUtils() {}

	private static List<Map<String, String>> datalist = ExcelUtils.getExcelData("DATA");

	/**
	 * Acts as a data provider for all the test cases.
	 * Parallel=true indicates that each of the iteration will be ran in parallel.
	 * 
	 * @param m {@link java.lang.reflect.Method} holds the information about the testcases at runtime
	 * @return Object[] containing the List. Each index of the list contains HashMap and each of them
	 * contains the test data needed to run the iterations.
	 * 
	 * @see com.product001.tests.LoginPageTest 
	 * @see com.product001.Listeners.AnnotationTransformer
	 */
	@DataProvider(parallel = false)
	public static Object[] getData(Method m) {	
		String testname = m.getName();	
		if(datalist.isEmpty()) {
			datalist = ExcelUtils.getExcelData(FrameworkConstants.getIterationDataSheetName());
		}
		List<Map<String, String>> requiredDataList = new ArrayList<>();
		for(int i=0; i<datalist.size(); i++) {
			if(datalist.get(i).get("TestName").equalsIgnoreCase(testname) &&
					datalist.get(i).get("Execute").equalsIgnoreCase("yes")) {
				requiredDataList.add(datalist.get(i));
			}
		}

		return requiredDataList.toArray();	
	}

}