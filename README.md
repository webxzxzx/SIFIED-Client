# SIFIED Client 💜💛

Purple-and-yellow Minecraft Java client starter for PojavLauncher.

## Target versions
- Minecraft Java 1.21.11 — Fabric (modern project)
- Minecraft Java 1.8.9 — Forge (separate legacy project)

These are separate builds; one mod JAR cannot target both game versions.

## Modern Fabric build
Open the `modern-fabric` directory in a Java 21 / Gradle environment. Verify exact Fabric Loom, Loader, mappings and Fabric API versions for Minecraft 1.21.11 using official Fabric metadata, then run:

```bash
gradle build
```

The output JAR should be in `modern-fabric/build/libs/` if the build succeeds.

## PojavLauncher install
Use the matching Fabric profile and place the built mod JAR in that instance's `mods` folder.

## Current state
This repo is an initial source scaffold, not a compiled or tested JAR. The menu screen class is present but needs a keybind registration and functional module controls. 1.8.9 is a separate Forge scaffold.
