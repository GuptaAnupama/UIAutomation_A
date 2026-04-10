package com.ciq.perf.automation.constants;

/**
 * <p>URLConstants Constants holds all the constant URL values used within the framework.</p>
 */

public final class URLConstants {
	
	private URLConstants() {}
	
	private static final String CIQ_BASEURL = "https://demo.constructiviq.com/";
	private static final String HOMEPAGE_URL= "https://demo.constructiviq.com/projects";
	
	
	public static String getBaseurl() {
		return CIQ_BASEURL;
	}
	
	public static String getHomepageUrl() {
		return getBaseurl()+HOMEPAGE_URL;
	}

}