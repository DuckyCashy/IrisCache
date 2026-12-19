# Compatibility matrix

This matrix separates **directory coverage**, **build configuration**, and **runtime support**. A folder existing does not mean the loader/version combination is implemented.

## Requested version matrix

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.1 | Root Gradle project; game test pending | Scaffold; Quilt/Iris artifact and port unverified | Gradle project exists; game test pending |
| 1.21.2 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.3 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.4 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.5 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.6 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.7 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.8 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.9 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.10 | Scaffold; version-specific port required | Scaffold; Quilt/Iris artifact and port unverified | Scaffold; version-specific port required |
| 1.21.11 | Scaffold; version-specific port required | Gradle project + Quilt metadata; build/runtime validation pending | Scaffold; version-specific port required |
| 26.1.2 | Gradle project exists; game test pending | Scaffold; Quilt/Iris artifact and port unverified | Gradle project exists; game test pending |
| 26.2 | Gradle project exists; game test pending | Scaffold; Quilt/Iris artifact and port unverified | Gradle project exists; game test pending |
| 26.3 | Gradle project exists; game test pending | Gradle project + Quilt metadata; build/runtime validation pending | Gradle project exists; game test pending |
| 26.4 | Gradle project exists; game test pending | Gradle project + Quilt metadata; build/runtime validation pending | Gradle project exists; game test pending |

## Buildable project inventory

These targets currently have Gradle projects and are included in the build matrix:

- Fabric 1.21.1 (repository root).
- NeoForge 1.21.1.
- Fabric 26.1.2, 26.2, 26.3, and 26.4.
- NeoForge 26.1.2, 26.2, 26.3, and 26.4.
- Quilt 1.21.11, 26.3, and 26.4.

All other cells above are tracking scaffolds. They are not buildable, do not produce JARs, and are not supported yet. The new Quilt projects are real build targets, but their CI and in-game runtime behavior still need verification; do not call them supported until the runtime checklist passes.

## Runtime support rule

A cell becomes **supported** only after all of the following pass for that exact Minecraft + loader combination:

- Dependency resolution and a clean Gradle build.
- Game launch with the matching Iris version.
- Game launch without Iris, where Iris is optional or absent.
- Cache creation, read, invalidation, cleanup, and clear operations.
- Shader reload and shader-pack switching.
- Backend mismatch safely falls back to normal compilation.
- No rendering regression or crash in the tested graphics backend.

## Existing shader-cache integrations

The existing project profiles contain version-specific Iris hooks:

- 1.21.1, 26.1.2, and 26.2 use the legacy program builder path. A cache hit can skip linking, but shader compilation still happens first.
- 26.3 and 26.4 use the newer Iris 1.12 OpenGL path, with Vulkan pipeline-cache persistence hooks. A cache hit is intended to skip shader compilation and linking.
- These integrations still require live-game validation before any target can be called fully supported.

## Porting rule

Do not copy a Mixin from one Minecraft/Iris version into another profile solely because the class names look similar. Confirm the exact Iris source, method descriptors, mappings, loader metadata, and toolchain first. Add a target to local/CI builds only when a complete Gradle project exists.
