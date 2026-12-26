#!/usr/bin/env bash
# Notifica un release al canal Discord del mod vía Incoming Webhook.
# No imprime la URL del webhook (secret). Si falta DISCORD_WEBHOOK_URL, avisa y sale 0.
#
# Uso:
#   ./scripts/discord-notify.sh [--dry-run] [TAG]
#
# TAG:
#   {mc}-{semver}  (ej. 1.20.1-4.2.0)  — avisos 4.2.x: un mensaje por tag
#   {semver}       (ej. 4.3.0)         — aviso único de esa versión
#
# Desde 4.3.0 el aviso es uno por semver: espera a que existan los GitHub
# Releases de todas las MC enabled y lista versiones/loaders agrupados.
# workflow_dispatch no reenvía el aviso 4.3+.
#
# Env:
#   DISCORD_WEBHOOK_URL       — obligatorio para enviar
#   MODRINTH_PROJECT_SLUG     — default consolefilternext
#   CURSEFORGE_PROJECT_SLUG   — default consolefilternext
#   GITHUB_REPOSITORY         — owner/repo (CI); si falta, se infiere del remote
#   GITHUB_TOKEN / GH_TOKEN   — opcional, para consultar Releases
#   DISCORD_RELEASE_WAIT_SECONDS — espera máx. al Release del tag actual (CI; default 900)

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
GRADLE_PROPERTIES="${PROJECT_ROOT}/gradle.properties"
MATRIX_FILE="${PROJECT_ROOT}/versions/matrix.yml"
UNIFIED_SINCE="4.3.0"

DRY_RUN=false
TAG=""

while [[ $# -gt 0 ]]; do
	case "$1" in
		--dry-run) DRY_RUN=true ;;
		-h|--help)
			cat <<'EOF'
Uso: discord-notify.sh [--dry-run] [TAG]

Envía un embed al webhook Discord del canal del mod con links a
GitHub Release, Modrinth y CurseForge.

Hasta 4.2.x: un aviso por tag {mc}-{semver}.
Desde 4.3.0: un aviso por semver, cuando existen los GitHub Releases
de todas las líneas MC enabled. Incluye el listado de versiones y loaders.

  DISCORD_WEBHOOK_URL     Secret (GitHub environment publish o .release.local)
  MODRINTH_PROJECT_SLUG   default: consolefilternext
  CURSEFORGE_PROJECT_SLUG default: consolefilternext
EOF
			exit 0
			;;
		-*)
			echo "Opción desconocida: $1" >&2
			exit 1
			;;
		*)
			TAG="$1"
			;;
	esac
	shift
done

if [[ -z "${TAG}" ]]; then
	TAG="$(grep -E '^mod_version=' "${GRADLE_PROPERTIES}" 2>/dev/null | head -1 | cut -d= -f2- | tr -d '\r')"
fi
[[ -n "${TAG}" ]] || {
	echo "✖  No se pudo determinar el tag (pasá TAG o definí mod_version)" >&2
	exit 1
}

MOD_NAME="$(grep -E '^mod_name=' "${GRADLE_PROPERTIES}" 2>/dev/null | head -1 | cut -d= -f2- | tr -d '\r')"
MOD_NAME="${MOD_NAME:-Console Filter Next}"
MR_SLUG="${MODRINTH_PROJECT_SLUG:-consolefilternext}"
CF_SLUG="${CURSEFORGE_PROJECT_SLUG:-consolefilternext}"

