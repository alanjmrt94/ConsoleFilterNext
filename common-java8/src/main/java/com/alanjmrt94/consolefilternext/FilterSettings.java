package com.alanjmrt94.consolefilternext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Opciones de runtime del motor, independientes del loader.
 */
public final class FilterSettings {

	public static final int DEFAULT_MAX_REGEX_LENGTH = 512;
	public static final int DEFAULT_MAX_FILTERS_PER_LIST = 512;
	public static final long DEFAULT_MAX_IMPORT_BYTES = 1048576L;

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
	private final int maxRegexLength;
	private final int maxFiltersPerList;
	private final long maxImportBytes;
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
		this.maxRegexLength = builder.maxRegexLength;
		this.maxFiltersPerList = builder.maxFiltersPerList;
		this.maxImportBytes = builder.maxImportBytes;
		this.neverFilters = Collections.unmodifiableList(new ArrayList<String>(builder.neverFilters));
		this.modIdContainsFilters = Collections.unmodifiableList(new ArrayList<String>(builder.modIdContainsFilters));
		this.activeProfile = FilterProfiles.sanitize(builder.activeProfile);
	}

	public static Builder builder() {
		return new Builder();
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

	public int maxRegexLength() {
		return maxRegexLength;
	}

	public int maxFiltersPerList() {
		return maxFiltersPerList;
	}

	public long maxImportBytes() {
		return maxImportBytes;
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
		private int maxRegexLength = DEFAULT_MAX_REGEX_LENGTH;
		private int maxFiltersPerList = DEFAULT_MAX_FILTERS_PER_LIST;
		private long maxImportBytes = DEFAULT_MAX_IMPORT_BYTES;
		private List<String> neverFilters = Collections.emptyList();
		private List<String> modIdContainsFilters = Collections.emptyList();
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

		public Builder maxRegexLength(int value) {
			this.maxRegexLength = value > 0 ? value : DEFAULT_MAX_REGEX_LENGTH;
			return this;
		}

		public Builder maxFiltersPerList(int value) {
			this.maxFiltersPerList = value > 0 ? value : DEFAULT_MAX_FILTERS_PER_LIST;
			return this;
		}

		public Builder maxImportBytes(long value) {
			this.maxImportBytes = value > 0 ? value : DEFAULT_MAX_IMPORT_BYTES;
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
	}
}
