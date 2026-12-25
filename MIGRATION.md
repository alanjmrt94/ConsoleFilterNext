# Migrating from ConsoleFilter (Matthew Czyr)

Console Filter Next originated from [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) and adds profiles, an in-game editor, mod-id filters, and more. Config file name and several keys differ.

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
| — | `ignoreCase` | **New** — global case-insensitive matching |
| — | `whitelistMode` | **New** — show only matching messages |
| — | `filterLatestLog` | **New** — filter file appenders / latest.log |
| — | `skipMessagesWithStackTrace` | **New** — never hide lines with exceptions |
| — | `activeProfile` | **New** — `default`, `debug`, or `production` |
| — | `[profiles.debug]` / `[profiles.production]` | **New** — per-profile filter lists |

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
filterLatestLog = true
skipMessagesWithStackTrace = false
basicFilters = ["Loaded all recipes"]
regexFilters = []
levelFilters = []
threadFilters = []
sourceFilters = ["net.minecraftforge"]
loggerFilters = ["net.minecraftforge"]
modIdFilters = []
```

## Commands (not in original)

Console Filter Next adds `/consolefilter` (OP 2): `reload`, `list`, `status`, `export`, `import`, `profile`.

## In-game config

- **Forge / NeoForge (1.20.1, 1.20.4, 1.20.6, 1.21.x con UI, 26.x):** Options → Mods → Console Filter Next → Config
- **Fabric moderno (1.20.1–1.20.6, 1.21.x, 1.16.x, 26.x):** Mod Menu → Console Filter Next → Config (opcional)
- **1.19.2 / 1.19.3 / 1.19.4 / 1.18.2 / 1.17.1 / 1.16.x / 1.15.2 / 1.14.4 / 1.12.2 / 1.11.2 / 1.10.2 / 1.9.4 / 1.8.9 / 1.7.10 (Forge y Fabric):** sin editor in-game; TOML + `/consolefilter`

Sourcesets de UI: `platforms/{mc}/client/` (p. ej. `platforms/1.20/client`, `platforms/1.20.1/client`, `platforms/1.21/client`, `platforms/26.1/client`, `platforms/26.2/client`, `platforms/26.3/client`, `platforms/26.4/client`, `platforms/26.4.1/client`). Legacy no usa `client/`.

## Reporting issues

[alanjmrt94/ConsoleFilterNext/issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues)

Discord: [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5)

Downloads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext) · [Modrinth](https://modrinth.com/mod/consolefilternext)
