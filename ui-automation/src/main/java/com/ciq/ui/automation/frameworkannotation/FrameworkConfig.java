package com.ciq.ui.automation.frameworkannotation;

import com.ciq.ui.automation.enums.ConfigProperties;

public class FrameworkConfig {
	
	private FrameworkConfig() {}

	public static String baseUrl() {
	    String env = System.getProperty("env", "QA").toUpperCase();
	    return RuntimeConfig.get(env + "_URL", "URL", ConfigProperties.valueOf(env + "_URL"));
	}

    public static String username() {
        return RuntimeConfig.get("USERNAME", "USERNAME", ConfigProperties.USERNAME);
    }

    public static String password() {
    	return RuntimeConfig.get("PASSWORD", "PASSWORD", ConfigProperties.PASSWORD);
    }
    
}
