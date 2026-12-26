package com.alanjmrt94.consolefilternext.client.config;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.alanjmrt94.consolefilternext.CommandAccess;
import com.alanjmrt94.consolefilternext.ConfigFileHelper;
import com.alanjmrt94.consolefilternext.ConfigPreset;
import com.alanjmrt94.consolefilternext.FilterProfiles;
import com.alanjmrt94.consolefilternext.FilterSettings;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;

public class ConfigEditorModel {

	public static final List<String> PROFILE_OPTIONS = FilterProfiles.ALL;

	public static final List<String> FILTER_LIST_KEYS = List.of(
		"basicFilters",
		"regexFilters",
		"levelFilters",
		"threadFilters",
		"sourceFilters",
		"loggerFilters",
		"modIdFilters",
		"modIdContainsFilters",
		"neverFilters"
	);

	private final CommentedFileConfig fileConfig;
	private String editingProfile = FilterProfiles.DEFAULT;
	private String profileNotice = "";

	public ConfigEditorModel(CommentedFileConfig fileConfig) {
		this.fileConfig = fileConfig;
		this.editingProfile = getString("general.activeProfile", FilterProfiles.DEFAULT);
	}

	public void save(Path configPath) {
		fileConfig.save();
	}

	public static ConfigEditorModel load(Path configPath) {
		CommentedFileConfig config = CommentedFileConfig.builder(configPath).sync().build();
		config.load();
		Object raw = config.get("general.activeProfile");
		String configured = raw == null ? null : String.valueOf(raw);
		ConfigFileHelper.sanitizeActiveProfile(config);
		ConfigEditorModel model = new ConfigEditorModel(config);
		if (configured != null && !configured.equals(FilterProfiles.sanitize(configured))) {
			config.save();
			model.profileNotice = ConfigFileHelper.unknownProfileNotice(configured);
		}
		return model;
	}

	public String getProfileNotice() {
		return profileNotice;
	}

	public void applyPreset(ConfigPreset preset, Path configPath) throws IOException {
		ConfigFileHelper.applyPresetToml(configPath, preset.getToml());
		fileConfig.load();
		editingProfile = getActiveProfile();
	}

	public void importFrom(Path sourcePath, Path configPath) throws IOException {
		if (isAllowFileCommands() && sourcePath.isAbsolute()) {
			ConfigFileHelper.importConfigAnywhere(sourcePath, configPath, getMaxImportBytes());
		} else {
			ConfigFileHelper.importConfig(sourcePath, configPath, getMaxImportBytes());
		}
		fileConfig.load();
		editingProfile = getActiveProfile();
	}

	public void exportTo(Path targetPath, Path configPath) throws IOException {
		save(configPath);
		if (isAllowFileCommands() && targetPath.isAbsolute()) {
			ConfigFileHelper.exportConfigAnywhere(configPath, targetPath);
		} else {
			ConfigFileHelper.exportConfig(configPath, targetPath);
		}
	}

	public String getEditingProfile() {
		return editingProfile;
	}

	public void setEditingProfile(String profile) {
		editingProfile = profile;
	}

	public void cycleEditingProfile() {
		int index = PROFILE_OPTIONS.indexOf(editingProfile);
		int next = index < 0 ? 0 : (index + 1) % PROFILE_OPTIONS.size();
		editingProfile = PROFILE_OPTIONS.get(next);
	}

	public void cycleActiveProfile() {
		String current = getActiveProfile();
		int index = PROFILE_OPTIONS.indexOf(current);
		int next = index < 0 ? 0 : (index + 1) % PROFILE_OPTIONS.size();
		setActiveProfile(PROFILE_OPTIONS.get(next));
	}

	public boolean isIgnoreCase() {
		return getBoolean("general.ignoreCase", false);
	}

	public void setIgnoreCase(boolean value) {
		fileConfig.set("general.ignoreCase", value);
	}

	public boolean isWhitelistMode() {
		return getBoolean("general.whitelistMode", false);
	}

	public void setWhitelistMode(boolean value) {
		fileConfig.set("general.whitelistMode", value);
	}

	public boolean isFilterLatestLog() {
		return getBoolean("general.filterLatestLog", true);
	}

	public void setFilterLatestLog(boolean value) {
		fileConfig.set("general.filterLatestLog", value);
	}

	public boolean isSkipMessagesWithStackTrace() {
		return getBoolean("general.skipMessagesWithStackTrace", false);
	}

	public void setSkipMessagesWithStackTrace(boolean value) {
		fileConfig.set("general.skipMessagesWithStackTrace", value);
	}

	public boolean isEnabled() {
		return getBoolean("general.enabled", true);
	}

	public void setEnabled(boolean value) {
		fileConfig.set("general.enabled", value);
	}

	public boolean isHideStackContinuations() {
		return getBoolean("general.hideStackContinuations", true);
	}

	public void setHideStackContinuations(boolean value) {
		fileConfig.set("general.hideStackContinuations", value);
	}

	public boolean isFilterSystemStreams() {
		return getBoolean("general.filterSystemStreams", true);
	}

