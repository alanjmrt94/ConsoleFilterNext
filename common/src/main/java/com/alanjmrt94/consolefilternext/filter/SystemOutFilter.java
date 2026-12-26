package com.alanjmrt94.consolefilternext.filter;

import com.alanjmrt94.consolefilternext.FilterHost;
import com.alanjmrt94.consolefilternext.LogMessage;

public class SystemOutFilter extends FilteringPrintStream implements CustomFilter {

	private final FilterHost host;

	public SystemOutFilter(FilterHost host) {
		super(System.out, host);
		this.host = host;
	}

	@Override
	public void applyFilter(FilterHost host) {
		System.setOut(this);
	}

	@Override
	public boolean shouldFilter(LogMessage message) {
		return host.getConfig().shouldFilter(message);
	}
}
