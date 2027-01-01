# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details, and has the decisions and rules that go for all of them.

What stops somebody comes first, then what puts them on the wrong track, then what only looks wrong, and then what is new.

_Last checked against `main` on 1 January 2027. Finished something? Move it to "Done" below. After a release that list starts again,
because the changelogs have it then._

## First: repairs for the next small version

All found while playing 0.234.0 on a server. They go out together, in a Skyseed and a Grow Your Own World.

1. **Oil runs out of an island.** Of the long streams in Arie's pictures one was oil, of Immersive Petroleum. The changelog calls its pockets "walled", but
   `OrePlanner.growVein` treats oil like any ore: a pocket may lie at the outside of the core, and then it runs out. Rocky islands have oil 40 to 55%
   of the time, Ancient ones 15% when thrown low. The source stays, so nobody loses oil. Close the pockets with rock all around, and look at the
   lava veins (`theme/Lava.java`) too: they are placed the same way. No hurry, it may also go to the version after this one.
   - The other streams are water, and most likely meant to be there: a Forest Skyseed over an ocean can get two waterfalls, a Large one three
     (`DecorationPlanner.placeWaterfalls`). But it takes any place in the outer part of the island, not only the edge. Farther in, the water
     goes straight through the ground and comes out at the bottom. Put them at the real edge, so that they fall down along the side.

## While somebody plays

This needs no code, only somebody in the game. It can go on beside everything else.

1. **Can somebody who doesn't know the pack do without a wiki?** Our page promises that, and the quest book is built for it: 171 quests, with one road of
   seven chapters, "Stuck?" and eight workshops. Let them write down every time they want to look something up. Every line is a gap in the
   book. The design is in [QUESTPLAN.md](Modpack-growyourownworld/QUESTPLAN.md).
2. **A server with several players.** It is being tried now. Does everybody nearby see an island grow, and get its picture in the guide? Does a quest
   tick for who didn't throw the seed? And what happens with two seeds at once?
3. **Not looked at yet,** though the tests cover most of it. Whenever somebody comes past:
   - The way of the steam in the Large Distillery, and the worn signs in the large buildings.
   - The Large Magitech Workshop on Ancient, and the Large Sky-Freight Depot on Badlands.
   - Most of the finds.
   - The other new plants, sand, ice and ores of other mods ([where they grow](docs/blocks-of-other-mods.md)).
4. **The pages on CurseForge** (Arie, by hand): put the new texts of 0.234.0 on them, if they aren't there yet, and see whether both packs show 0.234.0
   ([modpack-tools/README.md](modpack-tools/README.md)).

## Right after Skyseed 0.235.0: the modpacks

Grow Your Own World gets Skyseed 0.235.0, the changed quests, eleven updated mods and **a biome finder** (Arie's idea; it goes well with the bridge: one says where to, the other
takes you there). The mod Nature's Compass does it: choose a biome, and it points the way and says how far. SkySeed Vanilla only gets Skyseed 0.235.0.

1. Wait until CurseForge has approved Skyseed 0.235.0.
2. Arie, with the game closed: update Skyseed in the two profiles that are to be released, and nothing else. Nature's Compass 3.4.0 and the eleven updates are in Grow Your Own World
   already: Advanced Core Info, Advanced Loot Info, Silent Gear JEI, Farmer's Delight, Iron's Lib, Papyrus, Quark, the three Sophisticated mods and Visual Health. With
   them all 171 quests still work and need the same things (checked on 1 January 2027).
3. Arie tried it in a void world on 1 January 2027, and it is right. But a biome also has a height: the map shows the one at the very bottom (-64), so over an Allium
   Shrubland it can say "Deep Dark". Say so in the changelog of the pack, and later in the quest: fly up, and look at the biome in F3. Stay off the server with it until
   the server has the mod too.
4. `pack.py apply` for the quests, then `pack.py sync` and the check. Write the mod in the changelog and on the page of the pack. Keep Arie's photo settings out.
5. A pull request, and a tag for each pack. Ask Arie before each of them.
6. The server and everybody on it get the new pack at the same time.

Its quest comes later, and so does one for the Bridge island. A biome finder of our own is only worth it if it can do more, such as starting from what you want to
find ("where does this grow?").

## At the start of the next big version

The first one changes every island with a building, those of the tests included. So it comes before anything else of that version.

1. **Better ground under a building.** It is a perfect circle, with rings round it that each go down one block. On Rocky islands you see
   that best, because they are bare stone, but nearly every building has it (`IslandGenerator`: `levelStructurePad` and `bankPad`).
   Let the level ground follow the shape of the building, with a ragged edge and a slope that differs from side to side. It
   changes every island with a building, so first a picture, and best at the start of a new version. Found by Arie.
2. **Two mods of Grow Your Own World that can't simply be updated.** The eleven small updates go out with the pack after Skyseed 0.235.0.
   - **Iron's Spells 4.0.** Create: Wizardry doesn't accept it, and its makers say that addons for 3.x crash: our KubeJS addon and Reliquified have no version for it
     either. It needs a new mod, Skillcasting, and 3.x can't read its worlds, so there is no way back. Three places in the quests use `spell_container`, which it
     splits up. Look again when all three addons have a version for it.
   - **Create: Complete Immersive Aircraft 2.0.0** has a plan, see the next point.
