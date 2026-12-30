# JIGSAWVARIETYPLAN — more variety in what is put together from pieces

> **Status: in batches. The Trial Chamber (batch 1), the Nether Fortress (batch 2), the End City (batch 3) and the Bastion
> (batch 4) are built. The pictures for batches 5 to 7 are made and wait for a yes from Arie.** The wish is item 5 under "Later" in [TODO.md](TODO.md): more kinds
> of pieces, in different sizes and with different looks. Buildings of one single piece are not part of this, they belong to
> [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).

_To understand this, start by reading
[TrialChamberTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberTemplates.java) (what a chamber
is made of), then [TrialChamberHalls.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberHalls.java) and
[RockCasing.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/RockCasing.java). For the Nether Fortress:
[NetherFortressTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/NetherFortressTemplates.java) and `Layout` in
[Jigsaw.java](src/main/java/dev/gemberkoekje/skyseed/compat/Jigsaw.java). For the End City:
[EndCityTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/EndCityTemplates.java) and
[EndCityStyle.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/EndCityStyle.java). For the Bastion:
[BastionTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/BastionTemplates.java) and
[BastionStyle.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/BastionStyle.java). What the tests ask of every such
building is in [JigsawBuilding.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/JigsawBuilding.java)._

## Progress

| Batch | Building | State |
|---|---|---|
| 1 | Trial Chamber, on its own seed and on Huge Badlands | built, [pull request 115](https://github.com/Gemberkoekje/Skyseed/pull/115) |
| 2 | Nether Fortress, and the blaze room on the Large Nether islands | built, [pull request 119](https://github.com/Gemberkoekje/Skyseed/pull/119) |
| 3 | End City | built, [pull request 125](https://github.com/Gemberkoekje/Skyseed/pull/125) |
| 4 | Bastion, and the small ruin on the Large Nether islands | built, [pull request 133](https://github.com/Gemberkoekje/Skyseed/pull/133) |
| 5 | Woodland Mansion | pictures made, waits for a yes |
| 6 | Mineshaft | pictures made, waits for a yes |
| 7 | Hamlet | pictures made, waits for a yes |

Less urgent: the dungeon complex, and the villages and trading posts, which have only 3 kinds of street.

**For every batch:** first a mock picture at the same scale as what is there now, then a yes from Arie, then building. Learn from
the game's own buildings, but never copy their files or designs.

## Batch 1: the Trial Chamber

Arie: "Currently most chambers are tiny 3x3 chambers that feel more like split up hallways than anything else." So: fewer and
much bigger rooms, one great hall that they all look into, and no more long corridors.

### The layout

Always three by three, and never more than 21 blocks from the middle. That is why it fits on an island.

| Piece | How many | Size | Kinds |
|---|---|---|---|
| Great hall, in the middle | 1 | 17 x 17, 16 high | bridge hall, nave, rotunda |
| Rooms, east, south and west | 3 | 17 x 10 | crypt, shooting range, spider nest, wind room, twin hall, altar, treasury, fallen room |
| Way in, always north | 1 | 17 x 10 | stair house, cave-in |
| Corners between them | 4 | 7 x 7 | lamp, rubble, cell |
| Small room at the floor of the hall | 1 | 11 x 7 | jail, cistern, guardroom |

- The floor of the hall is `y` 0, its gallery `y` 7 and the ground outside `y` 17, so `sink` is 17.
- A room has a doorway to the gallery and one at each end. You can walk all the way round.
- Every side of every hall has its own list of rooms (`bridge_east`, `nave_south` and so on), and no room is in two lists of the
  same hall. So no chamber has a room twice, and there are 54 different sets of rooms. With one list for all sides, more than one
  in three chambers had a room twice.
- Huge Badlands draws from `start_small`: one of the three rooms is always the fallen one, and there is no room at the floor.

### Decisions

- **Loot and progression stay as they were.** On average 5.4 spawners, 4.7 vaults and 1.5 ominous ones (it was 5.2, 4.6 and 1.4),
  and on Huge Badlands 3.7, 2.8 and 1.4 (it was 3.4, 2.6 and 1.25). The test `trial_chambers_are_whole_and_varied` guards this.
- **`encase` in a theme's `jigsaw`:** at least so many blocks of rock round every piece. Where the island is too thin or too low,
  `RockCasing` grows it there, in the island's own rock. Without it, rooms stuck out of the slope on Huge Badlands. The ground above
  gets the island's own loose stones and plants, which a building's plot normally doesn't. It is off unless a theme asks for it,
  so all other islands stay the same.
- **The chamber's own island is a bit rounder:** radius 26 to 30 with less uneven edges (it was 24 to 30).
- **Room spawners can't see the gallery.** A room only wakes up when you go in.

### Pitfalls

- Two rooms ask for the same corner and the first one gets it. The other one's connector stays unused, but the doorways meet. That
  is right, and it is why the corner's two connectors have different names: it only fits one way round.
- The mesa has veins of lava, and caves with dripstone. `RockCasing` turns everything right behind a wall that is no whole block
  into rock: dripstone that stayed there came down later and left a hole.
- Trial spawners look through grates and bars. Only whole blocks hide them.
- Tests that grow islands far away must not share a place (`WorldRules.farAway`): the finds take a new place for every find, so
  a building has a row of its own. Two tests in one place wreck each other, and only once both are on `main`.
- A record's codec holds 16 fields and `JigsawConfig` has more. How a building stands on its island (`sink`, `encase`, `trestles`,
  `pillars`) shares one slot; in the JSON they are ordinary fields.
- `versions/1.21.1` keeps copies of structure files and lists that were deleted, and a test then passes on leftovers. Delete them
  there too.
- The villager of the island check looks 96 steps ahead at most, so the far side of the chamber counts as out of reach. The test
  `you_can_walk_through_a_trial_chamber` does walk everywhere.
- The Huge Badlands have caves and shafts of their own, some of them right beside the chamber. You can fall in from the surface and get
  stuck, and that is no fault of the chamber. So the walking test counts a trap only inside the chamber, and says it when a hole in a
  wall leads out of the chamber underground. Layouts differ per run: a test like this can pass here and fail on GitHub.
- Water far from the test's own room doesn't flow. A test has to keep those chunks awake.
- Never grow the same island twice in a test. A building clears away what grew in its place, and ladders count as growth: the second
  time it takes its own ladders out, and you get stuck in the wind room. The test world also stays between two runs on your own
  computer, so growing at the place of an earlier run does the same. On GitHub the world is new every time.

## Batch 2: the Nether Fortress

It had one main building, four short bridges and one end, and on the Large Nether islands one blaze room. One fortress in five was
only the main building with a stub, and 45 in 100 had a bridge that ended in the open.

### The layout

| Piece | How many | Kinds |
|---|---|---|
| Main building, on the island | 1 | castle (`keep`, the old one), great tower, long hall, high bridge |
| Bridges, out over the void | 1 or more per gate | plain, worn, with a chest, crossing, stair, half broken, gate tower, covered way, bend, round square |
| Ends | one per bridge | canopy (`end`, the old one), snapped, watchtower, lava well, glasshouse, chapel |
| Blaze room, on Large Nether islands | 1 | the old one, throne, half a tower, kiln |

- A bridge is 5 wide and docks at height 8 of its piece. The room below is for its pillars.
- The first piece of every bridge comes from the pool `first`, which has no ends. After it come `spans`, where some are ends. At
  depth 3 the fallback `ends` closes it.
- **`layout` in a theme's `jigsaw`:** what the whole has to be like. The game itself drops a piece that doesn't fit and uses a piece
  as often as it likes. With this the building is put together again, up to 64 times, until every connector leads somewhere, nothing
  is further than `within` from the middle, and no piece with `once` in its name is there twice. It takes 4 tries on average and
  41 at most in 1600 fortresses. Without `layout` nothing changes, so all other buildings stay the same.
- **`pillars` in a theme's `jigsaw`:** no dirt under the pieces. A pillar that ends in a wall block goes on down to the ground if
  there is any within 12 blocks. Over the void it stays broken off.
- What is in it: one blaze spawner as before, 2.3 chests on average (it was 1.7) and 7 nether wart (it was 5.4).
- It reaches 25 blocks from the middle on average and 32 at most (it was 17), so the seed needs more free space.

### Pitfalls

- The room for an island is checked before anything is built. Whatever chooses a layout has to sit in `Jigsaw.assemble`, which both
  the check and the building go through, or an island grows into its neighbour. A test compares the two.
- The old limit (`cap_prefix`) put an end in the place of a surplus bridge, at the same spot and turned the same way. A bridge
  that was connected from its other side then got an end that looks back. That is where the ends the wrong way round came from.
- A piece that touches another one is dropped without a word. So a dock has to lie on the edge of the piece's box, and nothing may
  stick out past it. The watchtower's wide crown stands back behind a doorstep for that reason.
- A check that only measures the distance to a chest counts one behind a floor or a wall as reached. That is how the closed stairwell of
  the watchtower got through the mock. `Walk` in the tests walks there.
- Lava runs 7 blocks far in the Nether and straight down over the void. The lava well sits at the end of a bridge, at least 17 blocks
  from the middle, and lets it out on the far side.
- A piece with four docks rarely fits, so at the same weight as a plain bridge you hardly ever see it: 3 fortresses in 100. The
  crossing (3) and the round square (4) weigh more for that reason, and now come in about 8 in 100 each.
- Trying again until the layout is right favours whatever is right easily. The old castle has one gate and the other main buildings
  have more, so at the same weight it was the main building of 52 in 100. The others weigh 3 now, and each comes in a quarter.
- Seeds in a row all give the same first choice. A count of how often something comes needs different places on the map, as in the
  game.
- A building stands on a level patch round its anchor (`pad`). What you walk in over has to start inside that patch. The steps of
  the throne and the stairs of the high bridge began right past the edge, and where the ground dropped there you couldn't get up.
  The throne's anchor is not in the middle for that reason, and the patch of the fortress has a radius of 8 (it was 7). One island per room didn't always show it, so the test walks through each on four islands.
- On about one island in thirty you can fall off a bridge onto a single block of the island's own rim, with the void beside it, and
  not get back up. On one in a thousand you land on a patch of ground that two pieces close in. Neither is a trap in the building,
  and you can dig your way out, so the walking test leaves the ground of the island out (`Walk.trapped`). It failed on GitHub before
  that, on an island nobody had seen yet.
- A ledge on the outside of a main building can become a trap, because another piece may stand right against it. The roof over the
  door of the great tower was as wide as the gap between the buttresses: once in 6,000 fortresses you fell in there and couldn't get
  out. Now only its middle sticks out. A ledge has to leave a way down beside it.
- A trap this rare only shows when you walk through thousands of layouts. That takes a minute without the game, and hours with it.

## Batch 3: the End City

It had one main building, two kinds of floor, one roof and one ship that always lay on the same side. Half of the cities had no side
tower, and nobody could get into a floor above the ground.

### The layout

| Piece | How many | Kinds |
|---|---|---|
| Main building (`heart_`), on the island | 1 | keep (the old one), hall, gate, drum |
| Floors (`tier_`), on top of it | 1 to 3, all different | library, hothouse, loggia, sail loft, kitchen |
| Roof (`crown_`) | 1 | stepped roof (the old one, with a room in it now), observatory, garden, claws with a crystal, needle |
| Bridges (`bridge_`) and balconies (`balcony`) | one on every side of a floor that has a door | plain, steps, covered way, broken, hanging, round square; balcony, bay, ledge |
| Ends (`end_`) | one per bridge, all different | house, lighthouse, garden, balloon, star globe |
| Harbour (`harbour_`) | 1 | ladder tower (the old one), quay with a crane, great stair |
| Ship (`ship_`) | 1 | sloop (the old one), galleon, winged ship, shipyard |

- **All floors have the same plan:** walls from 1 to 9 on a lip from 0 to 10, and a stair along the north wall. `EndCityStyle.Draft`
  makes the stair up from a floor (`flight`) and the hole it comes out of in the piece above (`opening`), so any floor goes on any
  other, and any roof on any floor.
- **The harbour and the ship go down first.** Their connectors have `selection_priority` and `placement_priority` 1, so the rest of the
  city makes room for the ship and every city has one.
- **A balcony is what comes where a bridge doesn't fit.** The pool `sides` has the pool `balconies` as its fallback, and in that one
  is a ledge of one block deep that fits nearly everywhere. So no door leads into nothing.
- `once` in a `layout` can be a list now (`end_city/tier_` and `end_city/end_`), and a connector that looks up needs its piece as well.
- It takes 4 tries on average and 30 at most in 3000 cities.
- Of 100 cities 46 have one floor, 13 have two and 40 have three; 88 have a bridge.
- What is in it: 2.6 chests on average (it was 2.2). One in the main building, the one with the elytra on the ship, and one in a house
  or a lighthouse. A floor has none.
- It reaches 28 blocks from the middle on average and 34 at most. The island has a radius of 10 to 12 (it was 8 to 10), because the hall
  is longer than the old base.
- `pillars` in the theme keeps the dirt away below the bridges, as with the fortress. It also leaves the search for path markers out:
  the marker is purple wool, and the sails are made of that.

### Decisions

- **One place for what all drafts of a piece do:** `PieceDraft`. The fortress uses it as well now; its pieces came out the same to the
  last block.
- **One place for what the tests ask of every such building:** `JigsawBuilding`. It counts layouts, compares the room it asks for
  with the room it takes, and grows islands until every piece has been walked through. The next batches can use it as it is.

### Pitfalls

- At equal weights two of three cities had only one floor: a floor has two or three sides, and every one of them can be the reason
  that a layout is thrown away. So a floor weighs 6 now against 1 for a roof.
- Nothing of a main building may stick out past 11 x 11 at the height of the first floor, or there is no room for that floor and with
  it for the whole tower.
- A step from a balcony onto the roof of the house is possible in 2 of 5,000 cities, where the two stand side by side. It is no trap: an
  ordinary jump over one block brings you back. The walking script doesn't jump over a gap, so it reports it.
- Chorus has rules of its own. A stem with another stem beside it can't have something both above and below it, so it only branches
  at its top, and a flower on the side of a stem needs air all round. Anything else stays until the first block next to it changes, and
  then the whole plant pops off. The first drafts had this wrong in four pieces, and in a picture you can't see it. The test
  `rebuiltBuildingsHoldTogether` does.
- A room nobody can get into still needs a light of its own, or monsters appear in it. There was one behind the stair of the gate, one in
  the tip of the needle and one in the loft of the lighthouse.
- The game has a folder `end_city` as well. A test that looks for pieces by name has to look for `skyseed:end_city/`.
- A row of steps along a wall also runs past a new door in it. In the old main building it lay across the way to the harbour, and in the
  round one a step of the chest stood at the foot of the stair. With a jump you got past both, so the walk without the game, which is
  less strict, said nothing. The test in the game walks without a jump and did.
- One test can run by itself on 26.1.2: `--tests skyseed:<name>` as a program argument of `runGameTestServer`. That takes half a minute
  instead of four minutes, so it can walk through many more grown cities than usual.

## Batch 4: the Bastion

It was one of three small ruins of at most 11 by 11 blocks, sometimes with the same little yard beside it.

### The layout

| Piece | How many | Kinds |
|---|---|---|
| Main building (`core_`), on the island | 1 | treasury, foundry, great gate, terraces; and the old ones: vault, arch, house |
| Yards (`yard_`), at a gate on the ground | 0 or more, all different | stable, garden, drill yard, lava well, fallen yard, courtyard (the old one) |
| Walks (`walk_`), at a door on an upper floor | 0 or more, all different | plain, broken, covered, with a gate, corner |
| Halls (`wing_`), at the end | 0 or more, all different | barracks, armoury, shrine, stores |
| Towers (`tower_`), at the end | 0 or more, all different | watchtower, cage, round, broken |
| Ledge (`ledge`) | where nothing else fits | 7 in 100 bastions have one |
| Small ruins (`remnant_`), on Large Nether islands | 1 | rampart (the old one), sunken head, foot of a tower, smithy |

- **The pools:** a gate of a large main building draws from `first`, a doorway of a small one from `yards`, a door on an upper floor
  from `walks`. Behind a yard or a walk comes `next`. All of them fall back on `ends`, which has only what leads no further.
- It takes 2 tries on average and 16 at most in 3000 bastions, and never fails. Half of them have 3 to 5 pieces, half more.
- What is in it: 1.9 chests on average (it was 1.25) and 1.7 blocks of gold (it was 1). A main building has one common chest, and so do
  the armoury and the round tower. The lodestone, the `bastion_treasure` chest and the magma cubes are only in the treasury and the
  vault, together one bastion in four, as it was.
- It reaches 25 blocks from the middle on average and 32 at most. The island has a radius of 10 to 12 (it was 8 to 10).
- `pillars` in the theme keeps the dirt away below what hangs over the void.

### Decisions

- **The old pieces stay, as the small end of the range.** They only got new connectors and names, and three small repairs: a taller
  buttress and a turned stair in the house, and a landing at the foot of the arch. See below.
- **The small ruin keeps its own yard.** `remnant_yard` is the old courtyard that leads on to more of itself, as it did. Of the
  Bastion's own pieces none comes on a Large island, because those hang over the void and a Large island is all ground.
- **What the masonry is made of moved to `BastionStyle`.** The market of the piglins uses it too; it came out the same to the last block.

### Pitfalls

- A ledge or a buttress on the outside is a trap if the void is below it and its own wall is more than a jump higher. You get onto it from
  a roof next door. It was so on the corner stones of the shrine and on one buttress of the old house, in 1 of 2000 bastions each.
- You walk onto a stair only from its low side. From the side it is a whole block high, because a player is wider than half a stair. Five
  main buildings and the watchtower had a first step with a wall at its low side: up there you had to jump. Turn that step to where you
  come from. The pictures don't show it, the walking test does.
- Never start a ramp or a stair right in a doorway. On the first step you stand half a block higher and hit your head on the lintel. And a
  yard at the foot of the ramp shut it off from the ground. The arch has a landing there now, which you can also reach from the sides.
- The flat ground (`pad`) has to reach past every way in, or the doorstep hangs above the slope. For the small ruins it is 7 now (it was
  5). The terraces stand one block further back than they did in the mock, because the gate in their yard wall was 8.1 blocks from the
  middle and the ground is flat for 8.
- The mobs of an island get a random spot outside the flat ground, and one that is built over drops out. So a larger building has fewer
  of them: 15 bastions had none to five, two on average, with the same chances as before. Behind the building a strip one block wide can
  stay open, where a hoglin got stuck in the wall; `GenerationJob` now skips a spot that is too narrow for the mob.
- A hole in a floor over the void is a dark cellar where there is ground below. The one in the cage tower has a lamp hanging in it.
- Lava stays where it is only with something solid on all four sides and below. The walking test looks at every block of it. The
  well is the one that runs: into its basin, and out of its mouth into the void.
- Lava sets fire to the air beside a chest or a barrel within two blocks above it. The chest doesn't burn, but keep barrels and
  banners away from the edge of a pit.
