package com.ciq.api.automation.utils;

import com.ciq.api.automation.model.InputParameter;

public class InputParameterUtil {
	private static final String QA = "qa";
	private static InputParameter inputParam = null;
	
	/**
	 * Construct Input parameters from Maven commandline
 	 * @return
	 */
	public static InputParameter getInputParameter() {
		
		try {
			//Get from command line
			String clientId = System.getProperty("clientId");
			String clientSecret = System.getProperty("clientSecret");
			String subscriptionId = System.getProperty("subscriptionId");
			String projectId = System.getProperty("projectId");
			String apiKey = System.getProperty("apiKey");
			String envType = System.getProperty("envType");
			System.out.println("*********** envType :"+envType);

			//If null env passed, return QA details;
			if(null==envType || envType.trim().length() ==0) {
				return getQAInputParameter();
			}
			inputParam = new InputParameter(envType, clientId,clientSecret, subscriptionId,projectId, apiKey);		

		}catch(Exception e) {
			System.out.println("Error in retrieving input parameters : "+e.getMessage());
			//Fallback mechanism to test QA
			return getQAInputParameter();
		}
		
		return inputParam;
	}

	/**
	 * QA Settings
	 * @return
	 */
	private static InputParameter getQAInputParameter() {
		InputParameter inputParam = new InputParameter("qa", "2ina3burm9fuoq0ubh0sk6vmd9","1boa9vun22f8nqsuqrk7d5fo11h1knqobhq55k597gcpoqjst05", "ce311534-a97f-4245-b3b1-45fffd63c340","f683b70c-d895-4205-ad27-1e0a18478aff", "ThtazZcbPOmGxk9g7d0C347I5dHNBqq4sKGPH9k2");
		return inputParam;
	}
}
