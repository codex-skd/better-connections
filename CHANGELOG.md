# Changelog — Better Connections

## [Unreleased]

## [0.0.0-beta.4] - 2026-12-28

### Added

- **Idiomas**: el nombre de la losa mixta (visible en visores como Jade) se traduce a los 12 idiomas de la pauta: `es_es`, `es_mx`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `ru_ru`, `pl_pl`, `ja_jp`, `ko_kr`, `zh_cn` y `zh_tw`. Sin cambios de comportamiento.

## [0.0.0-beta.3] - 2026-12-23

### Added

- **Losas mixtas**: nuevo bloque `better_connections:mixed_slab` (sin ítem ni receta) que combina dos losas de materiales distintos en un mismo espacio, como las losas dobles vanilla. Cada mitad conserva su modelo, tintes, dureza, herramienta, sonido, partículas y drops propios, funciona también con losas de otros mods y se rompe por mitades. Portado desde NeoForge 26.1.2 (1.1.0). Compilado y revisado; sin probar en partida.

### Changed

- **Mod con contenido propio**: ahora registra un bloque, así que es obligatorio en cliente y servidor y, si se desinstala, las losas mixtas ya colocadas desaparecen del mundo.

## [0.0.0-beta.2] - 2026-12-23 (Forge 1.19.2)

### Fix

- **Cierre al arrancar**: `better_connections.mixins.json` no declaraba el refmap, así que fuera del entorno de desarrollo los mixins no encontraban sus métodos (`No refMap loaded`) y el juego se cerraba durante la carga. Se añade `"refmap": "better_connections.refmap.json"` (fallo visto en el log del modpack "(Update) SKD - Solo Leveling Pack").

### Verification

- Compilación y revisión del JAR (refmap incluido y declarado). Sin probar en juego.

## [0.0.0-beta.1] - 2026-12-21 (Forge 1.19.2)

### Feature

- **Port a Forge 1.19.2 (Forge 43.2.3, Java 17)**: primera build de la línea 1.19.2, a partir de la línea Forge 1.20.1. Mismo comportamiento: Fences, Iron Bars y Walls se conectan entre sí y con los wall signs / fence gates.
- **Técnico**: Parchment 2022.11.27, `pack_format` 9; mixins sin cambios (refmap SRG). Verificado solo por compilación.

## [0.0.0-beta.1] - 2026-11-24 (Forge)

### Feature

- **Port a Forge 1.20.1 (Forge 47.4.23, Java 17)**: primera build de la línea 1.20.1, a partir de la rama de 1.21.1. Mismo comportamiento: Fences, Iron Bars y Walls se conectan entre sí y con los wall signs / fence gates.
- **Técnico**: los 3 mixins (`FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`) se remapean para el runtime de 1.20.1 (annotation processor + refmap); Java 17.
- **Licencia**: AGPL-3.0-only; el JAR incluye `LICENSE` y `NOTICE` en `META-INF/`.

### Verification

- Compilación, arranque de servidor dedicado y prueba en partida correctos.
