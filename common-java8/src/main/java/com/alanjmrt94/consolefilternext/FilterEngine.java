package com.alanjmrt94.consolefilternext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.alanjmrt94.consolefilternext.filter.Log4jFilter;

/**
 * Motor de evaluación de filtros independiente del loader.
 */
public final class FilterEngine implements FilterConfigView {

	private static final Logger LOGGER = Logger.getLogger("ConsoleFilterNext");
	private static final String[] STARTUP_MARKERS = {
		"Done (",
		"Starting minecraft server",
		"Loading properties"
	};

	private volatile Snapshot snapshot = Snapshot.EMPTY;
	private final ConcurrentHashMap<String, Boolean> hideFollowingStack = new ConcurrentHashMap<String, Boolean>();

	public void reload(
			FilterLists lists,
			boolean ignoreCase,
			boolean whitelistMode,
			boolean filterLatestLog,
			boolean skipMessagesWithStackTrace,
			String activeProfile) {
		reload(lists, FilterSettings.legacy(
			ignoreCase,
			whitelistMode,
			filterLatestLog,
			skipMessagesWithStackTrace,
			activeProfile
		));
	}

	public void reload(FilterLists lists, FilterSettings settings) {
		FilterSettings safeSettings = settings != null ? settings : FilterSettings.DEFAULTS;
		this.snapshot = Snapshot.build(lists, safeSettings);
		hideFollowingStack.clear();
		Log4jFilter.reapplyInstalled();
		warnIfWhitelistMaySilence(safeSettings);
	}

	@Override
	public FilterEvaluation evaluate(LogMessage message) {
		if (message == null) {
			return FilterEvaluation.passThrough();
		}
		return evaluateMessage(message, message.getMessage());
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return evaluate(message).filtered();
	}

	@Override
	public FilterEvaluation evaluatePlain(String text) {
		return evaluatePlainText(text, true);
	}

	@Override
	public FilterEvaluation evaluatePlainDryRun(String text) {
		return evaluatePlainText(text, false);
	}

	public boolean shouldFilterPlain(String text) {
		return evaluatePlain(text).filtered();
	}

	private FilterEvaluation evaluateMessage(LogMessage message, String text) {
		Snapshot current = snapshot;
		String threadKey = resolveThreadKey(message.getThread());
		boolean continuation = current.hideStackContinuations && StackTraceDetector.isContinuationLine(text);

		if (!current.enabled) {
			setHideFollowing(threadKey, false);
			return FilterEvaluation.passThrough();
		}

		if (isProtected(current, message, text)) {
			setHideFollowing(threadKey, false);
			return FilterEvaluation.passThrough();
		}

		if (current.skipMessagesWithStackTrace && message.hasStackTraceHint()) {
			setHideFollowing(threadKey, false);
			return FilterEvaluation.passThrough();
		}

		if (continuation && isHideFollowing(threadKey)) {
			return new FilterEvaluation(true, null);
		}

		Optional<FilterType> matchType = findMatchingFilter(current, message);
		boolean matches = matchType.isPresent();
		boolean filtered = applyFilterMode(matches, current.whitelistMode);
		if (!continuation) {
			setHideFollowing(threadKey, filtered);
		} else if (!filtered) {
			setHideFollowing(threadKey, false);
		}
		return new FilterEvaluation(filtered, matchType.orElse(null));
	}

