# SURPRISEPLAN — something new with every throw

> **Status: batches 1 to 8 are built,** see "Progress" below. Asked for on 28 December 2026: every throw should have something the
> player hasn't seen before. It may be as small as a hay bale or a well, up to the big buildings that are mostly in the game
> already. It goes in batches of four to six: first pictures, then Arie's approval, then building.

_To understand this, start by reading "What a throw becomes" and "Progress" below, then
[Finds.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/Finds.java) (what the rest of the mod calls),
[FindMemory.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/FindMemory.java) (the chances) and
[FindPlanner.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/find/FindPlanner.java) (where it stands). The tests are in
[FindRules.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/FindRules.java)._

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
| 9-16 | Five finds for each of the other eight terrains, one terrain at a time | | |
| 17-23 | The mod finds, and mod versions of ordinary ones | | |
| after that | Looks (D), needle and neighbours with part E, and last the Wool Carousel (F), first as a rough test | | |

### How to add a find

1. Draw it in a templates class such as
   [FindTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/FindTemplates.java), in oak and cobblestone. The
   lowest layer takes the place of the ground. Every later batch gets a class of its own, called from `DevStructureGenerator`.
2. Write its file in `data/skyseed/skyseed/find/` (see "Finds" in the [readme](README.md)) and its name in `en_us.json` if the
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

### Batch 1: decisions

- **The camp has a real sleeping bag with its backpack** when Sophisticated Backpacks is there, and carpets when it isn't (Arie,
  29 December 2026). That mod takes a bag away again unless the bag and the backpack know each other, so
  [SleepingBags.java](src/main/java/dev/gemberkoekje/skyseed/compat/SleepingBags.java) does what the mod does itself when a player
  lays out a bag. If that ever fails, the carpets stay and the log says so.
- **The well has a sweep,** a long beam with a stone on one end, so that it doesn't look like the Overgrown Well.
- **An island that is about something else only gets a tiny find:** those with a building of their own, a ladder shaft or a twin.
- **A find has dice of its own,** so everything else on the island grows as it did, and the fixed test islands stay the same.
- **What the debug seed grows doesn't count** for the world's memory.
- **An island remembers its find and its building while it grows,** so after a crash the same ones come back, even if the mods or
  the chances changed.
- **Trees keep one block away from a find,** and three from a balloon, which otherwise disappears between the leaves.
- **The building comes first** (Arie asked, 29 December 2026). A find only goes where there is room beside it, with at least one
  block in between. What hangs below the island only stays out of the building itself. If a balloon doesn't fit there, another
  find comes. A test puts every find beside every rare building.
- **Ladders and waterfalls stay free** (Arie, 29 December 2026). Nothing of a find comes in the column of a ladder or in front of
  one, or in or beside the water of an island one goes down by water.
- **Finds are kept as a list, although there is only one yet.** Large islands may get more of them later, and then the saved
  format needn't change. `Finds.byChance` can be called again for the next one: it stays away from the finds that are there.
  `FindMemory.isNew` tells whether the world ever had one.
- **Wood and stone follow the surroundings,** also for biomes of other mods.

### Batch 1: pitfalls

- A beam of slabs climbs half a block per step. A post under it or a chain on it needs a *bottom* slab there, otherwise there is
  a gap. A lantern can't hang from a top slab.
- Snow doesn't stay on a roof of bottom slabs, and coarse dirt round a fire looks wrong on sand, ice or stone. So it only comes on
  islands of earth.
- A small meteorite island is nearly all crater, so there only something tiny is sure of a place.
- Structure files are written during a test run and seen in the next one. So a new file needs two runs on 1.21.1.
- **Nobody camps next to a cactus:** cactus and berry bushes make way for a find. A cactus would also come off as soon as
  something stands right beside it.
- Don't start an island check with `--mods` while the tests of 1.21.1 run: it compiles for another NeoForge and takes the classes
  away under the running test.
- In a small window the menu has no room for four lists side by side. There the finds stand under the buildings.
- One in twenty ladder islands has a waterfall instead of a ladder, and a buried temple reaches almost to the underside. So a test
  may not expect a ladder, or room for every tiny find, on such an island. There is always room for one of them.
- The same dice give another island at another position, so a test may not count on one island having room for a find. It has to
  look for one that does.

### Batch 1: where everything is

