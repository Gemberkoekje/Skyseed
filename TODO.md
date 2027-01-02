# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details, and has the decisions and rules that go for all of them.

What stops somebody comes first, then what puts them on the wrong track, then what only looks wrong, and then what is new.

_Last checked against `main` on 2 January 2027. Finished something? Move it to "Done" below. After a release that list starts again,
because the changelogs have it then._

## First: repairs for the next small version

All found while playing. They go out together, in a Skyseed and a Grow Your Own World. Three are built, see "Done": the bridge to a near island, the oil and lava, and the
waterfalls. The freeze of Immersive Engineering is repaired on a branch of its own, `claude/grow-0.235.1`, because that can go out at once.

1. **Decide what every key does in Grow Your Own World** (Arie, 2 January 2027). Only the modpack: `overrides/options.txt`. 102 keys and combinations are in use, and 39 of them
   do more than one thing. Another 115 actions have no key.
   - *Most likely harmless:* the two belong to different screens, such as JEI, the editor of the quest book and the creative inventory.
   - *In each other's way while you play*, going by their names, so look up in each mod when a key works:

     | Key | What it does now |
     |---|---|
     | Left Alt | Create's toolbox and tool menu, the bogey and cycle menus of Steam 'n' Rails, Create Casing's material selector, the abilities of Relics, the spell bar, looking around in an aircraft |
     | R | spell wheel, Quark's variant selector, getting out of an aircraft (and recipes in JEI) |
     | B | backpack, new waypoint, aircraft boost |
     | G | jetpack on and off, Curios (and the guide of an item) |
     | K | shaders on and off, KubeJS's list, Quark's rotation lock |
     | Z | large minimap, Quark's second hotbar, Silent Gear's previous part |
     | C | Silent Gear's next part, using a backpack from the inventory |
     | ` | vein mining, steering an aircraft with the mouse |
     | N | reload the shaders, Rechiseled's chisel |
     | M | world map, turning Immersive Petroleum's projector |
     | U | list of waypoints (and uses in JEI) |
     | End | FPS Reducer, the camera of an aircraft |
     | Middle mouse button | pick a block, zoom of the railgun |

   1. Make a list of every action: which mod, when it works (walking, flying, in a screen), and how often somebody needs it. What works only while flying may share a key with
      something that works only on foot.
   2. Propose one key for each, as a picture of the keyboard, and **let Arie choose** before anything changes. What nobody needs every day gets no key, and things that belong
      together lie together (magic, flying, the map, storage).
   3. Keep what the quests and the page say, or change it there too: they name B, E, G, H, I, J, M, R, U, V and W. J is there because V casts a spell.
   4. Somebody who already has the pack may keep the old keys. Find out what the CurseForge app does with `options.txt` in an update, and say in the changelog what to change.
   5. Let `pack.py check` say it when two actions that work at the same time get the same key, so that a new mod doesn't bring it back.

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
4. **The pages on CurseForge** (Arie, by hand): put the new texts of 0.235.0 on them (the mod and both packs), and see whether both packs show 0.235.0
   ([modpack-tools/README.md](modpack-tools/README.md)).

## Right after Skyseed 0.235.0: the modpacks

Both packs went to CurseForge on 2 January 2027. Grow Your Own World has Skyseed 0.235.0, the changed quests, twelve updated mods and **a biome finder**, Nature's Compass (Arie's idea; it goes
well with the bridge: one says where to, the other takes you there). SkySeed Vanilla only has Skyseed 0.235.0. What is left:

1. The server and everybody on it get the new pack at the same time. Until then, stay off the server with the new one.
2. A quest for Nature's Compass, and one for the Bridge island. Say in the first one that a biome also has a height: the map shows the one at the very bottom (-64), so over
   an Allium Shrubland it can say "Deep Dark". Go up, and look at the biome in F3.

A biome finder of our own is only worth it if it can do more, such as starting from what you want to find ("where does this grow?").

## At the start of the next big version

1. **Two mods of Grow Your Own World that can't simply be updated.** The twelve small updates go out with the pack for Skyseed 0.235.0.
   - **Iron's Spells 4.0.** Create: Wizardry doesn't accept it, and its makers say that addons for 3.x crash: our KubeJS addon and Reliquified have no version for it
     either. It needs a new mod, Skillcasting, and 3.x can't read its worlds, so there is no way back. Three places in the quests use `spell_container`, which it
     splits up. Look again when all three addons have a version for it.
   - **Create: Complete Immersive Aircraft 2.0.0** has a plan, see the next point.
2. **The aircraft from Create parts, 2.0.0** (Arie asked for it on 1 January 2027). Only the modpack. After the pack update that follows Skyseed 0.235.0.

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
3. **Let `pack.py sync` leave Arie's photo settings** (distance, field of view, fog) out of the packs by itself.

## Later

In this order. The first is there because a huge seed costs the most, and often gives the least.

1. **Bigger, better and more varied buildings.** More ideas, and what we learned from building, are in
   [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).
   - **A second design for more small buildings.** Six have one now (see Done). Next are the Hunter's Blind, the collapsed cabin and the fishing camp. The pictures come first.
   - The Outpost counts as a big building, but it is more of a medium one.
   - **Let the land make room for a building,** so that it can stand farther from the middle (Arie's idea). Now
     it only goes where its whole plot is almost level and inside the edge (`BuildingSpot`), so on a hill it stays on top, and a
     large one moves ten blocks at most. Cut a terrace in the slope, and let the island grow a bit where the plot is over the edge.
   - And then: **a shape for islands with a building too.** Now they are always the ordinary round hill (`rollShape` in
     `IslandGenerator`), so a Huge Explore Skyseed, which always brings a building, never has another shape. Start with the terraces
     and the hanging points, because they keep a solid middle. A crescent, a ring, a broken island and a spiral need the land to make
     room first. Found by Arie.
2. **Something new with every throw:** small finds such as a camp, a well or a lost cart, other island shapes, and a building
   chance that grows with the number of buildings. It is built in batches, see "Progress" in [SURPRISEPLAN.md](SURPRISEPLAN.md). The first
   nine have the building chance, forty finds and six island shapes. Next are the finds of the other seven terrains. Large and huge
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

For the next big version, on the branch `claude/bigger-buildings`. All tests passed on 2 January 2027 on commit 720e66e6: 26.1.2 505 (usual, and random 577428), 1.21.1 525 (usual, random 416541, and
with the content mods). Not seen in the game yet. To understand it, start by reading `BuildingMemory`, `SecondDesignTemplates`, `CaveIslandRules` and `BiomeLookRules`.

- **A huge seed always pays off** (Arie's idea). On a huge island the size comes first (`BuildingMemory.choose`): four out of five buildings are big, also while the big ones
  rest. Instead of one small building there are two or three different ones (`Company`, and `small_buildings` in the theme). Huge islands also got small buildings that
  only their smaller versions had. An ordinary huge seed still has a building only now and then, but that chance went up with the number of buildings.
- **A second design for six small buildings** (`SecondDesignTemplates`, and `pyramid()` in `DesertTempleTemplates`): bell tower, gate, standing stones, fountain, mushroom house and step
  pyramid. The pool of each building has both with the same weight, and `SecondDesignRules` checks that the loot is the same.
- **A Wild Skyseed knows the caves** (Arie, 2 January 2027). Deep Dark and Dripstone Caves give the Rocky island, Lush Caves the Forest island, each with another look and the same ores
  (`ExploreThemes`, `CaveIslandRules`). An Explore Skyseed follows the same table. Left out on purpose: moss, amethyst, pointed dripstone, sculk catalysts and shriekers, because those
  come from the Ancient or the Lush island.
- **No Wild or Explore Skyseed gives a Lush island any more** (Arie): over both swamps, and in Quark's Glimmering Weald, it is a Forest island. Moss comes from the Ancient island, and that
  way one could skip it. The ground of a Large Aquatic island over a swamp and of a Witch Hut island had moss blocks too, and has mud and moss carpet now. Left as they are: the few moss
  blocks in buildings, such as the cairn, and the ground of islands in the mossy biomes of Biomes We've Gone.
- **The biome decides the look** (Arie asked which biomes should be special, 2 January 2027). New bands in the themes of Rocky, Aquatic, Meadow, Badlands and Frozen, in three sizes, and in
  the patches for Biomes We've Gone. `BiomeLookRules` has the list. New in the code: `water` as a ground plant is a tide pool (`DecorationPlanner.digPool`), and `ice` as a water plant is a
  floe. Coral only grows over warm oceans now. Every Minecraft biome has a form with at least one seed. `strips` on a block in `surface_scatter` makes
  the calcite lie in strips. Known and left alone: in a swamp of Biomes We've Gone one or two lily pads pop off, because a tree that is planted later puts its roots in the pond. The picture
  tool no longer paints cherry and azalea leaves green.
- **Trail ruins stay something of Ancient islands.** On the first pictures they stood on nearly every huge island, because they fit everywhere.
- **A building can ask for a smaller lake** (`pond_radius` in the theme) instead of none. A fishing camp on a dry huge Aquatic island looked odd.
- **The ground of a building leaves the bank of a pond alone** (`Groundwork.findBanks`, for islands planned since `IslandDice.NOW`). It was already wrong in 0.235.0, most often on a
  Large Desert island. Islands that exist stay as they are.

Since 0.235.0; these go out with the next small version. Not seen in the game yet. All tests passed on 2 January 2027: 511 on 1.21.1 (usual, random 689307, and with the
other mods) and 491 on 26.1.2 (usual, random 503073).

- **A bridge goes to an island that is close by** (Arie, 2 January 2027), also with less than 8 blocks of room, and climbs or goes down to where one can step onto it: one
  block up for every two along. Is the island too high for that, then it is as before: a bridge of 8 blocks or more ends against its side, and a shorter one gives the seed back.
  The top of a wall doesn't count as land.
- **Oil and lava stay in the island.** Pockets only grow where there is rock all around, and `OrePlanner.shutIn` closes what a cave, a crater or a shaft opens later. A
  pool of lava at the very edge is closed too; water may still run over there. A cellar of a building comes after all that, and could still open a pocket. Nobody has seen that.
- **Waterfalls start at the very edge** and run down the side. An island that was growing during the update is finished as it was begun (`IslandDice.LIQUIDS_STAY`).

Went out with Skyseed 0.235.0 and both packs. All tests passed on 2 January 2027: 507 on 1.21.1 (usual, random
719501, 425000 and 45192, and with the other mods) and 487 on 26.1.2 (usual, random 90881 and 266261).

- **A Bridge island, small and Large** (Arie's idea). Both work in the game (2 January 2027). The modpack has no quest for it yet: one belongs in the chapter
  "land", after the Ladder island.
- **Tiny and normal Nether islands are less dangerous** (Arie). No hoglin or ghast comes with them, fewer skeletons and magma cubes with the tiny ones, and `WildMobs` stops the
  packs that the game brings by itself. Not seen in the game yet: stay a while on a normal island in a Crimson Forest, and on a tiny one in a Soul Sand Valley.
- **A Large or Huge island counts for "Grow a ... island" too** (modpack only: `gyow:any_<name>_island`). Look in the game whether the step ticks.
- **Better dice** (`IslandDice`). Of islands 64 blocks apart one in three is alike now, as it should be, instead of four in five. An island that was growing during the update
  is finished with its old dice.
- **Five finds on Rocky islands** (Arie asked for one more batch): mine cart, boulder with a drawing, balanced stone, goat on a ledge, pickaxe rack. Look in the game how the pickaxes stand
  against the wall, and whether the cart goes round if you push it: a picture can't show that.
- **Better ground under a building** (`Groundwork`; the entrance and the bridge are Arie's ideas). A building says in its theme which side its front is (`front`, north if it doesn't). The
  test on the old round ground is gone, `GroundRules` came in its place. Not seen in the game yet.
- **Small finds on one island in three** (a friend's idea; Arie chose the number), `Finds.CHANCE`.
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
