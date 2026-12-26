package com.alanjmrt94.consolefilternext;

/**
 * CharSequence que aborta el match si se agota el tiempo. Sirve en Java 8,
 * donde {@link java.util.regex.Matcher} no tiene timeout nativo.
 */
final class TimeoutCharSequence implements CharSequence {

	private final CharSequence inner;
	private final long deadlineNanos;

	TimeoutCharSequence(CharSequence inner, long timeoutMillis) {
		this.inner = inner;
		this.deadlineNanos = System.nanoTime() + timeoutMillis * 1_000_000L;
	}

	@Override
	public int length() {
		check();
		return inner.length();
	}

	@Override
	public char charAt(int index) {
		check();
		return inner.charAt(index);
	}

	@Override
	public CharSequence subSequence(int start, int end) {
		check();
		return new TimeoutCharSequence(inner.subSequence(start, end), remainingMillis());
	}

	@Override
	public String toString() {
		return inner.toString();
	}

	private void check() {
		if (System.nanoTime() > deadlineNanos) {
			throw new RegexTimeoutException();
		}
	}

	private long remainingMillis() {
		long remaining = (deadlineNanos - System.nanoTime()) / 1_000_000L;
		return remaining > 0L ? remaining : 1L;
	}
}