	public void setFilterSystemStreams(boolean value) {
		fileConfig.set("general.filterSystemStreams", value);
	}

	public boolean isAllowFileCommands() {
		return getBoolean("general.allowFileCommands", true);
	}

	public void setAllowFileCommands(boolean value) {
		fileConfig.set("general.allowFileCommands", value);
	}

	public boolean isProtectErrorLogs() {
		return getBoolean("general.protectErrorLogs", false);
	}

	public void setProtectErrorLogs(boolean value) {
		fileConfig.set("general.protectErrorLogs", value);
	}

	public boolean isProtectStartupLogs() {
		return getBoolean("general.protectStartupLogs", true);
	}

	public void setProtectStartupLogs(boolean value) {
		fileConfig.set("general.protectStartupLogs", value);
	}

	public int getMaxRegexLength() {
		return getInt("general.maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH);
	}

	public void setMaxRegexLength(int value) {
		fileConfig.set("general.maxRegexLength", value);
	}

	public int getMaxFiltersPerList() {
		return getInt("general.maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST);
	}

	public void setMaxFiltersPerList(int value) {
		fileConfig.set("general.maxFiltersPerList", value);
	}

	public long getMaxImportBytesValue() {
		return getMaxImportBytes();
	}

	public void setMaxImportBytes(long value) {
		fileConfig.set("general.maxImportBytes", value);
	}

	public long getRegexMatchTimeoutMillis() {
		Object value = fileConfig.get("general.regexMatchTimeoutMillis");
		return value instanceof Number number ? number.longValue() : FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS;
	}

	public void setRegexMatchTimeoutMillis(long value) {
		fileConfig.set("general.regexMatchTimeoutMillis", value);
	}

	public int getCommandPermissionLevel() {
		return CommandAccess.sanitizePermissionLevel(getInt("general.commandPermissionLevel", CommandAccess.DEFAULT_PERMISSION_LEVEL));
	}

	public void setCommandPermissionLevel(int value) {
		fileConfig.set("general.commandPermissionLevel", CommandAccess.sanitizePermissionLevel(value));
	}

	public String getConsoleCharset() {
		Object value = fileConfig.get("general.consoleCharset");
		return value instanceof String str ? str : "";
	}

	public void setConsoleCharset(String value) {
		fileConfig.set("general.consoleCharset", value == null ? "" : value.trim());
	}


	public String getActiveProfile() {
		return FilterProfiles.sanitize(getString("general.activeProfile", FilterProfiles.DEFAULT));
	}

	public void setActiveProfile(String profile) {
		fileConfig.set("general.activeProfile", profile);
	}

	public List<String> getFilterList(String listKey) {
		return new ArrayList<>(readStringList(resolveListPath(editingProfile, listKey)));
	}

	public void setFilterList(String listKey, List<String> values) {
		fileConfig.set(resolveListPath(editingProfile, listKey), new ArrayList<>(values));
	}

	public int countNonEmptyFilters(String profile) {
		int count = 0;
		for (String listKey : FILTER_LIST_KEYS) {
			for (String value : readStringList(resolveListPath(profile, listKey))) {
				if (!value.isEmpty()) {
					count++;
				}
			}
		}
		return count;
	}

	public static String resolveListPath(String profile, String listKey) {
		if (FilterProfiles.DEFAULT.equals(profile)) {
			return "general." + listKey;
		}
		return "profiles." + profile + "." + listKey;
	}

	public static String displayNameForList(String listKey) {
		return switch (listKey) {
			case "basicFilters" -> "Basic filters";
			case "regexFilters" -> "Regex filters";
			case "levelFilters" -> "Level filters";
			case "threadFilters" -> "Thread filters";
			case "sourceFilters" -> "Source filters";
			case "loggerFilters" -> "Logger filters";
			case "modIdFilters" -> "Mod id filters";
			case "modIdContainsFilters" -> "Mod id contains";
			case "neverFilters" -> "Never filters";
			default -> listKey;
		};
	}

	public static boolean isRegexList(String listKey) {
		return "regexFilters".equals(listKey);
	}


	private long getMaxImportBytes() {
		Object value = fileConfig.get("general.maxImportBytes");
		return value instanceof Number number ? number.longValue() : FilterSettings.DEFAULT_MAX_IMPORT_BYTES;
	}

	private int getInt(String path, int defaultValue) {
		Object value = fileConfig.get(path);
		return value instanceof Number number ? number.intValue() : defaultValue;
	}

	private boolean getBoolean(String path, boolean defaultValue) {
		Object value = fileConfig.get(path);
		return value instanceof Boolean bool ? bool : defaultValue;
	}

	private String getString(String path, String defaultValue) {
		Object value = fileConfig.get(path);
		return value instanceof String str && !str.isBlank() ? str : defaultValue;
	}

	@SuppressWarnings("unchecked")
	private List<String> readStringList(String path) {
		Object value = fileConfig.get(path);
		if (!(value instanceof List<?> list)) {
			return List.of();
		}
		List<String> result = new ArrayList<>();
		for (Object item : list) {
			if (item != null) {
				result.add(item.toString());
			}
		}
		return result;
	}
}
