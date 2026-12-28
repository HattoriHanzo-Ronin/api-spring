package com.hhrcore.api_spring.utils.error;

/**
 * Internal API communication failure
 *
 * @author HattoriHanzo-Ronin
 */
public class ApiCommunicationException extends RuntimeException {

	private final boolean timeout;

	/**
	 * Creates a communication failure with its original cause
	 *
	 * @param timeout Whether the failure was a timeout
	 * @param cause Original transport or decoding failure
	 */
	public ApiCommunicationException(boolean timeout, Throwable cause) {
		super(timeout ? "Internal service request timed out" : "Internal service communication failed", cause);
		this.timeout = timeout;
	}

	/**
	 * Returns whether communication exceeded its timeout
	 *
	 * @return True for a timeout failure
	 */
	public boolean isTimeout() {
		return timeout;
	}
}
