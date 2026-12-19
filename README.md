# SmartHome Appliances

Wireless switches, lamps, LED panels and smooth LED panels. Crouch and use the smart screwdriver on a switch, then on a light to link or unlink it. Hold the selected screwdriver to see the connections. Use the switch normally to toggle its lights; use the screwdriver in the air to clear its target.

## Build and run

Launch the wrapper with **JDK 25** and install the Java 17 and 21 toolchains. The launcher is not the game's runtime. Stonecutter 0.10.1 uses the same two game versions in `core`, `fabric` and `forge`. The `forge` tree selects separate ModDevGradle scripts, not a Forge compatibility layer on 1.21.1.

| Game | Java | Loader | Gradle project | Production task |
| --- | --- | --- | --- | --- |
| 1.20.1 | 17 | Fabric | `:fabric:1.20.1` | `remapJar` |
| 1.20.1 | 17 | Forge | `:forge:1.20.1` | `reobfJar` |
| 1.21.1 | 21 | Fabric | `:fabric:1.21.1` | `remapJar` |
| 1.21.1 | 21 | NeoForge | `:forge:1.21.1` | `jar` |

```sh
./gradlew --no-daemon projects tasks --all
./gradlew --no-daemon build
python3 scripts/check-jars.py  # Python 3.11+, standard library
```

Use the non-sources JAR under `projects/<part>/versions/<game>/build/libs/`. The NeoForge artifact retains the `forge` part in its name. Do not distribute `devlibs` or the common JAR as a loader mod. Broccolium is bundled; install Fabric API and Fabric Language Kotlin on Fabric, or the matching Kotlin for Forge build on Forge/NeoForge. REI and JEI are development aids. Building does not publish. GitHub and Modrinth selectors use the production tasks above; there is no configured CurseForge project.

Edit shared files in `projects/<part>/src`, not `build/generated/stonecutter`. Use a node's `versions/<game>/src` for an API-specific file. Switch and compile in separate invocations; restore the canonical **1.20.1** selection before committing.

```sh
./gradlew --no-daemon 'Set active project to 1.21.1'
./gradlew --no-daemon build
./gradlew --no-daemon 'Reset active project'
./gradlew --no-daemon build
```

Run `./gradlew --no-daemon runData` to regenerate the four packs for comparison under each loader node's `build/datagen`. Keep common models and translations in `projects/core/src/generated/resources`, matching data in the version's core `src/generated/resources`, and loader-specific ingredients or tags in the loader node. Review and copy changes to those inputs; never commit the datagen cache. In particular, 1.20.1 uses `recipes`, `BlockStateTag` and the `colored` serializer, while 1.21.1 uses `recipe` and block-state components.

## Test a node

The JAR check verifies loader metadata, bundled dependencies, classes, light tags and all 99 recipes per node. There are no pre-existing unit, integration or GameTest suites. `NO-SOURCE` is not a test pass.

Use two terminals with the same project prefix from the table, e.g. `./gradlew --no-daemon :forge:1.21.1:runServer` and `./gradlew --no-daemon :forge:1.21.1:runClient`. Use a disposable world, follow the server's EULA prompt and join locally. Repeat for all four nodes:

1. Place a switch, a colored lamp and both panel styles. Check colors, models, the creative tab and the panel conversion recipes.
2. Link the lamp as described above. Check the switch and lamp outlines, use the switch, and verify the server's lamp state and `/data get block <x> <y> <z> connectedBlocks` on the switch.
3. Save and reload, check the selection and links, then unlink. The server list and lamp outline must clear; the switch remains selected. The switch stores a list of three-integer arrays; the screwdriver's `targetBlock` lives in legacy NBT or modern custom data. Back up existing worlds; this is not a cross-version world converter.
