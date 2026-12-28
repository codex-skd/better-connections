# Changelog — Better Connections

## [0.0.0-beta.1] - 2026-11-24 (Fabric)

### Feature

- **Port a Fabric 1.20.1 (Fabric Loader 0.19.5, Java 17)**: primera build de la línea 1.20.1, a partir de la rama de 1.21.1. Mismo comportamiento: Fences, Iron Bars y Walls se conectan entre sí y con los wall signs / fence gates.
- **Técnico**: los 3 mixins (`FenceBlockMixin`, `PaneBlockMixin`, `WallBlockMixin`) se remapean para el runtime de 1.20.1 (remapeo de Loom); Java 17.
- **Licencia**: AGPL-3.0-only; el JAR incluye `LICENSE` y `NOTICE` en `META-INF/`.

### Verification

- Compilación, arranque de servidor dedicado y prueba en partida correctos.
