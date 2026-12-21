# Compatibility matrix

IrisCache's maintained development targets begin at Minecraft **1.21.11**. Minecraft **1.21.1–1.21.10 are intentionally not targeted**; their former placeholder folders and 1.21.1 build profiles have been removed.

## Loader compatibility

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.11 | Gradle project; CI build | Dedicated Quilt project; Iris 1.10.6; CI build | Gradle project; CI build |
| 26.1.2 | Gradle project; CI build | Not targeted: no matching Iris Quilt release | Gradle project; CI build |
| 26.2 | Gradle project; CI build | Not targeted: no matching Iris Quilt release | Gradle project; CI build |
| 26.3 | Gradle project; CI build | Not targeted: no matching Iris Quilt release | Gradle project; CI build |
| 26.4 | Gradle project; CI build | Not targeted: no matching Iris Quilt release | Gradle project; CI build |

## Quilt implementation

The supported Quilt target is Minecraft 1.21.11. Its project packages a real `quilt.mod.json`, declares Quilt Loader and the client entrypoint, uses Iris 1.10.6 (the latest 1.21.11 release explicitly tagged for Quilt), and packages the matching Mixin configuration. Fabric metadata is excluded from the Quilt artifact. Quilt 26.x projects are not part of the release or CI matrix because the matching Iris 26.x releases are not tagged for Quilt.

The Quilt 1.21.11 build reuses the matching Fabric/common Java sources and resources to avoid maintaining two copies of the implementation. It produces a separate Quilt artifact and is built independently in CI and by `scripts/build-all.bat`.

Quilt Loader provides the Fabric compatibility APIs used by IrisCache. 

Minecraft 26.4 remains experimental because the available Quilt Loader line is prerelease. A CI build confirms compilation and packaging, not runtime behavior.

## Build validation

Every Fabric, Quilt, and NeoForge project listed above is included in `.github/workflows/platform-builds.yml` and `scripts/build-all.ps1`. CI verifies compilation and packaging; it does not by itself prove runtime correctness.

## Runtime support rule

A target becomes fully supported only after all of the following pass for that exact Minecraft + loader combination:

- Dependency resolution and a clean Gradle build.
- Game launch with the matching Iris version.
- Cache creation, read, invalidation, cleanup, and clear operations.
- Shader reload and shader-pack switching.
- Backend mismatch safely falls back to normal compilation.
- No rendering regression or crash in the tested graphics backend.

For Quilt, these checks must be performed under Quilt Loader itself; a Fabric runtime test is not a substitute.

## Existing shader-cache integrations

- 1.21.11 uses the legacy Iris program-builder path.
- 26.1.2 and 26.2 use the legacy program-builder path.
- 26.3 and 26.4 use the newer Iris shader-binding path, with Vulkan pipeline-cache persistence hooks.

A cache hit on the legacy path can skip program linking but does not skip shader-object compilation. The newer path is intended to restore cached shader/program data earlier. Both paths require live-game validation.

## Porting rule

Do not add a Minecraft version to the build matrix until its Gradle project, loader metadata, dependencies, and version-specific Iris integration are implemented and verified.
