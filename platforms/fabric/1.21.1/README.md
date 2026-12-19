# IrisCache — Fabric 1.21.1

- **Status:** Existing Gradle project
- **Minecraft:** 1.21.1
- **Loader:** Fabric

The canonical Fabric 1.21.1 project currently lives at the repository root. This directory records the version in the platform matrix; it is not a second copy of the root project.

## Completion checklist

- [ ] Confirm the exact Minecraft release and loader version exist.
- [ ] Confirm a compatible Iris release/artifact for this loader and Minecraft version.
- [ ] Select the correct Java, Gradle, mappings, and loader toolchain.
- [ ] Add a complete, independent Gradle project and loader metadata.
- [ ] Port the matching Iris shader-program cache hooks; do not copy hooks across incompatible Iris internals without verification.
- [ ] Add the target to scripts/build-all.ps1 and .github/workflows/platform-builds.yml only after it builds.
- [ ] Pass a clean build and launch/game tests before marking this target supported.

See the compatibility matrix at ../../../docs/COMPATIBILITY_MATRIX.md for the authoritative status.
