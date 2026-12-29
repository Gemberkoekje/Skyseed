# SURPRISEPLAN — something new with every throw

> **Status: design only, nothing is built.** Asked for on 28 December 2026: every throw should have something the player
> hasn't seen before. It may be as small as a hay bale or a well, up to the big buildings that are mostly in the game already.
> It comes after the building overhaul of the next version. A new building or look gets a picture first, as usual.

_To understand this, start by reading "What a throw becomes" below, then `planIsland` and `rollWeighted` in
[IslandGenerator.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/IslandGenerator.java) and
[SkyseedWorldData.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/SkyseedWorldData.java)._

## Why throws look alike today

| What can differ | Today |
|---|---|
| A building | 5% on all 31 seeds that can grow one, so 19 of 20 throws have none |
| The shape of the island | one shape, in different sizes |
| The look within a biome | 13 of the 227 biome entries have more than one; Forest, Desert and Aquatic have one basic look |
| Something small that stands out | nothing, only plants and animals |

## What a throw becomes

Every throw rolls five things that don't depend on each other. That is where most of the variety comes from.

1. **Shape** — one of eight instead of one (part C).
2. **Look** — which trees, plants and ground (part D).
3. **Building** — a chance that grows with the number of different buildings (part B).
4. **Find** — always one, and usually one this world hasn't had yet (part A).
5. **Version of the find** — its wood, its load, its direction (part A).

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

### Three sizes, so there is always room

| Size | Ground | Examples |
|---|---|---|
| Tiny | 1 block, or hanging from the edge or the underside | a lantern on a post, a pot with a flower, a chest on a chain |
| Small | up to 5x5 | camp, cart, picnic, scarecrow |
| Medium | up to 7x7 | well, balloon that came down, swing with its tree |

The island offers the largest free, level spot that isn't in a pond or on the pad of a building. If a size doesn't fit, the next
one down is tried, and tiny always fits. Seeds with a building of their own, such as a village, get a tiny one at the edge or
underneath.

### Versions: one design, many finds

- **Wood and stone from the surroundings:** the same cart is spruce in a taiga and acacia on a savanna.
- **A part that varies:** the cart carries melons, wool, barrels, pots or hay; the camp has one seat or three.
- **Direction:** four ways round.

The pictures of the cart show how much that does for one design.

### The first 75

| Where | Finds |
|---|---|
| Anywhere (25) | camp for the night, lost cart, firewood, small well, picnic, stargazer's spot, fallen column, lantern on a post, signpost with a bit of path, workbench with a job half done, row of decorated pots, bee stand, cat on a barrel, dog with a bowl and a bed, travelling trader's rest, armour stand with one odd piece, table with a board game, music corner, half a wall with scaffolding, pet's grave with flowers, kite in a pole, balloon that came down, seesaw, chest on a chain underneath, rope ladder over the edge |
| Forest (5) | swing, tree stump with an axe mark and mushrooms, hut in a tree, den of branches, fox on its hollow log |
| Meadow (5) | hay bales, scarecrow in a small field, beehives in a row, shepherd's bench with one dyed sheep, sunflower maze of 5x5 |
| Rocky (5) | mine cart on ten blocks of rail, boulder with a drawing, stone balanced on a stone, goat on a ledge, pickaxe rack |
| Desert (5) | dried-up well, half-buried skeleton, sunshade with a carpet, broken jars, camel's resting place |
| Badlands (5) | gold washer's trough, cow skull on a post, wanted board, hitching rail, stack of terracotta tiles |
| Aquatic (5) | jetty with a rod, rowing boat on the shore, washed-up barrel, crab pots, sandcastle |
| Frozen (5) | snowman, sledge, ice fishing hole, frozen-in chest, igloo that was never finished |
| Lush (5) | overgrown statue, tea table in the ferns, axolotl puddle, hammock, hanging garden underneath |
| Mushroom (5) | mushroom ring, tiny door in a big mushroom, snail trail of slime, mushroom stools round a table, mooshroom with a flowerbed |
| Ancient (5) | cracked urns, stair to nowhere, sculk around a bell, stone head, dig with a brush and a grid |

Everything on this list stays: every find adds flavour (decided on 28 December 2026). Nether and End come later, with their own
finds.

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
- Mod finds are for whoever has those mods on 1.21.1. On 26.1.2 they show up by themselves once a mod is there under the same name.

### Lucky is fine, a step up is not

I worked out what you could make with the blocks of a find that you couldn't make before. About a dozen finds bring something
early, and **that is allowed** (decided on 28 December 2026). A player may be lucky and find mushrooms where they don't belong. It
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
- **How far this goes:** nearly all ordinary finds were worked out with a script, on Minecraft's recipes, the seed recipes and the
  basic islands without their biome versions. The mod finds were looked up one by one, mostly those in the picture. The rest gets
  checked when it is built.

### Rules

- A find **never gives a step up** (see above). A chest holds food or decoration.
- Nothing dangerous. Enemies belong to the buildings.
- A setting turns finds off, for pack makers.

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
- Big ones such as the citadel stay rare through their weight, as now. The memory doesn't apply to buildings: it would make the
  citadel certain as soon as you've had all the others.

