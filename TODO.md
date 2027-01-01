# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details, and has the decisions and rules that go for all of them.

What stops somebody comes first, then what puts them on the wrong track, then what only looks wrong, and then what is new.

_Last checked against `main` on 1 January 2027. Finished something? Move it to "Done" below. After a release that list starts again,
because the changelogs have it then._

## First: repairs for the next small version

All found while playing 0.234.0 on a server. They go out together, in a Skyseed and a Grow Your Own World.

1. **A Large or Huge island has to count for "Grow a ... island" too.** `GrownIslands` gives `grown_<theme>` for exactly that theme. Seven quests ask for an
   island that has a bigger version: Into the Deep (Ancient), Nether Bound (Nether Rocky), Aim Your Throw (Ladder), Grow a Rocky Island, Sand and
   Water (Desert and Aquatic), The Meteorite Seed, and Ruins & Landmarks (Dungeon). Don't give `grown_rocky` for a Large one: the guide's picture of
   the small island waits for that. So a mark of its own for every size together, and the quests ask for that one.
   First, because it stops people: 115 of the 171 quests wait behind "Grow a Rocky Island" alone. Until then: grow a small one too.
2. **The two Ladder seeds only take an ordinary ladder.** With Quark every kind of wood has a ladder of its own, and a birch one doesn't count. Let
   the recipes `ladder_small_skyseed` and `ladder_large_skyseed` take a tag of our own with the ordinary ladder and, if they are there, those of
   other mods (`#c:ladders` and `#quark:ladders`, not required). The advancements `reveal_ladder_small`, `gathered_ladder_small` and
   `gathered_ladder_large` ask for the ordinary one too. No other seed has this problem. Until then: seven sticks and no plank make an
   ordinary ladder.
3. **The guide doesn't say how you get a recipe.** On 80 pages it is hidden at first, and the page only names what you need. It appears when you have one
   of each in your inventory at the same time (`gathered_<island>`). Only the welcome page says something about it ("when you hold the makings"). Put it on
   every one of them: "Want the recipe? Have one of each in your inventory at the same time, and it appears in this book." The Pasture and the
   Meteorite have a rule of their own, so they get their own sentence. Look whether it still fits on the long pages, such as the End City. Found by Arie.
   - Then the page has to name everything, and some don't. **Eleven Large pages leave out the small Skyseed:** Ancient, Aquatic, Badlands, Desert, Forest,
     Frozen, Ladder, Lush, Meadow, Mushroom and Rocky. With only stone and cobblestone the recipe of the Large Rocky never comes.
   - Also missing: everything on the Large Nether Wild page (netherrack, nether wart and a Nether Wild Skyseed), dirt (Large Mushroom), kelp (Large
     Wild, which says "water"), cobblestone (Trade Post) and end stone (End City).
   - Add a test: every page with a hidden recipe names all that its `gathered_` asks for, and has the sentence.
4. **The texts about the Ancient Skyseed don't say how much its height matters.** Its theme has three bands, and no text gives a number:
   20 or lower (redstone 80%, diamond 30%), 21 to 95 (redstone 55%, diamond 14%) and 96 or higher (coal and iron, diamond 6%, no redstone or
   lapis at all). The start island is at 100, so who throws it from there gets the poorest one. The quest "Into the Deep" only says that it has
   diamonds and redstone. In the Almanac it is in half a sentence on the third text page. Say it in both, with the numbers, also for the Large and
   the Huge one.
5. **Long dark streams run from the bottom of islands down to the void,** some ten of them in one picture. It is almost certainly the crude oil of
   Immersive Petroleum. The changelog calls its pockets "walled", but `OrePlanner.growVein` treats oil like any ore: a pocket may lie at the
   outside of the core, and then it runs out. Rocky islands have oil 40 to 55% of the time, Ancient ones 15% when thrown low. The source stays, so
   nobody loses oil. Close the pockets with rock all around, and look at the lava veins (`theme/Lava.java`) too: they are placed the same way.
   First make sure that it is oil. No hurry, it was only seen in passing: it may also go to the version after this one.

## While somebody plays

This needs no code, only somebody in the game. It can go on beside everything else.

1. **Can somebody who doesn't know the pack do without a wiki?** Our page promises that, and the quest book is built for it: 171 quests, with one road of
   seven chapters, "Stuck?" and eight workshops. Let them write down every time they want to look something up. Every line is a gap in the
   book. The design is in [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md).
2. **A server with several players.** It is being tried now. Does everybody nearby see an island grow, and get its picture in the guide? Does a quest
   tick for who didn't throw the seed? And what happens with two seeds at once?
3. **The dark streams under the islands:** fly to the top of one. Is it oil?
4. **Not looked at yet,** though the tests cover most of it. Whenever somebody comes past:
   - The way of the steam in the Large Distillery, and the worn signs in the large buildings.
   - The Large Magitech Workshop on Ancient, and the Large Sky-Freight Depot on Badlands.
   - Most of the finds.
   - The other new plants, sand, ice and ores of other mods ([where they grow](docs/blocks-of-other-mods.md)).
