package com.alanjmrt94.consolefilternext.filter;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;

/**
 * Charset de la consola: el del {@link PrintStream} original o las propiedades
 * de stdout, sin intentar adivinar el emulador de terminal.
 */
final class ConsoleCharset {

	private ConsoleCharset() {
	}

	static Charset detect(OutputStream out) {
		return detect(out, null);
	}

	static Charset detect(OutputStream out, String override) {
		Charset forced = charsetFromName(override);
		if (forced != null) {
			return forced;
		}
		if (out instanceof PrintStream) {
			Charset fromStream = charsetOf((PrintStream) out);
			if (fromStream != null) {
				return fromStream;
			}
		}
		Charset fromProperty = charsetFromProperty("stdout.encoding");
		if (fromProperty != null) {
			return fromProperty;
		}
		fromProperty = charsetFromProperty("native.encoding");
		if (fromProperty != null) {
			return fromProperty;
		}
		fromProperty = charsetFromProperty("sun.stdout.encoding");
		if (fromProperty != null) {
			return fromProperty;
		}
		return Charset.defaultCharset();
	}

	private static Charset charsetOf(PrintStream printStream) {
		try {
			Method method = PrintStream.class.getMethod("charset");
			Object value = method.invoke(printStream);
			return value instanceof Charset ? (Charset) value : null;
		} catch (Exception ignored) {
			return null;
		}
	}

	private static Charset charsetFromProperty(String key) {
		return charsetFromName(System.getProperty(key));
	}

	private static Charset charsetFromName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return null;
		}
		try {
			return Charset.forName(name.trim());
		} catch (IllegalCharsetNameException ignored) {
			return null;
		} catch (UnsupportedCharsetException ignored) {
			return null;
		}
	}
}
