# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details, and has the decisions and rules that go for all of them.

_Last checked against `main` on 31 December 2026. Finished something? Move it to "Done" below. After a release that list starts again,
because the changelogs have it then._

## Next

**Not looked at in the game yet,** though the tests cover most of it. Whenever somebody comes past:

- A new world of Grow Your Own World: nothing at the bottom of the void.
- The way of the steam in the Large Distillery, and the worn signs in the large buildings.
- The Large Magitech Workshop on Ancient, and the Large Sky-Freight Depot on Badlands.
- Most of the finds, and a server with two players.

## Later

1. **Something new with every throw:** small finds such as a camp, a well or a lost cart, other island shapes, and a building
   chance that grows with the number of buildings. It is built in batches, see "Progress" in [SURPRISEPLAN.md](SURPRISEPLAN.md). The first
   eight have the building chance, thirty-five finds and six island shapes. Next are the finds of the other eight terrains. Large and huge
   islands then get several finds, and small houses too. At the end of it comes the Wool Carousel, a machine that runs in circles for ever
   and that a world gets only once.
   - Islands exactly 64 blocks apart from west to east mostly get the same kind, such as glacier after glacier (80% instead of
     33%). `IslandSeedEntity.planAt` makes the dice from the world seed and the place, and those are too much alike for the first
     throw. Mix them better, in `CrashRecovery` and `TwinPlacer` too. Every place then gets another island than before, the fixed
     ones of the tests included, so at the start of a new version. Wherever you happen to throw, the chances are right.
   - The dog with its kennel, the pet's grave and the trader's rest have one design each; nearly all other finds have three or
     more. Two kennels on the same kind of ground only differ in the colour of the carpet and in the name. Give each of the three
     two more designs, with a picture first. Found by Arie, who got three kennels in a row.
