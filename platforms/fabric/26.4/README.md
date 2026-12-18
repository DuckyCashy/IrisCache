# Fabric 26.4 build

This is a separate Fabric build for Minecraft 26.4.x. It compiles the loader-neutral runtime and Fabric entrypoint from the shared root source tree, while excluding the legacy Minecraft 1.21.x settings screen.

## Toolchain

- Minecraft: 26.4.1
- Java: 25
- Fabric Loader: 0.20.1
- Fabric Loom: 1.19-SNAPSHOT
- Gradle: 9.8.x
- Fabric API: 0.169.3+26.4

Build from this directory with Gradle 9.8 and JDK 25:

```bash
gradle build
```

The Iris shader-binary integration is still not implemented. This target only provides the 26.4 loader/runtime build foundation.
