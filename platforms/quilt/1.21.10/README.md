# IrisCache — Quilt 1.21.10

- **Status:** Scaffold / port required
- **Minecraft:** 1.21.10
- **Loader:** Quilt

This version folder is intentionally a tracking scaffold, not a working mod project yet. Do not treat it as buildable or supported. Before enabling it in local or CI builds, verify the exact Minecraft, loader, mappings, Java/Gradle toolchain, and compatible Iris artifact, then port and test the version-specific shader-cache integration. Quilt requires its own Quilt Loader metadata and a verified Iris-on-Quilt dependency path; a Fabric-compatible environment alone is not proof of a supported Quilt build.

## Completion checklist

- [ ] Confirm the exact Minecraft release and loader version exist.
- [ ] Confirm a compatible Iris release/artifact for this loader and Minecraft version.
- [ ] Select the correct Java, Gradle, mappings, and loader toolchain.
- [ ] Add a complete, independent Gradle project and loader metadata.
- [ ] Port the matching Iris shader-program cache hooks; do not copy hooks across incompatible Iris internals without verification.
- [ ] Add the target to scripts/build-all.ps1 and .github/workflows/platform-builds.yml only after it builds.
- [ ] Pass a clean build and launch/game tests before marking this target supported.

See the compatibility matrix at ../../../docs/COMPATIBILITY_MATRIX.md for the authoritative status.
