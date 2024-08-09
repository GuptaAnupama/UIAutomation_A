package com.product001.Constants;

/**
 * <p>URLConstants Constants holds all the constant URL values used within the framework.</p>
 */

public final class URLConstants {
	
	private URLConstants() {}
	
	private static final String CIQ_BASEURL = "https://qa.constructiviq.com/";
	private static final String HOMEPAGE_URL= "https://qa.constructiviq.com/projects";
	
	
	public static String getOrangeHrmBaseurl() {
		return CIQ_BASEURL;
	}
	public static String getHomepageUrl() {
		return getOrangeHrmBaseurl()+HOMEPAGE_URL;
	}

}