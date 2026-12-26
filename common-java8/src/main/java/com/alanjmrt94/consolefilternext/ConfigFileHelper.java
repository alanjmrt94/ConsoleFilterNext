package com.alanjmrt94.consolefilternext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.logging.Logger;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;

public final class ConfigFileHelper {

	private static final Logger LOGGER = Logger.getLogger("ConsoleFilterNext");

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
		copyFile(confined, target);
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
		copyFile(source, target);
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
