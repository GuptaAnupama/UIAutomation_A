package com.ciq.perf.automation.exceptions;


	/**
	 * Runtime Exception occurs when the path given for excel sheet is incorrect.
	 * @see com.product001.constants.FrameworkConstant
	 */
	@SuppressWarnings("serial")
	public class InvalidExcelPathException extends FrameworkExceptions {

	/**
	 * 
	 * @param message : Details about the exception or custom message
	 */
	public InvalidExcelPathException(String message) {
		super(message);
	}
	
	/**
	 * 
	 * @param message : Details about the exception or custom message
	 * @param cause : Pass the enriched stacktrace or customized stacktrace
	 */
	public InvalidExcelPathException(String message, Throwable cause) {
		super(message, cause);
	}
	
}