| Where | What |
|---|---|
| `worldgen/find/` | a find's file (`Find`), the world's memory (`FindMemory`), choosing (`Finds`), placing (`FindPlanner`), wood and stone (`Surroundings`) |
| `worldgen/structure/FindTemplates` | the six designs, written to `data/skyseed/structure/find/` |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json` | the six finds and what is in their chests |
| `worldgen/IslandGenerator` | the building chance |
| `worldgen/PendingIsland`, `SkyseedWorldData`, `CrashRecovery` | what is saved with the world, and picking up after a crash |
| `compat/SleepingBags` | the sleeping bag of Sophisticated Backpacks |
| `debugmenu/`, `en_us.json` | the list "To find" |
| `island-check/` | `theme@biome@seed@@find`, with a close-up in `find.png` |
| `gametest_common/FindRules` | the tests, for both versions. Every find gets two of its own by itself |

### Batch 2: decisions

- **The cat and the dog sit and wait until somebody tames them** (as in the pictures Arie approved, 29 December 2026). They don't
  run away, don't hunt, and don't disappear, and nobody can push them off their place. Fish or bones to tame them with are in the
  barrel, always enough for a few tries. They get up when they are hurt, angry or in the water, and when somebody takes them
  along on a lead or in a boat.
- **The trader is a real one with the game's own two days.** His llama is on his lead, so they leave together. He doesn't go
  further than five blocks from his stall. The stall and what is in its barrel stay.
- **The dog has its name on the kennel,** picked from the list in `kennel.json`. Its coat fits the island: a snowy or ashen dog
  in the snow, a striped or spotted one in the desert, and otherwise the one the game has for that biome. The game also picks
  the cat.
- **Hives start with three bees each,** as a nest on a tree does.
- **No emeralds in the trader's barrel.** One emerald makes a Hamlet seed, so a few of them would be a step up. The test now
  watches for them.
- **Hives, golden boots and a turtle shell are lucky side steps.** The test of what you can make with a find also counts what an
  armour stand wears and holds.
- **Somebody who stands beside the blocks needs room too.** The two blocks a llama or a dog stands in count as part of the find,
  and the ground under them is made level.

### Batch 2: pitfalls

- An animal that isn't tame doesn't sit when it is told to on 1.21.1, and it forgets what it was doing when it is saved. So the
  mark `skyseed.waits` is saved with it, and `WaitingAnimals` tells it again every time it is loaded.
- **A wild dog that has picked a sheep counts as angry,** and an angry dog gets up. The game picks what an animal hunts apart from
  what it does (`targetSelector` and `goalSelector`), so it has to be kept from both, from its first tick on: a new animal
  isn't "on the ground" yet in its second tick, and an animal that only waits on the ground can pick a sheep right then. And a
  sheep that walked by pushed the cat off its barrel. All tests passed; only the pictures of really grown islands showed it.
- Loading an animal from a few lines of NBT puts everything else back to zero: a llama would always be creamy and weak.
  `Entities.change` puts the lines on top of what the animal already is.
- The structure files are written on 1.21.1. What an armour stand wears is saved differently on 26.1.2, but the game translates
  that when it reads the file, as long as it stands in the structure file and not in the `guest` of a version.
- **On a small, full island only a narrow version of something may fit,** such as a lantern on one side of its post. A throw tried
  each find in one version only, so now and then a Poultry throw brought nothing (2 of 400 measured). Now everything gets
  another turn if nothing fitted, and a chest may also hang under a coop. The test throws the four fullest islands 200 times each.
- The game looks at the biome of the world for the coat of a wolf. A debug seed can grow a savanna island in any biome, so
  `FindGuests.suited` asks for the coat of the island's own biome.
- A test can't see a mob in the tick the island grew in, nor in a chunk that isn't loaded.
- **Not explained:** in one run out of dozens `find_trader_rest_stands_well` missed a llama. About 900 llamas that were followed
  one by one all stayed, and the tests don't disturb each other. If it comes back, the message says whether the chunk was awake.
- The awning of the stall hangs over the trader's head, so he stands in front of it.

### Batch 2: where everything is

| Where | What |
|---|---|
| `worldgen/structure/LivingFindTemplates` | the five designs, and who is in them |
| `worldgen/find/FindGuests` | brings whoever belongs to a find, and writes the name on the sign |
| `entity/WaitForFriendGoal`, `event/WaitingAnimals` | sitting and waiting until somebody tames them |
| `compat/Entities` | giving a mob its data on both versions |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json` | the five finds and what is in their barrels |
| `gametest_common/LivingFindRules` | the tests of who is there |

### Batch 3: decisions

