# EPICSTRUCTUREPLAN — Band 4: grand epic structures on huge islands (#74)

> **Status: all six are built, in three batches, each after an approved mock: A (the chapel) and B (Workshop, Essence Farm, Freight
> Depot) on 2026-12-29, C (Substation, Distillery) on 2026-12-30. Since that day the five with mods come on a second kind of huge
> island too. What is left is Arie's to decide: the open decisions at the end.
> Decisions D1–D2 are from 2026-07-05, D3 (capstones with working machines) from 2026-12-29.** This is **VARIETYSTRUCTUREPLAN Band 4** — a strict superset of the shipped Band 1–3 surprise engine
> (same code-authored `.nbt`, `modNames` inert-safety, D4 loot gating, regen/gametest hygiene). Child of
> [`Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md`](Modpack-growyourownworld/VARIETYSTRUCTUREPLAN.md) (#68) and a
> sibling of the retired STRUCTURELONGTAILPLAN (shipped; history in the changelogs + git), whose `theme_override`
> seed/biome vehicle this reuses. Tracked as **#74** in [`PLANOFPLANS.md`](PLANOFPLANS.md).

## Context

VARIETYSTRUCTUREPLAN Band 3 shipped six "epic" surprise buildings — the vanilla **Ruined Chapel** and five multi-mod
set-pieces (**Magitech Workshop**, **Automated Essence Farm**, **FE→ME Substation**, **Alchemist's Distillery**,
**Sky-Freight Depot**). The owner compared the Magitech Workshop screenshot to BWG's **Aspen Manor** and was blunt: the
Aspen Manor oozes epicness, the Workshop "looks like a boxy shed."

The screenshots don't lie, and neither do the numbers:

| | Footprint | Height | `pad` | Storeys |
|---|---|---|---|---|
| BWG Aspen Manor | 28×20 | 24 | 16 | multi |
| Skyseed citadel (`huge_rocky`) | ~30×30 | ~25 | 15 | multi |
| **The six "epics" when this was written** | **~7×7 / 7×5 / 9×5** | **~5** | **5–6** | **1** |
| The six since batch 18 of BUILDINGLOOKPLAN | 9×9 to 11×11 | 8 to 12 | 5–6 | 1 |

A **huge island is radius 24–30** (Ø 48–60) and comfortably hosts the pad-15 citadel or the pad-16 Aspen Manor. The six
epics are pad-5/6 single-storey boxes with a hole in the roof — they use a fraction of the real estate. They read as
sheds because they *are* shed-sized.

**Goal:** author a **grand version** of each of the six, sized to the huge island (pad 16, ~24×24, 2–3 storeys, 16–22
tall), and wire it on the **huge** tiers only. They must not be boxes: dramatic silhouette (towers, spires, gantries,
snapped pylons), real verticality (collapsed roofs that reveal an upper floor, caved floors that drop to an undercroft),
and a ruined/emptied/haunted mood. The three **Create** builds get a **genuinely-spinning water wheel** (fed by a
contained flowing-water race) so something actually moves.

**Folded-in second ask (owner, 2026-07-05):** *reuse* the builds across more seed/biome combinations — each structure
(and the wider Band 1/2/3 catalog) is a single `.nbt` that can be listed on many themes and biomes, so a handful of
builds should cover a lot of ground. Today the five mod epics are each wired to **one** terrain family only
(Magitech/Substation/Freight → Rocky; Distillery → Badlands; Essence Farm → Meadow), while the vanilla Ruined Chapel is
already spread across ~12 theme/tier combos. See **§ Cross-wiring**.

### Decisions locked (2026-07-05)
- **D1 — Scale = "big on huge + keep small."** Author a *new* grand build per structure, wired **huge-tier only**. The
  small builds stay on the base/large tiers. Net: 6 new `.nbt`. _Changed on 2026-12-29: the small ones no longer have to stay as
  they were. The user asked to improve them, and batch 18 of [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) rebuilt all six (same
  place, size of pad, loot and mobs). Start a grand build from the new small one. The grand builds themselves are still to do._
- **D2 — Motion = a real spinning Create water wheel.** In Create, a `water_wheel` spins on its own from adjacent
  *flowing* water; a windmill needs player right-click assembly, so worldgen sails stay static (_not true: see batch B under
  "Progress"_). So every Create build
  (Magitech, Essence Farm, Freight Depot) gets a water wheel on a walled flowing-water race that actually rotates.
  Windmill sails, where used for silhouette, are decorative/static only.
- **D3 — The five mod buildings are the capstone of their mods** (Arie, 2026-12-29: "I want these on huge islands, and I want
  these to be capstones of these mods. They can also have working parts and machinery within reason."). So:
  - Huge islands only, as D1 already said.
  - Each one shows its two mods at their best: machines that really run and that work together, not a row of dead props. This
    replaces "husks", "dead contraption", "seized" and "drives nothing" in the designs below.
  - It loosens rule D4 (no ready-made machine that is a real step up). A working machine is allowed "within reason". What that
    means is decided per building: every mock lists which machines work, what a player gains from them and what it would have
    cost to make them, and Arie says yes or no before it is built.
  - The Ruined Chapel has no mods. It is a purely vanilla showpiece.
- **D5 — One fixed core, with parts that differ** (Arie suggested a jigsaw on 2026-12-29 and said yes to this form the same day,
  with the mock of batch A). The part that tells the story stays the same on every island. Round it, a few parts each come in
  three looks. For the chapel: the tower, the east arm, the side room of the crypt and the churchyard, so 81 different chapels.
  The other five get the same form.
  - The game drops a piece that overlaps another one beside it, but a piece that lies completely inside the box of its parent may
    overwrite the parent. So a part can share its walls with the core, as long as the parts don't overlap each other.
  - The builder makes the whole building for a look and cuts the part's box out of it. A look may not change a cell outside its
    box. `LookWriter` does the cutting and checks all of this when the files are written.
- **D6 — A large building comes beside its small one, not in its place** (Arie, 2026-12-29). The small ones stay on the huge
  islands too. A large one gets weight 3, three times its small one. Every different building on an island raises the chance of
  one by 1.5% (`IslandGenerator.buildingChance`), so the others hardly get rarer: a huge island that can have a large chapel gets
  one in 70 to 100 throws.
- **D7 — A large building isn't unique** (Arie, 2026-12-30). Farming its machines doesn't pay, see "Chosen on 30 December 2026" in
  [SURPRISEPLAN.md](SURPRISEPLAN.md). It never comes twice in a row, and its small version counts as the same one.

---

## Progress

To understand this, start by reading D3, D5 and D6 above, then `worldgen/structure/GrandChapelTemplates.java` (a building without
mods), `worldgen/structure/GrandWorkshopTemplates.java` and `MixedBuild.java` (one with machines), `worldgen/structure/LookWriter.java`
(how one building becomes a core with parts), `gametest_common/LargeBuildingRules.java` (what is tested) and
`island-check/README.md` (how to look at a grown island).

**Batch A, the Ruined Chapel: built.** Arie approved the mock on 2026-12-29. It comes on huge Meadow, Rocky, Lush and Mushroom
islands, beside the small chapel.

- *What it is.* 24 by 29 blocks and 23 high: a nave without a roof, a choir on a raised floor, a gallery, a bell tower and a crypt.
  The spire fell through the nave floor, so you can climb down over it into the crypt. A tree grew where the south wall came down.
- *What differs.* The tower (one side of the spire still stands, its bare arches with a lookout, or no top at all), the east arm
  (a stump, only the end wall, or masons who began to repair it), the side room of the crypt (bones with a skeleton spawner,
  a treasure room, or somebody's hiding place) and the churchyard (graves, an open grave, or a herb garden).
- *What is in it.* Three chests with the loot of the small chapel, a fourth in the treasure room, two zombies and two skeletons.

What we learned, also for the next batches:

- **Plot: `pad` 16 for a building of 24 by 29.** The corners reach 17.8 blocks from the anchor. With 14 and 15 a corner had no
  ground under it on 3 to 5 of 48 islands, and on Lush a bit of hill lay in the outer corners. With 16 it still went wrong on 3 of
  48, but only at the very farthest column of the tower, so the two buttresses on that corner now stand on corbels in the wall.
  After that, 160 of 160 islands were good (40 of each kind). Other places in batch B gave one of 160 with a single column of
  the tower over the edge. A building that stays within 17 blocks of its anchor needs no such trick.
- **Keep air over everything that stands outside**, not only in the rooms: outside the levelled ground the island may be higher.
- **Water runs into a cellar.** On one of the first eight islands the pond of the Lush island filled the whole crypt. Anything with
  a cellar needs `suppress_pond` in its entry; that keeps lava lakes away too. The test on a grown island counts wet places.
- **Caves are fine, holes are not.** A huge island is hollow in a ring, so a crypt nearly always has a cave under
  its floor or beside its walls. One only sees that from inside the cave. What the test refuses: a wall over the edge, a wall that ends above the ground where one can see it from
  outside, a crypt that comes out underneath, a hill inside the building, and water that can run in.
- **A test puts itself somewhere else in every run**, and an island's shape follows from its place. So the islands of
  `large_buildings_stand_on_their_island` have a fixed place (`ISLANDS_AT`), or the test would fail once in a while.
- **The villager of the island check gives up early** on an island this size: it called a crypt out of reach that wasn't. The test
  walks by itself, from outside into every room and back.
- **The menu of the debug seed needs a name of its own** for a large building (`skyseed.debug_menu.building.<pool, with dots>`),
  or it carries the same name as the small one.
- **Growing eight huge islands at once takes over two minutes**, most of it looking round. Ask for four at a time.

**Batch B, the three with Create: built.** Arie approved the mocks on 2026-12-29. Each stands beside its small version, on the same
islands, and has four parts in three looks, so 81 of each. Three chests with the loot of the small one.

| | Magitech Workshop | Essence Farm | Sky-Freight Depot |
|---|---|---|---|
| Comes on, with | Rocky, Create and Iron's Spells | Meadow, Create and Mystical Agriculture | Rocky, Create and Immersive Engineering |
| Story | a paper mill for scrolls, with a wizard's tower | a round field that harvests itself, with a windmill | a freight hall, a train and a crane tower |
| Runs by itself | two water wheels, a press (sugar cane to paper), a millstone, the top of the tower | water wheel, windmill with a millstone (wheat to flour) | water wheel, a chute and conveyors to a crate by the train |
| With a lever | | the harvester, from the engine room | the lift, from cellar, hall and loft |
| Differs | tower top, west wing, vault, yard | barn, cloth on the sails, mill cellar, what rides on the harvester | train, wagon load, west end, yard |
| To take apart | 32 andesite alloy, 15 iron | 112 andesite alloy, 27 iron, inferium farmland and crops | 32 andesite alloy, 28 iron, 16 copper, 27 track, two casings of brass |
| Mobs | an archevoker, two magehunters | four zombies | three zombies, a skeleton |

What we learned:

- **Leave out the stone nobody can see.** The wheel pit of the farm lies far from the middle, where a meadow island is thin, so its
  outer corner came out underneath. The stone under the walk and behind the corner held nothing, so it is gone. With the barn's
  corner cut off as well (17.7 blocks out, now 16.4) and a `pad` of 17 instead of 16, the farm went from 18 wrong out of 100
  islands to none. The depot reaches 16.4 blocks too and has 17 as well; the workshop, 15.6 blocks, is fine with 16. **Six islands per building, as in the test, don't find this: try 40 or 100 once
  for every new building** (`ISLANDS` in `LargeBuildingRules`).
- **One spring is enough for two large water wheels**: a channel of seven cells, a fall of four, and again seven cells. The hub is two
  cells after the fall and two above the lower water. Four turns a minute each. The water dries up by itself at the end of the
  channel, with or without the wheels, so nothing can run off the island.
- **Create's machines can start by themselves.** A bearing with `ScrollValue` 1 and a windmill bearing with `QueueAssembly` put
  themselves together. This corrects D2: sails don't need a player.
- **What should wait gets a clutch with a lever that is already pulled.** Without it the harvester had mowed the field before anybody
  could see it standing.
- **Glue is an entity** (`create:super_glue`), with its corners measured from the middle of the bottom. So only odd sizes fit. Glue only
  what has to go along: crops beside an arm would come too. It may reach over a part's box, since core and parts come in the same tick.
- **A block of another mod turns into air without that mod**, and has no shape while the files are written. So nothing of ours may lean
  on it, and it can't be the connector of a part. `LookWriter` refuses that.
- **Look at it without the mods too.** Quark lets a ladder hang in the air. With the modpack all was well, without it the ladders in the
  mill fell off: there was a window behind them.
- **Half a block of air is easy to miss**: candles on a low slab, a lantern under a high one, crystals on crystals, a path under hay. They
  stay until something beside them changes. `large_buildings_hold_together` asks the game about every block.
- **Steps between two floors go over the building, not over a machine.** Every room can be reached with all machines standing still,
  the terrace of the depot too: through the doorway in the loft. A test takes the lift away and walks to every place.
- **A lever for a machine must be in reach of whoever uses it.** The first levers of the lift hung on the wall of the hall, out of reach
  from the lift itself; Arie found that in the test run. Now each is beside the gate, between the lift and the floor. In the cellar and
  the hall it is on the corner post, with the gearshift right behind that post. In the loft it hangs from the beam that has the
  gearshift on top. **No torch or repeater between a lever and a gearshift**: those switch in the middle of a tick, and then a lift
  that is on its way falls apart into blocks for a moment. A pull by hand comes between two ticks, and the lift just turns round.
- **Which end the lift starts at depends on how the building is turned**: in two of the four directions it waits in the loft, in the
  other two it goes to the cellar by itself. It was so from the start, and every lever works the same in both.
- **A mob can fall through a lift that turns round on its way.** Create moves a pulley to a whole block when its direction changes, so
  the platform jumps up, by almost a block at most. In a trial with mobs as tall as a player, one in eight fell. The old levers did
  the same, a platform in one piece made no difference, and Arie rode it without falling: on a player's own screen it moves in
  small steps. So we left it.
- **What Arie found by walking round, a test now looks for in all six** (`gap`, `blockedSteps` and `faults` in
  `LargeBuildingRules.java`):
  - *A low slab with a wall on it, or a post under a high slab*, leaves half a block of air. The floors of the train were low slabs. Where
    something stands on it or under it, use a whole block. The scaffold of the chapel and the balcony of the farm's mill had it too.
  - *A chain with nothing above it.* It hung where the canopy of the platform is broken away.
  - *A lantern at head height*, in the doorway from the loft to the terrace. Under a low beam, hang it only over furniture.
  - *Something that lies on a step.* In the workshop a piece of the roof lay on the top step; one side of the stairs was free, but
    whoever came up the other side had to jump. It now lies beside the stairs, where it broke a fence. If one side of a staircase
    can be walked, every step of it must be.
  - A whole floor is half a block higher than a slab, so the carriages now have two steps instead of one.
- **A machine needs room, also from the trees of the island.** The crown of a wide tree hung between the sails of the farm (Arie saw
  that with Biomes We've Gone). An island cuts branches only under a roof. `turns` in `MixedBuild.java` writes "air" in the circle
  where something turns, one block more all round, so the building itself takes away what grows there, whichever way it is turned.
  The windmill and the water wheel of Immersive Engineering would even stand still with a leaf in there, and a large water wheel
  of Create would break. Everything beside the circle stays: a tree close to a building looks good.
- **Leaves without wood wither one by one**, and that looks broken. Where a building cuts a branch, `BuildingSites` now takes the
  leaves that lose their wood away at once.
- **Worn signs explain what one can't see** (built 2026-12-30, Arie approved the picture). Nine in all: two in the workshop, the farm, the
  substation and the depot, one in the distillery, none in the chapel (no machine) and none at what speaks for itself, such as the
  crane. _To understand this, start by reading `sign` in `MixedBuild.java`, then `signs` in each `Grand*Templates.java`._
  - The file keeps the name of a text, `skyseed.sign.<name>.<line>`, so everybody reads it in their own language. 26.1.2 reads that from
    a file of 1.21.1 without help. Signs are waxed.
  - The letter that wore off is a space in the translation itself (□ in Chinese), so every language loses one it can miss.
  - A line has room for 90 pixels, about 15 capitals. Each language may divide its words over the lines in its own way.
  - They hang on blocks of the game, so they stay up without the mods.
  - The ninth came after Arie's second test run: the lever in the depot's loft was hard to find. On the other floors it is on the post
    beside the gate, with the axle right behind that. In the loft the doorway to the terrace is there, so the lever hangs from the beam,
    and a sign on the post, where one looks for it, says that it is right above.
- **Cheap but not free.** `railway_casing` and `brass_casing` take brass, a step up. So at most one of each.

**Batch C, the two with Immersive Engineering: built.** Arie approved the mock on 2026-12-30. Each stands beside its small version, on
the same islands, and has four parts in three looks, so 81 of each. Three chests with the loot of the small one.

| | Substation | Distillery |
|---|---|---|
| Comes on, with | Rocky, Immersive Engineering and Applied Energistics 2 | Badlands, Immersive Engineering and Iron's Spells |
| Story | a round power hall under a glass dome; its middle is gone, and a mast fell through the wall | the building is the still: fire, pot, neck, cooling tower, casks |
| Runs by itself | a windmill, a lamp in the yard, a growth accelerator with its crystals | a water wheel and two lamps by the path |
| With a switch | the lamp in the control room | |
| Differs | top of the dome, the empty place in the middle, the yard, the west room | top of the tower, the fire, the cellar room, the yard |
| To take apart | windmill, dynamo, switch, 2 lamps, 10 capacitors (looks: batteries), 32 steel scaffolding, 2 radiators, 1 growth accelerator, 1 charger, 7 energy cells and a dense one, 8 fluix blocks, 3 budding quartz (8 damaged ones more in one look) | water wheel, dynamo, 2 lamps, 5 barrels, an inscription table, a pedestal, 18 amethyst, 8 crying obsidian |
| Left out | the ME controller: its place is empty, as in the small one | the alchemist's cauldron, a real step up |
| Mobs | two creepers, a skeleton | two necromancers |

To understand this batch, start by reading `GrandSubstationTemplates.java` and `GrandDistilleryTemplates.java` (`lines` has the
wires), then `StructureWriter.java` (how a wire gets into the file) and `Jigsaw.Layout` (`unturned`).

What we learned:

- **A windmill and a water wheel of Immersive Engineering stop when a building is turned.** So these two always stand the same way:
  `"unturned": true` in the `layout` of their entry. Create has no such trouble.
- **Wires go into the building's file**, under `immersiveengineering:connections`, with `MixedBuild.wire(...)`. Both ends have to
  be in the same piece, which `LookWriter` checks.
- **A switch that comes with its wires on doesn't join its two sides**, even when it says it is on. So it is off, and whoever finds
  it turns on the light.
- **A dynamo serves its sides in turn**: below, above, north, south, west, east. AE2's cells take everything and never fill up, so with
  the lamps after them nothing burnt. The line of the lamps is on top of the dynamo, the one to AE2 beside it.
- **Wind is little.** The windmill gives 35 a tick, a growth accelerator takes 16. The mock had four of them, now there is one between two
  crystals, with a cable you can follow from the cells to the wall and down.
- **A windmill looks only every 128 ticks whether it can turn**, and AE2 waits a moment before it says it has power. That is why
  `large_buildings_keep_running` looks so late.
- **The jigsaw in the middle must be in the core**, not in the box of a part, or the building never comes. `LookWriter` checks this now too.
- **Nothing that falls over a fire**, and no fence beside a cactus: both came to light when the islands had grown.
- **Stone behind every block of another mod in a cellar.** Those of the Substation lay right against the island. With only Create in the
  game they were air, and next to one was water, so the test said it could run in. A player who takes a crystal along would have found
  the same. `backing` in `GrandSubstationTemplates` puts nine blocks there. GitHub tests with one mod at a time, so try that here too:
  `-PwithCreate` found it on the six islands of the test, all mods together and none at all did not.

**A second kind of huge island for the five with mods: built.** Arie approved it on 2026-12-30, with a picture of each on its new
island. Weight, plot and mobs are the same as at home. The small ones stay where they were.

| Large building | At home on | Now also on |
|---|---|---|
| Magitech Workshop | Rocky | Ancient |
| Sky-Freight Depot | Rocky | Badlands |
| Essence Farm | Meadow | Forest |
| Substation | Rocky | Frozen |
| Distillery | Badlands | Desert |

To understand this, start by reading the last entry of `rare_structures` in `huge_desert.json`, then
`worldgen/processor_list/distillery_ground.json`, then `dropLoosePlants` in `GenerationJob.java`.

What we learned:

- **Ground that takes the colour of its island.** The Distillery stands in orange ground, which is wrong in a yellow desert. A
  processor list can look at the block that is there before the building comes (`location_predicate`). Where that is sand, the orange
  ground becomes sand, and so does the coarse dirt in it (Arie saw that in the test run: brown is as wrong there as orange). On
  Badlands, and in a desert of red sand, it stays. In the file of the building that ground is red terracotta,
  so its ordinary terracotta is left alone.
- **A cellar can take the rock that something hangs from.** On Ancient the glow berries in a cave lost their hold and lay about as
  items. The island tidied only its plants on the ground. Now it also takes away what hangs, and stalagmites, wherever a building
  took their hold. That was so for every building with a cellar on an island with caves, such as the chapel on Lush.
- **What stands there need not be the block that was planned.** On 26.1.2 the tip of a vine turns into a middle piece as soon as
  another vine hangs from it. The first version of the fix looked for the tip, and left 94 loose vines on 121 islands. The test
  only met one by chance, so now it makes such vines itself.
- **The machines ran on all fifteen islands we grew**, three of each kind, with the real ground, trees and mobs around them, by day
  and by night. On two of the three Frozen ones we put 350 to 500 extra layers of snow round the windmill.
- **Such a trial needs a new place every time.** The test world stays between runs. A second run on the same place built over the
  first one, and chests and wheels fell apart. By day the mobs outside burn, and what they drop looks like something that came off.

---

## How the machinery already works (reused verbatim)

- **Code-authored `.nbt`.** Each build is a `Built` map assembled in a `*Templates` class and written by
  `writeIfAbsent` (only if absent — safe to re-run), registered in
  [DevStructureGenerator.onCommonSetup](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/DevStructureGenerator.java:45).
  Shared helpers live in
  [StructureParts.java](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/StructureParts.java): `anchor`
  (jigsaw seat at footprint centre — the portal-twin origin.xz rule), `lootChest`, `gableRoof`, `linkFences`,
  `mobSpawner`.
- **Inert-safe modded blocks.** Modded machinery is authored with the `modNames` side-map — a vanilla analog carries
  the property serialisation, the emitted palette `Name` is swapped to the real mod id. See the `set(...)`/`built(...)`
  helpers + the water-wheel precedent in
  [CreateRuinsTemplates.watermill](src/main/java/dev/gemberkoekje/skyseed/worldgen/structure/CreateRuinsTemplates.java:143)
  (water_wheel → `END_ROD`, cogwheel/shaft → log, casing/press → `STONE`/`CARVED_PUMPKIN`). Without the mod, the id
  resolves to AIR, so each build carries a **vanilla shell** as the assertable gametest anchor.
- **Wiring.** A theme `rare_structures` entry names a `pool` + `pad` (+ optional `sink`), a `weight`, `requires` mod
  ids, and a `mobs` pack. The epics sit at `weight: 1`. See
  [huge_rocky.json:386](src/main/resources/data/skyseed/skyseed/theme/huge_rocky.json).
- **Pools.** One-line `data/skyseed/worldgen/template_pool/<dir>/<name>.json` (single `single_pool_element`) — e.g.
  [magitech_workshop/workshop.json](src/main/resources/data/skyseed/worldgen/template_pool/magitech_workshop/workshop.json).
- **Gametests.** Per build, an on-pad assembly test in **both** suites
  ([gametest/SkyseedGameTests](src/main/java/dev/gemberkoekje/skyseed/gametest/SkyseedGameTests.java:4216) +
  `gametest_26_1_2/SkyseedTests`) placing the pool on the 48×24×48 `big_region` pad and asserting the vanilla shell +
  a signature no-box feature. Mirror `magitechWorkshopAssembles` (line 4216).

---

## The shared grand-scale design toolkit

New helpers (add to `StructureParts` or the new templates class), reused across all six so the ruins read coherently:

- **Multi-storey + downward collapse.** The single biggest epicness lever. Every build has ≥2 levels: a caved roof that
  exposes an *upper* floor to the sky, and a caved floor section that drops to an *undercroft/cellar* (a second room +
  chest + mob nest). This is what separates "ruined cathedral" from "shed with a hole."
- **A dominant vertical (16–20 tall).** Each build has one tower/spire/pylon/stack/gantry/crane that shatters the
  rectangle on the skyline. Half-collapsed, leaning, or snapped — never a clean box.
- **Supported ruin geometry.** Barrel-vault ribs / fallen beams / buttress arches must rest on both ends (the
  floating-beam bug class the physical-review pass caught in B24–B26). Rubble drifts (cobblestone/gravel/mossy),
  shattered glass, hanging cobweb curtains, soul-lanterns, wither roses, scorch marks = the haunted/emptied mood.
- **`waterWheelRace(...)` — the mover (Create builds).** A walled stone race: a header source at the top → a waterfall
  column *beside* the wheel (falling water is permanently "flowing" → the wheel spins forever) → a **sealed, fully
  walled catch basin** where the flow spreads and dead-ends. The axle `shaft` runs from the wheel into the (dead)
  contraption so the motion visibly "drives" it. **Void-safety is mod-independent** (water is vanilla): the basin is
  walled on all sides and floor-sealed *inside the footprint* so nothing waterfalls off the island rim, with or without
  Create. Verified in-world (spin + zero leak) at throw-test.

**Sizing rule.** Target footprint ≤ 27×27 and height ≤ 22 (fits `pad 16` on a radius-24–30 huge island with rim
margin, and stays inside the 48×24×48 `big_region` for the gametest). Anchor the jigsaw at the footprint centre
(e.g. `(13,0,13)`), all coordinates ≥ 0 (NBT can't hold negatives — no inset overhangs past 0).

---

## The six grand builds

New class `GrandEpicTemplates.java` (all six for cohesion), `generateInto(base)` writing the six `.nbt`, registered in
`DevStructureGenerator` after `MultiModRuinsTemplates`. New pools as `template_pool/<existing-dir>/grand.json` →
`skyseed:<dir>/grand`, so the small build (`.../<name>`) and grand build (`.../grand`) coexist. Each reuses its existing
scrap loot table + GLMs (D4-safe) — the grand version can hold **2–3** chests (undercroft + main), same tables.

### A. Grand Ruined Chapel — vanilla (`ruined_chapel/grand`) → huge_meadow, huge_rocky, huge_lush, huge_mushroom
A fallen **cathedral**. A long nave with a **side-aisle colonnade** (arched arcade of pillars — internal, anti-box) and
a clerestory, a raised chancel with a **great rose window** (part-shattered stained glass) over a chiseled altar +
soul-lantern + candle banks (reliquary chest). A tall **bell tower** at the front corner (~18–20, belfry with the
`bell` + louvred arches, a broken tapering spire). **Flying-buttress** stubs off the aisle walls. The nave roof is a
**caved barrel vault** — a few surviving stone-brick arch ribs span wall-to-colonnade (both ends carried), the rest
open sky, keystones strewn below. A **collapsed crypt**: a nave-floor cave-in drops to an undercroft of tombs (a second
chest + a mob nest). Haunted undead pack, bumped to 3–4. All vanilla ⇒ the whole thing is the gametest shell.

### B. Grand Magitech Workshop — Create + Iron's Spells (`magitech_workshop/grand`) → huge_rocky · **MOVER**
A two-storey **arcane forge-hall**. Ground machine floor + a stair-reached **mezzanine library** (the showpiece:
two-storey bookshelf walls, lectern, enchanting table on a raised **amethyst dais** ringed with clusters + candles,
brewing alcove, glowstone). A **spinning water wheel** on a stone **aqueduct** drives a line of Create husks through the
wall (`cogwheel → shaft → gearbox → mechanical_press` over its bed) — motion "powers" the dead contraption. A
half-collapsed **brick smoke-flue/stack** (~16–18, leaning) is the vertical; a caved roof exposes the mezzanine, a
breached wall spills rubble. Iron's mages (bumped). **D4:** casing/cog/shaft/press + water_wheel husks (the wheel spins
but drives nothing); loot `magitech_scrap` + `andesite_alloy`/`arcane_essence`/`blank_rune` GLMs. Shell: enchanting
table, bookshelves, amethyst, the aqueduct water+stone, chest.

### C. Grand Automated Essence Farm — Create + Mystical (`essence_farm/grand`) → huge_meadow · **MOVER**
A large terraced **inferium field** (~17×13, irrigation channels) under a towering **harvester gantry** — a 2–3-storey
oak/andesite trestle carrying rails + a cross-bridge with the `mechanical_drill` husk. A **spinning water wheel** on the
irrigation aqueduct powers the gantry drive line (axle shaft → cogwheel up the frame) — the field's water-powered
harvester, seized. A stone **control silo/tower** (growth-accelerator husk + coolant cauldrons, caved top) breaks the
horizontal. A **toppled gantry bay** leans with a fallen rail + drill askew; trampled rows, broken fences, scarecrows,
cobwebs; zombies (bumped). **D4:** tier-1 inferium farmland/crops/accelerator + Create casing/drill/cog + water_wheel;
loot `essence_farm_scrap` + `andesite_alloy`/tier-1 `inferium_essence` GLMs. Shell: oak-log gantry, fences, aqueduct
water+stone, control chest, silo.

### D. Grand FE→ME Substation — IE + AE2 (`substation/grand`) → huge_rocky · (no mover — verticality)
A gutted two-level **power-conversion hall**, roofless, floors part-collapsed, IE-west / AE2-east. The vertical is a
**lattice transmission pylon** (~18–20 alu-scaffold/HV, cross-arms) with a whole **span snapped off draped across the
roofline** (Fallen Powerline at epic scale). A scorched **conversion tower** crowns the **empty controller pit** —
still **D4-empty** (NO sky stone / controller / press), broken conduit antenna on top, fluix/certus terraces around it.
A collapsed **transformer bay** (post-transformer + capacitor husks tumbled) with a cracked floor to a **cable
undercroft** (second chest). Scorch, hanging cables (end-rod/chain), cobwebs, a creeper (bumped). **D4:** IE
concrete/sheetmetal/alu_post/connector_hv/post_transformer/capacitor + AE2 quartz/fluix, no controller/press; loot
`substation_scrap` + `wire_copper`/`fluix_crystal` GLMs. Shell: deepslate column+pit, conduit antenna, pylon frame,
chest, lantern.

### E. Grand Alchemist's Distillery — IE + Iron's Spells (`distillery/grand`) → huge_badlands · (no mover — tower)
A multi-level **arcane refinery**: a ground still-floor + a catwalk gantry level, part-collapsed roof. The vertical is a
tall **weathered-copper condenser tower** (~16–18, oxidation-banded copper stairs/slabs, lightning-rod vent, half
collapsed). A **cascade of stills** (lava-cauldron fires under copper still-heads + brewing stands, glass "retort"
columns with candles, IE metal-barrel tanks + capacitor, water-cauldron receivers), an amethyst focus dais, a bookshelf
study + lectern. A **collapsed distillation vat** (a caved-floor basin of contained tinted glass + spill, rubble).
Badlands weathering, cobwebs, wither roses, a necromancer (bumped). **D4:** IE sheetmetal/metal_barrel/capacitor husks;
loot `distillery_scrap` + `plate_iron`/`arcane_essence` GLMs. Shell: copper condenser column, brewing-stand stills,
amethyst, chest.

### F. Grand Sky-Freight Depot — Create + IE (`freight_depot/grand`) → huge_rocky · **MOVER**
A large **freight yard**: a multi-track siding with a long stalled train (loco + several brass/copper/railway-casing
cars on `small_bogey` husks), an IE loading dock (conveyor line, crate stacks, fuel barrels). A towering **gantry
crane** straddles the tracks (IE/andesite frame + a hanging hook/pulley) — the vertical. A **water tower** on legs feeds
a **spinning water wheel** that drives the crane's (dead) hoist capstan via an axle shaft — the depot's water-powered
hoist, the mover. A **signal gantry** spans the tracks with lanterns; a **collapsed warehouse bay** (caved roof, spilled
crates, exposed rafters); a **derailed car** tilted off the rail into rubble. Two zombies (bumped). **D4:** Create
bogey/casing/water_wheel + IE conveyor/crate/barrel husks; loot `freight_scrap` + `andesite_alloy`/`plate_iron` GLMs.
Shell: rail siding, signal gantry, aqueduct water+stone, crane frame, chest.

---

## Wiring (huge tiers only — small builds untouched)

For each large building, in the **huge** theme(s) where its small one already comes, **add an entry** under it (D6): `pool`
`skyseed:<dir>/grand`, `depth` 1 (enough for one layer of parts), `pad` 16 for this size (17 if a corner is more than 16 blocks from the anchor), `weight` 3, the same `requires`,
and one or two mobs more than the small one. The normal and large islands keep only the small ones.

| Grand build | Huge theme file(s) to edit |
|---|---|
| Ruined Chapel | `huge_meadow.json`, `huge_rocky.json`, `huge_lush.json`, `huge_mushroom.json` (chapel wired on all four today) |
| Magitech Workshop | `huge_rocky.json`, `huge_ancient.json` |
| Automated Essence Farm | `huge_meadow.json`, `huge_forest.json` |
| FE→ME Substation | `huge_rocky.json`, `huge_frozen.json` |
| Alchemist's Distillery | `huge_badlands.json`, `huge_desert.json` |
| Sky-Freight Depot | `huge_rocky.json`, `huge_badlands.json` |

The golden master only locks five test themes (`gametest/*`), so there is nothing to capture again.

---

## Cross-wiring: reuse each build across more seeds & biomes

> **Done for the five large buildings with mods, each on one more huge island (30 December 2026; see "Progress" for the list, which
> is not the one below).** The rest is not decided: the small ones on more islands, and the chapel on Forest and Ancient. What it says
> below about capturing the golden master again is out of date: that only locks five test themes. The same building no longer comes
> twice in a row, on whatever islands (see "The memory for buildings" in [SURPRISEPLAN.md](SURPRISEPLAN.md)).

A structure is one `.nbt` + a one-line pool; **wiring it onto another theme costs only a theme entry + a golden-master
re-capture — no new build.** That's the whole economy of the surprise engine (VARIETYSTRUCTUREPLAN §4). The catalog is
under-reused today: the mod epics sit on a single terrain family each. Three vehicles already exist in the codebase:

1. **Inline `rare_structures` on a terrain theme** — the 5% surprise, with a `requires` mod gate + optional `biomes`
   sub-filter. This is where every Band 1/2/3 build lives (e.g.
   [huge_rocky.json:391](src/main/resources/data/skyseed/skyseed/theme/huge_rocky.json)). **Reuse = list the same pool
   on more terrain themes.** The `requires` gate keeps it inert without the mod; the biome filter narrows *where within*
   a theme it can roll. Cost per add: one entry + a golden-master re-capture of that theme.
2. **`theme_override` → `biome_overrides[].jigsaw` on a SEED theme** — the aspen-manor / bog-trial vehicle
   (STRUCTURELONGTAILPLAN): when a dedicated seed (woodland_mansion, trial_chamber, hamlet, …) is grown over a chosen
   biome, its structure is *replaced* by another pool. See
   [biomeswevegone_woodland_mansion.json](src/main/resources/data/skyseed/skyseed/theme_override/biomeswevegone_woodland_mansion.json).
   Inert because the host biome can't exist without its mod. **Best for a build with a natural host biome** (the vanilla
   Chapel, or adapting more foreign structures) — the mod epics have no distinguishing biome, so they stay terrain rares.
3. **`theme_override` appending to a terrain theme** — mod-keyed patches. Today these only add **ores** (the
   `create_*`/`immersiveengineering_*`/`ae2_*` compat files); the structure-append path is exercised only by the BWG
   seed overrides in vehicle 2. Available but not needed here — the epics' own `requires` gate already makes an inline
   entry inert, so vehicle 1 is simpler.

### Current epic coverage vs. proposed spread (indicative — confirm the list, OD-4)

Small build → more **base/large** terrain themes; grand build → more **huge** themes. All thematically justified, all
inert without their mods, all `w1` (an epic barely moves a theme's 50/35/15 mass — so epics are cheap to spread).

| Epic | Wired today | Add small → base/large | Add grand → huge |
|---|---|---|---|
| **Ruined Chapel** (vanilla) | meadow, rocky, lush, mushroom (all tiers) | **forest, hamlet, ancient** | **huge_forest, huge_ancient** |
| **Magitech Workshop** (Create+Iron's) | rocky (all tiers) | **ancient** | **huge_ancient** |
| **FE→ME Substation** (IE+AE2) | rocky (all tiers) | **ancient** | **huge_ancient** |
| **Sky-Freight Depot** (Create+IE) | rocky (all tiers) | **meadow, badlands, desert** | **huge_meadow, huge_badlands, huge_desert** |
| **Alchemist's Distillery** (IE+Iron's) | badlands (all tiers) | **desert, rocky** | **huge_desert, huge_rocky** |
| **Automated Essence Farm** (Create+Mystical) | meadow (all tiers) | **hamlet** (single-tier seed) | — (already on huge_meadow) |

Rationale: arcane ruins (Magitech) and AE2/IE gear (Substation) already share Ancient with the Wizard's Tower / AE2 Lab;
rail yards (Freight) and refineries (Distillery) cross the arid/rocky terrains; the Chapel is a natural village/forest
church. The vanilla Chapel is also the prime candidate for **vehicle 2** — e.g. surface the grand chapel as a biome-keyed
build on a village or mansion seed — if we want a *guaranteed* cathedral, not just a 5% one.

### The rest of the catalog (lower priority, same mechanism)

A quick spread audit while the golden masters are already being re-captured: Band-2 rares that fit more than their
current 1–2 families — e.g. **Wizard's Tower**/**AE2 Lab** → also Badlands; **IE Factory** → also Ancient; **Drill
Rig** → also Rocky; **Windmill** → also Forest. Optional; fold in per theme only where it reads true. Not new builds —
just entries.

### Cost, safety, and where it lands

- **Cheap and safe.** No new `.nbt`; each add is a theme entry reusing the build's existing pool + loot + `requires`
  gate (inert-safe, determinism-parity preserved). The only cost is the per-theme golden-master re-capture (1.21.1).
- **Weight budget (D2 of VARIETYSTRUCTUREPLAN).** Keep each theme near 50/35/15 — epics are `w1`, so 1–2 per theme is
  fine; don't stack four epics on one theme. The `huge_` tables that Phase-4 filled with commons have room.
- **Folds into the batches, not a new phase.** When Batch A/B/C builds a grand epic, wire it to **all** its target huge
  themes at once, and spread its **small** sibling to the extra base/large themes in the same step (one golden-master
  pass per touched theme). This *is* the VARIETYSTRUCTUREPLAN §8 open-decision-#1 "per-theme final lists" review.

---

## Sequencing (batches — each = an approved mock first, then the changelogs and all tests green on both versions)

Follows the standing #30 rule and the [[skyseed-structure-staging]] **regen dance** (edit `*Templates.java`, delete only
the new `.nbt` from repo-root `src`, regen on the **1.21.1** node `runGameTestServer`, then green 26.1.2 which loads the
shared `.nbt` via DataFixerUpper — never regen there). New `.nbt` only (`writeIfAbsent`) — the shipped small builds are
never touched.

1. **Batch A — Grand Ruined Chapel (vanilla).** Lowest risk, no mods; builds the grand toolkit (multi-storey,
   collapse-to-undercroft, tower/spire, buttresses, barrel-vault ribs) that B/C reuse. Wire on its huge themes; regen;
   the tests of `LargeBuildingRules`; islands grown with `island-check`.
2. **Batch B — the `waterWheelRace` mover + the 3 Create movers** (Magitech, Essence Farm, Freight Depot). Shared
   spinning-wheel race. Per build: what a player gains (D3), regen, tests, grown islands.
3. **Batch C — Substation + Distillery** (IE + AE2 / IE + Iron's — verticals, no mover). Substation is the sharpest D4
   (keep the controller pit empty, unless Arie says otherwise under D3). The same steps.

---

## Verification

- **`gametest_common/LargeBuildingRules`, written once for both versions.** A new building only needs a line in its table: how many
  parts and looks it has, and which places somebody must be able to get to. The tests put it together in every look and see
  that nothing hangs loose, that every floor can be reached and left, that chests open and spawners are in the dark, and that
  it stands well on every kind of island it can come on.
- **Harmless without its mods.** A test for each of the five with mods: without them the entry is skipped, and the island comes out
  the same as before.
- **In-world throw-test (human sign-off), mods present, on a huge island.** Confirm: (a) seats on `pad 16` with rim
  margin, no floating/burying/clipping; (b) **the water wheel actually spins**; (c) **zero water escapes to the void**;
  (d) every chest opens (air-cell rule [[skyseed-structure-chest-openable]]); (e) it reads as *epic* — silhouette,
  verticality, haunt. Both nodes green before any commit.

---

## Risks

- **Water → void leak (the #1 risk on a sky island).** Flowing water off the pad edge waterfalls into the sky. The
  race/basin must be fully walled + floor-sealed inside the footprint, with vanilla blocks (mod-independent), verified
  in-world.
- **Wheel won't spin from still water.** Create wheels need *flowing* water — the design uses a permanent waterfall
  column, not a still tub. Verify rotation at throw-test; tune the race if needed.
- **Floating ruin geometry.** Ribs/beams/buttresses/gantry spans must rest on both ends (the B24–B26 floating-beam
  class). Assert supports in the gametest where feasible.
- **Height vs pad region / dome.** Keep ≤22 tall (big_region is 24; huge dome 12–20). A ~18–20 spire/pylon is fine.
- **Negative coords / chest jam / portal-twin anchor.** All coords ≥0; air cell above every chest; anchor at footprint
  centre.

## Open decisions

Decided on 2026-12-29 with the mock of batch A: the large chapel comes on all four huge islands that have the small one, and gets
one mob more than the small one, with a spawner in one of the three side rooms of its crypt. The other five were decided per mock, see "Progress".

1. **Cross-wiring target list (§ Cross-wiring).** The five large ones with mods have a second huge island (see "Progress"). Still
   open: whether the small ones should come on more kinds of islands, whether the chapel should, and whether to also use
   **vehicle 2** (a biome-keyed seed override) to make the grand Chapel a *guaranteed* cathedral somewhere. Also confirm whether to include the lower-priority Band-2 spreads or leave them out of this pass.
