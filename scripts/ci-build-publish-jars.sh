#!/usr/bin/env bash
# Compila los JARs de publish para PUBLISH_MC (todos los loaders, o PUBLISH_LOADER).
# Uso:
#   PUBLISH_MC=1.21.4 ./scripts/ci-build-publish-jars.sh
#   PUBLISH_MC=1.21.4 PUBLISH_LOADER=fabric ./scripts/ci-build-publish-jars.sh --stage-dist
#
# --stage-dist copia los JARs a dist/ (GitHub Release). Sin el flag solo deja
# platforms/{mc}/{loader}/build/libs (Modrinth / CurseForge).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT}"

STAGE_DIST=false
if [[ "${1:-}" == "--stage-dist" ]]; then
	STAGE_DIST=true
elif [[ -n "${1:-}" ]]; then
	echo "Uso: $0 [--stage-dist]"
	exit 1
fi

MC="${PUBLISH_MC:-}"
LOADER="$(printf '%s' "${PUBLISH_LOADER:-}" | tr '[:upper:]' '[:lower:]')"
if [[ -z "${MC}" ]]; then
	echo "PUBLISH_MC es obligatorio"
	exit 1
fi
if [[ -n "${LOADER}" ]]; then
	case "${LOADER}" in
		forge|fabric|neoforge) ;;
		*)
			echo "PUBLISH_LOADER inválido: ${LOADER} (forge|fabric|neoforge)"
			exit 1
			;;
	esac
fi

j8="${JAVA_HOME_8_X64:-${JAVA_HOME_8:-}}"
j17="${JAVA_HOME_17_X64:-${JAVA_HOME_17:-}}"
j21="${JAVA_HOME_21_X64:-${JAVA_HOME_21:-${JAVA_HOME:-}}}"
j25="${JAVA_HOME_25_X64:-${JAVA_HOME_25:-}}"

want_loader() {
	local want="$1"
	[[ -z "${LOADER}" || "${LOADER}" == "${want}" ]]
}

cf_gradle() {
	local dir="$1" home="$2"
	shift 2
	if [[ -z "${home}" ]]; then
		echo "Missing JAVA_HOME for ${dir}"
		exit 1
	fi
	JAVA_HOME="${home}" PATH="${home}/bin:${PATH}" ./scripts/ci-retry-gradle.sh "${dir}" "$@"
}

