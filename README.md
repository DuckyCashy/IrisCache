<p align="center">
  <img src="assets/iriscache-banner.png" alt="IrisCache — Persistent Shader Cache" width="100%">
</p>

<p align="center">
  <strong>Persistent shader-cache infrastructure for Iris.</strong><br>
  Built to make repeated shader loading smarter by reusing compatible cached program data.
</p>

<p align="center">
  <a href="https://github.com/DuckyCashy/IrisCache/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/DuckyCashy/IrisCache/build.yml?branch=main&label=Fabric%20build&logo=githubactions&logoColor=white" alt="Fabric build"></a>
  <a href="https://github.com/DuckyCashy/IrisCache/actions/workflows/platform-builds.yml"><img src="https://img.shields.io/github/actions/workflow/status/DuckyCashy/IrisCache/platform-builds.yml?branch=main&label=Platform%20builds&logo=githubactions&logoColor=white" alt="Platform builds"></a>
  <a href="https://github.com/DuckyCashy/IrisCache"><img src="https://img.shields.io/github/license/DuckyCashy/IrisCache?label=License" alt="License"></a>
  <img src="https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-8A2BE2" alt="Fabric and NeoForge">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1--26.4-5b8cdb" alt="Minecraft versions">
</p>

---

## What is IrisCache?

IrisCache is an experimental project exploring persistent, on-disk storage for compiled shader-program data used by [Iris](https://modrinth.com/mod/iris). The goal is to reduce repeated shader compilation work across game launches and shader reloads.

**Important:** Iris program-binary hooks have now been added for Fabric and NeoForge profiles across the requested version lines. Iris 1.21.1, 26.1.2, and 26.2 use the legacy program builder and can skip program linking on a cache hit; shader compilation still occurs first. Iris 26.3 and 26.4 use the newer `GlShaderBindings` path and can skip shader compilation and linking on a cache hit. These hooks still require clean CI builds and live-game validation before they can be called supported.

## Compatibility targets

The requested directory matrix covers Minecraft **1.21.1–1.21.11** and **26.1.2–26.4** across Fabric and NeoForge. Directory presence is not implementation: only the targets listed in [docs/COMPATIBILITY_MATRIX.md](docs/COMPATIBILITY_MATRIX.md) currently have Gradle projects. Other version folders are explicit porting trackers, not buildable mods or supported combinations.

## Planned features

- Persistent OpenGL 4.1 program binaries across the Fabric/NeoForge version profiles, with version-specific Iris hooks.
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

OpenGL 4.1 program-binary caching is wired into Iris' legacy `ProgramCreator` path for 1.21.1, 26.1.2, and 26.2, and the newer Iris 1.12 `GlShaderBindings` path for 26.3 and 26.4. Legacy cache hits skip program linking but still compile shader objects; Iris 1.12 cache hits skip shader compilation, attachment, and linking. For Iris 1.12 on 26.3 and 26.4, Vulkan `VkPipelineCache` data is loaded when the device cache is created and saved before device shutdown. Vulkan validates cached data against the active device/driver; invalid data falls back to an empty pipeline cache.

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
| `scripts/run-fabric-26.1.2.bat`, `run-fabric-26.2.bat`, `run-fabric-26.3.bat`, `run-fabric-26.4.bat` | Launch the Fabric 26.x development clients |
| `scripts/run-neoforge-1.21.1.bat` | Launch NeoForge 1.21.1 |
| `scripts/run-neoforge-26.1.2.bat`, `run-neoforge-26.2.bat`, `run-neoforge-26.3.bat`, `run-neoforge-26.4.bat` | Launch the NeoForge 26.x development clients |

For multi-target builds, set `JAVA_HOME_21` and `JAVA_HOME_25` to the corresponding JDK installation directories before running `scripts/build-all.bat`. Scripts use a project-local `gradlew.bat` if one is present; otherwise they use the installed `gradle` command.

## Reporting issues

Include the Minecraft version and loader, Iris/Sodium/shader-pack versions, GPU and driver, graphics backend, and the relevant part of `latest.log`.

## Star History

<a href="https://www.star-history.com/?repos=duckycashy%2Firiscache&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=duckycashy/iriscache&type=date&theme=dark&legend=top-left" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=duckycashy/iriscache&type=date&legend=top-left" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=duckycashy/iriscache&type=date&legend=top-left" />
 </picture>
</a>

## License

Licensed under the [MIT License](LICENSE).
