# Platform and version layout

IrisCache maintains separate implementation projects for Fabric and NeoForge. Quilt is supported through the matching Fabric artifact because Quilt Loader is compatible with Fabric mods; a duplicate Quilt source tree or JAR would add maintenance without changing the mod implementation.

## Version coverage

- Minecraft 1.21.11
- Minecraft 26.1.2, 26.2, 26.3, and 26.4

Minecraft 1.21.1–1.21.10 are intentionally out of scope.

## Build projects

| Loader | Version | Build project / artifact |
| --- | --- | --- |
| Fabric | 1.21.11 | `platforms/fabric/1.21.11` |
| Fabric | 26.1.2–26.4 | `platforms/fabric/<version>` |
| Quilt | 1.21.11, 26.1.2–26.3 | Uses the matching Fabric artifact |
| Quilt | 26.4 | Experimental; Quilt Loader prerelease only, uses Fabric artifact |
| NeoForge | 1.21.11 | `platforms/neoforge/1.21.11` |
| NeoForge | 26.1.2–26.4 | `platforms/neoforge/<version>` |

## Quilt dependencies

Quilt users should install Quilt Loader, the matching Fabric API, and Iris. Do not use QFAPI/QSL for the newer Minecraft targets: those Quilt libraries have been retired for new Minecraft releases. Use the newest Quilt Loader release compatible with the selected Minecraft version and the Fabric Loader minimum declared by IrisCache.

The Fabric projects are the canonical build artifacts for both Fabric and Quilt. The CI build matrix compiles each artifact once. Quilt runtime compatibility must still be checked in a real Quilt instance before it is marked fully runtime-tested.

## Adding a build target

1. Verify the exact loader release and matching Iris artifact.
2. Create or reuse the appropriate canonical Gradle project.
3. Port the shader-cache integration against that exact Iris source/API.
4. Add new build projects to local and CI build matrices only when they are genuinely distinct.
5. Build and launch it; only then update the compatibility status.
