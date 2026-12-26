package com.alanjmrt94.consolefilternext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;

class ConfigFileHelperTest {

	@TempDir
	Path tempDir;

	@Test
	void confinesExportInsideConfigDir() throws IOException {
		Path configDir = tempDir.resolve("config");
		Files.createDirectories(configDir);
		Path source = configDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(source, "[general]\nactiveProfile = \"default\"\n");

		Path exported = configDir.resolve("backup.toml");
		ConfigFileHelper.exportConfig(source, exported);
		assertTrue(Files.exists(exported));

		assertThrows(IOException.class, () -> ConfigFileHelper.exportConfig(source, tempDir.resolve("outside.toml")));
		assertThrows(IOException.class, () -> ConfigFileHelper.exportConfig(source, Path.of("../escape.toml")));
	}

	@Test
	void confinesImportInsideConfigDir() throws IOException {
		Path configDir = tempDir.resolve("config");
		Files.createDirectories(configDir);
		Path target = configDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(target, "old");
		Path incoming = configDir.resolve("incoming.toml");
		String imported = "[general]\nactiveProfile = \"default\"\n";
		Files.writeString(incoming, imported, StandardCharsets.UTF_8);

		ConfigFileHelper.importConfig(incoming, target);
		assertTrue(Files.readString(target).contains("activeProfile = \"default\""));
		assertEquals("old", Files.readString(ConfigFileHelper.backupPath(target)));

		Path outside = tempDir.resolve("outside.toml");
		Files.writeString(outside, "nope");
		assertThrows(IOException.class, () -> ConfigFileHelper.importConfig(outside, target));
	}

	@Test
	void commandExportAndImportAllowPathsOutsideConfigDir() throws IOException {
		Path configDir = tempDir.resolve("config");
		Files.createDirectories(configDir);
		Path source = configDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(source, "server-config");

		Path exported = tempDir.resolve("outside-export.toml");
		ConfigFileHelper.exportConfigAnywhere(source, exported);
		assertEquals("server-config", Files.readString(exported));

		String imported = "[general]\nenabled = true\n";
		Files.writeString(exported, imported);
		ConfigFileHelper.importConfigAnywhere(exported, source);
		assertEquals(imported, Files.readString(source));
	}

	@Test
	void rejectsImportLargerThanMaxBytes() throws IOException {
		Path configDir = tempDir.resolve("config");
		Files.createDirectories(configDir);
		Path target = configDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(target, "old");
		Path incoming = configDir.resolve("incoming.toml");
		Files.writeString(incoming, "0123456789");

		assertThrows(IOException.class, () -> ConfigFileHelper.importConfig(incoming, target, 4L));
		assertEquals("old", Files.readString(target));

		Path outside = tempDir.resolve("outside.toml");
		Files.writeString(outside, "0123456789");
		assertThrows(IOException.class, () -> ConfigFileHelper.importConfigAnywhere(outside, target, 4L));
		assertEquals("old", Files.readString(target));
	}

	@Test
	void sanitizeActiveProfileRewritesUnknownValue() throws IOException {
		Path configPath = tempDir.resolve("console.toml");
		Files.writeString(configPath, "[general]\nactiveProfile = \"foo\"\n");
		CommentedFileConfig config = CommentedFileConfig.builder(configPath).build();
		try {
			config.load();
			ConfigFileHelper.sanitizeActiveProfile(config);
			config.save();
			assertEquals(FilterProfiles.DEFAULT, config.get("general.activeProfile"));
		} finally {
			config.close();
		}

		CommentedFileConfig reloaded = CommentedFileConfig.builder(configPath).build();
		try {
			reloaded.load();
			assertEquals(FilterProfiles.DEFAULT, reloaded.get("general.activeProfile"));
		} finally {
			reloaded.close();
		}
	}

	@Test
	void setActiveProfileRejectsUnknownAndCloses() throws IOException {
		Path config = tempDir.resolve("console.toml");
		Files.writeString(config, "[general]\nactiveProfile = \"default\"\n");

		assertThrows(IOException.class, () -> ConfigFileHelper.setActiveProfile(config, "foo"));

		ConfigFileHelper.setActiveProfile(config, FilterProfiles.DEBUG);
		CommentedFileConfig loaded = CommentedFileConfig.builder(config).build();
		try {
			loaded.load();
			assertEquals(FilterProfiles.DEBUG, loaded.get("general.activeProfile"));
		} finally {
			loaded.close();
		}
	}

	@Test
	void sanitizeUnknownProfiles() {
		assertEquals(FilterProfiles.DEFAULT, FilterProfiles.sanitize("foo"));
		assertEquals(FilterProfiles.DEBUG, FilterProfiles.sanitize(FilterProfiles.DEBUG));
		assertFalse(FilterProfiles.isKnown("foo"));
		assertTrue(FilterProfiles.isKnown(FilterProfiles.PRODUCTION));
	}

	@Test
	void rejectsGarbageImportAndKeepsCurrentConfig() throws IOException {
		Path configDir = tempDir.resolve("config");
		Files.createDirectories(configDir);
		Path target = configDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(target, "[general]\nactiveProfile = \"default\"\n");
		Path incoming = configDir.resolve("garbage.toml");
		Files.writeString(incoming, "not a config");

		assertThrows(IOException.class, () -> ConfigFileHelper.importConfig(incoming, target));
		assertEquals("[general]\nactiveProfile = \"default\"\n", Files.readString(target));
	}

	@Test
	void upgrades420ConfigWithoutLosingFilters() throws IOException {
		Path configPath = tempDir.resolve(FilterProfiles.CONFIG_FILE_NAME);
		Files.writeString(configPath, """
			[general]
			activeProfile = "default"
			ignoreCase = false
			whitelistMode = false
			filterLatestLog = true
			skipMessagesWithStackTrace = false
			basicFilters = ["noise"]
			regexFilters = []
			levelFilters = []
			threadFilters = []
			sourceFilters = []
			loggerFilters = []
			modIdFilters = []
			""");

		assertTrue(ConfigFileHelper.upgradeLegacyConfigIfNeeded(configPath));
		assertTrue(Files.exists(ConfigFileHelper.backupPath(configPath)));
		assertTrue(Files.readString(ConfigFileHelper.backupPath(configPath)).contains("basicFilters = [\"noise\"]"));

		CommentedFileConfig loaded = CommentedFileConfig.builder(configPath).build();
		try {
			loaded.load();
			assertEquals(List.of("noise"), loaded.get("general.basicFilters"));
			assertEquals(Boolean.FALSE, loaded.get("general.hideStackContinuations"));
			assertEquals(Boolean.FALSE, loaded.get("general.protectStartupLogs"));
			assertEquals(Boolean.TRUE, loaded.get("general.enabled"));
			assertEquals(Boolean.TRUE, loaded.get("general.filterLatestLog"));
		} finally {
			loaded.close();
		}

		assertFalse(ConfigFileHelper.upgradeLegacyConfigIfNeeded(configPath));
	}

	@Test
	void readBooleanIgnoresWrongTypes() {
		CommentedFileConfig config = CommentedFileConfig.builder(tempDir.resolve("types.toml")).build();
		try {
			config.set("general.enabled", "true");
			assertTrue(ConfigFileHelper.readBoolean(config, "general.enabled", true));
			assertFalse(ConfigFileHelper.readBoolean(config, "general.enabled", false));
			config.set("general.enabled", true);
			assertTrue(ConfigFileHelper.readBoolean(config, "general.enabled", false));
		} finally {
			config.close();
		}
	}
}
