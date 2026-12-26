# Scripts del repo

## Qué necesita el CI de GitHub

**Build** (`push` / PR) ignora docs y listados de tienda (`paths-ignore` en `build.yml`): `*.md` / `*.txt`, imágenes, `assets/*.json` + `assets/gallery/**`, LICENSE, `.gitattributes`, `.editorconfig`, `.gitignore`, `/run.sh`, y también scripts/workflows de publish (`discord-notify.sh`, `publish-release.sh`, `release.sh`, `ci-build-publish-jars.sh`, `.release.local.example`, `release.yml`, `publish-distribution.yml`). Un archivo nuevo bajo `assets/` que no matchee esos globs **sí** dispara Build. **Release / Publish / Discord** solo con tag o `workflow_dispatch` (no con commits de docs).

Si el commit solo toca `platforms/{mc}/` o `versions/{mc}.properties`, `detect-changes` corre lint y únicamente los build/smoke de esas líneas (las matrices 1.19 / 1.20-minors / 1.21-minors se filtran con `versions/ci-matrices.yml`). Scripts de lint no relanzan la matriz. Cambios en `common/`, `common-java8/`, `legacy-common/`, `versions/matrix.yml`, `build.yml`, `ci-retry-gradle.sh`, `server-smoke.sh`, `ci-detect-changes.sh` o Gradle raíz siguen disparando la matriz completa.

| Script | `build.yml` | `release.yml` | `publish-distribution.yml` | ¿Commitear? |
|--------|:-----------:|:-------------:|:--------------------------:|:-----------:|
| `server-smoke.sh` | sí (smoke) | no | no | **sí** |
| `release.sh` | no | no | sí (`publish`) | **sí** |
| `publish-release.sh` | no | no | sí (incluido por `release.sh`) | **sí** |
| `discord-notify.sh` | no | no | sí (vía `publish`) | **sí** |
| `ci-detect-changes.sh` | **sí** (`detect-changes`) | no | no | **sí** |
| `lint.sh` | **sí** (`lint`) | no | no | **sí** |
| `ci-retry-gradle.sh` | sí (lint + todos los Gradle de build/warm/setup) | sí (vía `cf_gradle` / celdas) | sí (vía `cf_gradle` / celdas) | **sí** |
| `ci-build-publish-jars.sh` | no | sí (JARs del tag / `mc` + `loader` opcional) | sí (igual) | **sí** |
| `check-client-drift.sh` | sí (vía `lint.sh ci`) | no | no | **sí** |
| `check-legacy-command-apis.sh` | sí (vía `lint.sh ci`) | no | no | **sí** |
| `check-wrappers.sh` | sí (vía `lint.sh ci`) | no | no | **sí** |
| `matrix.sh` | no | no | no | **nunca** (local; gitignored) |
| `clean.sh` | no | no | no | **nunca** (local; gitignored) |
| `verify-audit-fixes.sh` | no | no | no | **nunca** (debug local; gitignored) |
| `.release.local.example` | no | no | no | **sí** (plantilla) |
| `.release.local` | no | no | no | **nunca** (secretos; ya está en `.gitignore`) |

Smoke (`server-smoke.sh`): acepta EULA en `runs/{mc}/{loader}`, `platforms/runs/{mc}/{loader}` y `run/`. Éxito = `Done (` de esa corrida. Corre Gradle con `--console=plain` y el server Forge con `-Dterminal.jline=false -Dterminal.ansi=false` para que el log capturado no se llene de `>` ni de códigos ANSI. No espera a que `runServer` salga solo; corta ante EULA, crash o `FAILED TO BIND TO PORT`. Borra logs viejos para no reutilizar un `Done` anterior. Avisos de primer arranque (`server.properties` ausente, OSHI/`SystemReport` en Forge 26.4.1) no son fallo si después aparece `Done (`.

