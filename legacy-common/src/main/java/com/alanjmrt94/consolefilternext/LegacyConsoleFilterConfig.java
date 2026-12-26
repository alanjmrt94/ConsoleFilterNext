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
	private java.nio.file.Path configPath;

	public void loadFrom(java.nio.file.Path configPath) {
		this.configPath = configPath;
		try {
			ConfigFileHelper.upgradeLegacyConfigIfNeeded(configPath);
		} catch (java.io.IOException exception) {
			// Si el upgrade falla, se sigue con el archivo original.
		}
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
		if (configPath != null) {
			try {
				ConfigFileHelper.upgradeLegacyConfigIfNeeded(configPath);
			} catch (java.io.IOException exception) {
				// Si el upgrade falla, se recarga el archivo original.
			}
		}
		if (fileConfig != null) {
			fileConfig.load();
			ensureDefaults(fileConfig);
			fileConfig.save();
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
				.filterLatestLog(getBoolean("general.filterLatestLog", defaultFilterLatestLog()))
				.skipMessagesWithStackTrace(getBoolean("general.skipMessagesWithStackTrace", false))
				.hideStackContinuations(getBoolean("general.hideStackContinuations", true))
				.filterSystemStreams(getBoolean("general.filterSystemStreams", true))
				.allowFileCommands(getBoolean("general.allowFileCommands", true))
				.protectErrorLogs(getBoolean("general.protectErrorLogs", false))
				.protectStartupLogs(getBoolean("general.protectStartupLogs", true))
				.maxRegexLength(getInt("general.maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH))
				.maxFiltersPerList(getInt("general.maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST))
				.maxImportBytes(getLong("general.maxImportBytes", FilterSettings.DEFAULT_MAX_IMPORT_BYTES))
				.regexMatchTimeoutMillis(getLong("general.regexMatchTimeoutMillis", FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS))
				.commandPermissionLevel(getInt("general.commandPermissionLevel", CommandAccess.DEFAULT_PERMISSION_LEVEL))
				.consoleCharset(getString("general.consoleCharset", ""))
				.neverFilters(FilterSettings.mergeLists(copyList(getStringList("general.neverFilters")), profileList("neverFilters")))
				.modIdContainsFilters(FilterSettings.mergeLists(copyList(getStringList("general.modIdContainsFilters")), profileList("modIdContainsFilters")))
				.activeProfile(getEffectiveProfile())
				.build()
		);
	}

	private static void ensureDefaults(CommentedConfig config) {
		ConfigFileHelper.sanitizeActiveProfile(config);
		config.set("general.ignoreCase", config.getOrElse("general.ignoreCase", false));
		config.set("general.whitelistMode", config.getOrElse("general.whitelistMode", false));
		config.set("general.filterLatestLog", config.getOrElse("general.filterLatestLog", defaultFilterLatestLog()));
		config.set("general.skipMessagesWithStackTrace", config.getOrElse("general.skipMessagesWithStackTrace", false));
		config.set("general.enabled", config.getOrElse("general.enabled", true));
		config.set("general.hideStackContinuations", config.getOrElse("general.hideStackContinuations", true));
		config.set("general.filterSystemStreams", config.getOrElse("general.filterSystemStreams", true));
		config.set("general.allowFileCommands", config.getOrElse("general.allowFileCommands", true));
		config.set("general.protectErrorLogs", config.getOrElse("general.protectErrorLogs", false));
		config.set("general.maxRegexLength", config.getOrElse("general.maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH));
		config.set("general.maxFiltersPerList", config.getOrElse("general.maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST));
		config.set("general.maxImportBytes", config.getOrElse("general.maxImportBytes", FilterSettings.DEFAULT_MAX_IMPORT_BYTES));
		config.set("general.protectStartupLogs", config.getOrElse("general.protectStartupLogs", true));
		config.set("general.regexMatchTimeoutMillis", config.getOrElse("general.regexMatchTimeoutMillis", FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS));
		config.set("general.commandPermissionLevel", config.getOrElse("general.commandPermissionLevel", CommandAccess.DEFAULT_PERMISSION_LEVEL));
		config.set("general.consoleCharset", config.getOrElse("general.consoleCharset", ""));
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
			ensureList(config, "profiles." + profile + ".neverFilters");
			ensureList(config, "profiles." + profile + ".modIdContainsFilters");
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
		return ConfigFileHelper.readBoolean(fileConfig, path, fallback);
	}

	private int getInt(String path, int fallback) {
		return ConfigFileHelper.readInt(fileConfig, path, fallback);
	}

	private String getString(String path, String fallback) {
		return ConfigFileHelper.readString(fileConfig, path, fallback);
	}

	private long getLong(String path, long fallback) {
		return ConfigFileHelper.readLong(fileConfig, path, fallback);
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
	public FilterEvaluation evaluatePlainDryRun(String text) {
		return engine.evaluatePlainDryRun(text);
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

	@Override
	public int getCommandPermissionLevel() {
		return engine.getCommandPermissionLevel();
	}

	@Override
	public String getConsoleCharset() {
		return engine.getConsoleCharset();
	}

	private List<String> profileList(String key) {
		String profile = getEffectiveProfile();
		if (FilterProfiles.DEFAULT.equals(profile)) {
			return java.util.Collections.emptyList();
		}
		return copyList(getStringList("profiles." + profile + "." + key));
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

	private static boolean defaultFilterLatestLog() {
		return FilterSettings.defaultFilterLatestLog(dedicatedServer());
	}

	private static boolean dedicatedServer() {
		try {
			Class<?> fabric = Class.forName("net.fabricmc.loader.api.FabricLoader");
			Object loader = fabric.getMethod("getInstance").invoke(null);
			Object env = fabric.getMethod("getEnvironmentType").invoke(loader);
			return env != null && "SERVER".equals(String.valueOf(env));
		} catch (Throwable ignored) {
		}
		String[] handlers = new String[] {
			"net.minecraftforge.fml.common.FMLCommonHandler",
			"cpw.mods.fml.common.FMLCommonHandler"
		};
		for (int i = 0; i < handlers.length; i++) {
			try {
				Class<?> type = Class.forName(handlers[i]);
				Object handler = type.getMethod("instance").invoke(null);
				Object side = type.getMethod("getSide").invoke(handler);
				return side != null && "SERVER".equals(String.valueOf(side));
			} catch (Throwable ignored) {
			}
		}
		return false;
	}
}
