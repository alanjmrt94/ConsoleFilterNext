package com.alanjmrt94.consolefilternext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModIdResolverTest {

	@Test
	void matchesModIdInLoggerName() {
		assertTrue(ModIdResolver.matchesHeuristic("com.simibubi.create.content.kinetics", "create"));
		assertTrue(ModIdResolver.matchesHeuristic("create", "create"));
		assertFalse(ModIdResolver.matchesHeuristic("net.minecraft.server", "create"));
	}

	@Test
	void rejectsShortSubstringInsideAnotherName() {
		assertFalse(ModIdResolver.matchesHeuristic("net.minecraft.server", "in"));
		assertFalse(ModIdResolver.matchesHeuristic("minecraft", "in"));
		assertTrue(ModIdResolver.matchesHeuristic("in.example.mod", "in"));
	}

	@Test
	void matchesCamelCaseAndDigitBoundaries() {
		assertTrue(ModIdResolver.matchesHeuristic("CreateClient", "create"));
		assertTrue(ModIdResolver.matchesHeuristic("CreateClient", "client"));
		assertTrue(ModIdResolver.matchesHeuristic("ftbLibrary", "ftb"));
		assertTrue(ModIdResolver.matchesHeuristic("ftb2", "ftb"));
		assertFalse(ModIdResolver.matchesHeuristic("minecraft", "mine"));
	}

	@Test
	void containsMatchIsSubstring() {
		assertTrue(ModIdResolver.messageContainsModId("minecraft", "in"));
		assertFalse(ModIdResolver.messageContainsModId("create", "in"));
	}
}
