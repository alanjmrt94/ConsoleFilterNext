package com.alanjmrt94.consolefilternext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.alanjmrt94.consolefilternext.filter.CustomFilter;
import com.alanjmrt94.consolefilternext.filter.JavaFilter;
import com.alanjmrt94.consolefilternext.filter.Log4jFilter;
import com.alanjmrt94.consolefilternext.filter.SystemErrFilter;
import com.alanjmrt94.consolefilternext.filter.SystemOutFilter;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Entrada Forge 1.14.4. Sin editor in-game: esa UI no existe en esta línea.
 */
@Mod(ConsoleFilter.MODID)
public class ConsoleFilter implements FilterHost, ConfigScreenHost {

	public static final String MODID = "consolefilternext";
	private static final Pattern LOG_PATTERN = Pattern.compile("\\[(.*?)\\] \\[(.*?)/(.*?)\\] \\[(.*?)\\]: (.*)");

	private static ConsoleFilter instance;

	private static final Logger LOGGER = LogManager.getLogger();

	private final ConsoleFilterConfig config = new ConsoleFilterConfig();
	private final FilterStats stats = new FilterStats();
	private final List<CustomFilter> filterRegistry = new ArrayList<CustomFilter>();
	private ModConfig commonModConfig;

	public ConsoleFilter() {
		instance = this;
		ModIdResolver.setLookup(new ForgeModIdLookup());
		config.init();

		FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
		FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onConfigEvent);
		try {
			ConfigFileHelper.upgradeLegacyConfigIfNeeded(
				net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve("consolefilternext-common.toml")
			);
		} catch (IOException exception) {
			LOGGER.warn("No se pudo actualizar el config 4.2.0: {}", exception.getMessage());
		}
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, config.getSpec(), "consolefilternext-common.toml");
	}

	public static ConsoleFilter getInstance() {
		return instance;
	}

	private void commonSetup(final FMLCommonSetupEvent event) {
		config.load();
		LOGGER.info(config.filterCount() + " message(s) to be filtered.");

		filterRegistry.add(new SystemOutFilter(this));
		filterRegistry.add(new SystemErrFilter(this));
		filterRegistry.add(new JavaFilter(this));
		filterRegistry.add(new Log4jFilter(this));

		for (CustomFilter filter : filterRegistry) {
			filter.applyFilter(this);
		}
	}

	private void onConfigEvent(ModConfig.ModConfigEvent event) {
		if (!MODID.equals(event.getConfig().getModId())) {
			return;
		}
		if (event.getConfig().getType() != ModConfig.Type.COMMON) {
			return;
		}

		if (event instanceof ModConfig.Loading) {
			commonModConfig = event.getConfig();
		}

		if (event instanceof ModConfig.Loading || event instanceof ModConfig.ConfigReloading) {
			config.load();
			if (event instanceof ModConfig.ConfigReloading) {
				LOGGER.info("Configuración recargada: {} filtro(s) activos.", config.filterCount());
			}
		}
	}

	public boolean reloadConfigFromDisk() {
		if (commonModConfig != null && commonModConfig.getConfigData() instanceof CommentedFileConfig) {
			CommentedFileConfig fileConfig = (CommentedFileConfig) commonModConfig.getConfigData();
			try {
				ConfigFileHelper.upgradeLegacyConfigIfNeeded(
					net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve("consolefilternext-common.toml")
				);
			} catch (IOException exception) {
				LOGGER.warn("No se pudo actualizar el config 4.2.0: {}", exception.getMessage());
			}
			fileConfig.load();
			config.clearProfileOverride();
			config.load();
			LOGGER.info("Configuración recargada desde disco: {} filtro(s) activos.", config.filterCount());
			return true;
		}

		config.clearProfileOverride();
		config.load();
		LOGGER.warn("ModConfig no disponible; recarga aplicada solo en memoria.");
		return true;
	}

	public boolean persistActiveProfile(String profile) {
		if (profile != null && !Strings.isBlank(profile) && !FilterProfiles.isKnown(profile)) {
			return false;
		}
		String normalized = FilterProfiles.sanitize(profile);

		Optional<java.nio.file.Path> configPath = getConfigPath();
		if (configPath.isPresent()) {
			try {
				ConfigFileHelper.setActiveProfile(configPath.get(), normalized);
				config.clearProfileOverride();
				return reloadConfigFromDisk();
			} catch (IOException exception) {
				LOGGER.error("No se pudo persistir activeProfile en TOML", exception);
				return false;
			}
		}

		config.setProfileOverride(normalized);
		return true;
	}

	@Override
	public boolean shouldFilterMessage(String message) {
		if (message == null) {
			return false;
		}

		FilterEvaluation evaluation;
		Matcher matcher = LOG_PATTERN.matcher(message);
		if (matcher.matches()) {
			LogMessage logMessage = new LogMessage(
				matcher.group(1),
				matcher.group(2),
				matcher.group(3),
				matcher.group(4),
				matcher.group(5)
			);
			evaluation = config.evaluate(logMessage);
		} else {
			evaluation = config.evaluatePlain(message);
		}

		if (evaluation.filtered()) {
			if (evaluation.matchType() != null) {
				stats.recordFiltered(evaluation.matchType());
			} else {
				stats.recordFiltered();
			}
		}

		return evaluation.filtered();
	}

	@Override
	public ConsoleFilterConfig getConfig() {
		return config;
	}

	@Override
	public void resetStats() {
		stats.reset();
	}

	@Override
	public long getFilteredCount() {
		return stats.getFilteredCount();
	}

	public FilterStats getStats() {
		return stats;
	}

	@Override
	public Optional<java.nio.file.Path> getConfigPath() {
		return Optional.of(FMLPaths.CONFIGDIR.get().resolve("consolefilternext-common.toml"));
	}
}
