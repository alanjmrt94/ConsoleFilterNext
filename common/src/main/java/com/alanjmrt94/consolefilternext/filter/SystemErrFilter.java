package com.alanjmrt94.consolefilternext.filter;

import com.alanjmrt94.consolefilternext.FilterHost;
import com.alanjmrt94.consolefilternext.LogMessage;

public class SystemErrFilter extends FilteringPrintStream implements CustomFilter {

	private final FilterHost host;

	public SystemErrFilter(FilterHost host) {
		super(System.err, host);
		this.host = host;
	}

	@Override
	public void applyFilter(FilterHost host) {
		System.setErr(this);
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return host.getConfig().shouldFilter(message);
	}
}
