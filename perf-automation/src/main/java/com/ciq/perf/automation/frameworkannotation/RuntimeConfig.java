package com.ciq.perf.automation.frameworkannotation;

import com.ciq.perf.automation.enums.ConfigProperties;
import com.ciq.perf.automation.utils.PropertyUtils;

public class RuntimeConfig {
	
	private RuntimeConfig() {}

    public static String get(String sysKey, String envKey, ConfigProperties fallbackKey) {

        // 1. Maven / JVM (-D)
        String value = System.getProperty(sysKey);

        // 2. Environment variable
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }

        // 3. config.properties fallback
        if ((value == null || value.isBlank()) && fallbackKey != null) {
            value = PropertyUtils.getValue(fallbackKey);
        }
        return value;
    }

}
