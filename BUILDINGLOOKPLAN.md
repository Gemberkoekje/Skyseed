# BUILDINGLOOKPLAN — what we learned from building, and ideas for later

In December 2026 every building was looked at and rebuilt, in eighteen batches, and Arie approved them in the game. This page keeps what is
still useful of that: ideas for later versions, and lessons for whoever makes or changes a building. The review of the old buildings, with a
note per building and per batch, is in
[git](https://github.com/Gemberkoekje/Skyseed/blob/fac5c97e58eb4b941110601a615f906d5564561a/BUILDINGLOOKPLAN.md).

_To understand this, start by reading "From code to a building" in [MAP.md](MAP.md#from-code-to-a-building), then
[StructureParts.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/StructureParts.java) (the parts that all buildings share) and
one building, such as [CommonRuinsTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CommonRuinsTemplates.java)._

For buildings that are put together from pieces, read [JIGSAWVARIETYPLAN.md](JIGSAWVARIETYPLAN.md) as well.

## Ideas for later versions

- More than one design per building, so that two islands of the same kind differ.
- Other materials per theme for buildings that grow on many of them. The trail ruins, for one, come on ten themes with one palette.
- Better ground under a building, more buildings on a huge island, and land that makes room for a building: see "Later" in
  [TODO.md](TODO.md).

## How a change goes

1. **A picture first,** at the same scale as what is there now, and a yes from Arie. `python island-check/render.py out.png <structure>.nbt`
   draws one in a second.
2. **Change the `…Templates` class and delete the building's `.nbt` files.** They are written again by a test run on 1.21.1.
3. **Run the 1.21.1 tests twice.** The first run writes the files and the second one can see them. A piece that isn't there yet loads as an
   empty building, so a test reports a size of 0. Then run 26.1.2, which reads the same files.
4. **Look at it on real islands** with `python island-check/check.py <theme>`: from outside, per floor and at night. A picture on flat
   ground doesn't show how dark a room is, what a slope does or where an animal gets out.
5. **Put a new piece on the list in the test `rebuiltBuildingsHoldTogether`.** It finds what a picture doesn't: a lantern under a slab, a vine
   on a window, grass on planks.

Only islands that grow after the change get the new building.

## What makes a building look good

- **Two kinds of wood.** With walls and roof of the same wood it reads as one lump. Another wood for the roof is the cheapest gain there is.
- **A real roof** instead of a flat lid.
- **Something that sticks out or goes in:** an overhang, a porch, a buttress, a door set back in the wall.
- **A foot.** A bottom row of cobblestone or moss, and some clutter, seat it in the grass.
- **A ruin has one side that really fell down,** with the rubble still lying there. A tidy box with holes in it is no ruin.
- **Weathering in spots:** `StructureParts.scatter`. `mix` makes stripes on a wall wider than a few blocks.
- **Height in steps of two blocks reads best** inside, and a passage needs to be five high to feel like one.

## The ground under it

- **`pad` is the radius of a round disc:** `x² + z² <= pad²`. A square building needs one that reaches its corners. Outside the disc nothing is
  certain, so nothing may stand there that can fall, such as gravel.
- **What you walk in over has to start inside the disc,** or the doorstep hangs above the slope. A disc that reaches the rim of the island can't
  slope down, so an entrance needs a free block of its own.
- **The lowest layer of a file takes the place of the ground.** Its top is level with the grass, so a stair there makes a dip and no step.
- **Below the ground:** what a building digs out needs real air in the file. What it leaves out keeps the island's own ground.
- **An overhang** may go past the old footprint. `StructureParts.shifted` moves the finished building, so the inside keeps its coordinates.
- **Trees grow before buildings.** `BuildingSites` moves the ones that are in the way.

## Monsters and light

- **A closed room is dark, also when nobody can get in,** and monsters appear in it. `closedRoomsAreLit` finds them.
- **A spawner needs the dark.** A zombie wants block light 0, up to four blocks from its spawner, and a pillager 8 or less. Soul fire gives 10,
  one candle 3.
- **Mobs start within one block of the building's anchor,** one block above the ground. So keep that 3 by 3 free, and give a raised floor its
  `height` in the theme.
- A spider and a horse are wider than a block and take damage beside a wall. `GenerationJob.freeStandSpot` looks for a better place, but there
  has to be one.
- **A lightning rod calls lightning,** also onto a wooden roof.

## Villagers and animals

- **A bed gets a villager, if it is red.** For a bed without one take another colour.
- **A work block gives a job.** So a shop has exactly one, and its goods are never that of another trade: no barrel, composter, cauldron,
  grindstone or smithing table as decoration. For water take two logs and an open trapdoor.
- **Keep a block free** beside the bed and the work block.
- **An animal hops onto anything one block high,** and from there over the fence beside it. Make what stands by a fence two high, or put it
  outside. `animalsStayInTheirPens` checks it.
- **A wall is a one-way door** for a mob that stands on something: it gets over it and not back.
- A horse doesn't fit through a gap of one block. Turtles and axolotls step up a whole block. Axolotls hunt the fish they live with.

## Walking through it

- You go up a stair only from its low side. From the side it is a whole block high.
- Never start a stair or ramp right in a doorway: on the first step you stand half a block higher and hit your head. A door at the foot of a
  stair has to be three high.
- A ledge on the outside can become a trap. Leave a way down.
- `rebuiltBuildingsCanBeWalkedInto` takes the doors out before it walks, because it sees a shut door as a wall.

## Water, lava, snow and plants

- **A stream has one spring.** Draw the rest at the levels the game would give it, one lower with every block, so that nothing moves when
  it first runs. A race full of springs stands still, and turns no wheel.
- **A waterfall** is one spring with a block on all four sides and falling water below it. With air beside it the spring runs out sideways.
- **Lava** stays with something solid on four sides and below. It sets fire to the air beside a chest or a barrel within two blocks above it.
- **Snow layers** don't stay on ice or packed ice, but do on blue ice and snow. They melt within three blocks of a lantern.
- **Farmland** without water within four blocks turns to dirt where nothing grows on it.
- **A mushroom** pops off in daylight, but not in a pot. Fern and grass on bare stone need moss of their own.

## Blocks that surprise you

- A stair's `facing` is its high side. `hipRoofStair` gives the corners of a roof, and `steps` those of a round platform.
- A skull at rotation 0 looks north, a sign at rotation 0 looks south. `StructureParts.skull(head, to)` takes the direction it looks in. In the
  pictures a skull is a plain cube, so you can't see a wrong one.
- A chest needs a free block above it, and its front toward the room.
- A glass pane grows an arm toward anything solid beside it.
- Gravel and sand fall as soon as a neighbour changes, if there is nothing below them.
- `Traps` works along one line across the room. The coloured wool in the file marks where its parts come.
- An illager banner is a white banner with eight patterns: `StructureParts.illagerBanner`.
- A connector turns into an ordinary block afterwards. In a building of a mod, put it where that ordinary block fits.

## Blocks of other mods

- **A building that needs a mod says so** with `requires`, so mod blocks may carry it there. Anywhere else an ordinary block has to do it.
  The ordinary tests only see the ordinary part, so run them with `-PwithContentMods` too.
- **Machines may run, but nothing gets easier:** no block that a mod uses as a gate.
- A mod's block can have properties that its ordinary stand-in doesn't have: `farmersdelight:skillet[support=true]`.
- **Create:** a water wheel fills the eight cells round its hub by itself, and breaks if something is there. A press needs one free block above
  its bed, and its shaft lies along the way it faces. A track along X has to say so: `create:track[shape=xo,turn=false]`.
- **Immersive Engineering:** its wires aren't blocks, so chains stand in for them. A connector that faces down stands on the block below. An
  `alu_post` is one part of a post four high. A conveyor belt runs without power.
- **Farmer's Delight:** rice always holds a spring, whatever it stands in.

## Tests

- An island depends on its place in the world, so a test that grows one has to cope with whatever comes up: a cave, a ravine or a rare building.
- A test of something that flows, turns or walks lets it run for some seconds and then compares every cell.
- In what way the tests always get the same islands is in [docs/developing.md](docs/developing.md#testing).

## What stays as it is, and why

- **The ruined portal:** its frame and its place over the anchor are the same on both sides, because that is how the two sides line up.
  `Jigsaw.ANCHOR_LOCAL` has to follow if the anchor moves.
- **The Wither Arena:** everything new stands outside the shell of obsidian. Its gate has ordinary skulls, because two wither skulls per seed
  would be most of a Wither.
- **Villages:** everything on a lot stays within 7 by 7 with the door at x = 3, because homes, gardens and shops take each other's place without
  a check on size. Shops can't stick out, because they stand wall to wall.
- **The Village Center** puts an anvil in the middle of its square, on the step beside the lamp post.
- **The abandoned cottage** has no bed, or it would get a villager.
- **The mansion's** porch and eave are only at the front, the one side without wings.
