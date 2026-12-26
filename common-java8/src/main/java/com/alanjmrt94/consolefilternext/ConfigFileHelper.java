package com.alanjmrt94.consolefilternext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.ParsingException;

public final class ConfigFileHelper {

	private static final Logger LOGGER = Logger.getLogger("ConsoleFilterNext");
	private static final List<String> KNOWN_GENERAL_KEYS = Arrays.asList(
		"activeProfile",
		"ignoreCase",
		"whitelistMode",
		"filterLatestLog",
		"skipMessagesWithStackTrace",
		"enabled",
		"hideStackContinuations",
		"filterSystemStreams",
		"allowFileCommands",
		"protectErrorLogs",
		"protectStartupLogs",
		"maxRegexLength",
		"maxFiltersPerList",
		"maxImportBytes",
		"regexMatchTimeoutMillis",
		"commandPermissionLevel",
		"consoleCharset",
		"neverFilters",
		"modIdContainsFilters",
		"basicFilters",
		"regexFilters",
		"levelFilters",
		"threadFilters",
		"sourceFilters",
		"loggerFilters",
		"modIdFilters"
	);

	private ConfigFileHelper() {
	}

	/** Export confinado a {@code config/} (editor in-game). */
	public static void exportConfig(Path source, Path target) throws IOException {
		if (!Files.exists(source)) {
			throw new IOException("Config file not found: " + source);
		}
		Path confinedTarget = confineToConfigDir(source, target);
		copyFile(source, confinedTarget);
	}

	/** Import confinado a {@code config/} (editor in-game). */
	public static void importConfig(Path source, Path target) throws IOException {
		importConfig(source, target, FilterSettings.DEFAULT_MAX_IMPORT_BYTES);
	}

	public static void importConfig(Path source, Path target, long maxBytes) throws IOException {
		Path confined = confineToConfigDir(target, source);
		if (Files.exists(confined) && Files.size(confined) > maxBytes) {
			throw new IOException("Import file exceeds maxImportBytes (" + maxBytes + ")");
		}
		importValidated(confined, target);
	}

	/**
	 * Export de comando OP: path libre; el relativo se resuelve contra el cwd.
	 */
	public static void exportConfigAnywhere(Path source, Path target) throws IOException {
		copyFile(source, target);
	}

	/**
	 * Import de comando OP: path libre; el relativo se resuelve contra el cwd.
	 */
	public static void importConfigAnywhere(Path source, Path target) throws IOException {
		importConfigAnywhere(source, target, FilterSettings.DEFAULT_MAX_IMPORT_BYTES);
	}

	public static void importConfigAnywhere(Path source, Path target, long maxBytes) throws IOException {
		if (source != null && Files.exists(source) && Files.size(source) > maxBytes) {
			throw new IOException("Import file exceeds maxImportBytes (" + maxBytes + ")");
		}
		importValidated(source, target);
	}

	public static void validateImportedConfig(Path source) throws IOException {
		if (source == null || !Files.exists(source)) {
			throw new IOException("File not found: " + source);
		}
		CommentedFileConfig imported = CommentedFileConfig.builder(source).build();
		try {
			imported.load();
			Object general = imported.get("general");
			if (!(general instanceof Config)) {
				throw new IOException("Import file is not a Console Filter Next config");
			}
			Config table = (Config) general;
			boolean known = false;
			for (String key : KNOWN_GENERAL_KEYS) {
				if (table.contains(key)) {
					known = true;
					break;
				}
			}
			if (!known) {
				throw new IOException("Import file is not a Console Filter Next config");
			}
		} catch (ParsingException exception) {
			throw new IOException("Import file is not valid TOML", exception);
		} finally {
			imported.close();
		}
	}

	private static void importValidated(Path source, Path target) throws IOException {
		validateImportedConfig(source);
		if (target != null && Files.exists(target)) {
			Files.copy(target, backupPath(target), StandardCopyOption.REPLACE_EXISTING);
		}
		copyFile(source, target);
		upgradeLegacyConfigIfNeeded(target, false);
	}

	static Path backupPath(Path target) {
		return target.resolveSibling(target.getFileName().toString() + ".bak");
	}

	/**
	 * Completa un TOML 4.2.0: backup, claves nuevas y compatibilidad de salida.
	 * {@code hideStackContinuations} y {@code protectStartupLogs} ausentes quedan en {@code false}.
	 */
	public static boolean upgradeLegacyConfigIfNeeded(Path configPath) throws IOException {
		return upgradeLegacyConfigIfNeeded(configPath, true);
	}

