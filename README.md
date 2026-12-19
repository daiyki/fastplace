# Fast Block Placement (Fabric, Minecraft 26.4)

Hold right-click to place blocks faster. Client-side only.

## Versions used
| Part | Version |
|---|---|
| Minecraft | 26.4 |
| Java | 25 |
| Gradle | 9.8.0 (wrapper) |
| Fabric Loom | 1.19-SNAPSHOT (`net.fabricmc.fabric-loom`) |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.3+26.4 |
| Mod Menu | 22.0.0-rc.1 |

## Build
1. Install JDK 25.
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`).
3. The mod jar is `build/libs/fastplace-1.0.0.jar` (ignore the `-sources` jar).
Test in-game with `./gradlew runClient`.

## Install
Put `fastplace-1.0.0.jar`, Fabric API and Mod Menu in `.minecraft/mods`, using Fabric Loader 0.20.1+ on 26.4.

## Use
- Default key: K (change it in Options > Controls > Key Binds > Fast Block Placement).
- HOLD mode: K turns the feature on/off; while on, holding right-click places at your chosen speed.
- TOGGLE mode: K starts/stops auto-placing without holding the mouse.
- Settings: Mod Menu > Fast Block Placement > Configure. Saved in `config/fastplace.json`.

## Status
| Feature | State |
|---|---|
| Faster repeat placement while holding right-click | implemented |
| Delay setting 1-20 ticks (default 2) + presets + slider | implemented |
| Keybind (Controls menu) + on-screen status message | implemented |
| Mod Menu screen, hold/toggle mode, reset | implemented |
| Config saved to JSON, validated, applies instantly | implemented |
| Compiled and tested against 26.4 | NOT YET - first build pending |

## Known limitations
- 1 tick (50 ms) is the fastest possible: Minecraft reads the mouse once per tick.
- Right-clicking interactive blocks (levers, doors) with a block in hand can repeat quickly too.
- Some servers' anti-cheat may dislike faster placement. The mod sends no extra packets, but use it as server rules allow.
