# Changelog — Better Connections

## [Unreleased]

## [0.0.0-beta.5] - 2026-12-28

### Added

- **Idiomas**: el nombre de la losa mixta (visible en visores como Jade) se traduce a los 12 idiomas de la pauta: `es_es`, `es_mx`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `ru_ru`, `pl_pl`, `ja_jp`, `ko_kr`, `zh_cn` y `zh_tw`. Sin cambios de comportamiento.

## [0.0.0-beta.4] - 2026-12-23

### Added

- **Losas mixtas**: nuevo bloque `better_connections:mixed_slab` (sin ítem ni receta) que combina dos losas de materiales distintos en un mismo espacio, como las losas dobles vanilla. Cada mitad conserva su modelo, tintes, dureza, herramienta, sonido, partículas y drops propios, funciona también con losas de otros mods y se rompe por mitades. Portado desde NeoForge 26.1.2 (1.1.0). Compilado y revisado; sin probar en partida.

### Changed

- **Mod con contenido propio**: ahora registra un bloque, así que es obligatorio en cliente y servidor y, si se desinstala, las losas mixtas ya colocadas desaparecen del mundo.

### Change

- **Documentación**: las tablas «Available Versions» de la descripción y las wikis se sincronizan con lo publicado en CurseForge (NeoForge 26.1.2 es 1.0.0, no 1.0.1) y se añaden las líneas Forge y Fabric 1.20.1. Sin cambios en el JAR; no requiere subida.

### Fixed

- **Build de Forge**: eliminado `BetterConnectionsClient.java`, un entrypoint de cliente vacío con anotaciones
  de NeoForge (`net.neoforged…`, `@Mod(dist = Dist.CLIENT)`) que quedó del setup inicial y rompía la compilación.

## [0.0.0-beta.3] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.2] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.1] - 2026-10-27 (Forge)

### Feature

- **Port a Forge 1.21.1**: primera build de Forge para Minecraft 1.21.1 (Forge 52.1.16, Java 21), a partir de la rama `neoforge` de 1.21.1. Mismo comportamiento: Fences, Iron Bars y Walls se conectan entre sí y con los wall signs.
- **Técnico**: build con ForgeGradle 6 (`net.minecraftforge.gradle` [6.0.24,6.2)), metadata en `META-INF/mods.toml`, `@Mod` con `FMLJavaModLoadingContext` y los mismos 3 mixins; se elimina el import sin uso de `IBlockExtension` (NeoForge).
- **Licencia**: AGPL-3.0-only; el JAR incluye `LICENSE` y `NOTICE` en `META-INF/` (atribución a Lemonnik6484 / JX_Snack).
- **Nombre del JAR**: `better_connections-1.21.1-forge-52.1.16-0.0.0-beta.1.jar`.

## [0.0.0-beta.3]

### Changed

- NeoForge bumped 21.1.249 → 21.1.259. New branch `minecraft/1.21.1/neoforge-21.1.259/production`.
  No gameplay changes.
- CHANGELOG: las entradas anteriores ya no citan ficheros de documentación interna que no forman parte del código publicado.

## [0.0.0-beta.2] - 2026-09-10

Sin cambios funcionales: el comportamiento de conexión es idéntico al de `0.0.0-beta.1`.

### Change

- **Licencia**: el mod pasa de `All Rights Reserved` a **AGPL-3.0-only**, para cumplir con la
  licencia del original BetterWalls (declarada AGPL-3.0 en sus páginas de Modrinth y CurseForge).
  Añadidos `LICENSE` (texto completo AGPL-3.0) y `NOTICE` (atribución a Lemonnik6484 / JX_Snack,
  origen del port y discrepancia conocida con el fichero `LICENSE` de su GitHub). El JAR ahora
  incluye `LICENSE` y `NOTICE` en `META-INF/`; el metadato del mod declara `license = "AGPL-3.0-only"`.
- **`project_description.md`**: reescrita con el formato visual estándar de los mods SKD (cabecera
  con emoji + badges de shields.io, Overview a dos columnas con el logo de Codex, secciones
  Features / Mod Structure / Requirements / Available Versions / How to Use / Credits &amp; License,
  pie con el logo). Añadida la tabla *Available Versions* con las tres ramas (26.1.2, 26.2, 1.21.1).
- **Notas de versión de CurseForge**: eliminadas las de la línea 26.2 (`1.0.0`–`1.1.0`),
  que no pertenecen a la rama 1.21.1.
- Pendiente manual: alinear el campo de licencia del proyecto en la web de CurseForge a AGPLv3.

### JAR

