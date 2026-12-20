<p align="center">
  <img src="assets/iriscache-banner.png" alt="IrisCache — Persistent Shader Cache" width="100%">
</p>

<p align="center">
  <strong>Persistent shader-cache infrastructure for Iris.</strong><br>
  Built to make repeated shader loading smarter by reusing compatible cached program data.
</p>

<p align="center">
  <a href="https://github.com/DuckyCashy/IrisCache/actions/workflows/platform-builds.yml"><img src="https://img.shields.io/github/actions/workflow/status/DuckyCashy/IrisCache/platform-builds.yml?branch=main&label=Platform%20builds&logo=githubactions&logoColor=white" alt="Platform builds"></a>
  <a href="https://github.com/DuckyCashy/IrisCache"><img src="https://img.shields.io/github/license/DuckyCashy/IrisCache?label=License" alt="License"></a>
  <img src="https://img.shields.io/badge/Loaders-Fabric%20%7C%20Quilt%20%7C%20NeoForge-8A2BE2" alt="Fabric, Quilt, and NeoForge">
  <img src="https://img.shields.io/badge/Minecraft-1.21.11--26.4-5b8cdb" alt="Minecraft versions">
</p>

---

> [!NOTE]
> First launch and shader compilation
> The first time you enable a shader pack with IrisCache, shader compilation may take longer than usual. Iris and your graphics driver still need to compile the shaders, and IrisCache needs to save compatible compiled program data to its disk cache.
> 
> On later launches, IrisCache can reuse valid cached data instead of repeating that work, which should make shader loading smoother and faster. Cache reuse depends on the Minecraft version, Iris version, graphics backend, GPU, and driver remaining compatible.

## What is IrisCache?

IrisCache is an experimental project exploring persistent, on-disk storage for compiled shader-program data used by [Iris](https://modrinth.com/mod/iris). The goal is to reduce repeated shader compilation work across game launches and shader reloads.

**Compatibility scope:** this repository targets Minecraft **1.21.11 and 26.1.2–26.4** on Fabric, Quilt, and NeoForge. Each Quilt target has its own Gradle project and `quilt.mod.json`; it reuses the matching version's Java implementation while producing a separate Quilt artifact. Minecraft 1.21.1–1.21.10 are intentionally out of scope. The old 1.21.x porting folders and 1.21.1 root/NeoForge build profiles have been removed rather than left as misleading placeholders.

Quilt builds depend on Quilt Loader and the matching Iris release. The 26.x Quilt targets also use the matching Fabric API release; QSL/QFAPI are not used because Quilt discontinued them for newer Minecraft versions. Minecraft 26.4 remains experimental because the available Quilt Loader line is prerelease.

IrisCache remains experimental. A successful build does not replace live-game testing with the matching Iris release, shader packs, and graphics backend.
## Compatibility targets

See [docs/COMPATIBILITY_MATRIX.md](docs/COMPATIBILITY_MATRIX.md) for the exact project inventory and validation status. Fabric and Quilt produce separate loader-specific JARs.

## Features

- Persistent OpenGL program-binary storage and restoration across game launches.
- Environment-aware cache keys using shader sources, shader-pack ID, Iris/Minecraft versions, GPU vendor/renderer, driver version, and graphics backend.
- Cache-entry integrity checks using SHA-256 checksums; corrupt or incompatible entries are discarded safely.
- Atomic cache writes to avoid leaving partial entries after a crash.
- Automatic cleanup of expired entries, abandoned temporary files, and least-recently-used entries when the configured size limit is exceeded.
- Configurable cache enablement, cleanup, expiration period, and maximum size through `config/iriscache.properties`.
- Safe fallback to Iris' normal shader compilation/linking when a cache entry is missing, invalid, or rejected by the graphics driver.

## Planned features

- Settings screen integration through Mod Menu.
- Sodium Options integration.

## How the cache is designed

- **Environment-aware keys:** cache entries are tied to the shader source and graphics environment that produced them.
- **Safe writes:** files are written atomically to avoid leaving partial entries after a crash.
- **Automatic cleanup:** old entries can expire, and the cache can enforce a size limit.
- **Backend isolation:** graphics program binaries are not assumed to be portable between GPUs, drivers, OpenGL, and Vulkan.

The 26.1.2 and 26.2 profiles use Iris' legacy program-builder path. The 26.3 and 26.4 Fabric and NeoForge profiles hook the RenderPearl `GlStateManager` calls used by Iris' newer `GlShaderBindings` path. This lets IrisCache intercept program creation, compilation, attachment, and linking so a compatible cached OpenGL program binary can be restored before the normal compile/link work. The Quilt 26.3 and 26.4 projects reuse the corresponding Fabric implementation.

The 26.3/26.4 hook targets have been updated to match Iris' RenderPearl calls. However, successful compilation of the projects and actual cache hits in a running game must still be verified for each target; until then, treat persistent reuse as experimental. If a cache entry is missing, incompatible, or rejected by the driver, IrisCache must fall back to Iris' normal shader compilation path.

## Configuration

The generated `config/iriscache.properties` file currently uses:

```properties
cache.enabled=true
cache.automaticCleanup=true
cache.expirationDays=30
cache.maxSizeMb=2048
```

Set `cache.expirationDays=0` to disable age-based expiration.

## Building on Windows

Install JDK 21 and JDK 25. Run `scripts/build-all.bat` to build every configured target. The script downloads the required Gradle distributions into `.gradle-bootstrap` on first use.

| Target | Project |
|---|---|
| Fabric 1.21.11 | `platforms/fabric/1.21.11` |
| Quilt 1.21.11 | `platforms/quilt/1.21.11` |
| NeoForge 1.21.11 | `platforms/neoforge/1.21.11` |
| Fabric 26.1.2, 26.2, 26.3, 26.4 | `platforms/fabric/<version>` |
| Quilt 26.1.2, 26.2, 26.3, 26.4 | `platforms/quilt/<version>` |
| NeoForge 26.1.2, 26.2, 26.3, 26.4 | `platforms/neoforge/<version>` |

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
