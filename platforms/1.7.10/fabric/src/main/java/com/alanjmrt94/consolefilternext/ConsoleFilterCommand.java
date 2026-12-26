package com.alanjmrt94.consolefilternext;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.world.CommandBlockExecutor;

/**
 * Comandos Fabric legacy 1.7.10 (Yarn): reload, list, status, profile, export, import.
 */
final class ConsoleFilterCommand extends AbstractCommand {

	private final ConsoleFilterFabric mod;

	ConsoleFilterCommand(ConsoleFilterFabric mod) {
		this.mod = mod;
	}

	@Override
	public String getCommandName() {
		return "consolefilter";
	}

	@Override
	public String getUsageTranslationKey(CommandSource source) {
		return "/consolefilter <reload|list|status|test|profile|export|import>";
	}

	@Override
	public int getPermissionLevel() {
		return mod.getConfig().getCommandPermissionLevel();
	}

	@Override
	public void execute(CommandSource source, String[] args) {
		if (args.length == 0) {
			throw new CommandException(getUsageTranslationKey(source));
		}

		String action = args[0].toLowerCase(Locale.ROOT);
		if ("reload".equals(action)) {
			if (!mod.reloadConfigFromDisk()) {
				throw new CommandException("Failed to reload config.");
			}
			source.sendMessage(new LiteralText(
				"Console Filter Next config reloaded: " + mod.getConfig().filterCount() + " active filter(s)."));
			return;
		}
		if ("list".equals(action)) {
			FilterSummary summary = mod.getConfig().getSummary();
			source.sendMessage(new LiteralText(String.format(
				"Profile '%s' — basic: %d, regex: %d, level: %d, thread: %d, source/logger: %d, modId: %d (total: %d)",
				summary.activeProfile(),
				Integer.valueOf(summary.basic()),
				Integer.valueOf(summary.regex()),
				Integer.valueOf(summary.level()),
				Integer.valueOf(summary.thread()),
				Integer.valueOf(summary.source()),
				Integer.valueOf(summary.modId()),
				Integer.valueOf(summary.total())
			)));
			return;
		}
		if ("status".equals(action) && args.length > 1 && "reset".equalsIgnoreCase(args[1])) {
			mod.getStats().reset();
			source.sendMessage(new LiteralText("Console Filter Next statistics reset."));
			return;
		}
		if ("test".equals(action)) {
			if (args.length < 2) {
				throw new CommandException("/consolefilter test <text>");
			}
			String sample = joinArgs(args, 1);
			FilterEvaluation evaluation = mod.getConfig().evaluatePlainDryRun(sample);
			String verdict = evaluation.filtered() ? "hidden" : "shown";
			source.sendMessage(new LiteralText("Test — " + verdict + ": " + sample));
			return;
		}
		if ("status".equals(action)) {
			FilterSummary summary = mod.getConfig().getSummary();
			Map<FilterType, Long> byType = mod.getStats().snapshotByType();
			source.sendMessage(new LiteralText(String.format(
				"Status — profile: %s, filters: %d, hidden: %d",
				summary.activeProfile(),
				Integer.valueOf(summary.total()),
				Long.valueOf(mod.getStats().getFilteredCount())
			)));
			source.sendMessage(new LiteralText(String.format(
				"Hits — basic: %d, regex: %d, level: %d, thread: %d, source: %d, logger: %d, modId: %d",
				byType.get(FilterType.BASIC),
				byType.get(FilterType.REGEX),
				byType.get(FilterType.LEVEL),
				byType.get(FilterType.THREAD),
				byType.get(FilterType.SOURCE),
				byType.get(FilterType.LOGGER),
				byType.get(FilterType.MOD_ID)
			)));
			return;
		}
		if ("profile".equals(action)) {
			if (args.length < 2) {
				throw new CommandException("/consolefilter profile <default|debug|production>");
			}
			String profile = args[1].toLowerCase(Locale.ROOT);
			if (!mod.persistActiveProfile(profile)) {
				throw new CommandException("Failed to persist profile.");
			}
			FilterSummary summary = mod.getConfig().getSummary();
			source.sendMessage(new LiteralText(
				"Active profile set to '" + summary.activeProfile() + "' (" + summary.total() + " filter(s))."));
			return;
		}
		if ("export".equals(action)) {
			if (!allowsFileCommands(source)) {
				throw new CommandException("Export/import is limited to players and the server console.");
			}
			if (args.length < 2) {
				throw new CommandException("/consolefilter export <path>");
			}
			Optional<Path> configPath = mod.getConfigPath();
			if (!configPath.isPresent()) {
				throw new CommandException("Config path is not available.");
			}
			Path target = Paths.get(joinArgs(args, 1));
			try {
				if (mod.getConfig().isAllowFileCommands()) {
					ConfigFileHelper.exportConfigAnywhere(configPath.get(), target);
				} else {
					ConfigFileHelper.exportConfig(configPath.get(), target);
				}
				source.sendMessage(new LiteralText("Exported config to " + target));
			} catch (IOException exception) {
				throw new CommandException("Export failed: " + exception.getMessage());
			}
			return;
		}
		if ("import".equals(action)) {
			if (!allowsFileCommands(source)) {
				throw new CommandException("Export/import is limited to players and the server console.");
			}
			if (args.length < 2) {
				throw new CommandException("/consolefilter import <path>");
			}
			Optional<Path> configPath = mod.getConfigPath();
			if (!configPath.isPresent()) {
				throw new CommandException("Config path is not available.");
			}
			Path importSource = Paths.get(joinArgs(args, 1));
			try {
				long maxImportBytes = mod.getConfig().getMaxImportBytes();
				if (mod.getConfig().isAllowFileCommands()) {
					ConfigFileHelper.importConfigAnywhere(importSource, configPath.get(), maxImportBytes);
				} else {
					ConfigFileHelper.importConfig(importSource, configPath.get(), maxImportBytes);
				}
				mod.reloadConfigFromDisk();
				source.sendMessage(new LiteralText(
					"Imported config from " + importSource + " (" + mod.getConfig().filterCount() + " filter(s))."));
			} catch (IOException exception) {
				throw new CommandException("Import failed: " + exception.getMessage());
			}
			return;
		}
		throw new CommandException(getUsageTranslationKey(source));
	}

	@Override
	public List method_3276(CommandSource source, String[] args) {
		if (args.length == 1) {
			return method_2894(args, "reload", "list", "status", "test", "profile", "export", "import");
		}
		if (args.length == 2 && "status".equalsIgnoreCase(args[0])) {
			return method_2894(args, "reset");
		}
		if (args.length == 2 && "profile".equalsIgnoreCase(args[0])) {
			return method_2894(args, "default", "debug", "production");
		}
		return Collections.emptyList();
	}

	@Override
	public int compareTo(Object other) {
		if (other instanceof Command) {
			return getCommandName().compareTo(((Command) other).getCommandName());
		}
		return 0;
	}

	private static String joinArgs(String[] args, int start) {
		StringBuilder builder = new StringBuilder();
		for (int i = start; i < args.length; i++) {
			if (i > start) {
				builder.append(' ');
			}
			builder.append(args[i]);
		}
		return builder.toString();
	}

	private static boolean allowsFileCommands(CommandSource source) {
		boolean player = source instanceof PlayerEntity;
		boolean entityPresent = player || source instanceof CommandBlockExecutor;
		return CommandAccess.allowsFileCommands(player, entityPresent);
	}
}