if [[ "${STAGE_DIST}" == "true" ]]; then
	mkdir -p dist
	rm -f dist/*.jar
fi

stage_one() {
	local pattern="$1"
	local matches
	matches=( ${pattern} )
	if [[ ! -e "${matches[0]}" ]]; then
		echo "Missing expected JAR(s): ${pattern}"
		exit 1
	fi
	if [[ "${STAGE_DIST}" == "true" ]]; then
		cp "${matches[@]}" dist/
	fi
}

BUILT=0
build_forge_root() {
	want_loader forge || return 0
	./scripts/ci-retry-gradle.sh . clean :common:build :forge:build --no-daemon
	stage_one 'platforms/1.20.1/forge/build/libs/consolefilternext-*-forge.jar'
	BUILT=$((BUILT + 1))
}

build_cell() {
	local loader="$1" dir="$2" home="$3"
	shift 3
	want_loader "${loader}" || return 0
	if [[ ! -d "${dir}" ]]; then
		echo "No existe ${dir} para MC ${MC} / ${loader}"
		exit 1
	fi
	if [[ -n "${home}" ]]; then
		cf_gradle "${dir}" "${home}" "$@"
	else
		./scripts/ci-retry-gradle.sh "${dir}" "$@"
	fi
	stage_one "${dir}/build/libs/consolefilternext-*-${loader}.jar"
	BUILT=$((BUILT + 1))
}

case "${MC}" in
	1.20.1)
		build_forge_root
		build_cell fabric platforms/1.20.1/fabric "" clean build --no-daemon
		build_cell neoforge platforms/1.20.1/neoforge "" clean build --no-daemon
		;;
	26.1)
		build_cell fabric platforms/26.1/fabric "" clean build --no-daemon
		build_cell neoforge platforms/26.1/neoforge "" clean build --no-daemon
		build_cell forge platforms/26.1/forge "" clean build --no-daemon
		;;
	26.2)
		build_cell fabric platforms/26.2/fabric "" clean build --no-daemon
		build_cell neoforge platforms/26.2/neoforge "" clean build --no-daemon
		build_cell forge platforms/26.2/forge "" clean build --no-daemon
		;;
	26.3)
		build_cell fabric platforms/26.3/fabric "" clean build --no-daemon
		build_cell neoforge platforms/26.3/neoforge "" clean build --no-daemon
		build_cell forge platforms/26.3/forge "" clean build --no-daemon
		;;
	26.4.1)
		build_cell fabric platforms/26.4.1/fabric "" clean build --no-daemon
		build_cell forge platforms/26.4.1/forge "" clean build --no-daemon
		;;
	26.4)
		build_cell fabric platforms/26.4/fabric "" clean build --no-daemon
		build_cell forge platforms/26.4/forge "" clean build --no-daemon
		;;
	1.20.2)
		build_cell forge platforms/1.20.2/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.20.2/fabric "${j21}" clean build --no-daemon
		;;
	1.20.3)
		build_cell forge platforms/1.20.3/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.20.3/fabric "${j21}" clean build --no-daemon
		;;
	1.20.4)
		build_cell forge platforms/1.20.4/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.20.4/fabric "${j21}" clean build --no-daemon
		build_cell neoforge platforms/1.20.4/neoforge "${j21}" clean build --no-daemon
		;;
	1.20.5)
		build_cell fabric platforms/1.20.5/fabric "" clean build --no-daemon
		;;
	1.20.6)
		build_cell forge platforms/1.20.6/forge "" clean build --no-daemon
		build_cell fabric platforms/1.20.6/fabric "" clean build --no-daemon
		build_cell neoforge platforms/1.20.6/neoforge "" clean build --no-daemon
		;;
	1.21.1)
		# Igual que el workflow previo: Gradle con el JAVA_HOME por defecto del runner.
		build_cell forge platforms/1.21.1/forge "" clean build --no-daemon
		build_cell fabric platforms/1.21.1/fabric "" clean build --no-daemon
		build_cell neoforge platforms/1.21.1/neoforge "" clean build --no-daemon
		;;
	1.16.5)
		build_cell forge platforms/1.16.5/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.16.5/fabric "${j21}" clean build --no-daemon
		;;
	1.16.1)
		build_cell forge platforms/1.16.1/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.16.1/fabric "${j21}" clean build --no-daemon
		;;
	1.12.2)
		build_cell forge platforms/1.12.2/forge "${j25}" clean build --no-daemon
		build_cell fabric platforms/1.12.2/fabric "${j21}" clean build --no-daemon
		;;
	1.8.9)
		build_cell forge platforms/1.8.9/forge "${j8}" setupCiWorkspace clean build --no-daemon
		build_cell fabric platforms/1.8.9/fabric "${j21}" clean build --no-daemon
		;;
	1.9.4)
		build_cell forge platforms/1.9.4/forge "${j8}" setupCiWorkspace clean build --no-daemon
		build_cell fabric platforms/1.9.4/fabric "${j21}" clean build --no-daemon
		;;
	1.10.2)
		build_cell forge platforms/1.10.2/forge "${j8}" setupCiWorkspace clean build --no-daemon
		build_cell fabric platforms/1.10.2/fabric "${j21}" clean build --no-daemon
		;;
	1.11.2)
		build_cell forge platforms/1.11.2/forge "${j8}" setupCiWorkspace clean build --no-daemon
		build_cell fabric platforms/1.11.2/fabric "${j21}" clean build --no-daemon
		;;
	1.14.4)
		build_cell forge platforms/1.14.4/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.14.4/fabric "${j21}" clean build --no-daemon
		;;
	1.15.2)
		build_cell forge platforms/1.15.2/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.15.2/fabric "${j21}" clean build --no-daemon
		;;
	1.16.4)
		build_cell forge platforms/1.16.4/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.16.4/fabric "${j21}" clean build --no-daemon
		;;
	1.17.1)
		build_cell forge platforms/1.17.1/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.17.1/fabric "${j21}" clean build --no-daemon
		;;
	1.18.2)
		build_cell forge platforms/1.18.2/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.18.2/fabric "${j21}" clean build --no-daemon
		;;
	1.19.3)
		build_cell forge platforms/1.19.3/forge "${j21}" clean build --no-daemon
		build_cell fabric platforms/1.19.3/fabric "${j21}" clean build --no-daemon
		;;
	1.20)
		build_cell forge platforms/1.20/forge "${j17}" clean build --no-daemon
		build_cell fabric platforms/1.20/fabric "${j21}" clean build --no-daemon
		;;
	1.21)
		build_cell forge platforms/1.21/forge "${j21}" clean build --no-daemon
		build_cell fabric platforms/1.21/fabric "${j21}" clean build --no-daemon
		build_cell neoforge platforms/1.21/neoforge "${j21}" clean build --no-daemon
		;;
	1.7.10)
		build_cell forge platforms/1.7.10/forge "${j8}" setupDecompWorkspace clean build --no-daemon
		build_cell fabric platforms/1.7.10/fabric "${j21}" clean build --no-daemon
		;;
	*)
		for loader in forge fabric neoforge; do
			if [[ -d "platforms/${MC}/${loader}" ]]; then
				home="${j21}"
				if [[ "${MC}" == 1.19.* && "${loader}" == forge ]]; then
					home="${j17}"
				fi
				build_cell "${loader}" "platforms/${MC}/${loader}" "${home}" clean build --no-daemon
			fi
		done
		;;
esac

if [[ "${BUILT}" -eq 0 ]]; then
	if [[ -n "${LOADER}" ]]; then
		echo "MC ${MC} no tiene loader '${LOADER}' para publish"
	else
		echo "Unsupported MC line in tag: ${MC}"
	fi
	exit 1
fi

if [[ "${STAGE_DIST}" == "true" ]]; then
	rm -f dist/*-sources.jar dist/*-javadoc.jar
	ls -la dist/
	COUNT="$(ls -1 dist/*.jar 2>/dev/null | wc -l)"
	echo "Staged ${COUNT} JAR(s); expected ${BUILT}"
	test "${COUNT}" -eq "${BUILT}"
else
	echo "Built ${BUILT} loader JAR(s) for MC ${MC}${LOADER:+ / ${LOADER}}"
fi
