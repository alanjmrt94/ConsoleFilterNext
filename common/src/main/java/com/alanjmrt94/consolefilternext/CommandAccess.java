package com.alanjmrt94.consolefilternext;

/**
 * Reglas de acceso a comandos independientes del loader.
 */
public final class CommandAccess {

	public static final int DEFAULT_PERMISSION_LEVEL = 2;
	public static final int MIN_PERMISSION_LEVEL = 0;
	public static final int MAX_PERMISSION_LEVEL = 4;

	private CommandAccess() {
	}

	public static int sanitizePermissionLevel(int level) {
		if (level < MIN_PERMISSION_LEVEL || level > MAX_PERMISSION_LEVEL) {
			return DEFAULT_PERMISSION_LEVEL;
		}
		return level;
	}

	/**
	 * Export/import: jugador, o consola/RCON sin entidad. Command blocks y
	 * functions con entidad quedan afuera.
	 */
	public static boolean allowsFileCommands(boolean player, boolean entityPresent) {
		if (player) {
			return true;
		}
		return !entityPresent;
	}
}
