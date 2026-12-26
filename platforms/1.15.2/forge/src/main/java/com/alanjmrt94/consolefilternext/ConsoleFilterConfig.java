package com.alanjmrt94.consolefilternext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * Adaptador ForgeConfigSpec → {@link FilterEngine}.
 */
public class ConsoleFilterConfig implements FilterConfigView {

	public static final String PROFILE_DEFAULT = FilterProfiles.DEFAULT;
	public static final String PROFILE_DEBUG = FilterProfiles.DEBUG;
	public static final String PROFILE_PRODUCTION = FilterProfiles.PRODUCTION;

	private ForgeConfigSpec.ConfigValue<String> activeProfile;
	private ForgeConfigSpec.ConfigValue<Boolean> ignoreCase;
	private ForgeConfigSpec.ConfigValue<Boolean> whitelistMode;
	private ForgeConfigSpec.ConfigValue<Boolean> filterLatestLog;
	private ForgeConfigSpec.ConfigValue<Boolean> skipMessagesWithStackTrace;
	private ForgeConfigSpec.ConfigValue<Boolean> enabled;
	private ForgeConfigSpec.ConfigValue<Boolean> hideStackContinuations;
	private ForgeConfigSpec.ConfigValue<Boolean> filterSystemStreams;
	private ForgeConfigSpec.ConfigValue<Boolean> allowFileCommands;
	private ForgeConfigSpec.ConfigValue<Boolean> protectErrorLogs;
	private ForgeConfigSpec.ConfigValue<Integer> maxRegexLength;
	private ForgeConfigSpec.ConfigValue<Integer> maxFiltersPerList;
	private ForgeConfigSpec.ConfigValue<Long> maxImportBytes;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> neverFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> modIdContainsFilters;
	private ForgeConfigSpec.ConfigValue<Boolean> protectStartupLogs;
	private ForgeConfigSpec.ConfigValue<Long> regexMatchTimeoutMillis;
	private ForgeConfigSpec.ConfigValue<Integer> commandPermissionLevel;
	private ForgeConfigSpec.ConfigValue<String> consoleCharset;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> basicFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> regexFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> levelFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> threadFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> sourceFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> loggerFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> modIdFilters;

	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugBasicFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugRegexFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugLevelFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugThreadFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugSourceFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugLoggerFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugModIdFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugNeverFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> debugModIdContainsFilters;

	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionBasicFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionRegexFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionLevelFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionThreadFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionSourceFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionLoggerFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionModIdFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionNeverFilters;
	private ForgeConfigSpec.ConfigValue<List<? extends String>> productionModIdContainsFilters;

	private ForgeConfigSpec spec;
	private final FilterEngine engine = new FilterEngine();
	private String profileOverride;

	private static boolean defaultFilterLatestLog() {
		return FilterSettings.defaultFilterLatestLog(FMLEnvironment.dist == Dist.DEDICATED_SERVER);
	}