	private FilterEvaluation evaluatePlainText(String text, boolean mutateContinuation) {
		Snapshot current = snapshot;
		String threadKey = resolveThreadKey(null);
		if (text == null || text.isEmpty()) {
			if (mutateContinuation) {
				setHideFollowing(threadKey, false);
			}
			if (!current.enabled) {
				return FilterEvaluation.passThrough();
			}
			return new FilterEvaluation(applyFilterMode(false, current.whitelistMode), null);
		}
		boolean continuation = current.hideStackContinuations && StackTraceDetector.isContinuationLine(text);

		if (!current.enabled) {
			if (mutateContinuation) {
				setHideFollowing(threadKey, false);
			}
			return FilterEvaluation.passThrough();
		}

		if (matchesNeverFilter(current, text) || isStartupProtected(current, text)) {
			if (mutateContinuation) {
				setHideFollowing(threadKey, false);
			}
			return FilterEvaluation.passThrough();
		}

		if (current.skipMessagesWithStackTrace && StackTraceDetector.looksLikeStackTrace(text)) {
			if (mutateContinuation) {
				setHideFollowing(threadKey, false);
			}
			return FilterEvaluation.passThrough();
		}

		if (continuation && isHideFollowing(threadKey)) {
			return new FilterEvaluation(true, null);
		}

		boolean matches = false;
		FilterType matchType = null;
		int seenBasic = 0;

		for (String entry : current.lists.basicFilters()) {
			if (entry == null || entry.isEmpty()) {
				continue;
			}
			if (seenBasic >= current.maxFiltersPerList) {
				break;
			}
			seenBasic++;
			if (current.ignoreCase) {
				if (text.toLowerCase(Locale.ROOT).contains(entry.toLowerCase(Locale.ROOT))) {
					matches = true;
					matchType = FilterType.BASIC;
					break;
				}
			} else if (text.contains(entry)) {
				matches = true;
				matchType = FilterType.BASIC;
				break;
			}
		}

		if (!matches) {
			for (int i = 0; i < current.compiledRegexPatterns.size(); i++) {
				if (TimedRegex.find(current.compiledRegexPatterns.get(i), text, current.regexMatchTimeoutMillis)) {
					matches = true;
					matchType = current.compiledRegexTypes.get(i);
					break;
				}
			}
		}

		boolean filtered = applyFilterMode(matches, current.whitelistMode);
		if (mutateContinuation) {
			if (!continuation) {
				setHideFollowing(threadKey, filtered);
			} else if (!filtered) {
				setHideFollowing(threadKey, false);
			}
		}
		return new FilterEvaluation(filtered, matchType);
	}

	private static boolean isProtected(Snapshot current, LogMessage message, String text) {
		if (current.protectErrorLogs && isErrorLevel(message.getLevel())) {
			return true;
		}
		if (isStartupProtected(current, text) || isStartupProtected(current, message.getFullMessage())) {
			return true;
		}
		return matchesNeverFilter(current, text) || matchesNeverFilter(current, message.getFullMessage());
	}

	private static boolean isStartupProtected(Snapshot current, String text) {
		if (!current.protectStartupLogs || text == null || text.isEmpty()) {
			return false;
		}
		for (int i = 0; i < STARTUP_MARKERS.length; i++) {
			if (text.contains(STARTUP_MARKERS[i])) {
				return true;
			}
		}
		return false;
	}

	private void warnIfWhitelistMaySilence(FilterSettings settings) {
		if (settings.whitelistMode() && snapshot.filterList.isEmpty()) {
			LOGGER.warning("whitelistMode is on and no filters are active; the console may show almost nothing.");
		} else if (settings.whitelistMode() && !settings.protectErrorLogs() && settings.neverFilters().isEmpty()) {
			LOGGER.warning("whitelistMode is on without neverFilters or protectErrorLogs; broad filters can silence the console.");
		}
	}

	private static boolean isErrorLevel(String level) {
		return level != null && ("ERROR".equalsIgnoreCase(level) || "FATAL".equalsIgnoreCase(level));
	}

	private static boolean matchesNeverFilter(Snapshot current, String text) {
		if (text == null || text.isEmpty() || current.neverFilters.isEmpty()) {
			return false;
		}
		for (String entry : current.neverFilters) {
			if (entry == null || entry.isEmpty()) {
				continue;
			}
			if (current.ignoreCase) {
				if (text.toLowerCase(Locale.ROOT).contains(entry.toLowerCase(Locale.ROOT))) {
					return true;
				}
			} else if (text.contains(entry)) {
				return true;
			}
		}
		return false;
	}

	private static String resolveThreadKey(String threadName) {
		if (threadName != null && !threadName.isEmpty()) {
			return threadName;
		}
		return Thread.currentThread().getName();
	}

	private boolean isHideFollowing(String threadKey) {
		return Boolean.TRUE.equals(hideFollowingStack.get(threadKey));
	}

	private void setHideFollowing(String threadKey, boolean hide) {
		hideFollowingStack.put(threadKey, Boolean.valueOf(hide));
	}

	private static Optional<FilterType> findMatchingFilter(Snapshot current, LogMessage message) {
		for (ActiveFilter activeFilter : current.filterList) {
			if (activeFilter.entry().shouldFilter(message)) {
				return Optional.of(activeFilter.type());
			}
		}
		return Optional.empty();
	}

