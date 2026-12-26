package com.alanjmrt94.consolefilternext;

import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class RegexValidator {

	private RegexValidator() {
	}

	public static Optional<String> validate(String pattern, boolean ignoreCase) {
		if (pattern == null || Strings.isBlank(pattern)) {
			return Optional.empty();
		}
		if (looksCatastrophic(pattern)) {
			return Optional.of("nested quantifiers");
		}
		try {
			int flags = ignoreCase ? Pattern.CASE_INSENSITIVE : 0;
			Pattern.compile(pattern, flags);
			return Optional.empty();
		} catch (PatternSyntaxException exception) {
			return Optional.of(exception.getDescription());
		}
	}

	public static boolean isValid(String pattern, boolean ignoreCase) {
		return !validate(pattern, ignoreCase).isPresent();
	}

	public static String describeError(String pattern, boolean ignoreCase) {
		return validate(pattern, ignoreCase).orElse("");
	}

	static boolean looksCatastrophic(String pattern) {
		return pattern != null && NESTED_QUANTIFIER.matcher(pattern).find();
	}

	private static final Pattern NESTED_QUANTIFIER = Pattern.compile(
		"\\((?:[^()\\\\]|\\\\.)*[+*](?:[^()\\\\]|\\\\.)*\\)[+*{]"
	);
}
