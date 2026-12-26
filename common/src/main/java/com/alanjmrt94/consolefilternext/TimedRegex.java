package com.alanjmrt94.consolefilternext;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Match de regex con tope de tiempo. Si se agota, la línea se deja pasar.
 */
public final class TimedRegex {

	private static final Logger LOGGER = Logger.getLogger("ConsoleFilterNext");
	private static final AtomicBoolean WARNED = new AtomicBoolean();

	private TimedRegex() {
	}

	public static boolean find(Pattern pattern, String text, long timeoutMillis) {
		if (pattern == null || text == null) {
			return false;
		}
		try {
			if (timeoutMillis <= 0L) {
				return pattern.matcher(text).find();
			}
			return pattern.matcher(new TimeoutCharSequence(text, timeoutMillis)).find();
		} catch (RegexTimeoutException ignored) {
			if (WARNED.compareAndSet(false, true)) {
				LOGGER.warning("Regex match timed out; the line was left visible. Check regexFilters.");
			}
			return false;
		}
	}

	static void resetWarningForTests() {
		WARNED.set(false);
	}
}
