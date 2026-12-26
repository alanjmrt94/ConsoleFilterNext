#!/usr/bin/env bash
# Detecta si Build puede acotarse a líneas MC concretas o debe correr la matriz completa.
# Escribe flags en GITHUB_OUTPUT (CI) o stdout (--print).
#
# Uso:
#   ./scripts/ci-detect-changes.sh
#   ./scripts/ci-detect-changes.sh --print
#   CI_CHANGED_FILES=$'platforms/1.9.4/forge/build.gradle' ./scripts/ci-detect-changes.sh --print
#
# full=true  → common/, matrix.yml, scripts de build/smoke/detect, Gradle raíz, build.yml, paths desconocidos
# full=false → platforms/{mc}/, versions/{mc}.properties y/o scripts de lint (sin matriz si no hay MC)

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
BUILD_YML="${PROJECT_ROOT}/.github/workflows/build.yml"
MATRICES_YML="${PROJECT_ROOT}/versions/ci-matrices.yml"

PRINT=false
if [[ "${1:-}" == "--print" ]]; then
	PRINT=true
elif [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
	cat <<'EOF'
Uso: ci-detect-changes.sh [--print]

Clasifica el diff (push/PR o CI_CHANGED_FILES) y emite:
  full=true|false
  mcs=1.9.4,1.20.1
  run_<job>=true|false
  matrix_<job>=[...]   (solo jobs con strategy.matrix)

  --print    Escribe el resultado en stdout (no exige GITHUB_OUTPUT)
EOF
	exit 0
fi

if ! command -v python3 &>/dev/null; then
	echo "✖  Falta python3 para detectar cambios de CI" >&2
	exit 1
fi

export PROJECT_ROOT BUILD_YML MATRICES_YML PRINT
python3 - <<'PY'
import json
import os
import re
import subprocess
import sys

root = os.environ["PROJECT_ROOT"]
build_yml = os.environ["BUILD_YML"]
matrices_yml = os.environ["MATRICES_YML"]
print_only = os.environ.get("PRINT") == "true"

PUBLISH_ONLY = {
    "scripts/discord-notify.sh",
    "scripts/publish-release.sh",
    "scripts/release.sh",
    "scripts/ci-build-publish-jars.sh",
    "scripts/.release.local.example",
    ".github/workflows/release.yml",
    ".github/workflows/publish-distribution.yml",
}

# Solo afectan el job lint. Un diff de estos (solo o con platforms/{mc}/)
# no debe relanzar build/smoke de líneas que no se tocaron.
LINT_SCRIPTS = {
    "scripts/lint.sh",
    "scripts/check-wrappers.sh",
    "scripts/check-client-drift.sh",
    "scripts/check-legacy-command-apis.sh",
}

FULL_PREFIXES = (
    "common/",
    "common-java8/",
    "legacy-common/",
    "gradle/",
)
FULL_FILES = {
    "versions/matrix.yml",
    "versions/ci-matrices.yml",
    "build.gradle",
    "settings.gradle",
    "gradle.properties",
    "gradlew",
    "gradlew.bat",
    ".github/workflows/build.yml",
}

MC_DIR = re.compile(r"^platforms/([^/]+)/")
MC_PROPS = re.compile(r"^versions/([^/]+)\.properties$")
JOB_HEADER = re.compile(r"^  ([A-Za-z0-9_-]+):\s*$")
MATRIX_ROW = re.compile(
    r'^\s+-\s+\{\s*mc:\s*"([^"]+)",\s*loader:\s*([^,]+),\s*java:\s*(\d+)\s*\}\s*$'
)
PLATFORM_MC = re.compile(r"platforms/([0-9][^/\s\"']*)/")
SMOKE_ALIAS = re.compile(r"server-smoke\.sh\s+(forge|fabric|neoforge)(?:\s|$)")
ROOT_FORGE = re.compile(r":forge:build|:common:build")


def git_changed_files():
    env_files = os.environ.get("CI_CHANGED_FILES")
    if env_files is not None:
        return [line.strip() for line in env_files.splitlines() if line.strip()]

    event = os.environ.get("GITHUB_EVENT_NAME", "")
    if event == "pull_request":
        base = os.environ.get("GITHUB_BASE_SHA") or os.environ.get("GITHUB_BASE_REF", "")
        head = os.environ.get("GITHUB_SHA", "HEAD")
        if not base:
            return None
        spec = f"{base}...{head}"
    else:
        before = os.environ.get("GITHUB_EVENT_BEFORE", "")
        after = os.environ.get("GITHUB_SHA", "HEAD")
        if not before or set(before) <= {"0"}:
            return None
        spec = f"{before}..{after}"

    try:
        out = subprocess.check_output(
            ["git", "-C", root, "diff", "--name-only", spec],
            stderr=subprocess.STDOUT,
            text=True,
        )
    except subprocess.CalledProcessError:
        return None
    return [line.strip() for line in out.splitlines() if line.strip()]


def classify(files):
    if files is None:
        return True, []
    mcs = set()
    saw_relevant = False
    saw_lint_script = False
    for path in files:
        if path in PUBLISH_ONLY:
            continue
        if path.startswith(".cursor/") or path.endswith((".md", ".txt", ".png", ".jpg", ".jpeg", ".webp", ".gif", ".svg", ".ico")):
            continue
        saw_relevant = True
        if path in FULL_FILES or path.startswith(FULL_PREFIXES):
            return True, []
        if path in LINT_SCRIPTS:
            saw_lint_script = True
            continue
        if path.startswith("scripts/"):
            return True, []
        m = MC_DIR.match(path)
        if m:
            mcs.add(m.group(1))
            continue
        m = MC_PROPS.match(path)
        if m:
            mcs.add(m.group(1))
            continue
        return True, []
    if not saw_relevant:
        # El workflow no debería haber arrancado; si arrancó, matriz completa.
        return True, []
    if mcs:
        return False, sorted(mcs, key=mc_sort_key)
    if saw_lint_script:
        # Solo lint: el job lint siempre corre; build/smoke no.
        return False, []
    return True, []


def mc_sort_key(value):
    parts = []
    for piece in value.split("."):
        parts.append(int(piece) if piece.isdigit() else piece)
    return parts


def parse_matrices(path):
    matrices = {}
    current = None
    with open(path, encoding="utf-8") as fh:
        for raw in fh:
            line = raw.rstrip("\n")
            stripped = line.strip()
            if not stripped or stripped.startswith("#"):
                continue
            if not line.startswith(" ") and stripped.endswith(":"):
                current = stripped[:-1]
                matrices[current] = []
                continue
            row = MATRIX_ROW.match(line)
            if row and current:
                matrices[current].append(
                    {
                        "mc": row.group(1),
                        "loader": row.group(2).strip(),
                        "java": int(row.group(3)),
                    }
                )
    return matrices


def parse_jobs(path, matrices):
    jobs = []
    current = None
    in_jobs = False
    with open(path, encoding="utf-8") as fh:
        for raw in fh:
            line = raw.rstrip("\n")
            if line == "jobs:":
                in_jobs = True
                continue
            if not in_jobs:
                continue
            header = JOB_HEADER.match(line)
            if header:
                if current:
                    jobs.append(current)
                job_id = header.group(1)
                current = {
                    "id": job_id,
                    "lines": [],
                    "matrix": list(matrices.get(job_id, [])),
                }
                continue
            if current is None:
                continue
            current["lines"].append(line)
            row = MATRIX_ROW.match(line)
            if row:
                current["matrix"].append(
                    {
                        "mc": row.group(1),
                        "loader": row.group(2).strip(),
                        "java": int(row.group(3)),
                    }
                )
    if current:
        jobs.append(current)
    return jobs


def job_mcs(job):
    text = "\n".join(job["lines"])
    found = set()
    for row in job["matrix"]:
        found.add(row["mc"])
    for match in PLATFORM_MC.finditer(text):
        found.add(match.group(1))
    if SMOKE_ALIAS.search(text) or ROOT_FORGE.search(text):
        found.add("1.20.1")
    return found


def output_key(job_id):
    return job_id.replace("-", "_")


files = git_changed_files()
full, mcs = classify(files)
jobs = parse_jobs(build_yml, parse_matrices(matrices_yml))

lines = [
    f"full={'true' if full else 'false'}",
    f"mcs={','.join(mcs)}",
]
affected = set(mcs)

for job in jobs:
    jid = job["id"]
    if jid in ("lint", "detect-changes"):
        continue
    key = output_key(jid)
    covered = job_mcs(job)
    if full:
        run = True
        selected = job["matrix"]
    elif not affected:
        # Diff solo de lint: ningún build/smoke.
        run = False
        selected = []
    elif not covered:
        run = True
        selected = job["matrix"]
    else:
        run = bool(covered & affected)
        selected = [row for row in job["matrix"] if row["mc"] in affected]
        if job["matrix"] and not selected:
            run = False
    lines.append(f"run_{key}={'true' if run else 'false'}")
    if job["matrix"]:
        lines.append(f"matrix_{key}={json.dumps(selected, separators=(',', ':'))}")

text = "\n".join(lines) + "\n"
github_out = os.environ.get("GITHUB_OUTPUT")
if print_only or not github_out:
    sys.stdout.write(text)
else:
    with open(github_out, "a", encoding="utf-8") as fh:
        fh.write(text)
    sys.stderr.write(
        f"CI detect: full={'true' if full else 'false'} mcs={','.join(mcs) or '-'} files={0 if files is None else len(files)}\n"
    )
PY
