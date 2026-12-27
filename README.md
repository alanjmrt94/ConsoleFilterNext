# Console Filter Next

<small>by [alanjmrt94](https://github.com/alanjmrt94) · <a href="README-es.md"><img src="https://flagcdn.com/w20/ar.png" width="20" alt="Leer versión en Español" /> Leer en Español</a></small>

[![CurseForge](https://img.shields.io/badge/CurseForge-consolefilternext-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
[![Modrinth](https://img.shields.io/modrinth/dt/consolefilternext?logo=modrinth&label=Modrinth&color=00af5c)](https://modrinth.com/mod/consolefilternext)

An improved console log filter for Minecraft **Forge / Fabric / NeoForge** — by text, regex, log level, thread, source, mod id, and `modIdContainsFilters`. Reduce console noise on the client or dedicated server while debugging modpacks and development environments.

## Compatibility and downloads

Client and dedicated server. Install the JAR for your Minecraft + loader; do not mix loaders. On CurseForge and Modrinth, filter by game version.

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
- [Modrinth](https://modrinth.com/mod/consolefilternext)
- [GitHub Releases](https://github.com/alanjmrt94/ConsoleFilterNext/releases)
- [Discord](https://discord.com/invite/rycbB7FnP5)

Published releases use `mod_semver` **4.12.22**. The published tags are `{mc}-4.12.22`, listed below.

Java: 8 (1.7.10–1.16.x) · 16 (1.17.1) · 17 (1.18.2–1.20.4) · 21 (1.20.5–1.21.x) · 25 (26.x).

| Minecraft | Loaders | In-game editor | Published tag |
|-----------|---------|----------------|---------------|
| **1.20.1** | Forge · Fabric · NeoForge | yes | `1.20.1-4.12.22` |
| **1.20.2** | Forge · Fabric | yes | `1.20.2-4.12.22` |
| **1.20.3** | Forge · Fabric | yes | `1.20.3-4.12.22` |
| **1.20.4** | Forge · Fabric · NeoForge | yes | `1.20.4-4.12.22` |
| **1.20.5** | Fabric | yes | `1.20.5-4.12.22` |
| **1.20.6** | Forge · Fabric · NeoForge | yes | `1.20.6-4.12.22` |
| **1.21.1** | Forge · Fabric · NeoForge | yes | `1.21.1-4.12.22` |
| **1.21.2** | Fabric | yes | `1.21.2-4.12.22` |
| **1.21.3** | Forge · Fabric · NeoForge | yes | `1.21.3-4.12.22` |
| **1.21.4** | Forge · Fabric · NeoForge | yes | `1.21.4-4.12.22` |
| **1.21.5** | Forge · Fabric · NeoForge | yes | `1.21.5-4.12.22` |
| **1.21.6** | Forge · Fabric | yes | `1.21.6-4.12.22` |
| **1.21.7** | Forge · Fabric | yes | `1.21.7-4.12.22` |
| **1.21.8** | Forge · Fabric · NeoForge | yes | `1.21.8-4.12.22` |
| **1.21.9** | Forge · Fabric | yes | `1.21.9-4.12.22` |
| **1.21.10** | Forge · Fabric · NeoForge | yes | `1.21.10-4.12.22` |
| **1.21.11** | Forge · Fabric · NeoForge | yes | `1.21.11-4.12.22` |
| **1.21** | Forge · Fabric · NeoForge | yes | `1.21-4.12.22` |
| **1.20** | Forge · Fabric | yes | `1.20-4.12.22` |
| **1.19.2** | Forge · Fabric | no | `1.19.2-4.12.22` |
| **1.19.3** | Forge · Fabric | no | `1.19.3-4.12.22` |
| **1.19.4** | Forge · Fabric | no | `1.19.4-4.12.22` |
| **1.18.2** | Forge · Fabric | no | `1.18.2-4.12.22` |
| **1.17.1** | Forge · Fabric | no | `1.17.1-4.12.22` |
| **1.16.5** | Forge · Fabric | no | `1.16.5-4.12.22` |
| **1.16.4** | Forge · Fabric | no | `1.16.4-4.12.22` |
| **1.16.1** | Forge · Fabric | no | `1.16.1-4.12.22` |
| **1.15.2** | Forge · Fabric | no | `1.15.2-4.12.22` |
| **1.14.4** | Forge · Fabric | no | `1.14.4-4.12.22` |
| **1.12.2** | Forge · Legacy Fabric | no | `1.12.2-4.12.22` |
| **1.11.2** | Forge · Legacy Fabric | no | `1.11.2-4.12.22` |
| **1.10.2** | Forge · Legacy Fabric | no | `1.10.2-4.12.22` |
| **1.9.4** | Forge · Legacy Fabric | no | `1.9.4-4.12.22` |
| **1.8.9** | Forge · Legacy Fabric | no | `1.8.9-4.12.22` |
| **1.7.10** | Forge · Legacy Fabric | no | `1.7.10-4.12.22` |
| **26.1** | Forge · Fabric · NeoForge | yes | `26.1-4.12.22` |
| **26.2** | Forge · Fabric · NeoForge | yes | `26.2-4.12.22` |
| **26.3** | Forge · Fabric · NeoForge | yes | `26.3-4.12.22` |
| **26.4** | Forge · Fabric | yes | `26.4-4.12.22` |
| **26.4.1** | Forge · Fabric | yes | `26.4.1-4.12.22` |

On 1.7.10–1.12.2 the feature set is reduced (filter + TOML + commands). On Modrinth those Fabric JARs are tagged **Legacy Fabric**.

## Changes in the new version

### 4.12.22

**Features**

- Hides stack continuation lines (`at …`, `Caused by:`, `... N more`) after the parent message was filtered. Toggle: `hideStackContinuations`.
- Runtime options: `enabled`, `neverFilters`, `protectErrorLogs`, `protectStartupLogs`, `filterSystemStreams`, `allowFileCommands`, `maxRegexLength`, `maxFiltersPerList`, `maxImportBytes`, `regexMatchTimeoutMillis`. A fresh install uses the 4.12.22 defaults (`protectStartupLogs` and `hideStackContinuations` on). A 4.2.0 TOML keeps the previous console output.
- `modIdContainsFilters`: substring match on logger/source. `modIdFilters` still matches by token.
- `/consolefilter status reset` and a **Reset stats** button in the editor.
- Startup/whitelist safeguards: `protectStartupLogs`, reload warnings, and `/consolefilter test <text>`.
- In-game list search on paginated editors.
- **Limits** screen for numeric keys and optional `consoleCharset`.
- `neverFilters` and `modIdContainsFilters` can be set per profile; general lists still merge in.
- Configurable `commandPermissionLevel` (default 2).

**Fixes and improvements**

- The engine no longer mutates lists while Log4j evaluates; `reload` is thread-safe.
- `modIdFilters` requires the id as a token, not a short substring.
- `filterLatestLog` is reapplied on reload.
- `System.out` / `System.err` filter `print`, `printf`, `write`, and `println`.
- JUL chains the root filter and resolves the original thread name.
- A null message or `null` list entries no longer break Log4j or the engine.
- An invented `activeProfile` is rewritten to `default` and the editor shows a notice.
- Editor export/import stays under `config/`; an absolute path needs `allowFileCommands`.
- `skipMessagesWithStackTrace` covers `at` / `Caused by:` lines without an attached throwable.
- The frame heuristic requires a JVM-like ending (`File.java:12`, `Native Method`, `Unknown Source`).
- Reload clears leftover stack-hide state.
- A `print` without a newline is shown immediately; filtering runs when the line closes.
- Console charset comes from the original `PrintStream` or stdout encoding properties.
- If the JUL thread already died, the name cached on the first live lookup is used.
- Import validates the TOML schema, keeps the previous config on failure, and writes a `.bak` before overwrite.
- Regex matches time out (`regexMatchTimeoutMillis`, default 50 ms); a timeout leaves the line visible and warns once.
- Nested-quantifier regexes such as `(a+)+` are rejected in the engine and the editor.
- `/consolefilter export|import` is limited to players and the server console, not command blocks.
- On dedicated servers, a fresh config sets `filterLatestLog` to `false`, so `latest.log` keeps the original trail. The client default stays `true`. A stored TOML value is kept: a dedicated server upgraded from 4.2.0 keeps `true` until it is changed.
- Forge TOML lists (`defineList`) accept only string entries; any other type is dropped.
- A 4.2.0 `consolefilternext-common.toml` is completed on load, reload, or import: filters are kept, missing keys are added, and a `.bak` is written. Missing `hideStackContinuations` and `protectStartupLogs` are stored as `false` so 4.2.0 console output stays the same.
- `/consolefilter status` counts Log4j and JUL hides. `/consolefilter test` does not change stack-hide state.
- TOML reads ignore invalid types; numeric caps are clamped on every loader.
- Legacy command sources compile again: Legacy Fabric keeps Yarn names (`method_2894`, `getEntity`), Forge 1.7.10 does not call `getCommandSenderEntity`, and Forge 1.9.4 uses `TextComponentString`.

### 4.2.0

**4.2.0** added compatibility and ports for: **1.7.10**, **1.8.9**, **1.9.4**, **1.10.2**, **1.11.2**, **1.12.2**, **1.14.4**, **1.15.2**, **1.16.1**, **1.16.4**, **1.16.5**, **1.17.1**, **1.18.2**, **1.19.2**, **1.19.3**, **1.19.4**, **1.20**, **1.20.1**, **1.20.2**, **1.20.3**, **1.20.4**, **1.20.5**, **1.20.6**, **1.21**, **1.21.1–1.21.11**, **26.1**, **26.2**, **26.3**, **26.4**, and **26.4.1**.

It also brought the shared in-game editor on modern lines, the same TOML on every loader, and JARs with classifier `*-forge` / `*-fabric` / `*-neoforge`.

---

## Features

- **Filter types:** basic text, regex, log level, thread, logger/source, **mod id**, `modIdContainsFilters`
- **Profiles:** `default`, `debug`, `production` — switch in-game, via TOML, or `/consolefilter profile` (persisted)
- **Modes:** blacklist (hide matches) or **whitelist** (show only matches); optional `ignoreCase`
- **`filterLatestLog`:** apply filters to `latest.log` and other Log4j file appenders (default `true` on client, `false` on dedicated server)
- **`skipMessagesWithStackTrace`:** never hide lines with exceptions or stack traces
- **Safety toggles:** `enabled`, `hideStackContinuations`, `filterSystemStreams`, `allowFileCommands`, `protectErrorLogs`, `protectStartupLogs`; lists `neverFilters`; caps `maxRegexLength`, `maxFiltersPerList`, `maxImportBytes`, `regexMatchTimeoutMillis`
- **In-game editor** (Forge/NeoForge Mods → Config; Fabric Mod Menu): paginated lists with search, regex validation, Limits screen, presets, import/export, reset stats
- **Commands** (`commandPermissionLevel`, default OP 2): `reload`, `list`, `status`, `status reset`, `test`, `export`, `import`, `profile`
- **Statistics:** per-filter-type hit counts in `/consolefilter status`; reset with `/consolefilter status reset`
- **Hot reload** from file, commands, or **Save & Apply** in the config UI

---

## 🙌 Credits

| | |
|---|---|
| **Console Filter Next** | [**alanjmrt94**](https://github.com/alanjmrt94) |
| **Originally based on** | [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) by **Matthew Czyr** ([MattCzyr](https://github.com/MattCzyr)) |
| **ConsoleFilter contributors** | **NgLoader**, **MarkKoz**, **ChaosTheDude** |
| **License** | [CC BY-NC-SA 4.0](LICENSE.md) |

Issues and pull requests: [github.com/alanjmrt94/ConsoleFilterNext](https://github.com/alanjmrt94/ConsoleFilterNext/issues)  
Discord: [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5)

---

Crafted with ❤️ for modders who want a cleaner console.

## ⚙️ Config

The actual configuration of the mod is done in a separate file generated at runtime.  
To configure the mod, you have two options:

### 🕹️ In-Game

1. Go to **Options → Mods** (Forge / NeoForge) or open **Mod Menu** (Fabric)
2. Find **Console Filter Next**
3. Open **Config**
4. Edit booleans, profiles, filter lists, and Limits; use **Save & Apply** to write `consolefilternext-common.toml` and reload filters

Forge and NeoForge use the built-in Mods config button. Fabric uses [Mod Menu](https://modrinth.com/mod/modmenu) when installed (optional).

### 🛠️ Editing the Configuration File

1. Go to the `config` folder in your Minecraft installation  
2. Open `consolefilternext-common.toml`  
3. Edit the values according to your needs

If you are upgrading from **4.2.0**, keep the same `config/consolefilternext-common.toml` and replace the JAR. On start, reload, or import, the mod keeps your filters, adds missing keys, and saves the previous file as `consolefilternext-common.toml.bak`. `hideStackContinuations` and `protectStartupLogs`, which did not exist in 4.2.0, are written as `false` so the console stays the same. A fresh install uses the 4.12.22 defaults. On dedicated servers a fresh config uses `filterLatestLog=false`; if a 4.2.0 TOML already has `filterLatestLog=true`, that stored value is kept.

For example, to filter all `INFO` messages from the `Server thread`, your `consolefilternext-common.toml` should look like this:

````toml
[general]

ignoreCase = false
whitelistMode = false
filterLatestLog = true
skipMessagesWithStackTrace = false
enabled = true
hideStackContinuations = true
filterSystemStreams = true
allowFileCommands = true
protectErrorLogs = false
protectStartupLogs = true
maxRegexLength = 512
maxFiltersPerList = 512
maxImportBytes = 1048576
regexMatchTimeoutMillis = 50
commandPermissionLevel = 2
consoleCharset = ""
neverFilters = []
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

# Substring match on logger/source (e.g. "in" matches minecraft). Prefer modIdFilters.
modIdContainsFilters = []

# Filters messages using regular expressions (advanced)
regexFilters = []
````

> Migrating from [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) (original) or from Console Filter Next **4.2.0**? See [MIGRATION.md](MIGRATION.md).

### Configuration options

| Key | Default | Effect | Example |
|-----|---------|--------|---------|
| `enabled` | `true` | Turns filtering on or off. | `true`: `Saving chunks` can be hidden. `false`: that line stays visible even if a filter matches. |
| `ignoreCase` | `false` | Case-insensitive match for basic, thread, source, logger, neverFilters, and regex. `levelFilters` and `modIdContainsFilters` are always case-insensitive. | `false` + `basicFilters = ["missing"]`: `Missing texture` stays. `true`: that line is hidden. |
| `whitelistMode` | `false` | Blacklist hides matches; whitelist shows only matches. | `false` + `["noise"]`: `noise tick` is hidden, `Player joined` stays. `true`: `noise tick` stays and `Player joined` is hidden. |
| `filterLatestLog` | `true` client / `false` dedicated | Also filters `latest.log` and other Log4j file appenders. A value already saved in the TOML is kept. | `true`: a hidden console line is also missing from `latest.log`. `false`: the console is filtered, `latest.log` keeps the original line. |
| `skipMessagesWithStackTrace` | `false` | Never hides a line that has an exception or stack-trace text. | `false` + `["Failed"]`: `Failed to load` with a stack can be hidden. `true`: that line stays. |
| `hideStackContinuations` | `true` | After a hidden parent line, also hides `at …`, `Caused by:`, `... N more`. A 4.2.0 TOML missing this key receives `false`. | `true`: hiding `boom` also hides the following `\tat com.example.Foo.bar(Foo.java:12)`. `false`: the `at` line stays. |
| `filterSystemStreams` | `true` | Filters `System.out` / `System.err` as well as Log4j. | `true` + `["legacy"]`: `legacy print` on stdout is hidden. `false`: that stdout line is always printed. |
| `allowFileCommands` | `true` | Lets `/consolefilter export\|import` use paths outside `config/`. | `true`: `export /tmp/backup.toml` works. `false`: that path is rejected; `export backups/a.toml` stays inside `config/`. |
| `protectErrorLogs` | `false` | Never hides `ERROR` or `FATAL`. | `false` + `levelFilters = ["ERROR"]`: ERROR lines are hidden. `true`: those ERROR lines stay. |
| `protectStartupLogs` | `true` | Never hides startup lines such as `Done (` or `Starting minecraft server`. A 4.2.0 TOML missing this key receives `false`. | `true`: `Done (3.2s)!` stays even if a filter matches. `false`: that line can be hidden. |
| `neverFilters` | `[]` | Matching text is never hidden, even in whitelist mode. Profile lists merge with `[general]`. | `[]` + `basicFilters = ["Saving chunks"]`: `Saving chunks` can be hidden. `neverFilters = ["Saving chunks"]`: that line always stays. |
| `maxRegexLength` | `512` | Ignores regex patterns longer than this. | `512`: a 20-character pattern is loaded. `4`: `noise.+` is ignored and `noise tick` is not matched by regex. |
| `maxFiltersPerList` | `512` | Loads at most this many entries from each list. | `512`: `["one","two","three"]` all apply. `2`: only `one` and `two` apply; `three` is ignored. |
| `maxImportBytes` | `1048576` | Rejects imported files larger than this (bytes). | `1048576`: a 2 KiB TOML imports. `100`: a 2 KiB file is rejected and the current config stays. |
| `regexMatchTimeoutMillis` | `50` | Caps regex match time. A timeout leaves the line visible. | `50`: a slow pattern stops after 50 ms and the line stays. |
| `commandPermissionLevel` | `2` | Permission level required for `/consolefilter`. | `2`: OP 2 can run the command. `4`: only OP 4. |
| `consoleCharset` | `""` | Optional charset override for stdout/stderr. Empty keeps automatic detection. | `""`: uses the PrintStream encoding. `"UTF-8"`: forces UTF-8. |
| `activeProfile` | `"default"` | Chooses `[general]` lists or `[profiles.debug]` / `[profiles.production]`. | `"default"`: uses `general.levelFilters`. `"production"`: uses `profiles.production.levelFilters`. |
| `basicFilters` | `[]` | Hides messages that contain any of these strings. | `[]`: `Could not resolve` stays. `["Could not resolve"]`: that line is hidden. |
| `regexFilters` | `[]` | Hides messages matching Java regex. Invalid patterns are skipped. | `[]`: `[CHAT] hi` stays. `["^\\[CHAT\\]"]`: that line is hidden. |
| `levelFilters` | `[]` | Hides messages of these log levels. | `[]`: DEBUG lines stay. `["DEBUG"]`: DEBUG lines are hidden. |
| `threadFilters` | `[]` | Hides messages whose thread name contains the string. | `[]`: `Server thread` lines stay. `["Server"]`: those lines are hidden. |
| `sourceFilters` | `[]` | Hides messages whose logger/source contains the string. | `[]`: `net.minecraft.server.MinecraftServer` stays. `["net.minecraft.server"]`: that source is hidden. |
| `loggerFilters` | `[]` | Legacy alias of `sourceFilters`; both lists apply. | `[]`: no extra match. `["jei"]`: loggers containing `jei` are hidden, same as `sourceFilters`. |
| `modIdFilters` | `[]` | Hides messages from those Forge/NeoForge mod ids. | `[]`: JEI lines stay. `["jei"]`: JEI log lines are hidden. |
| `modIdContainsFilters` | `[]` | Hides messages whose logger/source contains the fragment. | `[]`: `minecraft` stays even with `"in"`. `["in"]`: `minecraft` is hidden. |

Profile lists (`[profiles.debug]`, `[profiles.production]`) use the same filter keys as `[general]`, including `neverFilters` and `modIdContainsFilters`. Those profile lists merge with the general lists.

## 💡 Tips

Here are some useful examples to help you get started with advanced filtering:

### ✅ Filter all DEBUG messages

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

Applies to `basicFilters`, `threadFilters`, `sourceFilters`, `loggerFilters`, `neverFilters`, and `regexFilters`. `levelFilters` and `modIdContainsFilters` are always case-insensitive.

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

When `true`, `latest.log` and other Log4j file appenders are filtered. When `false`, only console output is filtered. New configs default to `true` on the client and `false` on a dedicated server. An existing TOML value is left as-is.

### ✅ Runtime and safety keys

```toml
enabled = true
hideStackContinuations = true
filterSystemStreams = true
allowFileCommands = true
protectErrorLogs = false
protectStartupLogs = true
maxRegexLength = 512
maxFiltersPerList = 512
maxImportBytes = 1048576
regexMatchTimeoutMillis = 50
commandPermissionLevel = 2
consoleCharset = ""
neverFilters = []
```

`enabled = false` turns filtering off. `neverFilters` always keeps matching messages. `protectErrorLogs` keeps ERROR/FATAL. `protectStartupLogs` keeps `Done (` and similar startup lines. `allowFileCommands = false` confines `/consolefilter export|import` to `config/`. The numeric caps ignore extra list entries, overlong regexes, and oversized imports. Import rejects a file that is not a valid Console Filter Next TOML and writes `.bak` first.

### ✅ Export / import config

```
/consolefilter export backups/consolefilter.toml
/consolefilter import backups/consolefilter.toml
```

### ✅ In-game config

- **Forge / NeoForge:** Options → Mods → Console Filter Next → Config
- **Fabric:** Mod Menu → Console Filter Next → Config (optional dependency)
- Paginated list editor (8 entries per page) with **search** and **regex validation** for `regexFilters`
- **Limits…** edits numeric keys and `consoleCharset`; **Reset stats** clears `/consolefilter status` counters
- **Presets** (Debug, Silent modpack, Minimal), **Import…** / **Export…** from the config screen
- **Save & Apply** writes the TOML file and reloads filters without restarting

> All three loaders edit the same `consolefilternext-common.toml`.

### ✅ Reload and manage filters

On a server with the configured permission level (default OP 2):

```
/consolefilter reload
/consolefilter list
/consolefilter status
/consolefilter status reset
/consolefilter test Saving chunks
/consolefilter profile production
/consolefilter export backups/consolefilter.toml
/consolefilter import backups/consolefilter.toml
```

`reload` re-reads `consolefilternext-common.toml` and completes a 4.2.0 TOML when needed. `status` shows profile, filters, hidden message count, and **hits per filter type** (basic, regex, level, thread, source, logger, modId), including Log4j and JUL hides. `modIdContainsFilters` count as `modId`. `status reset` clears those counters. `test` reports whether a sample line would be hidden, without printing it through the filter and without changing stack-hide state.

---

You can combine multiple filters to fine-tune what gets shown in your console.  
If **any** of the conditions match, the message will be **filtered out**.

## 🛠️ Building from source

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
| **1.16.4 / 1.15.2 / 1.14.4** | Java 8 (Gradle con JDK 17) | `cd platforms/1.16.4/{forge,fabric} && ./gradlew build` (igual `1.15.2` / `1.14.4`) |
| **1.16.1** | Java 8 (el servidor Forge 32 necesita JDK 8; Gradle puede ir en 17) | `JAVA8_HOME=… cd platforms/1.16.1/forge && ./gradlew build` · `cd platforms/1.16.1/fabric && ./gradlew build` |
| **1.12.2** | Java 8 (Forge: Gradle/RFG con JDK 25; Fabric: Gradle 9 + JDK 21, bytecode 8) | `cd platforms/1.12.2/forge && ./gradlew build` · `cd platforms/1.12.2/fabric && ./gradlew build` |
| **1.11.2 / 1.10.2 / 1.9.4** | Java 8 (ForgeGradle 2.2 exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.10.2/forge && ./gradlew setupCiWorkspace build` · `cd platforms/1.10.2/fabric && ./gradlew build` (igual `1.11.2` / `1.9.4`) |
| **1.8.9** | Java 8 (ForgeGradle 2.1 exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.8.9/forge && ./gradlew setupCiWorkspace build` · `cd platforms/1.8.9/fabric && ./gradlew build` |
| **1.7.10** | Java 8 (ForgeGradle 1.2 / GTNH exige JDK 8; Fabric Loom con Gradle 9 + JDK 21) | `cd platforms/1.7.10/forge && ./gradlew setupDecompWorkspace build` · `cd platforms/1.7.10/fabric && ./gradlew build` |
| **26.1 / 26.2** | Java 25 | `cd platforms/26.1/{forge,fabric,neoforge} && ./gradlew build` (igual `platforms/26.2/*`) |
| **26.3** | Java 25 | `cd platforms/26.3/{forge,fabric,neoforge} && ./gradlew build` |
| **26.4** | Java 25 | `cd platforms/26.4/{forge,fabric} && ./gradlew build` |
| **26.4.1** | Java 25 | `cd platforms/26.4.1/{forge,fabric} && ./gradlew build` |

Use JDK 17 or 21 to launch Gradle for 1.20.1. Forge **1.19.x** needs launcher JDK 21. For 26.x prefer JDK 25.

```bash
git clone https://github.com/alanjmrt94/ConsoleFilterNext.git
cd ConsoleFilterNext
./gradlew :forge:build
cd platforms/1.20.1/fabric && ./gradlew build
cd ../neoforge && ./gradlew build
```

JARs: `platforms/{mc}/{loader}/build/libs/*-{forge,fabric,neoforge}.jar` (Forge 1.20.1 also via `./gradlew :forge:build`).

### Local runs (client and server)

| Command | Purpose |
|---------|---------|
| `./gradlew :forge:runClient` | Launch the Minecraft **client** with the mod |
| `./gradlew :forge:runServer` | Launch a local **dedicated server** |

## ⚠️ Known bugs and limitations (v4.12.22)

**Bugs / incomplete behavior**

- A `print` without a newline is shown immediately; if the completed line later matches a filter, the already visible prefix cannot be hidden.

**Limitations**

- Config hot-reload via `/consolefilter reload` or **Save & Apply** re-parses rules; filters must already be registered at startup.
- 1.7.10–1.19.x, 1.17.1 and 1.18.2 have no in-game editor. 1.7.10–1.12.2 use a reduced feature set.
- `modIdFilters` depends on the loader mod list and logger/source names; edge cases may need `sourceFilters`. `modIdContainsFilters` matches by substring, which is broader than the `modIdFilters` token.
- Stack continuations are hidden only when the line looks like a JVM frame (`File.java:12`, `Native Method`, `Unknown Source`).
- On the client, `filterLatestLog=true` by default also hides the trail in `latest.log`. Dedicated servers default to `false`.
- With `allowFileCommands=true` (default) export/import accepts paths outside `config/`. Command blocks cannot run export/import.
- Charset detection does not guess the terminal emulator: it uses the `PrintStream`, stdout encoding properties, or optional `consoleCharset`.
- JUL recovers a thread name only if that thread was seen alive at least once.
- NeoForge is included only where a stable release exists: 1.20.5, 1.21.2, 1.21.6, 1.21.7, 1.21.9, 26.4 and 26.4.1 are missing.
- Forge is absent on 1.20.5 and 1.21.2 (no Forge promo). 1.21.2 is Fabric only.

## License

[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](https://creativecommons.org/licenses/by-nc-sa/4.0/legalcode) (CC BY-NC-SA 4.0). See [LICENSE.md](LICENSE.md) for attribution and terms.

Free to download on CurseForge and Modrinth; redistribution and derivatives must follow CC BY-NC-SA 4.0 (attribution, non-commercial, share-alike).

## Links

- [Repository](https://github.com/alanjmrt94/ConsoleFilterNext)
- [Issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues)
- [ConsoleFilter by Matthew Czyr](https://github.com/MattCzyr/ConsoleFilter)
- [Migration guide](MIGRATION.md)

**Contributors:** [PoligamerYT](https://github.com/PoligamerYT) ([#1](https://github.com/alanjmrt94/ConsoleFilterNext/pull/1) — Minecraft 26.3).

Crafted with ❤️ for modders who want a cleaner console.

## Hosting

Want a dedicated server? [FreaksMC](https://freaksmc.com/?ref=CONSOLEFILTER) hosts Minecraft in the US. At checkout you can use code `CONSOLEFILTER` so the order is credited. The code does not change the price.

[![Get your own server on FreaksMC](https://freaksmc.com/partner-kit/freaksmc-banner.png)](https://freaksmc.com/?ref=CONSOLEFILTER)

Partner link: I earn a commission if you buy through it. FreaksMC currently sells only in the US and Canada.