- **Built as in the pictures Arie approved** (29 December 2026). Each is something somebody was doing for fun and walked away from.
- **The music corner plays when you walk past it.** Each plate plays the note block right behind it, so a walk along the planks
  from left to right gives the first four notes of "Frère Jacques". It comes as a banjo, a guitar or chimes. The jukebox is
  empty, and there is always one record in the barrel, never one of the rare ones.
- **The board game can be finished.** It is noughts and crosses with candles against flower pots, in three states: just begun,
  one move to win for whoever takes the front corner, and won. The barrel has candles in every colour the board can have, and pots.
- **The workbench has a cart, a boat or a kennel on it that isn't finished,** with sticks and iron nuggets ("nails") in the
  barrel. Its stonecutter is a lucky side step: one iron ingot and three stone make one. No find of this batch brings another
  seed within reach.
- **The telescope is only for show.** It is made of waxed copper stairs, so it keeps its colours. The barrel has an empty map.
- **No find may have a lightning rod.** The first drawing of the telescope had one as its eyepiece. A rod draws in lightning from
  128 blocks around, on islands full of wood. The test of what a find may not bring now watches for it.

### Batch 3: pitfalls

- **A note block stays silent with anything on top of it.** On a snowy island two of the four had snow on them. All tests
  passed; the pictures of really grown islands showed it. Snow now keeps off every note block, and a branch right above one of a
  find is taken away. The test covers the whole corner in snow before somebody walks past.
- The instrument of a note block is saved in the block and only changes when the block below or above it does. A structure file
  brings no such change, so every instrument has a design of its own.
- A barrel spreads what is in it over several stacks. A test that counts has to add them up.
- Cake needs a whole block or a top slab under it, a carpet isn't enough.
- **A sheep plays the banjo too.** Wooden plates feel every animal. On GitHub the test of the tune heard a note too many, or one
  too early, in 4 of 10 runs, and here in 1 of 11; most likely the animals of the meadow did that. The test takes them off the
  island now. In the game they may play: it is part of the fun.
- **Three tries on one spot are really one try.** How a village is laid out depends on where it stands. In about 1 of 50 runs a
  Trade Post had no room for the cat on its barrel, three times out of three. The test now gives each try a spot of its own.
- A test that needs its chunks awake gets a place of its own in `WorldRules.farAway`, so that no other test lets go of them. The
  numbers below zero are free from -4 on.
- After a merge that deletes structure files the old ones stay in `versions/*/src` and `versions/*/build/resources`, and a test
  that lists all structures still finds them. Delete them there too.
- Small rocky islands have no room for a find in about 1 of 12 throws.

### Batch 3: where everything is

| Where | What |
|---|---|
| `worldgen/structure/PastimeFindTemplates` | the fifteen designs of the five finds |
| `worldgen/structure/PathSurfacer`, `worldgen/GenerationJob` | keep snow and branches off a note block |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json` | the five finds and what is in their barrels |
| `gametest_common/PastimeFindRules` | somebody walks past and hears the tune; a game can be finished |
| `gametest_common/FindRules` | no lightning rods |

### Batch 4: decisions

- **Built as in the pictures Arie approved** (29 December 2026). Each looks as if somebody lives nearby.
- **Everybody reads a sign in their own language.** The sign holds the key of its text and not the text itself. A signpost says
  Nowhere and Anywhere, Up and Down, Right and Wrong, or in a desert Sand and More sand. A hanging sign says it on both sides.
- **A version of a find can bring its own names and texts** (`names` and `signs` in `vary`). That is how the bone, the ball of
  wool and the hay on a grave each go with the right name and the right line.
- **The path is of gravel in sand and snow,** and the snow keeps off it. Bare earth and wild flowers are left out there.
- **The axe in the chopping block is a lever.** A real one can't stand there, so a stone axe is always in the barrel.
- **There is nothing to take from a grave,** only to look at.
- **One pot holds something to eat.** Whoever breaks a pot with a tool gets its sherds and bricks. That is a lucky side step:
  sherds are only good for making another pot.
- **The two lowest rungs of the ladder to the kite are gone.** The barrel always has at least three new ones, and string.

### Batch 4: pitfalls

- **A small find can still be high.** The first carp hung in a tree, and a branch hid one arm of a signpost. Trees now keep three
  blocks away from everything that is more than five high, as they did from a balloon.
- **Panes attach themselves to whatever is placed after them.** On half of the islands the ribbon of the kite stuck to its pole,
  depending on which way the find was turned. `GenerationJob` now puts the panes of a find back as the file has them.
- **A decorated pot looks the other way than its block says.** Its front is opposite to `facing`, and its patterns are kept as back,
  left, right, front.
- **"friend_pottery_sherd" has `end_` in it.** The test that keeps out everything from the End now only looks at whole words.
- An island check used to stop when one island had no room for the find. It now leaves that island out, says so, and grows the
  rest. Small Lush islands have no room for the firewood in half of the throws.

### Batch 4: where everything is

| Where | What |
|---|---|
| `worldgen/structure/HomelyFindTemplates` | the thirteen designs of the five finds |
| `worldgen/find/FindSigns` | writes names and texts on signs; `Find.Version` has the new fields `names` and `signs` |
| `worldgen/find/FindPlanner` | the path of gravel, and no flowers where they can't live |
| `worldgen/GenerationJob`, `worldgen/BuildingSites` | no snow on a path, panes as in the file, and room between trees and a high find |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json`, `assets/skyseed/lang/` | the finds, what is in their barrels, and the texts |
| `gametest_common/HomelyFindRules` | the signs in every language, the path, the grave, the pots and the ladder |
| `islandcheck/IslandExport`, `island-check/` | the report says what is on every sign; an island without room no longer stops the check |