	public void init() {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.push("general");

		activeProfile = builder
			.comment("Active filter profile: default (uses [general] lists), debug, or production (uses [profiles.*] sections).")
			.define("activeProfile", PROFILE_DEFAULT);

		ignoreCase = builder
			.comment("When true, basic, thread, source, logger, mod id, and regex filters ignore letter case.")
			.define("ignoreCase", false);

		whitelistMode = builder
			.comment("When false (default), matching messages are hidden. When true, only matching messages are shown.")
			.define("whitelistMode", false);

		filterLatestLog = builder
			.comment("When true, filters also apply to latest.log and other Log4j file appenders. Default true on client, false on dedicated server. When false, only console output is filtered.")
			.define("filterLatestLog", defaultFilterLatestLog());

		skipMessagesWithStackTrace = builder
			.comment("When true, messages with an attached exception/stack trace are never filtered.")
			.define("skipMessagesWithStackTrace", false);

		enabled = builder
			.comment("When false, Console Filter Next does not hide any messages.")
			.define("enabled", true);

		hideStackContinuations = builder
			.comment("When true, stack continuation lines after a hidden message are also hidden.")
			.define("hideStackContinuations", true);

		filterSystemStreams = builder
			.comment("When true, System.out and System.err lines are filtered.")
			.define("filterSystemStreams", true);

		allowFileCommands = builder
			.comment("When true, /consolefilter export and import may use paths outside config/. When false, those commands stay inside config/.")
			.define("allowFileCommands", true);

		protectErrorLogs = builder
			.comment("When true, ERROR and FATAL messages are never hidden.")
			.define("protectErrorLogs", false);

		maxRegexLength = builder
			.comment("Maximum length of a regex filter. Longer patterns are ignored.")
			.defineInRange("maxRegexLength", FilterSettings.DEFAULT_MAX_REGEX_LENGTH, 1, 4096);

		maxFiltersPerList = builder
			.comment("Maximum entries loaded from each filter list.")
			.defineInRange("maxFiltersPerList", FilterSettings.DEFAULT_MAX_FILTERS_PER_LIST, 1, 4096);

		maxImportBytes = builder
			.comment("Maximum size in bytes of a file imported by command or editor.")
			.defineInRange("maxImportBytes", FilterSettings.DEFAULT_MAX_IMPORT_BYTES, 1L, 16_777_216L);

		protectStartupLogs = builder
			.comment("When true, startup lines such as Done ( and Starting minecraft server are never hidden.")
			.define("protectStartupLogs", true);

		regexMatchTimeoutMillis = builder
			.comment("Maximum milliseconds a regex match may run. A timeout leaves the line visible.")
			.defineInRange("regexMatchTimeoutMillis", FilterSettings.DEFAULT_REGEX_MATCH_TIMEOUT_MILLIS, 1L, 5_000L);

		commandPermissionLevel = builder
			.comment("Permission level required for /consolefilter. Default 2.")
			.defineInRange("commandPermissionLevel", CommandAccess.DEFAULT_PERMISSION_LEVEL, 0, 4);

		consoleCharset = builder
			.comment("Optional charset override for System.out/System.err. Empty uses PrintStream or stdout encoding.")
			.define("consoleCharset", "");

		neverFilters = defineFilterList(builder, "neverFilters",
			"Messages containing any of these strings are never hidden.");

		modIdContainsFilters = defineFilterList(builder, "modIdContainsFilters",
			"Hide messages whose logger/source contains any of these fragments.");

		basicFilters = defineFilterList(builder, "basicFilters",
			"Any console messages containing any of these strings will be hidden (unless whitelistMode is enabled).");
		regexFilters = defineFilterList(builder, "regexFilters",
			"Console messages matching these Java-style regular expressions will be hidden.");
		levelFilters = defineFilterList(builder, "levelFilters",
			"Filter messages by log level (INFO, ERROR, WARN, etc.). Always case-insensitive.");
		threadFilters = defineFilterList(builder, "threadFilters",
			"Filter by thread name (contains match).");
		sourceFilters = defineFilterList(builder, "sourceFilters",
			"Filter by source/logger name (contains match).");
		loggerFilters = defineFilterList(builder, "loggerFilters",
			"Legacy alias for source/logger filtering (contains match). Merged with sourceFilters.");
		modIdFilters = defineFilterList(builder, "modIdFilters",
			"Filter messages from Forge mods by mod id (e.g. create, jei).");

		builder.pop();

		builder.push("profiles");

		builder.push(PROFILE_DEBUG);
		debugBasicFilters = defineFilterList(builder, "basicFilters", "Debug profile basic filters.");
		debugRegexFilters = defineFilterList(builder, "regexFilters", "Debug profile regex filters.");
		debugLevelFilters = defineFilterList(builder, "levelFilters", "Debug profile level filters.");
		debugThreadFilters = defineFilterList(builder, "threadFilters", "Debug profile thread filters.");
		debugSourceFilters = defineFilterList(builder, "sourceFilters", "Debug profile source filters.");
		debugLoggerFilters = defineFilterList(builder, "loggerFilters", "Debug profile logger filters.");
		debugModIdFilters = defineFilterList(builder, "modIdFilters", "Debug profile mod id filters.");
		debugNeverFilters = defineFilterList(builder, "neverFilters", "Debug profile never filters. Merged with general.neverFilters.");
		debugModIdContainsFilters = defineFilterList(builder, "modIdContainsFilters", "Debug profile mod id contains filters. Merged with general.modIdContainsFilters.");
		builder.pop();

		builder.push(PROFILE_PRODUCTION);
		productionBasicFilters = defineFilterList(builder, "basicFilters", "Production profile basic filters.");
		productionRegexFilters = defineFilterList(builder, "regexFilters", "Production profile regex filters.");
		productionLevelFilters = defineFilterList(builder, "levelFilters", "Production profile level filters.");
		productionThreadFilters = defineFilterList(builder, "threadFilters", "Production profile thread filters.");
		productionSourceFilters = defineFilterList(builder, "sourceFilters", "Production profile source filters.");
		productionLoggerFilters = defineFilterList(builder, "loggerFilters", "Production profile logger filters.");
		productionModIdFilters = defineFilterList(builder, "modIdFilters", "Production profile mod id filters.");
		productionNeverFilters = defineFilterList(builder, "neverFilters", "Production profile never filters. Merged with general.neverFilters.");
		productionModIdContainsFilters = defineFilterList(builder, "modIdContainsFilters", "Production profile mod id contains filters. Merged with general.modIdContainsFilters.");
		builder.pop();

		builder.pop();

		spec = builder.build();
	}

