# Plan of plans

Which plan holds what, what is still open in each, and the decisions and rules that go for all of them. **What to do next, and
in which order, is in [TODO.md](TODO.md).** What has shipped is in the changelogs and in git.

_Checked against the code and the modpack on 28 December 2026. Everything below is really open; finished work was taken out._

## Open, per plan

| Plan | Still open |
|---|---|
| [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) | The building overhaul for 0.232.0, and ideas for later versions |
| [SURPRISEPLAN.md](SURPRISEPLAN.md) | Something new with every throw: small finds, island shapes, a building chance that grows. In batches; the plan has a table of what is done |
| [JIGSAWVARIETYPLAN.md](JIGSAWVARIETYPLAN.md) | More variety in what is put together from pieces. In batches: the Trial Chamber, the Nether Fortress and the End City are done. The pictures for the Bastion, the Woodland Mansion, the Mineshaft and the hamlet wait for a yes |
| [EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md) | **#74** six grand structures in three batches. All six are built, each on two or more kinds of huge islands. Still open: the small ones on more kinds of islands |
| [SKYNETHERENDBIOMEPLAN.md](SKYNETHERENDBIOMEPLAN.md) | End light pass: accents per End biome on the bare end stone islands. Postponed, not dropped |
| [CONTENTPLAN.md](Modpack-growyourownworld/CONTENTPLAN.md) | **#31** Critters & Companions and **#32** Productive Bees: not in the pack. **#52** The Factory Must Grow and Extended Cogwheels: not in the pack, check for a build or drop them |
| [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md) | The new quest book. The wrong quests are repaired and checked with every update; "Where do I find it?" in JEI is built; next are seven chapters and "Stuck?". Also **#43** Quark chapter (sketch ready), **#44** bee chapter (needs #32), **#47** decide what "BYG content" means |
| [QUARKPLAN.md](Modpack-growyourownworld/QUARKPLAN.md) | The sketch for #43; Farmer's Cutting: Quark, if there is a build for 1.21.1 |
| [QUARKISLANDPLAN.md](Modpack-growyourownworld/QUARKISLANDPLAN.md) | Optional: myalite on the large and huge End islands |
| [IRONSTRUCTUREREBUILDPLAN.md](Modpack-growyourownworld/IRONSTRUCTUREREBUILDPLAN.md) | Decide: an extra large tier for Iron's own Citadel, or keep our Mage's Sanctum. Leaning to keep |
| [BEAUTIFYPLAN.md](Modpack-growyourownworld/BEAUTIFYPLAN.md) | Optional: **#21** Distant Horizons. Dropped, but the recipes are kept: **#53** and **#54** resource packs |
| [plannednotes.md](plannednotes.md) | **#70** something with a waystone mod: undecided, no code |
| [REFACTORPLAN.md](REFACTORPLAN.md) | **#56** tests through the compat layer (low), **#59** another Minecraft version (when one is worth it), **#57** and **#58** only if they are ever needed |

Also without a plan of its own: **#50** an island for Mystical Agriculture's Prosperity (optional; its ores grow already).

Nothing open, kept to look things up: [TRIALCHAMBERPLAN.md](TRIALCHAMBERPLAN.md) (the Trial Chamber before its great hall),
[SIGNOFFPLAN.md](SIGNOFFPLAN.md) (what has been checked in the game or by tests, and what
only a person can judge), [MODPLACEMENTTESTPLAN.md](MODPLACEMENTTESTPLAN.md) (how the tests with other mods work),
[VARIETYSTRUCTUREPLAN.md](Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md) (how a rare building is picked),
[IEPLAN.md](Modpack-growyourownworld/IEPLAN.md) and [IRONSPELLSPLAN.md](Modpack-growyourownworld/IRONSPELLSPLAN.md).

Finished and removed plans are in git: AE2, Farmer's Delight, biome coverage, crash resume, icon audit, Iron's content gap,
Mystical Agriculture, portal twins, structure long tail, Wild seed and the first structure plan.

## Decisions that still hold

- **Biome content goes over the existing seeds.** A mod's biomes, woods and villages get a band on the seed that fits, in order of
  priority. A seed of its own is only for something that can't be grown otherwise and is worth farming.
- **Other mods' own structures** are reached the same way, through a biome band on an existing seed.
- **Immersive Engineering is the tech mod.** Mekanism is out, for its looks.
- **Rare buildings:** one roll of 5% per throw on every size, then a pick by weight, aimed at 50% common, 35% rare and 15% epic.
  Buildings with machines stay derelict and never hold an item that a mod uses as a gate. The 5% is the least: every different
  building that can come adds 1.5%, up to 20%; see SURPRISEPLAN.
- **Island shapes:** four in ten islands are ordinary, and an island with a building always is. A shape gives as much ground, rock
  and ore as an ordinary island of its size.
- **Iron's Spells:** its world generation stays off. Its buildings and loot come through throwing seeds.
- **Quests:** an item task on a tag doesn't work with the smart filter. Use an advancement task.

## Rules for new work

- **Every size.** A change to an island goes to its normal, large and huge form.
- **Every shape.** An island can have a hole in the middle, a bay, a crack or steps of two blocks. A new step in the generator has to
  work there too; `ShapeRules` checks what can go wrong.
- **Every height.** A height or biome band replaces a theme's whole ore list, so an override repeats its ores in each band.
  The gametest `oresOfOtherModsGrowAtEveryHeight` checks this.
- **#19, #20** A new content mod gets its quest chapter and an island tier.
- **#38** Decide per mod whether it gets ores on an island, or whether Mystical Agriculture's seeds are enough.
- **#51** Keep an eye on the balance of Mystical Agriculture.
- **#55** After an update of the shaders, refresh the shader named in `overrides/config/iris.properties`.

## Known and accepted in the code

Small things from the code reviews. None is a bug today, and most would change how islands turn out, so they'd need a new golden
master.

- `OrePlanner`: the extra veins on big islands take room from ores that are planned later.
- An island that is finished after a crash can get other trees and snow than it would have had.
- `ShapeBuilder` and `RimNoise` use `Math`, so a seed could give a slightly different island on another kind of computer.
- `PondCarver` and `CaveCarver` walk through a `HashSet` while they use random numbers. This gives the same result on every run
  of one Minecraft version.
- `Traps` uses coloured wool as a marker, so a building with traps can't have loose red, lime or yellow wool.

The faults in buildings that the July 2026 review found (Citadel, Mineshaft, Woodland Mansion, Trade Post, Bastion) are fixed, and
so is the plug of ground in a meteor crater without AE2.
