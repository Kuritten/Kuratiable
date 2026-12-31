# Throng 0.2.0 (Minecraft 1.21.11, Fabric)

Adaptive performance for worlds with very large numbers of entities.

**Status: experimental.** 0.1.0 ran in game; features added in 0.2.0 are untested there.

## Build

Easiest: push this folder to a GitHub repository. The included workflow builds it,
and the jar appears under the run's Artifacts.

Locally (JDK 25, same as Fabric's example project): `./gradlew build` (Windows: `gradlew.bat build`).
The jar is `build/libs/throng-0.2.0.jar`. Install it with Fabric API.

## What it does

Everything except `freezeanimations` waits until the server or frame rate is struggling.
Switch features with `/throng feature <name> on|off` (until restart) or in `config/throng.json`.

| Feature | Effect | Trade-off |
|---|---|---|
| `mobticks` | Distant idle mobs update every 2 to 4 ticks | Slow motion, slower growth and breeding; farms can change |
| `goals`, `paths` | Fewer AI checks and path searches | Slower reactions |
| `pushing` | Distant mobs push each other half as often | More overlapping |
| `randomticks` | Fewer random block ticks | Crops and leaves change more slowly |
| `multicore` (off) | Mob distances computed on all cores | Small job: expect little or no gain |
| `culling` | Distant entities not drawn | Pop-in |
| `particles` | Fewer particles stored and drawn | Thinner effects |
| `slowanimations`, `freezeanimations` (off) | Animated textures slowed or stopped | Looks |

Not covered: redstone, fluids, block entities, lighting, emissive textures, models.

## Test it

Use a creative superflat world with cheats on.

1. `/throng spawn 2000`, then raise the number (up to 10000 per command).
2. Wait 30 seconds, run `/throng status`.
3. `/throng off`, wait, check again. Compare tick time (also F3 + 2).
4. Clean up with `/kill @e[tag=throng_test]`.

Mobs within 24 blocks of you keep full AI and ticks. Settings: `config/throng.json`.

## Use alongside

Sodium (rendering), Lithium (game logic), C2ME (multicore chunks), FerriteCore (memory).
Compatibility with these is untested.
