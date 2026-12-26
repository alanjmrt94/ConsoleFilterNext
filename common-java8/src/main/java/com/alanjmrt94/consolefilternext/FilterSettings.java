package com.alanjmrt94.consolefilternext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Opciones de runtime del motor, independientes del loader.
 */
public final class FilterSettings {

	public static final int DEFAULT_MAX_REGEX_LENGTH = 512;
	public static final int MAX_MAX_REGEX_LENGTH = 4096;
	public static final int DEFAULT_MAX_FILTERS_PER_LIST = 512;
	public static final int MAX_MAX_FILTERS_PER_LIST = 4096;
	public static final long DEFAULT_MAX_IMPORT_BYTES = 1_048_576L;
	public static final long MAX_MAX_IMPORT_BYTES = 16_777_216L;
	public static final long DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS = 50L;
	public static final long MAX_REGEX_MATCH_TIMEOUT_MILLIS = 5_000L;

	public static final FilterSettings DEFAULTS = builder().build();

	private final boolean enabled;
	private final boolean ignoreCase;
	private final boolean whitelistMode;
	private final boolean filterLatestLog;
	private final boolean skipMessagesWithStackTrace;
	private final boolean hideStackContinuations;
	private final boolean filterSystemStreams;
	private final boolean allowFileCommands;
	private final boolean protectErrorLogs;
	private final boolean protectStartupLogs;
	private final int maxRegexLength;
	private final int maxFiltersPerList;
	private final long maxImportBytes;
	private final long regexMatchTimeoutMillis;
	private final int commandPermissionLevel;
	private final String consoleCharset;
	private final List<String> neverFilters;
	private final List<String> modIdContainsFilters;
	private final String activeProfile;

	private FilterSettings(Builder builder) {
		this.enabled = builder.enabled;
		this.ignoreCase = builder.ignoreCase;
		this.whitelistMode = builder.whitelistMode;
		this.filterLatestLog = builder.filterLatestLog;
		this.skipMessagesWithStackTrace = builder.skipMessagesWithStackTrace;
		this.hideStackContinuations = builder.hideStackContinuations;
		this.filterSystemStreams = builder.filterSystemStreams;
		this.allowFileCommands = builder.allowFileCommands;
		this.protectErrorLogs = builder.protectErrorLogs;
		this.protectStartupLogs = builder.protectStartupLogs;
		this.maxRegexLength = builder.maxRegexLength;
		this.maxFiltersPerList = builder.maxFiltersPerList;
		this.maxImportBytes = builder.maxImportBytes;
		this.regexMatchTimeoutMillis = builder.regexMatchTimeoutMillis;
		this.commandPermissionLevel = builder.commandPermissionLevel;
		this.consoleCharset = builder.consoleCharset;
		this.neverFilters = Collections.unmodifiableList(new ArrayList<>(builder.neverFilters));
		this.modIdContainsFilters = Collections.unmodifiableList(new ArrayList<>(builder.modIdContainsFilters));
		this.activeProfile = FilterProfiles.sanitize(builder.activeProfile);
	}

	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Default de {@code filterLatestLog}: {@code true} en cliente, {@code false} en dedicated.
	 * Un valor ya persistido en el TOML no se pisa.
	 */
	public static boolean defaultFilterLatestLog(boolean dedicatedServer) {
		return !dedicatedServer;
	}

	public static FilterSettings legacy(
			boolean ignoreCase,
			boolean whitelistMode,
			boolean filterLatestLog,
			boolean skipMessagesWithStackTrace,
			String activeProfile) {
		return builder()
			.ignoreCase(ignoreCase)
			.whitelistMode(whitelistMode)
			.filterLatestLog(filterLatestLog)
			.skipMessagesWithStackTrace(skipMessagesWithStackTrace)
			.activeProfile(activeProfile)
			.build();
	}

	public static List<String> mergeLists(List<String> general, List<String> profile) {
		LinkedHashSet<String> merged = new LinkedHashSet<>();
		addAll(merged, general);
		addAll(merged, profile);
		return new ArrayList<>(merged);
	}

	private static void addAll(LinkedHashSet<String> target, List<String> values) {
		if (values == null) {
			return;
		}
		for (String value : values) {
			if (value != null && !value.isEmpty()) {
				target.add(value);
			}
		}
	}

	public boolean enabled() {
		return enabled;
	}

	public boolean ignoreCase() {
		return ignoreCase;
	}

	public boolean whitelistMode() {
		return whitelistMode;
	}

	public boolean filterLatestLog() {
		return filterLatestLog;
	}

	public boolean skipMessagesWithStackTrace() {
		return skipMessagesWithStackTrace;
	}

	public boolean hideStackContinuations() {
		return hideStackContinuations;
	}

	public boolean filterSystemStreams() {
		return filterSystemStreams;
	}

	public boolean allowFileCommands() {
		return allowFileCommands;
	}

