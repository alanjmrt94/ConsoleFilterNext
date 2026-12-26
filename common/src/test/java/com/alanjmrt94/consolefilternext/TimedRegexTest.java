package com.alanjmrt94.consolefilternext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class TimedRegexTest {

	@Test
	void findsSimpleMatch() {
		assertTrue(TimedRegex.find(Pattern.compile("noise"), "noise line", 50L));
	}

	@Test
	void timeoutLeavesLineUnmatched() {
		TimedRegex.resetWarningForTests();
		String payload = "a".repeat(40) + "!";
		assertFalse(TimedRegex.find(Pattern.compile("(a+)+$"), payload, 1L));
	}
}
