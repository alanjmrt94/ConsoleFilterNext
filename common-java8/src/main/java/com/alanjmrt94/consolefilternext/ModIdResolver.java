package com.alanjmrt94.consolefilternext;

public final class ModIdResolver {

	private static volatile ModIdLookup lookup = (source, modId) -> false;

	private ModIdResolver() {
	}

	public static void setLookup(ModIdLookup modIdLookup) {
		lookup = modIdLookup != null ? modIdLookup : (source, modId) -> false;
	}

	public static ModIdLookup getLookup() {
		return lookup;
	}

	/**
	 * Coincidencia por substring: el fragmento puede aparecer en cualquier parte del logger.
	 */
	public static boolean messageContainsModId(String source, String fragment) {
		if (source == null || fragment == null || Strings.isBlank(fragment)) {
			return false;
		}
		return source.toLowerCase().contains(fragment.toLowerCase());
	}

	public static boolean messageFromMod(String source, String modId) {
		if (source == null || modId == null || Strings.isBlank(modId)) {
			return false;
		}

		if (matchesHeuristic(source, modId)) {
			return true;
		}

		try {
			return lookup.matchesNamespace(source, modId);
		} catch (Exception ignored) {
			return false;
		}
	}

	static boolean matchesHeuristic(String source, String modId) {
		if (source.equalsIgnoreCase(modId)) {
			return true;
		}
		return containsModIdToken(source, modId);
	}

	/**
	 * El mod id tiene que aparecer como token: límite no alfanumérico,
	 * camelCase o paso de letra a dígito. Evita que un id corto pegue
	 * dentro de otro nombre ({@code in} en {@code minecraft}).
	 */
	static boolean containsModIdToken(String source, String modId) {
		String lowerSource = source.toLowerCase();
		String lowerModId = modId.toLowerCase();
		int from = 0;
		while (from <= lowerSource.length() - lowerModId.length()) {
			int index = lowerSource.indexOf(lowerModId, from);
			if (index < 0) {
				return false;
			}
			int end = index + lowerModId.length();
			boolean startOk = index == 0 || isBoundary(source.charAt(index - 1), source.charAt(index));
			boolean endOk = end == source.length() || isBoundary(source.charAt(end - 1), source.charAt(end));
			if (startOk && endOk) {
				return true;
			}
			from = index + 1;
		}
		return false;
	}

	private static boolean isBoundary(char left, char right) {
		if (!isModIdChar(left) || !isModIdChar(right)) {
			return true;
		}
		if (isLowerLetter(left) && isUpperLetter(right)) {
			return true;
		}
		return isLetter(left) && isDigit(right);
	}

	private static boolean isModIdChar(char value) {
		return isLetter(value) || isDigit(value) || value == '_';
	}

	private static boolean isLetter(char value) {
		return isLowerLetter(value) || isUpperLetter(value);
	}

	private static boolean isLowerLetter(char value) {
		return value >= 'a' && value <= 'z';
	}

	private static boolean isUpperLetter(char value) {
		return value >= 'A' && value <= 'Z';
	}

	private static boolean isDigit(char value) {
		return value >= '0' && value <= '9';
	}
}
