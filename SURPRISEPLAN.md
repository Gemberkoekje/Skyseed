# SURPRISEPLAN — something new with every throw

Every throw should have something the player hasn't seen before. It may be as small as a hay bale or a well, up to the big buildings that are
mostly in the game already. It is built in batches of four to six: first pictures, then a yes from Arie, then building.

**Batches 1 to 8 are built: the building chance, thirty-five finds and six island shapes.**

_To understand this, start by reading "What a throw becomes" below, then
[Finds.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/Finds.java) (what the rest of the mod calls),
[FindMemory.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/FindMemory.java) (the chances) and
[FindPlanner.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/FindPlanner.java) (where it stands). The tests are in
[FindRules.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/FindRules.java)._

- [Progress](#progress) and [how to add a find](#how-to-add-a-find)
- **Built:** [what a throw becomes](#what-a-throw-becomes), [A. finds](#a-finds), [B. the building chance](#b-a-building-chance-that-grows-along),
  [C. island shapes](#c-island-shapes)
- **Still to build:** [the finds of the other terrains](#the-first-75) and [from mods](#finds-from-mods), [D. looks](#d-more-looks),
  [E. for later](#e-for-later), [F. the Wool Carousel](#f-one-of-a-kind), [G. more on big islands](#g-more-on-big-islands)
- [Pitfalls](#pitfalls) and [where everything is](#where-everything-is)
- [Still to choose](#still-to-choose)

## Progress

| Batch | What | State | Pull request |
|---|---|---|---|
| 1 | The building chance (B), the engine for finds with its memory, setting and list in the debug menu, and six finds: lost cart, camp, small well, lantern on a post, chest on a chain, balloon | built | [#111](https://github.com/Gemberkoekje/Skyseed/pull/111) |
| 2 | Cat on a barrel, dog with a kennel, travelling trader's rest, bee stand, armour stand with one odd piece | built | [#117](https://github.com/Gemberkoekje/Skyseed/pull/117) |
| 3 | Picnic, stargazer's spot, board game, music corner, workbench with a job half done | built | [#120](https://github.com/Gemberkoekje/Skyseed/pull/120) |
| 4 | Firewood, signpost with a bit of path, row of decorated pots, pet's grave, kite in a pole | built | [#122](https://github.com/Gemberkoekje/Skyseed/pull/122) |
| 5 | Fallen column, half a wall with scaffolding, seesaw, rope ladder over the edge | built | [#123](https://github.com/Gemberkoekje/Skyseed/pull/123) |
| 6 | Shapes: terraces, crescent, ring, broken in two, hanging points, and a new one, the spiral | built | [#132](https://github.com/Gemberkoekje/Skyseed/pull/132) |
| 7 | The forest: swing, tree stump, hut in a tree, den of branches, fox on its hollow log | built | [#130](https://github.com/Gemberkoekje/Skyseed/pull/130) |
| 8 | The meadow: hay bales, scarecrow in a small field, beehives in a row, shepherd's bench, sunflower maze | built | [#134](https://github.com/Gemberkoekje/Skyseed/pull/134) |
| 9 | The rocks: mine cart on ten blocks of rail, boulder with a drawing, balanced stone, goat on a ledge, pickaxe rack | built, for 0.235.0 | |
| 10-16 | Five finds for each of the other seven terrains, one terrain at a time | | |
| 17-23 | The mod finds, and mod versions of ordinary ones | | |
| after that | Looks (D), needle and neighbours with part E, and last the Wool Carousel (F), first as a rough test | | |

**The order after batch 16:** more on big islands (G) can come at any time now. Then the finds from mods, looks (D), the needle and the
neighbours with part E, and the Wool Carousel (F) last.

### How to add a find

1. Draw it in a templates class such as
   [FindTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/FindTemplates.java), in oak and cobblestone. The
   lowest layer takes the place of the ground. Every later batch gets a class of its own, called from `DevStructureGenerator`.
2. Write its file in `data/skyseed/skyseed/find/` ([what can be in it](docs/theme-files.md#find)) and its name in `en_us.json` if the
   file name isn't good enough.
   - **Somebody at home?** Put them in the structure file as an entity, as
     [LivingFindTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/LivingFindTemplates.java) does. They
     look south, like the front of the find, and turn along with it. What differs per island goes in `guest`, names in `names`.
   - **Something to read?** Put a sign in the structure file, and the key of its text in `signs`. The text itself goes in all
     seven language files. It has to be short: 60 pixels on a hanging sign, 90 on any other. A test measures it. A sign with two
     lines has both keys, with a space between them.
   - **A tree of its own?** Its leaves should be alive, so that they fall when somebody cuts the trunk. Call `alive` in
     [ForestFindTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/ForestFindTemplates.java): it tells every
     leaf how far its log is, and stops when one is too far away.
   - **Over the edge?** Say `"place": "edge"`. The row at the north side of the file (z = 0) stands on the island, and everything
     south of it hangs outside. [QuietFindTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/QuietFindTemplates.java)
     has three of them.
3. That is all. The debug menu, the island check (`theme@biome@seed@@find`) and the tests pick it up by themselves.
4. Look at it on grown islands, on earth, sand and snow. The pictures showed many things that no test did.

## What a throw becomes

Every throw rolls five things that don't depend on each other. That is where most of the variety comes from.

1. **Shape** — one of seven (part C).
2. **Look** — which trees, plants and ground (part D). Only 13 of the 227 biome entries have more than one; Forest, Desert and Aquatic have
   one basic look.
3. **Building** — a chance that grows with the number of different buildings (part B).
4. **Find** — always one, and usually one this world hasn't had yet (part A).
5. **Version of the find** — its wood, its load, its direction (part A).

The find and the shape have dice of their own, so everything else on the island grows as it did, and the fixed test islands stay the same.

## A. Finds

A find is something small that tells a little story: a camp somebody left, a cart that lost its load, a swing in a tree.

![Sketches of fourteen finds](images/surprise/finds.jpg)

### The world remembers, but you can't predict it

This matters more than how many finds there are. **Every throw that doesn't bring a certain find makes that find likelier next
time.** A find that just came starts again at zero. Nothing is ever certain.

- **The chance grows with the square of the number of throws since it last came.** One that was 40 throws ago is 16 times as
  likely as one that was 10 throws ago.
- **A find this world hasn't had weighs three times as much.** That is the head start for new things.
- **No find ever gets more than half the chance,** not even the last new one after hundreds of throws.
- **One memory per world.** Players who work together see each other's islands anyway, and everybody starts on the same island.
  If players can start somewhere else one day, each starting place or team can get its own memory.

Share of throws that bring a find the world hasn't had, against picking by pure chance:

| Finds | How it picks | Throw 1-25 | 26-50 | 51-100 | 101-200 |
|---|---|---|---|---|---|
| 40 | pure chance | 63% | 25% | 10% | 5% |
| 40 | **growing chance** | **89%** | 42% | 14% | 1% |
| 75 | pure chance | 73% | 39% | 21% | 11% |
| 75 | **growing chance** | **94%** | **71%** | 46% | 11% |
| 110, with mods | pure chance | 84% | 60% | 37% | 16% |
| 110, with mods | **growing chance** | **98%** | **90%** | 62% | 27% |
| 150 | pure chance | 89% | 71% | 52% | 28% |
| 150 | **growing chance** | **99%** | **95%** | **84%** | 39% |

**Since 0.235.0 only one island in three gets a find** (`Finds.CHANCE`), because one without felt like bad luck. An island without one doesn't count for the memory, so
read "throw" here and below as "island with a find": in the game it takes three times as many throws.

_Simulated: ten kinds of terrain, thrown equally often. With 75 finds, 25 can come anywhere and each terrain has five of its own.
With two players the throws go twice as fast, because they share the memory._

- **Can you guess the next one?** Somebody who knows the whole list and kept count would be right 5% of the time at first, and 25%
  after a hundred throws. With the mod finds that is 2% and 16%.
- **The last new one** of your terrain has a chance of 26% after 25 throws and 46% after 100, and it stops at 50%.
- **Repeats stay away by themselves:** fewer than 1 in 100 repeats come within ten throws, against 29 in 100 by pure chance. Half
  of them take more than 50 throws.
- **Why not simply "always a new one"?** That was the first idea. It gives a few more new ones, but after the last one it would
  repeat them all in exactly the same order.

After the last new find, the versions, shapes and looks still change. Finds that are added later start counting from the moment a
world first knows them, so they mix in among the others instead of all coming at once.

What a debug seed grows doesn't count for the memory. After a crash the same find and building come back, even if the mods or the chances
changed.

### Where it goes

| Size | Ground | Examples |
|---|---|---|
| Tiny | 1 block, or hanging from the edge or the underside | a lantern on a post, a pot with a flower, a chest on a chain |
| Small | up to 5x5 | camp, cart, picnic, scarecrow |
| Medium | up to 7x7 | well, balloon that came down, swing with its tree |

- **The building comes first.** A find only goes where there is room beside it, with at least one block in between. If it doesn't fit there,
  another find comes, and if nothing fits, everything gets another turn. Tiny always fits.
- **An island that is about something else only gets a tiny find:** those with a building of their own, a ladder shaft or a twin.
- **Ladders and waterfalls stay free.** Nothing of a find comes in the column of a ladder or in front of one, or in or beside the water of an
  island one goes down by water.
- **Trees keep one block away,** three from everything that is more than five high, and three more on the front of a find, so that one sees it.
  Branches under something of a find are cut away. Cactus and berry bushes make way: nobody camps next to a cactus.
- **The edge** needs three blocks of the rim in a row at about the same height. One can walk there from the island, and there is nothing but air
  outside. A find rather hangs from a corner that sticks out than in a notch.

### Versions: one design, many finds

- **Wood and stone from the surroundings,** also for biomes of other mods: the same cart is spruce in a taiga and acacia on a savanna.
- **A part that varies:** the cart carries melons, wool, barrels, pots or hay. A version can bring its own loot, names and texts.
- **Direction:** four ways round.
- **What can't live there stays away:** no moss, ferns or wild flowers on sand, ice and snow, and mushrooms only with the forest floor they grow
  on. A path is of gravel there, and a field stays a field.

### Who is there

- **A cat or dog sits and waits until somebody tames it.** It doesn't run away, hunt or disappear, and nobody can push it off its place. It
  gets up when it is hurt, angry or in the water, and when somebody takes it along on a lead or in a boat. The barrel always has enough fish or
  bones for a few tries.
- **A fox or chicken stays until somebody disturbs it:** by hurting it, coming close without sneaking, or bringing something it likes to eat.
  From then on it is a wild one like any other. In creative it never minds.
- **A sheep, a chicken on the ground or a trader only stays within five blocks.** The trader has the game's own two days, and leaves with his llama.
- **Coats fit the island:** a snowy or ashen dog in the snow, a striped or spotted one in the desert.
- **Hives start with three bees each,** as a nest on a tree does.

### What it is like

- Each looks as if somebody lives nearby, was doing something for fun, or left some time ago, and you can guess what they were doing.
- **What you can use, works:** the music corner plays a tune when you walk past, a board game can be finished, one can sleep in the shepherd's
  cart, and a ladder that lacks its lowest rungs has new ones in the barrel.
- **Everybody reads a sign in their own language.** The sign holds the key of its text.
- **Leaves live with their tree.** Cut the trunk and they fall. An axe in a stump falls out when its wood goes.
- **A camp and the shepherd's cart have a real sleeping bag** with Sophisticated Backpacks, and carpets without it. That mod takes a bag away
  unless the bag and the backpack know each other, so
  [SleepingBags.java](src/main/java/dev/gemberkoekje/skyseed/compat/SleepingBags.java) does what the mod does itself. If that ever fails,
  the carpets stay and the log says so.

### Lucky is fine, a step up is not

I worked out what you could make with the blocks of a find that you couldn't make before. About a dozen finds bring something
early, and **that is allowed**. A player may be lucky and find mushrooms where they don't belong. It
is a side step, not a step up.

| Lucky, and fine | A step up, so never in a find |
|---|---|
| mushrooms on a stump, and with them the Mushroom seed | diamonds, and materials from the Nether or the End |
| sand from a sandcastle, water from a well, a few bees, a block of slime | sky stone, presses, essences and the Upgrade Orb |
| a saddle, a skillet, a cogwheel, some treated wood | steel |
| a simple machine that works, such as a handcar | a machine far beyond where the player is, such as the best aeroplane |
| rice, onions and other crops | waystones, because a quest is about the first one |

- **Blocks that only give themselves back are fine,** even if they were made with something from the right-hand column: a jukebox,
  a quartz pillar, a paper lantern. You can't make anything else from them.
- **Machines may work,** as long as the player could conceivably have had one by then, within reason. The handcar just drives.
- **Two mod finds keep to this list:** quartz only grows on Rocky and Ancient, which have it in the ground already, and the
  scaffold with a lamp is made of wood instead of steel.
- **Never emeralds:** one makes a Hamlet seed. **Never a lightning rod:** it draws in lightning from 128 blocks around, on islands full of wood.
  A test watches for both, and works out what you can make with everything in a find, also with what an armour stand wears.

### Rules

- A find **never gives a step up** (see above). A chest holds food or decoration. Only something of which there is one may bend
  this (part F).
- Nothing dangerous. Enemies belong to the buildings.
- A setting turns finds off, for pack makers.

### The first 75

Built: all of Anywhere, Forest, Meadow and Rocky. The other seven terrains are batches 10 to 16.

| Where | Finds |
|---|---|
| Anywhere (25) | camp for the night, lost cart, firewood, small well, picnic, stargazer's spot, fallen column, lantern on a post, signpost with a bit of path, workbench with a job half done, row of decorated pots, bee stand, cat on a barrel, dog with a bowl and a bed, travelling trader's rest, armour stand with one odd piece, table with a board game, music corner, half a wall with scaffolding, pet's grave with flowers, kite in a pole, balloon that came down, seesaw, chest on a chain underneath, rope ladder over the edge |
| Forest (5) | swing, tree stump with an axe mark and mushrooms, hut in a tree, den of branches, fox on its hollow log |
| Meadow (5) | hay bales, scarecrow in a small field, beehives in a row, shepherd's bench with one dyed sheep, sunflower maze of 7x7 |
| Rocky (5) | mine cart on ten blocks of rail, boulder with a drawing, stone balanced on a stone, goat on a ledge, pickaxe rack |
| Desert (5) | dried-up well, half-buried skeleton, sunshade with a carpet, broken jars, camel's resting place |
| Badlands (5) | gold washer's trough, cow skull on a post, wanted board, hitching rail, stack of terracotta tiles |
| Aquatic (5) | jetty with a rod, rowing boat on the shore, washed-up barrel, crab pots, sandcastle |
| Frozen (5) | snowman, sledge, ice fishing hole, frozen-in chest, igloo that was never finished |
| Lush (5) | overgrown statue, tea table in the ferns, axolotl puddle, hammock, hanging garden underneath |
| Mushroom (5) | mushroom ring, tiny door in a big mushroom, snail trail of slime, mushroom stools round a table, mooshroom with a flowerbed |
| Ancient (5) | cracked urns, stair to nowhere, sculk around a bell, stone head, dig with a brush and a grid |

Everything on this list stays: every find adds flavour. Nether and End come later, with their own finds.

**Minecraft's own small structures work too,** and are a quick way to more. Eight were tried on real islands and all grew, among them the archery
targets, the tent and the cage of the pillager outpost, and a skull and a spine of bone that fill a small island. Some stand a block too deep, so
set the height for each. Of its small features only piles of hay, melons or ice, the pumpkin patch (which has another name on 26.1.2) and mossy
boulders work. The desert well and the geode don't appear, and the fossil leaves a hole in the ground.

### Finds from mods

![Sketches of fourteen finds with blocks from the modpack](images/surprise/modfinds.jpg)

A mod adds finds in two ways:

- **Finds of its own**, which only come if that mod is there.
- **Mod versions of ordinary finds.** The lost cart carries tomato crates and cocoa sacks, the camp has a hammock, the picnic has
  proper chairs. This is the cheapest way to more variety, because the design exists already.

With the modpack that makes about 110 finds. The first 50 throws then nearly all bring a new one.

| Mod | Blocks worth using | Finds |
|---|---|---|
| Farmer's Delight | crates, bales, baskets, hammock net, canvas signs, wild crops | harvest, cook's camp with hammock, market stall, rice field of 3x3, wild vegetable patch |
| Quark | paper lanterns, stools, hedges, crates, sacks, glowing mushrooms, crystals | lantern garden, glowing ring, hedge corner with a bench, feeding trough, crystal in a boulder |
| Create | cardboard, postbox, desk bell, cuckoo clock, table cloths, seats, sails | undelivered post, tea for four (with Interiors), clockmaker's table, kite of sails, broken cogwheel in the grass |
| Create Deco, Design n' Decor | containers, coin stacks, catwalks, supports, lamps, warning signs | lost container, viewpoint of catwalk over the edge, street lamp in the middle of nowhere, fenced-off hole with warnings |
| Steam 'n' Rails, Bells & Whistles | platform, handcar, signal, chimneys, buffers | tiny station, end of the line, handcar on ten blocks of rail |
| Immersive Engineering | treated wood, crates, cushions, balloon, cage lamps, core sample | workmen's break, weather balloon on a rope, survey spot, scaffold with a lamp |
| Iron's Spells | braziers, book stacks, pedestal, firefly jar | failed ritual, mage's reading spot, firefly jars on a stump, brazier on a cliff |
| Biomes We've Gone | glow bottles, wreaths, flower bushes, pale pumpkins, reed thatch, rocks in many colours | glow bottles in a tree, wreath on a post, pumpkin patch in pale colours, reed shelter, giant flowerbed |
| Applied Energistics | quartz clusters and lamps | quartz growing out of a rock, lamp on a quartz post |

- **Mostly decoration.** A simple machine may work, see "Lucky is fine" below. No waystones: the player should make the first one.
  Sky stone, processors and essences stay out as well, like in the ruined mod buildings.
- **Check what a block does before using it.** The first sketch had an armour pile from Iron's Spells in it. It looks harmless, but
  breaking it spawns a Keeper, one of the heaviest enemies of that mod. The gunpowder barrel of Immersive Engineering can explode.
- **More than one mod in a find** is fine, as in the tea table. It needs both, so most finds should make do with one.
- **Test it with and without the mod.** Without it nothing may show up, not even as a gap.
- Mod finds are for whoever has those mods on 1.21.1. On 26.1.2 they show up by themselves once a mod is there under the same name.

## B. A building chance that grows along

The 5% was chosen because there weren't many different buildings yet, and not every throw should have something big. The more
different buildings there are, the higher it may become. So the chance follows from the list itself:

**1.5% for every different building that can come here, never below 5% and never above 20%.**

| Seed | Buildings without mods | Chance | In the modpack | Chance |
|---|---|---|---|---|
| Frozen | 2 | 5% | 2 | 5% |
| Forest | 2 | 5% | 4 | 6% |
| Meadow | 4 | 6% | 10 | 15% |
| Rocky | 4 | 6% | 11 | 16.5% |
| Huge Rocky | 7 | 10.5% | 14 | 20% (21% without the cap) |

- Only buildings that fit the biome count, and only those whose mods are there. A biome with its own building, such as the trail
  ruins in a taiga, adds one.
- **Adding a building hardly makes the others rarer any more**, except on the seeds that sit at 5% or 20%.
- The Explore seed keeps its certain building.
- The cap (`MOST_BUILDINGS` in `IslandGenerator`) only touches Huge Rocky now. It keeps a building special when many more are added.
- Big ones such as the citadel stay rare through their weight, except on huge islands: a huge Skyseed costs a lot, so there they
  weigh several times more, and at least four out of five buildings are big ones (test `huge_islands_get_big_buildings`).

### The memory for buildings

_To understand this, start by reading
[BuildingMemory.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/BuildingMemory.java), then `rollWeighted` in
[IslandGenerator.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/IslandGenerator.java). The tests are in
[BuildingMemoryRules.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/BuildingMemoryRules.java)._

A meadow and then a desert shouldn't bring practically the same distillery back to back (Arie). A memory like that of the finds, where
something gets likelier for ever, would make the citadel certain as soon as you've had all the others. So this one only takes away:

- **The building that came last can't come next,** on whatever island, as long as another one can. After that its weight grows back
  with the square of the number of other buildings, and after eight it is whole again. It never gets more than its own weight.
- **How often a building comes doesn't change,** only which one it is.
- **Large and small count as the same one.** The part of the pool's name before the `/` says which building it is, so give the
  versions of one building the same folder.
- One memory for the whole world, and the Explore Skyseed uses it as well. What a debug seed asks for doesn't count.
- An island that is still growing keeps its building after a crash, also if the memory has moved on.

Worked out for 60,000 buildings in a row:

| Throwing only | The same one twice in a row | Now | Its rarest building | Now |
|---|---|---|---|---|
| Huge Rocky, without mods | 15% | 0% | 3.4% | 3.5% |
| Huge Desert, in the modpack | 18% | 0% | 11% | 15% |
| Huge Badlands, in the modpack | 12% | 0% | 2.7% | 2.9% |
| all huge islands in turn, in the modpack | 4% | 0% | 0.2% | 0.2% |

An island where only one building can come still gives that one twice in a row.

**Large buildings aren't unique.** A given one comes on about 1 in 90 Huge Rocky islands, or 1 in 18 with a huge Explore Skyseed in the
mountains, and those islands are worth much more than its machines. Once per world would also mean that on a server only the first player
ever gets one. The Wool Carousel stays the only thing of which there is one.

## C. Island shapes

![Today's shape and seven others](images/surprise/shapes.jpg)

Terraces, crescent, ring, broken in two, hanging points and the spiral are built, beside the ordinary one.

- **Four in ten are ordinary, and each other shape is one in ten.** Beside a pond only the hanging points come, two in ten: on the others the
  water would run out. With a river or a waterfall over the rim the island is always ordinary.
- **An island with a building, a village, a ladder, a portal or a meteor is ordinary.** So is one with a radius below 6: there a hole or a bay would
  cost too much ore. TODO.md has the wish for shapes with a building too.
- **As much ground and rock as an ordinary island.** The rim moves outward until there is as much ground, and the underside hangs deeper or less
  deep until there is as much rock. So there is about as much ore too, and no shape is better than another.
- **The bridge of a broken island is a trunk of a tree that grows on it,** also of trees from other mods. Where there are no trees it is a bar of
  the island's own rock.
- **Trees stand on the third block from an edge or further in,** and on a small island on the second. Where an island is narrow everywhere,
  they stand where it is widest.
- **The world doesn't remember shapes,** and there is no setting for them. With seven of them the dice do well enough.
- **Large and huge ones reach far:** a huge spiral climbs 23 blocks, and points can hang 60 below a huge island. The search for room looks at the
  blocks of the plan, so it knows the real outline.
- **What a debug seed asks for goes before the pond.** That island comes up dry, and the menu says that the normal game never does it.
- **Only what you see from above counts.** A flat underside or an arch hardly showed in the sketches.

**Still to build,** with pictures first:

- the needle and the small neighbours, with part E;
- for one kind of island: a mesa, basalt columns, an iceberg, dunes, a volcano, a hidden valley, mushroom shelves, a skull;
- for any island: shattered, a serpent, a stone arch, a paw print.

## D. More looks

Only data, no code: more entries under `variants`. Every basic island gets at least three, and each common biome at least two.

- **Forest:** old oaks with moss, a clearing with one big tree, felled wood with stumps, autumn colours, young trees.
- **Desert:** dunes, cracked ground with dead bushes, a green patch, sandstone ribs.
- **Aquatic:** reeds, a sandy beach, water lilies, kelp and coral.

## E. For later

- **When you throw it:** fireflies and glowing mushrooms at night, puddles in the rain, a pumpkin at the end of October.
- **A book that collects them,** with a page for each find. That turns variety into a hunt, and tells you what you still miss.
- **Animals that do something:** two goats on a needle, ducks in a row, a parrot on the swing.
- More designs for one building. That is on the list for later versions of [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) already.

### Buildings and towns with mod decoration

Buildings and towns can have versions with the decoration of a mod: paper lanterns along a village street, proper chairs in the
cottages, catwalks round the factory. Each one must also be complete without that mod. There are two ways:

| Way | For | Without the mod |
|---|---|---|
| **Swap single blocks** | small touches: a lantern becomes a mod lamp, a stair becomes a chair | the ordinary block just stays |
| **Two versions of the building** | when the mod really changes the look | the ordinary version grows |

- **The building file always holds the ordinary block,** and the mod block replaces it when the building is placed. Never the other
  way round: Minecraft turns a block it doesn't know into air, so that would leave holes.
- **Both ways can work without much new code.** A second list of pieces, such as `trade_post/lots_quark`, points to the same
  building files with a swap list, or to files of its own. NeoForge can skip a data file when a mod is missing, so without Quark
  that list doesn't exist. The code takes it if it's there, as it already does for the `_nether` versions of buildings.
  This was looked up in the code of 1.21.1 and not tried yet; 26.1.2 still has to be checked.
- **Several mods at once:** one swap list per mod, so that they add up. Two versions only for one mod or one fixed pair, otherwise
  the number of versions explodes.
- **A swap must fit:** the same size and the same place to stand, and the block may not do anything by itself. The rules for mod
  finds hold here too.
- Finds use the same two ways, so whatever the finds from mods need can be used for the buildings later.

## F. One of a kind

Something so special that a world gets it once: rare, only on huge islands, and **out of the rotation for good once it has been
found**. The first one is a machine that does a lot of work for nothing.

### The Wool Carousel

A Rube Goldberg machine that really runs. White wool goes round, and comes back as exactly the same white wool. **Eight pieces are on
the tour at the same time**, one for every stretch, so something happens wherever you look.

Nearly every step does something to the wool, and **every stretch to the next step moves it in another way**.

| Step | What happens to it | How it gets to the next step |
|---|---|---|
| 1 | a fan blowing through red dye turns the white wool red | on a belt |
| 2 | a fan blowing through water washes it white | down a staircase of droppers and hoppers, click by click |
| 3 | a fan blowing through blue dye turns it blue | up a glass tube, blown by a fan |
| 4 | nothing, it only waits for its turn | thrown across a gap by a weighted ejector |
| 5 | the crusher shreds it into four string, and the colour is gone | up a steep conveyor of Immersive Engineering |
| 6 | the string is packed into a parcel | hanging from a chain, until a frog snatches it off with its tongue |
| 7 | the frog unpacks it, and a press makes one white wool of it | a mechanical arm picks it up |
| 8 | a board counts the wool that comes past | the arm puts it back on the belt of step 1 |

The dye comes from Create: Dragons Plus, the crusher and the conveyor from Immersive Engineering, the droppers and hoppers from
Minecraft and the rest from Create.

- **The tube is a chute with a window.** A real item pipe isn't in use in the modpack: Quark's copper pipe is the only one, and it
  is switched off. Create's glass pipes only carry liquids, so they would suit the honey below.
- **More ways to choose from,** if one of these turns out badly: a mine cart with a hopper, a funnel, a water slide in a closed
  gutter, a sticky piston that pushes a block along.
- **Why eight pieces**: if one gets lost, seven go on and the player still sees
  it work. You also see red, white and blue wool, string and a parcel all at once.
- **Why not more:** in the end they may all bunch up in one place. Eight wool makes 32 string, and that fits in one stack. So
  nothing ever gets too full, even if everything arrives together.
- **A few pieces together are no problem.** A parcel then holds 8 string instead of 4, and the press makes two wool of it. After a
  loss, a few string may stay behind in the press. The next parcel adds to them, so they don't block anything.
- **Extra wool doesn't help against a part that jams,** because then everything stops behind it. That is what the test below is for.
- **Nothing is lost or gained,** so it never stops and never gives anything for free. Checked in the recipes of the modpack on
  29 December 2026. Only the crusher of Immersive Engineering gives four string for a wool. Create's millstone gives one, and its
  crushing wheels two or three, so the wool would run out.
- **It uses nothing up.** Fans don't use dye or water. Water wheels drive the Create parts, by estimate two large ones. The crusher
  needs power of its own, for example from a water wheel of Immersive Engineering.
- **You can play with it.** Take a piece out and the rest goes on. Take them all out and it stops, until somebody puts wool of any
  colour back.
- **The dye fans colour animals as well,** so a sheep in the wrong place keeps changing colour.
- **It needs three mods:** Create, Create: Dragons Plus and Immersive Engineering. Without one of them it never comes.
- **Room:** no more than the citadel takes, about 30x30.

### What it may give away

This is the one place where a find or a building **may break the rule about steps up a little**. It is
rare, it comes once, and it stands on a huge island. So whoever takes it apart may end up with **a few machines they weren't ready
for yet**.

- **At most three of those.** Now they are the crusher and the mechanical arm.
- **Only machines.** No stacks of steel or brass beside them, and no chest with more.
- **Still never:** the presses and the sky stone of Applied Energistics, essences and the Upgrade Orb, and waystones. Quests and
  whole parts of the modpack are built round getting those.
- **It is a choice for the player:** a machine that runs for ever, or its parts. The hidden advancement says there is only one, so
  nobody makes that choice by accident.

### A possible second one: the Honey Round

With only Create. Four bottles of honey are drained. The empty bottles go one way. The honey runs through glass pipes, so you see
it flow, and is pressed into a block. A mixer makes four bottles of honey out of the block and the bottles. This loop splits in two
and meets again.

### Rare, and then gone

- **A roll of its own,** before the ordinary building. It takes nothing away from the chance of the other buildings.
- **The chance grows,** like that of the finds: 0.2% more with every huge throw that doesn't bring one, and never above 5%.

| Huge throws | 10 | 25 | 50 | 100 |
|---|---|---|---|---|
| A world that has found it | 10% | 48% | 86% | 99% |

- **With several of them,** each one leaves the rotation when it's found, and the count starts at zero again. That keeps them
  apart. When all have been found there is nothing left to roll.
- **It counts as found when the island is there.** If the seed comes back because there was no room, it stays in the rotation. It is
  set aside while the island grows, so that two throws at the same time can't both bring it.
- **Tell the players** that there is only one, with a hidden advancement. Otherwise somebody takes it apart and expects another.
- **One for the whole world,** like the memory of the finds.
- **The debug seed can always grow it,** and that doesn't count as found.
- **Test** that it never comes a second time, also after a restart, and that it still can after a throw that gave the seed back.

### Try this first

Nobody has run the machine yet. Before anything is drawn, a rough version has to show on the test server that it:

- starts by itself when the island grows, and still runs after the server has restarted;
- goes on after everybody has left and come back;
- has done a few hundred rounds and still has all eight pieces, without jamming;
- goes on with seven after one is taken out, at every step, also when only part of its string is taken;
- copes with all eight arriving at the same step together;
- never leaves anything lying loose, because that disappears after five minutes;
- stops tidily when somebody takes all the wool, or puts in far too much.

The droppers, the frog and the arm are the parts most likely to go wrong: droppers need a beat of redstone, the frog needs an address
and the arm remembers its places. All of that has to come along in the building file.

## G. More on big islands

A huge island has about thirteen times the ground of a small one, but gets one find and at most one building, often a small one.
So: **use the small finds and small houses again on large and huge islands, several at a time.** This is a design; nothing of it is built. It can
begin now that there are more than 25 finds.

### How much

| Island | Finds | Small house |
|---|---|---|
| Small | one, as in part A | none |
| Large | one, and a second one on about half of them | on one in four, if there is no other building |
| Huge | three to five | on about half, and now and then two |
| Hills, such as Huge Rocky | one or two, and tiny ones | only on the top, if there is no other building |

These amounts are a proposal. At least four blocks stay free between two things on a large island and six on a huge one, and two
along the edge. What doesn't fit becomes a size smaller, or doesn't come.

### Does it fit?

Calculated with the shapes from the island files, 400 islands of each kind, with the building still in the middle. The number says
on how many of them it fits.

| Island | What is in the middle | One small find | Two small finds | House and small find | House, medium and two small finds |
|---|---|---|---|---|---|
| Large Meadow | nothing | 100% | 90% | 47% | |
| Large Forest | nothing | 100% | 100% | 81% | |
| Large Forest | a small building | 63% | 40% | 0% | |
| Large Rocky | nothing | 100% | 2% | 0% | |
| Huge Meadow | nothing, or a small building | 100% | 100% | 100% | 100% |
| Huge Forest | a pond | 100% | 100% | 86% | 84% |
| Huge Lush | a pond | 100% | 100% | 76% | 70% |
| Huge Rocky | nothing | 100% | 84% | 47% | 1% |

- **Huge islands have plenty of room.** One building, one house and three finds together cover about a seventh of the ground.
- **Hills are the exception.** Large and Huge Rocky have hardly any level ground beside the top. Tiny finds always fit.

### One new thing, and old acquaintances

- **Only one find per throw may be new.** The extra ones come from those this world has had before. Otherwise the big islands would
  use up everything new too quickly:

| Extra finds | Throw 1-25 | 26-50 | 51-100 | 101-200 |
|---|---|---|---|---|
| none, as in part A | 94% | 71% | 46% | 11% |
| **only ones the world has had** | **98%** | **88%** | 48% | 4% |
| any | 90% | 57% | 13% | 0% |

_Share of throws with something new. Simulated with 75 finds, where one throw in three is a large island with one extra, and one in
three a huge island with three._

- They share the memory of part A: an extra find starts again at zero too. That is why new ones even come sooner.
- Never the same find twice on one island. Its version differs from last time where possible.
- A world that hasn't had many finds yet just gets fewer extras.

### Small houses

- **Buildings that exist already,** up to about ten blocks wide: tool shed, collapsed cabin, farmstead, hunter's blind, cairn,
  overgrown well, fishing camp, prospectors' camp, igloo, abandoned cottage and the cottages of the hamlet. The cabin, the well and
  the fishing camp don't come on any huge island today.
- Each one only on the terrain it belongs to.
- **It is a house, not a treasure.** As an extra it comes without monsters or villagers, and its chest holds food or decoration. So
  the buildings with real loot stay as special as part B makes them, and an extra house doesn't count for their chance.
- No machines, spawners or bosses as extras.

### What the code has already

- `BuildingSpot` finds a place for a building anywhere with enough dry and level ground, and levels the plot at the height of the ground
  there. It has to learn to keep off what stands there already, and to spread several things over the island. With the building off to one
  side a small find fits next to it on 94% of the large Forest islands instead of 63%.
- An island plan holds a **list** of building sites, each with its own spot. The check for free space and the moving of trees go through that
  list, although there is never more than one on it.
- Finds are kept as a list as well, also in a saved world. `Finds.byChance` can be called again for the next one and stays away from the ones that
  are there, and `FindMemory.isNew` tells whether the world ever had one.
- `PendingIsland` stores a list of finds, but only one building. The extra houses have to be added, in a way that islands saved before keep
  working.
- The dice of the finds decide this too, so the rest of the island comes out as before.
- The debug seed's menu gets a choice for the extras: none, as usual, or as many as fit.

### Tests it needs

- Nothing stands in or on something else, in a pond, over a cave opening or closer together than the table says.
- Two hundred huge throws: never more than one new find per throw, never the same one twice on an island.
- Extras hold no treasure, monsters or villagers.
- Portals still line up on both sides, and ladder shafts stay free.
- Growing a huge island doesn't take noticeably longer.

## Pitfalls

### Blocks

- **A beam of slabs** climbs half a block per step. A post under it or a chain on it needs a *bottom* slab there. A lantern can't hang from a top
  slab, and a ladder can't stand against one or on a path.
- **Snow** doesn't stay on a roof of bottom slabs. It is kept off note blocks and paths, because a note block with anything on top of it is silent.
- **The instrument of a note block** is saved in the block and only changes when the block below or above it does. A structure file brings no such
  change, so every instrument has a design of its own.
- **Panes** attach themselves to whatever is placed after them. `GenerationJob` puts the panes of a find back as the file has them.
- **A decorated pot** looks the other way than its block says: its front is opposite to `facing`, and its patterns are kept as back, left, right,
  front.
- **Scaffolding** falls down if it doesn't know how far it is from the ground. The block's own default is "too far", so the files say 0.
- **Cave vines** grow, unless they are as old as they get.
- **Cake** needs a whole block or a top slab under it.
- **A cherry tree's crown** is far wider than that of any other tree.
- **A barrel** spreads what is in it over several stacks. A test that counts has to add them up.
- **A lantern in the middle of a den, or a fence round a lookout, shuts the way in.** Let a test walk there.

### Animals

- An animal that isn't tame doesn't sit when it is told to on 1.21.1, and it forgets what it was doing when it is saved. So the mark
  `skyseed.waits` is saved with it, and `WaitingAnimals` tells it again every time it is loaded.
- **A wild dog that has picked a sheep counts as angry,** and an angry dog gets up. The game picks what an animal hunts apart from what it does
  (`targetSelector` and `goalSelector`), so it has to be kept from both, from its first tick on.
- **The game looks at what an animal can do in the order in which it learned it.** A fox's own sleep started first, and stopping that woke the fox.
  Ours is now the first in the list. Only the game's own sleep can wake a fox, and running away can start before that, so ours wakes it.
- **An animal on a high perch can't come down by itself:** animals don't walk down more than three blocks. The chicken gets a small hop when it is
  disturbed. It sits on the head of the scarecrow, because an arm is a fence, and that is higher than a block.
- **A goat doesn't look at goals:** it decides in its brain. `StayUndisturbedGoal` makes it forget where it wanted to go, and puts off its leaps.
- Loading an animal from a few lines of NBT puts everything else back to zero: a llama would always be creamy and weak. `Entities.change` puts the
  lines on top of what the animal already is.
- The game looks at the biome of the world for the coat of a wolf. A debug seed can grow a savanna island in any biome, so `FindGuests.suited`
  asks for the coat of the island's own biome.
- What an armour stand wears is saved differently on 26.1.2. The game translates it when it reads the file, but only in the structure file and
  not in the `guest` of a version.
- **Not explained:** in one run out of dozens `find_trader_rest_stands_well` missed a llama. About 900 llamas that were followed one by one all
  stayed. If it comes back, the message says whether the chunk was awake.

### Shapes

- **A shape can only be chosen after the rolls for the building and the water,** and those come after the ground and the ores. So the ordinary
  island is always built first, with the shared dice, and a shape is built over it with dice of its own.
- **An island that was saved half-grown before there were shapes has to stay ordinary.** `DebugForce.shape` is therefore "ordinary" if it isn't in
  the save, and only a thrown seed says "by chance". `PendingIsland` keeps the shape that came.
- **Whatever is open at a side, runs or falls.** On a shape a cave also looks at the columns beside it, a block of lava at an open side becomes
  rock, and columns of water at the edge are filled up. Loose crumbs of ground that a cave cut free are cleared; on ordinary huge islands they stay.
- **"Deep" can't be a height on a shape.** With long points the lowest 40% is hardly any rock. So the deepest part of the rock counts, as large a
  part as on an ordinary island.
- **Not every crack can be bridged.** About one in fourteen has no two sides at the right distance. Then it is torn again.

### Tests

- **A test needs a way out for bad luck.** Among sixty islands one of the shapes was missing in one of 22 runs. Go on until all have come.
- **The same dice give another island at another place,** so a test may not count on one island having room for a find. And three tries on one spot are
  really one try: give each a spot of its own.
- **Every find has a place of its own in the test world,** from place 100 on, and a test that needs its chunks awake gets one in
  `WorldRules.farAway`. The numbers below zero are free from -4 on.
- A test can't see a mob in the tick the island grew in, nor in a chunk that isn't loaded.
- **A pretend player can't stay in a game test.** On 26.1.2 the server stops if one is still there at the end of a tick. Let them come and go within
  one step of the test.
- **Animals that live for a while can't be relied on in a test on GitHub,** so two tests are skipped there (`LivingFindRules.skippedOnGitHub`).
  Other animals join in as well: a sheep walks over the plates of the music corner, and a shorn one eats grass and has its wool back.
- What only comes on one kind of island needs more biomes in the test: ten instead of two.
- "friend_pottery_sherd" has `end_` in it. A test that keeps something out by name has to look at whole words.
- One in twenty ladder islands has a waterfall instead of a ladder, a buried temple reaches almost to the underside, and a small meteorite island
  is nearly all crater. Small rocky islands have no room for a find in about 1 of 12 throws, and small Lush ones none for the firewood in half.
- Structure files are written during a test run on 1.21.1 and seen in the next one, so a new file needs two. After a merge that deletes some, the old
  ones stay in `versions/*/src` and `versions/*/build/resources`. Delete them there too.
- Don't start an island check with `--mods` while the tests of 1.21.1 run: it compiles for another NeoForge and takes the classes away under the
  running test.

## Where everything is

| Where | What |
|---|---|
| `worldgen/find/` | a find's file (`Find`), the world's memory (`FindMemory`), choosing (`Finds`), placing (`FindPlanner`), wood and stone (`Surroundings`), who is there (`FindGuests`), signs (`FindSigns`) |
| `worldgen/structure/`: `FindTemplates`, `LivingFindTemplates`, `PastimeFindTemplates`, `HomelyFindTemplates`, `QuietFindTemplates`, `ForestFindTemplates`, `MeadowFindTemplates` | the designs of batches 1, 2, 3, 4, 5, 7 and 8, written to `data/skyseed/structure/find/` |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json`, `assets/skyseed/lang/` | the finds, what is in their chests and barrels, and their texts |
| `entity/WaitForFriendGoal`, `entity/StayUndisturbedGoal`, `event/WaitingAnimals` | animals that wait or stay |
| `event/StuckTools` | the axe that falls out |
| `worldgen/BuildingSites`, `worldgen/GenerationJob`, `worldgen/structure/PathSurfacer` | trees that keep away, branches, snow and panes |
| `compat/Entities`, `compat/SleepingBags` | giving a mob its data on both versions; the sleeping bag |
| `worldgen/IslandGenerator`, `worldgen/BuildingMemory` | the building chance and its memory; `rollShape` says when an island has a shape |
| `worldgen/shape/`, `worldgen/ShapeBuilder`, `worldgen/FallenTrunk` | the shapes, one class for each, and the blocks |
| `worldgen/PendingIsland`, `SkyseedWorldData`, `CrashRecovery` | what is saved with the world, and picking up after a crash |
| `debugmenu/` | the list "To find" and the button for the shape. A find is a list of its own (`DebugMenu.columns`), a shape a button (`DebugMenu.switches`). What is chosen gets a field in `DebugChoice` and `DebugForce`, each with a default, so that seeds and half-grown islands from before keep working |
| `gametest_common/`: `FindRules`, `LivingFindRules`, `PastimeFindRules`, `HomelyFindRules`, `QuietFindRules`, `ForestFindRules`, `MeadowFindRules`, `ShapeRules`, `BuildingMemoryRules` | the tests. Every find gets two of its own by itself |
| `island-check/` | `theme@biome@seed@@find` with a close-up in `find.png`, and `meadow@@1@@@ring` for a shape |

**Everything new can be tested with the debug seed's menu:** every find and every shape has its own entry, and a test checks that nothing is missing.

## Still to choose

- **How rare is the Wool Carousel?** The chance in part F gives half of all worlds one within 26 huge throws.
- **On which huge islands?** All that have enough level ground, or only Huge Meadow, where the sheep are.