5. **The pages on CurseForge** (Arie, by hand): put the new texts of 0.234.0 on them, if they aren't there yet, and see whether both packs show 0.234.0
   ([modpack-tools/README.md](modpack-tools/README.md)).

## At the start of the next big version

The first two change what grows at every place, or under every building, the fixed islands of the tests included. So they come before anything else of that
version, and together: then the tests need new islands only once.

1. **Better dice.** Islands exactly 64 blocks apart from west to east mostly get the same kind, such as glacier after glacier (80% instead of
   33%). `IslandSeedEntity.planAt` makes the dice from the world seed and the place, and those are too much alike for the first
   throw. Mix them better, in `CrashRecovery` and `TwinPlacer` too. Every place then gets another island than before, the fixed
   ones of the tests included, so at the start of a new version. Wherever you happen to throw, the chances are right.
2. **Better ground under a building.** It is a perfect circle, with rings round it that each go down one block. On Rocky islands you see
   that best, because they are bare stone, but nearly every building has it (`IslandGenerator`: `levelStructurePad` and `bankPad`).
   Let the level ground follow the shape of the building, with a ragged edge and a slope that differs from side to side. It
   changes every island with a building, so first a picture, and best at the start of a new version. Found by Arie.
3. **A round of updates for the mods in Grow Your Own World.** Thirteen had one on 1 January 2027. Not together with the repairs above, so that it is clear
   where a new problem comes from. The check says when an update makes a quest wrong
   ([#127](https://github.com/Gemberkoekje/Skyseed/pull/127)). Let `pack.py sync` leave Arie's photo settings (distance, field of view, fog) out of the
   packs by itself, too.

## Later

In this order. The first is there because a huge seed costs the most, and often gives the least.

1. **Bigger, better and more varied buildings.** More ideas, and what we learned from building, are in
   [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).
   - **A huge seed always pays off** (Arie's idea): when a huge island gets a small building, it gets two or three different ones,
     each in a place of its own. It belongs with the small houses of point 2, and with the land that makes room below.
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
2. **Something new with every throw:** small finds such as a camp, a well or a lost cart, other island shapes, and a building
   chance that grows with the number of buildings. It is built in batches, see "Progress" in [SURPRISEPLAN.md](SURPRISEPLAN.md). The first
   eight have the building chance, thirty-five finds and six island shapes. Next are the finds of the other eight terrains. Large and huge
   islands then get several finds, and small houses too. At the end of it comes the Wool Carousel, a machine that runs in circles for ever
   and that a world gets only once.
   - The dog with its kennel, the pet's grave and the trader's rest have one design each; nearly all other finds have three or
     more. Two kennels on the same kind of ground only differ in the colour of the carpet and in the name. Give each of the three
     two more designs, with a picture first. Found by Arie, who got three kennels in a row.
3. **More variety in everything that is put together from pieces (jigsaw):** more kinds of pieces, in different sizes and with
   different looks.
   - It is built in batches, see "Progress" in [JIGSAWVARIETYPLAN.md](JIGSAWVARIETYPLAN.md). The Trial Chamber, the
     Nether Fortress, the End City and the Bastion are done.
   - Next, because they have few pieces: the Woodland Mansion, the Mineshaft and the hamlet. Their pictures are made
     and wait for a yes from Arie.
   - Less urgent: the dungeon complex (13 parts), and the villages and trading posts (12 buildings for an ordinary plot, but only
     3 kinds of street).
   - Buildings that are one single piece belong to point 1: they need a second design instead of more pieces.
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
5. **Decoration blocks from mods in our buildings.** Grow Your Own World is full of decoration blocks, and we use only a fraction of
   them. Go through all buildings, villages and finds, and use those blocks where it makes sense. Without the mod the ordinary block
   is there, so that nothing is missing.
   - Today only the Biomes We've Gone villages and the few buildings made for a mod have blocks from other mods. Nothing of Quark,
     Create Deco, Design n' Decor, Interiors, Rechiseled or Iron's Spells is in one of our buildings.
   - The design is in [SURPRISEPLAN.md](SURPRISEPLAN.md): "Buildings and towns with mod decoration" says how the fallback works (swap
     single blocks, or make two versions of a building), and "Finds from mods" which blocks are worth using.
   - Start with an overview in pictures of what every mod has and where it fits. Then in batches, each with a picture first.
   - Best after the better buildings and the variety in pieces. Otherwise buildings that are about to change get done twice.
6. **The illustrated guide in other languages.** It is about 11,000 words on 90 pages, and every later change would be needed in
   every language. Best after native speakers have looked at the short texts. Arie has read the Dutch ones; the other five
   languages still need somebody.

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
- **The debug seed can't choose a height from 9 to 69.** That is where the blue and green corundum grows, so for those you have to throw from there.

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

Nothing yet since 0.234.0.
