# The files of an island

What grows from a Skyseed is written in JSON files, so a datapack, a modpack or another mod can change islands or add new ones without
any code. The files say **what** there is and **how much** of it: blocks, ores, plants, animals, buildings and chances. The code decides
**how** it is put together. [MAP.md](../MAP.md#from-a-throw-to-an-island) describes those steps.

_To understand this, start by reading the smallest real example,
[theme/poultry.json](../src/main/resources/data/skyseed/skyseed/theme/poultry.json), then
[theme/forest.json](../src/main/resources/data/skyseed/skyseed/theme/forest.json). Every type below is a record in
`src/main/java/dev/gemberkoekje/skyseed/worldgen/theme/`, and those are the truth if this page disagrees._

| Kind of file | Where | What it is |
|---|---|---|
| Recipe | `data/<namespace>/recipe/` | How to craft a seed |
| [Theme](#theme) | `data/<namespace>/skyseed/theme/<id>.json` | One kind of island, in one size |
| [Theme override](#theme-override) | `data/<namespace>/skyseed/theme_override/<id>.json` | Adds something to a theme that exists |
| [Find](#find) | `data/<namespace>/skyseed/find/<id>.json` | Something small to find on islands |

**Good to know for all of them**

- **A block or plant that doesn't exist is skipped,** so a theme can name blocks of a mod and still load without that mod. The log
  says so once per name: as a warning if the mod is there and the name is wrong, and only in `debug.log` if the mod isn't installed.
- A **range** is written as `{ "min": 2, "max": 4 }`. A **chance** goes from 0 (never) to 1 (always).
- Where a list of **biomes** is asked for, a biome id and a `#tag` both work, and an empty list means every biome.
- Every seed is an item of its own and has the item tag `#skyseed:skyseeds`. Put the seeds of an add-on in that tag too: the recipe of
  the Almanac uses it.

## Recipe

An ordinary crafting recipe with the seed as its result. The Forest seed is logs over dirt:

```json
{
  "type": "minecraft:crafting_shaped",
  "pattern": ["PP", "DD"],
  "key": { "P": { "tag": "minecraft:logs_that_burn" }, "D": { "item": "minecraft:dirt" } },
  "result": { "id": "skyseed:forest_skyseed" }
}
```

This is the form of Minecraft 1.21.1. Skyseed's own recipes are in `recipes/`, in the form of 26.1.2; the build makes the other from it.

## Theme

| Field | Type | Default | What it is |
|---|---|---|---|
| `shape` | [Shape](#shape) | required | How wide, high and deep |
| `palette` | [Palette](#palette) | required | The blocks of the ground and the rock |
| `ores` | [Ore](#ore)[] | `[]` | The ores |
| `variants` | [Variant](#variant)[] | `[]` | Different looks, of which every island gets one |
| `biome_overrides` | [Biome override](#biome-override)[] | `[]` | What is different in certain biomes, at certain heights or in another dimension |
| `pond` | [Pond](#pond) | none | A pond, a lake or a river |
| `lava` | [Lava](#lava) | none | Veins and lakes of lava |
| `mobs` | [Mob](#mob)[] | `[]` | Animals and monsters that are there when the island is finished |
| `animals` | [Animal pack](#animal-pack)[] | `[]` | Animals in a pen, or the inhabitants of a building |
| `jigsaw` | [Building](#building) | none | The island's own building |
| `rare_structures` | [Rare building](#rare-building)[] | `[]` | Buildings that come now and then |
| `rare_structure_chance` | chance | none | See [Rare building](#rare-building) |
| `small_buildings` | range | none | For a huge island: how many small buildings come together. See [Rare building](#rare-building) |
| `dimensions` | id[] | the Overworld | Where the seed works. Somewhere else it fizzles, unless a biome override covers that dimension |
| `twin` | id | none | The theme that grows at the linked place in the other dimension, as with the Ruined Portal |
| `ladder_shaft` | [Ladder shaft](#ladder-shaft) | none | A way down through the middle of the island |
| `bridge` | [Bridge](#bridge) | none | A strip of land that runs away from the player |
| `fizzle` | `{ "biomes": [], "message": "" }` | none | Biomes where the seed fizzles anyway, and if you like the translation key of what the player reads then |
| `caves` | [Caves](#caves) | none | Caves inside, for huge islands |
| `meteor` | [Meteor](#meteor) | none | A crater with a globe of sky stone; needs Applied Energistics 2 |

### Shape

| Field | Type | Default | What it is |
|---|---|---|---|
| `radius` | range | required | From the middle to the rim |
| `rim_noise` | number | `0.40` | How uneven the rim is |
| `underside` | text | `teardrop` | The form below; there is only one |
| `top_dome` | range | 1 to 2 | How high the ground rises in the middle. Higher makes a mountain |
| `max_under_depth` | number | none | The deepest the underside may hang. Makes a wide plateau instead of a deep cone |
| `cluster_offsets` | position[] | `[]` | The same shape again at each of these places, for a group of islands |

Six in ten islands without a building get another outline on top of this, such as a ring or a crescent. That is not in the file; see
`worldgen/shape/IslandShape`.

### Palette

| Field | Type | Default | What it is |
|---|---|---|---|
| `surface`, `fill`, `core` | block | required | The top layer, what is right below it, and the rock inside |
| `fill_depth` | number | `3` | How thick the layer of `fill` is |
| `surface_scatter` | [Ground plant](#trees-and-ground-plants)[] | `[]` | Other blocks mixed into the top layer |
| `fill_bands` | block[] | `[]` | Layers of different blocks instead of `fill` and `core`, as in a mesa. Ores still grow in the inside |
| `band_thickness` | number | `2` | How thick each of those layers is |
| `snow` | chance | `0` | Per column, whether there is snow on top |

### Ore

| Field | Type | Default | What it is |
|---|---|---|---|
| `block` | block | required | The ore |
| `chance` | chance | required | Whether this island has it at all |
| `count` | range | required | How many veins |
| `vein_size` | range | required | How many blocks in a vein |
| `depth` | `core` or `deep_core` | `core` | Anywhere in the rock, or only in the lowest 40% |

Rocky and Ancient have biome overrides with a height for their ores, so that throwing low gives diamonds and redstone, the middle iron
and copper, and high coal and iron.

### Variant

| Field | Type | Default | What it is |
|---|---|---|---|
| `weight` | number | `1` | How often it comes, compared with the others |
| `name` | text | none | Only for whoever reads the file |
| `surface_override`, `fill_override`, `core_override` | block | none | Another block for that layer of the palette |
| `snow` | chance | none | Instead of the one in the palette |
| `decoration` | object | empty | `trees`, `ground` and `underside`, see below |

### Trees and ground plants

**A tree** (`trees`) has a `feature`: a tree of the game or a mod, or one of our own, `skyseed:mangrove` and `skyseed:azalea`, because
those of the game don't grow on a floating island. `tries` (3) is how many to try, `spacing` (3) how far apart they stand.

**A ground plant** (`ground`, `underside`, and everywhere else this page says "ground plant") has a `block` and a `chance` per column.
`grow`, a range, is how often it gets bone meal after the island has landed, so that not every plant is equally old.

- `strips` (`false`), only in `surface_scatter`: the block lies in wavy strips that take `chance` of the ground, not as loose blocks.
- A plant of two blocks high, such as a pitcher plant, gets both halves.
- `minecraft:water` in `ground` digs a tide pool: two to five blocks of water, one block deep, and only where it can't run out.
- What is under `underside` hangs from the bottom of the island. Dripstone and cave vines become longer strands.

### Biome override

It applies when the biome, the height and the dimension all fit. **The first one in the list that fits is the only one that counts.**
Every field in it then takes the place of the same field of the theme.

| Field | What it is |
|---|---|
| `biomes` | The biomes; empty means every biome |
| `min_y`, `max_y` | The height where the seed comes to rest |
| `dimension` | Only in this dimension |
| `surface`, `fill`, `core`, `fill_depth`, `surface_scatter`, `fill_bands`, `snow` | As in the [palette](#palette) |
| `shape`, `ores`, `variants`, `pond`, `mobs`, `jigsaw` | As in the theme. An empty list means none |
| `waterfalls` | How many small waterfalls run off the rim. They only come where the water can fall straight down. With a `pond` they only come when that comes |

- **A list is replaced as a whole.** An override with one ore has only that ore, so repeat the others.
- **In another dimension nothing comes along from the theme.** What the override doesn't say is left out there, so write it out in full.

Examples: Forest over `#minecraft:is_ocean` becomes an island with a lake and waterfalls half of the time. Rocky with `"max_y": 8` is of deepslate and has
diamonds. Rocky with `"dimension": "minecraft:the_nether"` is a small island of netherrack instead of a fizzle.

### Pond

| Field | Type | Default | What it is |
|---|---|---|---|
| `block` | block | water | What is in it |
| `radius`, `depth` | number | `3`, `2` | How large |
| `extent` | number | `0.5` | The most it may take of the island's radius |
| `chance` | chance | `1` | Whether there is water at all |
| `style` | text | `pond` | `river` makes a winding stream |
| `river` | Pond | none | The river that comes instead of the pond half of the time |
| `slope` | yes/no | `false` | Shallower toward the edge |
| `contained` | yes/no | `false` | A wall where the land beside it is too low, for a lake that nearly fills the island |
| `plants` | ground plant[] | `[]` | In the water: lily pads float, kelp grows up, `minecraft:ice` is a floe on top, the rest stands on the bottom |
| `bank` | ground plant[] | `[]` | On the shore, such as sugar cane; only right beside the water |
| `water_mobs` | [Mob](#mob)[] | `[]` | Animals in the water |

The land round the water is built up to the surface, so it stays where it is. Where that isn't possible there is a small waterfall.

### Lava

`vein_chance` (0) and `vein_size` (4 to 8) make a vein of lava in the rock. `lakes` is a list of lakes by height, each with `min_y`,
`max_y`, `chance`, `radius` (4) and `depth` (2). Where a lake comes, the pond stays away.

### Mob

`entity`, the `chance` that they are there, and how many (`count`, a range). They appear once, when the island is finished, whatever the
light.

### Animal pack

A pack has a `weight` (1) and `entries`; every island gets one of the packs. An entry has an `entity`, the number of `adults` (1) and
`babies` (0), and a `height` (0) for a building with a raised floor.

### Building

How a building is put together from the pieces in a `worldgen/template_pool`, as the game does with a village.

| Field | Type | Default | What it is |
|---|---|---|---|
| `pool` | id | required | The list with the first piece |
| `target` | id | `minecraft:bottom` | The name of the connector in that piece that comes in the middle |
| `depth` | number | `1` | How many pieces it may go on from there. 1 is only the first |
| `pad` | number | `6` | How much room it needs, as a radius that has to reach the corners. It stands where there is so much fairly level ground. Under it and right around it the ground is made level, in the shape of the building |
| `front` | `north`, `east`, `south` or `west` | `north` | The side of the first piece where you go in, as that piece was built. The ground slopes most gently there |
| `reach` | number | `0` | How far the pieces go from the middle; needed for a village or anything with paths |
| `sink` | number | `0` | How many blocks it lies in the ground |
| `encase` | number | `0` | At least so much rock round every piece in the ground; the island grows where it is too thin |
| `pillars` | yes/no | `false` | For pieces that hang over the edge: no ground is put below them, and their pillars go on down where there is ground |
| `trestles` | yes/no | `false` | Wooden legs below pieces over the void, as in the Mineshaft |
| `stilt_height` | number | `0` | For a building on legs |
| `excavate` | yes/no | `false` | With `sink`: lowers the ground together with the building, for one with an open courtyard. Without it the ground closes over what is sunk |
| `traps` | yes/no | `false` | Joins the string, dispensers and redstone of a trap; see `Traps` |
| `iron_golems` | number | `0` | How many guard it |
| `centerpiece` | block | none | A block in the very middle, such as the anvil of the Village Center |
| `cap_prefix`, `cap_count`, `cap_min`, `cap_filler` | | | At most `cap_count` pieces with this in their name, or a number from `cap_min` on. The rest become a piece of `cap_filler`, or go |
| `layout` | object | none | What the whole has to be like, see below |

The game leaves out a piece that doesn't fit, without a word. With a `layout` the building is put together again until it is right, up to
64 times:

- `within`: no piece is further than this from the middle.
- `once`: no piece with this in its name comes twice. One name or a list.
- `unturned`: the building always stands the same way, for machines that don't work when they are turned.
- With any of these, every connector also has to lead somewhere.

### Rare building

| Field | Type | Default | What it is |
|---|---|---|---|
| `jigsaw` | [Building](#building) | required | The building, instead of the island's own |
| `weight` | number | `1` | How often it is the one, compared with the others. Only used with `rare_structure_chance` |
| `chance` | chance | `0.05` | Its own chance. Only used without `rare_structure_chance` |
| `biomes`, `dimension` | | | Only there |
| `requires` | text[] | `[]` | The mods that have to be there. Without them it is as if this entry didn't exist |
| `mobs` | [Animal pack](#animal-pack)[] | `[]` | Who lives there, instead of the theme's `animals` |
| `suppress_pond` | yes/no | `false` | No pond and no lava lake. Needed for anything with a cellar |
| `pond_radius` | number | none | A pond, but no larger than this, so that there is room beside it |
| `explorable` | yes/no | `true` | `false` keeps it away from the Explore seed, for a building with nothing to win |
| `twin` | id | none | As in the theme |

An island gets at most one, unless it has `small_buildings`.

- **With `rare_structure_chance`** there is one roll for all of them, and then a pick by weight. The number is the least it can be:
  every different building that can come here adds 1.5%, up to 20%. The building that came last in this world is left out, and
  gets its weight back while eight others come.
- **Without it** each has its own `chance`, and the first one that comes up is it.
- **With `small_buildings`,** which the huge islands have, the size is chosen first: four out of five are big. A building is big with a `pad` of 8 or more, without
  one, or with a `reach`. So a `weight` only counts among buildings of the same size. Is it a small one? Then so many different small ones
  come together, each in a place of its own. One that finds no room stays away.

### Ladder shaft

`depth` (20) is how far it hangs below the island, `landing_radius` (2) the size of the landing, and `waterfall_chance` (0.05) how often
it is a column of water instead of a ladder.

### Bridge

A long, thin strip of land instead of a round island. `length` is how many blocks long it is, and `rest` (18) after how many blocks it gets a bit
wider, with a lantern and sometimes a tree. It runs the way the player looked, and every part is made of the biome it lies over, so `biome_overrides`
count per biome. Of the theme only the palette, the variants and the snow are used; `shape` only says about how much ground there is.

### Caves

`rooms` (3 to 6) is how many, and `size` (3 to 5) their radius. What hangs in them comes from `underside` of the variant.

### Meteor

`radius` (2) is that of the globe, and the crater follows from it. `core_tier` (0, 1 or 2) says how many presses the core gives: one, two
different ones, or all four.

## Theme override

Adds something to a theme without changing its file. That is how everything for other mods works in Skyseed itself. `target` is the
theme; the other fields are the same as in a theme, and you only write what you want to add. Only `rare_structure_chance` and `meteor`
can't be changed this way.

```json
{
  "target": "skyseed:rocky",
  "ores": [
    { "block": "create:zinc_ore", "chance": 0.8, "count": { "min": 2, "max": 4 }, "vein_size": { "min": 3, "max": 6 } }
  ]
}
```

- **Lists are added** to those of the theme: `ores`, `variants`, `mobs`, `animals`, `rare_structures` and `dimensions`.
- **Everything else replaces** what the theme says.
- **`biome_overrides`** go into an override of the theme with the same height and dimension whose biomes include yours. If there is none,
  yours comes before all the others, so that it wins.
- **For an ore at every height,** repeat it in an override for each height that the theme has. The list at the top only counts where no
  biome override fits. The gametest `oresOfOtherModsGrowAtEveryHeight` checks this for ours.
- **For a variant of another mod, put a condition on the file:** `"neoforge:conditions": [ { "type": "neoforge:mod_loaded", "modid": "..." } ]`.
  A block that doesn't exist is left out, but a variant still takes its share, and without the mod that would be a bare island.
- Several files may have the same target. They are added one after another, and for a field that replaces the last one wins.

## Find

Something small on an ordinary island: a camp, a lost cart, a lantern on a post. One throw in three in the Overworld brings one. The world
remembers which came when, and the chance of each grows with the square of the number of throws since. The setting `finds` turns them all
off. [SURPRISEPLAN.md](../SURPRISEPLAN.md) says how to add one, and why they are as they are.

| Field | Type | What it is |
|---|---|---|
| `size` | text | `tiny` (up to 3 blocks wide), `small` (5) or `medium` (7). Islands with a building of their own only get tiny ones |
| `place` | text | `ground` (default), `under` for something that hangs below the island, or `edge` for something that goes over its edge |
| `designs` | Design[] | Structure files to pick from by `weight`, each with optional `terrains`. The lowest layer of a file takes the place of the ground itself. At the edge the row at the north side of the file stands on the island, and everything south of it hangs outside |
| `vary` | Version[][] | For each part that varies the versions to pick from, see below |
| `terrains` | text[] | The basic islands it belongs on, such as `desert`; empty means all of them |
| `biomes` | text[] | The biomes; empty means every biome |
| `dimension` | id | `minecraft:overworld` by default |
| `requires` | text[] | Mods that have to be there |
| `stays_oak` | object | On which wood these blocks stay oak, because the shape of that wood's own doesn't fit |
| `bedroll` | object | Where a sleeping bag of Sophisticated Backpacks takes the place of carpets, if that mod is there |
| `names` | text[] | Names for its animal. One is picked, and it is written on every sign of the find too |

**A version** can have:

- `swap`: which blocks and loot tables become which others;
- `terrains`: only on these islands;
- `guest`: what is different about its animals, as NBT such as `{"variant": "minecraft:snowy"}`;
- `names`: instead of those of the find;
- `signs`: the translation keys of what its signs say, from right to left as you stand in front. A sign with two lines has both keys,
  with a space between them.

**Wood, stone and mods.** Build a find in oak and cobblestone: they become the wood and stone of the surroundings. Hold only ordinary
blocks in the file and name the mod's blocks in a `swap`, so that nothing is missing without the mod. A dirt path in the lowest layer
becomes gravel in sand and snow; coarse dirt, gravel, podzol, small flowers, ferns, mushrooms and carpets of moss are left out there.

**Animals.** Entities in the file come along: animals, a trader, an armour stand. The game picks what the file doesn't say, such as the
coat of a cat.

- An animal that can be tamed and has the tag `skyseed.waits` sits and waits until somebody does.
- A fox with that tag stays until somebody comes close without sneaking. Any other animal stays until it is hurt, or somebody comes with
  something it likes to eat.
- An animal without the tag stays within five blocks of the find.
- An item display with the tag `skyseed.stuck` falls out as that item once the block below it is gone.
- Hives are filled with bees.
