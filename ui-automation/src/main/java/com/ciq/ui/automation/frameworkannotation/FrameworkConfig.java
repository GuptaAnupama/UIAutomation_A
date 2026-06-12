package com.ciq.ui.automation.frameworkannotation;

import com.ciq.ui.automation.enums.ConfigProperties;
import com.ciq.ui.automation.exceptions.PropertyFileUsageException;
import com.ciq.ui.automation.utils.PropertyUtils;

public class FrameworkConfig {

	private FrameworkConfig() {}

	/**
	 * Resolve the target env, then map it to its URL.
	 *
	 * Resolution chain:
	 *   1. `-Denv=<X>`            (CI / explicit override)
	 *   2. `automation_dev_env`   (config.properties — pinned dev env)
	 *   3. fail loudly             (no silent fallback)
	 */
	public static String baseUrl() {
	    String env = System.getProperty("env");
	    if (env == null || env.isBlank()) {
	        try {
	            env = PropertyUtils.getValue(ConfigProperties.AUTOMATION_DEV_ENV);
	        } catch (PropertyFileUsageException ignored) {
	            env = null;
	        }
	    }
	    if (env == null || env.isBlank()) {
	        throw new IllegalStateException(
	            "No env configured. Pass -Denv=qa|demo|perf|prod, or set "
	            + "'automation_dev_env=<env>' in "
	            + "ui-automation/src/test/resources/Config/config.properties");
	    }
	    env = env.toUpperCase();
	    try {
	        return RuntimeConfig.get(env + "_URL", "URL", ConfigProperties.valueOf(env + "_URL"));
	    } catch (IllegalArgumentException e) {
	        throw new IllegalStateException(
	            "Unknown env '" + env + "'. Allowed: QA, DEMO, PERF, PROD.", e);
	    }
	}

    public static String username() {
        return RuntimeConfig.get("USERNAME", "USERNAME", ConfigProperties.USERNAME);
    }

    public static String password() {
    	return RuntimeConfig.get("PASSWORD", "PASSWORD", ConfigProperties.PASSWORD);
    }
    
}
