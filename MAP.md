# Map of Skyseed

What is where, and what is connected to what. Made for language models and people who don't know the project yet: read this
first, then open the files it points to. What the mod does for a player is in [description.md](description.md), what to work on next in
[TODO.md](TODO.md).

**How to read it**

- A class stands here without its folder; its place is under [Every class](#every-class).
- `data/…` and `assets/…` are in `src/main/resources/`.
- `<theme>` is the name of an island, such as `forest`. Most islands have sizes: `forest`, `forest_large`, `huge_forest`.
- `A → B, C` means that A uses B and C. Search this file for a name: its own line says what it uses, the other lines with it are
  the ones that use it.

**Keep it up to date.** After adding, moving, renaming or removing a class, a building or a folder, run `python tools/map.py`. It
writes the connections; you write what the new thing is for. Also correct the sentences here that your change made untrue: the
script can't see that. A pull request with a map that doesn't match the code can't be merged.

## From a throw to an island

1. **The throw.** `IslandSeedItem` works out the aim on the player's side and sends a `ThrowSeedPayload`. `SkyseedNetwork` checks it
   on the server and spawns an `IslandSeedEntity`. The seed for testing, `DebugSeedItem`, goes the same way, with a `DebugForce` that
   says what to grow.
2. **Which island.** `IslandSeedEntity.germinate` runs when the seed comes to rest. `ExploreThemes` turns an Explore or Wild seed
   into the island that fits the biome; over an ocean or a river it takes one of two. `Themes.resolve` reads that island's file and adds the `theme_override` files of other mods.
   `IslandGenerator.formValidFor` says whether it may grow in this dimension and biome.
3. **Where.** `IslandSeedEntity.findClearSpot` looks for room with `IslandClearance` and `IslandPlacement`. No room or not allowed
   means a fizzle: the player gets the seed back. A bridge doesn't move aside: `BridgeRoute` keeps it in the line of the throw, and it ends
   where something is in the way. If that is land, the bridge climbs or goes down to it.
4. **The plan.** `IslandGenerator.planIsland` works out the whole island as an `IslandPlan`, without touching the world. A
   bridge comes from `BridgePlanner`. Any other island in this order: settings for the biome and height, `ShapeBuilder` (ground), `OrePlanner`, the roll for a rare building (`BuildingMemory` keeps the last one out, and chooses the size first on a huge island) and for water, the
   shape (`IslandShape`; any but the ordinary one is built once more, by `ShapedGround`, with ores of its own), `PondCarver` (water or lava), `CaveCarver`, `MeteorPlacer`, the building where `BuildingSpot` finds room (on a huge island a small one gets `Company`), on ground that `Groundwork` lays for it
   (with `RockCasing` round a building in the ground), `DecorationPlanner` (trees and plants), `MobPlanner`, `ShaftPlanner` (ladder), and then tidying up what would fall or run out. Nearly all of
   them share one source of random numbers, so another order or one roll more gives other islands for the same seed; a test compares
   a few islands with a stored result. The first number comes from the world's seed and the place of the island (`IslandDice`), so the same throw in
   the same world always gives the same island. `BuildingSpot` and the shapes have random numbers of their own, and so has `Finds.forThrow`,
   which adds something small to find at the end, on one island in three.
5. **Growing.** `IslandGrowth` gives every `GenerationJob` a bit of work each tick, so that the game doesn't stutter: blocks (the
   ground takes about two seconds, and up to five on a huge island, with at most 512 blocks a tick; the setting `growingSpeed` changes
   that; water comes last in every layer), trees (two a tick), plants, then the buildings
   (`Jigsaw` puts the pieces together, `Traps`, `PathSurfacer` makes roads and bridges, villagers go to their beds), then mobs,
   animals, crops and running water, and snow last. `Footprint` and `BuildingSites` keep plants and buildings apart.
   Meanwhile `GrowthNews` tells the players nearby how far it is, and `GrowingIslands` draws particles in their own game until the
   last building is there. At the end `GrownIslands` opens the island's picture in the guide for everybody nearby.
6. **After a crash.** `SkyseedWorldData` keeps a `PendingIsland` for everything that is still growing; `CrashRecovery` finishes it.
   A ruined portal also grows its other half in the other dimension, through `TwinPlacer`.

**A new world** is empty: `data/skyseed/worldgen/world_preset/skyblock.json` uses the void of
`data/skyseed/worldgen/noise_settings/` and `SkyseedVoidChunkGenerator`, but still has all biomes. **The names of those three
files (`skyseed:void`, `skyseed:void_nether` and `skyseed:void_end`) can never change:** they are saved in every world.
`WorldSetupEvents` places the `StartIsland`, and `PlayerEvents` puts new players on it and gives them the guide.

## From code to a building

1. A `<name>Templates` class in `worldgen/structure/` builds it block by block, with the help of `StructureParts`.
2. `DevStructureGenerator` writes that to `data/skyseed/structure/<building>/` when a development game or test server starts, but only
   files that are missing. **So after changing the class, delete its `.nbt` files, start a test run and commit the new ones.**
3. `data/skyseed/worldgen/template_pool/<building>/` lists the pieces and how often each comes up. A large building is called
   `grand` there: a core, with a pool for each part that comes in several looks (`LookWriter`).
4. An island's file names that pool: under `jigsaw` as its own building, or under `rare_structures` as a surprise.