	private static ForgeConfigSpec.ConfigValue<List<? extends String>> defineFilterList(
			ForgeConfigSpec.Builder builder, String name, String comment) {
		return builder.comment(comment).defineList(name, Collections.emptyList(), obj -> obj instanceof String);
	}

	public void load() {
		persistSanitizedActiveProfile();
		FilterLists lists = resolveActiveLists();
		engine.reload(
			lists,
			FilterSettings.builder()
				.enabled(enabled.get())
				.ignoreCase(ignoreCase.get())
				.whitelistMode(whitelistMode.get())
				.filterLatestLog(filterLatestLog.get())
				.skipMessagesWithStackTrace(skipMessagesWithStackTrace.get())
				.hideStackContinuations(hideStackContinuations.get())
				.filterSystemStreams(filterSystemStreams.get())
				.allowFileCommands(allowFileCommands.get())
				.protectErrorLogs(protectErrorLogs.get())
				.protectStartupLogs(protectStartupLogs.get())
				.maxRegexLength(maxRegexLength.get())
				.maxFiltersPerList(maxFiltersPerList.get())
				.maxImportBytes(maxImportBytes.get())
				.regexMatchTimeoutMillis(regexMatchTimeoutMillis.get())
				.commandPermissionLevel(commandPermissionLevel.get())
				.consoleCharset(consoleCharset.get())
				.neverFilters(FilterSettings.mergeLists(copyList(neverFilters.get()), profileNeverFilters()))
				.modIdContainsFilters(FilterSettings.mergeLists(copyList(modIdContainsFilters.get()), profileModIdContainsFilters()))
				.activeProfile(getEffectiveProfile())
				.build()
		);
	}

	private FilterLists resolveActiveLists() {
		String profile = getEffectiveProfile();
		if (FilterProfiles.DEBUG.equals(profile)) {
			return listsFrom(
				debugBasicFilters, debugRegexFilters, debugLevelFilters,
				debugThreadFilters, debugSourceFilters, debugLoggerFilters, debugModIdFilters);
		}
		if (FilterProfiles.PRODUCTION.equals(profile)) {
			return listsFrom(
				productionBasicFilters, productionRegexFilters, productionLevelFilters,
				productionThreadFilters, productionSourceFilters, productionLoggerFilters, productionModIdFilters);
		}
		return listsFrom(
			basicFilters, regexFilters, levelFilters,
			threadFilters, sourceFilters, loggerFilters, modIdFilters);
	}

