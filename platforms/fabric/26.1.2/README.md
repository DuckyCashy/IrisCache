# Fabric 26.1.2 build

Independent Fabric build profile using the Minecraft 26.x unobfuscated toolchain.

- Minecraft: 26.1.2
- Java: 25
- Fabric Loader: 0.20.1
- Fabric Loom: 1.19-SNAPSHOT
- Gradle: 9.8.x
- Fabric API: 0.155.5+26.1.2

Run `gradle build` from this directory with JDK 25. This target initializes the shared disk cache only; the Iris rendering hook is not implemented yet.
