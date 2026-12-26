package com.alanjmrt94.consolefilternext;

import java.util.regex.Pattern;

public final class StackTraceDetector {

	private static final Pattern STACK_FRAME = Pattern.compile(
		"^\\s*at\\s+(?:[\\w.]+/)?[\\w.$]+\\.[\\w$<>]+\\((?:Native Method|Unknown Source|[\\w.$]+:\\d+)\\)\\s*$"
	);
	private static final Pattern ELLIPSIS = Pattern.compile(
		"^\\s*\\.\\.\\.\\s+\\d+\\s+(?:more|common frames omitted)\\s*$"
	);
	private static final Pattern CAUSED_BY = Pattern.compile(
		"^\\s*Caused by:\\s+[\\w.$]+.*$"
	);
	private static final Pattern SUPPRESSED = Pattern.compile(
		"^\\s*Suppressed:\\s+[\\w.$]+.*$"
	);

	private StackTraceDetector() {
	}

	/**
	 * Stack embebido en un mensaje (mismo criterio que 4.2.0).
	 * No trata un {@code at } suelto como stack.
	 */
	public static boolean looksLikeStackTrace(String text) {
		if (text == null || text.isEmpty()) {
			return false;
		}
		return text.contains("\tat ")
			|| text.contains("Caused by:")
			|| text.contains("Exception in thread")
			|| text.contains("Suppressed:");
	}

	/**
	 * Línea suelta de stack con forma de frame Java.
	 */
	public static boolean isContinuationLine(String text) {
		if (text == null || text.isEmpty()) {
			return false;
		}
		return STACK_FRAME.matcher(text).matches()
			|| CAUSED_BY.matcher(text).matches()
			|| SUPPRESSED.matcher(text).matches()
			|| ELLIPSIS.matcher(text).matches();
	}
}
