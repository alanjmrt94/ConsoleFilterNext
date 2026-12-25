# Console Filter Next

<small>por [alanjmrt94](https://github.com/alanjmrt94) · <a href="README.md"><img src="https://flagcdn.com/w20/us.png" width="20" alt="Read in English" /> Read in English</a></small>

[![CurseForge](https://img.shields.io/badge/CurseForge-consolefilternext-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
[![Modrinth](https://img.shields.io/modrinth/dt/consolefilternext?logo=modrinth&label=Modrinth&color=00af5c)](https://modrinth.com/mod/consolefilternext)

Un filtro de consola mejorado para Minecraft **Forge / Fabric / NeoForge** — por texto, regex, nivel de log, hilo, origen e id de mod. Reduce el ruido en cliente o servidor dedicado al debuggear modpacks y entornos de desarrollo.

**Releases actuales** (mismo `mod_semver` `4.2.0`, tags `{mc}-4.2.0`):

| Minecraft | Loaders | Tag |
|-----------|---------|-----|
| **1.20.1** | Forge · Fabric · NeoForge | `1.20.1-4.2.0` |
| **1.20.2** | Forge · Fabric | `1.20.2-4.2.0` |
| **1.20.3** | Forge · Fabric | `1.20.3-4.2.0` |
| **1.20.4** | Forge · Fabric · NeoForge | `1.20.4-4.2.0` |
| **1.20.5** | Fabric (sin Forge/NeoForge) | `1.20.5-4.2.0` |
| **1.20.6** | Forge · Fabric · NeoForge (Java 21) | `1.20.6-4.2.0` |
| **1.21.1** | Forge · Fabric · NeoForge (Java 21) | `1.21.1-4.2.0` |
| **1.21.2** | Fabric (sin Forge/NeoForge estables) | `1.21.2-4.2.0` |
| **1.21.3** | Forge · Fabric · NeoForge | `1.21.3-4.2.0` |
| **1.21.4** | Forge · Fabric · NeoForge | `1.21.4-4.2.0` |
| **1.21.5** | Forge · Fabric · NeoForge | `1.21.5-4.2.0` |
| **1.21.6** | Forge · Fabric (NeoForge solo beta) | `1.21.6-4.2.0` |
| **1.21.7** | Forge · Fabric (NeoForge solo beta) | `1.21.7-4.2.0` |
| **1.21.8** | Forge · Fabric · NeoForge | `1.21.8-4.2.0` |
| **1.21.9** | Forge · Fabric (NeoForge solo beta) | `1.21.9-4.2.0` |
| **1.21.10** | Forge · Fabric · NeoForge | `1.21.10-4.2.0` |
| **1.21.11** | Forge · Fabric · NeoForge | `1.21.11-4.2.0` |
| **1.21** | Forge · Fabric · NeoForge (Java 21, con editor) | `1.21-4.2.0` |
| **1.20** | Forge · Fabric (Java 17, con editor) | `1.20-4.2.0` |
| **1.19.2** | Forge · Fabric (Java 17, sin editor in-game) | `1.19.2-4.2.0` |
| **1.19.3** | Forge · Fabric (Java 17, sin editor in-game) | `1.19.3-4.2.0` |
| **1.19.4** | Forge · Fabric (Java 17, sin editor in-game) | `1.19.4-4.2.0` |
| **1.18.2** | Forge · Fabric (Java 17, sin editor in-game) | `1.18.2-4.2.0` |
| **1.17.1** | Forge · Fabric (Java 16, sin editor in-game) | `1.17.1-4.2.0` |
| **1.16.5** | Forge · Fabric (Java 8, sin editor in-game) | `1.16.5-4.2.0` |
| **1.16.4** | Forge · Fabric (Java 8, sin editor in-game) | `1.16.4-4.2.0` |
| **1.16.1** | Forge · Fabric (Java 8, sin editor in-game) | `1.16.1-4.2.0` |
| **1.15.2** | Forge · Fabric (Java 8, sin editor in-game) | `1.15.2-4.2.0` |
| **1.14.4** | Forge · Fabric (Java 8, sin editor in-game) | `1.14.4-4.2.0` |
| **1.12.2** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.12.2-4.2.0` |
| **1.11.2** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.11.2-4.2.0` |
| **1.10.2** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.10.2-4.2.0` |
| **1.9.4** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.9.4-4.2.0` |
| **1.8.9** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.8.9-4.2.0` |
| **1.7.10** | Forge · Fabric / Legacy Fabric en Modrinth (Java 8, feature set reducido, sin editor) | `1.7.10-4.2.0` |
| **26.1** | Forge · Fabric · NeoForge (Java 25) | `26.1-4.2.0` |
| **26.2** | Forge · Fabric · NeoForge (Java 25) | `26.2-4.2.0` |
| **26.3** | Forge · Fabric · NeoForge (Java 25) | `26.3-4.2.0` |
| **26.4** | Forge · Fabric (Java 25; NeoForge solo beta) | `26.4-4.2.0` |
| **26.4.1** | Forge · Fabric (Java 25; NeoForge solo beta) | `26.4.1-4.2.0` |

Los tags `{mc}-4.2.0` están en `origin` para las líneas ya publicadas. GitHub Release, Modrinth y CurseForge se disparan con el push del tag. Si un archivo quedó mal o faltó en las tiendas, **no retaguees**: en Actions usá **Run workflow** en `release.yml` / `publish-distribution.yml` con input `mc` (`loader` opcional; publica desde la rama actual; ver [scripts/README.md](scripts/README.md)). El tag `26.3-4.2.0` se mantiene; el JAR Forge 26.3 se suma a ese release (`mc=26.3`, `loader=forge`). `26.4.1-4.2.0`, `1.9.4-4.2.0` y `1.7.10-4.2.0` todavía no están publicados.

**Discord:** [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5)

## Descargas

| Loader | CurseForge | Modrinth |
|--------|------------|----------|
| **Forge 1.20.1** | [1.20.1 · Forge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=1) | [`1.20.1-4.2.0+forge`](https://modrinth.com/mod/consolefilternext/version/1CZFZaWj) |
| **Fabric 1.20.1** | [1.20.1 · Fabric](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=4) | [`1.20.1-4.2.0+fabric`](https://modrinth.com/mod/consolefilternext/version/JEPbwMU8) |
| **NeoForge 1.20.1** | [1.20.1 · NeoForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=6) | [`1.20.1-4.2.0+neoforge`](https://modrinth.com/mod/consolefilternext/version/EE1FzT7i) |
| **Forge / Fabric 1.19.2 / 1.19.4** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric 1.20.2–1.20.3** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric / NeoForge 1.20.4 y 1.20.6** | Filtrar por versión de juego | Filtrar por game version |
| **Fabric 1.20.5** | Filtrar por versión de juego | Filtrar por game version |
| **Fabric 1.21.2** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric / NeoForge 1.21.3–1.21.5, 1.21.8, 1.21.10, 1.21.11** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric 1.21.6 / 1.21.7 / 1.21.9** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric / NeoForge 26.1–26.3** | Filtrar por versión de juego | Filtrar por game version |
| **Forge / Fabric 26.4.1** | Filtrar por versión de juego | Filtrar por game version |

| Hub | Link |
|-----|------|
| **CurseForge** (proyecto) | [consolefilternext](https://www.curseforge.com/minecraft/mc-mods/consolefilternext) |
| **Modrinth** (proyecto) | [consolefilternext](https://modrinth.com/mod/consolefilternext) |
| **GitHub Releases** | tags `{mc}-4.2.0` (`1.19.x`, `1.20.1`–`1.20.6`, `1.21.1`–`1.21.11`, `1.16.x`, `1.12.2`, `1.9.4`, `1.8.9`, `1.7.10`, `26.1`, `26.2`, `26.3`, `26.4.1`) |
| **Source & issues** | [GitHub](https://github.com/alanjmrt94/ConsoleFilterNext) |

> **Desarrolladores:** `./scripts/release.sh` para entorno, builds y publicación (GitHub + CurseForge + Modrinth).

---

## Características

- **Tipos de filtro:** texto, regex, nivel de log, hilo, logger/origen, **mod id**
- **Perfiles:** `default`, `debug`, `production` — se cambian in-game, por TOML o `/consolefilter profile` (persistido)
- **Modos:** blacklist (ocultar coincidencias) o **whitelist** (mostrar solo coincidencias); `ignoreCase` opcional
- **`filterLatestLog`:** aplica los filtros a `latest.log` y otros appenders de archivo de Log4j
- **`skipMessagesWithStackTrace`:** nunca oculta líneas con excepciones o stack traces
- **Editor in-game** (Forge/NeoForge Mods → Config; Fabric Mod Menu): listas paginadas, validación de regex, presets, import/export
- **Comandos** (OP 2): `reload`, `list`, `status`, `export`, `import`, `profile`
- **Estadísticas:** hits por tipo de filtro en `/consolefilter status`
- **Hot reload** desde archivo, comandos o **Save & Apply** en la UI

---

## 🙌 Créditos

| | |
|---|---|
| **Console Filter Next** | **alanjmrt94** |
| **Basado originalmente en** | [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) de **Matthew Czyr** ([MattCzyr](https://github.com/MattCzyr)) |
| **Contribuidores de ConsoleFilter** | **NgLoader**, **MarkKoz**, **ChaosTheDude** |
| **Licencia** | [CC BY-NC-SA 4.0](LICENSE.md) |

Issues y pull requests: [github.com/alanjmrt94/ConsoleFilterNext](https://github.com/alanjmrt94/ConsoleFilterNext/issues)  
Discord: [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5)

---

Hecho con ❤️ para modders que quieren una consola más limpia.

## ⚙️ Config

La configuración del mod está en un archivo generado en runtime.  
Hay dos formas de configurarlo:

### 🕹️ In-Game

1. Andá a **Opciones → Mods** (Forge / NeoForge) o abrí **Mod Menu** (Fabric)
2. Buscá **Console Filter Next**
3. Abrí **Config**
4. Editá booleanos, perfiles y listas; **Save & Apply** escribe `consolefilternext-common.toml` y recarga los filtros

Forge y NeoForge usan el botón Config de Mods. Fabric usa [Mod Menu](https://modrinth.com/mod/modmenu) si está instalado (opcional).

### 🛠️ Editar el archivo de configuración

1. Entrá a la carpeta `config` de tu instalación de Minecraft  
2. Abrí `consolefilternext-common.toml`  
3. Editá los valores según lo que necesites

Por ejemplo, para filtrar todos los mensajes `INFO` del `Server thread`, el `consolefilternext-common.toml` puede verse así:

````toml
[general]

ignoreCase = false
whitelistMode = false
filterLatestLog = true
skipMessagesWithStackTrace = false
activeProfile = "default"

# Filters messages that contain specific text
basicFilters = ["Killed all storms"]

# Filters messages by their log level (e.g., INFO, WARN, ERROR, DEBUG)
levelFilters = ["INFO"]

# Filters messages coming from specific threads
threadFilters = ["Server thread"]

# Filters messages based on their source (logger or class name). Matches when the source **contains** the string (package prefixes work).
sourceFilters = ["net.minecraft.server"]

# Filters messages from Forge mods by mod id (e.g. jei, create)
modIdFilters = []

# Filters messages using regular expressions (advanced)
regexFilters = []
````

> ¿Migrás desde [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) (original)? Ver [MIGRATION.md](MIGRATION.md).

## 💡 Tips

Algunos ejemplos para empezar con filtros avanzados:

### ✅ Filtrar todos los mensajes DEBUG

```toml
levelFilters = ["DEBUG"]
```

`levelFilters` are **case-insensitive** (`debug` matches `DEBUG`).

### ✅ Filter messages from a specific mod or package

```toml
sourceFilters = ["com.example.mymod"]
```

`sourceFilters` match when the logger/source **contains** the configured string, so package prefixes like `net.minecraft.server` match `net.minecraft.server.MinecraftServer`.

### ✅ Filter log messages from a specific thread

```toml
threadFilters = ["Server"]
```

`threadFilters` match when the thread name **contains** the configured string (`Server` matches `Server thread`).

### ✅ Filter messages that contain specific phrases

```toml
basicFilters = ["Could not resolve", "Missing texture"]
```

### ✅ Use regular expressions to match patterns (advanced)

```toml
regexFilters = ["^\\[Render thread\\].*Missing.*$", ".*ERROR.*\\bBlockEntity\\b.*"]
```

> Note: Regex patterns must follow Java regular expression syntax.

### ✅ Whitelist mode (show only matching messages)

```toml
whitelistMode = true
basicFilters = ["ERROR", "WARN"]
```

With `whitelistMode = true`, only messages that match at least one filter are shown; everything else is hidden.

### ✅ Case-insensitive matching

```toml
ignoreCase = true
basicFilters = ["missing texture"]
```

Applies to `basicFilters`, `threadFilters`, `sourceFilters`, `loggerFilters`, and `regexFilters`. `levelFilters` are always case-insensitive.

### ✅ Legacy logger filters

```toml
loggerFilters = ["net.minecraft.server"]
```

Same as `sourceFilters` (contains match on logger/source name). Both lists are applied.

### ✅ Filter by Forge mod id

```toml
modIdFilters = ["jei", "create"]
```

Matches loggers/sources belonging to the given mod id (uses Forge `ModList` when available).

### ✅ Skip messages with stack traces

```toml
skipMessagesWithStackTrace = true
```

When `true`, lines with an attached exception or stack-trace text are never hidden.

### ✅ Filter profiles

```toml
activeProfile = "production"

[profiles.debug]
levelFilters = ["DEBUG"]

[profiles.production]
levelFilters = ["WARN", "ERROR"]
```

Profiles: `default` (uses `[general]`), `debug`, or `production`. Switch at runtime (persisted to TOML):

```
/consolefilter profile debug
/consolefilter profile production
/consolefilter profile default
```

### ✅ Filter latest.log

```toml
filterLatestLog = true
```

When `true`, `latest.log` and other Log4j file appenders are filtered. When `false`, only console output is filtered.

### ✅ Export / import config

```
/consolefilter export backups/consolefilter.toml
/consolefilter import backups/consolefilter.toml
```

### ✅ In-game config

- **Forge / NeoForge:** Options → Mods → Console Filter Next → Config
- **Fabric:** Mod Menu → Console Filter Next → Config (optional dependency)
- Paginated list editor (8 entries per page) with **regex validation** for `regexFilters`
- **Presets** (Debug, Silent modpack, Minimal), **Import…** / **Export…** from the config screen
- **Save & Apply** writes the TOML file and reloads filters without restarting

> All three loaders edit the same `consolefilternext-common.toml`.

### ✅ Reload and manage filters

On a server with OP level 2+:

```
/consolefilter reload
/consolefilter list
/consolefilter status
/consolefilter profile production
/consolefilter export backups/consolefilter.toml
/consolefilter import backups/consolefilter.toml
```

`reload` re-reads `consolefilternext-common.toml`. `status` shows profile, filters, hidden message count, and **hits per filter type** (basic, regex, level, thread, source, logger, modId).

---

You can combine multiple filters to fine-tune what gets shown in your console.  
If **any** of the conditions match, the message will be **filtered out**.

---

## 🧩 Compatibilidad

| | |
|---|---|
| **Minecraft** | 1.19.2 / 1.19.3 / 1.19.4 (Forge/Fabric) · 1.20 / 1.20.1–1.20.4 (Forge/Fabric; NeoForge en 1.20.1 y 1.20.4) · 1.20.5 (Fabric) · 1.20.6 y 1.21.x (Forge/Fabric; NeoForge donde hay release estable) · 1.18.2 (Forge/Fabric, Java 17) · 1.17.1 (Forge/Fabric, Java 16) · 1.16.5 / 1.16.4 / 1.16.1 / 1.15.2 / 1.14.4 (Forge/Fabric, Java 8) · 1.12.2, 1.11.2, 1.10.2, 1.9.4, 1.8.9 y 1.7.10 (Forge + Fabric, Java 8) · 26.1 / 26.2 / 26.3 (Forge/Fabric/NeoForge, Java 25) · 26.4 / 26.4.1 (Forge/Fabric, Java 25) |
| **Mod loaders** | Forge 64+ (26.x) · Forge 47–61 (1.20.x / 1.21.x) · Forge 43–45 (1.19.x) · Forge 40 (1.18.2) · Forge 37 (1.17.1) · Forge 28–36 (1.14–1.16) · Forge 14 (1.12.2) · Forge 13 (1.11.2) · Forge 12 (1.10.2 / 1.9.4) · Forge 11 (1.8.9) · Forge 10 (1.7.10) · Fabric · Legacy Fabric (1.12.2 / 1.11.2 / 1.10.2 / 1.9.4 / 1.8.9 / 1.7.10) · NeoForge |
| **Java (runtime)** | 8 (MC 1.16.x / 1.15.2 / 1.14.4 / 1.12.2 / 1.11.2 / 1.10.2 / 1.9.4 / 1.8.9 / 1.7.10) · 16 (MC 1.17.1) · 17 (MC 1.18.2 / 1.19.x / 1.20–1.20.4) · 21 (MC 1.20.5 / 1.20.6 / 1.21.x) · 25 (MC 26.x) |
| **Side** | **Cliente y servidor dedicado** — instalá en uno o ambos; los filtros aplican en los dos lados |
| **Downloads** | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext) · [Modrinth](https://modrinth.com/mod/consolefilternext) · tags `{mc}-4.2.0` en GitHub |

## 🛠️ Build desde el source

**Requirements:**

| Línea MC | Bytecode / toolchain | Build |
|----------|----------------------|-------|
| **1.20.1** | Java 17 | `./gradlew :forge:build` · `cd platforms/1.20.1/fabric && ./gradlew build` · `cd platforms/1.20.1/neoforge && ./gradlew build` |
| **1.20.2 / 1.20.3** | Java 17 | `cd platforms/1.20.2/{forge,fabric} && ./gradlew build` (igual `1.20.3`) |
| **1.20.4** | Java 17 | `cd platforms/1.20.4/{forge,fabric,neoforge} && ./gradlew build` |
| **1.20.5** | Java 21 | `cd platforms/1.20.5/fabric && ./gradlew build` |
| **1.20.6** | Java 21 | `cd platforms/1.20.6/{forge,fabric,neoforge} && ./gradlew build` |
| **1.21.1–1.21.11** | Java 21 | `cd platforms/1.21.4/{forge,fabric,neoforge} && ./gradlew build` (celdas según matriz; 1.21.2 solo Fabric) |
| **1.21** | Java 21 | `cd platforms/1.21/{forge,fabric,neoforge} && ./gradlew build` |
| **1.20** | Java 17 | `cd platforms/1.20/{forge,fabric} && ./gradlew build` |
| **1.19.2 / 1.19.3 / 1.19.4** | Java 17 (Gradle launcher JDK 21) | `cd platforms/1.19.2/{forge,fabric} && ./gradlew build` (igual `1.19.3` / `1.19.4`) |
| **1.18.2** | Java 17 | `cd platforms/1.18.2/{forge,fabric} && ./gradlew build` |
| **1.17.1** | Java 16 (Gradle launcher JDK 17+) | `cd platforms/1.17.1/{forge,fabric} && ./gradlew build` |
| **1.16.5** | Java 8 (Gradle con JDK 17) | `cd platforms/1.16.5/forge && ./gradlew build` · `cd platforms/1.16.5/fabric && ./gradlew build` |
| **1.16.4 / 1.15.2 / 1.14.4** | Java 8 (Gradle con JDK 17; smoke Forge con JDK 8u312) | `cd platforms/1.16.4/{forge,fabric} && ./gradlew build` (igual `1.15.2` / `1.14.4`) |
| **1.16.1** | Java 8 (el servidor Forge 32 necesita JDK 8; Gradle puede ir en 17) | `JAVA8_HOME=… cd platforms/1.16.1/forge && ./gradlew build` · `cd platforms/1.16.1/fabric && ./gradlew build` |
| **1.12.2** | Java 8 (Forge: Gradle/RFG con JDK 25; Fabric: Gradle 9 + JDK 21, bytecode 8) | `cd platforms/1.12.2/forge && ./gradlew build` · `cd platforms/1.12.2/fabric && ./gradlew build` |
| **1.11.2 / 1.10.2 / 1.9.4** | Java 8 (ForgeGradle 2.2 exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.10.2/forge && ./gradlew setupCiWorkspace build` · `cd platforms/1.10.2/fabric && ./gradlew build` (igual `1.11.2` / `1.9.4`) |
| **1.8.9** | Java 8 (ForgeGradle 2.1 exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.8.9/forge && ./gradlew setupCiWorkspace build` · `cd platforms/1.8.9/fabric && ./gradlew build` |
| **1.7.10** | Java 8 (ForgeGradle 1.2 / GTNH exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.7.10/forge && ./gradlew setupDecompWorkspace build` · `cd platforms/1.7.10/fabric && ./gradlew build` |
| **26.1 / 26.2** | Java 25 | `cd platforms/26.1/{forge,fabric,neoforge} && ./gradlew build` (igual `platforms/26.2/*`) |
| **26.3** | Java 25 | `cd platforms/26.3/{forge,fabric,neoforge} && ./gradlew build` |
| **26.4** | Java 25 | `cd platforms/26.4/{forge,fabric} && ./gradlew build` |
| **26.4.1** | Java 25 | `cd platforms/26.4.1/{forge,fabric} && ./gradlew build` |

Launcher JDK 17/21 OK para 1.20.1; Forge **1.19.x** usa launcher JDK 21. Para 26.x preferí JDK 25 (Gradle 9.5+; Forge 26.x usa 9.9.4). Tras copiar una celda, regenerá el wrapper con `./gradlew wrapper` y corré `./scripts/check-wrappers.sh`. Si Mojang no es alcanzable: `USE_BMCL_MIRROR=1` (+ HTTP local de metadata BMCL si hace falta).

```bash
git clone https://github.com/alanjmrt94/ConsoleFilterNext.git
cd ConsoleFilterNext
./scripts/release.sh verify   # check your setup
./gradlew :forge:build
cd platforms/1.20.1/fabric && ./gradlew build
cd ../neoforge && ./gradlew build
./scripts/server-smoke.sh forge   # también: fabric | neoforge | forge-26.1 | forge-26.4.1 | fabric-26.4.1 | fabric-1.12.2 | fabric-1.8.9 | forge-1.7.10 | forge-1.9.4 | forge-1.20.4 | …
./scripts/lint.sh fix             # autofix imports no usados / whitespace
```
JARs: `platforms/{mc}/{loader}/build/libs/*-{forge,fabric,neoforge}.jar` (Forge 1.20.1 también vía `./gradlew :forge:build`).

### Local development runs (client and server)

The mod is verified for **both** client and dedicated server. Use Gradle from the project root:

| Command | Purpose |
|---------|---------|
| `./gradlew :forge:runClient` | Launch the Minecraft **client** with the mod in `runs/1.20.1/forge/mods/` |
| `./gradlew :forge:runServer` | Launch a local **dedicated server** (auto-accepts EULA via `runs/1.20.1/forge/eula.txt`) |

El directorio `runs/` guarda mundos, configs y logs locales y está **gitignored**. Los helpers locales (`run.sh`, `scripts/clean.sh`, `scripts/matrix.sh`) también están gitignored; CI usa los scripts de [scripts/README.md](scripts/README.md).

**Tip:** use the interactive setup script:

```bash
./scripts/release.sh
```

### Publishing a release (maintainers)

With API tokens in `scripts/.release.local` and `gh auth login`:

```bash
./scripts/release.sh publish --dry-run   # simulate
./scripts/release.sh publish             # build + tag + GitHub + Modrinth + CurseForge
```

Copy and edit the template:

```bash
cp scripts/.release.local.example scripts/.release.local
```

#### Platform IDs

| Platform | Variable | Format | When required |
|----------|----------|--------|---------------|
| **Modrinth** | `MODRINTH_PROJECT_ID` | Base62 (e.g. `tFqJGW2q`) | **Required while the project is in Draft** — the public API cannot resolve the slug until the project is approved |
| **Modrinth** | `MODRINTH_PROJECT_SLUG` | URL slug (e.g. `consolefilternext`) | Used for auto-resolution when `MODRINTH_PROJECT_ID` is empty |
| **CurseForge** | `CURSEFORGE_API_TOKEN` | Profile API key (`cfc_pat_…`) | From [CurseForge profile](https://console.curseforge.com/#/profile) — resolve versions/project |
| **CurseForge** | `CURSEFORGE_AUTHOR_TOKEN` | Author API token | From [curseforge.com/account/api-tokens](https://www.curseforge.com/account/api-tokens) — **required to upload files** |
| **CurseForge** | `CURSEFORGE_PROJECT_ID` | Numeric ID | Optional; leave empty to resolve by `CURSEFORGE_PROJECT_SLUG` |

Find the Modrinth Base62 ID in [Modrinth → Projects](https://modrinth.com/dashboard/projects) (column **ID**). Do **not** put the display name (e.g. `ConsoleFilterNext`) in `MODRINTH_PROJECT_ID` — the API expects Base62 and will reject it.

#### Publish flow

**Recommended (CI-gated tag):**

1. Push to `master` and wait for **Build** to succeed
2. `./scripts/release.sh cut` — creates/pushes `mod_version` tag only if Build is green
3. Tag push runs Actions: GitHub Release + Modrinth/CurseForge + Discord notify

**Local full publish** (build + tag + all platforms):

1. Clean build of **Forge + Fabric + NeoForge** → `*-forge.jar` / `*-fabric.jar` / `*-neoforge.jar`
2. Git annotated tag (`mod_version` from `gradle.properties`) → push to `origin`
3. GitHub Release (`gh`) with **three** JAR assets and `changelog.txt` excerpt
4. Modrinth: **one version per loader** (`version_number` = `TAG+forge` / `TAG+fabric` / `TAG+neoforge`)
5. CurseForge: **one file upload per loader** (gameVersions include Forge / Fabric / NeoForge)
6. Discord: webhook post to the mod’s read-only channel (`DISCORD_WEBHOOK_URL`)

```bash
./scripts/release.sh cut --dry-run
./scripts/release.sh cut
```

#### Partial re-runs

If one step already succeeded, skip the rest:

```bash
./scripts/release.sh publish --skip-build --skip-github              # Modrinth + CurseForge only
./scripts/release.sh publish --skip-build --skip-github --skip-modrinth   # CurseForge only
PUBLISH_MC=1.20.1 ./scripts/release.sh publish --loader fabric --skip-build --skip-github
```

`--loader` / `PUBLISH_LOADER` publica solo esa celda. El GitHub Release de ese tag tiene que existir: se reemplaza ese JAR y se conservan los otros assets.

Para republicar desde CI **sin mover tags**: Actions → **Release** / **Publish distribution** → Run workflow → input `mc` (`loader` opcional; detalle en [scripts/README.md](scripts/README.md)).

#### Modrinth draft projects

While status is **Draft**, the project page may exist at `modrinth.com/project/<slug>` but `GET /v2/project/<slug>` returns **404** without a known ID. Set `MODRINTH_PROJECT_ID` in `.release.local`, then publish. After moderation approves the project, you can clear `MODRINTH_PROJECT_ID` and rely on slug resolution if you prefer.

#### Modrinth project metadata (`assets/`)

Before or during publish, `publish-release.sh` syncs [assets/modrinth.json](assets/modrinth.json) to the Modrinth API (description, license, links, categories, icon, gallery). Edit:

| File | Purpose |
|------|---------|
| `assets/modrinth.json` | Short description, license, URLs, categories, gallery list |
| `assets/modrinth-body.md` | Long description (project body) |
| `assets/icon.png` | Project icon (also used as featured gallery image by default) |

Sync metadata only (no JAR upload):

```bash
./scripts/release.sh publish --modrinth-sync-only
```

Set `"submit_for_review": true` in `modrinth.json` to send the project to Modrinth moderators on the next metadata sync (currently enabled in this repo).

#### Troubleshooting

| Symptom | Cause | Fix |
|---------|--------|-----|
| `Base62 decoding overflowed` | `MODRINTH_PROJECT_ID` set to display name instead of Base62 ID | Use the ID from Modrinth → Projects |
| `404` resolving Modrinth slug | Project is still in **Draft** | Set `MODRINTH_PROJECT_ID` |
| `403` / `API token is malformed` on CurseForge upload | Profile API key (`cfc_pat_`) used for file upload | Upload requires **Author API token** from [curseforge.com/account/api-tokens](https://www.curseforge.com/account/api-tokens) (`CURSEFORGE_AUTHOR_TOKEN`). Keep `cfc_pat_` as `CURSEFORGE_API_TOKEN` for version/project lookup only |
| `403` resolving CurseForge slug | Wrong or invalid **Profile API key** | Copy **Profile API key** from [console.curseforge.com/#/profile](https://console.curseforge.com/#/profile) (`cfc_pat_…`). Update `scripts/.release.local` and the GitHub `publish` environment. Optional: set `CURSEFORGE_PROJECT_ID` (numeric ID from the project page sidebar, e.g. `1257873`) |
| `EOF while parsing a string` (HTTP 400) | JSON metadata embedded in `curl -F` was truncated by the shell | Fixed in `publish-release.sh` (payload written to a temp file) |
| CI skips Modrinth/CurseForge on tag push | Secrets stored only at repository level, or wrong environment name | Use environment **`publish`** with the secrets below; workflow must set `environment: publish` |
| `404` resolving CurseForge game versions | Outdated API path (`/minecraft/game/version`) | Fixed in `publish-release.sh` — uses `/v1/minecraft/version/{mc}` and `/v1/minecraft/modloader/forge-{version}` |
| Modrinth rejects Fabric for 1.8.9 / 1.12.2 | Loader `fabric` no vale antes de 18w43b | En `master`, `publish-release.sh` mapea a `legacy-fabric`; republicá con **Publish distribution** `workflow_dispatch` (`mc=1.8.9` / `1.12.2`) |
| Tag publicado con paths Forge viejos | Workflow del commit del tag apuntaba mal | **Release** + **Publish distribution** con `workflow_dispatch` desde `master` (sin mover el tag) |

See `scripts/.release.local.example` for all variables (`CURSEFORGE_API_TOKEN`, `MODRINTH_TOKEN`, `RELEASE_TYPE`, etc.).

### CI/CD (GitHub Actions)

| Workflow | Trigger | Purpose |
|----------|---------|---------|
| [`.github/workflows/build.yml`](.github/workflows/build.yml) | Push and pull request (omite markdown, imágenes, JSON/galería de tienda, LICENSE, `.gitignore`, `/run.sh`, `.cursor/**`) | Job **lint** (Spotless + `-Werror`) y luego build + smoke **aislados** por loader; reintento Maven 502 vía `ci-retry-gradle.sh`; smoke 1.21 con warm userdev y timeout 480s |
| [`.github/workflows/release.yml`](.github/workflows/release.yml) | Tag push (`{mc}-{semver}`) **o** `workflow_dispatch` (input `mc`, `loader` opcional) | Build celdas enabled de esa línea MC y crea/actualiza GitHub Release (JARs por loader en `platforms/{mc}/`). Un solo `loader` actualiza solo ese JAR |
| [`.github/workflows/publish-distribution.yml`](.github/workflows/publish-distribution.yml) | Tag push (`*`) **o** `workflow_dispatch` (input `mc`, `loader` opcional) | Upload JARs a Modrinth/CurseForge y Discord (environment `publish`); el dispatch usa el workflow de la rama, no el commit del tag |

#### GitHub environment `publish`

Create **Settings → Environments → publish** (or use an existing environment with that name). The `publish-distribution` job sets `environment: publish` so it reads **environment** secrets and variables — not repository-level secrets.

**Environment secrets** (Settings → Environments → **publish** → Environment secrets):

| Secret | Required for | Where to get it |
|--------|--------------|-----------------|
| `MODRINTH_TOKEN` | Modrinth upload | [modrinth.com/settings/account](https://modrinth.com/settings/account) → Personal access tokens (`mrp_…`; needs version upload permission) |
| `MODRINTH_PROJECT_ID` | Modrinth while the project is in **Draft** (Base62 ID, e.g. `tFqJGW2q`) | [modrinth.com/dashboard/projects](https://modrinth.com/dashboard/projects) → column **ID** |
| `CURSEFORGE_API_TOKEN` | Resolve MC/Forge versions and project (Profile API key `cfc_pat_…`) | [console.curseforge.com/#/profile](https://console.curseforge.com/#/profile) |
| `CURSEFORGE_AUTHOR_TOKEN` | **Upload** mod files to CurseForge | [curseforge.com/account/api-tokens](https://www.curseforge.com/account/api-tokens) |
| `CURSEFORGE_PROJECT_ID` | Optional; numeric project ID if slug resolution fails | CurseForge project page sidebar |
| `DISCORD_WEBHOOK_URL` | Release notify to the mod’s Discord channel | Channel → Edit → Integrations → Webhooks → Copy URL (**Secret**, never a public Variable) |

**Environment variables** (same **publish** environment → Environment variables):

| Variable | Default | Purpose |
|----------|---------|---------|
| `MODRINTH_PROJECT_SLUG` | `consolefilternext` | Slug when `MODRINTH_PROJECT_ID` is empty and the project is public |
| `CURSEFORGE_PROJECT_SLUG` | `consolefilternext` | Resolve CurseForge project when `CURSEFORGE_PROJECT_ID` is empty |
| `RELEASE_TYPE` | `release` | Modrinth/CurseForge release channel (`release`, `beta`, `alpha`) |

Local publishes use the same names in `scripts/.release.local` (see `scripts/.release.local.example`).

If neither `MODRINTH_TOKEN` nor `CURSEFORGE_API_TOKEN` is set in the `publish` environment, the workflow skips upload steps with a notice (no failure). If `DISCORD_WEBHOOK_URL` is missing, publish still succeeds and skips the Discord notify with a warning.

## ⚠️ Limitaciones conocidas (v4.2.0)

- El hot-reload con `/consolefilter reload` o **Save & Apply** vuelve a parsear reglas; los filtros tienen que estar registrados al arrancar.
- El editor de listas in-game pagina (8 por página) y todavía no tiene búsqueda.
- La resolución de `modIdFilters` depende de la lista de mods del loader y de los nombres de logger/origen; casos raros pueden necesitar `sourceFilters`.

## Licencia

[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](https://creativecommons.org/licenses/by-nc-sa/4.0/legalcode) (CC BY-NC-SA 4.0). See [LICENSE.md](LICENSE.md) for attribution and terms.

Gratis para descargar en CurseForge y Modrinth; la redistribución y los derivados deben seguir CC BY-NC-SA 4.0 (atribución, no comercial, share-alike).

## Enlaces

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext) — [Forge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=1) · [Fabric](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=4) · [NeoForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext/files?page=1&pageSize=20&version=1.20.1&gameVersionTypeId=6)
- [Modrinth](https://modrinth.com/mod/consolefilternext) — [Forge](https://modrinth.com/mod/consolefilternext/version/1CZFZaWj) · [Fabric](https://modrinth.com/mod/consolefilternext/version/JEPbwMU8) · [NeoForge](https://modrinth.com/mod/consolefilternext/version/EE1FzT7i)
- [GitHub repository](https://github.com/alanjmrt94/ConsoleFilterNext)
- [GitHub Releases](https://github.com/alanjmrt94/ConsoleFilterNext/releases) — tags `{mc}-4.2.0` (p. ej. [`1.20.1-4.2.0`](https://github.com/alanjmrt94/ConsoleFilterNext/releases/tag/1.20.1-4.2.0), [`1.19.2-4.2.0`](https://github.com/alanjmrt94/ConsoleFilterNext/releases/tag/1.19.2-4.2.0), [`1.21.4-4.2.0`](https://github.com/alanjmrt94/ConsoleFilterNext/releases/tag/1.21.4-4.2.0))
- [Report issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues)
- [Discord](https://discord.com/invite/rycbB7FnP5)
- [ConsoleFilter by Matthew Czyr](https://github.com/MattCzyr/ConsoleFilter)
- [Guía de migración](MIGRATION.md)

**Aportes:** [PoligamerYT](https://github.com/PoligamerYT) ([#1](https://github.com/alanjmrt94/ConsoleFilterNext/pull/1) — Minecraft 26.3).
