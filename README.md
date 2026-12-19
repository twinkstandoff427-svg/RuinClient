# RuinClient Premium

Client-side Fabric mod for Minecraft 1.21.11 (Java 21).

## UI
- Press Right Shift to open the responsive RuinClient menu.
- Dark navy panels with blue/cyan accents; uses vanilla drawing and widgets to avoid extra shader dependencies.
- Overview, Performance, HUD and Settings navigation.
- First-run tips are available from Overview.

## Performance profiles
- PHONE: 4 render/simulation distance, shadows off, biome blend 0.
- BALANCED: 8 render distance, 6 simulation distance, shadows off, biome blend 2.
- VANILLA: 12 render distance, 8 simulation distance, shadows on, biome blend 5.

Profiles change vanilla client options only. Actual FPS depends on device, world, mods and drivers; no FPS guarantee is implied.

## Build
Use GitHub Actions: Actions -> Build RuinClient -> Run workflow.
Build locally with Java 21 and Gradle: `gradle build --no-daemon`.
The distributable mod JAR is written to `build/libs/`.
