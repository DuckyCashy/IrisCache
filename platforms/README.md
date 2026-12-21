# Platform and version layout

IrisCache maintains separate Gradle build projects for Fabric, Quilt, and NeoForge. Each loader has its own metadata and packaged artifact. The supported Quilt project uses Quilt Loader metadata and shares the matching Fabric/common Java sources so the implementations do not drift apart.

## Version coverage

- Minecraft 1.21.11 on Fabric, Quilt, and NeoForge
- Minecraft 26.1.2, 26.2, 26.3, and 26.4 on Fabric and NeoForge

Minecraft 1.21.1–1.21.10 are intentionally out of scope.

## Build projects

| Loader | Version | Build project / artifact |
| --- | --- | --- |
| Fabric | 1.21.11 | `platforms/fabric/1.21.11` |
| Fabric | 26.1.2–26.4 | `platforms/fabric/<version>` |
| Quilt | 1.21.11 | `platforms/quilt/1.21.11` |
| Quilt | 26.1.2–26.4 | Not targeted; no matching Iris Quilt releases |
| NeoForge | 1.21.11 | `platforms/neoforge/1.21.11` |
| NeoForge | 26.1.2–26.4 | `platforms/neoforge/<version>` |

## Quilt implementation

The supported Quilt target is 1.21.11. Its metadata declares Quilt Loader, Minecraft/Java constraints, Iris 1.10.6, the client entrypoint, and the Mixin configuration. The build packages Quilt metadata and excludes Fabric metadata.

The Quilt 1.21.11 project reuses the matching Fabric/common Java sources and resources, but produces a separate Quilt artifact. Iris 1.10.6 is used because it is the latest 1.21.11 Iris release explicitly tagged for Quilt. Quilt 26.x is not included in CI or release builds until Iris publishes compatible Quilt releases.

## Adding a build target

1. Verify the exact Quilt Loader release and matching Iris/Fabric API artifacts.
2. Add a real Quilt Gradle project with a version-specific `quilt.mod.json`.
3. Reuse only source code that is compatible with that Minecraft version.
4. Add the project to both the local and CI build matrices.
5. Build and launch it; only then update the compatibility status.
