# JIGSAWVARIETYPLAN — more variety in what is put together from pieces

> **Status: in batches. Batch 1, the Trial Chamber, is built.** The wish is item 4 under "Later" in [TODO.md](TODO.md): more kinds
> of pieces, in different sizes and with different looks. Buildings of one single piece are not part of this, they belong to
> [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md).

_To understand this, start by reading
[TrialChamberTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberTemplates.java) (what a chamber
is made of), then [TrialChamberHalls.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/TrialChamberHalls.java) and
[RockCasing.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/RockCasing.java)._

## Progress

| Batch | Building | State |
|---|---|---|
| 1 | Trial Chamber, on its own seed and on Huge Badlands | built |
| 2 | Nether Fortress: one ending, one blaze room | to do |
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
- A record's codec holds 16 fields and `JigsawConfig` has 17. `sink` and `encase` share one slot; in the JSON they are ordinary
  fields.
- `versions/1.21.1` keeps copies of structure files and lists that were deleted, and a test then passes on leftovers. Delete them
  there too.
- The villager of the island check looks 96 steps ahead at most, so the far side of the chamber counts as out of reach. The test
  `you_can_walk_through_a_trial_chamber` does walk everywhere.
- The Huge Badlands have caves of their own, some with a hole in the roof right beside the chamber. The walking test only looks two
  blocks past the chamber, so a cave that goes on further must not count as a trap. Layouts differ per run: a test like this can
  pass here and fail on GitHub.
- Water far from the test's own room doesn't flow. A test has to keep those chunks awake.
