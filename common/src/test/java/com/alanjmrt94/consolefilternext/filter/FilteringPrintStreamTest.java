package com.alanjmrt94.consolefilternext.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;

import org.junit.jupiter.api.Test;

import com.alanjmrt94.consolefilternext.FilterConfigView;
import com.alanjmrt94.consolefilternext.FilterEngine;
import com.alanjmrt94.consolefilternext.FilterHost;
import com.alanjmrt94.consolefilternext.FilterStats;

class FilteringPrintStreamTest {

	@Test
	void printWithoutNewlineIsEmittedImmediately() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		TestStream stream = new TestStream(out, message -> false);
		stream.print("hola");
		assertEquals("hola", decoded(out));
		stream.println();
		assertEquals("hola\n", decoded(out).replace("\r\n", "\n"));
	}

	@Test
	void printlnStillFiltersCompleteLine() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		TestStream stream = new TestStream(out, "ocultar"::equals);
		stream.println("ocultar");
		stream.println("visible");
		assertEquals("visible\n", decoded(out).replace("\r\n", "\n"));
	}

	@Test
	void filtersCompleteUtf8LineSplitAcrossWrites() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		TestStream stream = new TestStream(out, "ocultar"::equals);
		byte[] line = "ocultar\nvisible\n".getBytes(Charset.defaultCharset());
		stream.write(line, 0, 3);
		stream.write(line, 3, line.length - 3);
		assertEquals("visible\n", decoded(out).replace("\r\n", "\n"));
	}

	@Test
	void keepsMultibyteCharacterSplitAcrossWrites() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		TestStream stream = new TestStream(out, message -> false);
		byte[] encoded = "ñ\n".getBytes(Charset.defaultCharset());
		stream.write(encoded[0]);
		stream.write(encoded, 1, encoded.length - 1);
		assertEquals("ñ\n", decoded(out).replace("\r\n", "\n"));
	}

	@Test
	void closeFlushesRemainderWithoutClosingTarget() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		TestStream stream = new TestStream(out, message -> false);
		stream.print("resto");
		stream.close();
		assertEquals("resto", decoded(out));
		assertFalse(stream.checkError());
	}

	private static String decoded(ByteArrayOutputStream out) {
		return out.toString(Charset.defaultCharset());
	}

	private static final class TestStream extends FilteringPrintStream {
		TestStream(ByteArrayOutputStream out, java.util.function.Predicate<String> hide) {
			super(out, new TestHost(hide));
		}
	}

	private static final class TestHost implements FilterHost {
		private final java.util.function.Predicate<String> hide;
		private final FilterStats stats = new FilterStats();

		TestHost(java.util.function.Predicate<String> hide) {
			this.hide = hide;
		}

		@Override
		public boolean shouldFilterMessage(String message) {
			return hide.test(message);
		}

		@Override
		public FilterConfigView getConfig() {
			return new FilterEngine();
		}

		@Override
		public FilterStats getStats() {
			return stats;
		}
	}
}
