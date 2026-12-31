# JIGSAWVARIETYPLAN — more variety in what is put together from pieces

More kinds of pieces, in different sizes and with different looks, for every building that the game puts together from pieces (jigsaw). It
is one of the wishes under "Later" in [TODO.md](TODO.md). Buildings of one single piece belong to [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md),
which also has the lessons that go for every building.

**The Trial Chamber, the Nether Fortress, the End City and the Bastion are built. The pictures for batches 5 to 7 are made and wait for a yes
from Arie. So does the [guard room](#waits-for-a-yes-the-guard-room), a new end for the Nether Fortress.**

_To understand this, start by reading [Jigsaw.java](src/main/java/dev/gemberkoekje/skyseed/compat/Jigsaw.java) (how pieces are put together,
and `Layout`), then one building with its style, such as
[BastionTemplates.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/BastionTemplates.java) and
[BastionStyle.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/BastionStyle.java), and
[JigsawBuilding.java](src/main/java/dev/gemberkoekje/skyseed/gametest_common/JigsawBuilding.java), which has what the tests ask of every such
building._

- [Progress](#progress)
- [How to build a batch](#how-to-build-a-batch)
- [What is built](#what-is-built): the four layouts
- [Waits for a yes: the guard room](#waits-for-a-yes-the-guard-room)
- [Pitfalls](#pitfalls)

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
| extra | A guard room for the Nether Fortress | design and picture made, waits for a yes |

Less urgent: the dungeon complex, and the villages and trading posts, which have only 3 kinds of street.

## How to build a batch

1. **A picture first,** at the same scale as what is there now, and a yes from Arie. Learn from the game's own buildings, but never copy their
   files or designs.
2. **Few and large** beats many and small. Of the old Trial Chamber Arie said: "Currently most chambers are tiny 3x3 chambers that feel more
   like split up hallways than anything else."
3. **The old pieces may stay,** as the small end of the range, if they still fit.
4. **Loot and progression stay about as they were.** Count spawners, chests and gold per building before and after, and let a test guard it.
5. **Use what is there.** `PieceDraft` has what all drafts of a piece do, and `JigsawBuilding` what the tests ask: it counts layouts, compares
   the room it asks for with the room it takes, and grows islands until every piece has been walked through.

**What a theme's `jigsaw` can ask for** (all of it is in [docs/theme-files.md](docs/theme-files.md#building)):

- **`layout`:** the game itself drops a piece that doesn't fit, and uses a piece as often as it likes. With this the building is put together
  again, up to 64 times, until every connector leads somewhere, nothing is further than `within` from the middle, and no piece with `once` in
  its name is there twice.
- **`pillars`:** no dirt under the pieces. A pillar that ends in a wall block goes on down to the ground if there is any within 12 blocks. Over
  the void it stays broken off. It also leaves out the search for path markers, which are purple wool: the End City's sails are made of that.
- **`encase`:** at least so many blocks of rock round every piece. Where the island is too thin or too low, `RockCasing` grows it in the
  island's own rock.

## What is built

### The Trial Chamber

Always three by three, and never more than 21 blocks from the middle. One great hall that all rooms look into, and no long corridors.
It is on its own seed, and a smaller one is on Huge Badlands. Classes: `TrialChamberTemplates`, `TrialChamberHalls`.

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
  same hall. So no chamber has a room twice, and there are 54 different sets of rooms.
- Huge Badlands draws from `start_small`: one of the three rooms is always the fallen one, and there is no room at the floor.
- The spawners of a room can't see the gallery, so a room only wakes up when you go in.
- What is in it, on average: 5.4 spawners, 4.7 vaults and 1.5 ominous ones. On Huge Badlands 3.7, 2.8 and 1.4.
  `trial_chambers_are_whole_and_varied` guards it.

### The Nether Fortress

On its own seed, with a blaze room on the Large Nether islands. Class: `NetherFortressTemplates`.

| Piece | How many | Kinds |
|---|---|---|
| Main building, on the island | 1 | castle (`keep`, the old one), great tower, long hall, high bridge |
| Bridges, out over the void | 1 or more per gate | plain, worn, with a chest, crossing, stair, half broken, gate tower, covered way, bend, round square |
| Ends | one per bridge | canopy (`end`, the old one), snapped, watchtower, lava well, glasshouse, chapel |
| Blaze room, on Large Nether islands | 1 | the old one, throne, half a tower, kiln |

- A bridge is 5 wide and docks at height 8 of its piece. The room below is for its pillars.
- The first piece of every bridge comes from the pool `first`, which has no ends. After it come `spans`, where some are ends. At
  depth 3 the fallback `ends` closes it.
- What is in it, on average: one blaze spawner, 2.3 chests and 7 nether wart.
- It reaches 25 blocks from the middle on average and 32 at most. It takes 4 tries on average and 41 at most in 1600 fortresses.

### The End City

On its own seed. Classes: `EndCityTemplates`, `EndCityStyle`.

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
- Of 100 cities 46 have one floor, 13 have two and 40 have three; 88 have a bridge.
- What is in it: 2.6 chests on average. One in the main building, the one with the elytra on the ship, and one in a house or a lighthouse. A
  floor has none.
- It reaches 28 blocks from the middle on average and 34 at most. It takes 4 tries on average and 30 at most in 3000 cities.

### The Bastion

On its own seed, with a small ruin on the Large Nether islands. Classes: `BastionTemplates`, `BastionStyle`.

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
- Half of the bastions have 3 to 5 pieces, half more.
- What is in it, on average: 1.9 chests and 1.7 blocks of gold. A main building has one common chest, and so do the armoury and the round
  tower. The lodestone, the `bastion_treasure` chest and the magma cubes are only in the treasury and the vault, together one bastion in four.
- The small ruin keeps its own yard, `remnant_yard`, which leads on to more of itself. None of the Bastion's own pieces comes on a Large
  island: those hang over the void, and a Large island is all ground.
- It reaches 25 blocks from the middle on average and 32 at most. It takes 2 tries on average and 16 at most in 3000 bastions.

## Waits for a yes: the guard room

![The guard room on an island, cut open, inside, and beside the other ends](images/jigsaw/guard_room.jpg)

A seventh end for the bridges of the Nether Fortress, `end_guardroom`: a great skull with a helmet, and behind its teeth a spawner with
Wither Skeletons. Today a fortress has 0.7 of them on average and no new ones appear.

**How it is made** (`x` 0 is the dock, `z` 4 the middle, the deck is at height 8)

- It is 12 long, 9 wide and 21 high. The watchtower is 9 by 9 and 20 high.
- The face is at `x` 2, with eyes of 2 by 2 and iron bars as teeth. A lamp in each eye shines out over the bridge and not into the room.
- The gate is 3 wide and 2 high. A Wither Skeleton is 2.4 high, so it can't get out. You can.
- The room is 7 by 7 inside, `x` 3 to 9. The spawner stands in its middle on a throne. Nearly every try of a spawner lands within 3 blocks
  of it, and one outside the walls would drop a skeleton into the void.
- One chest, like in the other ends. It is in a niche behind the spawner, so you have to go in for it.
- In the pools it has weight 2 in `ends` and 1 in `spans`, like the chapel.

**What a draft of it did,** in a copy of the code and not in Skyseed itself

| | Now | With the guard room |
|---|---|---|
| Fortresses that have it | - | 394 of 1500, so 1 in 4 |
| Chests on average | 2.3 | 2.3 |
| Nether wart on average | 7 | 6.5 |
| Spawners | 1 (Blaze) | 1 or 2 |
| Three skulls for the Wither | 170 islands, 80 with Looting III | 4 islands to find one, then 120 kills, or 55 with Looting III |

- It passes the fortress tests on 26.1.2: it holds together, it fits, and you can walk to the spawner and the chest and out again.
- The spawner gives 6 Wither Skeletons a minute if you kill each one soon: 361 in an hour of the game, on 1.21.1. So 120 kills take 20
  minutes or more, and 55 take 9 or more.
- None appeared outside the walls and none came out through the gate.
- Light in the room was 3 to 6 on three islands. They come at 7 or less. A lamp on the piece before it shines in through the gate, so a test
  has to guard this.

**Questions for Arie**

1. **The face: bone or smooth basalt?** Advice: bone. You see it from far away, and so you know which fortress has the Wither Skeletons.
   Basalt has their own colour but is hard to see in the dark.
2. **The gate: 2 or 3 high?** Advice: 2. The price is that it is completely safe: from the gate you can always hit one and they never hit you.
   With 3 they come out onto the bridge and hit you there, beside the void. But one block in that gate makes it 2 high again, so it is
   only hard for players who don't know that.
3. **One in four?** Three skulls go from 170 islands to about half an hour of fighting. That is much easier, against rule 4 above, but on
   purpose. It can also be made rarer.

**What else changes when it is built**

- `NetherFortressRules`: 1 spawner now, and 2 with a guard room. New tests: Wither Skeletons appear and stay inside, and the light.
- The Almanac page of the Nether Fortress, the changelogs, and [MAP.md](MAP.md).
- The quest Star of the Nether (B121) says that the fortress gives far too few skulls. That is no longer true then.
- Only fortresses that grow after the update have it.

## Pitfalls

### Pieces that have to fit

- **A piece that touches another one is dropped without a word.** So a dock has to lie on the edge of the piece's box, and nothing may stick
  out past it on a side where something can join. The watchtower's wide crown stands back behind a doorstep for that reason.
- Nothing of the End City's main building may stick out past 11 x 11 at the height of the first floor, or there is no room for the tower.
- Two rooms of the Trial Chamber ask for the same corner and the first one gets it. The other one's connector stays unused, but the doorways
  meet. That is right, and it is why the corner's two connectors have different names: it only fits one way round.
- The old limit (`cap_prefix`) puts another piece in the place of a surplus one, at the same spot and turned the same way. A bridge that is
  connected from its other side then gets an end that looks back.
- **The room for an island is checked before anything is built.** Whatever chooses a layout has to sit in `Jigsaw.assemble`, which both the
  check and the building go through, or an island grows into its neighbour. A test compares the two.
- The connector of a building's side and that of a street's side aren't the same. The wrong one draws from the pool `minecraft:empty`, and then
  nothing stands there, without a word.

### How often something comes

- **Trying again until the layout is right favours whatever is right easily.** The old castle has one gate and the other main buildings have
  more, so at the same weight it was the main building of 52 in 100. The others weigh 3 now, and each comes in a quarter.
- For the same reason a floor of the End City weighs 6 against 1 for a roof: every side of it can be the reason that a layout is thrown away.
- A piece with four docks rarely fits, so at the same weight as a plain bridge you hardly ever see it. The crossing (3) and the round square
  (4) weigh more, and come in about 8 in 100 each.
- **Seeds in a row all give the same first choice.** A count of how often something comes needs different places on the map, as in the game.

### Traps and places you can't reach

- **A ledge on the outside is a trap** if the void is below it and its own wall is more than a jump higher, or if another piece may stand
  right against it. You get onto it from a roof next door. Leave a way down beside it, or let less of it stick out.
- A trap this rare, one in thousands, only shows when you walk through thousands of layouts. That takes a minute without the game, and hours
  with it. But the walk without the game is less strict: only the one in the game (`Walk`) walks without a jump.
- A row of steps along a wall also runs past a new door in it, and is then in the way.
- A check that only measures the distance to a chest counts one behind a floor or a wall as reached. `Walk` walks there.
- **What isn't a fault of the building:** a hole in the island's own rim, or a cave right beside a buried chamber. The walking test counts a trap
  only inside the building (`Walk.trapped`), and says it when a hole in a wall leads out of it underground.
- The villager of the island check looks 96 steps ahead at most, so the far side of a large building counts as out of reach there.

### Lava, plants, light and mobs

- Lava runs 7 blocks far in the Nether, and straight down over the void. The fortress's lava well sits at the end of a bridge, at least 17
  blocks from the middle, and lets it out on the far side.
- The mesa has veins of lava, and caves with dripstone. `RockCasing` turns everything right behind a wall that is no whole block into rock:
  dripstone that stayed there came down later and left a hole.
- **Chorus has rules of its own.** A stem with another stem beside it can't have something both above and below it, so it only branches at
  its top, and a flower on the side of a stem needs air all round. Anything else stays until the first block next to it changes, and then
  the whole plant pops off. You can't see it in a picture; `rebuiltBuildingsHoldTogether` finds it.
- Trial spawners look through grates and bars. Only whole blocks hide them.
- A hole in a floor over the void is a dark cellar where there is ground below. The one in the cage tower has a lamp hanging in it.
- The mobs of an island get a random spot outside the flat ground, and one that is built over drops out. So a larger building has fewer of
  them. `GenerationJob` skips a spot that is too narrow for the mob.

### Tests

- **Never grow the same island twice in a test.** A building clears away what grew in its place, and ladders count as growth: the second time it
  takes its own ladders out.
- **Tests that grow islands far away must not share a place** (`WorldRules.farAway`): the finds take a new place for every find, so a building
  has a row of its own. Two tests in one place wreck each other, and only once both are on `main`.
- Water far from the test's own room doesn't flow. A test has to keep those chunks awake.
- One test can run by itself on 26.1.2: `--tests skyseed:<name>` as a program argument of `runGameTestServer`. That takes half a minute instead
  of four minutes, so it can walk through many more grown buildings than usual.
- The game has a folder `end_city` as well. A test that looks for pieces by name has to look for `skyseed:end_city/`.
- `versions/1.21.1` keeps copies of lists that were deleted, and a test then passes on leftovers. Delete them there too.
- A record's codec holds 16 fields and `JigsawConfig` has more. How a building stands on its island (`sink`, `encase`, `trestles`, `pillars`)
  shares one slot; in the JSON they are ordinary fields.
