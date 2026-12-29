# BUILDINGLOOKPLAN — how every building looks, and what would make it better

> **Status: built, and approved by Arie in the game on 2026-12-29.** The user chose "all of them, one by one" on 2026-12-28.
> See "Progress" below. The review itself was made from pictures of the `.nbt` files at 0.231.0.
> Every design under `data/skyseed/structure/` was looked at from outside, in place on its ground, and cut open.
> `gametest/` and `debug_streets/` were left out.

_To understand this, start by reading "The ten best quick wins" below, then
[StructureParts.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/StructureParts.java) (roof helpers) and
[TradePostTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TradePostTemplates.java) (`shop(...)`)._

## Progress

| Batch | Buildings | State |
|---|---|---|
| 1 | Stable (2), abandoned cottage (3), wizard tower (4) | built, [pull request 72](https://github.com/Gemberkoekje/Skyseed/pull/72) |
| 2 | Witch hut (6), wither arena (7) | built, [pull request 74](https://github.com/Gemberkoekje/Skyseed/pull/74) |
| 3 | Village shops (1), 12 trades in 10 skins | built, [pull request 75](https://github.com/Gemberkoekje/Skyseed/pull/75) |
| 4 | Poultry coop (5), bandit camp and prospectors' camp (8), desert temple (10) | built, [pull request 76](https://github.com/Gemberkoekje/Skyseed/pull/76) |
| 5 | End City base, wing, ship tower and ship (9), buried dungeon and lair (11) | built, [pull request 77](https://github.com/Gemberkoekje/Skyseed/pull/77) |
| 6 | Trial chamber mob rooms (12), nether fortress (13), aquarium (14), graveyard (15) | built, [pull request 79](https://github.com/Gemberkoekje/Skyseed/pull/79) |
| 7 | Overgrown well (16), cairn (17), cobblestone dungeon (18), mineshaft (19) | built, [pull request 80](https://github.com/Gemberkoekje/Skyseed/pull/80) |
| 8 | Collapsed cabin (20), tool shed (21), mine head (22), farmstead (23) | built, [pull request 81](https://github.com/Gemberkoekje/Skyseed/pull/81) |
| 9 | Hunter's blind (24), igloo (25), pasture and wool pens (26), impaled boat (27) | built, [pull request 83](https://github.com/Gemberkoekje/Skyseed/pull/83) |
| 10 | Fishing camp (28), cursed obelisk (29), wizard hut (30), jungle temple (31) | built, [pull request 84](https://github.com/Gemberkoekje/Skyseed/pull/84) |
| 11 | Woodland mansion (32), citadel (33), ruined portal (34) | built, [pull request 87](https://github.com/Gemberkoekje/Skyseed/pull/87) |
| 12 | Piglin trading post (35), bastion (36), village forge (37), village great hall (38) | built, [pull request 94](https://github.com/Gemberkoekje/Skyseed/pull/94) |
| 13 | Biomes We've Gone village homes (39), small village lots (40), fossil dig (41), windmill (42) | built, [pull request 95](https://github.com/Gemberkoekje/Skyseed/pull/95) |
| 14 | Watermill (43), ancient city plaza (44), frozen warren (45), return portal and dragon trophy (46) | built, [pull request 96](https://github.com/Gemberkoekje/Skyseed/pull/96) |
| 15 | AE2 lab (47), trail ruins (48), ocean monument and grand monument (49), Immersive Engineering factory (50) | built, [pull request 97](https://github.com/Gemberkoekje/Skyseed/pull/97) |
| 16 | Train shed (51), powerline pylon and drill rig (52), catacombs (56) | built, [pull request 99](https://github.com/Gemberkoekje/Skyseed/pull/99) |
| 17 | Evoker cell (57), outpost (58), cook's homestead (59) | built, [pull request 99](https://github.com/Gemberkoekje/Skyseed/pull/99) |
| 18 | Substation (53), ruined chapel (54), magitech workshop, distillery, freight depot and essence farm (55) | built, [pull request 109](https://github.com/Gemberkoekje/Skyseed/pull/109) |

**Scope: one large overhaul now, bigger things later**

The user decided on 28 December 2026: the next version gets one large overhaul, and bigger, better and more varied buildings
come in later versions.

- **This overhaul:** the buildings that exist today, down the ranked list. With batch 18 every one of them is done. Buildings 53
  to 55 came last, because decision D1 kept them as they were until the user changed it on 29 December 2026.
- **Later versions:** new buildings, several designs for one building, and buildings that need more room than their island
  gives today. An idea like that goes on the list below and does not make this round larger.

**For later versions**

- More than one design per building, so two islands of the same kind differ.
- Different materials per theme for buildings that grow on many of them, such as the trail ruins (10 themes, one palette).

**Decided while building batch 1**
- Overhangs reach past the old footprint. `StructureParts.shifted` moves the finished piece, so the inside keeps its
  coordinates.
- The stable's front has two double-gated bays where the mock had three single gates: a horse does not fit through a gap
  one block wide. There is no stall divider in the middle either, because that is where the animals spawn.
- The tower's hat ends in a fence, not the lightning rod of the mock. A rod would call lightning onto a wooden roof.
- Every rebuilt piece goes on the list in the `rebuiltBuildingsHoldTogether` gametest. It catches what pictures cannot:
  a lantern under a slab, a vine on a window, grass on planks.
- A rebuilt `.nbt` needs **two** 1.21.1 game-test runs: the first one writes the file, the second one can see it. A piece
  that is not there yet loads as an empty template, so the gametest reports a size of 0 as missing.
- The abandoned cottage has no bed on purpose: a bed in a structure spawns a villager.

**Decided while building batch 2**
- The witch hut's floor is three blocks up, so its mobs need `"height": 3` in the theme. The `witchSpawnsOnTheHutFloor`
  gametest compares all five themes with the template.
- The arena's gate has plain skeleton skulls where the mock had wither ones. Two free wither skulls per seed would be most of
  a Wither.
- Everything new on the arena stands outside the 13×13 obsidian shell. The crying obsidian in the walls has the same blast
  resistance as the obsidian it replaces.

**Decided while building batch 3**
- [VillageShop.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/VillageShop.java) builds the shops for the
  trade posts and the Biomes We've Gone villages. It replaces two near-copies of the same builder.
- Goods are never another trade's work block. The mock had barrels, a composter and a smithing table as decoration, and a
  villager would have taken the wrong job from them. The gametest counts one work block per shop.
- Every skin names its own roof material: spruce on oak, red sandstone in the desert, dark oak on acacia and spruce, slate in
  Salem, and so on. Red Rock and Swamp keep their thatch.

**Decided while building batch 4**
- The coop's fence is doubled in its two front corners. Hay, composter and cauldron stand there, and a chicken could have
  hopped from them over a single fence and off the island. `chickensStayInTheCoop` checks this.
- Mobs spawn within one block of a building's anchor, so nothing there may be a full block. That is why the underside of
  the coop's ramp is a stair, and why the middle of both camps is empty.
- The desert temple's anchor sits in the hole and turns to air. The hole is now the exact middle of the island, which lets
  the ruin around it fit on a pad of 6.

**Decided while building batch 5**
- The End City's pieces are put together by the jigsaw, which silently drops a piece that would touch another one. So the
  ship tower has fins and a cornice on its two free sides only, and the base reaches exactly one block past its walls. The
  ship holds the guaranteed elytra; `endCityAlwaysHasItsShip` checks that it is always there.
- The ship's keel hangs two blocks lower than the old hull. Its deck is still level with the tower.
- There is no gravel in the dungeon's floor, where the mock had some: with nothing below it, gravel falls when a neighbour
  is broken. The sunken patch above the buried room does have gravel, because it lies on the vault.
- The spawner's room keeps its middle 3×3 open and gets no light.

**Decided while building batch 6**
- A theme's `pad` is the radius of a **disc**. A square building needs a pad that reaches its corners, or they can hang over
  the edge of a small island. The graveyard's plot has its corners cut and its crypt in the middle of the back, where the mock
  had it in a corner. The aquarium's footing stops short of the corners.
- Turtles and axolotls step up a whole block. The top of the aquarium's arch is level with the water, so the rim has a coping
  of slabs that the mock did not have.
- Zombies rise within one block of the graveyard's anchor, so the crypt is one block shallower than in the mock and stays out
  of that 3×3.
- The keep reaches out on three sides only. The fourth is the bridge's: one block further and the jigsaw drops the bridge.
- The suspicious gravel in the zombies' room is the head of a grave, so that grave's lid covers only its foot.

**Decided while building batch 7**
- The cairn's islands are bare stone, so its fern and grass stand on moss of its own. The well's outer plants do the same.
- The well's drowned need no `height`. `GenerationJob.freeStandSpot` moves a mob to a free column, here the water shaft or the
  ground beside the curb.
- The lower door of the dungeon stairs is three blocks high. Under a lower lintel you would bump your head on the last step.
- Spawner rooms get no light, because monsters need it dark. Lanterns hang only in the hub, the crossing and the vault.
- The mock had torches in the mineshaft's hub. They are left out: tunnels as old as these are dark.
- A floor board may only be missing where nothing stands on it. Past the edge of an island there is no stone under it.

**Decided while building batch 8**
- The levelled ground is the disc `x² + z² <= pad²`, a little smaller than the mocks draw it. So the tool shed got pad 5, and one
  slab beside the mine's track moved a block closer.
- A spider and a horse are 1.4 blocks wide: next to a wall they start with their head in it and take damage. The rebuilt stable
  made that worse (5 of 9 rolls, was 3). `GenerationJob.freeStandSpot` now looks for a spot where the head is free, and
  `mobsNeverStartInsideABlock` checks it for every rebuilt building. The tool shed has no such spot, so its spider starts on
  the ridge (`height` 6).
- Snow layers melt within three blocks of a lantern, so the cabin's lantern stands away from the drifts.
- Farmland with no water within four blocks turns back to dirt where nothing grows on it. The old farmstead had no water.

**Decided while building batch 9**
- An animal can hop onto anything one block high, and from there over a fence beside it. The pens in the mocks let them out. So the
  hay by the pasture's fence is two high, the rail behind the trough is too, and the wool farm's dye barrels stand outside.
  `animalsStayInTheirPens` checks it.
- Every **red** bed in a structure gets a villager (`GenerationJob.spawnVillagersAtBeds`). The igloo's bed is light blue.
- The igloo needs pad 5 for its tunnel. Its dome's centre is one block behind the anchor.
- Snow layers cannot lie on ice or packed ice, so on the impaled boat they are only on the wood.
- `put`, `clear`, `drift`, `shutter`, `topSlab`, `standingBarrel` and `waterCauldron` are shared helpers in `StructureParts` now.

**Decided while building batch 10**
- A stair at y=0 beside a building's floor makes a dip, not a step: that layer replaces the ground, and its top is level with it.
  The jungle temple's threshold is full blocks.
- The jungle temple's trap works in one line across the room (`Traps`). Arie could open the chests from in front of the string, so it
  now lies right behind the door, and the chests stand behind a cross wall with one low gate.
- The fishing camp has water of its own, enclosed by its beach, so it does not need to stand at the island's pond.

**Decided while building batch 11**
- The jigsaw drops a piece whose box touches another one, without a word. The mansion's long hall had its doorways six blocks
  apart, too close for two wings of seven, so it always got two wings instead of four. They are eight apart now, and
  `mansionHasAWingAtEveryDoorway` counts the wings of every hall.
- The mansion's porch and eave may only stand at the front, the one side without wings.
- The ruined portal's frame, and its place over the anchor, are the same as before on both sides: that is where the two sides
  are lined up. `Jigsaw.ANCHOR_LOCAL` has to follow when the anchor moves inside the template.
- The weathering of large walls uses `StructureParts.scatter`. `mix` makes stripes on a wall wider than a few blocks.

**A look at batches 1 to 11 on grown islands** ([pull request 92](https://github.com/Gemberkoekje/Skyseed/pull/92))

All rebuilt buildings were grown on real islands with the island check (`island-check/check.py`, three seeds for the small
ones) and looked at from outside, per floor and at night.

_To understand this, start by reading
[BuildingSites.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/BuildingSites.java), then `placeStructures` in
[GenerationJob.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/GenerationJob.java) and `bankPad` in
[IslandGenerator.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/IslandGenerator.java)._

- The island grows its trees before its buildings, and a building's file has no air in it. So a trunk or a leaf that is in
  the way stays inside. The jigsaw now puts a building together first (`Jigsaw.Assembly`) and places it later; in between,
  `BuildingSites` moves the trees. A buried building is no obstacle for a tree.
- A pad is a flat disc, three blocks thick, at the height of the island's top. On a domed island its edge was a cliff with
  a gap under it, which no picture on flat ground showed. `levelStructurePad` fills the gap and `bankPad` slopes the edge.
  A pad that reaches the rim cannot slope, so an entrance needs its own free block: that is why the graveyard and the mine
  head have pad 7.
- The straight Biomes We've Gone streets had the building's side of the connector where the street's side belongs. That side
  draws from the pool `minecraft:empty`, so nothing stood there, without a word. `straightStreetsHaveLots` checks them.
- A closed loft is a dark room, also when nobody can get in. `closedRoomsAreLit` finds them in every rebuilt building.
- A structure file made in 1.21.1 shows a changed floor or lantern only on the second game-test run (see batch 1).
- Left as it is: the aquarium's axolotls hunt the fish they live with, as they do everywhere in the game.
- Test servers and island checks go through GPU Stick with `--share 0` and the memory they need, as they use no GPU.

**Decided while building batch 12**

_To understand this, start by reading
[VillageLandmarks.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/VillageLandmarks.java) and
[BastionTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/BastionTemplates.java)._

- The forge and the great hall are in one class, `VillageLandmarks`, and use the shops' `Skin`. That replaces two copies of
  the forge. The Biomes We've Gone villages have a shrine hall instead of the great hall.
- Both are 7 wide, as wide as the shops that share their lots, and 9 deep. The connector moved from x = 2 to x = 3.
- A forge has one work block, the smithing table. The mock left out the cauldron, the grindstone and the barrels on purpose:
  each belongs to another trade. The great hall has none and no bed, so no villager appears there.
- The forge has a lantern in its closed loft, which the mock did not show. Otherwise monsters appear there.
- Nothing sticks out of a bastion piece on the side where a courtyard can join, or the jigsaw drops the courtyard.
- `rebuiltBuildingsCanBeWalkedInto` takes the doors out of a piece before it walks, because it sees a shut door as a wall.
- Every test run is at another place in the world, and an island depends on its place: cave cells are dressed in an order that
  follows from it, so the same seed gets a hidden cave in one run and a ravine in the next. `theGroundSlopesDownFromABuilding`
  failed on GitHub over a ravine beside the Citadel. It plans its islands without caves, water and lava now, and allows no
  ledge at all. A test that plans an island from its own place has to cope with whatever comes up, a rare building included.

**Decided while building batch 13**

_To understand this, start by reading
[VillageHomes.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/VillageHomes.java) and
[VillageLots.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/VillageLots.java), then `fossilDig` in
[CommonRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CommonRuinsTemplates.java) and `windmill` in
[CreateRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CreateRuinsTemplates.java)._

- A home, a garden and a street's end take the place of a surplus shop by position, without a check on their size
  (`Jigsaw.normaliseCappedPieces`). So they are laid out on the shop's 7×7 lot, with the door on x = 3. Nothing may be larger.
- The room for a village is checked before those swaps too. The tower home is 14 blocks high and a village only claimed 10, so
  `Footprint` now claims as much height as the tallest filler of that village (`Jigsaw.tallest`). `fillersFitTheLotsTheyFill`
  caught it.
- `VillageLots` replaces two copies of the square, the green, the garden and the street's end. Each village names its
  materials there, and `VillageHomes` uses the shops' `Skin`.
- No cauldron as a trough: that is the leatherworker's work block. Two logs and an open trapdoor hold the water.
- The Village Center puts an anvil in the middle of its square, where the lamp post stands now. It goes on the step beside the
  post (`GenerationJob.centerpieceSpot`). An iron golem starts two blocks aside when the post fills the middle.
- The fossil dig lies at `"sink": 2`. Its template carries its own air, and its floor is stone near the rim, where sand would
  fall out of a thin island. The badlands read the same file through the processor list `skyseed:red_sand`.
- The windmill has Create's sails and not the wool or trapdoors of the idea below. It only grows with Create installed.
- The middle of a home's front step is a joint block, and those turn into a vanilla block. So the step is always the home's
  stone floor: planks of the mod turned into one yellow oak plank in front of the porch.
- The swamp's lots have their brown mushroom in a pot, which the mock did not show: a loose one pops off in daylight.

**Decided while building batch 14**

_To understand this, start by reading `watermill` in
[CreateRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CreateRuinsTemplates.java) and `steps` in
[StructureParts.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/StructureParts.java), then
[AncientCityTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/AncientCityTemplates.java),
[FrozenWarrenTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/FrozenWarrenTemplates.java),
[ReturnPortalTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/ReturnPortalTemplates.java) and
[DragonTrophyTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/DragonTrophyTemplates.java)._

- The watermill's race has one spring, at the sluice, and the template holds the flowing water behind it level by level. A race
  full of springs, as in the old mill and in the mock, stands still and turns nothing. The mock's lily pad is left out: it only
  floats on a spring.
- Create fills the eight cells round the hub of a large water wheel itself, one tick after it is placed, and breaks the wheel
  when something stands there. So the template leaves them empty, and `watermillWaterRuns` counts them with `-PwithCreate`.
- `StructureParts.steps` turns the edge of a round platform into stairs with the right corner shapes.
- Rim cells of the ancient city that have crumbled away are left out of the template, so the island's own ground shows there.
- Snow layers pop off ice and packed ice, but not off blue ice or snow. `FrozenWarrenTemplates.bedSnow` puts snow under them.
- A glass pane grows an arm toward anything solid beside it. The icicles only hang where all four sides are free.
- Everything keeps its pad, so no island got larger.

**Decided while building batch 15**

_To understand this, start by reading
[OceanMonumentTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/OceanMonumentTemplates.java) and
[TrailRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrailRuinsTemplates.java), then
`guttedLab` in [AeRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/AeRuinsTemplates.java) and
`factory` in [IeRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/IeRuinsTemplates.java)._

- Both ocean monuments come from one method, `monument(tiers)`. The water within one block of the anchor stays open from the
  floor to the surface, because the guardians start there.
- A fall is one spring with a brick on all four sides and three blocks of falling water under it. A spring that has air beside
  it runs out sideways. `monumentWaterStaysInTheBasin` lets the water flow for five seconds and compares every cell.
- The trail ruins' trench holds real air blocks, so it digs itself out of the island. `shifted` now also moves a piece up, for
  pieces that reach below their own zero.
- Immersive Engineering's conveyor belt needs no power. `factoryBeltRuns` puts coal on it and waits until it is in the crate
  (`-PwithImmersiveEngineering`).
- An `alu_post` of Immersive Engineering is one part of a post four blocks high, so the mast is made of steel scaffolding.
- Everything keeps its pad and its `sink`.

**Decided while building batch 16**

_To understand this, start by reading `trainShed` and `drillRig` in
[CreateRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CreateRuinsTemplates.java), then
`powerline` in [IeRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/IeRuinsTemplates.java), and
`bonesAndCandles` and `ribs` in
[CatacombsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CatacombsTemplates.java)._

- The rig and the pylon got more than the better footing this list asked for: a taller derrick, and legs under the mast. The
  user approved that in the mocks.
- The rig's machine is crank, gearbox (axis X), drill. It works because the drill's block is the anchor cell: its
  `final_state` is coal ore, straight under the drill. `drillRigDrillsWhenCranked` turns the crank (`-PwithCreate`).
- A zombie needs block light 0 where it appears, up to four blocks from its spawner. So soul fire (light 10) stays out of the
  crypt's two upper halls, and the candles there stand alone (light 3). `cryptSpawnersStayInTheDark` measures it.
- **A skull at rotation 0 looks north, a sign at rotation 0 looks south.** `StructureParts.skull(head, to)` takes the direction
  it looks in. The mock pictures draw a skull as a plain cube, so they cannot show a wrong one.
- The crypt's walls are one block thick in places. `niches` fills in the rock behind and beside a skull.
- The ground a building is sure to get is a round disc as wide as its `pad`. Outside it nothing may fall: the outer corners of the
  shed's gravel yard fell off the smallest Rocky island, so they are andesite now.
- Chains stand in for the power lines: Immersive Engineering keeps its wires in the world's data, not in blocks.
- Everything keeps its pad and its `sink`.

**Decided while building batch 17**

_To understand this, start by reading `evokerCell` in
[RareStructureTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/RareStructureTemplates.java), then `tower`
in [OutpostTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/OutpostTemplates.java), and `brook` in
[FarmersRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/FarmersRuinsTemplates.java)._

- All three got more than the small fixes this list asked for. The user approved that in the mocks.
- **Farmer's Delight's rice always holds a water source**, whatever it stands in. The old homestead had it on top of the soil,
  so there was a loose spring in the vegetable bed. Now it stands where the brook springs. `homesteadBrookRunsFromTheRice`
  lets the water flow (`-PwithFarmersDelight`).
- The brook is drawn with the levels the game would give it, one lower with every block, so nothing moves when it first ticks.
- An illager banner is a white banner with eight patterns and a name in its block entity, copied from vanilla's watchtower:
  `StructureParts.illagerBanner`. `illagerBannersShowTheirPatterns` checks both on both nodes.
- A mod name may now end in properties its vanilla stand-in does not have, as in `farmersdelight:skillet[support=true]`.
- The outpost's front door sat inward from the wall. It now closes flush with it, like the other front doors. The mocks still
  show the old door.
- A pillager needs block light 8 or less where it appears. `outpostSpawnerHasADarkRoom` measures the watch room.
- Everything keeps its pad and its loot. The outpost's second chest moved from beside the spawner to a corner.
- **A wall is a one-way door for a mob that stands on something.** In the desert hamlet of batch 14 a villager climbed onto the
  trough's post and over the wall behind it, and could not get back to its bed. Where the hedge is a wall, the row behind the
  trough is now a low block (`VillageLots.hamletGreen`). `a_villager_comes_back_from_behind_the_green` walks it in every style.

**Decided while building batch 18**

_To understand this, start by reading `ruinedChapel` in
[RareStructureTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/RareStructureTemplates.java), then
[MultiModRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/MultiModRuinsTemplates.java): one method
per building, each made of one method per part._

- These are the small versions, on the islands they already had. The large ones for huge islands stay in
  [EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md).
- Everything keeps its pad, its loot and its mobs. The new height is up, not out: chimneys, a mast, a crane and a bell-cote.
- No gate got easier (rule D4 in the javadoc of each builder). New are eleven Create tracks where six rails lay, a second
  harvester where a drill hung, and six high-voltage connectors where there was one.
- The five with mod blocks only grow when both their mods are there, so mod blocks may hold up a vanilla roof. The plain gametests
  see only the vanilla shell. Run them with `-PwithContentMods` too.
- The farm has **one** spring, in the tub. It falls through the spout and gets one lower with every block of the ditch, down to 7
  at the end. `the_essence_farm_keeps_its_water` lets it run for four seconds and compares every cell.
- A Create press needs one free block between itself and its bed, and its shaft lies along the way it faces.
  `workshopPressWorksWhenCranked` turns the crank until the iron on the bed is a sheet (`-PwithCreate`).
- Create's `track` starts out as `zo`. Along X it must say so: `create:track[shape=xo,turn=false]`.
- An Immersive Engineering connector that faces down stands on the block below; one that faces up hangs from the block above.
- `roofStairsClimbTowardTheRidge` now compares stairs of one block only. It took the shoulder of the forge's brick chimney and the
  dark roof beside it for one roof.

## The verdict

You are right: most of them can look better cheaply. The same five weaknesses come back almost everywhere.

1. **Walls and roof in the same wood.** The building reads as one lump. A second wood for the roof is the cheapest fix there is.
2. **Flat lids.** Stable, abandoned cottage, wizard tower, a third of the shops and the wither arena end in a flat top.
3. **Nothing sticks out or goes in.** No overhang, porch, buttress or recessed door, so every wall is one flat plane.
4. **Walls start straight out of the grass.** A cobblestone or mossy bottom row and some clutter would seat them.
5. **Ruins that are a tidy box with holes in it.** A ruin needs one side that really fell down, with the rubble still lying there.

The best work already in the mod shows the way: the End Portal chamber, the outpost, the war barrow, the ocean ruin,
the inferium plot and the cook's homestead. Leave those alone.

**Effort.** *Small*: a few dozen lines in one builder, same footprint. *Medium*: a new roof or footprint, or several pieces.
*Large*: a redesign.

## The ten best quick wins

| # | Building | The change in one line | Effort | Grown by | Mock |
|---|---|---|---|---|---|
| 1 | Shops in every village (12 designs, up to 10 skins) | Second roof wood, real hip and gable roofs, door set back in a porch, trade goods | small + medium | Trade Post, Village Center, all village biomes | yes |
| 2 | Stable | Overhanging spruce gable with a hay loft, log frame, cobblestone foot | medium | its own seed | yes |
| 3 | Abandoned cottage | Half-fallen gable roof, bare rafters, broken corner, chimney | medium | Hamlet, Piglin Trading Post | yes |
| 4 | Wizard tower | Tall crooked hat on a flared stone rim, corner buttresses | medium | 6 seeds | yes |
| 5 | Poultry coop | Raise it on legs with a ramp, spruce roof, nest boxes | small | its own seed | no |
| 6 | Witch hut | Raise it on stilts, porch and ladder, steep dark roof, crooked chimney | medium | its own seed + 4 | yes |
| 7 | Wither arena | Blackstone corner towers, buttresses and battlements outside the untouched obsidian shell | medium | its own seed | yes |
| 8 | Bandit camp and prospectors' camp | Real A-frame tents instead of solid wool bars | small | 3 + 3 seeds | no |
| 9 | End City start, wing and fat tower | End stone brick bands, corner pillars, a purpur stair cornice | medium | its own seed | no |
| 10 | Desert temple | A broken sandstone ring above ground, so the island is not empty | medium | its own seed + 5 | no |

If you want only one, take **the shops**. Two builders cover every village in the mod.
If you want the biggest change on one island, take **the stable**.

The six mock pictures were made from edited scratch copies of the `.nbt`. They show the intended look, not final blocks.

## All buildings, ranked by improvement per effort

"Seeds" is how many seed themes can grow it. **[D1]** marks the six small "epics" that
[EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md) used to keep exactly as they were. The user changed that, and batch 18 rebuilt them.

### Tier A — clear wins

**1. Village shops** — 12 designs, `trade_post*` and `village_*`
- *Works:* log posts, plaster band, cobblestone foot; every shop has its work block and bed.
- *Weak:* all twelve share one 7×7 shell with everything flush. The roof is the wall wood. Flat roofs are a lid with a
  rim, and "stepped" roofs are a pyramid of solid planks. Inside: a bed, a work block and a torch in the middle of the floor.
- *Improve:* (a) give each palette its own roof wood, for example spruce on oak (**small**); (b) build STEPPED with
  `hipRoofStair` and replace FLAT with a gable turned sideways, so a street alternates (**small**); (c) set the door wall
  back one block as a porch with a hanging lantern, and add a rug, a counter and goods per trade (**medium**).

**2. Stable** — 1 seed
- *Works:* open front with gates, hay.
- *Weak:* a windowless oak box with a flat roof. It is the whole island, so there is nothing else to look at.
- *Improve:* (a) `gableRoof` in spruce with one block of overhang (**small**); (b) stripped oak log frame, cobblestone and
  mossy cobblestone bottom row, fence vents in the side walls (**small**); (c) spruce slab loft with hay bales behind an open
  loft door, fence stall dividers, a water cauldron as trough, hay stacked outside (**small**).

**3. Abandoned cottage** — 2 seeds
- *Works:* the corner logs, the webs and the chest.
- *Weak:* a clean plank cube with five neat holes in a flat lid. It looks unfinished, not abandoned.
- *Improve:* (a) spruce gable roof with one quarter fallen in, showing a log ridge beam and stair rafters (**medium**);
  (b) bottom row of cobblestone and mossy cobblestone, one corner broken down in steps, the fallen roof lying beside it
  (**small**); (c) stone chimney with a dead campfire, moss, ferns and vines inside (**small**).

**4. Wizard tower** — 6 seeds
- *Works:* the inside is charming: books, amethyst, brewing stand, webs.
- *Weak:* a 5×5 stone box with an almost flat two-step cap. Nothing says "wizard".
- *Improve:* (a) flared rim of upside-down stone brick stairs and a tall dark oak hat with a bent tip (**medium**);
  (b) mossy buttresses at the corners and a stair hood over the door (**small**); (c) carry the balcony on brackets; today
  it touches nothing (**small**).

**5. Poultry coop** — 1 seed
- *Works:* a gable roof at least, and the right size.
- *Weak:* all oak, no windows, sits flat on the grass, reads as a small shed.
- *Improve:* (a) lift it one or two blocks on oak fence legs with a ramp of stairs or slabs (**small**); (b) spruce roof
  with overhang (**small**); (c) a row of barrels or composters with hay as nest boxes on the side, and a small fenced run (**small**).

**6. Witch hut** — 5 seeds
- *Works:* roof and dark corner logs.
- *Weak:* the same cottage shape as every other house. No stilts, no porch, open doorway, nearly empty inside.
- *Improve:* (a) raise it three blocks on spruce logs with a fenced porch and ladder (**medium**); (b) steeper dark oak roof
  patched with spruce, with the front ridge sagging one block (**small**); (c) cobblestone chimney outside, brewing corner,
  potted mushrooms, vines (**small**).

**7. Wither arena** — 1 seed
- *Works:* it survives the fight, and the soul sand patch and anchor corner make sense.
- *Weak:* the plainest box in the mod, a black cube with glowstone dots. The gate is an unmarked hole.
- *Improve:* leave the obsidian shell alone and build outside it. (a) Corner towers and sloped buttresses of polished
  blackstone brick (**medium**); (b) battlements on the rim and veins of crying obsidian (**small**); (c) a gate frame of
  chiseled blackstone with wither skulls and soul campfires (**small**).

**8. Bandit camp and prospectors' camp** — 3 seeds each
- *Works:* good clutter and layout.
- *Weak:* the tents are solid bars of wool two blocks high, so they read as coloured logs.
- *Improve:* (a) A-frame tents: a fence ridge pole, wool sloping down in two steps, open ends, a bed or carpet inside
  (**small**); (b) a campfire ring with stripped log seats (**small**).

**9. End City** — 13 pieces, 1 seed
- *Works:* the stacked tower reads very well when assembled, and `floor_b`, the bridges and the tower pieces are fine.
- *Weak:* `start`, `wing` and `fat_tower` are bare purpur cubes. The ship is short and blunt.
- *Improve:* (a) reuse `floor_b`'s end stone brick bands on those three (**small**); (b) purpur pillars standing one block
  proud at the corners with a purpur stair cornice (**medium**); (c) a longer ship hull with a mast and sail (**medium**).

**10. Desert temple** — 6 seeds
- *Works:* the buried trap chamber is a nice surprise.
- *Weak:* above ground there is a one-block hole in bare sand. On its own seed the island looks empty. Chamber walls are bare.
- *Improve:* (a) a broken ring of low sandstone walls with two stumps of pylons in orange and blue terracotta around the
  hole (**medium**); (b) a chiseled sandstone and orange terracotta band around the chamber (**small**).

**11. Buried dungeon and lair** — 6 pieces, 2 designs, 3 seeds each
- *Works:* the lair has an entrance.
- *Weak:* the buried room is plain cobblestone and nothing shows at the surface. (Corrected: it is not 100% clean, the
  pool's `hamlet_weathering` processor turns 30% of it mossy when it is placed.) The lair's mouth reads as loose floating cobbles.
- *Improve:* (a) reuse the mossy scatter of `dungeon_complex`, add bones, webs and a cracked floor (**small**); (b) frame the
  lair as a cellar mouth with side walls and stair steps (**small**); (c) a sunken mossy patch above the buried room as a hint (**small**).

**12. Trial chamber mob rooms** — 15 pieces, 1 seed plus 1 rare
- *Works:* the tuff and copper mosaic is good and the hub is strong.
- *Weak:* the zombie, skeleton, spider, breeze, treasure and end rooms are one shell with another spawner.
- *Improve:* (a) turn the ceiling cornice round, see defect 1 (**small**); (b) one signature per room: graves for zombies,
  bone pillars and targets for skeletons, webs and a pit for spiders, open grates and chains for the breeze (**small** each).

**13. Nether fortress** — 7 pieces, 1 seed plus the blaze room on 4 more
- *Works:* the bridge spans and pillars.
- *Weak:* `keep` and `blaze_room` are open brick boxes.
- *Improve:* (a) battlements of nether brick wall and fence on the rim (**small**); (b) red nether brick bands and arched
  windows from stairs (**small**); (c) thicker corner pillars (**small**).

**14. Aquarium** — 1 seed
- *Works:* a glass tank as an island is a good idea.
- *Weak:* three blocks of coral in a large bare tank with raw glass edges.
- *Improve:* (a) kelp, seagrass, coral fans, sea pickles and a small rock arch (**small**); (b) a prismarine or log frame
  along the edges (**small**).

**15. Graveyard** — 3 seeds
- *Works:* graves and mood.
- *Weak:* the crypt is a two-block cube and the dead tree is a square arch of logs.
- *Improve:* (a) a proper dead tree with sideways branches (**small**); (b) a crypt with a stair roof and an iron door
  (**small**); (c) podzol mounds and a broken but continuous fence (**small**).

**16. Overgrown well** — 4 seeds
- *Works:* a nice shape. *Weak:* hardly overgrown.
- *Improve:* vines, moss carpet, leaves on the roof, one broken post (**small**).

**17. Cairn** — 5 seeds
- *Works:* small and quiet. *Weak:* four loose pillars.
- *Improve:* taper the main stack with walls and slabs, add a broken ring of low stones and an offering (**small**).

**18. Cobblestone dungeon complex** — 14 pieces, 3 seeds
- *Works:* the mossy scatter; the cell block and the vault have character.
- *Weak:* the rest is cobblestone in one tone with flat ceilings.
- *Improve:* (a) stone brick arches at every doorway (**small**, it repeats everywhere); (b) cracked and mossy brick paths
  through the floor (**small**); (c) hanging chains, cages and a few lanterns (**small**).

**19. Mineshaft** (`mineshaft_mesa` is a re-skin in dark oak) — 7 pieces, 2 seeds
- *Works:* the corridors with supports. *Weak:* `start`, `room` and `cross` are clean plank platforms.
- *Improve:* (a) ragged floor edges, gaps and gravel (**small**); (b) cross beams in the three open pieces (**small**).

### Tier B — worth doing when you are in that file

**20. Collapsed cabin** (2) — *Works:* gable, chimney, caved corner. *Weak:* all one spruce. *Improve:* cobblestone foot, snow on the roof, dark oak roof (**small**).

**21. Tool shed** (3) — *Works:* L shape and lean-to. *Weak:* all oak. *Improve:* spruce roof, cobblestone foot (**small**).

**22. Mine head** (3) — *Works:* the idea. *Weak:* two posts and a slit, no lintel, so its lantern hangs from nothing. *Improve:* log lintel and a dirt and cobblestone mound behind it (**small**).

**23. Farmstead** (3) — *Works:* honest little plot. *Weak:* very sparse. *Improve:* continuous broken fence, a scarecrow with a body, a lean-to (**small**).

**24. Hunter's blind** (3) — *Works:* readable. *Weak:* thick log legs. *Improve:* fence legs, leaves as camouflage, a sloped roof (**small**).

**25. Igloo** (3) — *Works:* the dome. *Weak:* lumpy steps, bare inside without a bed. *Improve:* a short entrance tunnel, smoother rings, a bed and a rug (**small**).

**26. Pasture and wool pens** (1 each) — *Works:* clear. *Weak:* bare fence rings. *Improve:* log corner posts, a lean-to shelter, a trough; dye barrels at the wool pen (**small**).

**27. Impaled boat** (2) — *Works:* a great idea. *Weak:* the hull reads as a plank pile from some sides. *Improve:* a mast with a torn wool sail, more missing hull (**small**).

**28. Fishing camp** (2) — *Works:* the boat. *Weak:* little sign of fishing. *Improve:* a short jetty, a drying rack from fences and trapdoors (**small**).

**29. Cursed obelisk** (6) — *Works:* strong silhouette. *Weak:* one tone. *Improve:* crying obsidian and chiseled blackstone accents, a snapped tip lying beside it (**small**).

**30. Wizard hut** (6) — *Works:* pointed roof. *Weak:* solid and still. *Improve:* lit window, crooked tip, vines (**small**).

**31. Jungle temple** (4) — *Works:* stepped pyramid. *Weak:* flat faces, unmarked entrance. *Improve:* a stair-framed entrance with a chiseled face, cracks and leaves (**small**).

**32. Woodland mansion** (2; 3 cores and 3 wings) — *Works:* assembled silhouette, rugs, the library. *Weak:* nearly all dark wood, empty upper floor, wings share one shell. *Improve:* birch or white terracotta panels between the timbers (**medium**); dormers or a chimney (**small**); furnish the upper floor (**medium**).

**33. Citadel** (1) — *Works:* the mass, and the library floor is excellent. *Weak:* three stacked boxes, evenly dotted windows, moss and deepslate in straight vertical stripes, an empty hall and throne room. *Improve:* scattered weathering instead of stripes (**small**); a ledge of upside-down stairs at each setback (**small**); corner turrets, a throne with carpet, long tables (**medium**).

**34. Ruined portal** (10; `portal_nether` is a variant) — *Works:* instantly clear. *Weak:* small and bare. *Improve:* spreading netherrack and magma, a broken stone brick footing, chains (**small**).

**35. Piglin trading post** (1) — *Works:* open market hall. *Weak:* low, dark, almost no goods. *Improve:* counters, gilded blackstone trim, crimson slab roof edge, lanterns (**small**).

**36. Bastion** (1, `remnant` on 3; 5 pieces) — *Works:* the remnant with crying obsidian. *Weak:* open blackstone pens; housing is very plain. *Improve:* broken battlements and chains (**small**); basalt pillars and half an upper floor in housing (**medium**).

**37. Village forge** — *Works:* the patio. *Weak:* flat-roofed L. *Improve:* a lean-to roof of stairs over the hearth (**small**).

**38. Village great hall** — *Works:* size. *Weak:* tall blank gable walls. *Improve:* timber frame, a high window, banners (**small**).

**39. BWG village houses** (`house_cottage`, `house_long`, `house_porch`, `house_tower`) — *Works:* varied shapes and lovely palettes, Red Rock, Skyris and Forgotten most of all. *Weak:* `house_tower` has a flat top; Salem's oak plaster band is a yellow stripe on green. *Improve:* a pitched cap on the tower; another band block for Salem (**small**).

**40. Village small lots** (square, garden, hamlet hub, street ends) — *Works:* paths. *Weak:* bare; the square is a cross of cobblestone with one lantern. *Improve:* mixed paving, a trough, a bench, a hedge (**small**).

**41. Fossil dig** (6) — *Works:* the theme. *Weak:* a heap of bone cubes. *Improve:* rib arches using the bone block's axis, a skull shape, a dug pit with sand steps (**medium**).

**42. Windmill** (4) — *Works:* the height. *Weak:* the sails are loose white cubes. *Improve:* four fence arms with wool or trapdoor panels in one plane, on a tapered stone stump (**medium**).

**43. Watermill** (3) — *Works:* the wheel. *Weak:* the hut is a plank slab. *Improve:* stone walls and a broken pitched roof (**medium**).

**44. Ancient city plaza** (1) — *Works:* the frame. *Weak:* a flat square with four pillars and a box hut in the centre. *Improve:* broken walls and arches at the edge, creeping sculk, chipped rim (**medium**).

**45. Frozen warren** (1) — *Works:* the ice spires. *Weak:* empty inside. *Improve:* icicles, bone piles, snow nests (**small**).

**46. Return portal and dragon trophy** (1 each) — *Works:* clean. *Weak:* a little sterile. *Improve:* stairs on the step edges, some worn end stone (**small**).

**47. AE2 lab** (6) — *Works:* the broken dome. *Weak:* one shade of blue. *Improve:* smoother steps, dark accents (**small**).

**48. Trail ruins** (10) — *Works:* fits archaeology. *Weak:* three specks at the surface. *Improve:* two stub walls and a decorated pot above ground (**small**).

### Tier C — more work, or little to gain

**49. Ocean monument and grand monument** (2 and 1, one design in two sizes) — *Works:* the size. *Weak:* above ground it is a square swimming pool with eight thin pillars; inside is a bare floor with the gold core. *Improve:* a stepped prismarine crown with arches between the pillars, sea lantern clusters, inner walls (**large**).

**50. IE factory** (6) — *Works:* the machines. *Weak:* flat metal lid, patchwork walls. *Improve:* a sawtooth roof and a chimney (**medium**).

**51. Train shed** (3) — *Works:* the broken arch. *Weak:* one material. *Improve:* contrasting roof, longer track (**small**).

**52. Powerline pylon** (6) and **drill rig** (6) — good silhouettes. *Improve:* only a concrete or gravel footing (**small**).

**53. Substation** (3) **[D1]** — *Weak:* one quartz half and one rusty half. *Improve:* mix the two, add a roof stub (**medium**).

**54. Ruined chapel** (12) **[D1]** — *Works:* altar, stained glass, candles. *Weak:* the three straight ribs read as a garden pergola and the walls all end level. *Improve:* pointed arches from upside-down stairs, a taller front gable with a round window, buttresses, rubble (**medium**). It is on more seeds than any other building, so it would sit in the top five without D1.

**55. Magitech workshop** (3), **distillery** (3), **freight depot** (3), **essence farm** (3) **[D1]** — *Weak:* low open boxes, and the farm's trellis is heavy square logs. *Improve:* broken rafters and a collapsed wall; copper chimney; a crane arm; fence and slab trellis (**small** to **medium** each).

**56. Catacombs** (1) — strong inside. *Improve:* bone, candle and soul fire accents against the grey (**small**).

**57. Evoker cell** (3) — attractive. *Improve:* a ridge on the flat top (**small**).

**58. Outpost** (5) — one of the best. *Improve:* sloped tents, banners on the lookout, close the gap under the roof (**small**).

**59. Cook's homestead** (6) — good. *Improve:* darker roof, a path to the door (**small**).

**60. War barrow** (1), **ocean ruin** (1), **inferium plot** (4), **vault cell** (1), **village stalls, wells, piers, fields and pens** — good enough. Leave them.

**61. End portal chamber** (1) — the best building in the mod. Leave it.

**Not reachable in play:** `hamlet/cottage_*` (only used by test themes) and `village_center/hall_*` and `plaza` (used by
no theme). They are plain, but improving them changes nothing in the game.

## What is only a re-skin

- `trade_post_desert`, `_savanna`, `_spruce`: the same 32 pieces as `trade_post` in another palette. The desert set is all
  sandstone with almost no contrast, so give it terracotta bands and coloured awnings.
- `village_forgotten`, `_pumpkin_patch`, `_red_rock`, `_salem`, `_skyris`, `_swamp`: one set of 36 pieces in six palettes.
- `mineshaft_mesa`: `mineshaft` in dark oak with gold.
- `dungeon/buried_*` and `dungeon/lair_*`: two designs, each with three spawners.

## Defects seen on the way

These are not matters of taste. New ones first, wrong-way blocks at the top.

**State on 2026-12-28:** defects 1 to 3 are fixed ([pull request 73](https://github.com/Gemberkoekje/Skyseed/pull/73)). The stable's
chest (2) and the wizard tower's balcony (13) went with their rebuilds in batch 1. The village forge's torch (7) went
with batch 3, the End City's chests (6) with batch 5, and the canopy at the end of a fortress bridge (11) with batch 6.
Batch 7 took the mineshaft's chest (5) and, out of 2, the overgrown well and the treasure vault. Batch 8 took the mine head's
lantern (12). Batch 9 took the impaled boat's chest (2),
and batch 10 those of the cursed obelisk and the fishing camp (2). Batch 11 took the library wing's chest (4), the citadel's
chandeliers and loose pane (8), the mansion's lanterns and carpets (10), its front torches and the citadel's upper banners.
Batch 12 took the chests of the bastion's bridge and treasure ruin (2) and the forge's railing, and
batch 13 the one of the fossil dig (2).
The rest is open, and gets fixed when its building is rebuilt.

**Blocks facing the wrong way**
1. **Trial chamber ceiling cornice, 9 pieces** (`crossing`, `end`, `room_small`, `room_breeze`, `room_skeleton`,
   `room_spider`, `room_treasure`, `room_zombie`, `vaulted_chamber`): the upside-down stairs have their full side toward
   the room and a gap against the wall. `crownCornice` in `TrialChamberTemplates.java` turns them inward; the hub's
   `beltRect` in the same file turns them toward the wall, which is right.
2. **Chests with their front against a block:** `animal/stable` (1,1,3), `bastion/bridge` (10,4,4), `bastion/treasure`
   (5,1,4), `cursed_obelisk` (4,1,2), `dungeon_complex/treasure_vault` (3,1,5), (2,1,4) and (4,1,4), `fishing_camp`
   (0,1,2), `fossil_dig` (0,1,2), `impaled_boat` (5,2,5), `overgrown_well` (4,1,2). They still open.
3. **Citadel library:** all 68 chiseled bookshelves face north, and only 16 of those fronts are visible. The others show a blank side.

**Chests that cannot open**

4. `woodland_mansion/wing_library` (3,1,5): a bookshelf sits on top.
5. `mineshaft/room` and `mineshaft_mesa/room` (5,1,1): a log sits on top. Already in `PLANOFPLANS.md`, still there.

**Blocks held up by nothing**

6. `end_city/start` (4,2,4) and `end_city/wing` (2,2,3): the chest floats one block above the floor.
7. Village `forge` (1,2,1), all 10 skins: a torch on nothing.
8. `citadel/keep`: 16 chandelier lanterns at y=16 hang from nothing, and one glass pane (10,8,3) floats above the gate.
9. `catacombs/crypt`: three soul lanterns (10,4,14), (10,4,6), (6,4,10), two candles (9,2,13), (11,2,13), and three loose
    blocks above ground (15,18,9), (11,19,5), (9,19,5).
10. `woodland_mansion`: three upper-floor lanterns per core and one per wing hang from nothing; two carpets per core lie over the open stairwell.
11. `nether_fortress/end`: a canopy of three stairs at (2,5,2) to (2,5,4) floats.
12. `mine_head/adit` (3,3,4): the lantern has no beam.
13. `wizard_tower/tower` (5,4,2) and (5,5,2): the balcony touches nothing.
14. `outpost/tower`: a one-block gap between the corner posts and the roof.

**Already on your list:** mansion front torches, citadel upper banners, missing corner stairs on End City and Trial Chamber
pieces, the citadel wall gap, the mansion gable gap, the Trade Post forge railing.

**Already fixed in 0.231.0:** the furnaces in the igloo and in all ten village forges faced a wall; both scans were rerun on the current files.

**How sure:** defects 1 to 3 come from a scan of every piece, then a look at the neighbouring blocks. That scan only knows
stairs, chests, furnaces and a few work blocks. Doors, beds, signs and heads were only judged by eye.

## Before you build: things that will bite

- **Island room.** A pad is only solid out to its radius. The wider mocks need more than they have today:

  | Mock | Reaches from the centre, in blocks | Pad now | Smallest island radius now | Needs |
  |---|---|---|---|---|
  | Stable | 5 | 5 | 7 | nothing |
  | Shops | same 7×7 lot | – | – | nothing |
  | Wizard tower | 4.2 | 5 | 6 | nothing |
  | Abandoned cottage | 5.7 | 5 | 7 (Piglin Trading Post) | pad 6 |
  | Witch hut | 5 (the ladder) | 4 | 5 | pad 5, radius 6 on its own seed |
  | Wither arena | 10 (corner towers) | 7 | 9 | pad 10, radius 11, or slimmer towers |

- **Shops cannot overhang.** Lots stand wall to wall, so all depth has to come from inside the 7×7. The street connector stays at (3,0,0).
- **Villagers need a free block next to the bed and the work block.** Trade goods must not wall them in.
- **The witch spawns one block above the pad.** With a raised hut the witch would start underneath it.
- **Block direction.** A stair's `facing` is its high side. Hip roofs need the outer corner shape, which `hipRoofStair` gives.
- **Chests** need a free block above them and their front toward the room.
- **Regenerating.** Change the `*Templates.java`, delete the target `.nbt`, then run the game tests for 1.21.1 and 26.1.2. Only newly grown islands change.
- `skyseed:hamlet_weathering` swaps some cobblestone for mossy and some oak logs for stripped ones. The mocks do not show that.

## What pictures could not tell

- Real light: how dark rooms are, and how anything looks at night.
- How a random layout falls. Villages, dungeons and the End City were only put together by hand.
- How a building sits on a real, uneven island. The pictures use flat ground.
- Chests, beds, heads, signs and banners are drawn as crude boxes, and some AE2 and Immersive Engineering blocks have no texture here.
- Whether villagers, animals and monsters can move around in the new shapes.
- Buildings from other mods that grow on Skyseed islands (Biomes We've Gone, Iron's Spells) were not reviewed.

## File map

- New: `BUILDINGLOOKPLAN.md` (this file). No other file in the repository was touched.
- Mock pictures, the edited `.nbt` copies and the render scripts are kept outside the repository, in the side-session notes
  folder under `building-look/`.
