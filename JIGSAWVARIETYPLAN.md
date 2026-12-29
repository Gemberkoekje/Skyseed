# JIGSAWVARIETYPLAN — more variety in what is put together from pieces

> **Status: in batches. The Trial Chamber (batch 1) and the Nether Fortress (batch 2) are built.** The wish is item 4 under "Later" in [TODO.md](TODO.md): more kinds
> of pieces, in different sizes and with different looks. Buildings of one single piece are not part of this, they belong to
> [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).

_To understand this, start by reading
[TrialChamberTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberTemplates.java) (what a chamber
is made of), then [TrialChamberHalls.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberHalls.java) and
[RockCasing.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/RockCasing.java). For the Nether Fortress:
[NetherFortressTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/NetherFortressTemplates.java) and `Layout` in
[Jigsaw.java](src/main/java/dev/gemberkoekje/skyseed/compat/Jigsaw.java)._

## Progress

| Batch | Building | State |
|---|---|---|
| 1 | Trial Chamber, on its own seed and on Huge Badlands | built, [pull request 115](https://github.com/Gemberkoekje/Skyseed/pull/115) |
| 2 | Nether Fortress, and the blaze room on the Large Nether islands | built, [pull request 119](https://github.com/Gemberkoekje/Skyseed/pull/119) |
| 3 | End City: one to three of each kind | to do |
| 4 | Bastion | to do |
| 5 | Woodland Mansion | to do |
| 6 | Mineshaft | to do |
| 7 | Hamlet | to do |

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