- `better_connections-1.21.1-neoforge-21.1.249-0.0.0-beta.2.jar`


## [0.0.0-beta.1] - 2026-09-10

### Feature

- **Port a Minecraft 1.21.1 / NeoForge 21.1.249**: nueva rama `minecraft/1.21.1/neoforge-21.1.249/production`, partiendo de la 26.2 (`v1.1.0`).
- Misma funcionalidad que las versiones 26.1.2 / 26.2: las vallas, los muros y los barrotes de hierro se conectan entre sí y con carteles de pared / puertas de valla.
- Mixins sin cambios de lógica: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`.

### Change

- **Andamiaje de build para 1.21.1**: `gradle.properties` (`minecraft_version=1.21.1`, `neo_version=21.1.249`, `loader_version_range=[4,)`, mappings de Parchment `1.21.1 / 2024.11.17`); `build.gradle` toolchain de Java 21 y bloque `parchment`.
- **Plantilla `neoforge.mods.toml`**: añadidas las claves `modLoader="javafml"` y `loaderVersion` que FML 1.21.1 exige (la plantilla de 26.2 las omitía).
- **`better_connections.mixins.json`**: sin clave `refmap` — NeoForge 1.21.1 aplica los mixins con nombres oficiales sin refmap.
- **Documentación**: flujo de trabajo interno adaptado a la rama 1.21.1; README y descripción del proyecto con los nuevos requisitos.
- **Nombre de JAR**: `better_connections-1.21.1-neoforge-21.1.249-0.0.0-beta.1.jar`.

### Verificación

- `./gradlew.bat build` correcto.
- `./gradlew.bat runServer` arranca hasta `Done!` sin errores; log confirma los 3 mixins aplicados sobre `FenceBlock`, `IronBarsBlock` y `WallBlock`. Sin verificación visual in-game.

## [1.1.0] - 2026-08-19

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.45-beta a 26.2.0.57.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `better_connections-26.2-neoforge-26.2.0.57-1.1.0.jar`.
- **Documentación del workflow**: actualizada la documentación interna para reflejar la nueva rama de trabajo.

## [1.0.3] - 2026-08-18

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.37-beta a 26.2.0.45-beta.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `better_connections-26.2-neoforge-26.2.0.45-beta-1.0.3.jar`.
- **Documentación del workflow**: actualizada la documentación interna para reflejar la nueva rama de trabajo.

## [1.0.2] - 2026-08-12

### Change

- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `better_connections-26.2-neoforge-26.2.0.37-beta-1.0.2.jar` (se añade la versión de cargador/NeoForge al nombre del archivo). Empaquetado y documentación; sin cambios de funcionalidad.

## 1.0.0 — 2026-07-27

- Primer release estable para Minecraft 26.2 / NeoForge 26.2.0.32-beta
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`

## 0.0.0-beta.1 — 2026-07-27

- Port a Minecraft 26.2 / NeoForge 26.2.0.32-beta
- Misma funcionalidad que la versión 26.1.2
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`

## 1.0.0 — 2026-07-21

- Primer release estable
- Fences, Iron Bars y Walls se conectan entre sí
- Compatible con NeoForge 26.1.2.78+

## 0.0.0-beta.2 — 2026-07-21

- Soporte para NeoForge 26.1.2.78 en adelante

## 0.0.0-beta.1 — 2026-07-21

- Port desde BetterWalls (Fabric) a NeoForge 26.1.2
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`---

## [1.0.1] - 2026-08-05

### Change

- **Recompilado contra NeoForge `26.2.0.37-beta`**: bump de `neo_version` en `gradle.properties` (`26.2.0.32-beta` -> `26.2.0.37-beta`). Verificado con `runServer` (arranque sin errores).

## [angelog — Better Connections (NeoForge)

## 1.0.0 — 2026-07-27

- Primer release estable para Minecraft 26.2 / NeoForge 26.2.0.32-beta
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`

## 0.0.0-beta.1 — 2026-07-27

- Port a Minecraft 26.2 / NeoForge 26.2.0.32-beta
- Misma funcionalidad que la versión 26.1.2
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`

## 1.0.0 — 2026-07-21

- Primer release estable
- Fences, Iron Bars y Walls se conectan entre sí
- Compatible con NeoForge 26.1.2.78+

## 0.0.0-beta.2 — 2026-07-21

- Soporte para NeoForge 26.1.2.78 en adelante

## 0.0.0-beta.1 — 2026-07-21

- Port desde BetterWalls (Fabric) a NeoForge 26.1.2
- Fences, Iron Bars y Walls se conectan entre sí
- Mixins: `FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`
