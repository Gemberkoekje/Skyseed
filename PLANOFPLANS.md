# Plan of plans

Which plan holds what, and the decisions and rules that go for all of them. **What to do next, and in which order, is in
[TODO.md](TODO.md).** What has shipped is in the changelogs and in git.

## The plans

| Plan | What it is about |
|---|---|
| [SURPRISEPLAN.md](SURPRISEPLAN.md) | Something new with every throw: small finds, island shapes, and the chance of a building |
| [JIGSAWVARIETYPLAN.md](JIGSAWVARIETYPLAN.md) | More variety in buildings that are put together from pieces |
| [EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md) | Six large buildings on huge islands. All are built |
| [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) | What we learned from rebuilding every building, and ideas for later |
| [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md) | The new quest book of Grow Your Own World |

A plan gets a file of its own when it is too large for a point in TODO.md. When it is finished, what is still useful goes to the document
where people look for it, and the plan is deleted. **Finished plans are in git;** the last version of the fourteen small ones is
[here](https://github.com/Gemberkoekje/Skyseed/tree/fac5c97e58eb4b941110601a615f906d5564561a), and that of the older ones
[here](https://github.com/Gemberkoekje/Skyseed/tree/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f).

## Decisions that still hold

**The mod**

- **NeoForge only.** Fabric would be a project of its own.
- **Islands float.** They never grow onto each other; a seed moves aside, or comes back.
- **A seed grows where it comes to rest,** after about two seconds. So how far and how high you throw decides what you get.
- **The mod contains no other libraries.** That is why GitHub's security warnings about them can wait, and why Dependabot leaves mods
  alone.

**Islands**

- **Biome content goes over the existing seeds.** A mod's biomes, woods and villages get a band on the seed that fits, in order of
  priority. A seed of its own is only for something that can't be grown otherwise and is worth farming.
- **Other mods' own structures** are reached the same way, through a biome band on an existing seed.
- **Any mod with biomes or buildings is safe,** because `SkyseedVoidChunkGenerator` builds nothing in the empty worlds; the biomes only decide
  what grows on our islands. What has the tag `skyseed:data_only` still runs: it places no blocks, but notes something down, such as the
  mineral veins that an Excavator of Immersive Engineering needs.
- **Island shapes:** four in ten islands are ordinary, and an island with a building always is. A shape gives as much ground, rock
  and ore as an ordinary island of its size.

**Rare buildings**

- One roll of 5% per throw on every size, then a pick by weight, aimed at 50% common, 35% rare and 15% epic. The 5% is the least: every
  different building that can come adds 1.5%, up to 20%; see SURPRISEPLAN.
- **Buildings with machines stay derelict** and never hold an item that a mod uses as a gate, such as the presses of Applied Energistics 2.
- **A normal island is less dangerous than a larger one, and gives less** (Arie). No enemy there has 60 health or more, such as the mages of Iron's
  Spells. The best loot is on Large and Huge islands. The gametest `no_normal_island_has_a_very_strong_enemy` checks the first part.
- **An Explore seed never gives a building with nothing to win** (`explorable` in its entry).

**The modpack**

- **Immersive Engineering is the tech mod.** Mekanism is out, for its looks.
- **Iron's Spells:** its world generation stays off. Its buildings and loot come through throwing seeds. The three that were too large
  for an island were built anew.
- **Quests:** an item task on a tag doesn't work with the smart filter. Use an advancement task.

## Rules for new work

- **Every size.** A change to an island goes to its normal, large and huge form.
- **Every shape.** An island can have a hole in the middle, a bay, a crack or steps of two blocks. A new step in the generator has to
  work there too; `ShapeRules` checks what can go wrong.
- **Every height.** A height or biome band replaces a theme's whole ore list, so an override repeats its ores in each band.
  The gametest `oresOfOtherModsGrowAtEveryHeight` checks this.
- **Never rename `skyseed:void`, `skyseed:void_nether` or `skyseed:void_end`.** They are saved in every world.
- **A new content mod** gets its quest chapter, islands that grow it, and tests with the real mod
  ([how](docs/developing.md#testing-with-other-mods)). Decide per mod whether it gets ores on an island, or whether Mystical
  Agriculture's seeds are enough.
- **Keep an eye on the balance of Mystical Agriculture.**
- **Settings of the modpack that have to stay** are in [its README](Modpack-growyourownworld/README.md#settings-that-have-to-stay).

## Known and accepted in the code

Small things from the code reviews. None is a bug today, and most would change how islands turn out, so they'd need a new golden
master.

- `OrePlanner`: the extra veins on big islands take room from ores that are planned later.
- An island that is finished after a crash can get other trees and snow than it would have had.
- `ShapeBuilder` and `RimNoise` use `Math`, so a seed could give a slightly different island on another kind of computer.
- `PondCarver` and `CaveCarver` walk through a `HashSet` while they use random numbers. This gives the same result on every run
  of one Minecraft version.
- `Traps` uses coloured wool as a marker, so a building with traps can't have loose red, lime or yellow wool.
