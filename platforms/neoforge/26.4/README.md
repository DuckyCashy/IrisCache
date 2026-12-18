# NeoForge 26.4 build

Separate Minecraft 26.4.x NeoForge build target. It shares the loader-neutral cache runtime with the other targets and has its own NeoForge entrypoint.

## Toolchain

- Minecraft: 26.4.x
- Java: 25
- ModDevGradle: 2.0.150
- NeoForge: 26.4 line

Build from this directory with JDK 25 and a Gradle version supported by ModDevGradle 2.0.150:

```bash
gradle build
```

The adapter currently initializes the shared disk cache only. Iris' 26.4 Vulkan/rendering pipeline is not hooked, so this is not yet a shader compilation performance release.