	public static boolean upgradeLegacyConfigIfNeeded(Path configPath, boolean backup) throws IOException {
		if (configPath == null || !Files.exists(configPath) || Files.size(configPath) == 0L) {
			return false;
		}
		CommentedFileConfig config = CommentedFileConfig.builder(configPath).build();
		try {
			config.load();
			if (!needsLegacyUpgrade(config)) {
				return false;
			}
			if (backup) {
				Files.copy(configPath, backupPath(configPath), StandardCopyOption.REPLACE_EXISTING);
			}
			completeLegacyConfig(config);
			config.save();
			LOGGER.info("Upgraded Console Filter Next config; previous file saved as .bak when requested");
			return true;
		} finally {
			config.close();
		}
	}

	public static boolean readBoolean(Config config, String path, boolean fallback) {
		if (config == null) {
			return fallback;
		}
		Object value = config.get(path);
		return value instanceof Boolean ? ((Boolean) value).booleanValue() : fallback;
	}

	public static int readInt(Config config, String path, int fallback) {
		if (config == null) {
			return fallback;
		}
		Object value = config.get(path);
		return value instanceof Number ? ((Number) value).intValue() : fallback;
	}

	public static long readLong(Config config, String path, long fallback) {
		if (config == null) {
			return fallback;
		}
		Object value = config.get(path);
		return value instanceof Number ? ((Number) value).longValue() : fallback;
	}

	public static String readString(Config config, String path, String fallback) {
		if (config == null) {
			return fallback;
		}
		Object value = config.get(path);
		return value instanceof String ? (String) value : fallback;
	}

	private static boolean needsLegacyUpgrade(CommentedFileConfig config) {
		Object general = config.get("general");
		if (!(general instanceof Config)) {
			return false;
		}
		Config table = (Config) general;
		boolean looksLegacy = table.contains("basicFilters")
			|| table.contains("ignoreCase")
			|| table.contains("whitelistMode")
			|| table.contains("filterLatestLog")
			|| table.contains("skipMessagesWithStackTrace")
			|| table.contains("activeProfile");
		if (!looksLegacy) {
			return false;
		}
		return !table.contains("hideStackContinuations")
			|| !table.contains("protectStartupLogs")
			|| !table.contains("enabled")
			|| !table.contains("neverFilters")
			|| !table.contains("modIdContainsFilters")
			|| !table.contains("commandPermissionLevel");
	}

	private static void completeLegacyConfig(CommentedFileConfig config) {
		sanitizeActiveProfile(config);
		putIfMissing(config, "general.enabled", Boolean.TRUE);
		putIfMissing(config, "general.hideStackContinuations", Boolean.FALSE);
		putIfMissing(config, "general.filterSystemStreams", Boolean.TRUE);
		putIfMissing(config, "general.allowFileCommands", Boolean.TRUE);
		putIfMissing(config, "general.protectErrorLogs", Boolean.FALSE);
		putIfMissing(config, "general.protectStartupLogs", Boolean.FALSE);
		putIfMissing(config, "general.maxRegexLength", Integer.valueOf(FilterSettings.DEFAULT_MAX_REGEX_LENGTH));
		putIfMissing(config, "general.maxFiltersPerList", Integer.valueOf(FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST));
		putIfMissing(config, "general.maxImportBytes", Long.valueOf(FilterSettings.DEFAULT_MAX_IMPORT_BYTES));
		putIfMissing(config, "general.regexMatchTimeoutMillis", Long.valueOf(FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS));
		putIfMissing(config, "general.commandPermissionLevel", Integer.valueOf(CommandAccess.DEFAULT_PERMISSION_LEVEL));
		putIfMissing(config, "general.consoleCharset", "");
		ensureEmptyList(config, "general.neverFilters");
		ensureEmptyList(config, "general.modIdContainsFilters");
		ensureEmptyList(config, "general.basicFilters");
		ensureEmptyList(config, "general.regexFilters");
		ensureEmptyList(config, "general.levelFilters");
		ensureEmptyList(config, "general.threadFilters");
		ensureEmptyList(config, "general.sourceFilters");
		ensureEmptyList(config, "general.loggerFilters");
		ensureEmptyList(config, "general.modIdFilters");
		for (String profile : Arrays.asList(FilterProfiles.DEBUG, FilterProfiles.PRODUCTION)) {
			ensureEmptyList(config, "profiles." + profile + ".basicFilters");
			ensureEmptyList(config, "profiles." + profile + ".regexFilters");
			ensureEmptyList(config, "profiles." + profile + ".levelFilters");
			ensureEmptyList(config, "profiles." + profile + ".threadFilters");
			ensureEmptyList(config, "profiles." + profile + ".sourceFilters");
			ensureEmptyList(config, "profiles." + profile + ".loggerFilters");
			ensureEmptyList(config, "profiles." + profile + ".modIdFilters");
			ensureEmptyList(config, "profiles." + profile + ".neverFilters");
			ensureEmptyList(config, "profiles." + profile + ".modIdContainsFilters");
		}
	}

