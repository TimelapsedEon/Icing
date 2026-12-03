# Icing

A small NeoForge 1.21.1 mod adding wearable ice skates with momentum-based movement.

## Playing

Craft ice skates using leather boots and two iron ingots (below the boots, left and right). Equip them in the feet slot. They appear in the Combat creative tab.

- Forward and strafe input accelerate and steer on ice.
- Releasing movement coasts; backward slows, sneak brakes harder and tightens turning.
- Packed ice is faster than ice; blue ice is fastest. Frosted ice behaves like ice.
- Jumping above the skating-speed threshold adds vertical lift and retains horizontal momentum in the air.
- Normal movement resumes off ice, except during an assisted jump. Vanilla collisions and fall damage remain active.

Initial tuning: 11, 14.4, and 18 blocks/s theoretical ground caps on ice, packed ice, and blue ice respectively. These are model targets, not measured in-game speeds. Skates have 2 armor points and 195 durability. Worn appearance currently reuses iron armor; inventory art is provisional.

## Build and verification

Java 21, Minecraft 1.21.1, NeoForge 21.1.242. Run `./gradlew build` (Windows: `gradlew.bat build`). GitHub Actions uploads the JAR for successful builds.

The deterministic skating model has JUnit tests. In-game testing is required for movement, collisions, dedicated server synchronization, slopes, jumps, ice transitions, and compatibility with other movement mods. The initial implementation uses a narrow LivingEntity mixin and only alters locally controlled players wearing skates. No server-side anti-cheat compatibility is claimed.

Development note: local dependency resolution was unavailable in the authoring environment; use the repository CI to validate compilation before installing. No release is claimed until verified.

License: All Rights Reserved.