2. **Bigger, better and more varied buildings.** More ideas, and what we learned from building, are in
   [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).
   - The ground under a building is a perfect circle, with rings round it that each go down one block. On Rocky islands you see
     that best, because they are bare stone, but nearly every building has it (`IslandGenerator`: `levelStructurePad` and `bankPad`).
     Let the level ground follow the shape of the building, with a ragged edge and a slope that differs from side to side. It
     changes every island with a building, so first a picture, and best at the start of a new version. Found by Arie.
   - **A huge seed always pays off** (Arie's idea): when a huge island gets a small building, it gets two or three different ones,
     each in a place of its own. It belongs with the small houses above, and with the land that makes room below.
     The test run showed that it is needed: six Huge Explore Skyseeds at one place gave three small buildings. The memory lets
     the big ones rest, and a Meadow has only three, the Aquatic island one. So choose the size first, and then which one.
     The Outpost counts as a big one in the weights, but it is more of a medium one.
   - Together with that: **let the land make room for a building,** so that it can stand farther from the middle (Arie's idea). Now
     it only goes where its whole plot is almost level and inside the edge (`BuildingSpot`), so on a hill it stays on top, and a
     large one moves ten blocks at most. Cut a terrace in the slope, and let the island grow a bit where the plot is over the edge.
   - And then: **a shape for islands with a building too.** Now they are always the ordinary round hill (`rollShape` in
     `IslandGenerator`), so a Huge Explore Skyseed, which always brings a building, never has another shape. Start with the terraces
     and the hanging points, because they keep a solid middle. A crescent, a ring, a broken island and a spiral need the land to make
     room first. Found by Arie.
3. **More variety in everything that is put together from pieces (jigsaw):** more kinds of pieces, in different sizes and with
   different looks.
   - It is built in batches, see "Progress" in [JIGSAWVARIETYPLAN.md](JIGSAWVARIETYPLAN.md). The Trial Chamber, the
     Nether Fortress, the End City and the Bastion are done.
   - Next, because they have few pieces: the Woodland Mansion, the Mineshaft and the hamlet. Their pictures are made
     and wait for a yes from Arie.
   - Less urgent: the dungeon complex (13 parts), and the villages and trading posts (12 buildings for an ordinary plot, but only
     3 kinds of street).
   - Buildings that are one single piece belong to the point above: they need a second design instead of more pieces.
   - Six small gaps of half a block, found by `JigsawBuilding`, which has the list with their places. A chain under a high slab in the
     End City's `bridge_broken` and the Bastion's `core_vault`, `remnant_rampart` and `remnant_smithy`; stairs and gilded blackstone
     over a low slab in its `core_foundry` and `core_treasury`.
4. **New content:**
   - **Accents on the End islands.** An ordinary seed that is thrown in the End gives an island of bare end stone, the same in every biome. Give
     each biome something small of its own, in the normal and the large size. Less than the Chorus Forest seed, which stays the one for chorus
     and purpur:

     | Biome | What it gets |
     |---|---|
     | `the_end`, in the middle | nothing: a clean place to build, and for the dragon |
     | `end_highlands` | one block in ten of purpur, a few chorus plants, now and then an end rod, rarely a shulker |
     | `end_midlands` | a bit less purpur, now and then an end rod |
     | `end_barrens` | bare and a bit smaller, rarely an end rod |
     | `small_end_islands` | bare and smaller |
     | all of them | a few endermen |

   - **The Quark and bee quests,** see "Older open items" in [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md). The bees need a mod that isn't
     in the pack yet.
   - The large versions of the six epic structures are there, each on two or more kinds of huge islands. What is left of
     [EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md) is a question for Arie: should the small ones come on more kinds of islands too?
5. **The illustrated guide in other languages.** It is about 11,000 words on 90 pages, and every later change would be needed in
   every language. Best after native speakers have looked at the short texts. Arie has read the Dutch ones; the other five
   languages still need somebody.
6. **Decoration blocks from mods in our buildings.** Grow Your Own World is full of decoration blocks, and we use only a fraction of
   them. Go through all buildings, villages and finds, and use those blocks where it makes sense. Without the mod the ordinary block
   is there, so that nothing is missing.
   - Today only the Biomes We've Gone villages and the few buildings made for a mod have blocks from other mods. Nothing of Quark,
     Create Deco, Design n' Decor, Interiors, Rechiseled or Iron's Spells is in one of our buildings.
   - The design is in [SURPRISEPLAN.md](SURPRISEPLAN.md): "Buildings and towns with mod decoration" says how the fallback works (swap
     single blocks, or make two versions of a building), and "Finds from mods" which blocks are worth using.
   - Start with an overview in pictures of what every mod has and where it fits. Then in batches, each with a picture first.
   - Best after the better buildings and the variety in pieces. Otherwise buildings that are about to change get done twice.
7. **A quest book in Grow Your Own World that really replaces the wiki.** Our page promises that, but it isn't quite true yet. The
   wrong quests are repaired ([#126](https://github.com/Gemberkoekje/Skyseed/pull/126)), and a check says when a mod update makes a
   quest wrong again ([#127](https://github.com/Gemberkoekje/Skyseed/pull/127)). JEI says on which islands something grows. The
   one road of seven chapters is there. What is left is a chapter "Stuck?" and the workshops.
   - The design, with three pictures and the list of wrong quests, is in [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md).
   - All seven chapters are built. They go out together with the next Skyseed, because they need its advancements `first_island` and
     `first_huge_island`. Until that Skyseed, FTB XMod Compat and AE2 JEI Integration are in the profile and `sync` has run, the check
     of the modpack on GitHub is red.
   - "Stuck?" and the workshops, batch 6, are [designed](Modpack-growyourownworld/QUESTPLAN.md#batch-6-the-design). Arie said yes to all of
     it on 31 December 2026, and it is being built.
8. **Blocks of mods that nobody can get.** Skyseed makes no ordinary world, so a block that a mod only puts in the world itself has to come from
   one of our islands. Soulstone was forgotten that way for half a year. Go through this list one by one: does it really come nowhere, and is
   that a pity? Then give it an island we have. It needs a new Skyseed, and then its line goes out of `nowhereYet` in `pack.json`.
   - **Silent Gear:** Azure Silver, Bort, wild flax and wild fluffy plants grow nowhere, and Crimson Iron only comes as ingots from chests in the
     Nether. So nobody can make Azure Electrum, Tyrian Steel, a Metal Press, a Refabricator or a Recrystallizer. The idea: Crimson Iron on a
     Nether island, Bort on Rocky or Ancient, Azure Silver in the End, the two plants on Meadow.
   - **Biomes We've Gone,** 62 plants and blocks, in groups:
     - *Flowers:* blue rose, crocus, daffodil, frosted fairy slipper, horseweed, snowdrops, green, magenta and purple tulip, peach and violet
       leather flower, pink, white and yellow asphodel (also the tall ones), winter cyclamen, rose, scilla and succulent, and the cyan and magenta
       pitcher plant.
     - *Bushes and ground cover:* hydrangea bush and hedge, shrub, clover patch, flower patch, leaf pile, olive moss (block and carpet), vetal fruit.
     - *Cactuses:* barrel (also flowering), golden spined, mini and prickly pear.
     - *Water plants:* tiny lily pads (also flowering) and water silk.
     - *Trees:* palisade (log and hanging leaves), frosted fir (log, branch and cone), fir branch and cone, Tuscany cypress sapling, the four jacaranda
       bushes, ironwood glow cherries, white and yellow sakura petals, white and brown mushroom stem.
     - *Ground:* borealis ice (also packed), windswept sand and windswept sandstone.
   - **What the check can't see yet.** It only reads what a mod scatters over the land in its data files. It misses what a mod puts there in code, and
     what only lies in the mod's own buildings. A first search for those gives the list below. We haven't looked at them one by one, and some may have
     a way that the search doesn't know. Teach the check both kinds first, so that a new mod can't bring such a gap again.
     - *Quark:* eight of the nine colours of Corundum (only blue grows), Permafrost, Dusky Myalite, Chorus Weeds and Chorus Twist, and azalea wood.
     - *Biomes We've Gone:* White Dacite, Lush Grass and Lush Dirt, Peat, Frosted Grass, Overgrown Stone, Quicksand and Cracked Sand (also the red
       ones), and the Pale Pumpkin.
   - Not missing: the glowing mushrooms of Quark are switched off on purpose, and for the coloured stones of Create there are other ways.

## Small and optional

None of these has to happen. The numbers are the ones older notes and changelogs use.

**The mod**

- **Before 1.0:** remove the commands `/emptynether` and `/emptyend` (`SkyseedCommands`), and the message in `PlayerEvents` that offers them. They
  are for worlds from before version 0.35, and need a part of Minecraft that is still an experiment.
- **Prosperity** (#50): an island of its own for that ore of Mystical Agriculture. It grows on other islands already.
- **Myalite** on the large and huge End islands: `quark_rocky_large`, `quark_huge_rocky`, `quark_ancient_large` and `quark_huge_ancient` don't have it
  yet.
- **More structures of the game:** a Stronghold, and buried treasure or a shipwreck on Aquatic.
- **Waystones** (#70): something with a waystone mod. Undecided, and no code yet.
- **The real Citadel of Iron's Spells** on an extra large island, or keep our own Mage's Sanctum? Leaning to keep ours.
- **The Mangrove Hut** goes from Large to Huge Lush if it turns out not to fit in the game.
- **Tests through `compat/`** (#56): both suites still call some things of the game directly.
- **Another Minecraft version** (#59), when one is worth it. [How to](docs/developing.md#adding-a-minecraft-version).

**The modpack**

- **More animals and bees:** Critters & Companions (#31; check whether its animals come on our islands by themselves) and Productive Bees (#32;
  overlaps with Mystical Agriculture).
- **More for Create** (#52): The Factory Must Grow and Extended Cogwheels, if there is a build for NeoForge 1.21.1 and Create 6.
- **Farmer's Cutting: Quark,** if there is a build for 1.21.1.
- **Distant Horizons** (#21), to see islands from far away. Add it in the CurseForge profile, check it with
  [our shaders](Modpack-growyourownworld/README.md#shaders), and run `pack.py sync`.
- **Dropped, but it could still be done:** the 16× pack of [Vanilla Tweaks](https://vanillatweaks.net/picks/resource-packs/) (#53; it isn't on
  CurseForge, so its zip goes in `overrides/resourcepacks/`, with credit, and is turned on in `options.txt`), and a resource pack of our own
  with a logo and a picture for the main menu (#54).

## Done

Since 0.233.0:

- The new icons of the mod and both modpacks are on CurseForge.
- The documentation is tidied. The README is short, [docs/](docs/developing.md) has the files of an island and how to build, test and publish,
  the large plans are sorted by subject, and fourteen small finished plans are gone. What was still open in them is in this list.
