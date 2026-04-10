package com.ciq.perf.automation.exceptions;

	/**
	 * Runtime Exception occurs when the key or value fetched from the property file is null
	 * @see com.product001.constants.FrameworkConstant
	 * @see com.product001.utils.PropertyUtils
	 */
	@SuppressWarnings("serial")
	public class PropertyFileUsageException extends FrameworkExceptions {

	/**
	 * 
	 * @param message : Details about the exception or custom message
	 */
	public PropertyFileUsageException(String message) {
		super(message);
	}
	
	/**
	 * 
	 * @param message : Details about the exception or custom message
	 * @param cause : Pass the enriched stacktrace or customized stacktrace
	 */
	public PropertyFileUsageException(String message, Throwable cause) {
		super(message, cause);
	}

}