# Platform builds

- The root Gradle project is the Fabric development baseline (Minecraft 1.21.1).
- `neoforge/1.21.1` is the first independent NeoForge build target and compiles the shared runtime from the root source tree.
- Quilt initially consumes the Fabric-compatible artifact through Quilt Loader's Fabric compatibility layer; see [Quilt compatibility](quilt/README.md).

Minecraft 26.x will use separate build targets. Do not change the 1.21.1 toolchain in place: 26.x has different Minecraft internals and a different Fabric toolchain, and needs a dedicated rendering adapter.
