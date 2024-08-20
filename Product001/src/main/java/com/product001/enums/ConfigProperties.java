package com.product001.enums;
	
	/**
	 *  Enums to restrict the values used on Property files.
	 *  Without using enums there can be null pointer exceptions happening because of typos.
	 * 	Whenever a new value is added to property file, corresponding enum should be created here.
	 **/
	
	public enum ConfigProperties {
		URL,
		BROWSER,
		OVERRIDEREPORTS,
		PASSEDSTEPSCREENSHOTS,
		FAILEDSTEPSCREENSHOTS,
		SKIPPEDSTEPSCREENSHOTS,
		RETRYFAILEDTESTS,
		FAILEDTESTRETRYCOUNT,
		RUNMODE,
		AUTOREPORTOPEN,
		HEADMODE
		
	}

