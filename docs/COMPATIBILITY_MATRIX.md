# Compatibility matrix

This table tracks development status, not aspirational compatibility claims.

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.1 | Existing development baseline | Adapter not implemented | Adapter not implemented |
| 1.21.x (other releases) | Version-specific port required | Version-specific port required | Version-specific port required |
| 26.1–26.3 | New rendering/toolchain line required | Verify Iris/loader availability per release | New rendering/toolchain line required |
| 26.4 | New rendering/toolchain line required | Verify Iris/loader availability per release | New rendering/toolchain line required |

## Release rule

A cell becomes **supported** only after all of the following pass for that exact Minecraft + loader combination:

- Dependency resolution and a clean Gradle build.
- Game launch with the matching Iris version.
- Game launch without Iris, where Iris is optional or absent.
- Cache creation, read, invalidation, cleanup, and clear operations.
- Shader reload and shader-pack switching.
- Backend mismatch safely falls back to normal compilation.
- No rendering regression or crash in the tested graphics backend.

Iris lists Fabric, NeoForge, and Quilt among its supported platforms, but availability is version-specific. IrisCache must follow Iris' actual published artifacts rather than assume every loader exists on every Minecraft release.

## Current status

The shared cache runtime has been extracted from the Fabric entrypoint. This is the first migration step; it does not mean the Quilt or NeoForge adapters, all Minecraft version ports, or shader compilation hooks are complete.
