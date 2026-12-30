# Throng 0.1.0 (Minecraft 1.21.11, Fabric)

Adaptive performance for worlds with very large numbers of entities.

**Status: not yet compiled against Minecraft or run in game.** Only the plain-Java
decision logic (`core/`) has been tested. Expect to fix something on the first build.

## Build

Easiest: push this folder to a GitHub repository. The included workflow builds it,
and the jar appears under the run's Artifacts.

Locally (JDK 25, same as Fabric's example project): `./gradlew build` (Windows: `gradlew.bat build`).
The jar is `build/libs/throng-0.1.0.jar`. Install it with Fabric API.

## What it does

Nothing changes until the server tick passes about 40 ms or FPS falls below the target.

| Under load | Effect | Trade-off |
|---|---|---|
| Distant mobs without a target | Re-evaluate goals less often | React later; finished behaviours can run a bit longer |
| Pathfinding | Capped searches per tick for distant, idle mobs | They keep the old path, or wait |
| Low FPS | Distant entities are not drawn | Visible pop-in |
| Very low FPS | Animated textures run at half speed | Slower water, lava, fire |

Not covered: villager, piglin and other "brain" AI (only goal-based AI is throttled),
multicore work, memory, chunks, lighting, redstone, fluids, block entities,
emissive textures and models.

## Test it

Use a creative superflat world with cheats on.

1. `/throng spawn 2000`, then raise the number (up to 10000 per command).
2. Wait 30 seconds, run `/throng status`.
3. `/throng off`, wait, check again. Compare tick time (also F3 + 2).
4. Clean up with `/kill @e[tag=throng_test]`.

Cows within 24 blocks of you are never throttled. Settings: `config/throng.json`.

## Use alongside

Sodium (rendering), Lithium (game logic), C2ME (multicore chunks), FerriteCore (memory).
Compatibility with these is untested.
