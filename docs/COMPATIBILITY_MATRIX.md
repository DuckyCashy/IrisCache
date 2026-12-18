# Compatibility matrix

This table tracks development status, not aspirational compatibility claims.

| Minecraft | Fabric | Quilt | NeoForge |
| --- | --- | --- | --- |
| 1.21.1 | Iris 1.8.8 legacy program-link cache hook added; CI build passed; game test pending | Uses Fabric artifact path; game test pending | Iris 1.8.8 legacy program-link cache hook added; CI build passed; game test pending |
| 1.21.x (other releases) | Version-specific port required | Version-specific port required | Version-specific port required |
| 26.1.2 | Iris 1.11.4 legacy program-link cache hook added; CI build passed; game test pending | Verify matching Iris + Quilt release | Iris 1.11.4 legacy program-link cache hook added; CI build passed; game test pending |
| 26.2 | Iris 1.11.4 legacy program-link cache hook added; CI build passed; game test pending | Verify matching Iris + Quilt release | Iris 1.11.4 legacy program-link cache hook added; CI build passed; game test pending |
| 26.3 | Iris 1.12.3 OpenGL compile/link + Vulkan pipeline-cache hooks added; CI build passed; game test pending | No verified Iris + Quilt target | Iris 1.12.3 OpenGL compile/link + Vulkan pipeline-cache hooks added; CI build passed; game test pending |
| 26.4 | Iris 1.12.5+ OpenGL compile/link + Vulkan pipeline-cache hooks added; CI build passed; game test pending | No compatible Iris + Quilt target verified yet | Iris 1.12.5+ OpenGL compile/link + Vulkan pipeline-cache hooks added; CI build passed; game test pending |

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

The shared cache runtime validates stored program payloads with a checksum and removes corrupt entries as cache misses. Legacy Iris program builders in 1.21.1, 26.1.2, and 26.2 skip linking on a cache hit. Iris 1.12's newer OpenGL path in 26.3 and 26.4 skips shader compilation and linking on a hit. Iris 1.12's Vulkan device pipeline cache is persisted on 26.3 and 26.4. The configured Fabric and NeoForge builds pass in CI; all hooks still need live-game validation.
