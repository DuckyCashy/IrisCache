# Compatibility matrix

IrisCache's maintained development targets begin at Minecraft **1.21.11**. Minecraft **1.21.1–1.21.10 are intentionally not targeted**; their former placeholder folders and 1.21.1 build profiles have been removed.

## Loader compatibility

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.11 | Gradle project; CI build | Uses matching Fabric JAR | Gradle project; CI build |
| 26.1.2 | Gradle project; CI build | Uses matching Fabric JAR | Gradle project; CI build |
| 26.2 | Gradle project; CI build | Uses matching Fabric JAR | Gradle project; CI build |
| 26.3 | Gradle project; CI build | Uses matching Fabric JAR | Gradle project; CI build |
| 26.4 | Gradle project; CI build | Experimental; Quilt Loader prerelease | Gradle project; CI build |

## Quilt installation notes

Quilt Loader is compatible with Fabric mods, so IrisCache does not need a forked Quilt source set or a second JAR. Use the exact Fabric JAR for the matching Minecraft version.

For Quilt instances:
- Install a Quilt Loader version that supports the Minecraft version and satisfies the Fabric Loader version requirement in the mod metadata.
- Install the matching **Fabric API** and Iris releases.
- Do not install QFAPI/QSL for these newer versions. Quilt retired QFAPI and QSL for new Minecraft releases; Fabric API is the compatibility library to use.
- Minecraft 26.4 is marked experimental here because the available Quilt Loader support is prerelease, not a stable Quilt 26.4 release.

The Fabric project builds remain the canonical compilation checks for Quilt-compatible artifacts. A successful Fabric build does not by itself count as a live Quilt runtime test.

## Build validation

Every Fabric and NeoForge project listed above is included in `.github/workflows/platform-builds.yml` and `scripts/build-all.ps1`. CI verifies compilation and packaging; it does not by itself prove runtime correctness. Quilt reuses the Fabric artifacts and is not duplicated in the Gradle build matrix.

## Runtime support rule

A target becomes fully supported only after all of the following pass for that exact Minecraft + loader combination:

- Dependency resolution and a clean Gradle build.
- Game launch with the matching Iris version.
- Cache creation, read, invalidation, cleanup, and clear operations.
- Shader reload and shader-pack switching.
- Backend mismatch safely falls back to normal compilation.
- No rendering regression or crash in the tested graphics backend.

For Quilt, the same runtime checks must be performed under Quilt Loader; Fabric CI is not a substitute for that test.

## Existing shader-cache integrations

- 1.21.11 uses the legacy Iris program-builder path.
- 26.1.2 and 26.2 use the legacy program-builder path.
- 26.3 and 26.4 use the newer Iris shader-binding path, with Vulkan pipeline-cache persistence hooks.

A cache hit on the legacy path can skip program linking but does not skip shader-object compilation. The newer path is intended to restore cached shader/program data earlier. Both paths require live-game validation.

## Porting rule

Do not add a Minecraft version to the build matrix until its Gradle project, loader metadata, dependencies, and version-specific Iris integration are implemented and verified.