## C. Island shapes

![Today's shape and seven others](images/surprise/shapes.jpg)

- **What the sketches taught me:** only what you see from above counts. A flat underside or an arch hardly showed, so those are
  gone. "Hanging points" is for whoever looks up from below, and is the least important of the seven.
- **Today's shape stays the most common,** about four in ten. The others share the rest.
- **Shapes and buildings:** an island with a building keeps today's shape. A building needs its level ground in the middle.
- **Ponds:** no ring, crescent or broken island for a seed that carries a pond, because the water would run out.
- Not on seeds that are about their shape or size: ladders, villages, portals, the start island.
- **Room:** neighbours and needles reach further than the island does now. The search for a free spot has to know the real outline
  before the island is planned.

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
- Finds use the same two ways, so whatever step 5 builds for them can be used for the buildings later.

## What I tried

Grown on a real server with the [island check](island-check/README.md), in a copy of the project:

- **Minecraft's own small features work in part.** One line in an island file is enough for a pile of hay, melons or ice, a
  pumpkin patch and mossy boulders. The desert well and the geode didn't appear at all, and the fossil left a hole in the ground.
  The pumpkin patch no longer exists under that name in 26.1.2. So they are a cheap addition, not the basis.
- **Our own finds are easy to draw first.** The sketches were made without starting a server, so choosing goes quickly.
- **Minecraft's own small structures work.** All eight that I tried grew, among them the archery targets, the tent and the cage
  from the pillager outpost, and a skull and a spine of bone that fill a small island. The tent, the targets and the logs stood a
  block too deep, so the height needs setting for each one. These are the quickest way to a first batch.
- **Shapes work on real islands** with trees and plants on them: terraces, crescent, ring, broken in two and hanging points. The
  needle and the neighbours have only been drawn. A crescent can leave a loose crumb of two or three blocks beside
  the island, so loose bits have to be cleared away afterwards.
- **Mod blocks can be sketched too,** except the rounded 3D ones of Immersive Engineering, which the drawing tool can't do yet.

## How it could be built

- **One file per find** in `data/skyseed/skyseed/find/`, loaded the way `theme` and `theme_override` are. It names its size, its
  place, the terrains and biomes, the mods it needs, its designs and what may vary. A find is listed once and works for the
  small, large and huge island of a terrain, so nothing needs to be copied three times.
- **Placing:** the find goes through the same steps as a building. `Jigsaw` puts it together, `BuildingSites` moves trees out of the
  way, and `Footprint` counts it in the space that must be free.
- **Memory:** `SkyseedWorldData` gets a counter of throws, and for each find the throw at which it last came, or at which the world
  first knew it. Both versions must write the same format, as the note there says.
- **After a crash:** `PendingIsland` stores the find that was picked. The memory has changed by then, so picking again would give
  something else. The same goes for the building chance if the mods change in between.
- **Dice of its own:** the find and the shape get their own dice, based on the world, the position and the number of the throw.
  Everything else on the island then comes out as before, and the fixed test islands stay valid.
- **The building chance** is a small change in `rollWeighted`, which already collects the buildings that fit.
- **The debug seed's menu** has room for both. A shape is a button next to the sizes (`DebugMenu.switches()`), a find a list of its
  own (`DebugMenu.columns()`). What is chosen gets a field in `DebugChoice` and in `DebugForce`, each with a default, so that debug
  seeds and half-grown islands from before keep working.

## Order

| Step | What | Size | What you notice |
|---|---|---|---|
| 1 | The building chance (B) | small | more buildings in the modpack |
| 2 | Finds: the engine, the memory, the setting and the first 25 | large | every throw has something |
| 3 | Shapes (C), without the ones that need more room | medium | islands stop looking alike |
| 4 | Finds up to 75, a batch at a time with pictures first | large | most of the first 50 throws bring something new |
| 5 | Finds and versions from mods | medium | in the modpack nearly all of the first 50 do |
| 6 | Looks (D) | medium | more colour within a biome |
| 7 | Neighbours and needle, then part E | medium | |

Step 1 stands on its own and can go along with any version. Steps 2 and 3 are where the difference is made.

## Tests it needs

- Every find on every terrain it lists: it stands level, nothing pops off, no block hangs loose, and trees and ponds stay whole.
- **No step up:** the calculation above as a fixed test. For every find it works out what you can make with its blocks, and fails
  if that includes something from the right-hand column that you couldn't have yet.
- Two hundred throws in a row: always a find, also on the smallest island, and no find ever above half the chance.
- The find survives a crash in the middle of growing.
- The building chance and the mod finds, with and without mods. Without a mod, nothing of it may show up, not even as a gap.
- Every shape: animals stand on ground, no tree hangs over the edge, and the room check matches the real outline.

## Chosen on 28 December 2026

- All finds stay in, ordinary and mod ones.
- One memory for the whole world, and never predictable.
- A lucky side step is fine, a step up is not. Simple machines may work.

## Still to choose

**Cap on buildings at 20%?** It only touches Huge Rocky now, and keeps a building special when many more are added.
