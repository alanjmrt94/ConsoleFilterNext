package com.alanjmrt94.consolefilternext;

/**
 * Se lanza cuando un match de regex supera {@code regexMatchTimeoutMillis}.
 */
public final class RegexTimeoutException extends RuntimeException {

	public RegexTimeoutException() {
		super("regex match timed out");
	}
}
