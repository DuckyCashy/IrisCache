# Quilt builds

IrisCache has dedicated Quilt build projects for every maintained Minecraft target. Each project produces a Quilt Loader JAR with a real `quilt.mod.json`, a Quilt Loader dependency, a client entrypoint, and the version-matched Iris/Fabric API dependencies.

## Supported targets

| Minecraft | Project | Java |
| --- | --- | --- |
| 1.21.11 | `platforms/quilt/1.21.11` | 21 |
| 26.1.2 | `platforms/quilt/26.1.2` | 25 |
| 26.2 | `platforms/quilt/26.2` | 25 |
| 26.3 | `platforms/quilt/26.3` | 25 |
| 26.4 | `platforms/quilt/26.4` | 25 |

The Quilt projects compile the matching version-specific IrisCache sources from `platforms/fabric/<version>` and the shared sources. This keeps the loader metadata and build outputs independent without maintaining duplicate Java implementations.

## Build

From the repository root on Windows:

```powershell
.\scripts\build-all.bat
```

To build one target:

```powershell
cd platforms/quilt/26.4
gradle build --no-daemon
```

Use JDK 21 for Minecraft 1.21.11 and JDK 25 for 26.x. The build script downloads the required Gradle distributions on first use.

## Runtime dependencies

- Quilt Loader 0.31.0-beta.6 or newer.
- The matching Iris release listed in each `quilt.mod.json`.
- For Minecraft 26.x, the matching Fabric API release. QSL and QFAPI are not used; Quilt discontinued them for newer Minecraft versions.

Minecraft 26.4 remains experimental because the available Quilt Loader line is prerelease. A successful Gradle build confirms compilation and packaging, not a live-game test. Before calling a target runtime-verified, launch it with the exact Quilt Loader, Iris, Fabric API, graphics backend, and shader pack and test cache creation, reuse, invalidation, and fallback behavior.

## Build tooling

The Quilt projects use the current Fabric Loom line for these Minecraft versions while producing Quilt-native metadata and depending on Quilt Loader. This keeps the 26.x projects aligned with the current Minecraft/Loom toolchain instead of pinning them to an older Quilt Loom release.
