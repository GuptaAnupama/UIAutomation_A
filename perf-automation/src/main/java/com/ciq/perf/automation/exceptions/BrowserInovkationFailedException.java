package com.ciq.perf.automation.exceptions;

/**
 * Runtime Exception occurs when failed to invoke browser.
 */

@SuppressWarnings("serial")
public final class BrowserInovkationFailedException extends FrameworkExceptions {

	/**
	 * @param message : Details about the exception or custom message
	 */

	public BrowserInovkationFailedException(String message) {
		super(message);
	}

	/**
	 * @param message : Details about the exception or custom message
	 * @param cause   : Pass the enriched stack trace or customized stack trace
	 */

	public BrowserInovkationFailedException(String message, Throwable cause) {
		super(message, cause);
	}

}
