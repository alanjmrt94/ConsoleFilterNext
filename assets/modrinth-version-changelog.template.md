<!--
  Plantilla del changelog de versión para Modrinth (campo changelog al publicar).
  Copiar a modrinth-version-changelog.md y actualizar antes de cada release.

  - Solo cambios de código/funcionalidad (sin CI, publicación ni distribución).
  - Añadir la nueva versión arriba; conservar el historial relevante.
  - Referenciado desde assets/modrinth.json → version_changelog_file
-->

# Console Filter Next — Changelog (solo código)

## X.Y.Z · Minecraft 1.20.1

- Cambio funcional o corrección de bug
- Otro cambio de código

---

## 4.12.22 · Minecraft 1.7.10–1.21.11, 26.1–26.4.1

**Features**

- Oculta las continuaciones de stack (`at …`, `Caused by:`, `... N more`) cuando el mensaje padre ya se filtró (`hideStackContinuations`)
- Opciones de runtime: `enabled`, `neverFilters`, `protectErrorLogs`, `protectStartupLogs`, `filterSystemStreams`, `allowFileCommands`, `maxRegexLength`, `maxFiltersPerList`, `maxImportBytes`, `regexMatchTimeoutMillis`
- `modIdContainsFilters`: coincidencia por substring en logger/origen; `modIdFilters` sigue coincidiendo por token
- `/consolefilter status reset` y botón **Reset stats** en el editor
- Salvaguardas de arranque/whitelist: `protectStartupLogs`, avisos al recargar y `/consolefilter test`
- Búsqueda en las listas paginadas del editor in-game
- Pantalla **Limits** para claves numéricas y `consoleCharset` opcional
- `neverFilters` y `modIdContainsFilters` por perfil; las listas generales se fusionan
- `commandPermissionLevel` configurable (default 2)

**Correcciones y mejoras**

- `reload` thread-safe; `modIdFilters` coincide por token
- `filterLatestLog` se reaplica al recargar
- `System.out` / `System.err` filtran `print`, `printf`, `write` y `println`
- JUL encadena el filtro raíz y resuelve el nombre del hilo original
- Mensaje nulo o listas con `null` ya no rompen Log4j ni el motor
- Un `activeProfile` inventado se reescribe a `default` y el editor avisa
- Export/import del editor queda en `config/` salvo `allowFileCommands`
- `skipMessagesWithStackTrace` cubre líneas `at` / `Caused by:` sin throwable
- Heurística de frames con forma JVM; recargar limpia el mapa de stacks
- Un `print` sin salto se ve al toque; el filtro corre al cerrar la línea
- Charset de consola desde el `PrintStream` o stdout; caché de nombre de hilo JUL
- El import valida el esquema TOML, conserva la config previa si falla y escribe `.bak`
- Timeout de regex (`regexMatchTimeoutMillis`, default 50 ms) y rechazo de cuantificadores anidados
- `/consolefilter export|import` solo para jugadores y la consola del servidor
- En dedicated, una config nueva deja `filterLatestLog` en `false`, así `latest.log` conserva el rastro original. El cliente sigue en `true`. Un valor ya guardado se respeta (un dedicated de 4.2.0 conserva `true` hasta que se cambie)
- En Forge, las listas del TOML (`defineList`) aceptan solo entradas string
- Un TOML de 4.2.0 se completa al cargar/recargar/importar: se conservan los filtros, se agregan claves nuevas y se escribe `.bak`. `hideStackContinuations` y `protectStartupLogs` ausentes quedan en `false`
- `/consolefilter status` cuenta ocultamientos de Log4j y JUL; `/consolefilter test` no altera el estado de stacks
- Lectura TOML type-safe; topes numéricos acotados en todos los loaders

---

## 4.2.0 · Minecraft 1.20.1, 26.1, 26.2, 26.3, 26.4 y 26.4.1

- Editor in-game compartido (`platforms/{mc}/client/` (1.20.1, 26.1, 26.2, 26.3, 26.4.1, …)): Mod Menu (Fabric) / Mods → Config (Forge y NeoForge)
- Mismos filtros y TOML `consolefilternext-common.toml` en los tres loaders
- JARs con classifier por loader (`*-forge` / `*-fabric` / `*-neoforge`)
- Forge 26.1 / 26.2 / 26.3 / 26.4.1 (EventBus 7) y Fabric 1.12.2 / 1.8.9 (Legacy Fabric; sin editor in-game)
- Minecraft 26.4.1: Forge + Fabric (Java 25). NeoForge 26.4.1 sigue en beta
- Minecraft 1.7.10: Forge + Legacy Fabric (Java 8; sin editor in-game)
- Minecraft 1.9.4: Forge + Legacy Fabric (Java 8; sin editor in-game)
- Ports Q1: 1.10.2, 1.11.2, 1.14.4, 1.15.2, 1.16.4, 1.17.1, 1.18.2, 1.19.3, 1.20, 1.21 y 26.4

---

## 4.1.0 · Minecraft 1.20.1

- Ports **Fabric** y **NeoForge** además de Forge
- Motor común (`FilterEngine` / `FilterHost` / `ModIdLookup`) sin cambios en reglas de filtrado
- Mismo esquema TOML `consolefilternext-common.toml`

---

## 4.0.3 · Minecraft 1.20.1

_Sin cambios funcionales en el mod._

---

## 4.0.2 · Minecraft 1.20.1