	private static void putIfMissing(CommentedFileConfig config, String path, Object value) {
		if (!config.contains(path)) {
			config.set(path, value);
		}
	}

	private static void ensureEmptyList(CommentedFileConfig config, String path) {
		if (!config.contains(path)) {
			config.set(path, new ArrayList<String>());
		}
	}

	public static String relativeConfigPathMessage() {
		return "Use a path relative to the config directory, e.g. backups/consolefilter.toml";
	}

	public static String unknownProfileNotice(String configured) {
		return "Unknown activeProfile '" + configured + "', using default";
	}

	/**
	 * Reescribe {@code general.activeProfile} si no es un perfil conocido.
	 */
	public static String sanitizeProfileValue(String configured) {
		String sanitized = FilterProfiles.sanitize(configured);
		if (configured != null && !configured.equals(sanitized)) {
			LOGGER.warning("Unknown activeProfile '" + configured + "', using default");
		}
		return sanitized;
	}

	public static void sanitizeActiveProfile(Config config) {
		if (config == null) {
			return;
		}
		Object raw = config.get("general.activeProfile");
		String configured = raw == null ? null : String.valueOf(raw);
		String sanitized = sanitizeProfileValue(configured);
		if (configured == null || !sanitized.equals(configured)) {
			config.set("general.activeProfile", sanitized);
		}
	}

	public static Path confineToConfigDir(Path configFile, Path requested) throws IOException {
		if (configFile == null || requested == null) {
			throw new IOException("Path is required");
		}
		Path absoluteConfig = configFile.toAbsolutePath().normalize();
		Path configDir = absoluteConfig.getParent();
		if (configDir == null) {
			throw new IOException("Config directory is not available");
		}
		Path resolved = requested.isAbsolute()
			? requested.toAbsolutePath().normalize()
			: configDir.resolve(requested).normalize();
		if (!resolved.startsWith(configDir)) {
			throw new IOException(relativeConfigPathMessage());
		}
		if (Files.exists(resolved)) {
			Path realDir = Files.exists(configDir) ? configDir.toRealPath() : configDir;
			if (!resolved.toRealPath().startsWith(realDir)) {
				throw new IOException(relativeConfigPathMessage());
			}
		} else {
			Path parent = resolved.getParent();
			if (parent != null && Files.exists(parent)) {
				Path realDir = Files.exists(configDir) ? configDir.toRealPath() : configDir;
				Path realParent = parent.toRealPath();
				if (!realParent.equals(realDir) && !realParent.startsWith(realDir)) {
					throw new IOException(relativeConfigPathMessage());
				}
			}
		}
		return resolved;
	}

	public static void setActiveProfile(Path configPath, String profile) throws IOException {
		if (profile != null && !Strings.isBlank(profile) && !FilterProfiles.isKnown(profile)) {
			throw new IOException("Unknown profile: " + profile);
		}
		String sanitized = FilterProfiles.sanitize(profile);
		CommentedFileConfig config = CommentedFileConfig.builder(configPath).build();
		try {
			config.load();
			config.set("general.activeProfile", sanitized);
			config.save();
		} finally {
			config.close();
		}
	}

	public static void applyPresetToml(Path configPath, String presetToml) throws IOException {
		Path temp = Files.createTempFile("consolefilter-preset-", ".toml");
		try {
			Files.write(temp, presetToml.getBytes(StandardCharsets.UTF_8));
			copyUnchecked(temp, configPath);
		} finally {
			Files.deleteIfExists(temp);
		}
	}

	private static void copyUnchecked(Path source, Path target) throws IOException {
		copyFile(source, target);
	}

	private static void copyFile(Path source, Path target) throws IOException {
		if (!Files.exists(source)) {
			throw new IOException("File not found: " + source);
		}
		Path parent = target.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
	}
}