`release.yml` y `publish-distribution.yml` construyen con `ci-build-publish-jars.sh` (`gradlew` / wrappers bajo `platforms/`) y reintentan fallos transitorios con `ci-retry-gradle.sh`. Los assets esperados son `*-forge.jar`, `*-fabric.jar` y `*-neoforge.jar` según la línea MC. En `workflow_dispatch`, el input `loader` (opcional) limita el build y la subida a esa celda.

El job **`lint`** corre primero (`./scripts/lint.sh ci`) y debe pasar **sin warnings de Java ni errores** (wrappers Gradle, Spotless en todo `platforms/*`, drift de `client/`, APIs de comando legacy 1.7.10–1.12.2, `-Xlint`/`-Werror` en common+Forge 1.20.1). No se usa `--warning-mode fail` porque ForgeGradle/Loom emiten deprecaciones de Gradle ajenas al proyecto. Tampoco son fallo de lint: welcome de ForgeGradle, sugerencia de configuration cache (salvo celdas que ya lo activaron), daemon de un solo uso (`--no-daemon`). El aviso `System::load` con JDK 24+ indica un wrapper viejo; `check-wrappers.sh` lo trata como error. Los `-Werror` del resto de loaders viven en cada job de build.

### `check-wrappers.sh`

Comprueba que cada celda (y el root) tenga `gradlew` + `gradle/wrapper`. Si Gradle ≥ 8.14, exige `gradle-wrapper.jar` con `Enable-Native-Access: ALL-UNNAMED` y que `gradlew` arranque con `-jar`. No pide la misma versión de Gradle entre loaders. Tras copiar un MDK o abrir un port: `./gradlew wrapper` y este check.

### `check-legacy-command-apis.sh`

Comprueba, sin Gradle, que los `ConsoleFilterCommand` de 1.7.10–1.12.2 usen los nombres de esa línea: Legacy Fabric `method_2894` / `getEntity` (1.7.10: `instanceof PlayerEntity`), Forge 1.7.10 sin `getCommandSenderEntity`, Forge 1.9.4–1.12.2 con `TextComponentString`. Lo invoca `lint.sh ci`. Spotless no resuelve APIs de Minecraft.

### `ci-retry-gradle.sh`

Reintenta `./gradlew` en una celda `platforms/{mc}/{loader}` (por defecto 5 intentos, sleep 25s; override con `CI_GRADLE_RETRIES` / `CI_GRADLE_RETRY_SLEEP`). Cubre HTTP 429/502 de Maven y otros fallos transitorios de resolución. En smoke 1.21 también calienta userdev antes del `runServer` (timeout smoke 480s).

## Flujo de release + Discord

```bash
# 1) Push a master y esperá Build verde
# 2) Cortá el tag solo si CI pasó:
./scripts/release.sh cut
./scripts/release.sh cut --dry-run

# Actions (tag push):
#   release.yml              → GitHub Release + JARs
#   publish-distribution.yml → Modrinth + CurseForge + Discord webhook
#   Discord 4.2.x: un aviso por tag {mc}-{semver}
#   Discord 4.3+: un aviso por semver cuando existen todos los GitHub Releases
```

### Republicar sin mover tags (`workflow_dispatch`)

Si un tag ya se publicó con un workflow viejo (paths Forge incorrectos, loader Fabric en vez de `legacy-fabric`, etc.), **no hace falta retaguear**:

1. Merge/push a `master` con el workflow y el código correctos; esperá **Build** verde.
2. Actions → **Release** → Run workflow → input `mc` (p. ej. `1.20.1`) — reconstruye JARs desde la rama actual y actualiza el GitHub Release del tag `{mc}-{semver}` (`allowUpdates` + `replacesArtifacts`). Input opcional `loader` (`forge`\|`fabric`\|`neoforge`): sube solo ese JAR con `--clobber` y **no** borra los otros assets. El release tiene que existir.
3. Actions → **Publish distribution** → Run workflow → mismo `mc` — publica Modrinth/CurseForge desde la rama actual (lee `mod_version` de `versions/{mc}.properties` o `gradle.properties` para 1.20.1). Input opcional `loader` para republicar un solo JAR. Desde 4.3.0, `workflow_dispatch` no reenvía Discord.

