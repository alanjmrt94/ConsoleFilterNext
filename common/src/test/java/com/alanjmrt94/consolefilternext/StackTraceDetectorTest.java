package com.alanjmrt94.consolefilternext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StackTraceDetectorTest {

	@Test
	void detectsStackTraceLines() {
		assertTrue(StackTraceDetector.looksLikeStackTrace("\tat net.minecraft.server.MinecraftServer.run"));
		assertTrue(StackTraceDetector.looksLikeStackTrace("Caused by: java.lang.RuntimeException"));
		assertFalse(StackTraceDetector.looksLikeStackTrace("[Server thread/INFO]: Done"));
	}

	@Test
	void detectsContinuationLines() {
		assertTrue(StackTraceDetector.isContinuationLine("\tat com.example.Mod.run(Mod.java:12)"));
		assertTrue(StackTraceDetector.isContinuationLine("Caused by: java.io.IOException"));
		assertTrue(StackTraceDetector.isContinuationLine("Suppressed: java.lang.IllegalStateException"));
		assertTrue(StackTraceDetector.isContinuationLine("... 12 more"));
		assertTrue(StackTraceDetector.isContinuationLine("... 3 common frames omitted"));
		assertTrue(StackTraceDetector.isContinuationLine("\tat java.base/java.lang.Thread.run(Thread.java:840)"));
		assertFalse(StackTraceDetector.isContinuationLine("Saving chunks"));
		assertFalse(StackTraceDetector.isContinuationLine("at the end of tick"));
		assertFalse(StackTraceDetector.isContinuationLine("... waiting"));
		assertFalse(StackTraceDetector.isContinuationLine("\tat com.example.Foo.bar()"));
		assertTrue(StackTraceDetector.isContinuationLine("\tat com.example.Mod.run(Native Method)"));
		assertTrue(StackTraceDetector.isContinuationLine("\tat com.example.Mod.run(Unknown Source)"));
		assertFalse(StackTraceDetector.looksLikeStackTrace("at com.example.Foo.bar(Foo.java:1)"));
	}
}
