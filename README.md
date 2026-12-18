# IrisCache

Persistent shader-program cache infrastructure for Iris, designed to reduce repeated shader compilation work between game sessions.

## Status

**Early development / experimental.** The disk cache engine, cache identity builder, configuration, Mod Menu entrypoint, and loader-neutral runtime lifecycle are in place. The actual Iris compilation/link integration is not enabled yet: storing arbitrary bytes is not enough to accelerate shaders. Do not treat current builds as a working shader-compilation fix.

## Compatibility target

IrisCache is being developed for Minecraft **1.21.1 through 26.4**, with these loader targets:

| Loader | Target |
| --- | --- |
| Fabric | 1.21.1 through 26.4 |
| Quilt | 1.21.1 through 26.4, where Iris and the loader APIs are available |
| NeoForge | 1.21.1 through 26.4, where Iris and the loader APIs are available |

This is the project target, **not a claim that every version/loader combination is already released or tested**. Compatibility will be tracked per Minecraft version and loader. Each supported combination needs its own build validation and, where Minecraft internals changed, a version-specific adapter.

### Why separate adapters?

- The disk cache, cache identity, expiration, and size management are loader-neutral Java.
- Fabric, Quilt, and NeoForge have different entrypoints and metadata.
- Minecraft 26.x has a substantially changed rendering stack compared with 1.21.x.
- Iris 1.12+ includes a major Vulkan rewrite. A GPU program binary is backend- and driver-specific; an OpenGL cache cannot be assumed to work for Vulkan.

## Multi-loader and version targets

The project is being split into shared cache/runtime code and loader-specific builds. The current development targets are Fabric 1.21.1, NeoForge 1.21.1, Fabric 26.4.x, and NeoForge 26.4.x. Quilt is targeted through Quilt Loader's Fabric compatibility layer where the matching Iris and QFAPI releases are available. The intermediate Minecraft versions from 1.21.1 through 26.4 are being added as separate validated profiles; see [the compatibility matrix](docs/COMPATIBILITY_MATRIX.md) and [platform build notes](platforms/README.md).

**These are development targets, not a claim that every listed combination is already verified.**

## Planned integrations

- **Iris:** capture and restore compatible compiled program binaries through supported backend APIs. This is the main performance feature and is not implemented yet.
- **Sodium:** a dedicated settings page through Sodium Options API, with version-specific adapters.
- **Mod Menu:** configuration entrypoint where available.
- **Loaders:** separate Fabric, Quilt, and NeoForge entrypoints sharing the same cache runtime.

## Cache design

- Cache identities include shader sources, shader-pack identity, Iris/Minecraft versions, graphics backend, GPU vendor/renderer, and driver version.
- Cache files are written atomically to avoid leaving partially-written binaries after a crash.
- Unused entries expire after a configurable number of days. Set `cache.expirationDays=0` to disable age-based expiry.
- A configurable maximum cache size is enforced by removing least-recently-used files.
- Cache files are driver- and backend-specific. They must never be shared across incompatible graphics environments.

## Configuration

The file `config/iriscache.properties` is generated on first launch:

```properties
cache.enabled=true
cache.automaticCleanup=true
cache.expirationDays=30
cache.maxSizeMb=2048
```

## Building

The root project is the Fabric 1.21.1 baseline. Additional independent build projects are provided under `platforms/`:

- `platforms/neoforge/1.21.1`
- `platforms/fabric/26.4`
- `platforms/neoforge/26.4`

Run `gradle build` from the project directory you want to build. Use JDK 21 for the 1.21.1 projects and JDK 25 for the 26.4 projects. The exact Gradle versions are recorded in `.github/workflows/platform-builds.yml` and the platform README files.

Quilt initially uses the Fabric-compatible artifact through Quilt Loader; it still needs real-instance validation. Intermediate Minecraft releases between 1.21.1 and 26.4 are not all ported yet. Each needs its own build validation and, when necessary, a version-specific rendering adapter.

## Bug reports

Please include Minecraft, loader, Iris and Sodium versions, GPU, graphics driver version, shader pack, and `latest.log`.

## License

MIT. See [LICENSE](LICENSE).