### Batch 5: decisions

- **Built as in the pictures Arie approved** (30 December 2026). Nobody is there any more, and you can guess what they were doing.
- **The white column is of quartz.** That comes from the Nether, but nothing can be made from a pillar, a stair or a slab of it but
  more white stone, with Arie's modpack too. A test looks after that. Some other packs do turn it back into quartz: a handful, once,
  which is a lucky side step. Half of the columns are grey, and in a desert or badlands they are of the sandstone there.
- **The barrel by a wall holds its missing stones,** of the same kind as the wall. So a version of a find can swap its loot table
  too, in the same `swap` list as its blocks.
- **The seesaw doesn't move.** On snow the friend is of one block of snow with a pumpkin on it: with two he would walk away.
- **A rope ladder is a new place for a find: the edge.** It needs three blocks of the rim in a row at about the same height, one
  can walk there from the island, and there is nothing but air outside. It keeps off ladders, water, buildings and other islands,
  and rather hangs from a corner that sticks out than in a notch. Nearly every ordinary island has such a place.
- **The seat hangs six blocks down,** and the lantern somebody fishes with two more. The garden only comes where plants grow, for
  which a design can now have `terrains` of its own.
- **Moss, ferns and wild flowers stay away** from sand, ice and snow. The barrel under the moss is then plain to see.

### Batch 5: pitfalls

- **A ladder needs a whole side to hang on.** The top slab of the drawing doesn't have one, so the step over the edge is of
  planks. Below it open trapdoors carry the ladder: opened to the north, their whole side is to the south.
- **The first column on blue ice had moss on it.** The island counted as one without snow. What moss can't stand is now a list.
- **A big dripleaf stood right in front of a ladder.** It is a plant one can't walk through. The two blocks before the step have to
  be free now.
- **Scaffolding falls down if it doesn't know how far it is from the ground.** The block's own default is "too far", so the files
  say 0.
- **Cave vines grow.** The ones below the garden are as old as they get, so they stay as long as they are.

### Batch 5: where everything is

| Where | What |
|---|---|
| `worldgen/structure/QuietFindTemplates` | the twelve designs of the four finds |
| `worldgen/find/Find` | the place `edge`, and `terrains` for one design |
| `worldgen/find/FindPlanner` | the search along the edge (`atTheEdge`), loot tables in a `swap`, and where moss and ferns don't grow |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json` | the finds, and what is in their barrels; five tables for the wall |
| `gametest_common/QuietFindRules` | what lies under the moss, the stones in the barrel, who sits on the seesaw, and the way down the ladder |

### Batch 6: decisions

- **Built as in the pictures Arie approved** (30 December 2026: "Build all six"). The spiral wasn't in this plan. It came up while drawing.
- **As much ground and rock as an ordinary island.** The rim moves outward until there is as much ground, and the underside hangs
  deeper or less deep until there is as much rock. So there is about as much ore too, and no shape is better than another.
- **Four in ten are ordinary, and each other shape is one in ten.** Beside a pond only the hanging points come, two in ten: on the
  others the water would run out. With a river or a waterfall over the rim the island is always ordinary.
- **An island with a building, a village, a ladder, a portal or a meteor is ordinary.** So is one with a radius below 6, such as the
  tiny one that a seed makes in a dimension that isn't its own. There a hole or a bay would cost too much ore.
- **The world doesn't remember shapes,** and there is no setting for them. With seven of them the dice do well enough, and an island
  only grows once. Finds and buildings do have a memory.
