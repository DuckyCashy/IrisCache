# Platform builds

Each loader/version line has an independent Gradle project. All projects compile the loader-neutral runtime from the repository root; loader entrypoints and Minecraft-specific integrations stay isolated.

| Target | Build project | State |
| --- | --- | --- |
| Fabric 1.21.1 | Repository root | Existing development baseline |
| NeoForge 1.21.1 | `neoforge/1.21.1` | Initial loader adapter added; build not yet verified |
| Quilt 1.21.1 | Fabric-compatible artifact | Compatibility path documented; runtime testing still required |
| Fabric 26.4.x | `fabric/26.4` | Dedicated Java 25 / Loom 1.19 build profile added; build not yet verified |
| NeoForge 26.1.2 | `neoforge/26.1.2` | Dedicated build profile added; build not yet verified |
| NeoForge 26.2 | `neoforge/26.2` | Dedicated build profile added; build not yet verified |
| NeoForge 26.3 | `neoforge/26.3` | Dedicated build profile added; build not yet verified |
| NeoForge 26.4.x | `neoforge/26.4` | Dedicated Java 25 / ModDevGradle build profile added; build not yet verified |
| Quilt 26.4.x | — | Waiting for a compatible Iris + Quilt release to validate |

## Expanding the range

The requested support range is Minecraft 1.21.1 through 26.4. The first milestone establishes both ends of the range and separates the incompatible toolchains. Next, add version profiles for the intervening 1.21.x and 26.x releases, only where matching Iris artifacts exist and the build can be validated.

Do not change the 1.21.1 toolchain in place to target 26.x. Minecraft 26.x uses Java 25, an unobfuscated game, a different Fabric Loom plugin mode, and substantial rendering changes.

## Important limitation

These build targets currently initialize the shared disk cache only. The Iris shader compile/link hook and backend-specific binary restore path are still missing. A successful loader build does not mean shader compilation is being cached yet.
