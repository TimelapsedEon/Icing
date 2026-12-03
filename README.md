# Icing

A small NeoForge 1.21.1 mod adding wearable ice skates with momentum-based movement.

## Playing

Craft ice skates using leather boots and two iron ingots (below the boots, left and right). Equip them in the feet slot. They appear in the Combat creative tab.

- W accelerates along momentum and gradually follows the look direction. A/D continuously carves left/right relative to travel direction without adding speed, even at rest.
- Releasing movement coasts with finite drag; backward brakes gradually, sneak brakes harder, and sneak plus strafe preserves more speed for a tight turn.
- Packed ice is faster than ice; blue ice is fastest. Frosted ice behaves like ice.
- Jumping above the skating-speed threshold adds vertical lift and retains horizontal momentum in the air.
- Normal movement resumes off ice, except during an assisted jump. Vanilla collisions and fall damage remain active.

Initial tuning: 11, 14.4, and 18 blocks/s theoretical ground caps on ice, packed ice, and blue ice respectively. These are model targets, not measured in-game speeds. Skates have 2 armor points and 195 durability. Worn appearance currently reuses iron armor; inventory art is provisional.

## Build and verification

Java 21, Minecraft 1.21.1, NeoForge 21.1.242. Run `./gradlew build` (Windows: `gradlew.bat build`). GitHub Actions uploads the JAR for successful builds.

The deterministic skating model has JUnit tests. In-game testing is required for movement, collisions, dedicated server synchronization, slopes, jumps, ice transitions, and compatibility with other movement mods. The initial implementation uses a narrow LivingEntity mixin and only alters locally controlled players wearing skates. No server-side anti-cheat compatibility is claimed.

Development note: local dependency resolution was unavailable in the authoring environment; use the repository CI to validate compilation before installing. No release is claimed until verified.

License: All Rights Reserved.


## v0.1.1 — movement refinement

Based on v0.1.0 in-game testing: 20 of 23 checklist items passed. Steering, backward braking and tight braking turns failed; coasting also felt effectively unlimited despite retaining momentum. Revised ground retention to 0.95/0.96/0.97 per tick, softened braking and increased braking-turn steering authority relative to normal turns. Local keyboard intent is read before vanilla sneak scaling. Jump logic is unchanged. All changes require retesting in-game.

## v0.1.2 — heading-based carving

v0.1.1 retest: coast, S braking, Shift braking, and jumps passed; lateral steering, smooth steering, and braking turns failed. Rapid camera changes while holding W also made momentum feel inconsistent. A/D now rotates velocity rather than targeting a fixed camera-relative sideways vector, with no lateral propulsion at any speed. W-only camera following is proportional and rate-limited. Braking turns retain more velocity and use a higher angular rate. Straight-line drag, brakes, speed caps, and jump logic are unchanged. Pure-model regression tests cover sustained carving, mirrored turns, speed decay, camera flicks, and retained braking-turn momentum. In-game feel remains unverified.

## v0.1.3 — speed-dependent look freedom

v0.1.2 movement accepted in qualitative testing; full free-look while carving felt disconnected. Added a client-side yaw cone centered on actual ground travel direction, using absolute speed rather than ice grade. Below 3 blocks/s look is unrestricted; at 18 blocks/s it permits ±35 degrees. A/D turns carry the view around with the trajectory (preserving the player's relative look angle), while W-only camera steering does not receive automatic heading follow. Pitch remains unrestricted. The cone widens while braking and disappears off ice, in the air, or without skates. Movement physics and jump code are unchanged. Exact cone values are provisional; runtime testing required.

## v0.1.4 — single-path soft camera control

v0.1.3 was rejected in-game due to severe side-look jitter. Removed both direct yaw writes and the aiStep camera hook. The client-only Entity.turn input modifier now combines soft outward resistance, unrestricted inward movement, filtered heading follow, and gradual recentering into one frame-time-based yaw delta; vanilla applies rotation and interpolation. The target cone is widened to ±50 degrees at maximum speed. No movement or jump mechanics changed. Added repeated mouse input, frame subdivision, heading wrap, gradual recentering and multi-frame-rate tests. Runtime smoothness and mod compatibility remain unverified.
