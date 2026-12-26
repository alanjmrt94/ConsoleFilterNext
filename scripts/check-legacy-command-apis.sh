#!/usr/bin/env bash
# Falla si los comandos legacy usan nombres MCP/Yarn de otra línea.
# Spotless no resuelve APIs de Minecraft; esto ataja el copy-paste antes del compile de cada celda.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT}"

fail=0

report() {
	echo "[error] $*" >&2
	fail=1
}

require_file() {
	local file="$1"
	if [[ ! -f "${file}" ]]; then
		report "Falta ${file}"
		return 1
	fi
	return 0
}

forbid() {
	local file="$1"
	local pattern="$2"
	local why="$3"
	if grep -nE "${pattern}" "${file}" >/dev/null; then
		report "${file}: ${why}"
		grep -nE "${pattern}" "${file}" >&2 || true
	fi
}

require_pat() {
	local file="$1"
	local pattern="$2"
	local why="$3"
	if ! grep -nE "${pattern}" "${file}" >/dev/null; then
		report "${file}: ${why}"
	fi
}

# Legacy Fabric 1.7.10–1.12.2: Yarn intermediario (method_2894), no MCP.
for mc in 1.7.10 1.8.9 1.9.4 1.10.2 1.11.2 1.12.2; do
	file="platforms/${mc}/fabric/src/main/java/com/alanjmrt94/consolefilternext/ConsoleFilterCommand.java"
	require_file "${file}" || continue
	forbid "${file}" 'getListOfStringsMatchingLastWord' \
		"Legacy Fabric usa method_2894, no getListOfStringsMatchingLastWord"
	forbid "${file}" 'getCommandSourceEntity' \
		"Legacy Fabric no tiene getCommandSourceEntity"
	require_pat "${file}" 'method_2894\(' \
		"Legacy Fabric debe tab-completar con method_2894"
done

# 1.7.10 no tiene getter de entidad en CommandSource / ICommandSender.
file="platforms/1.7.10/fabric/src/main/java/com/alanjmrt94/consolefilternext/ConsoleFilterCommand.java"
if require_file "${file}"; then
	forbid "${file}" 'getEntity\(' \
		"CommandSource de 1.7.10 no tiene getEntity"
	require_pat "${file}" 'instanceof PlayerEntity' \
		"1.7.10 Fabric detecta jugador con instanceof PlayerEntity"
fi

for mc in 1.8.9 1.9.4 1.10.2 1.11.2 1.12.2; do
	file="platforms/${mc}/fabric/src/main/java/com/alanjmrt94/consolefilternext/ConsoleFilterCommand.java"
	require_file "${file}" || continue
	require_pat "${file}" 'getEntity\(' \
		"Legacy Fabric ${mc} debe leer la entidad con CommandSource.getEntity"
done

file="platforms/1.7.10/forge/src/main/java/com/alanjmrt94/consolefilternext/ConsoleFilterCommand.java"
if require_file "${file}"; then
	forbid "${file}" 'getCommandSenderEntity' \
		"ICommandSender de 1.7.10 no tiene getCommandSenderEntity"
	require_pat "${file}" 'instanceof EntityPlayer' \
		"1.7.10 Forge detecta jugador con instanceof EntityPlayer"
fi

# 1.8.9 conserva ChatComponentText. Desde 1.9 el texto es TextComponentString.
for mc in 1.9.4 1.10.2 1.11.2 1.12.2; do
	file="platforms/${mc}/forge/src/main/java/com/alanjmrt94/consolefilternext/ConsoleFilterCommand.java"
	require_file "${file}" || continue
	forbid "${file}" 'ChatComponentText' \
		"Forge ${mc} usa TextComponentString, no ChatComponentText"
	require_pat "${file}" 'TextComponentString' \
		"Forge ${mc} debe construir mensajes con TextComponentString"
done

if [[ "${fail}" -ne 0 ]]; then
	echo "[error] APIs de comando legacy desalineadas" >&2
	exit 1
fi

echo "[ok] APIs de comando legacy alineadas (1.7.10–1.12.2)"
