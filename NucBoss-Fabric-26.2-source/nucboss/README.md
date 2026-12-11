# NucBoss (Fabric 26.2)

Client-side Minecraft Java mod. It creates three relative waypoints from the player's block position when the activation key is pressed:

| Waypoint | X | Y | Z |
|---|---:|---:|---:|
| 1 | +4 | +10 | +65 |
| 2 | +29 | -32 | +65 |
| 3 | +29 | -32 | +48 |

Press the activation key again to remove all three. Default key: **H**.

## Menu

Run `/nucboss` or `/nb` to open the settings screen. All three waypoints share one color. The menu cycles through cyan, red, blue, green, purple, yellow, white, and orange, and has independent switches for beams, outlines, and highlights. Settings are stored in `.minecraft/config/nucboss.json`.

The waypoint geometry uses a custom render pipeline with depth testing disabled, so it remains visible through blocks. The beam option draws a vertical column above each waypoint.

## Build

This project targets **Minecraft 26.2**, **Fabric Loader 0.19.3+**, **Fabric API 0.150.1+26.2**, **Fabric Loom 1.17-SNAPSHOT**, and **Java 25**.

1. Install a JDK 25 (not Java 21).
2. Install Gradle 9.5.1 or newer compatible with the Loom version.
3. Open this folder as a Gradle project in IntelliJ IDEA, or run `gradle build` from this folder.
4. The built mod JAR will be in `build/libs/`.
5. Put the JAR in `.minecraft/mods` alongside Fabric API.

The current ChatGPT build environment only has Java 21 and no Gradle installation, so it cannot produce or verify the compiled JAR here. This download is the complete source project, not a precompiled mod JAR.
