<p align="center">
  <img src="assets/iriscache-banner.svg" alt="IrisCache — Persistent Shader Cache Infrastructure" width="100%">
</p>

<p align="center">
  <strong>Persistent shader-cache infrastructure for Iris.</strong><br>
  Built to make repeated shader loading smarter by reusing compatible cached program data.
</p>

<p align="center">
  <a href="https://github.com/DuckyCashy/IrisCache/actions"><img src="https://github.com/DuckyCashy/IrisCache/actions/workflows/build.yml/badge.svg" alt="Fabric build"></a>
  <a href="https://github.com/DuckyCashy/IrisCache/actions/workflows/platform-builds.yml"><img src="https://github.com/DuckyCashy/IrisCache/actions/workflows/platform-builds.yml/badge.svg" alt="Platform builds"></a>
  <img src="https://img.shields.io/badge/status-experimental-orange" alt="Experimental">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1--26.4-5b8cdb" alt="Minecraft target">
  <img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License">
</p>

---

## What is IrisCache?

IrisCache is an experimental project exploring persistent, on-disk storage for compiled shader-program data used by [Iris](https://modrinth.com/mod/iris). The goal is to reduce repeated shader compilation work across game launches and shader reloads.

**Important:** the cache storage engine and runtime infrastructure exist, but the connection to Iris's real shader compilation/link pipeline is not complete. Current builds should not be expected to reduce shader loading times yet. This project is actively being developed.

## Compatibility targets

The long-term target is Minecraft **1.21.1 through 26.4**, across:

- Fabric
- Quilt
- NeoForge

These are development targets, not a promise that every loader/version combination is currently available or tested. Check the [compatibility matrix](docs/COMPATIBILITY_MATRIX.md) for the honest per-platform status. A combination is only considered supported after its build and in-game tests pass.

## Planned features

- Persistent cache entries for compatible compiled shader programs.
- Cache keys that account for shader source, shader pack, Iris/Minecraft version, graphics backend, GPU, and driver.
- Automatic expiration of entries after a configurable period of inactivity.
- Maximum cache size with least-recently-used cleanup.
- Manual cache cleanup and clear controls.
- Settings through Mod Menu, with a Sodium Options integration planned.
- Shared cache engine with separate loader-specific adapters.

## How the cache is designed

- **Environment-aware keys:** cache entries are tied to the shader source and graphics environment that produced them.
- **Safe writes:** files are written atomically to avoid leaving partial entries after a crash.
- **Automatic cleanup:** old entries can expire, and the cache can enforce a size limit.
- **Backend isolation:** graphics program binaries are not assumed to be portable between GPUs, drivers, OpenGL, and Vulkan.

Iris 1.12+ includes major Vulkan work. OpenGL program-binary caching and Vulkan pipeline caching are different problems; IrisCache must integrate with the appropriate backend rather than treating them as interchangeable.

## Configuration

The generated `config/iriscache.properties` file currently uses these settings:

```properties
cache.enabled=true
cache.automaticCleanup=true
cache.expirationDays=30
cache.maxSizeMb=2048
```

Set `cache.expirationDays=0` to disable age-based expiration.

## Building from source

The repository contains independent Gradle projects for different loader/version targets. Use the JDK and Gradle version specified by the corresponding project and [CI workflow](.github/workflows/platform-builds.yml).

| Project | Minecraft | Loader |
|---|---:|---|
| Root project | 1.21.1 | Fabric |
| `platforms/neoforge/1.21.1` | 1.21.1 | NeoForge |
| `platforms/fabric/26.4` | 26.4 | Fabric |
| `platforms/neoforge/26.4` | 26.4 | NeoForge |

Other versions in the 1.21.1–26.4 range are being ported and validated separately. Quilt compatibility is being investigated through its Fabric compatibility layer; it is not yet a verified standalone build target.

## Reporting issues

When reporting a bug, include:

- Minecraft version and mod loader.
- Iris, Sodium, and shader-pack versions.
- GPU model and graphics driver version.
- Whether the issue happens on OpenGL or Vulkan, if applicable.
- The relevant part of `latest.log`.

Please do not report an untested version combination as officially supported.

## Project status

IrisCache is **experimental and not feature-complete**. The current work focuses on reliable multi-loader builds and the cache foundation. The main performance feature—saving and restoring real Iris shader program data—still needs implementation and testing.

## License

Licensed under the [MIT License](LICENSE).
