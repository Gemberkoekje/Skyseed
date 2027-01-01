# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details, and has the decisions and rules that go for all of them.

_Last checked against `main` on 1 January 2027. Finished something? Move it to "Done" below. After a release that list starts again,
because the changelogs have it then._

## Next

**Release 0.234.0.** The version number and both changelogs are ready. After the merge, push the tag `v0.234.0` and see whether both files are
on CurseForge. Then comes Grow Your Own World 0.234.0 with the new quest book, following [modpack-tools/README.md](modpack-tools/README.md),
and the texts of the CurseForge pages. Whether SkySeed Vanilla gets the new Skyseed too is a question for Arie.

Found in the test run of 0.234.0:

- Whoever starts a world gets "Quest completed!" 33 times, for every question in "Stuck?". Repaired, and right in a new world.
- Growing your first island ticked nothing, because all of The Climb waited for the box "Begin" in "Welcome to the Void". That step ticks by
  itself now, and it is right in a new world.
- "Your First Seed" only took a Wild Skyseed. It takes a Forest one too now, and that is right in a new world.
- **The lava sea of the Nether is gone in every part of a world that is new since 0.233.0.** The step in `SkyseedVoidChunkGenerator` that clears away
  the rock of Biomes We've Gone, cleared the lava too. Found in the saved worlds: all older ones have lava up to height 31, the newest had none. Repaired, with a test
  (`the_nether_keeps_its_lava_sea`), and the lava is there in a new world.
- Of the corundum only the dark colours showed up. Nothing is wrong: every colour has a chance of 22% at its own height, in the lowest part of
  the island's core, where you don't see it from outside. The saved world had a white vein too. The debug seed can't choose the heights from
  9 to 69, so for blue and green you have to throw from there.
- Seen and right: yucca, cracked sand, black ice and peat of Biomes We've Gone, myalite and azure silver in the End, and a Biplane that flies
  on coal. The guide's three new pages, and in the quest book the links to guides, to the films of Create and
  to the Almanac. That one opens without the book in your inventory too, which is fine.
- Nothing lies at the bottom of the void in the Overworld and the End, read from the saved world. In the End only the ten pillars of the
  dragon reach down to it, as they do in the ordinary game.

**Not looked at in the game yet,** though the tests cover most of it. Whenever somebody comes past:

- The way of the steam in the Large Distillery, and the worn signs in the large buildings.
- The Large Magitech Workshop on Ancient, and the Large Sky-Freight Depot on Badlands.
- Most of the finds, and a server with two players.
- The other new plants, sand, ice and ores of other mods ([where they grow](docs/blocks-of-other-mods.md)).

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

   - **A landing strip island** (Arie's idea, from flying the Biplane): a long, flat island to take off from and land on. The Biplane needs a
     run-up, and most islands are too small or too hilly for that.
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
   one road of seven chapters is there, and so are "Stuck?" and the eight workshops. What is left is the real test: somebody who doesn't
   know the pack plays it, and writes down every time they want to look something up.
   - The design, with three pictures and the list of wrong quests, is in [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md).
   - Everything is built: batches 0 to 6, 171 quests. It goes out together with the next Skyseed, because it needs its advancements
     `first_island` and `first_huge_island`, its Soulstone, its Reggarfonite and the other blocks that grew nowhere. Until that Skyseed,
     FTB XMod Compat and AE2 JEI Integration are in the profile and `sync` has run, the check of the modpack on GitHub is red.

## Small and optional

None of these has to happen. The numbers are the ones older notes and changelogs use.

**The mod**

- **Before 1.0:** remove the commands `/emptynether` and `/emptyend` (`SkyseedCommands`), and the message in `PlayerEvents` that offers them. They
  are for worlds from before version 0.35, and need a part of Minecraft that is still an experiment.
- **Prosperity** (#50): an island of its own for that ore of Mystical Agriculture. It grows on other islands already.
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

- **Every block of a mod has an island now,** or a reason why not: [the whole list](docs/blocks-of-other-mods.md). The check of the modpack finds
  such blocks by itself, also what a mod places in code and what only lies in its own buildings. It is in the next Skyseed, like the quest
  book. A quest may ask for the ores of Silent Gear now.
- The new icons of the mod and both modpacks are on CurseForge.
- The documentation is tidied. The README is short, [docs/](docs/developing.md) has the files of an island and how to build, test and publish,
  the large plans are sorted by subject, and fourteen small finished plans are gone. What was still open in them is in this list.