	public boolean protectErrorLogs() {
		return protectErrorLogs;
	}

	public boolean protectStartupLogs() {
		return protectStartupLogs;
	}

	public int maxRegexLength() {
		return maxRegexLength;
	}

	public int maxFiltersPerList() {
		return maxFiltersPerList;
	}

	public long maxImportBytes() {
		return maxImportBytes;
	}

	public long regexMatchTimeoutMillis() {
		return regexMatchTimeoutMillis;
	}

	public int commandPermissionLevel() {
		return commandPermissionLevel;
	}

	public String consoleCharset() {
		return consoleCharset;
	}

	public List<String> neverFilters() {
		return neverFilters;
	}

	public List<String> modIdContainsFilters() {
		return modIdContainsFilters;
	}

	public String activeProfile() {
		return activeProfile;
	}

	public static final class Builder {
		private boolean enabled = true;
		private boolean ignoreCase;
		private boolean whitelistMode;
		private boolean filterLatestLog = true;
		private boolean skipMessagesWithStackTrace;
		private boolean hideStackContinuations = true;
		private boolean filterSystemStreams = true;
		private boolean allowFileCommands = true;
		private boolean protectErrorLogs;
		private boolean protectStartupLogs = true;
		private int maxRegexLength = DEFAULT_MAX_REGEX_LENGTH;
		private int maxFiltersPerList = DEFAULT_MAX_FILTERS_PER_LIST;
		private long maxImportBytes = DEFAULT_MAX_IMPORT_BYTES;
		private long regexMatchTimeoutMillis = DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS;
		private int commandPermissionLevel = CommandAccess.DEFAULT_PERMISSION_LEVEL;
		private String consoleCharset = "";
		private List<String> neverFilters = Collections.<String>emptyList();
		private List<String> modIdContainsFilters = Collections.<String>emptyList();
		private String activeProfile = FilterProfiles.DEFAULT;

		public Builder enabled(boolean value) {
			this.enabled = value;
			return this;
		}

		public Builder ignoreCase(boolean value) {
			this.ignoreCase = value;
			return this;
		}

		public Builder whitelistMode(boolean value) {
			this.whitelistMode = value;
			return this;
		}

		public Builder filterLatestLog(boolean value) {
			this.filterLatestLog = value;
			return this;
		}

		public Builder skipMessagesWithStackTrace(boolean value) {
			this.skipMessagesWithStackTrace = value;
			return this;
		}

		public Builder hideStackContinuations(boolean value) {
			this.hideStackContinuations = value;
			return this;
		}

		public Builder filterSystemStreams(boolean value) {
			this.filterSystemStreams = value;
			return this;
		}

		public Builder allowFileCommands(boolean value) {
			this.allowFileCommands = value;
			return this;
		}

		public Builder protectErrorLogs(boolean value) {
			this.protectErrorLogs = value;
			return this;
		}

		public Builder protectStartupLogs(boolean value) {
			this.protectStartupLogs = value;
			return this;
		}

		public Builder maxRegexLength(int value) {
			this.maxRegexLength = clampInt(value, DEFAULT_MAX_REGEX_LENGTH, MAX_MAX_REGEX_LENGTH);
			return this;
		}

		public Builder maxFiltersPerList(int value) {
			this.maxFiltersPerList = clampInt(value, DEFAULT_MAX_FILTERS_PER_LIST, MAX_MAX_FILTERS_PER_LIST);
			return this;
		}

		public Builder maxImportBytes(long value) {
			this.maxImportBytes = clampLong(value, DEFAULT_MAX_IMPORT_BYTES, MAX_MAX_IMPORT_BYTES);
			return this;
		}

		public Builder regexMatchTimeoutMillis(long value) {
			this.regexMatchTimeoutMillis = clampLong(value, DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS, MAX_REGEX_MATCH_TIMEOUT_MILLIS);
			return this;
		}

		public Builder commandPermissionLevel(int value) {
			this.commandPermissionLevel = CommandAccess.sanitizePermissionLevel(value);
			return this;
		}

		public Builder consoleCharset(String value) {
			this.consoleCharset = value != null ? value.trim() : "";
			return this;
		}

		public Builder neverFilters(List<String> values) {
			this.neverFilters = values != null ? values : Collections.<String>emptyList();
			return this;
		}

		public Builder modIdContainsFilters(List<String> values) {
			this.modIdContainsFilters = values != null ? values : Collections.<String>emptyList();
			return this;
		}

		public Builder activeProfile(String value) {
			this.activeProfile = value;
			return this;
		}

		public FilterSettings build() {
			return new FilterSettings(this);
		}

		private static int clampInt(int value, int fallback, int max) {
			if (value <= 0) {
				return fallback;
			}
			return Math.min(value, max);
		}

		private static long clampLong(long value, long fallback, long max) {
			if (value <= 0L) {
				return fallback;
			}
			return Math.min(value, max);
		}
	}
}
