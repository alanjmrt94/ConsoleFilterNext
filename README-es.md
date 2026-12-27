# Console Filter Next

<small>por [alanjmrt94](https://github.com/alanjmrt94) · <a href="README.md"><img src="https://flagcdn.com/w20/us.png" width="20" alt="Read in English" /> Read in English</a></small>

[![CurseForge](https://img.shields.io/badge/CurseForge-consolefilternext-F16436?logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
[![Modrinth](https://img.shields.io/modrinth/dt/consolefilternext?logo=modrinth&label=Modrinth&color=00af5c)](https://modrinth.com/mod/consolefilternext)

Un filtro de consola mejorado para Minecraft **Forge / Fabric / NeoForge** — por texto, regex, nivel de log, hilo, origen, id de mod y `modIdContainsFilters`. Reduce el ruido en cliente o servidor dedicado al debuggear modpacks y entornos de desarrollo.

## Compatibilidad y descargas

Cliente y servidor dedicado. Instalá el JAR de tu Minecraft + loader; no mezcles loaders. En CurseForge y Modrinth filtrá por versión de juego.

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/consolefilternext)
- [Modrinth](https://modrinth.com/mod/consolefilternext)
- [GitHub Releases](https://github.com/alanjmrt94/ConsoleFilterNext/releases)
- [Discord](https://discord.com/invite/rycbB7FnP5)

Las releases publicadas usan `mod_semver` **4.12.22**. Las tags publicadas son `{mc}-4.12.22`, listadas en la tabla.

Java: 8 (1.7.10–1.16.x) · 16 (1.17.1) · 17 (1.18.2–1.20.4) · 21 (1.20.5–1.21.x) · 25 (26.x).

| Minecraft | Loaders | Editor in-game | Tag publicado |
|-----------|---------|----------------|---------------|
| **1.20.1** | Forge · Fabric · NeoForge | sí | `1.20.1-4.12.22` |
| **1.20.2** | Forge · Fabric | sí | `1.20.2-4.12.22` |
| **1.20.3** | Forge · Fabric | sí | `1.20.3-4.12.22` |
| **1.20.4** | Forge · Fabric · NeoForge | sí | `1.20.4-4.12.22` |
| **1.20.5** | Fabric | sí | `1.20.5-4.12.22` |
| **1.20.6** | Forge · Fabric · NeoForge | sí | `1.20.6-4.12.22` |
| **1.21.1** | Forge · Fabric · NeoForge | sí | `1.21.1-4.12.22` |
| **1.21.2** | Fabric | sí | `1.21.2-4.12.22` |
| **1.21.3** | Forge · Fabric · NeoForge | sí | `1.21.3-4.12.22` |
| **1.21.4** | Forge · Fabric · NeoForge | sí | `1.21.4-4.12.22` |
| **1.21.5** | Forge · Fabric · NeoForge | sí | `1.21.5-4.12.22` |
| **1.21.6** | Forge · Fabric | sí | `1.21.6-4.12.22` |
| **1.21.7** | Forge · Fabric | sí | `1.21.7-4.12.22` |
| **1.21.8** | Forge · Fabric · NeoForge | sí | `1.21.8-4.12.22` |
| **1.21.9** | Forge · Fabric | sí | `1.21.9-4.12.22` |
| **1.21.10** | Forge · Fabric · NeoForge | sí | `1.21.10-4.12.22` |
| **1.21.11** | Forge · Fabric · NeoForge | sí | `1.21.11-4.12.22` |
| **1.21** | Forge · Fabric · NeoForge | sí | `1.21-4.12.22` |
| **1.20** | Forge · Fabric | sí | `1.20-4.12.22` |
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
| **26.1** | Forge · Fabric · NeoForge | sí | `26.1-4.12.22` |
| **26.2** | Forge · Fabric · NeoForge | sí | `26.2-4.12.22` |
| **26.3** | Forge · Fabric · NeoForge | sí | `26.3-4.12.22` |
| **26.4** | Forge · Fabric | sí | `26.4-4.12.22` |
| **26.4.1** | Forge · Fabric | sí | `26.4.1-4.12.22` |

En 1.7.10–1.12.2 el feature set es reducido (filtro + TOML + comandos). En Modrinth esos Fabric se publican como **Legacy Fabric**.

## Cambios en la nueva versión

### 4.12.22

**Features**

- Oculta las continuaciones de stack (`at …`, `Caused by:`, `... N more`) cuando el mensaje padre ya se filtró. Toggle: `hideStackContinuations`.
- Opciones de runtime: `enabled`, `neverFilters`, `protectErrorLogs`, `protectStartupLogs`, `filterSystemStreams`, `allowFileCommands`, `maxRegexLength`, `maxFiltersPerList`, `maxImportBytes`, `regexMatchTimeoutMillis`. Una instalación nueva usa los defaults de 4.12.22 (`protectStartupLogs` y `hideStackContinuations` activos). Un TOML de 4.2.0 conserva la salida anterior.
- `modIdContainsFilters`: coincidencia por substring en logger/origen. `modIdFilters` sigue coincidiendo por token.
- `/consolefilter status reset` y botón **Reset stats** en el editor.
- Salvaguardas de arranque/whitelist: `protectStartupLogs`, avisos al recargar y `/consolefilter test <text>`.
- Búsqueda en las listas paginadas del editor in-game.
- Pantalla **Limits** para claves numéricas y `consoleCharset` opcional.
- `neverFilters` y `modIdContainsFilters` se pueden definir por perfil; las listas generales se fusionan.
- `commandPermissionLevel` configurable (default 2).

**Correcciones y mejoras**

- El motor ya no muta listas mientras Log4j evalúa; `reload` es thread-safe.
- `modIdFilters` pide el id como token, no como substring corto.
- `filterLatestLog` se reaplica al recargar.
- `System.out` / `System.err` filtran `print`, `printf`, `write` y `println`.
- JUL encadena el filtro raíz y resuelve el nombre del hilo original.
- Mensaje nulo o listas con `null` ya no rompen Log4j ni el motor.
- Un `activeProfile` inventado se reescribe a `default` y el editor avisa.
- Export/import del editor queda en `config/`; un path absoluto pide `allowFileCommands`.
- `skipMessagesWithStackTrace` cubre líneas `at` / `Caused by:` sin throwable adjunto.
- La heurística de frames exige forma JVM (`Archivo.java:12`, `Native Method`, `Unknown Source`).
- Recargar limpia el mapa de stacks a medias.
- Un `print` sin salto se ve al toque; el filtro corre al cerrar la línea.
- El charset de consola sale del `PrintStream` o de las propiedades de stdout.
- Si el hilo JUL ya murió, se usa el nombre cacheado de la primera vez que se vio vivo.
- El import valida el esquema TOML, conserva la config previa si falla y escribe un `.bak` antes de pisar.
- Las regex tienen timeout (`regexMatchTimeoutMillis`, default 50 ms); si vence, la línea se ve y se avisa una vez.
- Se rechazan regex con cuantificadores anidados como `(a+)+` en el motor y en el editor.
- `/consolefilter export|import` queda para jugadores y la consola del servidor, no para command blocks.
- En dedicated, una config nueva deja `filterLatestLog` en `false`, así `latest.log` conserva el rastro original. El cliente sigue en `true`. Un valor ya guardado en el TOML se respeta: un dedicated que viene de 4.2.0 conserva `true` hasta que se cambie.
- En Forge, las listas del TOML (`defineList`) aceptan solo entradas string; cualquier otro tipo se descarta.
- Un `consolefilternext-common.toml` de 4.2.0 se completa al cargar, recargar o importar: se conservan los filtros, se agregan las claves nuevas y se escribe `.bak`. `hideStackContinuations` y `protectStartupLogs` ausentes quedan en `false` para mantener la salida de 4.2.0.
- `/consolefilter status` cuenta ocultamientos de Log4j y JUL. `/consolefilter test` no altera el estado de stacks.
- La lectura del TOML ignora tipos inválidos; los topes numéricos se acotan en todos los loaders.
- Los comandos legacy vuelven a compilar: Legacy Fabric conserva nombres Yarn (`method_2894`, `getEntity`), Forge 1.7.10 no llama a `getCommandSenderEntity` y Forge 1.9.4 usa `TextComponentString`.

### 4.2.0

La **4.2.0** agregó compatibilidad y ports para: **1.7.10**, **1.8.9**, **1.9.4**, **1.10.2**, **1.11.2**, **1.12.2**, **1.14.4**, **1.15.2**, **1.16.1**, **1.16.4**, **1.16.5**, **1.17.1**, **1.18.2**, **1.19.2**, **1.19.3**, **1.19.4**, **1.20**, **1.20.1**, **1.20.2**, **1.20.3**, **1.20.4**, **1.20.5**, **1.20.6**, **1.21**, **1.21.1–1.21.11**, **26.1**, **26.2**, **26.3**, **26.4** y **26.4.1**.

También trajo el editor in-game compartido en las líneas modernas, el mismo TOML en todos los loaders y JARs con classifier `*-forge` / `*-fabric` / `*-neoforge`.

---

## Características

- **Tipos de filtro:** texto, regex, nivel de log, hilo, logger/origen, **mod id**, `modIdContainsFilters`
- **Perfiles:** `default`, `debug`, `production` — se cambian in-game, por TOML o `/consolefilter profile` (persistido)
- **Modos:** blacklist (ocultar coincidencias) o **whitelist** (mostrar solo coincidencias); `ignoreCase` opcional
- **`filterLatestLog`:** aplica los filtros a `latest.log` y otros appenders de archivo de Log4j (default `true` en cliente, `false` en dedicated)
- **`skipMessagesWithStackTrace`:** nunca oculta líneas con excepciones o stack traces
- **Toggles de seguridad:** `enabled`, `hideStackContinuations`, `filterSystemStreams`, `allowFileCommands`, `protectErrorLogs`, `protectStartupLogs`; lista `neverFilters`; topes `maxRegexLength`, `maxFiltersPerList`, `maxImportBytes`, `regexMatchTimeoutMillis`
- **Editor in-game** (Forge/NeoForge Mods → Config; Fabric Mod Menu): listas paginadas con búsqueda, validación de regex, pantalla Limits, presets, import/export, reset de stats
- **Comandos** (`commandPermissionLevel`, default OP 2): `reload`, `list`, `status`, `status reset`, `test`, `export`, `import`, `profile`
- **Estadísticas:** hits por tipo de filtro en `/consolefilter status`; se reinician con `/consolefilter status reset`
- **Hot reload** desde archivo, comandos o **Save & Apply** en la UI

---

## 🙌 Créditos

| | |
|---|---|
| **Console Filter Next** | [**alanjmrt94**](https://github.com/alanjmrt94) |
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
4. Editá booleanos, perfiles, listas y Limits; **Save & Apply** escribe `consolefilternext-common.toml` y recarga los filtros

Forge y NeoForge usan el botón Config de Mods. Fabric usa [Mod Menu](https://modrinth.com/mod/modmenu) si está instalado (opcional).

### 🛠️ Editar el archivo de configuración

1. Entrá a la carpeta `config` de tu instalación de Minecraft  
2. Abrí `consolefilternext-common.toml`  
3. Editá los valores según lo que necesites

Si venís de **4.2.0**, dejá el mismo `config/consolefilternext-common.toml` y reemplazá el JAR. Al arrancar, recargar o importar, el mod conserva tus filtros, agrega las claves que falten y guarda el archivo anterior en `consolefilternext-common.toml.bak`. Las claves `hideStackContinuations` y `protectStartupLogs` que no existían en 4.2.0 se escriben en `false` para no cambiar la consola. Una instalación nueva usa los defaults de 4.12.22. En dedicated, una config nueva usa `filterLatestLog=false`; si el TOML de 4.2.0 ya tiene `filterLatestLog=true`, ese valor se conserva.

Por ejemplo, para filtrar todos los mensajes `INFO` del `Server thread`, el `consolefilternext-common.toml` puede verse así:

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

# Filtra mensajes que contienen un texto concreto
basicFilters = ["Killed all storms"]

# Filtra mensajes por nivel de log (p. ej. INFO, WARN, ERROR, DEBUG)
levelFilters = ["INFO"]

# Filtra mensajes de hilos concretos
threadFilters = ["Server thread"]

# Filtra por origen (logger o nombre de clase). Coincide cuando el origen **contiene** el texto (sirven prefijos de paquete).
sourceFilters = ["net.minecraft.server"]

# Filtra mensajes de mods Forge por mod id (p. ej. jei, create)
modIdFilters = []

# Coincidencia por substring en logger/origen (p. ej. "in" pega en minecraft). Preferí modIdFilters.
modIdContainsFilters = []

# Filtra mensajes con expresiones regulares (avanzado)
regexFilters = []
````

> ¿Migrás desde [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) (original) o desde Console Filter Next **4.2.0**? Ver [MIGRATION.md](MIGRATION.md).

### Opciones de configuración

| Clave | Default | Efecto | Ejemplo |
|-------|---------|--------|---------|
| `enabled` | `true` | Prende o apaga el filtrado. | `true`: se puede ocultar `Saving chunks`. `false`: esa línea se ve aunque coincida un filtro. |
| `ignoreCase` | `false` | Ignora mayúsculas en basic, thread, source, logger, neverFilters y regex. `levelFilters` y `modIdContainsFilters` siempre ignoran mayúsculas. | `false` + `basicFilters = ["missing"]`: `Missing texture` se ve. `true`: esa línea se oculta. |
| `whitelistMode` | `false` | Blacklist oculta coincidencias; whitelist muestra solo coincidencias. | `false` + `["noise"]`: se oculta `noise tick` y se ve `Player joined`. `true`: se ve `noise tick` y se oculta `Player joined`. |
| `filterLatestLog` | `true` cliente / `false` dedicated | También filtra `latest.log` y otros appenders de archivo de Log4j. Un valor ya guardado en el TOML se respeta. | `true`: una línea oculta en consola también falta en `latest.log`. `false`: la consola se filtra y `latest.log` conserva la línea original. |
| `skipMessagesWithStackTrace` | `false` | Nunca oculta una línea con excepción o texto de stack. | `false` + `["Failed"]`: se puede ocultar `Failed to load` con stack. `true`: esa línea se ve. |
| `hideStackContinuations` | `true` | Tras ocultar el mensaje padre, también oculta `at …`, `Caused by:`, `... N more`. Un TOML de 4.2.0 sin esta clave la recibe en `false`. | `true`: al ocultar `boom` también se oculta el `\tat com.example.Foo.bar(Foo.java:12)` siguiente. `false`: la línea `at` se ve. |
| `filterSystemStreams` | `true` | Filtra `System.out` / `System.err` además de Log4j. | `true` + `["legacy"]`: se oculta `legacy print` en stdout. `false`: esa línea de stdout siempre se imprime. |
| `allowFileCommands` | `true` | Permite que `/consolefilter export\|import` usen paths fuera de `config/`. | `true`: `export /tmp/backup.toml` funciona. `false`: ese path se rechaza; `export backups/a.toml` queda dentro de `config/`. |
| `protectErrorLogs` | `false` | Nunca oculta `ERROR` ni `FATAL`. | `false` + `levelFilters = ["ERROR"]`: se ocultan las líneas ERROR. `true`: esas líneas ERROR se ven. |
| `protectStartupLogs` | `true` | Nunca oculta líneas de arranque como `Done (` o `Starting minecraft server`. Un TOML de 4.2.0 sin esta clave la recibe en `false`. | `true`: `Done (3.2s)!` se ve aunque un filtro coincida. `false`: esa línea se puede ocultar. |
| `neverFilters` | `[]` | El texto coincidente nunca se oculta, tampoco en whitelist. Las listas de perfil se fusionan con `[general]`. | `[]` + `basicFilters = ["Saving chunks"]`: se puede ocultar `Saving chunks`. `neverFilters = ["Saving chunks"]`: esa línea siempre se ve. |
| `maxRegexLength` | `512` | Ignora patrones regex más largos que este tope. | `512`: se carga un patrón de 20 caracteres. `4`: se ignora `noise.+` y regex no matchea `noise tick`. |
| `maxFiltersPerList` | `512` | Carga como máximo esta cantidad de entradas por lista. | `512`: aplican `["one","two","three"]`. `2`: aplican solo `one` y `two`; `three` se ignora. |
| `maxImportBytes` | `1048576` | Rechaza imports más grandes que este tope (bytes). | `1048576`: entra un TOML de 2 KiB. `100`: se rechaza un archivo de 2 KiB y queda la config actual. |
| `regexMatchTimeoutMillis` | `50` | Tope de tiempo de match regex. Si vence, la línea se ve. | `50`: un patrón lento se corta a los 50 ms y la línea queda visible. |
| `commandPermissionLevel` | `2` | Nivel de permiso requerido para `/consolefilter`. | `2`: OP 2 puede usar el comando. `4`: solo OP 4. |
| `consoleCharset` | `""` | Override opcional de charset para stdout/stderr. Vacío deja la detección automática. | `""`: usa el encoding del PrintStream. `"UTF-8"`: fuerza UTF-8. |
| `activeProfile` | `"default"` | Elige las listas de `[general]` o de `[profiles.debug]` / `[profiles.production]`. | `"default"`: usa `general.levelFilters`. `"production"`: usa `profiles.production.levelFilters`. |
| `basicFilters` | `[]` | Oculta mensajes que contienen alguno de estos textos. | `[]`: se ve `Could not resolve`. `["Could not resolve"]`: esa línea se oculta. |
| `regexFilters` | `[]` | Oculta mensajes que matchean regex Java. Los patrones inválidos se omiten. | `[]`: se ve `[CHAT] hi`. `["^\\[CHAT\\]"]`: esa línea se oculta. |
| `levelFilters` | `[]` | Oculta mensajes de estos niveles de log. | `[]`: se ven las líneas DEBUG. `["DEBUG"]`: se ocultan las DEBUG. |
| `threadFilters` | `[]` | Oculta mensajes cuyo nombre de hilo contiene el texto. | `[]`: se ven las líneas de `Server thread`. `["Server"]`: esas líneas se ocultan. |
| `sourceFilters` | `[]` | Oculta mensajes cuyo logger/origen contiene el texto. | `[]`: se ve `net.minecraft.server.MinecraftServer`. `["net.minecraft.server"]`: ese origen se oculta. |
| `loggerFilters` | `[]` | Alias legacy de `sourceFilters`; aplican las dos listas. | `[]`: no suma matches. `["jei"]`: se ocultan loggers que contienen `jei`, igual que `sourceFilters`. |
| `modIdFilters` | `[]` | Oculta mensajes de esos mod id de Forge/NeoForge. | `[]`: se ven las líneas de JEI. `["jei"]`: se ocultan los logs de JEI. |
| `modIdContainsFilters` | `[]` | Oculta mensajes cuyo logger/origen contiene el fragmento. | `[]`: `minecraft` se ve aunque exista `"in"`. `["in"]`: se oculta `minecraft`. |

Las listas de perfil (`[profiles.debug]`, `[profiles.production]`) usan las mismas claves de filtro que `[general]`, incluidos `neverFilters` y `modIdContainsFilters`. Esas listas de perfil se fusionan con las generales.

## 💡 Tips

Algunos ejemplos para empezar con filtros avanzados:

### ✅ Filtrar todos los mensajes DEBUG

```toml
levelFilters = ["DEBUG"]
```

`levelFilters` **ignora mayúsculas** (`debug` coincide con `DEBUG`).

### ✅ Filtrar mensajes de un mod o paquete

```toml
sourceFilters = ["com.example.mymod"]
```

`sourceFilters` coincide cuando el logger/origen **contiene** el texto, así que un prefijo como `net.minecraft.server` pega en `net.minecraft.server.MinecraftServer`.

### ✅ Filtrar mensajes de un hilo

```toml
threadFilters = ["Server"]
```

`threadFilters` coincide cuando el nombre del hilo **contiene** el texto (`Server` pega en `Server thread`).

### ✅ Filtrar mensajes que contienen frases

```toml
basicFilters = ["Could not resolve", "Missing texture"]
```

### ✅ Usar regex (avanzado)

```toml
regexFilters = ["^\\[Render thread\\].*Missing.*$", ".*ERROR.*\\bBlockEntity\\b.*"]
```

> Los patrones tienen que seguir la sintaxis de regex de Java.

### ✅ Modo whitelist (mostrar solo coincidencias)

```toml
whitelistMode = true
basicFilters = ["ERROR", "WARN"]
```

Con `whitelistMode = true` solo se ven los mensajes que coinciden con al menos un filtro; el resto se oculta.

### ✅ Coincidencia sin mayúsculas

```toml
ignoreCase = true
basicFilters = ["missing texture"]
```

Aplica a `basicFilters`, `threadFilters`, `sourceFilters`, `loggerFilters`, `neverFilters` y `regexFilters`. `levelFilters` y `modIdContainsFilters` siempre ignoran mayúsculas.

### ✅ Filtros legacy de logger

```toml
loggerFilters = ["net.minecraft.server"]
```

Igual que `sourceFilters` (contiene en el nombre de logger/origen). Aplican las dos listas.

### ✅ Filtrar por mod id de Forge

```toml
modIdFilters = ["jei", "create"]
```

Coincide con loggers/orígenes de ese mod id (usa el `ModList` de Forge cuando está disponible).

### ✅ No ocultar mensajes con stack trace

```toml
skipMessagesWithStackTrace = true
```

Con `true`, las líneas con excepción o texto de stack nunca se ocultan.

### ✅ Perfiles de filtro

```toml
activeProfile = "production"

[profiles.debug]
levelFilters = ["DEBUG"]

[profiles.production]
levelFilters = ["WARN", "ERROR"]
```

Perfiles: `default` (usa `[general]`), `debug` o `production`. Se cambian en runtime y se persisten en el TOML:

```
/consolefilter profile debug
/consolefilter profile production
/consolefilter profile default
```

### ✅ Filtrar latest.log

```toml
filterLatestLog = true
```

Con `true` también se filtran `latest.log` y otros appenders de archivo de Log4j. Con `false` solo se filtra la consola. Las configs nuevas default a `true` en cliente y `false` en dedicated. Un valor ya presente en el TOML no se pisa.

### ✅ Claves de runtime y seguridad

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

`enabled = false` apaga el filtrado. `neverFilters` conserva siempre los mensajes que coinciden. `protectErrorLogs` no oculta ERROR/FATAL. `protectStartupLogs` conserva `Done (` y líneas de arranque parecidas. `allowFileCommands = false` confina `/consolefilter export|import` a `config/`. Los topes numéricos ignoran entradas de más, regex demasiado largas e imports demasiado grandes. El import rechaza un archivo que no sea un TOML válido de Console Filter Next y escribe `.bak` antes.

### ✅ Exportar / importar config

```
/consolefilter export backups/consolefilter.toml
/consolefilter import backups/consolefilter.toml
```

### ✅ Config in-game

- **Forge / NeoForge:** Opciones → Mods → Console Filter Next → Config
- **Fabric:** Mod Menu → Console Filter Next → Config (dependencia opcional)
- Editor de listas paginado (8 por página) con **búsqueda** y **validación de regex** para `regexFilters`
- **Limits…** edita claves numéricas y `consoleCharset`; **Reset stats** limpia los contadores de `/consolefilter status`
- **Presets** (Debug, Silent modpack, Minimal), **Import…** / **Export…** desde la pantalla de config
- **Save & Apply** escribe el TOML y recarga los filtros sin reiniciar

> Los tres loaders editan el mismo `consolefilternext-common.toml`.

### ✅ Recargar y administrar filtros

En un servidor con el nivel de permiso configurado (default OP 2):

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

`reload` vuelve a leer `consolefilternext-common.toml` y, si hace falta, completa un TOML de 4.2.0. `status` muestra perfil, filtros, cantidad oculta y **hits por tipo** (basic, regex, level, thread, source, logger, modId), incluidos los de Log4j y JUL. `modIdContainsFilters` cuenta como `modId`. `status reset` limpia esos contadores. `test` indica si una línea de ejemplo se ocultaría, sin imprimirla por el filtro y sin alterar el estado de stacks.

---

Podés combinar varios filtros.  
Si **alguna** condición coincide, el mensaje se **oculta**.

## 🛠️ Build desde el source

**Requisitos:**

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

Para 1.20.1 alcanza JDK 17 o 21 para lanzar Gradle. Forge **1.19.x** pide launcher JDK 21. Para 26.x preferí JDK 25.

```bash
git clone https://github.com/alanjmrt94/ConsoleFilterNext.git
cd ConsoleFilterNext
./gradlew :forge:build
cd platforms/1.20.1/fabric && ./gradlew build
cd ../neoforge && ./gradlew build
```

JARs: `platforms/{mc}/{loader}/build/libs/*-{forge,fabric,neoforge}.jar` (Forge 1.20.1 también vía `./gradlew :forge:build`).

### Ejecuciones locales (cliente y servidor)

| Comando | Uso |
|---------|-----|
| `./gradlew :forge:runClient` | Arranca el **cliente** de Minecraft con el mod |
| `./gradlew :forge:runServer` | Arranca un **servidor dedicado** local |

## ⚠️ Bugs conocidos y limitaciones (v4.12.22)

**Bugs / comportamientos rotos o incompletos**

- Un `print` sin salto de línea sale al toque; si la línea completa después coincide con un filtro, el prefijo ya visible no se puede ocultar.

**Limitaciones**

- El hot-reload con `/consolefilter reload` o **Save & Apply** vuelve a parsear reglas; los filtros tienen que estar registrados al arrancar.
- En 1.7.10–1.19.x, 1.17.1 y 1.18.2 no hay editor in-game. En 1.7.10–1.12.2 el feature set es reducido.
- `modIdFilters` depende de la lista de mods del loader y de los nombres de logger/origen; casos raros pueden necesitar `sourceFilters`. `modIdContainsFilters` coincide por substring, más amplio que el token de `modIdFilters`.
- Las continuaciones de stack solo se ocultan si la línea tiene forma de frame JVM (`Archivo.java:12`, `Native Method`, `Unknown Source`).
- En cliente, `filterLatestLog=true` por defecto también oculta el rastro en `latest.log`. En dedicated el default es `false`.
- Con `allowFileCommands=true` (default) export/import acepta paths fuera de `config/`. Los command blocks no pueden correr export/import.
- El charset no adivina el emulador de terminal: usa el `PrintStream`, las propiedades de stdout o el `consoleCharset` opcional.
- JUL solo recupera el nombre del hilo si lo vio vivo al menos una vez.
- NeoForge solo entra donde hay release estable: faltan 1.20.5, 1.21.2, 1.21.6, 1.21.7, 1.21.9, 26.4 y 26.4.1.
- Forge no está en 1.20.5 ni 1.21.2 (sin promoción Forge). 1.21.2 queda solo Fabric.

## Licencia

[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](https://creativecommons.org/licenses/by-nc-sa/4.0/legalcode) (CC BY-NC-SA 4.0). Ver [LICENSE.md](LICENSE.md) para atribución y términos.

Gratis para descargar en CurseForge y Modrinth; la redistribución y los derivados deben seguir CC BY-NC-SA 4.0 (atribución, no comercial, share-alike).

## Enlaces

- [Repositorio](https://github.com/alanjmrt94/ConsoleFilterNext)
- [Issues](https://github.com/alanjmrt94/ConsoleFilterNext/issues)
- [ConsoleFilter de Matthew Czyr](https://github.com/MattCzyr/ConsoleFilter)
- [Guía de migración](MIGRATION.md)

**Aportes:** [PoligamerYT](https://github.com/PoligamerYT) ([#1](https://github.com/alanjmrt94/ConsoleFilterNext/pull/1) — Minecraft 26.3).

Hecho con ❤️ para modders que quieren una consola más limpia.

## Hosting

¿Querés un servidor dedicado? [FreaksMC](https://freaksmc.com/?ref=CONSOLEFILTER) aloja Minecraft en US. En el checkout podés usar el código `CONSOLEFILTER` para que la compra quede acreditada. El código no cambia el precio.

[![Conseguí tu propio servidor en FreaksMC](https://freaksmc.com/partner-kit/freaksmc-banner.png)](https://freaksmc.com/?ref=CONSOLEFILTER)

Link de partner: gano una comisión si comprás a través de él. FreaksMC vende solo en US y Canadá.