	private FilterLists listsFrom(
			ForgeConfigSpec.ConfigValue<List<? extends String>> basic,
			ForgeConfigSpec.ConfigValue<List<? extends String>> regex,
			ForgeConfigSpec.ConfigValue<List<? extends String>> level,
			ForgeConfigSpec.ConfigValue<List<? extends String>> thread,
			ForgeConfigSpec.ConfigValue<List<? extends String>> source,
			ForgeConfigSpec.ConfigValue<List<? extends String>> logger,
			ForgeConfigSpec.ConfigValue<List<? extends String>> modId) {
		return new FilterLists(
			copyList(basic.get()),
			copyList(regex.get()),
			copyList(level.get()),
			copyList(thread.get()),
			copyList(source.get()),
			copyList(logger.get()),
			copyList(modId.get())
		);
	}

	private static List<String> copyList(List<? extends String> values) {
		List<String> copy = new ArrayList<>();
		if (values == null) {
			return copy;
		}
		for (Object value : values) {
			if (value instanceof String) {
				copy.add((String) value);
			}
		}
		return copy;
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

	public boolean shouldFilterPlain(String text) {
		return engine.shouldFilterPlain(text);
	}

	/** @deprecated Prefer {@link FilterEngine#applyFilterMode(boolean, boolean)} */
	@Deprecated
	static boolean applyFilterMode(boolean matches, boolean whitelistMode) {
		return FilterEngine.applyFilterMode(matches, whitelistMode);
	}

	public void setProfileOverride(String profile) {
		if (profile == null || Strings.isBlank(profile) || PROFILE_DEFAULT.equals(profile)) {
			profileOverride = null;
		} else {
			profileOverride = FilterProfiles.sanitize(profile);
		}
		load();
	}

	public void clearProfileOverride() {
		profileOverride = null;
	}


	private void persistSanitizedActiveProfile() {
		String configured = activeProfile.get();
		String sanitized = ConfigFileHelper.sanitizeProfileValue(configured);
		if (configured == null || !sanitized.equals(configured)) {
			activeProfile.set(sanitized);
		}
	}

	public String getEffectiveProfile() {
		if (profileOverride != null) {
			return FilterProfiles.sanitize(profileOverride);
		}
		String configured = activeProfile.get();
		return FilterProfiles.sanitize(configured);
	}

	public int filterCount() {
		return engine.filterCount();
	}

	public boolean isIgnoreCase() {
		return engine.isIgnoreCase();
	}

	public boolean isWhitelistMode() {
		return engine.isWhitelistMode();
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

	private List<String> profileNeverFilters() {
		String profile = getEffectiveProfile();
		if (FilterProfiles.DEBUG.equals(profile)) {
			return copyList(debugNeverFilters.get());
		}
		if (FilterProfiles.PRODUCTION.equals(profile)) {
			return copyList(productionNeverFilters.get());
		}
		return java.util.Collections.emptyList();
	}

	private List<String> profileModIdContainsFilters() {
		String profile = getEffectiveProfile();
		if (FilterProfiles.DEBUG.equals(profile)) {
			return copyList(debugModIdContainsFilters.get());
		}
		if (FilterProfiles.PRODUCTION.equals(profile)) {
			return copyList(productionModIdContainsFilters.get());
		}
		return java.util.Collections.emptyList();
	}


	public int countNonEmpty(List<? extends String> values) {
		return FilterEngine.countNonEmpty(values);
	}

	public FilterSummary getSummary() {
		return engine.getSummary();
	}

	public FilterEngine getEngine() {
		return engine;
	}

	public ForgeConfigSpec getSpec() {
		return spec;
	}
}
