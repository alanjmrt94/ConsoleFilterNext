# Migrating from ConsoleFilter (Matthew Czyr)

Console Filter Next originated from [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) and adds profiles, an in-game editor, mod-id filters, and more. Config file name and several keys differ.

## Upgrading from Console Filter Next 4.2.0

Keep `config/consolefilternext-common.toml` and replace the JAR. On start, `/consolefilter reload`, or import, 4.12.22:

- keeps your existing filters and stored values
- adds missing keys
- writes the previous file as `consolefilternext-common.toml.bak`

`hideStackContinuations` and `protectStartupLogs` did not exist in 4.2.0. If those keys are absent, they are written as `false` so the console stays the same as 4.2.0. A fresh install uses the 4.12.22 defaults (`true`).

`filterLatestLog` already present in a 4.2.0 TOML is kept. A new dedicated-server config defaults that key to `false`.

`modIdFilters` now matches the mod id as a token. For the old substring behavior, use `modIdContainsFilters`.

## Downloads

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
- [Modrinth](https://modrinth.com/mod/consolefilternext)
- [GitHub](https://github.com/alanjmrt94/ConsoleFilterNext)

## File location

| Original ConsoleFilter | Console Filter Next |
|------------------------|---------------------|
| `config/consolefilter-common.toml` (varies by version) | `config/consolefilternext-common.toml` |

## Key mapping

| ConsoleFilter (original) | Console Filter Next | Notes |
|--------------------------|---------------------|-------|
| `basicFilters` | `basicFilters` | Same behavior (contains) |
| `regexFilters` | `regexFilters` | Same; invalid regex skipped at load |
| `loggerFilters` | `loggerFilters` **or** `sourceFilters` | Both supported; merged at runtime |
| — | `sourceFilters` | New name; contains match on logger/source |
| — | `levelFilters` | **New** — filter by INFO, WARN, ERROR, etc. |
| — | `threadFilters` | **New** — contains match on thread name |
| — | `modIdFilters` | **New** — filter by Forge mod id (e.g. `jei`) |
| — | `modIdContainsFilters` | **New** — substring match on logger/source; always case-insensitive; profile lists merge with `[general]` |
| — | `ignoreCase` | **New** — case-insensitive matching for basic, thread, source, logger, neverFilters, and regex |
| — | `whitelistMode` | **New** — show only matching messages |
| — | `filterLatestLog` | **New** — filter file appenders / latest.log (default `true` on client, `false` on dedicated). A stored TOML value is kept. |
| — | `skipMessagesWithStackTrace` | **New** — never hide lines with exceptions |
| — | `enabled` | **New** — turn filtering on or off |
| — | `hideStackContinuations` | **New** — hide `at` / `Caused by:` lines after a filtered parent |
| — | `filterSystemStreams` | **New** — filter `System.out` / `System.err` |
| — | `allowFileCommands` | **New** — confine export/import paths when `false` |
| — | `protectErrorLogs` | **New** — never hide `ERROR` / `FATAL` |
| — | `protectStartupLogs` | **New** — never hide startup lines such as `Done (` (default `true`) |
| — | `neverFilters` | **New** — matching text is never hidden; profile lists merge with `[general]` |
| — | `maxRegexLength` / `maxFiltersPerList` / `maxImportBytes` | **New** — load and import caps |
| — | `regexMatchTimeoutMillis` | **New** — regex match timeout (default 50 ms) |
| — | `commandPermissionLevel` | **New** — `/consolefilter` permission level (default 2) |
| — | `consoleCharset` | **New** — optional stdout/stderr charset override |
| — | `activeProfile` | **New** — `default`, `debug`, or `production` |
| — | `[profiles.debug]` / `[profiles.production]` | **New** — per-profile filter lists, merged with `[general]` |

## Example migration

**Original `consolefilter-common.toml`:**

```toml
[general]
basicFilters = ["Loaded all recipes"]
loggerFilters = ["net.minecraftforge"]
regexFilters = []
```

**Equivalent Console Filter Next:**

```toml
[general]
activeProfile = "default"
ignoreCase = false
whitelistMode = false
filterLatestLog = true  # client default; dedicated default is false
skipMessagesWithStackTrace = false
enabled = true
protectStartupLogs = true
commandPermissionLevel = 2
basicFilters = ["Loaded all recipes"]
regexFilters = []
levelFilters = []
threadFilters = []
sourceFilters = ["net.minecraftforge"]
loggerFilters = ["net.minecraftforge"]
modIdFilters = []
modIdContainsFilters = []
neverFilters = []
```

## Commands (not in original)

Console Filter Next adds `/consolefilter` (`commandPermissionLevel`, default OP 2): `reload`, `list`, `status`, `status reset`, `test`, `export`, `import`, `profile`. Export/import is limited to players and the server console.

## In-game config

- **Forge / NeoForge (1.20, 1.20.1–1.20.6 where a loader exists, 1.21, 1.21.x, 26.x):** Options → Mods → Console Filter Next → Config
- **Fabric (1.20, 1.20.1–1.20.6, 1.21, 1.21.x, 26.x):** Mod Menu → Console Filter Next → Config (optional)
- **1.19.2 / 1.19.3 / 1.19.4 / 1.18.2 / 1.17.1 / 1.16.x / 1.15.2 / 1.14.4 / 1.12.2 / 1.11.2 / 1.10.2 / 1.9.4 / 1.8.9 / 1.7.10 (Forge and Fabric):** no in-game editor; TOML + `/consolefilter`

UI sourcesets: `platforms/{mc}/client/` (for example `platforms/1.20/client`, `platforms/1.20.1/client`, `platforms/1.21/client`, `platforms/26.1/client`, `platforms/26.2/client`, `platforms/26.3/client`, `platforms/26.4/client`, `platforms/26.4.1/client`). Legacy lines do not use `client/`.

## Reporting issues

[alanjmrt94/ConsoleFilterNext/issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues)

Discord: [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5)

Downloads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext) · [Modrinth](https://modrinth.com/mod/consolefilternext)