_Sin cambios funcionales en el mod._

---

## 4.0.1 · Minecraft 1.20.1

_Sin cambios funcionales en el mod._

---

## 4.0.0 · Minecraft 1.20.1

- Editor in-game: listas paginadas, validación de regex, import/export y presets integrados
- **modIdFilters** — filtrar líneas por mod id de Forge (resuelto desde el nombre del logger)
- **skipMessagesWithStackTrace** — no ocultar líneas con excepciones o stack traces
- Estadísticas por tipo de filtro en `/consolefilter status`
- `/consolefilter profile` persiste `activeProfile` en `consolefilternext-common.toml`
- Editor: pantalla de ruta de config, edición de listas mejorada y round-trip con Save & Apply
- Nuevas piezas: `ModIdResolver`, `StackTraceDetector`, `RegexValidator`, `ConfigPreset`, `FilterStats`

---

## 3.5.0 · Minecraft 1.20.1

- Editor de configuración in-game completo (Forge Mod List → Config; sin dependencias extra)
- Edición de booleanos, perfiles activos/edición y todas las listas de filtros desde la UI
- **Save & Apply** escribe el TOML y recarga filtros en caliente
- `ConfigEditorModel`, `FilterListEditScreen` y ampliación de `ConsoleFilterConfigScreen`

---

## 3.4.0 · Minecraft 1.20.1

- **loggerFilters** (alias legacy, unificado con source filtering)
- Perfiles de filtro: `default`, `debug`, `production`
- Comandos `/consolefilter export`, `import` y `profile`
- **filterLatestLog** — aplicar filtros a `latest.log` y otros appenders Log4j (`Log4jAppenderFilters`)
- Pantalla de config en cliente (botón Config del Mod List)
- `ConfigFileHelper` para lectura/escritura del TOML desde comandos y UI

---

## 3.3.1 · Minecraft 1.20.1

- **threadFilters** usan coincidencia por `contains` (alineado con `sourceFilters`)
- Refactor de `Log4jFilter` para extender `AbstractFilter`

---

## 3.3.0 · Minecraft 1.20.1

- Comandos `/consolefilter reload`, `list` y `status` (OP nivel 2)
- Opciones de config **ignoreCase** y **whitelistMode**
- Contador de mensajes filtrados en `/consolefilter status`

---

## 3.2.0 · Minecraft 1.20.1

- **sourceFilters** por `contains`; **levelFilters** case-insensitive
- Precompilación de patrones regex al cargar la config (menos fallos en runtime)
- Migración al constructor `FMLJavaModLoadingContext` (compatibilidad Forge 47.4+)
- Rangos de dependencias Minecraft/Forge declarados en `mods.toml`

---

## 3.1.0 · Minecraft 1.20.1

- Integración de `JavaFilter`, `Log4jFilter`, `SystemOutFilter` y `SystemErrFilter`
- Config solo vía ForgeConfig (sin creación manual de archivos)
- Hot-reload de config con `ModConfigEvent`
- Filtrado de líneas de consola en texto plano (basic/regex) sin exigir formato de log parseado
- Separación de `SystemFilter` en stdout/stderr dedicados

---

## 3.0.1 · Minecraft 1.20.1

- Atribución del fork y descripción del mod actualizada en `mods.toml`

---

## 3.0.0 · Minecraft 1.20.1

- Release inicial del fork para MC 1.20.1 (basado en [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) de Matthew Czyr)
- Filtros por nivel, thread, source, texto básico y regex
- Config Forge en `consolefilternext-common.toml`

---

## Pre-3.0.0 · Fundación del fork

Cambios de código anteriores al versionado 3.0.0, en orden cronológico inverso (más reciente primero).

### Icono del mod

- Añadido `icon.png` y referencia en `mods.toml`

### Renombrado y config automática

- Renombrado del mod a **Console Filter Next** en código y metadatos
- Creación automática del archivo de configuración si no existe al iniciar

### Corrección de lógica de filtrado

- `JavaFilter`, `Log4jFilter` y `SystemFilter` delegan en `LogMessage` y `ConsoleFilterConfig.shouldFilter(LogMessage)`
- `CustomFilter` expone `shouldFilter(LogMessage)` para unificar el pipeline
- `Log4jFilter` registrado como plugin Log4j (`@Plugin`) para integración con el core de logging

### Modelo `LogMessage`

- Clase `LogMessage` con timestamp, thread, level, source y mensaje
- `FilterEntry` opera sobre `LogMessage` en lugar de `String` plano

### Filtros extendidos y refactor — commit `0d7ef73`

- Migración de paquete `com.chaosthedude.consolefilter` → `com.alanjmrt94.consolefilternext`
- Nuevos tipos de filtro en config: **levelFilters**, **threadFilters**, **sourceFilters**
- `FilterEntry` ampliado con factories `level()`, `thread()` y `source()`
- `ConsoleFilter.shouldFilter(String)` parsea líneas con patrón `[time] [thread/level] [source]: message`
- Reorganización de clases de filtro (`CustomFilter`, `JavaFilter`, `Log4jFilter`, `SystemFilter`)

---

## Linaje

Basado originalmente en [ConsoleFilter](https://github.com/MattCzyr/ConsoleFilter) por **Matthew Czyr** (MattCzyr).  
**Console Filter Next** por [**alanjmrt94**](https://github.com/alanjmrt94) · [CC BY-NC-SA 4.0](LICENSE.md)