- **The bridge of a broken island is a trunk of a tree that grows on it,** also of trees from other mods. Where there are no trees it
  is a bar of the island's own rock.
- **What a debug seed asks for goes before the pond.** That island comes up dry, and the menu says that the normal game never does it.
- **Trees stand on the third block from an edge or further in,** and on a small island on the second. Where an island is narrow
  everywhere, they stand where it is widest.
- **Large and huge spirals and points stick out far:** a huge spiral climbs 23 blocks, and points can hang 60 below a huge island. The
  search for room looks at the blocks of the plan, so it knows the real outline. Near the bottom of the world the points stay shorter.

### Batch 6: pitfalls

- **A shape can only be chosen after the rolls for the building and the water,** and those come after the ground and the ores. So the
  ordinary island is always built first, with the shared dice, and a shape is built over it with dice of its own. That way ordinary
  islands come out exactly as they did, and the fixed test islands stay valid.
- **An island that was saved half-grown before there were shapes has to stay ordinary.** `DebugForce.shape` is therefore "ordinary" if
  it isn't in the save, and only a thrown seed says "by chance". `PendingIsland` keeps the shape that came.
- **A cave comes out at the side of a cliff.** On an ordinary island a cave only keeps its distance from the ground and the underside.
  On a shape it also looks at the columns beside it.
- **Lava runs down a step or a cliff.** Nether islands have single blocks of lava in their surface, and some islands have it in the
  rock like an ore. On a shape such a block becomes ordinary ground or rock where it is open at a side.
- **A lake as large as the island runs over at the edge.** On an ordinary huge Aquatic that is a small waterfall. On a shape the
  columns of water at the edge are filled up.
- **"Deep" can't be a height on a shape.** Ores such as diamond grow in the lowest 40% of the height of an island. With long points
  that is hardly any rock. So on a shape the deepest part of the rock counts, as large a part as on an ordinary island.
- **A cave can cut a column of ground free,** which then floats. On a shape these crumbs are cleared. Ordinary huge islands have them
  too, and those are unchanged.
- **Not every crack can be bridged.** About one in fourteen has no two sides at the right distance. Then it is torn again.
- **Luck in a test needs a way out.** Among sixty islands by chance one of the shapes was missing in about one of 22 runs, and GitHub
  runs that test about ten times for every pull request. So a test that needs every shape goes on until all have come.

### Batch 6: where everything is

| Where | What |
|---|---|
| `worldgen/shape/IslandShape` | the list of shapes, how often each comes, and which may have a pond |
| `worldgen/shape/ShapedGround`, `Grid`, `Form` | from a shape to columns of rock with the right amount of ground and rock |
| `worldgen/shape/Terraces`, `Crescent`, `Ring`, `BrokenInTwo`, `HangingPoints`, `Spiral` | one class for each shape |
| `worldgen/IslandGenerator.rollShape` | when an island has a shape |
| `worldgen/ShapeBuilder.buildShaped`, `FallenTrunk` | the blocks: the layers of the island, and the bridge |
| `debugmenu/DebugMenu.switches`, `DebugIslands.shapes` | the button in the debug seed's menu, and what can come where |
| `gametest_common/ShapeRules` | the tests |
| `island-check/check.py meadow@@1@@@ring` | grows a shape to look at |

### Batch 7: decisions

- **Built as in the pictures Arie approved** (30 December 2026). These five only come on forest islands, small, large and huge, in
  the wood of whatever biome it is.
- **The fox stays until somebody disturbs it.** In the game a fox wakes up for every cow and chicken within twelve blocks, so on an
  island it would be gone before anybody saw it. This one only minds being hurt, and a player who comes within six blocks without
  sneaking. From then on it is a wild fox like any other, so it also hunts chickens and rabbits. In creative it never minds.
- **The axe in the stump falls out when its wood goes.** The game can only show an item there, and it would go on hanging in the
  air. In the drawing the axe was just for show, with a used one in the barrel. Now the one you see is the used one.
- **Leaves live with their tree.** Cut the trunk and they fall, and give saplings, like those of any tree. Only the branches of a
  den stay: somebody put those there by hand.
- **Mushrooms only come with the forest floor (podzol) they grow on.** In sand and snow both are left out, like moss and ferns.
- **A hut has two barrels:** a good one upstairs, and one at the foot of the ladder with ladders, for whoever wants to build on.
- **The roof of a hut is of another wood** than its tree, and in a taiga or a dark forest its walls are of oak, or everything would
  be one brown.

