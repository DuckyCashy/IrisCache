# Platform and version layout

IrisCache maintains separate Gradle build projects for Fabric, Quilt, and NeoForge. Each loader has its own metadata and packaged artifact. The Quilt projects use Quilt Loader metadata and share the matching Fabric-version Java sources so the implementations do not drift apart.

## Version coverage

- Minecraft 1.21.11
- Minecraft 26.1.2, 26.2, 26.3, and 26.4

Minecraft 1.21.1–1.21.10 are intentionally out of scope.

## Build projects

| Loader | Version | Build project / artifact |
| --- | --- | --- |
| Fabric | 1.21.11 | `platforms/fabric/1.21.11` |
| Fabric | 26.1.2–26.4 | `platforms/fabric/<version>` |
| Quilt | 1.21.11 | `platforms/quilt/1.21.11` |
| Quilt | 26.1.2–26.4 | `platforms/quilt/<version>` |
| NeoForge | 1.21.11 | `platforms/neoforge/1.21.11` |
| NeoForge | 26.1.2–26.4 | `platforms/neoforge/<version>` |

## Quilt implementation

Every Quilt target has its own `build.gradle`, `gradle.properties`, `settings.gradle`, and `quilt.mod.json`. The metadata declares the Quilt Loader dependency, Minecraft/Java/Iris constraints, the client entrypoint, and the Mixin configuration. The build packages Quilt metadata and excludes Fabric metadata.

The Quilt projects reuse the matching Fabric version's Java sources and resources, but produce separate Quilt artifacts. They do not depend on QSL or QFAPI. The 26.x targets use the matching Fabric API release, as recommended by Quilt for newer Minecraft versions.

Minecraft 26.4 remains experimental because Quilt Loader support is prerelease. CI compiles each Quilt target, but live-game validation under Quilt is still required before claiming runtime verification.

## Adding a build target

1. Verify the exact Quilt Loader release and matching Iris/Fabric API artifacts.
2. Add a real Quilt Gradle project with a version-specific `quilt.mod.json`.
3. Reuse only source code that is compatible with that Minecraft version.
4. Add the project to both the local and CI build matrices.
5. Build and launch it; only then update the compatibility status.
