# Console Filter Next

An improved fork of [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) for Minecraft **Forge, Fabric, and NeoForge**. Filter console output by **text**, **regex**, **log level**, **thread**, **logger/source**, **mod id**, and `modIdContainsFilters` — not just plain text. Reduce noise on the client or dedicated server while debugging modpacks and development environments.

**Loaders:** Forge · Fabric · NeoForge (separate JAR per loader)  
**Discord:** [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5) · **Issues:** [GitHub](https://github.com/alanjmrt94/ConsoleFilterNext/issues) · **Releases:** [GitHub Releases](https://github.com/alanjmrt94/ConsoleFilterNext/releases)

Install on **either or both sides** (optional on client and server): use it only where you read logs.

## Features

- **Filter types:** basic text, regex, log level, thread, logger/source, **mod id**, `modIdContainsFilters`
- **Profiles:** `default`, `debug`, `production` — switch in-game, via TOML, or `/consolefilter profile` (persisted)
- **Modes:** blacklist (hide matches) or **whitelist** (show only matches); optional `ignoreCase`
- **In-game editor** (Forge/NeoForge Mods → Config; Fabric Mod Menu): paginated lists with search, regex validation, Limits screen, presets, import/export, reset stats
- **Commands** (`commandPermissionLevel`, default OP 2): `reload`, `list`, `status`, `status reset`, `test`, `export`, `import`, `profile`
- **`filterLatestLog`** — apply filters to `latest.log` and other Log4j file appenders (default `true` on client, `false` on dedicated)
- **`skipMessagesWithStackTrace`** — never hide lines with exceptions or stack traces
- **Statistics:** per-filter-type hit counts in `/consolefilter status`; reset with `/consolefilter status reset`
- **Hot reload** from file, commands, or **Save & Apply** in the config UI

## Configuration

### In-game

1. Go to **Options → Mods**
2. Find **Console Filter Next**
3. Click **Config**
4. Edit filters and options; **Save & Apply** writes `consolefilternext-common.toml` and reloads filters

### Config file

Edit `config/consolefilternext-common.toml` in your instance folder.

Upgrading from **4.2.0**: keep the same TOML and replace the JAR. On start, reload, or import, the mod keeps your filters, adds missing keys, and saves `consolefilternext-common.toml.bak`. Missing `hideStackContinuations` and `protectStartupLogs` are written as `false` so 4.2.0 console output stays the same. A fresh install uses the 4.12.22 defaults. See [MIGRATION.md](https://github.com/alanjmrt94/ConsoleFilterNext/blob/master/MIGRATION.md).

Example — filter `INFO` messages from the `Server thread`:

```toml
[general]
activeProfile = "default"
ignoreCase = false
whitelistMode = false
filterLatestLog = true
skipMessagesWithStackTrace = false

basicFilters = []
levelFilters = ["INFO"]
threadFilters = ["Server thread"]
sourceFilters = []
modIdFilters = []
modIdContainsFilters = []
regexFilters = []
```

More examples (whitelist mode, mod id filters, profiles, regex): [README](https://github.com/alanjmrt94/ConsoleFilterNext#readme).

### Configuration options

| Key | Default | Effect | Example |
|-----|---------|--------|---------|
| `enabled` | `true` | Turns filtering on or off. | `true`: `Saving chunks` can be hidden. `false`: that line stays visible even if a filter matches. |
| `ignoreCase` | `false` | Case-insensitive match for basic, thread, source, logger, neverFilters, and regex. `levelFilters` and `modIdContainsFilters` are always case-insensitive. | `false` + `basicFilters = ["missing"]`: `Missing texture` stays. `true`: that line is hidden. |
| `whitelistMode` | `false` | Blacklist hides matches; whitelist shows only matches. | `false` + `["noise"]`: `noise tick` is hidden, `Player joined` stays. `true`: `noise tick` stays and `Player joined` is hidden. |
| `filterLatestLog` | `true` client / `false` dedicated | Also filters `latest.log` and other Log4j file appenders. A value already saved in the TOML is kept. | `true`: a hidden console line is also missing from `latest.log`. `false`: the console is filtered, `latest.log` keeps the original line. |
| `skipMessagesWithStackTrace` | `false` | Never hides a line that has an exception or stack-trace text. | `false` + `["Failed"]`: `Failed to load` with a stack can be hidden. `true`: that line stays. |
| `hideStackContinuations` | `true` | After a hidden parent line, also hides `at …`, `Caused by:`, `... N more`. | `true`: hiding `boom` also hides the following `\tat com.example.Foo.bar`. `false`: the `at` line stays. |
| `filterSystemStreams` | `true` | Filters `System.out` / `System.err` as well as Log4j. | `true` + `["legacy"]`: `legacy print` on stdout is hidden. `false`: that stdout line is always printed. |
| `allowFileCommands` | `true` | Lets `/consolefilter export\|import` use paths outside `config/`. | `true`: `export /tmp/backup.toml` works. `false`: that path is rejected; `export backups/a.toml` stays inside `config/`. |
| `protectErrorLogs` | `false` | Never hides `ERROR` or `FATAL`. | `false` + `levelFilters = ["ERROR"]`: ERROR lines are hidden. `true`: those ERROR lines stay. |
| `protectStartupLogs` | `true` | Never hides startup lines such as `Done (` or `Starting minecraft server`. | `true`: `Done (3.2s)!` stays even if a filter matches. `false`: that line can be hidden. |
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

## Tips

**Filter all DEBUG messages**

```toml
levelFilters = ["DEBUG"]
```

**Filter messages from a specific package**

```toml
sourceFilters = ["com.example.mymod"]
```

**Whitelist mode** — show only matching messages

```toml
whitelistMode = true
basicFilters = ["ERROR", "WARN"]
```

If **any** filter matches, the message is **filtered out** (unless whitelist mode is enabled).

## Compatibility

Not every loader exists on every Minecraft version. Pick the file that matches your game + loader. Published tags are `{mc}-4.2.0`, including the Q1 ports. This page lists the current option set, including keys added after 4.2.0.

- **1.7.10 / 1.8.9 / 1.9.4 / 1.10.2 / 1.11.2 / 1.12.2** — Forge · Legacy Fabric (Java 8; no in-game editor). On Modrinth the Fabric JARs are tagged **Legacy Fabric**.
- **1.14.4 / 1.15.2 / 1.16.1 / 1.16.4 / 1.16.5** — Forge · Fabric (Java 8)
- **1.17.1** — Forge · Fabric (Java 16; no in-game editor)
- **1.18.2 / 1.19.2 / 1.19.3 / 1.19.4** — Forge · Fabric (Java 17; no in-game editor)
- **1.20 / 1.20.1 / 1.20.4 / 1.20.6** — Forge · Fabric · NeoForge (NeoForge desde 1.20.1)
- **1.20.2 / 1.20.3** — Forge · Fabric
- **1.20.5** — Fabric
- **1.21 / 1.21.1 / 1.21.3–1.21.5 / 1.21.8 / 1.21.10 / 1.21.11** — Forge · Fabric · NeoForge
- **1.21.2** — Fabric
- **1.21.6 / 1.21.7 / 1.21.9** — Forge · Fabric
- **26.1 / 26.2 / 26.3** — Forge · Fabric · NeoForge (Java 25)
- **26.4 / 26.4.1** — Forge · Fabric (Java 25; NeoForge cuando haya release estable)

| | |
|---|---|
| **Java** | 8 (1.16 / 1.15.2 / 1.14.4 / 1.12.2 / 1.11.2 / 1.10.2 / 1.9.4 / 1.8.9 / 1.7.10) · 16 (1.17.1) · 17 (1.18.2 / 1.19 / 1.20–1.20.4) · 21 (1.20.5+ / 1.21.x) · 25 (26.x) |
| **Side** | Client and dedicated server (optional on each) |

Migrating from the original ConsoleFilter or from Console Filter Next 4.2.0? See [MIGRATION.md](https://github.com/alanjmrt94/ConsoleFilterNext/blob/master/MIGRATION.md).

## Support

| | |
|---|---|
| **Discord** | [discord.com/invite/rycbB7FnP5](https://discord.com/invite/rycbB7FnP5) |
| **Issues** | [GitHub Issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues) |
| **Source** | [alanjmrt94/ConsoleFilterNext](https://github.com/alanjmrt94/ConsoleFilterNext) |
| **Releases** | [GitHub Releases](https://github.com/alanjmrt94/ConsoleFilterNext/releases) |

## Credits

| | |
|---|---|
| **Console Filter Next** | [**alanjmrt94**](https://github.com/alanjmrt94) |
| **Originally based on** | [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) by **Matthew Czyr** |
| **ConsoleFilter contributors** | **NgLoader**, **MarkKoz**, **ChaosTheDude** |
| **License** | [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) |

Crafted with ❤️ for modders who want a cleaner console.

## Hosting

Want a dedicated server? [FreaksMC](https://freaksmc.com/?ref=CONSOLEFILTER) hosts Minecraft in the US. At checkout you can use code `CONSOLEFILTER` so the order is credited. The code does not change the price.

[![Get your own server on FreaksMC](https://cdn.modrinth.com/data/cached_images/5b53bc5341ff77c96929a4c412d1e3e24d1ec469.png)](https://freaksmc.com/?ref=CONSOLEFILTER)

Partner link: I earn a commission if you buy through it. FreaksMC currently sells only in the US and Canada.
