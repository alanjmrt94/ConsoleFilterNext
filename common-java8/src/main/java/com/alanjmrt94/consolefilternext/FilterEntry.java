package com.alanjmrt94.consolefilternext;

import java.util.Locale;
import java.util.regex.Pattern;

public interface FilterEntry {

	public static FilterEntry regex(final Pattern pattern) {
		return regex(pattern, FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS);
	}

	public static FilterEntry regex(final Pattern pattern, final long timeoutMillis) {
		return new FilterEntry() {
			@Override
			public boolean shouldFilter(LogMessage message) {
				return TimedRegex.find(pattern, message.getFullMessage(), timeoutMillis);
			}
		};
	}

	public static FilterEntry regex(String regex, boolean ignoreCase) {
		int flags = ignoreCase ? Pattern.CASE_INSENSITIVE : 0;
		return regex(Pattern.compile(regex, flags));
	}

	public static FilterEntry wildcard(String wildcard, boolean ignoreCase) {
		if (ignoreCase) {
			String needle = wildcard.toLowerCase(Locale.ROOT);
			return message -> message.getFullMessage().toLowerCase(Locale.ROOT).contains(needle);
		}
		return message -> message.getFullMessage().contains(wildcard);
	}

	public static FilterEntry level(String level) {
		return message -> message.getLevel().equalsIgnoreCase(level);
	}

	public static FilterEntry thread(String thread, boolean ignoreCase) {
		if (ignoreCase) {
			String needle = thread.toLowerCase(Locale.ROOT);
			return message -> message.getThread() != null
				&& message.getThread().toLowerCase(Locale.ROOT).contains(needle);
		}
		return message -> message.getThread() != null && message.getThread().contains(thread);
	}

	public static FilterEntry source(String source, boolean ignoreCase) {
		if (ignoreCase) {
			String needle = source.toLowerCase(Locale.ROOT);
			return message -> message.getSource() != null
				&& message.getSource().toLowerCase(Locale.ROOT).contains(needle);
		}
		return message -> message.getSource() != null && message.getSource().contains(source);
	}

	public static FilterEntry logger(String logger, boolean ignoreCase) {
		return source(logger, ignoreCase);
	}

	public static FilterEntry modId(String modId) {
		return message -> ModIdResolver.messageFromMod(message.getSource(), modId);
	}

	public static FilterEntry modIdContains(String fragment) {
		return message -> ModIdResolver.messageContainsModId(message.getSource(), fragment);
	}

	boolean shouldFilter(LogMessage message);
}
