#!/usr/bin/env bash
# Smoke test de servidor dedicado — Forge / Fabric / NeoForge.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

LOADER="${1:-forge}"
SMOKE_TIMEOUT_SECONDS="${SMOKE_TIMEOUT_SECONDS:-300}"

usage() {
	echo "Uso: $0 [forge|fabric|neoforge|forge-1.21|…|{forge|fabric|neoforge}-{mc} si existe platforms/{mc}/{loader}]"
	exit 1
}

is_isolated_cell() {
	case "$1" in
		forge-*|fabric-*|neoforge-*)
			local loader="${1%%-*}"
			local mc="${1#*-}"
			[[ -d "${ROOT}/platforms/${mc}/${loader}" ]]
			;;
		*)
			return 1
			;;
	esac
}

if is_isolated_cell "${LOADER}"; then
	:
else
	case "${LOADER}" in
		forge|fabric|neoforge|forge-1.21|fabric-1.21|neoforge-1.21) ;;
		-h|--help) usage ;;
		*) echo "Loader desconocido o celda no implementada: ${LOADER}"; usage ;;
	esac
fi

# Alias cortos → (RUN_DIR, PROJECT_DIR). forge 1.20.1 usa el Gradle raíz.
RUN_DIR="runs/1.20.1/forge"
PROJECT_DIR=""
LOG_HINTS=('Done (')
REQUIRE_ALL_HINTS=1

if is_isolated_cell "${LOADER}"; then
	_loader="${LOADER%%-*}"
	_mc="${LOADER#*-}"
	RUN_DIR="runs/${_mc}/${_loader}"
	PROJECT_DIR="platforms/${_mc}/${_loader}"
	# Éxito real = servidor listo. Cargar el mod o FabricLoader no alcanza.
	LOG_HINTS=('Done (')
	REQUIRE_ALL_HINTS=1
else
case "${LOADER}" in
	fabric)
		RUN_DIR="runs/1.20.1/fabric"
		PROJECT_DIR="platforms/1.20.1/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	neoforge)
		RUN_DIR="runs/1.20.1/neoforge"
		PROJECT_DIR="platforms/1.20.1/neoforge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-1.21)
		RUN_DIR="runs/1.21.1/forge"
		PROJECT_DIR="platforms/1.21.1/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-1.21)
		RUN_DIR="runs/1.21.1/fabric"
		PROJECT_DIR="platforms/1.21.1/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	neoforge-1.21)
		RUN_DIR="runs/1.21.1/neoforge"
		PROJECT_DIR="platforms/1.21.1/neoforge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-1.16.5)
		RUN_DIR="runs/1.16.5/forge"
		PROJECT_DIR="platforms/1.16.5/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-1.16.5)
		RUN_DIR="runs/1.16.5/fabric"
		PROJECT_DIR="platforms/1.16.5/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-1.16.1)
		RUN_DIR="runs/1.16.1/forge"
		PROJECT_DIR="platforms/1.16.1/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-1.16.1)
		RUN_DIR="runs/1.16.1/fabric"
		PROJECT_DIR="platforms/1.16.1/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-1.12.2)
		RUN_DIR="runs/1.12.2/forge"
		PROJECT_DIR="platforms/1.12.2/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-1.12.2)
		RUN_DIR="runs/1.12.2/fabric"
		PROJECT_DIR="platforms/1.12.2/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-1.8.9)
		RUN_DIR="runs/1.8.9/forge"
		PROJECT_DIR="platforms/1.8.9/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-1.8.9)
		RUN_DIR="runs/1.8.9/fabric"
		PROJECT_DIR="platforms/1.8.9/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-26.1)
		RUN_DIR="runs/26.1/fabric"
		PROJECT_DIR="platforms/26.1/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	neoforge-26.1)
		RUN_DIR="runs/26.1/neoforge"
		PROJECT_DIR="platforms/26.1/neoforge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-26.1)
		RUN_DIR="runs/26.1/forge"
		PROJECT_DIR="platforms/26.1/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-26.2)
		RUN_DIR="runs/26.2/fabric"
		PROJECT_DIR="platforms/26.2/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	neoforge-26.2)
		RUN_DIR="runs/26.2/neoforge"
		PROJECT_DIR="platforms/26.2/neoforge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-26.2)
		RUN_DIR="runs/26.2/forge"
		PROJECT_DIR="platforms/26.2/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-26.3)
		RUN_DIR="runs/26.3/fabric"
		PROJECT_DIR="platforms/26.3/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	neoforge-26.3)
		RUN_DIR="runs/26.3/neoforge"
		PROJECT_DIR="platforms/26.3/neoforge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	fabric-26.4.1)
		RUN_DIR="runs/26.4.1/fabric"
		PROJECT_DIR="platforms/26.4.1/fabric"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge-26.4.1)
		RUN_DIR="runs/26.4.1/forge"
		PROJECT_DIR="platforms/26.4.1/forge"
		LOG_HINTS=('Done (')
		REQUIRE_ALL_HINTS=1
		;;
	forge)
		PROJECT_DIR=""
		;;
