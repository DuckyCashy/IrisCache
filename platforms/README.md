# Platform and version layout

IrisCache tracks three loader families independently: Fabric, Quilt, and NeoForge.

## Version coverage

The requested directory matrix is:

- Minecraft 1.21.1 through 1.21.11 (each release has its own profile).
- Minecraft 26.1.2, 26.2, 26.3, and 26.4.

Each loader has a version directory under platforms/<loader>/<minecraft-version>/. The root project remains the canonical Fabric 1.21.1 Gradle build for now; platforms/fabric/1.21.1/ documents that mapping and does not duplicate the root source tree.

## Build status is separate from folder presence

A version directory is not automatically a working build. The individual profile README states whether a real Gradle project exists or whether the version still needs a dependency/API port. Only targets with a real Gradle project are included in the local build script and CI matrix.

| Target | Build project |
| --- | --- |
| Fabric 1.21.1 | Repository root |
| NeoForge 1.21.1 | platforms/neoforge/1.21.1 |
| Fabric 26.1.2–26.4 | platforms/fabric/<version> |
| NeoForge 26.1.2–26.4 | platforms/neoforge/<version> |

Quilt and the intervening 1.21.x releases are tracked but are not claimed as buildable until their exact loader/Iris dependencies and source integrations are implemented and validated.

## Adding a build target

1. Verify the exact loader release and matching Iris artifact.
2. Create a complete Gradle project with its own metadata and mixin configuration.
3. Port the shader-cache integration against that exact Iris source/API.
4. Add it to local and CI build matrices.
5. Build and launch it; only then update the compatibility status.
