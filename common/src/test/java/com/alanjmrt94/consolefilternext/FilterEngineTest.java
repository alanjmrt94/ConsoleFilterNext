package com.alanjmrt94.consolefilternext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class FilterEngineTest {

	@Test
	void blacklistModeHidesMatchingMessages() {
		assertTrue(FilterEngine.applyFilterMode(true, false));
		assertFalse(FilterEngine.applyFilterMode(false, false));
	}

	@Test
	void whitelistModeShowsOnlyMatchingMessages() {
		assertFalse(FilterEngine.applyFilterMode(true, true));
		assertTrue(FilterEngine.applyFilterMode(false, true));
	}

	@Test
	void evaluateNullIsSafe() {
		FilterEngine engine = new FilterEngine();
		assertFalse(engine.evaluate(null).filtered());
	}

	@Test
	void rebuildSkipsNullEntries() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Arrays.asList("keep", null, ""), Collections.emptyList()),
			false,
			false,
			true,
			false,
			"invented"
		);
		assertEquals(1, engine.filterCount());
		assertEquals(FilterProfiles.DEFAULT, engine.getActiveProfile());
		assertTrue(engine.evaluate(message("keep this")).filtered());
	}

	@Test
	void hidesStackContinuationAfterFilteredParent() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		assertTrue(engine.evaluate(message("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
		assertFalse(engine.evaluate(message("normal line")).filtered());
		assertFalse(engine.evaluate(message("at the end of tick")).filtered());
	}

	@Test
	void continuationHideIsKeyedByLogThread() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluate(messageOn("Server thread", "boom failed")).filtered());
		assertFalse(engine.evaluate(messageOn("Netty Server IO", "\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
		assertTrue(engine.evaluate(messageOn("Server thread", "\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
	}

	@Test
	void reloadClearsContinuationHideState() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		engine.reload(
			lists(Collections.emptyList(), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertFalse(engine.evaluate(message("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
	}

	@Test
	void fakeFrameAfterHiddenParentStaysVisible() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		assertFalse(engine.evaluate(message("\tat com.example.Foo.bar()")).filtered());
	}

	@Test
	void modIdContainsFiltersMatchSubstring() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.emptyList(), Collections.emptyList()),
			FilterSettings.builder().modIdContainsFilters(List.of("in")).build()
		);
		assertTrue(engine.evaluate(new LogMessage("0", "Server thread", "INFO", "minecraft", "tick")).filtered());
		assertFalse(engine.evaluate(new LogMessage("0", "Server thread", "INFO", "create", "tick")).filtered());
	}

	@Test
	void skipDoesNotTreatBareAtLineAsStack() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("Foo.bar"), Collections.emptyList()),
			false,
			false,
			true,
			true,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluate(message("at com.example.Foo.bar(Foo.java:1)")).filtered());
	}

	@Test
	void disabledEngineDoesNotHideMessages() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("noise"), Collections.emptyList()),
			FilterSettings.builder().enabled(false).build()
		);
		assertFalse(engine.evaluate(message("noise line")).filtered());
		assertFalse(engine.evaluatePlain("noise line").filtered());
	}

	@Test
	void neverFiltersKeepMatchingMessages() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("noise"), Collections.emptyList()),
			FilterSettings.builder().neverFilters(List.of("keep-me")).build()
		);
		assertTrue(engine.evaluate(message("noise line")).filtered());
		assertFalse(engine.evaluate(message("noise keep-me")).filtered());
	}

	@Test
	void protectErrorLogsKeepsErrorAndFatal() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			FilterSettings.builder().protectErrorLogs(true).build()
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		assertFalse(engine.evaluate(new LogMessage("0", "Server thread", "ERROR", "test", "boom failed")).filtered());
		assertFalse(engine.evaluate(new LogMessage("0", "Server thread", "FATAL", "test", "boom failed")).filtered());
	}

	@Test
	void hideStackContinuationsCanBeDisabled() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			FilterSettings.builder().hideStackContinuations(false).build()
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		assertFalse(engine.evaluate(message("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
	}

	@Test
	void skipsRegexLongerThanMaxRegexLength() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.emptyList(), List.of("noise.+")),
			FilterSettings.builder().maxRegexLength(4).build()
		);
		assertEquals(0, engine.filterCount());
		assertFalse(engine.evaluate(message("noise line")).filtered());
	}

	@Test
	void capsFiltersPerList() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(List.of("one", "two", "three"), Collections.emptyList()),
			FilterSettings.builder().maxFiltersPerList(2).build()
		);
		assertEquals(2, engine.filterCount());
		assertTrue(engine.evaluate(message("one")).filtered());
		assertFalse(engine.evaluate(message("three")).filtered());
	}

	@Test
	void dryRunDoesNotArmContinuationHide() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			false,
			FilterProfiles.DEFAULT
		);
		assertTrue(engine.evaluatePlainDryRun("boom failed").filtered());
		assertFalse(engine.evaluatePlain("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)").filtered());
		assertTrue(engine.evaluatePlain("boom failed").filtered());
		assertTrue(engine.evaluatePlain("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)").filtered());
	}

	@Test
	void skipWithAttachedThrowableClearsContinuationHide() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			FilterSettings.builder().skipMessagesWithStackTrace(true).hideStackContinuations(true).build()
		);
		assertTrue(engine.evaluate(message("boom failed")).filtered());
		assertFalse(engine.evaluate(new LogMessage(
			"0",
			"Server thread",
			"ERROR",
			"test",
			"boom exploded",
			true
		)).filtered());
		assertFalse(engine.evaluate(message("\tat net.minecraft.server.MinecraftServer.run(MinecraftServer.java:1)")).filtered());
	}

	@Test
	void numericCapsAreClamped() {
		FilterSettings settings = FilterSettings.builder()
			.maxRegexLength(99_999)
			.maxFiltersPerList(99_999)
			.maxImportBytes(99_999_999L)
			.regexMatchTimeoutMillis(99_999L)
			.build();
		assertEquals(FilterSettings.MAX_MAX_REGEX_LENGTH, settings.maxRegexLength());
		assertEquals(FilterSettings.MAX_MAX_FILTERS_PER_LIST, settings.maxFiltersPerList());
		assertEquals(FilterSettings.MAX_MAX_IMPORT_BYTES, settings.maxImportBytes());
		assertEquals(FilterSettings.MAX_REGEX_MATCH_TIMEOUT_MILLIS, settings.regexMatchTimeoutMillis());
	}

	@Test
	void skipMessagesWithStackTraceKeepsContinuation() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("boom"), Collections.emptyList()),
			false,
			false,
			true,
			true,
			FilterProfiles.DEFAULT
		);
		assertFalse(engine.evaluate(message("boom\n\tat net.minecraft.Foo.bar()")).filtered());
		assertFalse(engine.evaluatePlain("Caused by: java.lang.RuntimeException").filtered());
	}

	@Test
	void protectStartupLogsKeepsDoneLine() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.singletonList("Done"), Collections.emptyList()),
			FilterSettings.builder().protectStartupLogs(true).build()
		);
		assertFalse(engine.evaluatePlain("Done (3.2s)! For help, type \"help\"").filtered());
		engine.reload(
			lists(Collections.singletonList("Done"), Collections.emptyList()),
			FilterSettings.builder().protectStartupLogs(false).build()
		);
		assertTrue(engine.evaluatePlain("Done (3.2s)! For help, type \"help\"").filtered());
	}

	@Test
	void skipsCatastrophicRegex() {
		FilterEngine engine = new FilterEngine();
		engine.reload(
			lists(Collections.emptyList(), List.of("(a+)+")),
			FilterSettings.DEFAULTS
		);
		assertEquals(0, engine.filterCount());
	}

	@Test
	void mergeListsKeepsGeneralAndProfileEntries() {
		assertEquals(List.of("keep", "debug"), FilterSettings.mergeLists(List.of("keep"), List.of("debug")));
	}

	@Test
	void defaultFilterLatestLogIsFalseOnlyOnDedicated() {
		assertTrue(FilterSettings.defaultFilterLatestLog(false));
		assertFalse(FilterSettings.defaultFilterLatestLog(true));
		assertTrue(FilterSettings.DEFAULTS.filterLatestLog());
	}

	private static LogMessage message(String text) {
		return messageOn("Server thread", text);
	}

	private static LogMessage messageOn(String thread, String text) {
		return new LogMessage("0", thread, "INFO", "test", text);
	}

	private static FilterLists lists(List<String> basic, List<String> regex) {
		return new FilterLists(
			basic,
			regex,
			Collections.emptyList(),
			Collections.emptyList(),
			Collections.emptyList(),
			Collections.emptyList(),
			Collections.emptyList()
		);
	}
}