3. **The aircraft from Create parts, 2.0.0** (Arie asked for it on 1 January 2027). Only the modpack. After the pack update that follows Skyseed 0.235.0.

   *What we know.* Version 1.0.7 changes the parts (a hull of andesite casing) through recipe files. It also has a script for KubeJS with all seven aircraft in it, made in
   Mechanical Crafters, but nothing loads that, so today you make the aircraft on a crafting table. Version 2 is "completely re-written, with all working recipes", and
   needs KubeJS Create beside the KubeJS and Rhino that we have (on Modrinth 2101.3.1-build.18, from November 2025). So most likely every aircraft then needs Mechanical Crafters.
   Nobody has looked inside 2.0.0 yet.

   1. Arie: make a copy of the to-be-released profile, and in the copy update the mod and add KubeJS Create. Is KubeJS Create on CurseForge for 1.21.1? Without that it can't be in the
      pack, and the plan stops here. Start the game once, and see whether it loads.
   2. Read the recipes in the copy, and write the old and the new ones beside each other: what does each part and each aircraft need, and what must you have built before it?
   3. **Arie chooses:** does the first flight come later, after the Mechanical Crafters, or do we keep one simple aircraft for the crafting table (the Gyrodyne, with a recipe of our own)?
   4. Take away our own `rotary_cannon` and `telescope` (`kubejs/data/create_completeimmersiveaircraft`) if 2.0.0 makes them itself, or there are two recipes for each.
   5. The quest check reads recipe files, not scripts, so it would call the aircraft quests impossible. Let it read a list of all recipes that the game writes, or put the
      new recipes in our own data as files.
   6. Go through "First Flight", "Build an Engine", "Take to the Skies", "The Airship", "Aviation Fuel" and the "Stuck?" page about aircraft: what they ask for, their order, and their texts.
   7. Try it in the game: make the first aircraft from nothing, and fly. Then a pull request and a tag, and ask Arie before each of them.
4. **Let `pack.py sync` leave Arie's photo settings** (distance, field of view, fog) out of the packs by itself.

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
     Use what makes the bridge (`BridgePlanner`): the same shape, but shorter, wider and flat.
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
- **Mix the other dice as well.** `IslandDice` is for the island itself. The shape, the wild meteor (`IslandGenerator`) and the layout of a building made of pieces
  (`compat/Jigsaw`) still start with the place as it is, so they repeat every 1024 blocks from west to east. Nobody noticed yet. An island that was growing during the
  update has to keep its old ones, see `PendingIsland.dice`.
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

Since 0.234.0; these go out with Skyseed 0.235.0, and then with Grow Your Own World. All tests passed on 1 January 2027: 483 on 1.21.1 (usual, random
662429, and with the other mods) and 463 on 26.1.2 (usual, random 926466).

- **A Bridge island, small and Large** (Arie's idea). Nobody has thrown one in the game yet: does it go where you look, and does it start well against the ground? The modpack has no quest for it yet: one belongs in the chapter
  "land", after the Ladder island.
- **Tiny and normal Nether islands are less dangerous** (Arie). No hoglin or ghast comes with them, fewer skeletons and magma cubes with the tiny ones, and `WildMobs` stops the
  packs that the game brings by itself. Not seen in the game yet: stay a while on a normal island in a Crimson Forest, and on a tiny one in a Soul Sand Valley.
- **A Large or Huge island counts for "Grow a ... island" too** (modpack only: `gyow:any_<name>_island`). Look in the game whether the step ticks.
- **Better dice** (`IslandDice`). Of islands 64 blocks apart one in three is alike now, as it should be, instead of four in five. An island that was growing during the update
  is finished with its old dice.
- **Small finds on one island in three** (Ceri's idea; Arie chose the number), `Finds.CHANCE`.
- **Water over an ocean or a river half of the time** (an idea from playing on the server): in the Forest Skyseeds together with the waterfalls, and a Wild or Explore Skyseed becomes a Meadow or a
  Frozen island there as often as an Aquatic one. The ice lake of a Large Frozen island stayed.
- **Every kind of ladder makes a Ladder Skyseed,** through the tag `skyseed:ladders`.
- **Every flower makes a Meadow Skyseed,** also the tall ones, through the tag `skyseed:flowers`.
- **Every terracotta makes a Badlands Skyseed, and every egg a Poultry one,** through the tags `skyseed:terracotta` and `skyseed:eggs`.
- **The guide says on all 80 pages how you get the recipe,** and names everything you need. Look in the game whether the long pages, such as the End City, are still easy to read.
- **No enemy with 60 health lives on a normal island any more.** The Archevoker is gone from the Wizard's Tower, the Magitech Workshop and the Evoker
  Cell there. Large and Huge islands still have it.
- **The guide and the quest "Into the Deep" say how low to throw an Ancient Skyseed,** with the numbers.
- **The quest "Coke Oven" says what goes in which slot** (modpack only).
- **A Witch guards the wizard's hut,** instead of a Cultist, which was far too strong for an island that people grow early. The brewing stand is worth
  a guard (Arie). The chest is as it was.
