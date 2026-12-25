#!/usr/bin/env bash
# Verifica wrappers Gradle por celda: presencia, JAR moderno y arranque con -jar.
# No exige la misma versión de Gradle entre loaders (Loom / FG / MDG tienen mínimos distintos).
# Celdas legacy (Gradle < 8.14) solo deben tener wrapper completo.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT}"

fail=0

gradle_version_of() {
	local props="$1"
	sed -n 's/.*gradle-\([0-9][0-9.]*\)-.*/\1/p' "${props}" | head -1
}

# 0 si $1 >= $2 (versiones tipo 8.14.3).
version_ge() {
	local IFS=.
	local -a a=($1) b=($2)
	local i max="${#a[@]}"
	[[ "${#b[@]}" -gt "$max" ]] && max="${#b[@]}"
	for ((i = 0; i < max; i++)); do
		local x="${a[i]:-0}" y="${b[i]:-0}"
		if ((10#$x > 10#$y)); then
			return 0
		fi
		if ((10#$x < 10#$y)); then
			return 1
		fi
	done
	return 0
}

jar_has_native_access() {
	local jar="$1"
	unzip -p "${jar}" META-INF/MANIFEST.MF 2>/dev/null | grep -q 'Enable-Native-Access: ALL-UNNAMED'
}

check_cell() {
	local dir="$1"
	local label="$2"
	local props="${dir}/gradle/wrapper/gradle-wrapper.properties"
	local jar="${dir}/gradle/wrapper/gradle-wrapper.jar"
	local gw="${dir}/gradlew"
	local cell_fail=0

	if [[ ! -f "${props}" || ! -f "${jar}" || ! -f "${gw}" ]]; then
		echo "[error] ${label}: falta gradlew o gradle/wrapper/{jar,properties}" >&2
		fail=1
		return
	fi

	local ver
	ver="$(gradle_version_of "${props}")"
	if [[ -z "${ver}" ]]; then
		echo "[error] ${label}: no se pudo leer la versión de Gradle en ${props}" >&2
		fail=1
		return
	fi

	# Gradle 8.14+ / 9.x: wrapper moderno para JDK 24+ (JEP 472 / System::load).
	if version_ge "${ver}" "8.14"; then
		if ! jar_has_native_access "${jar}"; then
			echo "[error] ${label}: gradle-wrapper.jar sin Enable-Native-Access (Gradle ${ver}). Regenerá con ./gradlew wrapper" >&2
			cell_fail=1
		fi
		if ! grep -q -- '-jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar"' "${gw}"; then
			echo "[error] ${label}: gradlew no arranca el wrapper con -jar (Gradle ${ver}). Regenerá con ./gradlew wrapper" >&2
			cell_fail=1
		fi
	fi

	if [[ "${cell_fail}" -ne 0 ]]; then
		fail=1
		return
	fi
	echo "[ok] ${label} (Gradle ${ver})"
}

check_cell "${ROOT}" "root"

while IFS= read -r props; do
	dir="$(dirname "$(dirname "$(dirname "${props}")")")"
	label="${dir#"${ROOT}/"}"
	check_cell "${dir}" "${label}"
done < <(find "${ROOT}/platforms" -path '*/gradle/wrapper/gradle-wrapper.properties' | sort)

if [[ "${fail}" -ne 0 ]]; then
	echo "[error] Hay wrappers Gradle desactualizados o incompletos" >&2
	exit 1
fi

echo "[ok] Wrappers Gradle OK"
