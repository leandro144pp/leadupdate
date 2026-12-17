# Lead Update Backport (Forge 1.12.2) - variante con Mixin

Todo lo de la version base (receta de 5 hilos, tijeras, atar mobs entre si) MAS:
- La rienda se rompe a **12 bloques** en vez de 10 (Mixin en `EntityCreature.updateLeashedState`).

## Requisitos
- Forge 1.12.2 (14.23.5.2860)
- **MixinBooter** (CleanroomMC) en la carpeta `mods` (el mod lo exige: `required-after:mixinbooter`)

## Compilar
**En GitHub (sin instalar nada):** sube estos archivos a un repositorio; la pestana *Actions*
compila solo (`.github/workflows/build.yml`) y deja el jar en el artefacto `leadupdate-jar`.

**En tu PC:** JDK 8 + Gradle 4.9, y en esta carpeta:
1. `gradle setupDecompWorkspace`
2. `gradle build` -> `build/libs/leadupdate-1.12.2-mixin-1.1.0.jar`

## Probar
Los mixins se registran con el atributo `MixinConfigs` del manifest del jar, asi que
**no se aplican con `gradlew runClient`** (ahi las clases no estan en un jar).
Prueba asi:
1. Instala Forge 1.12.2 en un launcher normal.
2. Copia a su carpeta `mods`: el jar de este mod y el jar de MixinBooter.
3. Ata una vaca y alejate: la rienda debe aguantar hasta ~12 bloques (antes se rompia a 10).
4. Revisa `logs/mixinbooter.log` y `logs/latest.log` buscando "leadupdate" o "MixinEntityCreature".
   Si hay un aviso de que no se encontraron las constantes (expect = 2), mandame el log.

## Notas tecnicas
- Sin refmap: el mixin usa `remap = false` y da el nombre MCP y el SRG del metodo.
- `compileJava` lleva `-proc:none` para que no corra el annotation processor de Mixin.
