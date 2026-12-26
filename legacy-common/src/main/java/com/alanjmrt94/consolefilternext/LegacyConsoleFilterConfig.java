package com.alanjmrt94.consolefilternext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;

/**
 * Adaptador NightConfig/TOML → {@link FilterEngine} para Forge legacy (1.12.2 / 1.8.9).
 */
public final class LegacyConsoleFilterConfig implements FilterConfigView {

	public static final String PROFILE_DEFAULT = FilterProfiles.DEFAULT;
	public static final String PROFILE_DEBUG = FilterProfiles.DEBUG;
	public static final String PROFILE_PRODUCTION = FilterProfiles.PRODUCTION;
	public static final String CONFIG_FILE_NAME = FilterProfiles.CONFIG_FILE_NAME;

	private final FilterEngine engine = new FilterEngine();
	private CommentedFileConfig fileConfig;
	private String profileOverride;

	public void loadFrom(java.nio.file.Path configPath) {
		fileConfig = CommentedFileConfig.builder(configPath)
			.sync()
			.autosave()
			.writingMode(com.electronwill.nightconfig.core.io.WritingMode.REPLACE)
			.build();
		fileConfig.load();
		ensureDefaults(fileConfig);
		fileConfig.save();
		reloadEngine();
	}

	public void reloadFromDisk() {
		if (fileConfig != null) {
			fileConfig.load();
			ConfigFileHelper.sanitizeActiveProfile(fileConfig);
		}
		profileOverride = null;
		reloadEngine();
	}

