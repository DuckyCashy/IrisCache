# Quilt compatibility

The initial Quilt target uses the Fabric-compatible IrisCache artifact under Quilt Loader's Fabric mod compatibility layer. This avoids maintaining a duplicate copy of the shared cache runtime and Fabric-facing UI.

For Minecraft 1.21.1, install Quilt Loader, Quilted Fabric API (QFAPI), Iris for Quilt, and the Fabric IrisCache artifact.

Quilt compatibility is not marked supported until a clean Quilt instance has passed launch, configuration, cache write/read, cleanup, and shader reload tests. If a future Minecraft or Quilt release breaks Fabric compatibility, add a native Quilt adapter in a version-specific subdirectory rather than forking the cache engine.