esac
fi

accept_eula() {
	local dir="$1"
	mkdir -p "${dir}"
	cat > "${dir}/eula.txt" <<'EOF'
# Auto-generated for CI smoke test
eula=true
EOF
}

clear_stale_logs() {
	local dir="$1"
	rm -f "${dir}/logs/latest.log" "${dir}/logs/debug.log"
}

# Game dirs posibles: runs/ del repo, platforms/runs (../../runs) y run/ del módulo.
SMOKE_RUN_DIRS=("${ROOT}/${RUN_DIR}")
if [[ -n "${PROJECT_DIR}" ]]; then
	SMOKE_RUN_DIRS+=("${ROOT}/platforms/${RUN_DIR}" "${ROOT}/${PROJECT_DIR}/run")
fi
for smoke_dir in "${SMOKE_RUN_DIRS[@]}"; do
	accept_eula "${smoke_dir}"
	clear_stale_logs "${smoke_dir}"
done

LOG_FILE="$(mktemp)"
# Marca para que clean.sh light borre solo logs de smoke de este repo.
printf 'consolefilternext-server-smoke %s\n' "${LOADER}" > "${LOG_FILE}"
echo "Loader: ${LOADER}"
echo "Server log: ${LOG_FILE}"
echo "Smoke timeout: ${SMOKE_TIMEOUT_SECONDS}s"

smoke_matches() {
	local hint="$1"
	local extra
	if grep -qiF "${hint}" "${LOG_FILE}"; then
		return 0
	fi
	local smoke_dir
	for smoke_dir in "${SMOKE_RUN_DIRS[@]}"; do
		for extra in \
			"${smoke_dir}/logs/latest.log" \
			"${smoke_dir}/logs/debug.log"; do
			if [[ -f "${extra}" ]] && grep -qiF "${hint}" "${extra}"; then
				return 0
			fi
		done
	done
	return 1
}

smoke_hard_fail() {
	local smoke_dir extra
	local pattern='You need to agree to the EULA|Failed to load eula|BUILD FAILED|Failed to load datapacks|FAILED TO BIND TO PORT|Failed to start the minecraft server'
	if grep -qiE "${pattern}" "${LOG_FILE}"; then
		return 0
	fi
	for smoke_dir in "${SMOKE_RUN_DIRS[@]}"; do
		for extra in \
			"${smoke_dir}/logs/latest.log" \
			"${smoke_dir}/logs/debug.log"; do
			if [[ -f "${extra}" ]] && grep -qiE "${pattern}" "${extra}"; then
				return 0
			fi
		done
	done
	return 1
}

smoke_passed() {
	local hint
	if [[ "${REQUIRE_ALL_HINTS}" -eq 1 ]]; then
		for hint in "${LOG_HINTS[@]}"; do
			if ! smoke_matches "${hint}"; then
				return 1
			fi
		done
		return 0
	fi
	for hint in "${LOG_HINTS[@]}"; do
		if smoke_matches "${hint}"; then
			return 0
		fi
	done
	return 1
}

