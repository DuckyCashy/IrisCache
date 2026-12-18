# IrisCache

Persistent shader-program caching infrastructure for Iris, intended to reduce repeated shader compilation work between game sessions.

## Status

**Early development / experimental.** The disk cache engine, cache identity builder, configuration, and Mod Menu entrypoint are in place. The actual Iris compilation/link integration is not enabled yet: storing arbitrary bytes is not enough to accelerate shaders, and Iris' rendering backend differs across Minecraft generations. Do not treat this build as a working shader-compilation fix yet.

## Planned integrations

- **Iris:** capture and restore compatible compiled program binaries where the active graphics backend exposes a supported binary-cache API.
- **Sodium:** a dedicated settings page through Sodium Options API, with a version-specific adapter.
- **Mod Menu:** configuration entrypoint.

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

Requires JDK 21 and Gradle 9-compatible tooling for the current development target.

```bash
gradle build
```

The default development target is Minecraft 1.21.1. Version-specific dependency coordinates and rendering hooks still need dedicated ports; changing `minecraft_version` alone does not make every Minecraft version compatible. Minecraft 26.4 has a substantially changed rendering stack and needs its own backend adapter.

## Bug reports

Please include Minecraft, Fabric Loader, Iris and Sodium versions, GPU, graphics driver version, shader pack, and `latest.log`.

## License

MIT. See [LICENSE](LICENSE).