REPO_SLUG="${GITHUB_REPOSITORY:-}"
if [[ -z "${REPO_SLUG}" ]]; then
	remote_url="$(git -C "${PROJECT_ROOT}" remote get-url origin 2>/dev/null || true)"
	case "${remote_url}" in
		git@github.com:*)
			REPO_SLUG="$(echo "${remote_url#git@github.com:}" | sed 's/\.git$//')"
			;;
		https://github.com/*)
			REPO_SLUG="$(echo "${remote_url#https://github.com/}" | sed 's/\.git$//')"
			;;
		*)
			REPO_SLUG="alanjmrt94/ConsoleFilterNext"
			;;
	esac
fi

discord_parse_tag() {
	local tag="$1"
	local semver mc
	if [[ "${tag}" =~ ^[0-9]+\.[0-9]+(\.[0-9]+)?$ ]]; then
		printf '|%s\n' "${tag}"
		return 0
	fi
	[[ "${tag}" == *-* ]] || return 1
	semver="${tag##*-}"
	mc="${tag%-"${semver}"}"
	[[ -n "${mc}" && -n "${semver}" ]] || return 1
	printf '%s|%s\n' "${mc}" "${semver}"
}

semver_ge() {
	local left="$1"
	local right="$2"
	[[ "$(printf '%s\n' "${left}" "${right}" | sort -V | head -1)" == "${right}" ]]
}

parsed="$(discord_parse_tag "${TAG}")" || {
	echo "✖  Tag inválido: ${TAG}" >&2
	exit 1
}
TAG_MC="${parsed%%|*}"
SEMVER="${parsed##*|}"

UNIFIED=false
if semver_ge "${SEMVER}" "${UNIFIED_SINCE}"; then
	UNIFIED=true
fi

if [[ "${UNIFIED}" == "true" && "${GITHUB_EVENT_NAME:-}" == "workflow_dispatch" ]]; then
	echo "ℹ  Discord: workflow_dispatch de ${SEMVER} no reenvía el aviso único" >&2
	exit 0
fi

MR_URL="https://modrinth.com/mod/${MR_SLUG}"
CF_URL="https://www.curseforge.com/minecraft/mc-mods/${CF_SLUG}"
if [[ "${UNIFIED}" == "true" ]]; then
	GH_URL="https://github.com/${REPO_SLUG}/releases/"
	DISPLAY_VERSION="${SEMVER}"
else
	GH_URL="https://github.com/${REPO_SLUG}/releases/tag/${TAG}"
	DISPLAY_VERSION="${TAG}"
fi

github_api_get() {
	local url="$1"
	local token="${GITHUB_TOKEN:-${GH_TOKEN:-}}"
	local -a args=(-sS -o /dev/null -w "%{http_code}" -H "Accept: application/vnd.github+json")
	if [[ -n "${token}" ]]; then
		args+=(-H "Authorization: Bearer ${token}")
	fi
	curl "${args[@]}" "${url}" || true
}

github_release_exists() {
	local release_tag="$1"
	local code
	code="$(github_api_get "https://api.github.com/repos/${REPO_SLUG}/releases/tags/${release_tag}")"
	[[ "${code}" == "200" ]]
}

matrix_enabled_mcs() {
	python3 - "${MATRIX_FILE}" <<'PY'
import sys
path = sys.argv[1]
mc = enabled = None
seen = []

def flush():
    global mc, enabled
    if mc and enabled == "true" and mc not in seen:
        seen.append(mc)
    mc = None
    enabled = None

with open(path, encoding="utf-8") as fh:
    for raw in fh:
        stripped = raw.strip()
        if not stripped or stripped.startswith("#"):
            continue
        if stripped.startswith("- id:"):
            flush()
            enabled = "true"
            continue
        if stripped.startswith("minecraft:"):
            mc = stripped.split(":", 1)[1].strip().strip('"').strip("'")
        elif stripped.startswith("enabled:"):
            enabled = stripped.split(":", 1)[1].strip().lower()
flush()

def key(value):
    parts = []
    for piece in value.split("."):
        parts.append(int(piece) if piece.isdigit() else piece)
    return parts

for item in sorted(seen, key=key):
    print(item)
PY
}

compat_grouped_text() {
	python3 - "${MATRIX_FILE}" <<'PY'
import sys
from collections import OrderedDict

path = sys.argv[1]
legacy = {"1.7.10", "1.8.9", "1.9.4", "1.10.2", "1.11.2", "1.12.2"}
order = ["forge", "fabric", "legacy-fabric", "neoforge"]
cells = []
cur = None

def flush():
    global cur
    if cur and cur.get("enabled", "true") == "true" and cur.get("minecraft") and cur.get("loader"):
        cells.append((cur["minecraft"], cur["loader"]))
    cur = None

with open(path, encoding="utf-8") as fh:
    for raw in fh:
        stripped = raw.strip()
        if not stripped or stripped.startswith("#"):
            continue
        if stripped.startswith("- id:"):
            flush()
            cur = {}
            continue
        if cur is None or ":" not in stripped:
            continue
        key, value = stripped.split(":", 1)
        cur[key.strip()] = value.strip().strip('"').strip("'")
flush()

def mc_key(value):
    parts = []
    for piece in value.split("."):
        parts.append(int(piece) if piece.isdigit() else piece)
    return parts

def display_loader(mc, loader):
    if loader == "fabric" and mc in legacy:
        return "legacy-fabric"
    return loader

by_mc = OrderedDict()
for mc, loader in cells:
    by_mc.setdefault(mc, [])
    shown = display_loader(mc, loader)
    if shown not in by_mc[mc]:
        by_mc[mc].append(shown)

groups = OrderedDict()
for mc in sorted(by_mc, key=mc_key):
    loaders = tuple(name for name in order if name in by_mc[mc])
    groups.setdefault(loaders, []).append(mc)

lines = ["Compatible versions:"]
for loaders, mcs in groups.items():
    lines.append(f"{', '.join(mcs)}: {', '.join(loaders)}")
print("\n".join(lines))
PY
}

missing_releases() {
	local mc
	local missing=()
	while IFS= read -r mc; do
		[[ -n "${mc}" ]] || continue
		if ! github_release_exists "${mc}-${SEMVER}"; then
			missing+=("${mc}-${SEMVER}")
		fi
	done < <(matrix_enabled_mcs)
	if [[ ${#missing[@]} -gt 0 ]]; then
		printf '%s\n' "${missing[@]}"
		return 1
	fi
	return 0
}

wait_for_current_release() {
	local release_tag="$1"
	local timeout="${DISCORD_RELEASE_WAIT_SECONDS:-900}"
	local waited=0
	local step=15
	if [[ "${GITHUB_ACTIONS:-}" != "true" ]]; then
		return 0
	fi
	while (( waited <= timeout )); do
		if github_release_exists "${release_tag}"; then
			return 0
		fi
		sleep "${step}"
		waited=$((waited + step))
	done
	return 1
}

if [[ "${UNIFIED}" == "true" ]]; then
	if ! command -v curl &>/dev/null; then
		echo "✖  Falta curl para consultar GitHub Releases" >&2
		exit 1
	fi
	if ! command -v python3 &>/dev/null; then
		echo "✖  Falta python3 para armar el listado de compatibilidad" >&2
		exit 1
	fi

	if [[ -n "${TAG_MC}" ]]; then
		if ! wait_for_current_release "${TAG_MC}-${SEMVER}"; then
			echo "⚠  Discord: GitHub Release ${TAG_MC}-${SEMVER} aún no existe — aviso único diferido" >&2
			exit 0
		fi
	fi

	missing_out=""
	if ! missing_out="$(missing_releases)"; then
		missing_count="$(printf '%s\n' "${missing_out}" | grep -c . || true)"
		echo "ℹ  Discord: ${SEMVER} incompleto (${missing_count} GitHub Release(s) faltante(s)) — sin aviso todavía" >&2
		if [[ "${DRY_RUN}" == "true" ]]; then
			echo "ℹ  [dry-run] Releases faltantes:" >&2
			printf '%s\n' "${missing_out}" >&2
		else
			exit 0
		fi
	fi
fi

if [[ "${DRY_RUN}" != "true" && -z "${DISCORD_WEBHOOK_URL:-}" ]]; then
	echo "⚠  DISCORD_WEBHOOK_URL no definido — omitiendo notificación Discord" >&2
	exit 0
fi

if ! command -v jq &>/dev/null; then
	echo "✖  Falta jq para armar el payload Discord" >&2
	exit 1
fi
if [[ "${DRY_RUN}" != "true" ]] && ! command -v curl &>/dev/null; then
	echo "✖  Falta curl para enviar el webhook Discord" >&2
	exit 1
fi

DESC="New release published."
if [[ "${UNIFIED}" == "true" ]]; then
	COMPAT="$(compat_grouped_text)"
	DESC="$(printf 'New release published.\n\n%s' "${COMPAT}")"
fi

payload="$(jq -n \
	--arg content "**${MOD_NAME}** \`${DISPLAY_VERSION}\` is out." \
	--arg title "${MOD_NAME} ${DISPLAY_VERSION}" \
	--arg desc "${DESC}" \
	--arg gh "${GH_URL}" \
	--arg mr "${MR_URL}" \
	--arg cf "${CF_URL}" \
	'{
		content: $content,
		embeds: [{
			title: $title,
			description: $desc,
			color: 5814783,
			fields: [
				{name: "GitHub", value: $gh, inline: false},
				{name: "Modrinth", value: $mr, inline: true},
				{name: "CurseForge", value: $cf, inline: true}
			]
		}],
		allowed_mentions: {parse: []}
	}')"

if [[ "${DRY_RUN}" == "true" ]]; then
	echo "ℹ  [dry-run] Discord payload (webhook no enviado):" >&2
	echo "${payload}" | jq .
	exit 0
fi

tmp_resp="$(mktemp)"
http_code="$(curl -sS -o "${tmp_resp}" -w "%{http_code}" \
	-X POST "${DISCORD_WEBHOOK_URL}" \
	-H "Content-Type: application/json" \
	--data-binary "${payload}" || true)"
rm -f "${tmp_resp}"

if [[ ! "${http_code}" =~ ^2 ]]; then
	echo "✖  Discord webhook falló (HTTP ${http_code})" >&2
	exit 1
fi

echo "✔  Discord: notificación de release ${DISPLAY_VERSION} enviada" >&2
