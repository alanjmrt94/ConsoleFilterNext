# Assets de distribución

Archivos usados al publicar en Modrinth (y referencia para otras plataformas). Los tags publicados siguen `{mc}-4.2.0`; los bodies describen el árbol local **4.12.22** y no se suben a las tiendas hasta que el maintainer pida release.

| Archivo | Uso |
|---------|-----|
| `icon.png` | Icono principal del mod (256 KiB máx. en Modrinth). Sustituir aquí para cambiar el icono en tiendas. |
| `modrinth.json` | Metadatos del proyecto Modrinth; lo aplica `publish-release.sh` vía API. |
| `modrinth-body.md` | Descripción larga (campo **body**) del proyecto Modrinth. |
| `modrinth-version-changelog.md` | Changelog de la versión para Modrinth (solo código; usado al publicar el JAR). |
| `modrinth-version-changelog.template.md` | Plantilla del changelog de versión; copiar/actualizar antes de cada release. |
| `modrinth.template.json` | Plantilla documentada; copiar a `modrinth.json` si empezás de cero. |
| `gallery/console-log.png` | Captura de consola para galería Modrinth (destacada) y CurseForge (panel web) |
| `curseforge.json` | Social links, project links, changelog de versión y galería CurseForge |
| `curseforge-body.md` | Descripción del proyecto CurseForge (pegar manual en Authors; API no lo sincroniza) |
| `curseforge.template.json` | Plantilla documentada; copiar a `curseforge.json` si empezás de cero. |
| `curseforge-version-changelog.md` | Changelog de la versión para CurseForge (solo código; usado al publicar el JAR). |
| `curseforge-version-changelog.template.md` | Plantilla del changelog de versión para CurseForge. |

## Modrinth — checklist del panel

El script `publish_modrinth_sync_metadata` completa por API:

- Descripción corta y larga (`description`, `body`)
- Licencia (`license_id`)
- Icono (`icon_file`)
- Imagen destacada de galería (`gallery` con `featured: true`)
- Enlaces externos (`issues_url`, `source_url`, `wiki_url`)
- Tags / categorías (`categories`)
- Entorno: `client_side` y `server_side` → `optional` (cliente y servidor opcionales)
- Versión: `version_environment` → `client_or_server` (al publicar el JAR)
- Java: `java_versions` → `["Java 17", "Java 21", "Java 25"]` (proyecto). En upload CurseForge, `publish_curseforge_java_versions` etiqueta por línea MC (`Java 8` en 1.7.10–1.16.x, `Java 16` en 1.17.1, `Java 17` en 1.18.2/1.19.x, `Java 25` en 26.x).
- JARs por tag: `1.20.1-*` / `1.21-*` / `1.21.x-*` / `26.1`–`26.3` → loaders presentes; `26.4` / `26.4.1` → Forge + Fabric; `1.19.x` / `1.18.2` / `1.17.1` / `1.16.x` / `1.15.2` / `1.14.4` / `1.12.2` / `1.11.2` / `1.10.2` / `1.9.4` / `1.8.9` / `1.7.10` → Forge + Fabric (2 JARs); `1.21.2` → solo Fabric. En Modrinth, Fabric 1.7.10/1.8.9/1.9.4/1.10.2/1.11.2/1.12.2 se publica con loader `legacy-fabric`.

**Submit for review:** con `"submit_for_review": true` en `modrinth.json`, el próximo sync pide revisión. El proyecto ya está aprobado: dejalo en `false`.

Tras la primera sincronización, podés dejar `"gallery": []` en `modrinth.json` para no reintentar imágenes ya subidas.

## CurseForge — descripción, social links y galería (manual)

La API de CurseForge **no permite** actualizar descripción, social links ni screenshots por REST. Tras `publish`, el script lista los valores de `assets/curseforge.json`.

1. **Descripción del proyecto:** copiá el contenido de [`curseforge-body.md`](curseforge-body.md) en Authors → Description (menciona Forge/Fabric/NeoForge + Discord).
2. **Social links:** editá `social_links` en `curseforge.json`. Las URLs con `{username}` se expanden (por defecto `alanjmrt94`):

| Campo | URL resultante |
|-------|----------------|
| Discord | `https://discord.com/invite/rycbB7FnP5` (permanente, usos ilimitados) |
| GitHub | `https://github.com/alanjmrt94` |
| X | `https://x.com/alanjmrt94` |
| Instagram | `https://instagram.com/alanjmrt94` |
| Facebook | `https://facebook.com/alanjmrt94` |

Panel: [Authors → proyecto → Links](https://authors.curseforge.com/#/projects/1257873/settings/links) → **Social Links** → Discord = `https://discord.com/invite/rycbB7FnP5`.

Galería: **Images** / **Gallery** → subir `assets/gallery/console-log.png`.

**Loaders:** en un release nuevo, publicá **todos** los JARs enabled de esa MC (Forge / Fabric / NeoForge según la línea) con el game version del loader correcto — no un solo JAR “NeoForge” para todos. Para republicar un archivo puntual: `publish --loader …` (ver [scripts/README.md](../scripts/README.md)).

## Sincronizar solo metadatos

```bash
./scripts/release.sh publish --modrinth-sync-only
```

El icono del JAR sigue en `src/main/resources/icon.png`; mantené ambos en sync si cambiás el arte.
