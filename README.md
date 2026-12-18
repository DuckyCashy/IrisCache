<p align="center">
  <img src="assets/iriscache-banner.png" alt="IrisCache — Persistent Shader Cache" width="100%">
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

**Important:** the cache storage engine and runtime infrastructure exist, but the connection to Iris's real shader compilation/link pipeline is not complete. Current builds should not be expected to reduce shader loading times yet.

## Compatibility targets

The long-term target is Minecraft **1.21.1 through 26.4**, across Fabric, Quilt, and NeoForge. These are development targets, not a promise that every loader/version combination is currently available or tested. Check [docs/COMPATIBILITY_MATRIX.md](docs/COMPATIBILITY_MATRIX.md) for the per-platform status.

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

OpenGL program-binary caching and Vulkan pipeline caching are different problems. They must be integrated with the correct Iris backend rather than treated as interchangeable.

## Configuration

The generated `config/iriscache.properties` file currently uses:

```properties
cache.enabled=true
cache.automaticCleanup=true
cache.expirationDays=30
cache.maxSizeMb=2048
```

Set `cache.expirationDays=0` to disable age-based expiration.

## Building and running from Windows

Install the JDK required by the target and a compatible Gradle installation. The root project uses Java 21 and Gradle 8.14.3. Newer Minecraft projects use Java 25 and their versions are listed in [platform-builds.yml](.github/workflows/platform-builds.yml).

| Script | Purpose |
|---|---|
| `build.bat` | Build the root Fabric 1.21.1 project |
| `run-client.bat` | Launch the root Fabric development client |
| `clean.bat` | Clean the root project |
| `scripts/build-all.bat` | Build every configured loader/version project |
| `scripts/run-fabric-1.21.1.bat` | Launch Fabric 1.21.1 |
| `scripts/run-fabric-26.4.bat` | Launch Fabric 26.4 |
| `scripts/run-neoforge-26.4.bat` | Launch NeoForge 26.4 |

For multi-target builds, set `JAVA_HOME_21` and `JAVA_HOME_25` to the corresponding JDK installation directories before running `scripts/build-all.bat`. Scripts use a project-local `gradlew.bat` if one is present; otherwise they use the installed `gradle` command.

## Reporting issues

Include the Minecraft version and loader, Iris/Sodium/shader-pack versions, GPU and driver, graphics backend, and the relevant part of `latest.log`.

## Project status

IrisCache is **experimental and not feature-complete**. The main performance feature—saving and restoring real Iris shader program data—still needs implementation and in-game validation. A successful Gradle build does not mean the shader cache is active.

## License

Licensed under the [MIT License](LICENSE).
