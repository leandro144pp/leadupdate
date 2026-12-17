# Lead Update Backport (Forge 1.12.2) - variante con Mixin

- Receta de la rienda con 5 hilos, cortar con tijeras, atar mobs entre si.
- La rienda se rompe a **12 bloques** en vez de 10 (Mixin en `EntityCreature.updateLeashedState`).

## Requisitos para jugar
- Forge 1.12.2
- **MixinBooter** en la carpeta `mods` (el mod lo exige: `required-after:mixinbooter`)

## Compilar
Se compila solo en GitHub (pestana *Actions*, flujo "Compilar mod"). El jar queda en el
artefacto `leadupdate-jar`. Usa el que NO termina en `-dev`.
Proyecto basado en la plantilla CleanroomMC/TemplateDevEnv (RetroFuturaGradle).