- **One sees every find from its front.** Trees keep three blocks farther away on that side, and branches that hang under something
  of a find are cut away. This goes for all finds. A tree moves to another spot if there is one, so islands keep nearly all of them.

### Batch 7: pitfalls

- **A sleeping fox woke up at once.** The game looks at what an animal can do in the order in which it learned it, so its own sleep
  started first, and stopping that wakes the fox. Ours is now the first in the list. The pictures of the island check showed foxes that
  sat, which looked fine: only the test noticed.
- **One fox in five ran away in its sleep,** and so never left its log. Only the game's own sleep can wake a fox, and running away can
  start before that. Now ours wakes it, also when somebody is there already as it comes back into the world. The test disturbed one fox
  and passed for a day, until it failed on GitHub. It now disturbs forty, half of them in that second way, and at most two may stay:
  a slow fox is no mistake, but one in five would be.
- **Two tests on one spot.** Every find has a place of its own in the test world, and with thirty finds the last ones came where the
  large buildings are tested. When the tree stump was done, those buildings fell asleep. The finds now start at place 100.
- **A cherry tree hid a whole swing.** Its crown is far wider than that of any other tree.
- **A pretend player can't stay in a game test.** On 26.1.2 the server stops if one is still there at the end of a tick. Let them come
  and go within one step of the test, and let time go by only for the animal.
- **A forest in a desert is half sand and half grass,** so mushrooms do grow there on some spots.
- **A lantern in the middle of a den blocks the way in.** Both lanterns of the drawing moved: to the back, and to the ground.
- **What only comes on one kind of island was hardly tested.** The test that looks whether a find stands well took two biomes for
  each kind of island. For such a find it now takes ten.

### Batch 7: where everything is

