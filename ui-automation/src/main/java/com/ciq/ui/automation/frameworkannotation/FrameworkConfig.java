package com.ciq.ui.automation.frameworkannotation;

import com.ciq.ui.automation.enums.ConfigProperties;

public class FrameworkConfig {
	
	private FrameworkConfig() {}

    public static String baseUrl() {
        return RuntimeConfig.get("URL", "URL", ConfigProperties.URL);
    }

    public static String username() {
        return RuntimeConfig.get("USERNAME", "USERNAME", ConfigProperties.USERNAME);
    }

    public static String password() {
    	return RuntimeConfig.get("PASSWORD", "PASSWORD", ConfigProperties.PASSWORD);
    }
    
}
