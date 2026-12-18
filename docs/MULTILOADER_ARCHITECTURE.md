# Multi-loader architecture

IrisCache is split conceptually into two layers.

## Shared runtime

The shared Java runtime lives in `src/main/java/dev/duckycash/iriscache`:

- `CacheRuntime` owns configuration and cache-store initialization.
- `CacheConfig` owns loader-independent settings.
- `CacheStore` owns disk persistence, cleanup, and size enforcement.
- `ProgramCacheKey` owns deterministic shader-program cache identities.
- `IrisCacheLog` is a small logging bridge so the shared runtime does not import Fabric, Quilt, or NeoForge logging APIs.

A loader entrypoint should only:
1. Resolve the game directory and config directory using that loader's API.
2. Install a logging sink.
3. Call `CacheRuntime.initialize(configDirectory, gameDirectory)`.
4. Register that loader's settings-screen integration, if available.

Do not duplicate cache/configuration logic in platform modules.

## Platform adapters

Platform adapters are responsible for loader metadata, entrypoints, lifecycle, optional settings UI, and Iris integration discovery. Keep them in separate build targets so one loader's dependencies never leak into another loader's artifact.

Planned layout:

```text
platforms/
  fabric/
    <minecraft-line>/
  quilt/
    <minecraft-line>/
  neoforge/
    <minecraft-line>/
```

The root project remains the existing Fabric 1.21.1 baseline during the migration. Platform builds should compile the shared runtime sources and their own adapter sources, excluding other loaders' entrypoints.

## Minecraft version lines

Minecraft 1.21.x and 26.x must not be treated as one source-compatible line. Keep version-specific rendering hooks and Minecraft-facing UI code isolated by version line. In particular, Iris 1.12+ has a substantially changed rendering backend; never attempt to load a binary produced by a different graphics backend or driver.

## Critical rule for shader caching

A successful disk read is not proof that a cached binary is valid. Before restoring a program, the adapter must validate the cache identity and backend compatibility. If the graphics API cannot export and restore program binaries, the adapter must safely fall back to normal Iris compilation. The cache must never block shader loading or corrupt the active rendering pipeline.