	public static boolean applyFilterMode(boolean matches, boolean whitelistMode) {
		return whitelistMode ? !matches : matches;
	}

	public int filterCount() {
		return snapshot.filterList.size();
	}

	@Override
	public boolean isFilterLatestLog() {
		return snapshot.filterLatestLog;
	}

	@Override
	public boolean isSkipMessagesWithStackTrace() {
		return snapshot.skipMessagesWithStackTrace;
	}

	@Override
	public boolean isEnabled() {
		return snapshot.enabled;
	}

	@Override
	public boolean isFilterSystemStreams() {
		return snapshot.filterSystemStreams;
	}

	@Override
	public boolean isAllowFileCommands() {
		return snapshot.allowFileCommands;
	}

	@Override
	public long getMaxImportBytes() {
		return snapshot.maxImportBytes;
	}

	@Override
	public int getCommandPermissionLevel() {
		return snapshot.commandPermissionLevel;
	}

	@Override
	public String getConsoleCharset() {
		return snapshot.consoleCharset;
	}

	public boolean isIgnoreCase() {
		return snapshot.ignoreCase;
	}

	public boolean isWhitelistMode() {
		return snapshot.whitelistMode;
	}

	public String getActiveProfile() {
		return snapshot.activeProfile;
	}

	public FilterLists getLists() {
		return snapshot.lists;
	}

	public FilterSummary getSummary() {
		Snapshot current = snapshot;
		int loggerCount = countNonEmpty(current.lists.loggerFilters());
		int sourceCount = countNonEmpty(current.lists.sourceFilters());
		return new FilterSummary(
			countNonEmpty(current.lists.basicFilters()),
			countNonEmpty(current.lists.regexFilters()),
			countNonEmpty(current.lists.levelFilters()),
			countNonEmpty(current.lists.threadFilters()),
			sourceCount + loggerCount,
			countNonEmpty(current.lists.modIdFilters()),
			filterCount(),
			current.activeProfile,
			current.ignoreCase,
			current.whitelistMode,
			current.filterLatestLog,
			current.skipMessagesWithStackTrace
		);
	}

	public static int countNonEmpty(List<? extends String> values) {
		if (values == null) {
			return 0;
		}
		int count = 0;
		for (String value : values) {
			if (value != null && !value.isEmpty()) {
				count++;
			}
		}
		return count;
	}

	private static final class ActiveFilter {
		private final FilterType type;
		private final FilterEntry entry;

		private ActiveFilter(FilterType type, FilterEntry entry) {
			this.type = type;
			this.entry = entry;
		}

		private FilterType type() {
			return type;
		}

		private FilterEntry entry() {
			return entry;
		}
	}

	private static final class Snapshot {
		private static final Snapshot EMPTY = build(FilterLists.EMPTY, FilterSettings.DEFAULTS);

		private final FilterLists lists;
		private final List<ActiveFilter> filterList;
		private final List<Pattern> compiledRegexPatterns;
		private final List<FilterType> compiledRegexTypes;
		private final boolean enabled;
		private final boolean ignoreCase;
		private final boolean whitelistMode;
		private final boolean filterLatestLog;
		private final boolean skipMessagesWithStackTrace;
		private final boolean hideStackContinuations;
		private final boolean filterSystemStreams;
		private final boolean allowFileCommands;
		private final boolean protectErrorLogs;
		private final boolean protectStartupLogs;
		private final int maxRegexLength;
		private final int maxFiltersPerList;
		private final long maxImportBytes;
		private final long regexMatchTimeoutMillis;
		private final int commandPermissionLevel;
		private final String consoleCharset;
		private final List<String> neverFilters;
		private final String activeProfile;