	private void reloadEngine() {
		FilterLists lists = resolveActiveLists();
		engine.reload(
			lists,
			FilterSettings.builder()
				.enabled(getBoolean("general.enabled", true))
				.ignoreCase(getBoolean("general.ignoreCase", false))
				.whitelistMode(getBoolean("general.whitelistMode", false))
				.filterLatestLog(getBoolean("general.filterLatestLog", true))
				.skipMessagesWithStackTrace(getBoolean("general.skipMessagesWithStackTrace", false))
				.hideStackContinuations(getBoolean("general.hideStackContinuations", true))
				.filterSystemStreams(getBoolean("general.filterSystemStreams", true))
				.allowFileCommands(getBoolean("general.allowFileCommands", true))
				.protectErrorLogs(getBoolean("general.protectErrorLogs", false))
				.maxRegexLength(getInt("general.maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH))
				.maxFiltersPerList(getInt("general.maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST))
				.maxImportBytes(getLong("general.maxImportBytes", FilterSettings.DEFAULT_MAX_IMPORT_BYTES))
				.neverFilters(copyList(getStringList("general.neverFilters")))
				.modIdContainsFilters(copyList(getStringList("general.modIdContainsFilters")))
				.activeProfile(getEffectiveProfile())
				.build()
		);
	}

	private static void ensureDefaults(CommentedConfig config) {
		ConfigFileHelper.sanitizeActiveProfile(config);
		config.set("general.ignoreCase", config.getOrElse("general.ignoreCase", false));
		config.set("general.whitelistMode", config.getOrElse("general.whitelistMode", false));
		config.set("general.filterLatestLog", config.getOrElse("general.filterLatestLog", true));
		config.set("general.skipMessagesWithStackTrace", config.getOrElse("general.skipMessagesWithStackTrace", false));
		config.set("general.enabled", config.getOrElse("general.enabled", true));
		config.set("general.hideStackContinuations", config.getOrElse("general.hideStackContinuations", true));
		config.set("general.filterSystemStreams", config.getOrElse("general.filterSystemStreams", true));
		config.set("general.allowFileCommands", config.getOrElse("general.allowFileCommands", true));
		config.set("general.protectErrorLogs", config.getOrElse("general.protectErrorLogs", false));
		config.set("general.maxRegexLength", config.getOrElse("general.maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH));
		config.set("general.maxFiltersPerList", config.getOrElse("general.maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST));
		config.set("general.maxImportBytes", config.getOrElse("general.maxImportBytes", FilterSettings.DEFAULT_MAX_IMPORT_BYTES));
		ensureList(config, "general.neverFilters");
		ensureList(config, "general.modIdContainsFilters");
		ensureList(config, "general.basicFilters");
		ensureList(config, "general.regexFilters");
		ensureList(config, "general.levelFilters");
		ensureList(config, "general.threadFilters");
		ensureList(config, "general.sourceFilters");
		ensureList(config, "general.loggerFilters");
		ensureList(config, "general.modIdFilters");
		for (String profile : Arrays.asList(PROFILE_DEBUG, PROFILE_PRODUCTION)) {
			ensureList(config, "profiles." + profile + ".basicFilters");
			ensureList(config, "profiles." + profile + ".regexFilters");
			ensureList(config, "profiles." + profile + ".levelFilters");
			ensureList(config, "profiles." + profile + ".threadFilters");
			ensureList(config, "profiles." + profile + ".sourceFilters");
			ensureList(config, "profiles." + profile + ".loggerFilters");
			ensureList(config, "profiles." + profile + ".modIdFilters");
		}
	}

	private static void ensureList(CommentedConfig config, String path) {
		if (!config.contains(path)) {
			config.set(path, new ArrayList<String>());
		}
	}

	private FilterLists resolveActiveLists() {
		String profile = getEffectiveProfile();
		String prefix;
		if (FilterProfiles.DEBUG.equals(profile)) {
			prefix = "profiles.debug.";
		} else if (FilterProfiles.PRODUCTION.equals(profile)) {
			prefix = "profiles.production.";
		} else {
			prefix = "general.";
		}
		return new FilterLists(
			copyList(getStringList(prefix + "basicFilters")),
			copyList(getStringList(prefix + "regexFilters")),
			copyList(getStringList(prefix + "levelFilters")),
			copyList(getStringList(prefix + "threadFilters")),
			copyList(getStringList(prefix + "sourceFilters")),
			copyList(getStringList(prefix + "loggerFilters")),
			copyList(getStringList(prefix + "modIdFilters"))
		);
	}

	@SuppressWarnings("unchecked")
	private List<String> getStringList(String path) {
		Object value = fileConfig.get(path);
		if (value instanceof List) {
			List<?> list = (List<?>) value;
			List<String> result = new ArrayList<String>();
			for (Object entry : list) {
				if (entry != null) {
					result.add(String.valueOf(entry));
				}
			}
			return result;
		}
		return Collections.emptyList();
	}

	private static List<String> copyList(List<String> values) {
		return new ArrayList<String>(values);
	}

	private boolean getBoolean(String path, boolean fallback) {
		Boolean value = fileConfig.get(path);
		return value != null ? value : fallback;
	}

	private int getInt(String path, int fallback) {
		Object value = fileConfig.get(path);
		return value instanceof Number ? ((Number) value).intValue() : fallback;
	}

	private long getLong(String path, long fallback) {
		Object value = fileConfig.get(path);
		return value instanceof Number ? ((Number) value).longValue() : fallback;
	}


	@Override
	public FilterEvaluation evaluate(LogMessage message) {
		return engine.evaluate(message);
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return engine.shouldFilter(message);
	}

	@Override
	public FilterEvaluation evaluatePlain(String text) {
		return engine.evaluatePlain(text);
	}

	@Override
	public boolean isFilterLatestLog() {
		return engine.isFilterLatestLog();
	}

	@Override
	public boolean isSkipMessagesWithStackTrace() {
		return engine.isSkipMessagesWithStackTrace();
	}

	@Override
	public boolean isEnabled() {
		return engine.isEnabled();
	}

	@Override
	public boolean isFilterSystemStreams() {
		return engine.isFilterSystemStreams();
	}

	@Override
	public boolean isAllowFileCommands() {
		return engine.isAllowFileCommands();
	}

	@Override
	public long getMaxImportBytes() {
		return engine.getMaxImportBytes();
	}

	public boolean shouldFilterPlain(String text) {
		return engine.shouldFilterPlain(text);
	}

	public void setProfileOverride(String profile) {
		if (profile == null || Strings.isBlank(profile) || PROFILE_DEFAULT.equals(profile)) {
			profileOverride = null;
		} else {
			profileOverride = FilterProfiles.sanitize(profile);
		}
		reloadEngine();
	}

	public void clearProfileOverride() {
		profileOverride = null;
	}

	public String getEffectiveProfile() {
		if (profileOverride != null) {
			return FilterProfiles.sanitize(profileOverride);
		}
		String configured = fileConfig.get("general.activeProfile");
		return FilterProfiles.sanitize(configured);
	}

	public int filterCount() {
		return engine.filterCount();
	}

	public FilterSummary getSummary() {
		return engine.getSummary();
	}

	public FilterEngine getEngine() {
		return engine;
	}

	public CommentedFileConfig getFileConfig() {
		return fileConfig;
	}
}
