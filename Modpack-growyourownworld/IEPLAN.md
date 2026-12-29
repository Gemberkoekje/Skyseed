# Immersive Engineering, Immersive Petroleum and flying

**Nothing is open.** Everything is built and has been checked; [SIGNOFFPLAN.md](../SIGNOFFPLAN.md) says how. The history is in
[CHANGELOG_1.21.1.md](../CHANGELOG_1.21.1.md) and in git.

_To understand this, start by reading the `immersiveengineering_*.json` files in
`src/main/resources/data/skyseed/skyseed/theme_override/`._

## What there is

- **Ores:** bauxite, lead and nickel on Rocky islands, bauxite, silver and uranium on Ancient ones, and pockets of crude oil on
  both, at every height. Without the mods nothing changes.
- **Excavator:** digs in the void, because our empty world still notes down mineral veins (the tag `skyseed:data_only`). The
  modpack sets their `chance` to 0.7. Land from before Skyseed 0.232.0 has no veins, so the modpack also turns on
  `retrogen_excavator_veins`: that land gets them when it loads. Immersive Engineering would write a line in the log for every
  piece of land, so `retrogen_log_flagChunk` and `retrogen_log_remaining` are off.
- **Quests:** the chapters about Immersive Engineering and flying.

## If the balance feels off

- Oil: `chance` in the `immersiveengineering_*.json` files.
- Excavator: `chance` and `initial_depletion` in the modpack's `immersiveengineering-server.toml`.
