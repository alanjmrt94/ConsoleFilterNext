package com.alanjmrt94.consolefilternext.filter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.filter.AbstractFilter;

import com.alanjmrt94.consolefilternext.FilterConfigView;
import com.alanjmrt94.consolefilternext.FilterHost;
import com.alanjmrt94.consolefilternext.LogMessage;
import com.alanjmrt94.consolefilternext.StackTraceDetector;

public class Log4jFilter extends AbstractFilter implements CustomFilter {

	private static volatile Log4jFilter installed;

	private final FilterHost host;
	private final FilterConfigView config;
	private volatile Boolean appliedFilterLatestLog;

	public Log4jFilter(FilterHost host) {
		super(Result.NEUTRAL, Result.NEUTRAL);
		this.host = host;
		this.config = host.getConfig();
	}

	@Override
	public void applyFilter(FilterHost host) {
		installed = this;
		reapplyAppenders();
	}

	/**
	 * Reaplica appenders al recargar config, sin esperar el próximo evento Log4j.
	 */
	public static void reapplyInstalled() {
		Log4jFilter current = installed;
		if (current != null) {
			current.reapplyAppenders();
		}
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return config.shouldFilter(message);
	}

	@Override
	public Result filter(LogEvent event) {
		ensureAppendersMatchConfig();
		String formatted = formattedMessage(event);
		if (config.isSkipMessagesWithStackTrace()
				&& (event.getThrown() != null || StackTraceDetector.looksLikeStackTrace(formatted))) {
			return Result.NEUTRAL;
		}

		LogMessage logMessage = new LogMessage(
			event.getTimeMillis() + "",
			event.getThreadName(),
			event.getLevel() != null ? event.getLevel().name() : "",
			event.getLoggerName(),
			formatted
		);
		return shouldFilter(logMessage) ? Result.DENY : Result.NEUTRAL;
	}

	@Override
	public State getState() {
		return State.INITIALIZED;
	}

	private void ensureAppendersMatchConfig() {
		Boolean applied = appliedFilterLatestLog;
		if (applied == null || applied.booleanValue() != config.isFilterLatestLog()) {
			reapplyAppenders();
		}
	}

	private synchronized void reapplyAppenders() {
		boolean filterLatestLog = config.isFilterLatestLog();
		Logger root = (Logger) LogManager.getRootLogger();
		Log4jAppenderFilters.apply(root, this, filterLatestLog);
		appliedFilterLatestLog = Boolean.valueOf(filterLatestLog);
	}

	static String formattedMessage(LogEvent event) {
		if (event == null || event.getMessage() == null) {
			return "";
		}
		String formatted = event.getMessage().getFormattedMessage();
		return formatted != null ? formatted : "";
	}
}