		private Snapshot(
				FilterLists lists,
				List<ActiveFilter> filterList,
				List<Pattern> compiledRegexPatterns,
				List<FilterType> compiledRegexTypes,
				FilterSettings settings) {
			this.lists = lists;
			this.filterList = filterList;
			this.compiledRegexPatterns = compiledRegexPatterns;
			this.compiledRegexTypes = compiledRegexTypes;
			this.enabled = settings.enabled();
			this.ignoreCase = settings.ignoreCase();
			this.whitelistMode = settings.whitelistMode();
			this.filterLatestLog = settings.filterLatestLog();
			this.skipMessagesWithStackTrace = settings.skipMessagesWithStackTrace();
			this.hideStackContinuations = settings.hideStackContinuations();
			this.filterSystemStreams = settings.filterSystemStreams();
			this.allowFileCommands = settings.allowFileCommands();
			this.protectErrorLogs = settings.protectErrorLogs();
			this.protectStartupLogs = settings.protectStartupLogs();
			this.maxRegexLength = settings.maxRegexLength();
			this.maxFiltersPerList = settings.maxFiltersPerList();
			this.maxImportBytes = settings.maxImportBytes();
			this.regexMatchTimeoutMillis = settings.regexMatchTimeoutMillis();
			this.commandPermissionLevel = settings.commandPermissionLevel();
			this.consoleCharset = settings.consoleCharset();
			this.neverFilters = settings.neverFilters();
			this.activeProfile = settings.activeProfile();
		}

		private static Snapshot build(FilterLists lists, FilterSettings settings) {
			FilterLists safeLists = lists != null ? lists : FilterLists.EMPTY;
			FilterSettings safeSettings = settings != null ? settings : FilterSettings.DEFAULTS;
			boolean ignoreCase = safeSettings.ignoreCase();
			int maxFilters = safeSettings.maxFiltersPerList();
			int maxRegexLength = safeSettings.maxRegexLength();
			long regexTimeout = safeSettings.regexMatchTimeoutMillis();
			List<ActiveFilter> filterList = new ArrayList<ActiveFilter>();
			List<Pattern> compiledRegexPatterns = new ArrayList<Pattern>();
			List<FilterType> compiledRegexTypes = new ArrayList<FilterType>();

			int added = 0;
			for (String entry : safeList(safeLists.basicFilters())) {
				if (entry != null && !entry.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.BASIC, FilterEntry.wildcard(entry, ignoreCase)));
					added++;
				}
			}

			added = 0;
			for (String entry : safeList(safeLists.regexFilters())) {
				if (entry != null && !entry.isEmpty() && added < maxFilters && entry.length() <= maxRegexLength
						&& RegexValidator.isValid(entry, ignoreCase)) {
					try {
						int flags = ignoreCase ? Pattern.CASE_INSENSITIVE : 0;
						Pattern pattern = Pattern.compile(entry, flags);
						compiledRegexPatterns.add(pattern);
						compiledRegexTypes.add(FilterType.REGEX);
						filterList.add(new ActiveFilter(FilterType.REGEX, FilterEntry.regex(pattern, regexTimeout)));
						added++;
					} catch (PatternSyntaxException ignored) {
						// Expresión inválida en config; se omite
					}
				}
			}

			added = 0;
			for (String level : safeList(safeLists.levelFilters())) {
				if (level != null && !level.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.LEVEL, FilterEntry.level(level)));
					added++;
				}
			}

			added = 0;
			for (String thread : safeList(safeLists.threadFilters())) {
				if (thread != null && !thread.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.THREAD, FilterEntry.thread(thread, ignoreCase)));
					added++;
				}
			}

			added = 0;
			for (String source : safeList(safeLists.sourceFilters())) {
				if (source != null && !source.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.SOURCE, FilterEntry.source(source, ignoreCase)));
					added++;
				}
			}

			added = 0;
			for (String logger : safeList(safeLists.loggerFilters())) {
				if (logger != null && !logger.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.LOGGER, FilterEntry.logger(logger, ignoreCase)));
					added++;
				}
			}

			added = 0;
			for (String modId : safeList(safeLists.modIdFilters())) {
				if (modId != null && !modId.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.MOD_ID, FilterEntry.modId(modId)));
					added++;
				}
			}

			added = 0;
			for (String fragment : safeList(safeSettings.modIdContainsFilters())) {
				if (fragment != null && !fragment.isEmpty() && added < maxFilters) {
					filterList.add(new ActiveFilter(FilterType.MOD_ID, FilterEntry.modIdContains(fragment)));
					added++;
				}
			}

			return new Snapshot(
				safeLists,
				Collections.unmodifiableList(filterList),
				Collections.unmodifiableList(compiledRegexPatterns),
				Collections.unmodifiableList(compiledRegexTypes),
				safeSettings
			);
		}

		private static List<String> safeList(List<String> values) {
			return values != null ? values : Collections.<String>emptyList();
		}
	}
}
