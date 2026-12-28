# Unstable SMP mod (Fabric 1.21.11, needs Carpet)

## Install (Fold Craft Launcher)
1. Put `unstable-smp-1.0.0.jar` in the mods folder with Fabric API and Carpet for 1.21.11.
2. Create a superflat world named `unstable_smp`. The arena is built when the server starts.
3. Optional: put your death sound at `src/main/resources/assets/unstable/sounds/death.ogg` before building. Without it, the death sound stays silent.

## Commands (op level 2)
- `/unstable bots <24-200>` spawns bots for the current wave, replacing any already alive.
- `/unstable wave 1` or `/unstable wave 2` starts that wave. The top boss bar shows "Wave N".
- `/unstable wave stop` removes all bots and clears the wave.
- `/unstable mode auto|manual` sets whether wave 2 starts by itself 5 seconds after wave 1 is cleared.
- `/unstable character <name> on|off` turns a character on or off. Bots are only spawned for enabled characters.
- `/unstable list` shows the enabled characters.
- `/unstable arena` rebuilds the arena.
- `/unstable killall` removes all bots.

When a human player dies, every bot is killed and the death sound plays.

## Things to check before the first build
- `gradle.properties` versions are unverified. Get the current Yarn, Loader and Fabric API versions for 1.21.11 from https://fabricmc.net/develop/.
- The arena is an approximation built from `Arena.java`. It is not a copy of the original map.
- Kits are in `UnstableKits.java`. The ones for the other characters are guesses from the descriptions. Edit them there.
- Carpet's bot command syntax (`player <name> spawn at x y z`, `player <name> kill`, `player <name> stop`) is used as written. Test it on your Carpet version.
- The code has not been compiled. Expect a small number of API fixes on the first build, most likely around the Yarn mapping names.

## GitHub
`.github/workflows/build.yml` builds the jar on GitHub when you push. Download it from the run's Artifacts section.
