package com.ciq.perf.automation.exceptions;

	/**
	 * BaseException for the framework. Extends Runtime Exception and can be thrown anywhere to terminate a program
	 */
	@SuppressWarnings("serial")
	public class FrameworkExceptions extends RuntimeException {

	/**
	 * @param message : Details about the exception or custom message
	 */
	
	public FrameworkExceptions(String message) {
		super(message);
	}

	/**
	 * @param message : Details about the exception or custom message
	 * @param cause : Pass the enriched stacktrace or customized stacktrace
	 */
	public FrameworkExceptions(String message, Throwable cause) {
		super(message, cause);
	}


}
