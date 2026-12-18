# Compatibility matrix

This table tracks development status, not aspirational compatibility claims.

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.1 | Existing development baseline | Fabric-compatible path documented; test pending | Initial adapter added; build not verified |
| 1.21.x (other releases) | Version-specific port required | Version-specific port required | Version-specific port required |
| 26.1–26.3 | New rendering/toolchain line required | Verify Iris/loader availability per release | New rendering/toolchain line required |
| 26.4 | OpenGL 4.1 Iris 1.12.5+ mixin added; build and in-game validation pending | No compatible Iris + Quilt target verified yet | Initial adapter only; no Iris shader hook yet |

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

The shared cache runtime now validates stored program payloads with a checksum and removes corrupt entries as cache misses. The Fabric 26.4 profile includes an OpenGL 4.1 program-binary hook for Iris 1.12.5+. Its first clean build and live-game behavior still need validation. Other loader/version profiles do not yet have equivalent shader hooks.
