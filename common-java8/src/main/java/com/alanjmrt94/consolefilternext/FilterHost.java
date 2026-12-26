package com.alanjmrt94.consolefilternext;

/**
 * Punto de entrada del mod hacia el motor de filtrado (adaptadores por loader).
 */
public interface FilterHost {

	boolean shouldFilterMessage(String message);

	FilterConfigView getConfig();

	FilterStats getStats();

	/** Evalúa un {@link LogMessage} y suma stats si se oculta. */
	default boolean recordAndShouldFilter(LogMessage message) {
		FilterEvaluation evaluation = getConfig().evaluate(message);
		if (evaluation.filtered()) {
			if (evaluation.matchType() != null) {
				getStats().recordFiltered(evaluation.matchType());
			} else {
				getStats().recordFiltered();
			}
		}
		return evaluation.filtered();
	}
}
