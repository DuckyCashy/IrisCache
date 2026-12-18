# Cache backend integration

IrisCache stores driver-owned program and pipeline cache payloads. It does not serialize shader source as a replacement for Iris' own shader loader.

## OpenGL program binaries

The OpenGL integration uses the OpenGL 4.1 program-binary API:

1. A program is marked retrievable before linking.
2. IrisCache derives a key from the program/shader sources, program name, Iris and Minecraft versions, GL vendor, renderer, GL version, and GLSL version.
3. On a hit, the stored binary is loaded into the new program object and its link status is checked.
4. A rejected binary is invalidated and Iris' normal compile/link path runs.
5. On a miss, Iris compiles and links normally; the linked binary is saved for the next launch.

The legacy Iris ProgramCreator path used by 1.21.1, 26.1.2, and 26.2 creates and compiles shader objects before program creation. Its cache hit therefore skips linking, not shader compilation.

The newer Iris 1.12 GlShaderBindings path used by 26.3 and 26.4 can restore the program before shader compilation. A valid hit skips shader compilation, attachment, and linking.

OpenGL program binaries are driver-specific. IrisCache includes the active GPU and driver identity in the key and still verifies link status after loading.

## Vulkan pipeline cache

Iris 1.12 creates a Vulkan VkPipelineCache as part of its Vulkan device setup. IrisCache supplies persisted cache bytes through VkPipelineCacheCreateInfo when that object is created.

Vulkan pipeline cache data contains device/driver compatibility information. If the driver rejects the stored data, IrisCache invalidates the entry and retries with an empty cache. Before Iris destroys the Vulkan device's pipeline cache, IrisCache retrieves its current data and writes it to disk.

This integration is enabled for Iris 1.12 on Minecraft 26.3 and 26.4. Earlier configured Iris releases do not expose this Vulkan pipeline-cache path.

## Storage and fallback guarantees

- Every disk entry has a format marker, payload length, and SHA-256 checksum.
- Writes use a temporary file and atomic replacement where supported.
- Corrupt entries are deleted and treated as cache misses.
- Expiration and least-recently-used size cleanup are configurable.
- Cache I/O or an unsupported graphics API must not prevent Iris from using its normal compilation path.

## Validation status

CI compilation is not the same as a successful Minecraft launch. The mixin targets, cache restore behavior, shader-pack compatibility, and real loading-time impact still require in-game testing on the relevant Iris version, loader, GPU, and driver.
