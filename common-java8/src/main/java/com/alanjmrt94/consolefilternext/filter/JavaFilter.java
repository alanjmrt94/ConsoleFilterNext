package com.alanjmrt94.consolefilternext.filter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Filter;
import java.util.logging.LogRecord;

import com.alanjmrt94.consolefilternext.FilterHost;
import com.alanjmrt94.consolefilternext.LogMessage;

public class JavaFilter implements Filter, CustomFilter {

	private final FilterHost host;
	private volatile Filter previous;

	public JavaFilter(FilterHost host) {
		this.host = host;
	}

	@Override
	public void applyFilter(FilterHost host) {
		java.util.logging.Logger root = java.util.logging.Logger.getLogger("");
		Filter existing = root.getFilter();
		if (existing != this) {
			previous = existing;
		}
		root.setFilter(this);
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return host.getConfig().shouldFilter(message);
	}

	@Override
	public boolean isLoggable(LogRecord record) {
		Filter chained = previous;
		if (chained != null && chained != this && !chained.isLoggable(record)) {
			return false;
		}
		LogMessage logMessage = new LogMessage(
			record.getMillis() + "",
			resolveThreadName(record),
			record.getLevel() != null ? record.getLevel().getName() : "",
			record.getLoggerName(),
			record.getMessage()
		);
		return !host.recordAndShouldFilter(logMessage);
	}

	/**
	 * Nombre del hilo que originó el registro. Si JUL despacha a otro hilo,
	 * se resuelve por el id del {@code LogRecord}.
	 */
	@SuppressWarnings("deprecation")
	private static final ConcurrentHashMap<Long, String> THREAD_NAMES = new ConcurrentHashMap<Long, String>();

	static String resolveThreadName(LogRecord record) {
		Thread current = Thread.currentThread();
		if (record == null) {
			return current.getName();
		}
		long recordId = record.getThreadID();
		if (current.getId() == recordId) {
			return rememberThread(recordId, current.getName());
		}
		try {
			for (Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
				Thread thread = entry.getKey();
				if (thread.getId() == recordId) {
					return rememberThread(recordId, thread.getName());
				}
			}
		} catch (SecurityException ignored) {
			// Sin permiso para listar hilos: se usa la caché o el hilo actual.
		}
		String cached = THREAD_NAMES.get(Long.valueOf(recordId));
		return cached != null ? cached : current.getName();
	}

	private static String rememberThread(long threadId, String name) {
		if (name != null && !name.isEmpty()) {
			THREAD_NAMES.put(Long.valueOf(threadId), name);
		}
		return name;
	}
}
