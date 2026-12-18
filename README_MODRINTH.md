<div align="center">

![IrisCache banner](https://raw.githubusercontent.com/DuckyCashy/IrisCache/main/assets/iriscache-banner.png)

# IrisCache

**Persistent shader-cache infrastructure for Iris.**

[GitHub](https://github.com/DuckyCashy/IrisCache) · [Issues](https://github.com/DuckyCashy/IrisCache/issues) · [Build status](https://github.com/DuckyCashy/IrisCache/actions)

</div>

## About

IrisCache is an experimental project working toward persistent, on-disk caching of compiled shader-program data for [Iris](https://modrinth.com/mod/iris).

The goal is to save compatible compiled program data and reuse it later, avoiding repeated compilation work where the graphics driver and backend allow it.

> **Development notice:** IrisCache is not feature-complete. The disk-cache engine and supporting infrastructure exist, but the integration that captures and restores actual compiled programs inside Iris is not finished. Development builds should not be expected to improve shader loading times yet.

## Planned features

- Persistent on-disk shader-program cache.
- Cache identity based on shader source, shader pack, Iris/Minecraft version, graphics backend, GPU, and driver.
- Configurable expiration for unused entries.
- Automatic cleanup when the cache reaches its configured size limit.
- Manual cleanup and clear controls.
- Fabric, Quilt, and NeoForge loader support.

## Minecraft and loader compatibility

The development target is Minecraft **1.21.1 through 26.4**.

Fabric, Quilt, and NeoForge are intended targets, but not every version/loader combination is currently built, tested, or supported. Check the [GitHub compatibility matrix](https://github.com/DuckyCashy/IrisCache/blob/main/docs/COMPATIBILITY_MATRIX.md) before reporting compatibility problems.

A successful build alone does not guarantee that the mod launches or works correctly in-game.

## Graphics backend notes

Graphics program binaries are specific to the environment that created them. They cannot safely be assumed to work across different GPUs, drivers, or graphics backends. OpenGL program-binary caching and Vulkan pipeline caching require separate integration.

## Configuration

The current cache configuration is stored in `config/iriscache.properties`:

```properties
cache.enabled=true
cache.automaticCleanup=true
cache.expirationDays=30
cache.maxSizeMb=2048
```

- `cache.enabled`: enables or disables the cache runtime.
- `cache.automaticCleanup`: enables automatic cleanup.
- `cache.expirationDays`: inactivity period before entries expire. Use `0` to disable age-based expiration.
- `cache.maxSizeMb`: maximum cache size in megabytes.

These settings describe the current cache infrastructure; shader-program persistence is not active until the Iris compile/link integration is completed.

## Building from source

Windows helper scripts are included in the GitHub repository: `build.bat`, `run-client.bat`, `clean.bat`, and `scripts/build-all.bat`. The multi-target script uses Java 21 for the 1.21.1 projects and Java 25 for newer projects. See the [build instructions](https://github.com/DuckyCashy/IrisCache#building-and-running-from-windows).

## Bug reports

Please report issues on [GitHub Issues](https://github.com/DuckyCashy/IrisCache/issues). Include your Minecraft version, loader, Iris/Sodium versions, shader pack, GPU, graphics driver, and `latest.log`.

## Source code and license

- Source: https://github.com/DuckyCashy/IrisCache
- License: MIT
