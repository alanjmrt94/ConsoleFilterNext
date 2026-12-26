package com.alanjmrt94.consolefilternext.filter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import com.alanjmrt94.consolefilternext.FilterHost;

/**
 * PrintStream que filtra print/printf/write/println.
 * Lo incompleto se emite al toque; el filtro se aplica al cerrar la línea.
 */
abstract class FilteringPrintStream extends PrintStream {

	private final FilterHost host;
	private final OutputStream target;
	private final Charset streamCharset;
	private final ByteArrayOutputStream lineBuffer = new ByteArrayOutputStream();
	private final ByteArrayOutputStream pendingBytes = new ByteArrayOutputStream();
	private int emittedPrefix;

	FilteringPrintStream(OutputStream out, FilterHost host) {
		this(out, host, ConsoleCharset.detect(out, charsetOverride(host)));
	}

	private static String charsetOverride(FilterHost host) {
		if (host == null || host.getConfig() == null) {
			return "";
		}
		return host.getConfig().getConsoleCharset();
	}

	FilteringPrintStream(OutputStream out, FilterHost host, Charset streamCharset) {
		super(out, true, streamCharset);
		this.host = host;
		this.target = out;
		this.streamCharset = streamCharset;
	}

	@Override
	public void print(String line) {
		writeBytes((line == null ? "null" : line).getBytes(streamCharset), false, true);
	}

	@Override
	public void print(Object value) {
		print(String.valueOf(value));
	}

	@Override
	public void println() {
		writeBytes(new byte[0], true, false);
	}

	@Override
	public void println(String line) {
		writeBytes((line == null ? "null" : line).getBytes(streamCharset), true, false);
	}

	@Override
	public void println(Object value) {
		println(String.valueOf(value));
	}

	@Override
	public PrintStream printf(String format, Object... args) {
		return format(format, args);
	}

	@Override
	public PrintStream printf(Locale locale, String format, Object... args) {
		return format(locale, format, args);
	}

	@Override
	public PrintStream format(String format, Object... args) {
		print(String.format(format, args));
		return this;
	}

	@Override
	public PrintStream format(Locale locale, String format, Object... args) {
		print(String.format(locale, format, args));
		return this;
	}

	@Override
	public void write(int b) {
		writeBytes(new byte[] {(byte) b}, false, false);
	}

	@Override
	public void write(byte[] buf, int off, int len) {
		if (buf == null || len <= 0) {
			return;
		}
		byte[] copy = new byte[len];
		System.arraycopy(buf, off, copy, 0, len);
		writeBytes(copy, false, false);
	}

	@Override
	public void flush() {
		synchronized (this) {
			flushCompleteLines();
			emitVisibleIncomplete();
		}
		super.flush();
	}

	@Override
	public void close() {
		// Vacía el resto sin cerrar System.out / System.err.
		flush();
	}

	private synchronized void writeBytes(byte[] data, boolean newline, boolean emitIncomplete) {
		pendingBytes.write(data, 0, data.length);
		if (newline) {
			pendingBytes.write('\n');
		}
		byte[] pending = drainCompleteBytes();
		if (pending.length > 0) {
			lineBuffer.write(pending, 0, pending.length);
		}
		flushCompleteLines();
		if (newline) {
			flushRemainder();
		} else if (emitIncomplete) {
			emitVisibleIncomplete();
		}
	}

	private byte[] drainCompleteBytes() {
		byte[] data = pendingBytes.toByteArray();
		int complete = visiblePrefixLength(data);
		pendingBytes.reset();
		if (complete < data.length) {
			pendingBytes.write(data, complete, data.length - complete);
		}
		if (complete <= 0) {
			return new byte[0];
		}
		byte[] prefix = new byte[complete];
		System.arraycopy(data, 0, prefix, 0, complete);
		return prefix;
	}

	private void flushCompleteLines() {
		byte[] data = lineBuffer.toByteArray();
		int start = 0;
		for (int i = 0; i < data.length; i++) {
			byte value = data[i];
			if (value != '\n' && value != '\r') {
				continue;
			}
			emitCompleteLine(data, start, i - start, true);
			if (value == '\r' && i + 1 < data.length && data[i + 1] == '\n') {
				i++;
			}
			start = i + 1;
		}
		if (start == 0) {
			return;
		}
		lineBuffer.reset();
		emittedPrefix = 0;
		if (start < data.length) {
			lineBuffer.write(data, start, data.length - start);
		}
	}

	private void emitVisibleIncomplete() {
		byte[] data = lineBuffer.toByteArray();
		if (emittedPrefix >= data.length) {
			return;
		}
		writeRaw(data, emittedPrefix, data.length - emittedPrefix);
		emittedPrefix = data.length;
	}

	private void flushRemainder() {
		emitVisibleIncomplete();
		lineBuffer.reset();
		emittedPrefix = 0;
	}

	private void emitCompleteLine(byte[] data, int offset, int length, boolean newline) {
		String line = decode(data, offset, length);
		boolean hide = !line.isEmpty() && host.getConfig().isFilterSystemStreams() && host.shouldFilterMessage(line);
		if (!hide) {
			int already = offset == 0 ? emittedPrefix : 0;
			if (already < length) {
				writeRaw(data, offset + already, length - already);
			}
			if (newline) {
				writeRaw(new byte[] {'\n'}, 0, 1);
			}
		} else if (emittedPrefix > 0 && offset == 0 && newline) {
			// El prefijo ya salió; se cierra la línea para no pegar el log siguiente.
			writeRaw(new byte[] {'\n'}, 0, 1);
		}
		emittedPrefix = 0;
	}

	private String decode(byte[] data, int offset, int length) {
		if (length <= 0) {
			return "";
		}
		return new String(data, offset, length, streamCharset);
	}

	private void writeRaw(byte[] data, int offset, int length) {
		if (length <= 0) {
			return;
		}
		try {
			target.write(data, offset, length);
			target.flush();
		} catch (IOException exception) {
			setError();
		}
	}

	private int visiblePrefixLength(byte[] data) {
		if (!StandardCharsets.UTF_8.equals(streamCharset)) {
			return data.length;
		}
		int index = 0;
		while (index < data.length) {
			int needed = utf8SequenceLength(data[index]);
			if (needed <= 0 || index + needed > data.length) {
				break;
			}
			index += needed;
		}
		return index;
	}

	private static int utf8SequenceLength(byte lead) {
		int value = lead & 0xFF;
		if (value < 0x80) {
			return 1;
		}
		if (value >= 0xC2 && value <= 0xDF) {
			return 2;
		}
		if (value >= 0xE0 && value <= 0xEF) {
			return 3;
		}
		if (value >= 0xF0 && value <= 0xF4) {
			return 4;
		}
		return 1;
	}
}
