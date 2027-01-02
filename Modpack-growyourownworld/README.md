# Skyseed: Grow Your Own World (CurseForge modpack)

The large pack, on NeoForge **1.21.1**: Create, Immersive Engineering, Applied Energistics 2, Mystical Agriculture, Farmer's Delight, Iron's
Spells, Quark and much more, with a quest book. On CurseForge:
[skyseed-grow-your-own-world](https://www.curseforge.com/minecraft/modpacks/skyseed-grow-your-own-world).

_To update, check and release it, read [modpack-tools/README.md](../modpack-tools/README.md). What is planned for the quests is in
[QUESTPLAN.md](QUESTPLAN.md)._

## Layout

```
Modpack-growyourownworld/
├── pack.json          name, CurseForge project, release tag and rules, for the pack tools
├── pack.lock.json     the exact mods and settings of the last sync (written by the tools)
├── mods.txt           the same mod list, for people (written by the tools)
├── quest-needs.txt    what every quest needs (written by the tools)
├── CHANGELOG.md       what changed in the pack itself, per version
├── description.md     the text of the CurseForge page; put it there by hand
├── QUESTPLAN.md       the plan for the quest book
└── overrides/         the settings, quests and scripts that are copied into the player's profile
```

## How the mods come onto the islands

Skyseed brings that itself, in `src/main/resources/data/skyseed/skyseed/theme_override/<mod>_<theme>.json`, and only does something with the mod
there. [docs/theme-files.md](../docs/theme-files.md#theme-override) explains those files, and the tests with the real mods are in
[docs/developing.md](../docs/developing.md#testing-with-other-mods).

## Settings that have to stay

All in `overrides/config/`. An update of a mod, or a changed setting in the profile, can undo them.

| File | Setting | Why |
|---|---|---|
| `skyseed-client.toml` | `preciseThrowMode = true` | Every new player starts in Precise. The pack check guards it |
| `iaie-common.toml` | `disableSolidFuel = false` | Otherwise no aircraft burns coal, and three quests say it does. The pack check guards it |
| `quark-common.toml` | New Stone Types, Corundum and Blossom Trees on | Our islands grow these blocks. Only Glimmering Weald is off |
| `immersiveengineering-server.toml` | `chance = 0.7` for mineral veins | An Excavator should find something in most places |
| `immersiveengineering-server.toml` | `retrogen_excavator_veins = false` | On, a world can freeze when land loads: Immersive Engineering and the making of new land wait for each other. It also does old land again every time, because its "done" mark gets lost. Also in `defaultconfigs/`. The pack check guards both |
| `immersiveengineering-server.toml` | `retrogen_log_flagChunk` and `retrogen_log_remaining` off | Otherwise there is a line in the log for every piece of land |
| `iris.properties` | `shaderPack` | It holds the exact name of the shader, version included. Correct it after an update of Complementary or Euphoria Patches |

**If the balance feels off:** how much oil there is, is the `chance` in Skyseed's `immersiveengineering_*.json` files. How much an Excavator finds
is `chance` and `initial_depletion` in `immersiveengineering-server.toml`.

## Shaders

Iris doesn't work with Embeddium by itself. This does, on 1.21.1:

- **Iris** loads the shader, and **Monocle** lets it work with Embeddium.
- **Euphoria Patches** changes the shader **Complementary Reimagined**, which is in `shaderpacks/`.
- Don't add Oculus (there is none for 1.21.1) or Sodium (we have Embeddium).