Líneas que suelen necesitar republicar tras el arreglo 4.2.0: `1.20.1`, `1.21.1`, `1.16.5`, `1.16.1`, `1.12.2`, `1.8.9`.

Secret **`DISCORD_WEBHOOK_URL`**: GitHub → Settings → Environments → **`publish`** → Environment secrets (no Variable). Local: `scripts/.release.local`.

Un Incoming Webhook = un canal = un mod. El webhook es la “llave”; no uses tu login de Discord en el script.

### Canales Discord (setup manual)

| Canal | Quién escribe | Uso |
|-------|---------------|-----|
| `#bienvenida` | Solo vos/staff | Bienvenida fijada; @everyone solo lectura |
| `#console-filter-next` | Vos + webhook CI | Releases del mod; @everyone solo lectura |
| `#general` | Todos | Chat |

Webhook: Edit channel del mod → Integrations → Webhooks → Copy URL → secret `DISCORD_WEBHOOK_URL`.

## Qué no quitar del repo

- **`release.sh` + `publish-release.sh`**: necesarios para publicar a Modrinth/CurseForge en CI y en local.
- **`discord-notify.sh`**: aviso al canal del mod tras publicar. Hasta 4.2.x, un mensaje por tag. Desde 4.3.0, un mensaje por semver con el listado agrupado de MC y loaders.
- **`ci-detect-changes.sh`**: acota Build a las líneas MC tocadas. Scripts de lint (`lint.sh`, `check-*.sh`) no relanzan la matriz; `common/`, `matrix.yml`, `build.yml`, `ci-retry-gradle.sh`, `server-smoke.sh` o `ci-detect-changes.sh` sí dejan la matriz completa.
- **`server-smoke.sh`**: necesario para el job de smoke en `build.yml`.
- **`lint.sh`**: gate de CI + autofix local.
- **`check-wrappers.sh`**: wrappers modernos por celda (lint CI).
- **`ci-retry-gradle.sh`**: reintentos Gradle ante 502/Maven transitorio en Build, Release y Publish.
- **`ci-build-publish-jars.sh`**: build de publish por `PUBLISH_MC` (y `PUBLISH_LOADER` opcional) en Release / Publish distribution.

Local, gitignored: `run.sh`, `clean.sh`, `matrix.sh`, `verify-audit-fixes.sh`, `versions/minecraft-meta/`.

## Comandos útiles

```bash
./run.sh                       # cliente 1.20.1 Forge (default; local, gitignored)
./run.sh --menu                # client / server / lint
./run.sh lint [check|fix|ci]   # atajo a ./scripts/lint.sh
./run.sh format                # local, gitignored: igual que ./run.sh lint fix
./run.sh clean light           # logs, runs/smoke, bin/out de IDE; hard también borra build/.gradle
./run.sh 1.21.4 fabric         # o: ./run.sh mc1.21-fabric / ./run.sh --server …
./run.sh list
./scripts/lint.sh ci           # igual que CI (wrappers + Spotless + drift client + APIs legacy + -Werror 1.20.1)
./scripts/check-wrappers.sh    # wrappers Gradle por celda
./scripts/lint.sh fix          # quita imports no usados, trim, newlines
./scripts/lint.sh check
./scripts/server-smoke.sh forge   # fabric | neoforge | forge-1.20.4 | forge-1.7.10 | fabric-1.7.10 | forge-1.9.4 | forge-1.21 | forge-26.4 | forge-26.4.1 | …
./scripts/release.sh cut --dry-run
./scripts/release.sh publish --dry-run --skip-build
PUBLISH_MC=1.20.1 ./scripts/release.sh publish --dry-run --skip-build --loader fabric --skip-github
./scripts/discord-notify.sh --dry-run 1.20.1-4.2.0
./scripts/discord-notify.sh --dry-run 4.3.0
CI_CHANGED_FILES='platforms/1.9.4/forge/build.gradle' ./scripts/ci-detect-changes.sh --print
```