| Where | What |
|---|---|
| `worldgen/structure/ForestFindTemplates` | the fifteen designs of the five finds, and the living leaves |
| `entity/StayUndisturbedGoal`, `event/WaitingAnimals` | the fox that stays |
| `event/StuckTools` | the axe that falls out |
| `worldgen/BuildingSites`, `worldgen/GenerationJob` | trees that keep away from the front, and the branches that are cut |
| `worldgen/find/FindPlanner`, `FindSigns`, `FindGuests` | forest floor and mushrooms, two lines on a sign, a white fox in the snow |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json`, `assets/skyseed/lang/` | the finds, six loot tables, and the sign of the den |
| `gametest_common/ForestFindRules` | the way into a hut, the leaves, trees before a find, the mushrooms, the fox, the axe and the sign |

### Batch 8: decisions

- **Built as in the pictures Arie approved** (30 December 2026). These five only come on meadow islands, small, large and huge.
- **The maze is of seven by seven blocks,** not five: in five there is room for one bend only. Nobody can stop you from walking
  through sunflowers, so it is a maze for whoever wants to play. It has one way in, and a test walks it.
- **The lookout of a maze is open on one side.** In the drawing there were fences all around the ladder, and nobody could have got off
  it.
- **The chicken sits on the head of the scarecrow,** not on its arm: a fence is higher than a block, and it would have stood in it.
  It stays there until it is hurt or somebody comes with seeds, and then it flutters down: animals don't walk down more than three
  blocks. The others walk around, but not far.
- **A sheep or chicken of a find isn't told to wait, only to stay within five blocks,** like the trader. The game itself remembers
  that until it is taken along on a lead; on 1.21.1 only until the island is loaded again.
- **The sheep has the colour of the flowers around it.** There are six colours. Shear it and it grows new wool of that colour.
- **There is a real bed in the shepherd's cart** with Sophisticated Backpacks, as in a camp. Without the mod it is of carpets.
- **The lantern of a scarecrow also keeps its water from freezing,** and every field has one.
- **A field stays a field in sand and snow,** as in the villages of the game. The sunflowers stand on grass of their own there.

### Batch 8: pitfalls

- **An animal on a high perch can't come down by itself.** Animals don't walk down more than three blocks, so the chicken would have
  sat on the scarecrow for good. It gets a small hop when it is disturbed.
- **A ladder doesn't stand on a dirt path:** a path is a bit lower than a whole block. Under the lookout there is ordinary ground.
- **A chicken doesn't sit on an arm of the scarecrow:** that is a fence, and a fence is higher than a block. It sits on the head.
- **A shorn sheep doesn't stay shorn:** it eats grass and has its wool back, after a minute and three quarters on average. That is
  how the game does it, so it stays. A test has to look at the sheep when it comes, not five seconds later.
- **Animals that live for a while can't be relied on in a test on GitHub.** Now and then the dogs between the sheep weren't awake after
  80 ticks, and one of twenty foxes didn't run away within 400. Neither was ever seen on a PC at home, so both tests are skipped on
  GitHub (`LivingFindRules.skippedOnGitHub`). `awake` now waits until the ground is loaded, which is probably what the dogs lacked.

### Batch 8: where everything is

| Where | What |
|---|---|
| `worldgen/structure/MeadowFindTemplates` | the fifteen designs of the five finds; the mazes are drawn in letters |
| `entity/StayUndisturbedGoal`, `event/WaitingAnimals` | now for any animal that can't be tamed, not only a fox |
| `worldgen/find/FindGuests` | who doesn't wait stays near |
| `data/skyseed/skyseed/find/`, `loot_table/chests/find_*.json`, `assets/skyseed/lang/` | the finds, five loot tables, and the sign of the maze |
| `gametest_common/MeadowFindRules` | the way into a maze and up its lookout, the chicken, the field, the bees, the sheep and the cart |

## Why throws look alike today

| What can differ | Today |
|---|---|
| A building | 5% on all 31 seeds that can grow one, so 19 of 20 throws have none |
| The shape of the island | one shape, in different sizes (seven since batch 6) |
| The look within a biome | 13 of the 227 biome entries have more than one; Forest, Desert and Aquatic have one basic look |
| Something small that stands out | nothing, only plants and animals |

## What a throw becomes

Every throw rolls five things that don't depend on each other. That is where most of the variety comes from.

1. **Shape** — one of seven instead of one (part C); more may follow.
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
underneath. For more than one on large and huge islands, see part G.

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
| Meadow (5) | hay bales, scarecrow in a small field, beehives in a row, shepherd's bench with one dyed sheep, sunflower maze of 7x7 |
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

- A find **never gives a step up** (see above). A chest holds food or decoration. Only something of which there is one may bend
  this (part F).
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
- Big ones such as the citadel stay rare through their weight, except on huge islands: a huge Skyseed costs a lot, so there they
  weigh several times more, and at least four out of five buildings are big ones (test `huge_islands_get_big_buildings`).

### The memory for buildings

_To understand this, start by reading
[BuildingMemory.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/BuildingMemory.java), then `rollWeighted` in
[IslandGenerator.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/IslandGenerator.java). The tests are in
[BuildingMemoryRules.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/BuildingMemoryRules.java)._

Asked for by Arie on 30 December 2026: a meadow and then a desert shouldn't bring practically the same distillery back to back. The
plan first said that buildings get no memory, because it would make the citadel certain as soon as you've had all the others. That
is true for a memory like that of the finds, where something gets likelier for ever. This one only takes away:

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

## C. Island shapes

![Today's shape and seven others](images/surprise/shapes.jpg)

- **What the sketches taught me:** only what you see from above counts. A flat underside or an arch hardly showed, so those are
  gone. "Hanging points" is for whoever looks up from below, and is the least important of the seven.
- **Today's shape stays the most common,** about four in ten. The others share the rest.
- **Shapes and buildings:** an island with a building keeps today's shape. A building needs level ground;
  `BuildingSpot` looks for it anywhere on the island.
- **Ponds:** no ring, crescent or broken island for a seed that carries a pond, because the water would run out.
- Not on seeds that are about their shape or size: ladders, villages, portals, the start island.
- **Room:** neighbours and needles reach further than the island does now. The search for a free spot looks at the planned blocks, so
  it already knows the real outline.
- **Built:** terraces, crescent, ring, broken in two, hanging points and the spiral (batch 6). The needle and the small neighbours
  are for later, with part E.
- **More ideas, for later batches with pictures first.** For one kind of island: a mesa, basalt columns, an iceberg, dunes, a volcano,
  a hidden valley, mushroom shelves, a skull. For any island: shattered, a serpent, a stone arch, a paw print.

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

## F. One of a kind

Something so special that a world gets it once: rare, only on huge islands, and **out of the rotation for good once it has been
found** (asked for on 29 December 2026). The first one is a machine that does a lot of work for nothing.

### The Wool Carousel

A Rube Goldberg machine that really runs. White wool goes round, and comes back as exactly the same white wool. **Eight pieces are on
the tour at the same time**, one for every stretch, so something happens wherever you look.

Nearly every step does something to the wool, and **every stretch to the next step moves it in another way** (asked for on
29 December 2026).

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
- **Why eight pieces** (more than one was asked for on 29 December 2026): if one gets lost, seven go on and the player still sees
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

This is the one place where a find or a building **may break the rule about steps up a little** (decided on 29 December 2026). It is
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
Asked for on 29 December 2026: **use the small finds and small houses again on large and huge islands, several at a time, and not
always in the middle.** The last part is built: finds never had to be in the middle, and since
[#113](https://github.com/Gemberkoekje/Skyseed/pull/113) `BuildingSpot` looks for a spot for the building too. The rest is a design.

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

### Not always in the middle

- **Buildings:** done, see `BuildingSpot`. They stand anywhere with enough dry and level ground. Villages, portals, ladder shafts and
  the big buildings that need the whole island stay in the middle, and on a hill a building stays near the top.
- **It even makes room:** by the same calculation, with the building off to one side a small find fits next to it on 94% of the
  large Forest islands instead of 63%.
- **Still to do:** spread several things over the island, so that they don't end up side by side.

### How it could be built

- An island plan already holds a **list** of building sites, each with its own spot. The check for free space and the moving of
  trees already go through that list. Today there is never more than one on it.
- `BuildingSpot` can look for the spot of an extra house as well: it levels the plot at the height of the ground there. It has to
  learn to keep off what stands there already.
- `PendingIsland` stores a list of finds already, but only one building. The extra houses have to be added, in a way that islands
  saved before keep working.
- The dice of their own from part A decide this too, so the rest of the island comes out as before.
- The debug seed's menu gets a choice for the extras: none, as usual, or as many as fit.

### Tests it needs

- Nothing stands in or on something else, in a pond, over a cave opening or closer together than the table says.
- Two hundred huge throws: never more than one new find per throw, never the same one twice on an island.
- Extras hold no treasure, monsters or villagers.
- Portals still line up on both sides, and ladder shafts stay free.
- Growing a huge island doesn't take noticeably longer.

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
| 4b | More on big islands (G), once there are about 25 finds | medium | big islands have more to discover |
| 5 | Finds and versions from mods | medium | in the modpack nearly all of the first 50 do |
| 6 | Looks (D) | medium | more colour within a biome |
| 7 | Neighbours and needle, then part E | medium | |
| 8 | The Wool Carousel (F), first as a rough test | large | once per world, something nobody expects |

Step 1 stands on its own and can go along with any version. Steps 2 and 3 are where the difference is made.

## Tests it needs

- Every find on every terrain it lists: it stands level, nothing pops off, no block hangs loose, and trees and ponds stay whole.
- **No step up:** the calculation above as a fixed test. For every find it works out what you can make with its blocks, and fails
  if that includes something from the right-hand column that you couldn't have yet.
- Two hundred throws in a row: always a find, also on the smallest island, and no find ever above half the chance.
- The find survives a crash in the middle of growing.
- The building chance and the mod finds, with and without mods. Without a mod, nothing of it may show up, not even as a gap.
- One of a kind: never a second time, also after a restart, and still possible after a throw that gave the seed back.
- Every shape: animals stand on ground, no tree hangs over the edge, and the room check matches the real outline.

## Chosen on 28 December 2026

- All finds stay in, ordinary and mod ones.
- One memory for the whole world, and never predictable.
- A lucky side step is fine, a step up is not. Simple machines may work.

## Chosen on 29 December 2026

- The Wool Carousel only comes on huge islands, is rare, and leaves the rotation once it has been found.
- It moves the wool in as many different ways as possible, and has more than one piece on the tour.
- It may give a few machines that the player wasn't ready for yet.
- **Everything new can be tested with the debug seed's menu,** from the first batch on: every find has its own entry, and the shapes
  and looks get theirs with the batch that brings them. A test checks that nothing is missing from the menu.

## Chosen on 30 December 2026

- **Buildings get a memory too,** see "The memory for buildings" above.
- **Large buildings aren't unique.** A given one comes on about 1 in 90 Huge Rocky islands, or 1 in 18 with a huge Explore Skyseed in
  the mountains, and those islands are worth much more than its machines. Once per world would also mean that on a server only the
  first player ever gets one. The Wool Carousel stays the only thing of which there is one.

## Still to choose

**Cap on buildings at 20%?** It only touches Huge Rocky now, and keeps a building special when many more are added. Built with the
cap (`MOST_BUILDINGS` in `IslandGenerator`), because nobody objected.

**How rare is the Wool Carousel?** The chance above gives half of all worlds one within 26 huge throws.

**On which huge islands?** All that have enough level ground, or only Huge Meadow, where the sheep are.