[Every building](#every-building) shows which class and which islands belong together.

## Where to change what

| To change | Look at |
|---|---|
| What an island is made of, its ores, plants, mobs and buildings | `data/skyseed/skyseed/theme/<theme>.json`, in every size. The fields are the records in `worldgen/theme/`; [docs/theme-files.md](docs/theme-files.md) explains them |
| Something of another mod on an existing island | `data/skyseed/skyseed/theme_override/<mod>_<theme>.json`. A name that doesn't exist without the mod is only safe in some fields, `ores` for one |
| How islands are shaped or filled | The classes of step 4 above |
| Another shape for islands | A line in `IslandShape` with a class of its own beside `Ring` in `worldgen/shape/`, and its name in `src/main/resources/assets/skyseed/lang/en_us.json` (`skyseed.debug_menu.shape.<code>`); the menu and the tests take it from the list |
| A building | Its class and files, see above. Then `python island-check/check.py <theme>` for a report and pictures |
| Which island an Explore or Wild seed picks | `ExploreThemes` |
| Something small to find on islands | `data/skyseed/skyseed/find/<name>.json` for where it comes and its versions, `FindTemplates`, `LivingFindTemplates`, `PastimeFindTemplates`, `HomelyFindTemplates`, `QuietFindTemplates`, `ForestFindTemplates`, `MeadowFindTemplates` or `RockyFindTemplates` for its blocks and who is there, `worldgen/find/` for how it is picked and placed; how to add one is in [SURPRISEPLAN.md](SURPRISEPLAN.md) |
| How often a building comes | `IslandGenerator`, and `rare_structure_chance` in the island's file |
| Loot in our own chests | `data/skyseed/loot_table/chests/` |
| Extra drops in the game's own loot | `data/skyseed/loot_modifiers/`, and list it in `data/neoforge/loot_modifiers/global_loot_modifiers.json` (needed on 1.21.1). Made by `AddDropModifier` |
| Recipes | `recipes/`, written in the form of 26.1.2. `build.gradle` makes the 1.21.1 form from it |
| The guide book | `assets/skyseed/patchouli_books/guide/`. `build.gradle` makes the Modonomicon edition from it; `SkyseedGuide` picks the book that fits the installed mods |
| When a page of the guide opens | `data/skyseed/advancement/`: `craft_`, `gathered_` and `reveal_` with the island's name, and `grown_` for its picture. `first_island` is there after any island and `first_huge_island` after any huge one, for quest books |
| The pictures in the guide | `assets/skyseed/textures/guide/`, drawn by `island-check/guide_pictures.py` from islands that really grew |
| How fast islands grow | `GenerationJob.groundPerTick`. The setting `growingSpeed` multiplies it |
| What flies around a growing island | `GrowthLook` for which island gets what, `GrowingIslands` for how it looks |
| Texts in the game | `assets/skyseed/lang/en_us.json`, and then the same text in every other language there. A test names what is missing. Only the texts of the debug menu stay in English |
| A new language | Its file in `assets/skyseed/lang/`, and its name in the list in `SettingRules` |
| The menu of the debug seed | `debugmenu/`. It reads the islands' files, so a new island shows up in it by itself |
| The two pages in JEI | `IslandContents` for what there can be on an island: a new step in the generator that places something belongs in there too, and a test says so. `WhereFinder` makes rows of it, `Drops` says what blocks and mobs give, `WhereText` and `WhereView` how it reads and looks, `jei/` shows it |
| Settings for players | `SkyseedClientConfig` (for one player) and `SkyseedCommonConfig` (for the world). Each needs a name and an explanation: `skyseed.configuration.<name>` and `skyseed.configuration.<name>.tooltip` in the language files. The screen itself is NeoForge's, see `SkyseedClient`. If a key changes a setting, save it with `LateSave` |
| Something that differs between Minecraft versions | `compat/`. See the next part |
| The icons of items, and the meteorite core | `tools/icons/`: change the letters there, each is one pixel, and run `python tools/icons/draw.py`. A few older icons have no drawing there; its README names them |
| The logos | Drawn by `python tools/icons/draw.py --logos`: `icon.png` for the mod, and `icon.png` in the folder of each modpack; they go on CurseForge by hand. `src/main/resources/skyseed.png` is the mod's icon at 256 pixels, for the list of mods in the game; `src/main/templates/META-INF/neoforge.mods.toml` names it |
| The modpacks | `Modpack-growyourownworld/` and `modpack-vanilla/`, with `modpack-tools/pack.py`; see `modpack-tools/README.md` |
| What GitHub builds, tests and publishes | `.github/workflows/build.yml` (the mod), `.github/workflows/modpack.yml` and `.github/workflows/modpack-updates.yml` |

**A new seed** needs all of these, each with the seed's name in it: the list in `ModItems`, `data/skyseed/skyseed/theme/`, `recipes/`,
`assets/skyseed/models/item/`, `assets/skyseed/textures/item/`, the name in every file in `assets/skyseed/lang/`,
`data/skyseed/tags/item/skyseeds.json`, four files in `data/skyseed/advancement/`, a place in the guide and a picture there. Tests
check most of it. Draw its icon in `tools/icons/`.

## Two Minecraft versions from one source

- `settings.gradle` lists the versions, 1.21.1 and 26.1.2. Stonecutter makes a copy of the source for each.
- Code for one version stands between comments such as `//? if >=26.1.2 {` and `//?}`. What belongs to the version that isn't active
  is commented out in the file, but it is real code.
- Keep such differences in `compat/` where possible: `Id`, `Ids`, `Lookup`, `Entities`, `Jigsaw` and `Players` hide them from the rest.
- Tests: `gametest/` runs only on 1.21.1, `gametest_26_1_2/` only on 26.1.2, `gametest_common/` on both. A test of a rule belongs in
  the last one. None of them is in the released jar, and neither is `islandcheck/`.
- What grows follows from the place, and `TestPlaces` keeps every test in its place. Once a week GitHub runs them on random islands
  (`.github/workflows/random-islands.yml`), and so do you before a pull request: see `CLAUDE.md`.
- `build.gradle` also makes files for one version only, such as the item definitions of 26.1.2.
- Each version has its own changelog: `CHANGELOG_1.21.1.md` and `CHANGELOG_26.1.md`.

## Every folder

| Folder | What is in it |
|---|---|
| `src/` | The mod |
| `src/main/java/` | The code, see [Every class](#every-class) |
| `src/main/resources/` | The data and pictures that ship with the mod |
| `src/main/templates/` | The mod's description for NeoForge: name, version, which mods it works with |
| `assets/skyseed/blockstates/`, `assets/skyseed/models/` | How our block and items look |
| `assets/skyseed/textures/` | Their pictures |
| `assets/skyseed/lang/` | Every text in the game |
| `assets/skyseed/patchouli_books/`, `data/skyseed/patchouli_books/` | The guide: its pages, and the book itself |
| `data/skyseed/` | Our own data; the next rows are in it |
| `data/skyseed/skyseed/` | The islands: `data/skyseed/skyseed/theme/`, and what other mods add to them in `data/skyseed/skyseed/theme_override/`. The finds are in `data/skyseed/skyseed/find/` |
| `data/skyseed/structure/` | The files of the buildings, written by our code |
| `data/skyseed/worldgen/` | Everything the game itself reads for making worlds and buildings: |
| `data/skyseed/worldgen/template_pool/` | which pieces a building is made of |
| `data/skyseed/worldgen/processor_list/` | changes to a piece while it is placed, such as worn bricks |
| `data/skyseed/worldgen/noise_settings/`, `data/skyseed/worldgen/world_preset/` | the empty worlds |
| `data/skyseed/worldgen/configured_feature/`, `data/skyseed/worldgen/placed_feature/`, `data/skyseed/neoforge/` | the central island of the End |
| `data/skyseed/advancement/` | Hidden advancements that open pages of the guide |
| `data/skyseed/loot_table/`, `data/skyseed/loot_modifiers/` | Loot of our own, and additions to the game's loot |
| `data/skyseed/tags/` | Groups of items and blocks, such as all seeds |
| `data/minecraft/`, `data/neoforge/` | The few files that change something of the game or NeoForge |
| `data/skyseed_islands/` | The empty test area of the island check; not in the released jar |
| `recipes/` | The recipes, for both versions |
| `tools/` | `tools/map.py`, which keeps this map up to date, and `tools/icons/`, which draws the icons and logos |
| `island-check/` | Grows real islands on a test server and makes a report and pictures |
| `Modpack-growyourownworld/`, `modpack-vanilla/` | The two modpacks: mod lists, settings, quests |
| `modpack-tools/` | Checks, builds and updates the modpacks |
| `docs/` | The files of an island field by field, which blocks of other mods grow where, and how to build, test and publish |
| `images/` | Pictures for the project pages and the plans |
| `gradle/`, `.github/` | The build tool, and what GitHub does by itself |

Plans and decisions are in the `.md` files at the top level; [PLANOFPLANS.md](PLANOFPLANS.md) says which plan holds what.

## Every class

In `src/main/java/dev/gemberkoekje/skyseed/`. Left out after the arrows, because nearly everything uses them: `Skyseed`, `Id`, `Ids` and
`Lookup`, and for the buildings `Built` and `StructureParts`. Tests use nearly everything, so they have no arrow.

<!-- classes: tools/map.py writes the names and what comes after the arrows, people write the sentences -->

### `/` — The start of the mod

- **LateSave** — Saves a setting that a key changes, a moment after the last press; it never stops the game if the file is busy.
- **Skyseed** — The mod's entry point: registers everything, and holds the mod's id and the log. → DevStructureGenerator, ModBlocks, ModChunkGenerators, ModCreativeTabs, ModDataComponents, ModEntities, ModFeatures, ModItems, ModLoot, ModRecipes, SkyseedClientConfig, SkyseedCommonConfig, SkyseedNetwork, SkyseedRegistries
- **SkyseedClientConfig** — A player's own settings: throw precisely or in an arc, and Skyblock as the first choice for a new world.
- **SkyseedCommonConfig** — The settings for the world: how often rare buildings come, how fast islands grow, whether they have finds, the guide for new players and wild meteors. → Ae2Compat

### `item/` — What the player holds

- **DebugSeedItem** — The seed for testing: left-click opens a menu, and then it grows exactly what was chosen. → DebugChoice, DebugForce, DebugTexts, IslandSeedEntity, IslandSeedItem, ModDataComponents, Players
- **IslandSeedItem** — Every normal seed: hold to wind up, release to throw. → IslandSeedEntity, Players, SkyseedClientConfig, ThrowSeedPayload
- **SkyseedGuide** — Makes the guide book: Modonomicon's, else Patchouli's, else a plain written book. → ModonomiconCompat, PatchouliCompat

### `entity/` — The seed in the air

- **IslandSeedEntity** — The thrown seed: decides which island grows, finds a place for it and starts it, or fizzles. → BridgeRoute, BuildingMemory, Course, DebugForce, ExploreThemes, Finds, FizzleRule, GenerationJob, IslandClearance, IslandDice, IslandGenerator, IslandGrowth, IslandPlacement, IslandPlan, IslandTheme, ModEntities, ModItems, PendingIsland, Players, RareStructure, SkyseedCommonConfig, SkyseedRegistries, SkyseedWorldData, Themes, TwinPlacer
- **StayUndisturbedGoal** — Keeps a fox on its log, a chicken on its scarecrow and a goat on its ledge until somebody disturbs it; then it is a wild one. → Entities, WaitingAnimals
- **WaitForFriendGoal** — Lets the cat or dog of a find sit and wait until somebody tames it.

### `network/` — Messages between the player's game and the server

- **ChooseDebugSeedPayload** — What was chosen in the menu of the debug seed. → DebugChoice
- **IslandGrowingPayload** — Tells the players nearby where an island grows, how far it is and what should fly around it. → GrowthLook, GrowthStage
- **SkyseedNetwork** — Registers the messages and handles what players send; the server decides. → ChooseDebugSeedPayload, DebugSeedItem, GrowingNow, IslandGrowingPayload, IslandSeedEntity, IslandSeedItem, ThrowSeedPayload, WhereItGrowsPayload, WhereReceived
- **ThrowSeedPayload** — A throw: which way of throwing, how long it was wound up, the target and the hand.
- **WhereItGrowsPayload** — The list of where everything grows, sent to a player who has JEI. → WhereItGrows

### `worldgen/` — Working out an island and growing it in the world

- **BridgePlanner** — Plans a bridge island: a narrow strip of land whose ground is that of the biome it is over, with lanterns and now and then a tree. → Bridge, Course, DebugForce, Decoration, DecorationPlanner, IslandGenerator, IslandPlan, IslandShape, IslandTheme, ShapeBuilder, TerrainBuffers
- **BridgeRoute** — Where a bridge begins and how far it gets: at the edge of the island it was thrown at, until something is in the way, and up or down to land. → Bridge, Course, IslandClearance
- **BuildingMemory** — What a world remembers of its rare buildings, so that the same one doesn't come twice in a row, and the choice of the next one. → RareStructure
- **BuildingSites** — Keeps an island's own plants out of its buildings, and its trees away from its finds. Takes away leaves that lose their wood. → IslandPlan, Jigsaw, PlacedFind
- **BuildingSpot** — Chooses where on its island a building stands: anywhere with enough dry and level ground. → Footprint, IslandPlan, JigsawConfig, TerrainBuffers
- **CaveCarver** — Hollows out caves in huge islands. → Caves, DecorationPlanner, GroundEntry
- **Company** — The small buildings that come along with a small one on a huge island: which, and how many at most. → BuildingMemory, BuildingSpot, IntRange, RareStructure
- **Course** — Which way a bridge runs, how far and how steep; kept with an island that is still growing.
- **CrashRecovery** — Finishes islands that were still growing when the server crashed. → BuildingMemory, Finds, FindSite, GenerationJob, IslandDice, IslandGenerator, IslandGrowth, IslandPlan, IslandTheme, PendingIsland, SkyseedWorldData, Themes
- **CustomTrees** — Trees built block by block, for kinds that the game won't plant on a fresh island, such as mangroves and ice spikes.
- **DebugForce** — What a debug seed forces: a rare building or none, a find or none, the waterfall of a Ladder island, a height, or a shape. Also holds how often rare buildings come, so an island comes out the same after a crash. → Course, IslandShape
- **DecorationPlanner** — Trees, ground plants, waterfalls at the rim and what hangs under the island. → CustomTrees, Decoration, GroundEntry, IslandClearance, IslandPlan, MissingContent, TreeEntry
- **FallenTrunk** — The bridge of an island that broke in two: the trunk of a tree that grows there, or a bar of its rock. → ShapedGround, TerrainBuffers, Variant
- **Footprint** — Where the buildings of an island stand: the boxes around all their pieces. → IslandPlan, Jigsaw
- **GenerationJob** — Puts one planned island into the world, a bit per tick: blocks, trees, buildings, what is in its finds, mobs, snow. → BlockEntities, BuildingSites, DecorationPlanner, Entities, FindGuests, FindSigns, Footprint, GrownIslands, GrowthLook, GrowthNews, GrowthStage, IslandClearance, IslandGrowingPayload, IslandPlan, Jigsaw, MissingContent, PathSurfacer, PendingIsland, PlacedFind, SkyseedCommonConfig, SkyseedWorldData, SleepingBags, Traps
- **Groundwork** — The ground under a building: level in the shape of the building, a slope that is gentlest at the entrance, and sometimes a broken bridge where the entrance is at the rim. → Footprint, IslandPlan, Jigsaw, JigsawConfig, TerrainBuffers
- **IslandClearance** — Tells whether there is room for a new island: blocks, players, islands that are still growing, and land where the thrower may not build. → Footprint, IslandGrowth, IslandPlacement, IslandPlan
- **IslandContents** — What there can be on an island, how likely and how much, without growing one: the same steps as `IslandGenerator`, on paper. → AnimalPack, BiomeOverride, BridgePlanner, CaveCarver, Caves, Decoration, GroundEntry, IntRange, IslandGenerator, IslandTheme, JigsawConfig, Lava, MeteoriteCoreBlock, MeteorPlacer, MobEntry, ModBlocks, OreEntry, OrePlanner, Palette, Pond, PondCarver, Shape, ShapeBuilder, TerrainBuffers, TreeBlocks, TreeEntry, Variant
- **IslandDice** — The dice of an island: the same ones for one place in one world, and quite other ones a few blocks away. Also the old dice, for islands that were growing during an update. → PendingIsland
- **IslandGenerator** — The heart of it: turns an island's file into a complete plan, step by step. → AnimalPack, BiomeOverride, BridgePlanner, BuildingMemory, BuildingSpot, CaveCarver, Company, DebugForce, DecorationPlanner, FallenTrunk, Footprint, GroundEntry, Groundwork, IntRange, IslandDice, IslandPlan, IslandShape, IslandTheme, JigsawConfig, Lava, MeteorPlacer, MissingContent, MobEntry, MobPlanner, OreDepth, OreEntry, OrePlanner, Palette, Pond, PondCarver, RareStructure, RockCasing, Scatter, ShaftPlanner, Shape, ShapeBuilder, SkyseedCommonConfig, TerrainBuffers, Underside, Variant
- **IslandGrowth** — Keeps all growing islands and gives each its turn every tick. → GenerationJob
- **IslandPlacement** — Tests one spot: would the island run into blocks or bury a player? → Footprint, IslandPlan
- **IslandPlan** — A finished plan: every block, tree, mob and building, not yet in the world. → IslandShape, Jigsaw, PlacedFind
- **MeteorPlacer** — A crater with a meteor of Applied Energistics 2 in it. → MeteoriteCoreBlock, ModBlocks
- **MissingContent** — Says once which blocks, mobs and trees in the island files this game doesn't have: a warning if the mod is there, otherwise only in the debug log.
- **MobPlanner** — Which mobs and animals an island gets, and where. → AnimalPack, IslandPlan, MissingContent, MobEntry, Pond
- **OrePlanner** — Ore veins through the inside of an island. Pockets and pools of oil and lava stay shut. → MissingContent, OreDepth, OreEntry
- **PendingIsland** — What has to be remembered to finish an island after a crash. → DebugForce, FindSite, IslandDice, IslandPlan, PlacedFind
- **PondCarver** — Ponds, rivers and lava lakes, with their banks and plants. → GroundEntry, Pond, RimNoise
- **RimNoise** — The irregular edge of an island or pond.
- **RockCasing** — Rock round a building in the ground, where the island is too thin, too low or too narrow for it. → Scatter, ShapeBuilder, TerrainBuffers
- **Scatter** — A block that is mixed into the surface, with its chance.
- **ShaftPlanner** — The ladder down through a Ladder island. → DebugForce, LadderShaft
- **ShapeBuilder** — The ground: outline, dome, layers and the drop-shaped underside, or the columns of a shape filled with the same layers. → IslandShape, Pond, PondCarver, RimNoise, Scatter, Shape, ShapedGround, TerrainBuffers
- **SkyseedVoidChunkGenerator** — Keeps the empty worlds empty: no natural buildings anywhere, and no plants or blocks of other mods in the overworld and Nether. The Nether keeps its sea of lava.
- **SkyseedWorldData** — What is saved per world: the start island, which players had the guide, islands that are still growing, and which finds and rare buildings came when. → BuildingMemory, DebugForce, FindMemory, FindSite, IslandDice, PendingIsland
- **StartIsland** — The first island of a world, built block by block so that nobody can get stuck.
- **TerrainBuffers** — The blocks and columns that the steps of the plan pass on to each other.
- **TreeBlocks** — Which blocks the game's own trees and plants are made of. → CustomTrees
- **TwinPlacer** — Grows the other half of a ruined portal in the other dimension, so that the two link. → DebugForce, GenerationJob, IslandClearance, IslandDice, IslandGenerator, IslandGrowth, IslandPlan, IslandTheme, PendingIsland
- **WildMobs** — Which monsters that the game itself brings in the Nether need more ground than a tiny or a normal island has. → SkyseedVoidChunkGenerator
- **WorldSetupEvents** — Places the start island when a world is made. → SkyseedWorldData, StartIsland

### `worldgen/find/` — Something small to find on every island

- **Find** — What the file of a find says: size, designs, versions, and the islands and mods it belongs with.
- **FindDesign** — The blocks of one design and who is in it, read from its building file. → PlacedFind
- **FindGuests** — Brings the animals, the trader or the armour stand that belong to a find. Whoever doesn't wait stays near. → Entities, PlacedFind, WaitingAnimals
- **FindMemory** — What a world remembers of its finds, and the chance of each that follows from it.
- **FindPlanner** — Looks for room for a find on, under or at the edge of a planned island and works it into the plan, away from buildings, ladders and other finds. → Find, FindDesign, FindGuests, FindSite, Footprint, IslandPlan, PlacedFind, Surroundings
- **Finds** — Start here: says whether a throw brings a find (one in three does) and picks it, or the one a debug seed asks for. → DebugForce, Find, FindMemory, FindPlanner, FindSite, IslandDice, IslandPlan, IslandTheme, SkyseedCommonConfig, SkyseedRegistries, SkyseedWorldData
- **FindSigns** — Writes on the signs of a find: the name of its animal, and a text that everybody reads in their own language. → PlacedFind
- **FindSite** — Which find stands where, in what version: enough to make it again after a crash.
- **PlacedFind** — A find in the plan: its blocks, its box, who belongs to it, and what has to be filled later. → FindSite
- **Surroundings** — The wood and stone a find is made of, after the biome and the ground.

### `worldgen/theme/` — The fields of an island's file, one record each

- **AnimalPack** — A group of animals for an Animal island or a rare building.
- **BiomeOverride** — What is different in some biomes, heights or dimensions. → GroundEntry, JigsawConfig, MobEntry, OreEntry, Pond, Shape, Variant
- **Bridge** — A strip of land instead of a round island: how long it is, and how often it gets wider.
- **Caves** — How many caves, how large, and how they open up. → IntRange
- **Decoration** — Trees, ground plants and what hangs underneath. → GroundEntry, MobEntry, TreeEntry
- **ExploreThemes** — Which island an Explore or Wild seed grows in which biome.
- **FizzleRule** — Biomes where a seed refuses to grow.
- **GroundEntry** — A plant or block on the ground, with its chance. → IntRange
- **IntRange** — A lowest and a highest number, and a random one in between.
- **IslandTheme** — The whole file of one island; brings all the others together. → AnimalPack, BiomeOverride, Bridge, Caves, FizzleRule, IntRange, JigsawConfig, LadderShaft, Lava, Meteor, MobEntry, OreEntry, Palette, Pond, RareStructure, Shape, Variant
- **JigsawConfig** — The building of an island: which pool, how many pieces, how much room, which side is its front, and what its layout has to be like. → Jigsaw
- **LadderShaft** — The ladder down: how deep, how large the landing is, and the chance of a waterfall instead.
- **Lava** — Extra lava: veins and lakes, by height. → IntRange, Pond
- **Meteor** — The size of a meteor and what its core gives. → IntRange
- **MobEntry** — A mob on the island: its chance and number. → IntRange
- **OreDepth** — Whether an ore sits anywhere or only deep down.
- **OreEntry** — One ore: chance, number of veins, size, depth. → IntRange, OreDepth
- **Palette** — The blocks an island is made of: surface, fill and core. → GroundEntry
- **Pond** — Water on the island: a pond or a river. → GroundEntry, MobEntry
- **RareStructure** — A rare building: which pool, how often, in which biomes, and which mods it needs. → AnimalPack, JigsawConfig
- **Shape** — Size and outline. → IntRange, Underside
- **ThemeOverride** — What another mod's file adds to an island. → AnimalPack, BiomeOverride, Caves, FizzleRule, IslandTheme, JigsawConfig, LadderShaft, Lava, MobEntry, OreEntry, Palette, Pond, RareStructure, Shape, Variant
- **Themes** — Finds an island's file by name and adds the overrides to it. → IslandTheme, SkyseedRegistries, ThemeOverride
- **TreeEntry** — A kind of tree: how many, and how far apart.
- **Underside** — The kinds of underside.
- **Variant** — One look of an island; each island rolls one, such as oak or birch. → Decoration

### `worldgen/structure/` — The code that builds the buildings

- **AeRuinsTemplates** — A gutted lab of Applied Energistics 2.
- **AncientCityTemplates** — The Ancient City.
- **AnimalTemplates** — The pens, stable, coop and aquarium of the Animal islands.
- **BastionCores** — Three of the large main buildings of the bastion: the treasury round its pit of lava, the foundry and the great gate. → BastionStyle
- **BastionRemnants** — Three of the small bastion ruins on Large Nether islands: a sunken head, the foot of a tower and a smithy. → BastionStyle
- **BastionRuins** — The oldest pieces of the bastion: its three small main buildings, its courtyard, and the rampart on Large Nether islands. → BastionStyle
- **BastionStyle** — What all pieces of the bastion share: its masonry, footings over the void, battlements, piglin faces and connectors. → PieceDraft
- **BastionTemplates** — The bastion: writes the files of its pieces and of the small ruins, and says how they fit together. → BastionCores, BastionRemnants, BastionRuins, BastionStyle, BastionTerraces, BastionTowers, BastionWalks, BastionWings, BastionYards
- **BastionTerraces** — The fourth large main building of the bastion: dwellings on three terraces. → BastionStyle
- **BastionTowers** — The four towers of the bastion, each a dead end. → BastionStyle
- **BastionWalks** — The five walks along the wall tops of the bastion, and the ledge where nothing else fits. → BastionStyle
- **BastionWings** — The four halls of the bastion: barracks, armoury, shrine and stores. → BastionStyle
- **BastionYards** — Five yards of the bastion over the void; the sixth is the old courtyard. → BastionStyle
- **Built** — A finished piece: its blocks, what is in them, and names of blocks from other mods.
- **BwgVillageTemplates** — The villages in the woods of Biomes We've Gone. Also holds `BwgVillageTemplates.Mat`, the kind of block that all villages describe their look with. → PathSurfacer, VillageHomes, VillageLandmarks, VillageLots, VillageShop
- **CatacombsTemplates** — A crypt with the Dead King of Iron's Spells.
- **CitadelTemplates** — The Mage's Sanctum, our own version of the Citadel of Iron's Spells.
- **CommonRuinsTemplates** — The small, common finds without other mods, such as a tool shed, a graveyard and a fishing camp.
- **CreateRuinsTemplates** — Windmill, watermill, train shed and drill rig, with Create.
- **DebugStreetTemplates** — Test pieces for streets that connect by themselves; can be picked in the debug menu. → PathSurfacer
- **DesertTempleTemplates** — The desert temple, buried under the sand.
- **DevStructureGenerator** — Has every building written to its file during development. → every *Templates class, StructureWriter
- **DragonTrophyTemplates** — The Dragon Monument, a place for the dragon egg. → ReturnPortalTemplates
- **DungeonComplexTemplates** — The sprawling dungeon: many rooms and corridors.
- **DungeonTemplates** — The single dungeon room, open or buried.
- **EndCityBridges** — The six kinds of bridge of the End City, and the balconies that come where no bridge fits. → EndCityStyle
- **EndCityCrowns** — The five roofs of the End City; the stair comes up in every one of them. → EndCityStyle
- **EndCityEnds** — What the bridges of the End City lead to: a house, a lighthouse, a garden, a balloon and a star globe. → EndCityBridges, EndCityStyle
- **EndCityHarbours** — The three ways from the main building of the End City to its ship. → EndCityBridges, EndCityStyle
- **EndCityHearts** — The four main buildings of the End City, which stand on the island. → EndCityStyle
- **EndCityShips** — The four ships of the End City, each with the chest that has the elytra. → EndCityStyle
- **EndCityStyle** — What all pieces of the End City share: purpur, chorus, the stair from floor to floor, and connectors. → PieceDraft
- **EndCityTemplates** — The End City: writes the files of its 35 pieces, and says how they fit together. → EndCityBridges, EndCityCrowns, EndCityEnds, EndCityHarbours, EndCityHearts, EndCityShips, EndCityTiers
- **EndCityTiers** — The five floors of the tower of the End City. Any of them fits on any other. → EndCityStyle
- **FarmersRuinsTemplates** — An overgrown cook's homestead, with Farmer's Delight.
- **FindTemplates** — What there is to find on an island: a camp, a cart, a well and so on.
- **ForestFindTemplates** — The finds of the forest: swing, tree stump, hut in a tree, den of branches, fox on its log. Trees of their own, with living leaves. → FindTemplates, HomelyFindTemplates, LivingFindTemplates, QuietFindTemplates, StuckTools
- **FrozenWarrenTemplates** — The Frozen Warren, our own version of the Ice Spider Den of Iron's Spells.
- **GrandChapelTemplates** — The large Ruined Chapel of the huge islands, with three looks for each of four parts. → LookWriter
- **GrandDepotTemplates** — The large Sky-Freight Depot of the huge islands, with a train, a crane and a lift that works, with Create and Immersive Engineering. → LookWriter, MixedBuild
- **GrandDistilleryTemplates** — The large Distillery of the huge islands, a still one can walk through, with a water wheel that lights lamps, with Immersive Engineering and Iron's Spells. → LookWriter, MixedBuild, Round
- **GrandFarmTemplates** — The large Essence Farm of the huge islands, with a windmill and a harvester that work, with Create and Mystical Agriculture. → LookWriter, MixedBuild
- **GrandSubstationTemplates** — The large Substation of the huge islands, a round power hall with a windmill that feeds lamps and crystals, with Immersive Engineering and Applied Energistics 2. → LookWriter, MixedBuild, Round
- **GrandWorkshopTemplates** — The large Magitech Workshop of the huge islands, with water wheels and a tower top that turns, with Create and Iron's Spells. → LookWriter, MixedBuild
- **HamletTemplates** — The cottages of a Hamlet.
- **HomelyFindTemplates** — The finds that look as if somebody lives nearby: firewood, a signpost, decorated pots, the grave of a pet and a kite in a pole. → FindTemplates
- **IeRuinsTemplates** — A factory and a fallen power line, with Immersive Engineering.
- **IronsRuinsTemplates** — Wizard's hut, wizard's tower and cursed obelisk, with Iron's Spells.
- **JungleTempleTemplates** — The jungle temple. → StructureWriter
- **LivingFindTemplates** — The finds with somebody at home: a cat, a dog, a trader, bees and an armour stand. → FindTemplates, WaitingAnimals
- **LookWriter** — Writes a large building as a core and the looks of its parts, and checks that they fit into each other.
- **MeadowFindTemplates** — The finds of the meadow: hay bales, scarecrow in its field, row of beehives, shepherd with one coloured sheep, sunflower maze (drawn in letters). → FindTemplates, LivingFindTemplates, QuietFindTemplates
- **MineshaftTemplates** — The abandoned mineshaft, in oak and in dark oak.
- **MixedBuild** — Holds a large building while its class writes it: blocks of the game and of mods, what is in them, the glue of Create, the wires of Immersive Engineering, worn signs, and the room that something needs to turn.
- **MultiModRuinsTemplates** — The rarest finds, each of which needs two mods.
- **MysticalRuinsTemplates** — An abandoned essence plot, with Mystical Agriculture.
- **NetherFortressBlazeRooms** — What is left of a fortress on the Large Nether islands: a throne, half a tower and a kiln. → NetherFortressKeeps, NetherFortressStyle
- **NetherFortressBridges** — The ten kinds of bridge of the Nether fortress, with what is left of their pillars. → NetherFortressStyle
- **NetherFortressEnds** — What is at the end of a fortress bridge: six things, from a chapel to a lava well. → NetherFortressBridges, NetherFortressStyle
- **NetherFortressGuardroom** — The seventh end of a fortress bridge: a skull of bone with a spawner for Wither Skeletons, and a gate too low for them. → NetherFortressBridges, NetherFortressStyle
- **NetherFortressKeeps** — The great tower, the long hall and the high bridge: main buildings of the Nether fortress. → NetherFortressStyle
- **NetherFortressStyle** — What all pieces of the Nether fortress share: old brick, broken pillars, lamps, thrones and connectors. → PieceDraft
- **NetherFortressTemplates** — The Nether fortress: writes the files of all its pieces, and holds the oldest main building and blaze room. → NetherFortressBlazeRooms, NetherFortressBridges, NetherFortressEnds, NetherFortressGuardroom, NetherFortressKeeps, NetherFortressStyle
- **OceanMonumentTemplates** — The ocean monument, in two sizes.
- **OutpostTemplates** — The pillager outpost and its camp. → StructureWriter
- **PastimeFindTemplates** — The finds of what somebody was doing for fun: a picnic, a telescope, a board game, a music corner and a job half done. → FindTemplates
- **PathSurfacer** — Turns the marked streets of a building into roads on land and bridges over the void, and puts supports under floors. → Footprint
- **PieceDraft** — A piece of a building while it is being made: sets blocks, and joins up its fences, walls and panes at the end.
- **PiglinTradingPostTemplates** — The market hall of the piglins. → BastionStyle
- **PortalChamberTemplates** — The End portal temple.
- **QuietFindTemplates** — The finds where nobody is any more: a fallen column, half a wall, a seesaw and a rope ladder over the edge. → FindTemplates
- **RareStructureTemplates** — Igloo, abandoned cottage, ocean ruin and impaled boat.
- **ReturnPortalTemplates** — The shrine with the way home from the End.
- **RockyFindTemplates** — The finds of the rocks: mine cart on ten blocks of rail, boulder with a drawing, balanced stone, goat on a ledge, rack of pickaxes. → FindTemplates, ForestFindTemplates, LivingFindTemplates
- **Round** — The middle of something round: how far and in which direction the cells round it lie.
- **RuinedPortalTemplates** — The ruined Nether portal.
- **SecondDesignTemplates** — The second design of the small buildings that come most: a bell tower, a gate, standing stones, a fountain and a mushroom house. The pyramid is in DesertTempleTemplates.
- **StructureParts** — Shared parts for all buildings: the anchor, connections, chests, spawners and roofs. → StructureWriter
- **StructureWriter** — Writes a building as a file that the game can read.
- **TradePostTemplates** — The Trade Post, a small village with streets, in four styles. The Village Center grows from the same pieces. → BwgVillageTemplates, PathSurfacer, VillageLandmarks, VillageLots, VillageShop
- **TrailRuinsTemplates** — The half dug out trail ruins.
- **Traps** — Puts back trap parts, such as tripwire, after the building stands. Coloured wool marks their places.
- **TrialChamberHalls** — The three great halls of the trial chamber, each for its own island and a lower one for Huge Badlands. → TrialChamberStyle
- **TrialChamberRooms** — The rooms, corners, cellars and ways in round the great hall of a trial chamber. → TrialChamberStyle
- **TrialChamberStyle** — The materials of the trial chamber and the small things all its pieces share: pillars, lamps, doorways.
- **TrialChamberTemplates** — The trial chamber: writes the files of its halls and rooms. → TrialChamberHalls, TrialChamberRooms
- **VillageCenterTemplates** — The old Village Center, a square with four halls. No island uses it any more, see TradePostTemplates.
- **VillageHomes** — The four plain homes of a village. → BwgVillageTemplates, VillageLandmarks, VillageShop
- **VillageLandmarks** — The two large buildings of a village: forge and great hall. → BwgVillageTemplates, VillageShop
- **VillageLots** — The open places of a village: square, green, garden and the end of a street. → BwgVillageTemplates
- **VillageShop** — One shop house for every trade. Its `VillageShop.Skin` is the look of a village; the homes use it too. → BwgVillageTemplates
- **WarBarrowTemplates** — The War Barrow, our own version of the Ancient Battleground of Iron's Spells.
- **WitchHutTemplates** — The witch hut. → StructureWriter
- **WitherArenaTemplates** — The arena for fighting the Wither.
- **WoodlandMansionTemplates** — The woodland mansion: a core and its wings.

### `worldgen/feature/` — Our own piece of the game's world generation

- **CentralEndIslandFeature** — Puts the central island back into the empty End.

### `event/` — Reacts to what happens in the game

- **PlayerEvents** — A player's first time in a world: the guide and a place on the start island. Also opens pages of the guide. → GrownIslands, ModonomiconCompat, Players, SkyseedCommands, SkyseedCommonConfig, SkyseedGuide, SkyseedWorldData
- **StuckTools** — An axe that sticks in the wood, or a pickaxe on its rack, falls out when the block below it goes. → Entities
- **TotemShrineEvents** — Lifts Quark's Totem of Holding out of the void after a fatal fall, and builds a small shrine for it. Who dies on an island finds it there. → Entities, SkyseedWorldData
- **WaitingAnimals** — Tells the animals of a find to wait, and one that can't be tamed to stay, again every time they are loaded. → Entities, StayUndisturbedGoal, WaitForFriendGoal

### `registry/` — Makes our things known to the game

- **ModBlocks** — The one block of our own. → MeteoriteCoreBlock
- **ModChunkGenerators** — The generator of the empty worlds. → SkyseedVoidChunkGenerator
- **ModCreativeTabs** — The tab with all seeds in creative mode. → ModItems, SkyseedGuide
- **ModDataComponents** — What an item remembers: the choice in a debug seed. → DebugChoice
- **ModEntities** — The thrown seed. → IslandSeedEntity
- **ModFeatures** — The central End island. → CentralEndIslandFeature
- **ModItems** — The list of all seeds, the debug seed and the parts for the End portal. A new seed starts here. → Ae2Compat, DebugSeedItem, IslandSeedItem, ThemeScanner
- **ModLoot** — The kind of loot change we use. → AddDropModifier
- **ModRecipes** — The recipe for the guide. → GuideRecipe
- **SkyseedRegistries** — Makes the game read the files of the islands, of the overrides and of the finds. → Find, IslandTheme, ThemeOverride
- **ThemeScanner** — Reads our islands' files straight from the jar, for the debug menu and for the old debug seeds in existing worlds.

### `block/` — Our own block

- **MeteoriteCoreBlock** — The core of a meteor, which gives the presses of Applied Energistics 2.

### `recipe/` — Recipes that need code

- **GuideRecipe** — Any seed becomes the guide. → ModItems, ModRecipes, SkyseedGuide

### `loot/` — Changes to the game's loot

- **AddDropModifier** — Adds an item to a chest or drop, with a chance.

### `client/` — Only in the player's game

- **DebugSeedScreen** — The screen of the debug seed's menu. → ChooseDebugSeedPayload, DebugChoice, DebugIslands, DebugMenu, DebugMenuView, DebugSeedItem, DebugTexts, ScreenCanvas
- **GrowingIslands** — Draws the particles around a growing island, on the player's side, until its last building is there. → GrowingNow, GrowthStage, IslandGrowingPayload
- **ScreenCanvas** — Draws that menu on the screen. → Canvas, ModItems
- **SkyseedClient** — The part of the entry point that only a player's game has: the settings screen. → SkyseedCommonConfig
- **SkyseedClientEvents** — Sets up what a player sees, the keys, and Skyblock as the first choice for a new world. → DebugSeedItem, DebugSeedScreen, LateSave, ModEntities, SkyseedClientConfig, SkyseedKeyMappings, WhereItGrows, WhereReceived
- **SkyseedKeyMappings** — The key that switches between ways of throwing. → SkyseedGuide

### `debugmenu/` — The menu of the debug seed, without a screen, so that tests can use it too

- **Canvas** — What the menu draws on: a screen, or a sheet in a test.
- **DebugChoice** — What was chosen; kept on the item. → DebugForce, DebugIslands, Finds, HeightBand, IslandShape, IslandTheme, RareStructure, Themes
- **DebugIslands** — Every island with its sizes, biomes, rare buildings and heights, read from the islands' files. → BiomeOverride, DebugChoice, DebugTexts, Find, Finds, HeightBand, IslandGenerator, IslandShape, IslandTheme, Pond, RareStructure, ThemeOverride, ThemeScanner
- **DebugMenu** — What is chosen, what the lists show and what a click does. → DebugChoice, DebugIslands, DebugTexts, IslandShape
- **DebugMenuView** — Where everything stands and what it looks like. → Canvas, DebugMenu, DebugTexts
- **DebugTexts** — The names and sentences in the menu. → DebugChoice, DebugIslands, DebugMenu
- **HeightBand** — A height from which an island is different. → BiomeOverride

### `command/` — Commands

- **SkyseedCommands** — `/emptynether` and `/emptyend`: empty the Nether or End of a world from before those were empty. → Players

### `compat/` — Differences between Minecraft versions, and optional mods

- **Ae2Compat** — Tells whether Applied Energistics 2 is there.
- **BlockEntities** — Fills what a block holds, such as the loot of a chest.
- **Entities** — Making and placing mobs.
- **Id** — A name such as `minecraft:stone`, kept as text.
- **Ids** — Turns names into the game's own kind of name, and back.
- **Jigsaw** — Puts a building together from its pieces, again if the layout isn't what its island asks for (`Jigsaw.Layout`), and places it.
- **Lookup** — Finds blocks, items, biomes and the like by name.
- **Loot** — Reads a loot table as text, for a block, a mob or by name, and knows a mob's spawn egg.
- **ModonomiconCompat** — Everything that touches the guide mod Modonomicon.
- **PatchouliCompat** — Everything that touches the guide mod Patchouli.
- **Players** — Messages to players.
- **SleepingBags** — Lays out a real sleeping bag with its backpack, with Sophisticated Backpacks.

### `where/` — Which island gives which item, for JEI

- **Drops** — What a block or a mob gives, how likely and how many, read from the loot tables. → IslandContents, Loot
- **Odds** — A chance the way people say it, such as 9 in 10.
- **WhereFinder** — Goes past every seed, biome and height, and says in as few rows as it can where each item comes from. → DebugSeedItem, Drops, ExploreThemes, IslandContents, IslandSeedItem, IslandTheme, Themes, WhereItGrows
- **WhereItGrows** — The list itself: rows for items and pages for seeds, and how it travels. → IslandContents, Odds
- **WhereReceived** — The list as the player's game got it. → WhereItGrows
- **WhereSync** — Works the list out once, keeps it until a reload, and sends it to players with JEI. → WhereFinder, WhereItGrows, WhereItGrowsPayload
- **WhereText** — The words on the pages: height, biome, chance and amount. → IslandContents, Odds, WhereItGrows
- **WhereView** — Where everything stands on the pages, without JEI, so that tests can measure it. → Canvas

### `jei/` — The two pages in JEI; only loaded if JEI is there

- **ItemCategory** — JEI's page "Grows on an Island": from which seed an item comes. → ModItems, ScreenCanvas, WhereItGrows, WhereText, WhereView
- **SeedCategory** — JEI's page "What Grows from It": everything on the islands of a seed. → ModItems, ScreenCanvas, WhereItGrows, WhereText, WhereView
- **SkyseedJeiPlugin** — Tells JEI about the two pages, and again when the list comes from the server. → ItemCategory, SeedCategory, WhereItGrows, WhereReceived

### `islandcheck/` — Development only: the island check

- **IslandExport** — Grows islands on the test server and writes down every block, mob and bed; `island-check/check.py` reads that. → DebugForce, Entities, FindMemory, Finds, GenerationJob, IslandGenerator, IslandPlan, IslandShape, IslandTheme, PlacedFind, RareStructure, Themes

### `gametest_common/` — Tests for both versions

- **BastionRules** — The bastion: every layout is whole, the treasure is where it belongs, the lava stays in its place, and you can walk everywhere and out again.
- **BiomeLookRules** — the biome decides what an island looks like: what it must have there and what not, and that a tide pool keeps its water.
- **BridgeRules** — The bridge islands: their direction, their ground, where they begin and end, and that one can walk them.
- **BuildingMemoryRules** — That the same rare building doesn't come twice in a row, and that the memory is saved.
- **CaveIslandRules** — what a Wild Skyseed grows in a cave biome or a swamp: the right look, the same ores as elsewhere at that height, and nothing that skips a step.
- **DebugMenuRules** — The debug seed and its menu.
- **DiceRules** — What comes by chance: whether neighbouring islands differ, how often there is something to find, and how often water over water.
- **EndCityRules** — The End City: every layout is whole, any floor fits on any other, every ship has its elytra, and you can walk everywhere and out again.
- **FindRules** — The finds and the chance of a building: where they come, what is in them, and that they survive a crash. Every find gets two tests by itself.
- **ForestFindRules** — Tests the forest finds: the way into the hut, the leaves, the mushrooms, the fox, the axe and the sign.
- **GroundRules** — The ground fits every building, you can walk up to it, its entrance is where its theme says, and a broken bridge only starts at the rim.
- **GrowingRules** — How long an island grows, what flies around it, and that its picture in the guide opens.
- **GuideRules** — The guide as Modonomicon sees it.
- **HomelyFindRules** — Those finds on grown islands: signs that fit in every language, a path in sand and snow, the right name on a grave, food in one pot, and a kite one can see and fetch.
- **JigsawBuilding** — What the tests ask of every building that is put together from pieces: no gaps between the blocks in its files, a whole layout, the room it asks for, and a walk over islands that really grew.
- **LargeBuildingRules** — The large buildings of the huge islands: every look holds together, every floor can be reached, water stays in, machines run, signs can be read, and they stand well on their island.
- **LiquidRules** — Water, oil and lava stay where they belong: no pocket is open to a side, and a waterfall runs down the side of its island.
- **LivingFindRules** — Who belongs to a find: whether the animals wait, the trader keeps his llama, the hives have bees and the armour stands wear what they should.
- **MeadowFindRules** — Tests the meadow finds: the way into a maze and up its lookout, the chicken, the field, the bees, the sheep and the cart.
- **NetherFortressRules** — The Nether fortress: every layout is whole and asks for its own room, you can walk everywhere and out again, and Wither Skeletons come in the guard room and stay there.
- **PastimeFindRules** — The finds one can do something with: a walk past the note blocks plays the tune, and a board game can be finished with what is in its barrel.
- **QuietFindRules** — Those finds on grown islands: what lies under the moss, the missing stones of a wall, who sits on the seesaw, and a ladder one can climb down and up again.
- **RockyFindRules** — The cart stands on its rails, the goat stays on its ledge until there is wheat, and the pickaxes can be taken.
- **SecondDesignRules** — The buildings with two designs: both have the same loot and come equally often.
- **SettingRules** — Tests of the settings, and of the texts in every language.
- **ShapeRules** — The shapes of islands: one whole piece, no trees at the edge, no water that runs off, as much ground, rock and ore as an ordinary one, how often they come, and what comes back after a crash.
- **Sheet** — A sheet to draw the menu on without a game.
- **SmallIslandRules** — Tiny and normal islands in the Nether are less dangerous, in what comes with them and in what comes by itself.
- **SpotRules** — Where buildings stand on their island.
- **TestPlaces** — Gives every test its own fixed place in the world, so each run grows the same islands; `-PtestStart=random` grows others.
- **TotemRules** — Where your things are after you died: on a deep island they stay with you, after a fall they come up in their shrine.
- **TrialChamberRules** — The trial chamber: every layout is whole, it lies in the rock, and you can walk in, everywhere and out again.
- **Walk** — Walks a player's box from the open air into a building, cell by cell, and says where there is no way back. Or a mob's box, to see where it can get to. It also knows the openings beside the void.
- **WhereRules** — What JEI says about where things grow is what really grows, and it fits on the page.
- **WorldRules** — What an island may do to the world around it, and rules that go for every island and building.

### `gametest/` — Tests on 1.21.1

- **IslandCheck** — Starts the island check on 1.21.1.
- **ModDataTests** — Whether what our files say about other mods is right.
- **SkyseedGameTests** — The large suite: islands, buildings, seeds, recipes, loot, and the stored results of a few islands.
- **StructureFileTests** — Whether the files of the buildings still match their code.
- **WorldRulesTests** — Starts the tests for both versions on 1.21.1.

### `gametest_26_1_2/` — Tests on 26.1.2

- **SkyseedTest** — One test, in the form that 26.1.2 wants.
- **SkyseedTests** — The large suite of 26.1.2; also starts the tests for both versions there.

### `worldgen/shape/` — The shapes an island can have, worked out without anything of Minecraft

- **BrokenInTwo** — Two halves with a crack between them, one of them sunk; also looks for the best place of the bridge. → Form, Grid, ShapedGround
- **Crescent** — A round bay with two horns. → Form
- **Form** — What every shape has to say: which columns have ground, how high it is and how far the rock reaches down. → Grid, ShapedGround
- **Grid** — The columns of one island seen from above: clears loose bits and measures how far each column is from an edge.
- **HangingPoints** — A thin island with long points of rock below it. The only one that may hold a pond. → Form, Grid
- **IslandShape** — The list of shapes, with how often each one comes. A new shape starts here. → BrokenInTwo, Crescent, Form, HangingPoints, Ring, Spiral, Terraces
- **Ring** — A hole in the middle. → Form
- **ShapedGround** — Turns a shape into columns of rock, with as much ground and rock as the ordinary island had. → Form, Grid, IslandShape
- **Spiral** — A path that winds up to the top. → Form
- **Terraces** — Steps of two blocks, with a strip where one can walk up. → Form

### `growing/` — What players see and remember of an island that grows

- **GrowingNow** — The islands that are growing near this player, as far as the player's game knows. → GrowthStage, IslandGrowingPayload
- **GrownIslands** — Remembers which islands a player has seen grow, in the `grown_` advancements, and `first_island` for any of them and `first_huge_island` for any huge one. The guide shows a picture only after that, and quests wait for it. → GrowthNews, ModItems
- **GrowthLook** — What flies around an island while it grows, by the words in its name.
- **GrowthNews** — Sends news of a growing island to the players near enough to see it. → IslandGrowingPayload
- **GrowthStage** — How far an island is: ground, waiting for its buildings, done.

<!-- end of classes -->

## Every building

The folder in `data/skyseed/structure/`, the class that makes it, and where it grows. The last rows are buildings of other mods,
placed as they are. What there is to find, in `data/skyseed/structure/find/`, isn't a building and has no row here.

<!-- buildings: written by tools/map.py, don't change it by hand -->

| Building | Made by | Its own island | A rare find on | Only with |
|---|---|---|---|---|
| abandoned | RareStructureTemplates | – | hamlet, piglin_trading_post | – |
| ae2_lab | AeRuinsTemplates | – | ancient (all sizes), rocky (all sizes) | ae2 |
| ancient_city | AncientCityTemplates | – | huge_ancient | – |
| animal | AnimalTemplates | aquarium, pasture, poultry, stable, wool_farm | – | – |
| bandit_camp | CommonRuinsTemplates | – | badlands (all sizes) | – |
| bastion | BastionTemplates | bastion | nether_forest_large, nether_rocky_large, nether_soul_large | – |
| cairn | CommonRuinsTemplates, SecondDesignTemplates | – | ancient (all sizes), rocky (all sizes) | – |
| catacombs | CatacombsTemplates | – | huge_ancient | – |
| citadel | CitadelTemplates | – | huge_rocky | – |
| collapsed_cabin | CommonRuinsTemplates | – | frozen (all sizes) | – |
| cook_homestead | FarmersRuinsTemplates | – | forest (all sizes), meadow (all sizes) | farmersdelight |
| cursed_obelisk | IronsRuinsTemplates | – | ancient (all sizes), badlands (all sizes) | irons_spellbooks |
| debug_streets | DebugStreetTemplates | debug_streets | – | – |
| desert_temple | DesertTempleTemplates | desert_temple | badlands (all sizes), desert (all sizes) | – |
| distillery | GrandDistilleryTemplates, MultiModRuinsTemplates | – | badlands (all sizes), huge_desert | immersiveengineering and irons_spellbooks |
| dragon_trophy | DragonTrophyTemplates | dragon_trophy | – | – |
| drill_rig | CreateRuinsTemplates | – | badlands (all sizes), desert (all sizes) | create |
| dungeon | DungeonTemplates | dungeon | ancient_large, frozen_large, lush_large, mushroom_large, rocky_large | – |
| dungeon_complex | DungeonComplexTemplates | dungeon_large | huge_mushroom, huge_rocky | – |
| end_city | EndCityTemplates | end_city | – | – |
| end_portal | PortalChamberTemplates | end_portal | – | – |
| essence_farm | GrandFarmTemplates, MultiModRuinsTemplates | – | huge_forest, meadow (all sizes) | create and mysticalagriculture |
| evoker_cell | RareStructureTemplates | – | forest, meadow, meadow_large | – |
| farmstead | CommonRuinsTemplates | – | meadow (all sizes) | – |
| fishing_camp | CommonRuinsTemplates | – | aquatic (all sizes) | – |
| fossil_dig | CommonRuinsTemplates | – | badlands (all sizes), desert (all sizes) | – |
| freight_depot | GrandDepotTemplates, MultiModRuinsTemplates | – | huge_badlands, rocky (all sizes) | create and immersiveengineering |
| frozen_warren | FrozenWarrenTemplates | – | huge_frozen | – |
| graveyard | CommonRuinsTemplates | – | forest (all sizes) | – |
| hamlet | HamletTemplates | hamlet | – | – |
| hunters_blind | CommonRuinsTemplates | – | forest (all sizes) | – |
| ie_factory | IeRuinsTemplates | – | badlands (all sizes), rocky (all sizes) | immersiveengineering |
| igloo | RareStructureTemplates | – | frozen (all sizes) | – |
| impaled_boat | RareStructureTemplates | – | aquatic_large, frozen_large, huge_frozen | – |
| inferium_plot | MysticalRuinsTemplates | – | hamlet, meadow (all sizes) | mysticalagriculture |
| jungle_temple | JungleTempleTemplates | jungle_temple | forest_large, huge_lush, lush_large | – |
| magitech_workshop | GrandWorkshopTemplates, MultiModRuinsTemplates | – | huge_ancient, rocky (all sizes) | create and irons_spellbooks |
| mine_head | CommonRuinsTemplates | – | rocky (all sizes) | – |
| mineshaft | MineshaftTemplates | – | huge_lush, huge_rocky | – |
| mineshaft_mesa | MineshaftTemplates | – | huge_badlands | – |
| nether_fortress | NetherFortressTemplates | nether_fortress | nether_basalt_large, nether_forest_large, nether_lava_large, nether_rocky_large, nether_soul_large | – |
| ocean_monument | OceanMonumentTemplates | ocean_monument | aquatic_large, huge_aquatic | – |
| ocean_ruin | RareStructureTemplates | – | aquatic, huge_aquatic | – |
| outpost | OutpostTemplates | outpost | badlands_large, huge_meadow, meadow_large, trade_post | – |
| overgrown_well | CommonRuinsTemplates, SecondDesignTemplates | – | lush (all sizes), mushroom (all sizes) | – |
| piglin_trading_post | PiglinTradingPostTemplates | piglin_trading_post | – | – |
| powerline | IeRuinsTemplates | – | desert (all sizes), meadow (all sizes) | immersiveengineering |
| prospectors_camp | CommonRuinsTemplates | – | desert (all sizes) | – |
| return_portal | ReturnPortalTemplates | return_portal | – | – |
| ruined_chapel | GrandChapelTemplates, RareStructureTemplates, SecondDesignTemplates | – | lush (all sizes), meadow (all sizes), mushroom (all sizes), rocky (all sizes) | – |
| ruined_portal | RuinedPortalTemplates | ruined_portal | ancient_large, badlands_large, desert_large, forest_large, frozen_large, lush_large, meadow_large, mushroom_large, rocky_large | – |
| substation | GrandSubstationTemplates, MultiModRuinsTemplates | – | huge_frozen, rocky (all sizes) | immersiveengineering and ae2 |
| tool_shed | CommonRuinsTemplates | – | meadow (all sizes) | – |
| trade_post | TradePostTemplates | hamlet, trade_post, village_center | – | – |
| trade_post_desert | TradePostTemplates | hamlet, trade_post, village_center | – | – |
| trade_post_savanna | TradePostTemplates | hamlet, trade_post, village_center | – | – |
| trade_post_spruce | TradePostTemplates | hamlet, trade_post, village_center | – | – |
| trail_ruins | SecondDesignTemplates, TrailRuinsTemplates | – | ancient_large, huge_ancient, badlands_large, explore, forest, frozen_large, lush, lush_large, meadow_large, mushroom_large, rocky | – |
| train_shed | CreateRuinsTemplates | – | rocky (all sizes) | create |
| trial_chamber | TrialChamberTemplates | trial_chamber | huge_badlands | – |
| vault_cell | RareStructureTemplates | – | ancient, huge_ancient | – |
| village_center | VillageCenterTemplates | none, not in use | – | – |
| village_forgotten | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| village_pumpkin_patch | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| village_red_rock | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| village_salem | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| village_skyris | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| village_swamp | BwgVillageTemplates | hamlet, trade_post, village_center | – | biomeswevegone |
| war_barrow | WarBarrowTemplates | – | huge_badlands | – |
| watermill | CreateRuinsTemplates | – | aquatic (all sizes) | create |
| windmill | CreateRuinsTemplates | – | hamlet, meadow (all sizes) | create |
| witch_hut | SecondDesignTemplates, WitchHutTemplates | witch_hut | aquatic_large, forest_large, mushroom (all sizes) | – |
| wither_arena | WitherArenaTemplates | wither_arena | – | – |
| wizard_hut | IronsRuinsTemplates | – | forest (all sizes), meadow (all sizes) | irons_spellbooks |
| wizard_tower | IronsRuinsTemplates | – | ancient (all sizes), rocky (all sizes) | irons_spellbooks |
| woodland_mansion | WoodlandMansionTemplates | woodland_mansion | huge_forest | – |
| biomeswevegone:bog_trial | the other mod | trial_chamber | – | biomeswevegone |
| irons_spellbooks:evoker_fort | the other mod | – | huge_forest | irons_spellbooks |
| irons_spellbooks:impaled_icebreaker_pool | the other mod | – | huge_aquatic | irons_spellbooks |
| irons_spellbooks:mangrove_hut_pool | the other mod | – | lush_large | irons_spellbooks |
| irons_spellbooks:mountain_tower_pool | the other mod | – | huge_rocky | irons_spellbooks |
| irons_spellbooks:pyromancer_tower | the other mod | – | huge_desert | irons_spellbooks |
| aspen_manor | the other mod | woodland_mansion | – | biomeswevegone |
| prairie_house | the other mod | hamlet | – | biomeswevegone |

<!-- end of buildings -->
