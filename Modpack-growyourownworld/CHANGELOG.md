# Changelog — Skyseed: Grow your own world

What players see on CurseForge. Each heading is a pack version; the pack follows Skyseed's version number.
Write only what changed in the pack itself. `modpack-tools/pack.py` puts Skyseed's own changes above it, and the list of
changed mods below it from the second version on.

## [0.232.0]

### Fixed
- **Excavators find mineral veins in worlds you already have.** The empty overworld and Nether had no veins at all. New land has
  them now, and land that was already there gets them the first time you come near it. No need to travel: check the ground at
  home again with a Core Sample Drill.
- **Casting a spell no longer switches how you throw seeds.** Both were on V, so a spell also switched between Precise and
  Classic. V now only casts; the throw mode is on J. Still on V after the update? Change "Toggle Throw Mode" under Controls.

## [0.231.0]

### Fixed
- **Quests that could not be finished.** Seven quests asked for a finished multiblock, such as the Coke Oven or the
  Crusher, as an item. They now complete when you build it. That also opens the quests behind them, including most of the
  Applied Energistics chapter.
- **Flux Networks works before the End.** Flux dust needed bedrock, which only the End has. You can now press it: 8 redstone
  and 1 obsidian in a basin under a mechanical press.
- **Vein mining works without the enchantment**, as the quest book says: hold a tool and mine, up to 100 blocks.
- **Excavators find mineral veins in more places.** The pack meant to set this, but the setting was not used.

### Removed
- The two Kinetic Acceptor quests, because that mod is no longer in the pack.

### Mods
- Added Better Advanced Tooltips, and the libraries Advanced Core Info and MezzConfig.
- Updated 86 other mods and packs, including Applied Energistics 2, Artifacts, Farmer's Delight, Iron's Spells 'n
  Spellbooks, Mystical Agriculture, Oh The Biomes We've Gone, Quark, Relics, Sophisticated Storage, Waystones and the
  Complementary Reimagined shader.
- Create Better Motors changed its power numbers, so that turning power into rotation and back no longer makes free energy.
- Relics no longer has upgrade points: a relic's abilities now grow with its level by themselves. Levels, ranks and
  experience carry over. **Before you update,** take relics of the same kind out of your ME cells, because an Applied
  Energistics bug can make copies disappear that only differed in their old upgrades. Copy your world to be safe.