kill_tree() {
	local pid="$1"
	local sig="${2:-TERM}"
	local child
	for child in $(pgrep -P "${pid}" || true); do
		kill_tree "${child}" "${sig}"
	done
	kill "-${sig}" "${pid}" 2>/dev/null || true
}

stop_smoke_server() {
	local pid="$1"
	# setsid: el server puede quedar fuera del árbol si Gradle ya salió.
	kill -INT "-${pid}" 2>/dev/null || true
	kill_tree "${pid}" INT
	sleep 2
	kill -TERM "-${pid}" 2>/dev/null || true
	kill_tree "${pid}" TERM
	sleep 1
	kill -KILL "-${pid}" 2>/dev/null || true
	kill_tree "${pid}" KILL
}

set +e
# Forge/JLine redibuja el prompt `>` y colorea el log; en un archivo eso inunda la captura.
# terminal.jline=false cae al reader plano (sin prompt). No cierra stdin: EOF puede cortar el server.
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+${JAVA_TOOL_OPTIONS} }-Dterminal.jline=false -Dterminal.ansi=false"
if [[ "${LOADER}" == "forge" ]]; then
	setsid timeout --signal=INT "${SMOKE_TIMEOUT_SECONDS}" ./gradlew :forge:runServer --no-daemon --console=plain >>"${LOG_FILE}" 2>&1 &
else
	setsid timeout --signal=INT "${SMOKE_TIMEOUT_SECONDS}" bash -c "cd '${ROOT}/${PROJECT_DIR}' && ./gradlew runServer --no-daemon --console=plain" >>"${LOG_FILE}" 2>&1 &
fi
SMOKE_PID=$!
TIMED_OUT=0

# runServer no sale solo al llegar a Done: cortar apenas el log ya lo muestre.
DEADLINE=$((SECONDS + SMOKE_TIMEOUT_SECONDS))
while kill -0 "${SMOKE_PID}" 2>/dev/null; do
	if smoke_passed; then
		echo "Dedicated server smoke test passed (${LOADER})."
		stop_smoke_server "${SMOKE_PID}"
		wait "${SMOKE_PID}" 2>/dev/null || true
		set -e
		exit 0
	fi
	if smoke_hard_fail; then
		echo "Dedicated server smoke test failed (${LOADER}): fallo duro en el log."
		stop_smoke_server "${SMOKE_PID}"
		wait "${SMOKE_PID}" 2>/dev/null || true
		tail -n 80 "${LOG_FILE}" || true
		exit 1
	fi
	if (( SECONDS >= DEADLINE )); then
		TIMED_OUT=1
		break
	fi
	sleep 1
done

if kill -0 "${SMOKE_PID}" 2>/dev/null; then
	stop_smoke_server "${SMOKE_PID}"
fi

wait "${SMOKE_PID}"
EXIT_CODE=$?
# timeout(1) sale 124; si lo matamos nosotros, wait puede devolver 128+señal.
if [[ "${TIMED_OUT}" -eq 1 && "${EXIT_CODE}" -ne 124 ]]; then
	EXIT_CODE=124
fi
set -e

if smoke_passed; then
	echo "Dedicated server smoke test passed (${LOADER})."
	exit 0
fi

if smoke_hard_fail; then
	echo "Dedicated server smoke test failed (${LOADER}): fallo duro en el log."
	tail -n 80 "${LOG_FILE}" || true
	exit 1
fi

echo "Dedicated server smoke test failed (${LOADER}, exit ${EXIT_CODE})."
if [[ "${TIMED_OUT}" -eq 1 || "${EXIT_CODE}" -eq 124 ]]; then
	echo "Hint: runServer exceeded ${SMOKE_TIMEOUT_SECONDS}s (CI cold start). Increase SMOKE_TIMEOUT_SECONDS or enable Gradle cache."
fi
tail -n 80 "${LOG_FILE}" || true
exit 1
