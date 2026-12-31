# Skyseed

A **terraforming skyblock** mod for **Minecraft 1.21.1 and 26.1.2 / NeoForge** (one codebase, built for both via Stonecutter). Craft a *Skyseed*, throw it into open air, and ~2 seconds later a procedurally generated, themed sky island germinates where it comes to rest. Progression is driven by **exploration + crafting**, not block-condensing.

> This README is the consolidated project plan: architecture, data model, decisions, and current status. The full version history is in **[CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md)**; the **26.1.2** build (which compiles, builds, and passes its own gametest suite) has its own **[CHANGELOG_26.1.md](CHANGELOG_26.1.md)**. Open work across the repo is tracked in one prioritized backlog, **[PLANOFPLANS.md](PLANOFPLANS.md)**, which indexes the remaining plan docs (`REFACTORPLAN.md`, `plannednotes.md`, and the modpack's `Modpack-growyourownworld/*PLAN.md`); every per-chapter and per-feature plan — including the 26.1.2 gametest harness, the recipe generator, and the Modonomicon guide — was retired into the changelogs once shipped.

---

## Concept

You start on a small, hand-authored sky island. Crafting produces a **Skyseed**, a throwable item. Thrown into the void, it arms briefly, then *germinates*: particles, a sound, and a new island grows in over the next ticks. The loop:

> craft a Skyseed → throw it → a new themed island appears → harvest new resources → craft the next, pricier Skyseed.

Different recipes produce Skyseeds of different **themes** (forest, rocky, …) and sizes. Exploration *and* crafting are both progression currency.

### Design pillars

1. **Themed, never identical.** Every island is rolled within its theme — irregular silhouette, varied decoration, clustered ores. No pasted blobs.
2. **Curated start, procedural everything-after.** The first island is authored block-by-block so a player can never soft-lock on turn one. Everything after is generated.
3. **Adding content is data, not code.** A new theme, recipe, ore, or biome flavor is JSON. Zero Java changes to extend the game.

---

## Status

**Version 0.230.0** — see [CHANGELOG_1.21.1.md](CHANGELOG_1.21.1.md). **All three dimension chapters are built end to end.** The **overworld** (every island type + its Large variant, villages, animal farms, the loot/encounter structure islands, both grand structures, the rare surprises); the **Nether** (overworld seeds adapt or fizzle across the portal, five full-size native seeds + Large variants, all four Nether structures — the Fortress + blaze room, the Bastion Remnant, the Piglin Trading Post, the Wither Arena — and ruined-portal twins); and the **End** (a void End reached by an Eye-of-Ender portal bootstrap, End-native seeds, biome gating, the dragon-trophy capstone, and a full vanilla-style **End City** jigsaw). On top of those: a **Huge island tier** (bigger landmasses / archipelagos with internal cave systems and rare interior structures) and villages that assemble as varied **street villages** through deep jigsaw use. What exists today:

| Area | Built |
|---|---|
| Core loop | Throwable charge-to-launch seed → arm timer → germinate → tick-budgeted grow-in |
| Themes (seeds) | All 10 planned island types — **Forest**, **Rocky**, **Desert**, **Mushroom**, **Frozen**, **Meadow**, **Badlands**, **Ancient**, **Lush**, **Aquatic** — each with a **Large variant** (`*_large`): a bigger, pricier island with a thematic twist (Rocky → emerald mountain, Aquatic → deep lake, Desert → oasis, Frozen → frozen lake, Badlands → towering mesa, …) (`skyseed:*`) |
| Adaptive seeds | **Wild** (`skyseed:wild`) — the **default adaptive starter** (planks + dirt; Forest moved to logs + dirt): reads the germination biome and grows that biome's dedicated island (desert over desert, rocky over peaks, meadow over meadow, …) with only the ordinary ~5% surprise roll. **Explore** (`skyseed:explore`) — the same biome resolution but *forces* a biome-appropriate rare structure onto the island (the exploration/loot seed; backs the Iron's Spells layer). Both in Large/Huge tiers, plus a **Nether Wild** over the Nether biome map. Resolved at germination by `ExploreThemes` |
| Meteorite (AE2) | **Meteorite** (`skyseed:meteorite` + Large/Huge) — an AE2-gated cratered island with a sky-stone globe and a tiered `skyseed:meteorite_core` press at its heart: the one place up here to mine sky stone and the inscriber presses. Only registered when AE2 is present |
| Banded fill | `fill_bands` palette option: a Y-cycled body palette for badlands-style strata |
| Underside decor | per-variant `underside` list: hanging dripstone, cave vines, spore blossoms, roots from the island's bottom |
| Two-tall plants | ground entries that are double plants (dripleaves, pitcher plant, tall flowers) place both halves |
| Hand-built trees | `skyseed:mangrove`, `skyseed:azalea` — trees whose vanilla features won't place on floating islands |
| Pond water plants | `pond.plants` list: lily pads on the surface, kelp / seagrass / coral / sea pickle / wet sponge on the floor |
| Throw modes | **Precise** (default — direct placement along the look vector) + Classic (charged physics arc); toggle keybind (default **V**), saved in the player's settings |
| Mob sprinkles | `mobs` list (theme / override / variant): animals spawned directly when an island finishes generating |
| Water mobs | `pond.water_mobs`: animals spawned submerged in the pool (squid, axolotls, fish, glow squid) |
| Villager islands | **Hamlet** (`skyseed:hamlet`): a small green with 1–2 profession cottages. **Trade Post** (`skyseed:trade_post`): a street village — a square radiating lanes lined with shops (2–4 trades), fields and gardens, plus larger landmarks (a blacksmith's forge, a meeting hall) and over-void bridges; biome-styled. **Village Center** (`skyseed:village_center`): the same village scaled up — a huge (depth-capped) island, deeper streets, 4–6 shops + an iron golem. Raids disabled on Skyseed worlds |
| Jigsaw buildings | A theme's `jigsaw` config assembles buildings from a vanilla `worldgen/template_pool` via `JigsawPlacement` — random rotation + structure-processor variation, exactly like vanilla villages. Single-piece or **multi-piece** (the Trade Post's central square branches streets and hangs shops/fields off jigsaw connectors; a per-element cap holds the shop count and re-stamps the surplus as fields/gardens). A villager spawns at every bed; drop in structure-block-authored `.nbt` to extend a pool |
| Animal islands | **Pasture / Poultry / Wool Farm / Stable / Aquarium** — a fenced enclosure + a guaranteed pack of animals via the `animals` theme field (weighted packs, babies, random sheep colours, submerged aquarium life; the Stable carries a loot chest) |
| Structure islands | **Dungeon** (a 5×5 spawner room + two `simple_dungeon` chests, sunk underground with a stepped stairwell to a dark-oak door and ruins strewn across the island), **Ruined Portal** (broken frame + crying obsidian + `ruined_portal` chest), **Desert Temple** (4 `desert_pyramid` chests + buried TNT), **Jungle Temple** (a tiered cobble-and-moss ziggurat with corner columns and vines, over a trapped chamber of 2 `jungle_temple` chests + a tripwire dispenser), **Witch Hut** (witch + cat + cauldron), **Pillager Outpost** (a wide cobblestone-and-dark-oak watchtower with a camp — a semi-open arched base holds the `iron_golems`-spawned golem cage with room to walk past it, an enclosed middle room carries the pillager spawner + `pillager_outpost` chest so spawns can't fall off the island, an open watch platform sits under a pitched roof, and the apron has tents, a target, a campfire and a banner), **Trial Chamber** (the first *grand* structure — a complex of tuff and waxed copper, sunk deep into a rocky island via the `sink` field and always laid out three by three. In the middle is a **great hall**, 17 by 17 and 16 high, with a gallery halfway up, the breeze on its floor and an ominous vault for the heavy core and mace; there are three, one with a bridge, one with a wide double stair and one round with waterfalls. Round it stand three of eight large rooms — a crypt, a shooting range, a spider nest, a wind room, a twin hall, an altar, a treasury and a fallen room — with corners between them, so you can walk all the way round. You come in through a gatehouse with a broad stair or down a cave-in. A smaller version comes on Huge Badlands, where the `encase` field grows the mesa round every room), **Woodland Mansion** (the second grand structure — a two-storey dark-oak manor with a gabled roof on a larger grassy island; an evoker + vindicator garrison spawns in the hall via the theme's `animals` pack, so the guaranteed evoker makes it a reliable Totem-of-Undying source. A modular core start-piece draws up to three single-storey wings — storeroom/library/checkerboard room — from a pool, so the manor sprawls differently each throw, with up to six `woodland_mansion` chests), and **Ocean Monument** (`skyseed:ocean_monument` — a prismarine temple on a deep-ocean sand island: guardians + an elder guardian via the `animals` pack, a wet-sponge room, sea lanterns, and a buried-treasure chest with a Heart of the Sea for a conduit; also a 5% `rare_structures` roll on Large Aquatic). Built on the jigsaw system — loot chests, spawners, trial spawners, vaults and vanilla loot tables are block-entity NBT in the structure `.nbt` |
| Rare features | `rare_structures`: a chance-gated structure that germinates in place of the ordinary island. **Igloo** (5% on Frozen — a sealed snow dome with a trapped zombie villager to cure), **Abandoned cottage** (10% on Hamlet — a cobwebbed, bed-less ruin haunted by a zombie villager), **Ocean ruin** (8% on Aquatic — a flooded stone-brick basin with suspicious sand and a sunken chest, replacing the pond), **Desert Temple** (5% on Large Desert — sunk a block under the sand so only a suspicious hole gives it away, via the jigsaw `sink` field), **Jungle Temple** (5% on Large Forest grown in a `#minecraft:is_jungle` biome — a `biomes` filter on the rare structure gates the roll), **Witch Hut** (5% on Large Forest in a swamp/mangrove/`dark_forest` biome, or Large Aquatic in a swamp/mangrove — witch + cat included, pond suppressed for dry footing), **Dungeon** (5% on Large Rocky or Large Ancient — buried and sealed via the `sink` field, no stairs, so you only find it by digging onto it), **Pillager Outpost** (5% on a Trade Post — the watchtower replaces the village, villagers and all), **Ruined Portal** (1% on any big island except Aquatic — the broken frame + chest on the surface, the island keeps its own terrain), **Trail Ruins** (10% on Large Ancient, 5% on a Forest grown in a `#minecraft:is_taiga` biome — a buried mud-brick site with suspicious gravel to brush for pottery sherds, fragments poking up as the tell), **Evoker Cell** (5% on a Forest in a `dark_forest` biome — a small house in the style of the Woodland Mansion with an evoker for a bootstrap totem), **Vault Cell** (5% on Ancient — a buried tuff/copper room with two trial spawners + a vault, a self-contained mini trial-chamber and trial-key source). The surprise's own `mobs` pack spawns its inhabitants |
| Nether chapter | Overworld seeds **adapt or fizzle** across the portal (deliberately tiny ~7×7×4 Tier-1 footholds; Meadow/Frozen fizzle); five full-size **Nether-native** Tier-2 seeds — `nether_rocky` / `nether_lava` / `nether_forest` / `nether_soul` / `nether_basalt` — plus a **Large variant** of each, gated by a theme `dimensions` field; a **Nether Fortress** island (one of four main buildings with a caged blaze spawner, ten kinds of bridge out over the void and six things to find at their ends) and a 5% **blaze spawner room** on the Large Nether seeds; **ruined-portal twins** that grow a linked frame in the other dimension at the vanilla 8:1 coordinate. The Nether/End are pre-voided (void + a lava sea below Y 32, biome sources kept) |
| End chapter | A void End reached by repairing a Stronghold-style End portal (an **Eye-of-Ender bootstrap → farm loop** — portal-frame shards + structure relics); **End-native seeds** — **Chorus Forest**, the **End City** (put together from 35 pieces: a main building, one to three overhanging storeys and a roof with a stair all the way up, bridges over the void to a house, a lighthouse, a garden, a balloon or a star globe, and always a harbour with a **ship** bearing the elytra), the **Return Portal** home, and the **Dragon Trophy** capstone; the 10 overworld biome seeds adapt to bare end-stone islands, and the Forest/Lush seeds bootstrap chorus/shulkers. A central-island feature restores the dragon-arena footing |
| Huge island tier | Overworld islands well above `*_large` — a bigger single landmass (`max_under_depth` plateau cap) or a `cluster_offsets` archipelago, with **internal cave systems** (carved + underside-decorated) and a **rare interior structure**: a **sprawling jigsaw dungeon** (also a dedicated seed), an **abandoned mineshaft** (oak / dark-oak mesa, over-void wooden trestles, chest minecarts), an **Ancient City**, or the **grand Ocean Monument**. Gated by an `ender pearl / *_large seed / blaze powder` recipe (a post-Nether *and* post-End farm sink) |
| Datapack themes | Full `IslandTheme` codec (the keystone); themes are pure JSON |
| Biome response | `biome_overrides` keyed to the germination biome (Forest rolls acacia over savanna, jungle over jungle, lake over ocean, …) |
| Y-band overrides | `min_y` / `max_y` gating — drives Rocky's deepslate ↔ coal/iron gradient and snow peaks |
| Water | Contained ponds and rivers (a containment ring walls the rim up to the water before decoration), sand/clay/gravel beds and shores; off-rim waterfall cascades; hand-built mangroves (`skyseed:mangrove`); per-island **bank styles** (steep / sloped / mixed) that step a river's banks down toward the waterline; shore plants (sugar cane only where water sits beside its support) |
| Surface | Per-column `surface_scatter` (block mixes); snow-capped peaks (taller shape + snow) |
| Lava | A `lava` theme field: a low-chance lava vein in the core, Y-banded contained lava lakes (Rocky/Ancient — likelier the deeper you throw; Aquatic below Y 0 comes up a bare stone/deepslate isle around a lava lake), and a pool at the foot of a Ruined Portal |
| World | Void world preset with multi-noise overworld biomes; a custom **`SkyseedVoidChunkGenerator`** no-ops biome decoration + structure starts in the void dims (see `plannednotes.md`), so any TerraBlender biome/structure mod is safe — biomes flow into island theming, nothing decorates or generates |
| Start | Curated start island; safe spawn (valid biome, on island not in a tree); first-join guide book; honours the vanilla *Generate Bonus Chest* world option with a starter kit chest |
| Guide | The Skyfarer's Almanac — **Modonomicon is the preferred rich-guide backend on every version**, Patchouli is the legacy fallback, and a plain vanilla written book covers the no-backend case. Crafted from any one Skyseed (`#skyseed:skyseeds`); advancement-gated entries |
| Safety | Tick-budget placement (no single-tick stalls); block-overlap fit + horizontal nudge-off (islands sit flush), player-aware, fizzle-and-drop |
| Theme overrides | The **`skyseed:theme_override`** datapack registry — a merge layer that appends/prepends `biome_overrides` (and jigsaw bands) onto base themes without editing them, powering the **first-party inert-without-the-mod compat**: Create (zinc), Immersive Engineering (metal ores on the mining islands), Applied Energistics 2 (certus quartz + the Meteorite island), Mystical Agriculture (ores on Ancient/Lush/Nether-Soul), Quark (stone/geode families on the mining islands), Oh The Biomes We've Gone, and Farmer's Delight + its End's/My Nether's add-ons (wild crops on the biome islands, wild rice in Lush/Aquatic ponds, delights on the Chorus/Nether seeds) |
| BWG compat | **Exotic-wood islands** — a seed over a BWG biome grows that biome's island: 24/25 BWG planks obtainable (wet/fantasy/plank-gap wood bands), millable BWG flowers (Meadow/Lush families feeding create-otbwg milling), a BWG-gated "Exotic Woods" guide entry — plus **BWG villages**: all six styles (forgotten/pumpkin_patch/red_rock/salem/skyris/swamp) × all three village tiers via a hermetic BWG-block `.nbt` engine, every villager profession obtainable |

**All three chapters (overworld, Nether, End) and the Huge island tier are feature-complete.** The deep-jigsaw structural-diversity work is done too: the villages (street villages), the Woodland Mansion (footprint variety), the Nether Fortress (sprawl over the void), rooms round one great hall for the Trial Chamber, and yards, halls and towers that hang off the Bastion over the void (the Ocean Monument is kept as its single iconic water basin — its `grand` variant is its size variety). Multi-version is built too: the **26.1.2** node compiles, builds, and passes its own native gametest suite (the 1.21.4/1.21.5 worldgen content — Pale Garden, the new vegetation/mobs — is in, gated so the same data is inert on 1.21.1), and CI builds + gametests every node. The remaining work across the repo is tracked in **[PLANOFPLANS.md](PLANOFPLANS.md)**; see **Roadmap** below.

---

## Roadmap

All three chapters and the Huge island tier are built; what's left is mostly optional follow-on:

- **A few more structures** that would sit well as island variants: a **Stronghold** (the lit End portal already exists as its own seed), and **Buried Treasure / Shipwreck** as Aquatic features. (The Mineshaft and Ancient City already shipped as Huge-tier rares.)
- **Remaining vanilla blocks** — essentially complete; the last notable one, the **copper bulb**, landed with the Trial Chamber vanilla redesign (it lights the chambers). The Nether- and End-gated block sets landed with their chapters.
- **Multi-version support** (`REFACTORPLAN.md`) — building against multiple Minecraft / NeoForge versions from one codebase. The **Stonecutter skeleton + the `compat` facade** (Stages 0–1), the **second version `26.1.2`** (Stage 2 — compiles, builds, its own native gametest suite, the full 1.21.4/1.21.5 worldgen content), and the **Stage 3 generalization** (the chiseled CI fan-out + the documented "how to add a version" recipe) are all **done**; both nodes are green at every commit. Remaining: adding further version nodes as wanted. NeoForge-only; no new runtime dependency; Fabric is a separate future concern.

> **⚠ Before 1.0 (cleanup):** **remove the `/emptynether` and `/emptyend` rescue commands** (`SkyseedCommands.java`, offered by the legacy-world warning in `PlayerEvents`). They're a one-time stopgap for worlds created *before* the void dimensions landed (v0.35.x) — by 1.0 there should be no pre-void world left to rescue — and the in-place conversion leans on Minecraft's **experimental-features** path, which is acceptable as a rescue route now but should **not** ship in a 1.0 release.

> **Standing rule:** the void noise-settings ids — `skyseed:void` / `skyseed:void_nether` / `skyseed:void_end` — are baked into each world's `level.dat` by string. **Never rename them**, or existing worlds break.

---

## The Skyseed item

**One item per theme, `skyseed:<theme>_skyseed`** (e.g. `skyseed:forest_skyseed`). Each is an `IslandSeedItem` instance carrying a fixed `theme()` id; all are registered from `ModItems.SEED_THEMES` and named in the `lang` file ("Forest Skyseed"). Distinct items mean each shows up individually in JEI/REI, and add-on mods can register their own seed item (pointed at their own theme) and add it to the `#skyseed:skyseeds` item tag. Every seed's icon is its own client model under `models/item/<theme>_skyseed.json`.

- **The `#skyseed:skyseeds` tag** holds every seed item — the guide recipe (any one skyseed → the Almanac) keys off it, and it's the integration point for add-on seeds.
- **Throwing.** Hold right-click to wind up, release to throw. Two modes, toggled by a keybind (default **V**, persisted in client config): **Precise** (the default) places the island directly along the look vector at a charge-scaled distance (5–40 blocks) and germinates exactly there; **Classic** lobs a charged physics arc (a tap lands close, a full ~1.25 s charge flies far) and germinates where it lands. On release the client sends a packet; the server reads the held seed's `theme()`, then validates and spawns the entity. Throw height/distance are how the player *chooses* an island's germination Y (and thus, on Rocky, its ore band).

A new Skyseed is one recipe JSON + one theme JSON + a one-line entry in `ModItems.SEED_THEMES` (plus an icon/model and a lang name). The theme content itself stays fully data-driven.

---

## Settings

In the game: **Mods → Skyseed → Config**. The same settings are in two files in the `config` folder. On a server, only the server's own
`skyseed-common.toml` counts.

| Setting | File | Default | What it does |
|---|---|---|---|
| `preciseThrowMode` | `skyseed-client.toml` | `true` | Throw precisely, or in an arc. The throw mode key changes it too |
| `skyblockFirst` | `skyseed-client.toml` | `true` | A new world starts with the Skyblock world type chosen |
| `rareBuildings` | `skyseed-common.toml` | `1.0` | How often an island comes with a rare building, compared with normal (0 to 20) |
| `growingSpeed` | `skyseed-common.toml` | `1.0` | How fast islands grow, compared with normal (0.1 to 10) |
| `finds` | `skyseed-common.toml` | `true` | Every new island in the Overworld has something small to find |
| `guideForNewPlayers` | `skyseed-common.toml` | `true` | Everybody gets the Almanac on their first visit to a world |
| `wildMeteorChance` | `skyseed-common.toml` | `0.01` | Chance of a small meteor on an ordinary island. Only does something, and is only on the screen, with Applied Energistics 2 |

## Languages

English, Dutch, German, French, Spanish, Brazilian Portuguese and Simplified Chinese, in `assets/skyseed/lang/`. The illustrated
guide and the menu of the debug seed are only in English. Found a mistake, or do you want to add a language? Open an issue or a pull
request.

## Configuration

The dividing line: **config owns the *what & how much*** (recipes, palettes, ore tables, variants, shape, overrides); **code owns the *how*** (the generation algorithm).

### Recipe (data)

A normal datapack shaped-crafting recipe whose `result` is the theme's seed item. The Forest seed — logs over dirt:

```json
{
  "type": "minecraft:crafting_shaped",
  "pattern": ["PP", "DD"],
  "key": { "P": { "tag": "minecraft:logs_that_burn" }, "D": { "item": "minecraft:dirt" } },
  "result": { "id": "skyseed:forest_skyseed" }
}
```

### Theme (data)

One JSON per theme under `data/<namespace>/skyseed/theme/<id>.json` (the `skyseed:theme` datapack registry). Block/feature ids resolve at gen time; a **missing id is skipped**, so a theme can optionally reference modded content and still load cleanly without that mod. The log says so once per id: as a warning if the mod is there and the name is wrong, and only in `debug.log` if the mod isn't installed. A sibling **`skyseed:theme_override`** registry (`data/<namespace>/skyseed/theme_override/<id>.json`) lets a datapack, modpack, or another mod **extend** a theme without editing it — each override patch appends/prepends `biome_overrides` onto its target theme (merge-by-selector); this is how the first-party Create / Mystical Agriculture / BWG compat ships.

**Top-level keys**

| Key | Type | Default | Meaning |
|---|---|---|---|
| `shape` | Shape | — (required) | Silhouette + vertical profile |
| `palette` | Palette | — (required) | The layered blocks |
| `ores` | OreEntry[] | `[]` | Base ore table |
| `variants` | Variant[] | `[]` | Weighted decoration looks (one rolled per island) |
| `biome_overrides` | BiomeOverride[] | `[]` | Conditional tweaks by biome and/or Y (and/or dimension) |
| `pond` | Pond | — | Optional contained pool |
| `mobs` | MobEntry[] | `[]` | Mobs/animals spawned when the island finishes generating |
| `jigsaw` | JigsawConfig | — | Assemble a structure on the island from a vanilla template pool |
| `animals` | AnimalPack[] | `[]` | Weighted farm-animal packs (Animal Islands; rare-structure mobs) |
| `rare_structures` | RareStructure[] | `[]` | Chance-gated structures that roll in place of / onto the island |
| `rare_structure_chance` | float | — | Optional single per-seed gate; when present the rare-structure table uses one weighted roll instead of each entry's own `chance`. This is the least it can be: every different building that can come here (biome, mods) adds 1.5%, up to 20%. The building that came last in this world is left out of the pick, and it slowly gets its weight back while eight others come |
| `lava` | Lava | — | Lava veins + Y-banded contained lava lakes |
| `dimensions` | string[] | `["minecraft:overworld"]` | Which dimensions the base config implements; a seed thrown into one it doesn't implement (and no dimension-keyed override covers) **fizzles** |
| `twin` | id | — | Grow this theme at the vanilla 8:1 linked coordinate in the other dimension (the Ruined Portal's cross-dimension twin) |
| `ladder_shaft` | LadderShaft | — | A ladder shaft down through the middle of the island (the Ladder islands) |
| `fizzle` | FizzleRule | — | Custom fizzle behaviour for unsupported throws |
| `caves` | Caves | — | Internal cave carving (the Huge tier's cave systems) |
| `meteor` | Meteor | — | Impact crater + sky-stone globe + tiered Meteorite Core (the AE2 Meteorite island) |

**Shape** — `radius` `{min,max}` (required) · `rim_noise` float (0.40) · `underside` (`teardrop`) · `top_dome` `{min,max}` (`{1,2}`; raise for peaks) · `max_under_depth` int (optional; caps how deep the teardrop underside hangs — a wide plateau instead of a bottomless cone) · `cluster_offsets` BlockPos[] (`[]`; stamp the same shape again at each `(x,z)` offset for an archipelago).

**Palette** — `surface`, `fill`, `core` block ids (required) · `fill_depth` int (3) · `surface_scatter` GroundEntry[] (`[]`, mixes blocks into the surface per column) · `fill_bands` block-id[] (`[]`; when set, the body (fill + core) becomes a Y-cycled list of strata — badlands cliffs; core still seeds ores) · `band_thickness` int (2; blocks per band) · `snow` float (0.0; per-column chance a snow layer is draped over each column's highest block once the island is built — 1.0 caps every column).

**OreEntry** — `block` (required) · `chance` float presence-roll (required) · `count` `{min,max}` veins (required) · `vein_size` `{min,max}` (required) · `depth` (`core` | `deep_core`; deep = lower ~40% of the core). Veins grow favouring face-adjacent steps over diagonals, so patches come out as solid clusters. The Rocky/Ancient tables use `biome_overrides` with `min_y`/`max_y` bands to approximate the vanilla ore-by-depth curve (deep = diamond/redstone/gold/lapis, mid = iron/copper, high = coal/iron).

**Variant** — `weight` int (1) · `name` string · `surface_override` / `fill_override` / `core_override` block id (each optional; re-skins that palette layer for the whole body per island) · `snow` float (optional; this variant's per-column snow-cap probability, overriding the palette's) · `decoration` { `trees`: TreeEntry[], `ground`: GroundEntry[], `underside`: GroundEntry[] }. `underside` entries hang from each column's bottom face — `pointed_dripstone` and `cave_vines` build multi-block strands; others (spore blossom, hanging roots, …) hang one block. A `ground` entry that resolves to a two-tall plant (dripleaf, pitcher plant, tall flower) places both halves.

**TreeEntry** — `feature` id (required; a vanilla configured feature, or a built-in hand-built tree: **`skyseed:mangrove`**, **`skyseed:azalea`**) · `tries` int (3) · `spacing` int (3).

**GroundEntry** — `block` id (required) · `chance` float per-column (required) · `grow` `{min,max}` (optional; number of bonemeal applications a placed `BonemealableBlock` receives after the island lands, so a crop varies in growth stage instead of all being age-0 — e.g. the Nether powdery cane).

**Pond** — `block` fluid id (`minecraft:water`) · `radius` int (3) · `depth` int (2) · `chance` float (1.0; how often the water feature is carved at all) · `river` Pond (an alternative river-style feature — when the roll carves water, it's a 50/50 pick between the pond and the river) · `style` string (`"river"` = a meandering walled channel instead of a round pool) · `plants` GroundEntry[] (`[]`; per-column water plants — `lily_pad` floats on the surface, `kelp` fills a column, `tall_seagrass` places both halves, and anything else roots on the floor, waterlogged if it can be) · `bank` GroundEntry[] (`[]`; shore-ring plants such as sugar cane, placed only where water sits beside its support) · `water_mobs` MobEntry[] (`[]`; mobs spawned submerged in the pool — squid, axolotls, fish, glow squid) · `extent` float (0.5; caps the pond radius as a fraction of the island radius) · `slope` bool (false; a basin-shaped floor that shallows toward the rim) · `contained` bool (false; walls un-backed edges, like a river, so a near-island-filling lake stays hemmed in). Kept within ≈0.62× the island radius, then a **containment ring** walls every land column touching the water up to the surface (the island's fill/surface block), and the bed/shore are dressed with sand, clay and gravel — all before decoration, so it stays still and never spills off the rim (where the very edge can't be walled, a small waterfall is left as variety).

### Biome overrides

Each entry in `biome_overrides` is conditionally applied on top of the base theme. It **matches** when *both* its biome list and its Y range pass (first match wins); each present field then **replaces** the base theme's field for that island.

| Field | Type | Role |
|---|---|---|
| `biomes` | string[] | Biome ids or `#tags`; **empty = any biome** |
| `min_y` / `max_y` | int | Germination-Y gate (each optional) |
| `surface` / `fill` / `core` | block id | Palette overrides |
| `fill_depth` | int | Palette override |
| `surface_scatter` | GroundEntry[] | Surface mix override |
| `shape` | Shape | Silhouette override (e.g. taller snow peaks) |
| `ores` | OreEntry[] | Ore-table override |
| `variants` | Variant[] | Decoration override (`[]` = bare) |
| `pond` | Pond | Add/override a pond |
| `waterfalls` | int | Number of static cascades off the rim |
| `dimension` | id | Gate the override to one dimension — the Nether/End form of a seed. An override for a *foreign* dimension is a **complete** spec: any field it doesn't set goes neutral/empty, never the overworld base |
| `fill_bands` | block-id[] | Banded body override (`[]` clears the base's bands) |
| `snow` | float | Per-column snow-cap probability override |
| `mobs` | MobEntry[] | Mob-sprinkle override for this biome |
| `jigsaw` | JigsawConfig | Swap the whole jigsaw build for this biome (e.g. a desert-styled trade post) |

Examples in the shipped themes: Forest over `#minecraft:is_ocean` → lake island + pond + waterfalls; over `mangrove_swamp` → mud + hand-built mangroves; Rocky with `max_y: 8` → deepslate island with diamonds; Rocky with `min_y: 130` *or* a snowy biome → snow-capped peak; Rocky with `dimension: "minecraft:the_nether"` → a tiny netherrack mining island instead of fizzling.

### Finds (data)

A find is something small on an ordinary island: a camp, a lost cart, a lantern on a post. Every throw in the Overworld brings one.
One JSON per find under `data/<namespace>/skyseed/find/<id>.json` (the `skyseed:find` datapack registry). The world remembers which
finds came when, and the chance of each grows with the square of the number of throws since (see [SURPRISEPLAN.md](SURPRISEPLAN.md)).
The setting `finds` turns them all off.

| Field | Type | Role |
|---|---|---|
| `size` | string | `tiny` (up to 3 blocks wide), `small` (5) or `medium` (7). Islands with a building of their own only get tiny ones |
| `place` | string | `ground` (default), `under` for something that hangs below the island, or `edge` for something that goes over its edge |
| `designs` | Design[] | Structure files to pick from by `weight`, each with optional `terrains`. The lowest layer of a file takes the place of the ground itself. At the edge the row at the north side of the file stands on the island, and everything south of it hangs outside |
| `vary` | Version[][] | For each part that varies the versions to pick from, each with a `swap` list of blocks (and loot tables), optional `terrains`, a `guest` with what is different about its animals (NBT, such as `{"variant": "minecraft:snowy"}`), `names` that count instead of those of the find, and `signs`: the translation keys of what its signs say, from right to left as you stand in front. A sign with two lines has both keys, with a space between them |
| `terrains` | string[] | The basic islands it belongs on, such as `desert`; empty = all of them |
| `biomes` | string[] | Biome ids or `#tags`; empty = any biome |
| `dimension` | id | `minecraft:overworld` by default |
| `requires` | string[] | Mods that must be there |
| `stays_oak` | object | On which wood these blocks stay oak, because the shape of that wood's own doesn't fit |
| `bedroll` | object | Where a sleeping bag of Sophisticated Backpacks takes the place of carpets, if that mod is there |
| `names` | string[] | Names for its animal. One is picked, and it is written on every sign of the find too |

Build a find in oak and cobblestone: they become the wood and stone of the surroundings. Hold only ordinary blocks in the file and
name the mod's blocks in a `swap`, so that nothing is missing without the mod. A dirt path in the lowest layer becomes gravel in
sand and snow; coarse dirt, gravel, podzol, small flowers, ferns, mushrooms and carpets of moss are left out there.

Entities in the file come along: animals, a trader, an armour stand. The game picks what the file doesn't say, such as the coat of
a cat. An animal that can be tamed and has the tag `skyseed.waits` sits and waits until somebody does. A fox with that tag stays
until somebody comes close without sneaking, and any other animal until it is hurt or somebody comes with something it likes to
eat. An animal without the tag stays within five blocks of the find. An item display with the tag `skyseed.stuck` falls out as
that item once the block below it is gone. Hives are filled with bees.

---

## Generation algorithm

A near-pure function `planIsland(ServerLevel, BlockPos center, IslandTheme, Holder<Biome>, RandomSource) → IslandPlan`, then a scheduler applies the plan over several ticks.

1. **Match** the first applicable `biome_override` (biome + germination Y), producing the effective shape/palette/ores/variants/pond/waterfalls.
2. **Silhouette.** A 2D rim-radius **noise field** (never a clean sphere) extruded with a **teardrop** profile — flat-ish domed top, tapering underside. Six in ten islands without a building get a shape instead (`IslandShape`: terraces, crescent, ring, broken in two, hanging points, spiral), with as much ground and rock.
3. **Layered fill.** surface → fill band (`fill_depth`) → core, with jitter.
4. **Ores.** Per entry: roll `chance`, then place `count` clustered **veins** of `vein_size` within the core, weighted by `depth`. The random-walk strongly prefers orthogonal (face) steps so veins are compact, not diagonal specks.
5. **Pond / waterfalls / decoration.** Carve the pond; pick weighted variant; place trees (vanilla features queued, or `skyseed:mangrove` hand-built into the plan) and per-column ground cover; add rim cascades.
6. **RNG.** `RandomSource.create(worldSeed ^ center.asLong())` — unique per island, reproducible, decorrelated from neighbours.

**Two guards:** *tick-budget placement* spreads the ground over about two seconds, with at most 512 blocks + 2 trees per tick, times `growingSpeed` (no stutter; doubles as a grow-in animation, using block flags that avoid cascading neighbour/light updates); *placement safety* grows the island where it lands if clear, else nudges it **horizontally** off whatever it would interpenetrate — a block-level overlap test, so islands may sit flush but never merge — out to a "decent" distance, falling back to up/down lifts only when boxed in, and won't drop a block onto a player; if nothing's clear it fizzles and drops the seed back (see `IslandPlacement.check` + `IslandSeedEntity.findClearSpot`).

---

## World & progression setup

- **World preset `skyseed:skyblock`** — a void `noise_settings` (final density 0, air blocks, `sea_level: -64` to dodge the hardcoded lava floor) with a **multi-noise overworld biome source**, so F3 shows real, varied biomes over empty sky. Selectable as a world type and defaulted on the create-world screen, with structure generation turned off.
- **Start island** — a curated build placed at world creation (guarded by a new-world check), with spawn forced onto a valid land biome and onto the island surface (not into a tree).
- **First join** — the player is teleported to the start island and given the guide (the Patchouli book if installed, otherwise a vanilla written book). Tracked per-UUID in the world `SavedData`, so it's granted only once.

---

## Architecture

[MAP.md](MAP.md) is the map of the project: how a throw becomes an island, where to change what, what every class is for and what it
uses, and which class makes which building.

---

## Design decisions (resolved)

The plan's former open questions, settled by the build:

- **Naming.** "Skyseed" is the locked name for the mod and the thrown item; per-theme display names ("Forest Skyseed", …) come from the `item_name` component.
- **Germination point.** The seed germinates at its **rest position** after a fixed ~2 s arm (tuned down from the original 3 s) — wherever it stopped, or mid-air if still flying. Throw power therefore controls the island's Y.
- **Bridging.** v1 is **free-floating only**; the overlap nudge keeps islands from merging. Growing onto existing islands is deferred.
- **Theme codec.** Finalized and extended well past the original sketch (`biome_overrides`, `min_y`/`max_y`, `surface_scatter`, `pond`, `waterfalls`, `shape.top_dome`).
- **RNG seeding.** `worldSeed ^ center` only; the planned `throwCount` term was dropped as redundant — overlap safety already guarantees distinct centers.
- **Structure templates / jigsaw.** Adopted after all: villages, animal pens, the structure islands and both grand structures assemble from code-authored `.nbt` via vanilla `JigsawPlacement`. (The original "pure procedural is enough" call was reversed once structures landed.)

**Still open:** multiplayer client-sync hasn't been explicitly verified (generation is server-side and placed with client-updating block flags, so it *should* be fine).

---

## Modpack

Two CurseForge packs, both on NeoForge 1.21.1:

- **Vanilla-like** — Skyseed plus a curated quality-of-life set, **no content mods** (nothing beyond vanilla blocks). In `modpack-vanilla/`.
- **"Grow your own world"** (`Modpack-growyourownworld/`) — the full pack: 141 mods (`mods.txt`) built around **Create** (+ addons + the Crafts & Additions FE bridge + Flux Networks), **Oh The Biomes We've Gone**, **Mystical Agriculture / Botany Pots**, **Quark**, the **Farmer's Delight** family (base + End's / My Nether's / Ocean's / Autochef's / Chef's / Chopper's / FD Extended), **Immersive Engineering** (+ Petroleum + flight — the tech backbone), **Applied Energistics 2** (+ the meteorite island), Silent Gear, Sophisticated storage, a nine-chapter FTB quest spine, and a full shader/visual stack — each content mod wired into island generation via `theme_override` so its blocks have somewhere to grow. The whole content-mod wave (IE, AE2, Farmer's Delight, Quark) has shipped; remaining work is tracked in [PLANOFPLANS.md](PLANOFPLANS.md) and its plan docs (`Modpack-growyourownworld/*PLAN.md`).

Skyseed itself optionally integrates with Modonomicon and Patchouli (guide backends) and with JEI (on which islands an item grows, and what grows from a seed: `where/` works it out on the server, `jei/` shows it), and ships first-party, inert-without-the-mod compat content for Oh The Biomes We've Gone, Mystical Agriculture, Create, Immersive Engineering, Applied Energistics 2, Quark, and the Farmer's Delight family — so it drops cleanly into either pack (or a vanilla install).

Both packs are checked, built and uploaded from this repo: `modpack-tools/pack.py sync` copies the tested CurseForge profile in, and a `growyourownworld-v*` or `skyseed-vanilla-v*` tag releases that pack. See [modpack-tools/README.md](modpack-tools/README.md). The repo holds no mod jars; the pack lists CurseForge file numbers.

---

## Building & running

One codebase, two version nodes via **Stonecutter** (`1.21.1` and `26.1.2`). Each node needs its own JDK toolchain — **JDK 21** for the 1.21.1 node, **JDK 25** for the 26.1.2 node (Java 25+ runs both). The active node is set in `stonecutter.gradle.kts`; address a specific node with `:<version>:<task>`.

```sh
./gradlew :1.21.1:build                 # build the 1.21.1 jar
./gradlew :26.1.2:build                 # build the 26.1.2 jar
./gradlew chiseledBuild                 # build EVERY version node in one go
./gradlew :26.1.2:runGameTestServer     # run a node's GameTest suite (exits 0 on pass)
./gradlew chiseledRunGameTestServer     # run the gametests on every node
./gradlew :26.1.2:runGameTestServer -PtestStart=random   # ...on other islands than usual
./gradlew chiseledRunGameTestServer -PnoOptionalDeps   # ...but stand-alone: optional guide mods stripped
./gradlew runClient                     # dev client for the active node
```

**The same islands on every run.** What grows on an island follows from its place in the world, and Minecraft's test server starts at
a random one. `TestPlaces` gives every test a fixed place, so a failure can be repeated and comes from the change itself.
Every run starts with an empty world (`run/gametestworld` on 1.21.1), or the islands of the last run would still stand there.
`-PtestStart=random` takes other islands and writes the start number in the log; `-PtestStart=<number>` grows those again. Do both before a
pull request. Once a week `.github/workflows/random-islands.yml` runs all tests on random islands and opens an issue if one fails.

Two tests in which animals live for a while (`a_waiting_cat_and_dog_stay_between_sheep` and `a_fox_stays_until_somebody_disturbs_it`)
are skipped on GitHub, because they failed there now and then. So run all tests on your own PC as well before you open a pull request.

**Optional dependencies for testing.** The optional guide-backend mods (Patchouli + Modonomicon) are on the dev
runtime classpath by default, so `runClient` shows the rich illustrated Almanac and the gametests exercise the
Modonomicon/Patchouli path. Add **`-PnoOptionalDeps`** to any run/test task to strip them (`compileOnly` stays, so the
build still compiles and the jar is byte-identical) and run Skyseed **stand-alone** — the way to verify the "works
with no optional mod installed" contract (the vanilla written-book Almanac fallback, and the inert-without-the-mod
data). The gametest suites branch on `ModList.isLoaded`, so `guideBookMatchesInstalledBackends` asserts the rich book
with the flag off and the vanilla book with it on; CI runs the suite both ways. JEI only comes along with
**`-PwithJei`**, because it asks for a newer NeoForge than the oldest one Skyseed supports; that run then uses the
newer one. (The ~12 data-driven content integrations — Create, AE2, BWG, … — aren't Gradle dependencies at all; their
compat is verified at the *resolved-data* layer, since those mods aren't published for every node and can't be loaded
cross-version.)

**Actually-placed integration (Create).** For one of those content mods there's an opt-in run that loads the **real
mod** so a gametest can assert its blocks are physically placed, not just that the id is in the resolved data:

```sh
./gradlew :1.21.1:runGameTestServer -PwithCreate   # loads real Create; asserts a create:zinc_ore block is placed
```

`-PwithCreate` (1.21.1 only — Create isn't published for 26.1.2) puts the real Create on the dev runtime, so `create:zinc_ore` is
a registered block. `createZincOreActuallyPlaces` then grows a rocky island and checks a real `create:zinc_ore` `BlockState`
lands (`OrePlanner` skips the id entirely when Create is absent — `createZincIsInertWithoutCreate` asserts exactly that in the
normal run). The other flags are in the table at the top of `build.gradle`, and `-PwithContentMods` loads them together.
`ModDataTests` checks the rest of our data against whichever mods are loaded: the names we use exist, and every ore grows at
every height.

**The versions come from the modpack.** `build.gradle` reads the mods, the libraries they need and NeoForge from
[pack.lock.json](Modpack-growyourownworld/pack.lock.json), so these tests always run on what players have; there is no version to bump. The
**`content-integration`** CI job runs them on pull requests that change the mod, and also on a modpack update that changes a
mod or NeoForge. The check **`Tests with other mods`** is red when any of them is, so that is the one to require on `main`.
This is the pattern to copy for a real placement test of any other content integration.

CI (`.github/workflows/build.yml`) builds every node with `chiseledBuild` and runs the gametests of every node with and without the guide mods, each on a machine of its own, because two servers on one machine take twice as long. Both follow the version list in `settings.gradle`, so adding a version needs no workflow edit. The check **`build`** waits for the jars and all gametests, and is the other one that `main` requires. The first invocation downloads Gradle, NeoForge, and Minecraft (and the 26.1.2 node decompiles via NeoForm), so it takes a while.

A pull request or merge that only touches the modpacks, `modpack-tools/`, `island-check/`, `tools/`, `images/` or a top-level `.md` file skips the build and the gametests (except the tests with other mods, if the modpack got another version of one); the `changes` job in `build.yml` holds that list. Anything else builds, and so do tags and manual runs.

Every pull request also needs a [MAP.md](MAP.md) that matches the code; otherwise `build` fails. `python tools/map.py` brings it up to
date and says what you still have to write yourself.

### Publishing

Pushing a **`v*` tag** (e.g. `v0.206.0`) builds + gametests every node and then publishes the jars:

- **GitHub Release** — always, via the runner's `gh` CLI (all nodes' jars attached).
- **CurseForge** — optional, one Release file **per Minecraft version** (`skyseed-1.21.1_*.jar` under game version 1.21.1, `skyseed-26.1.2_*.jar` under 26.1.2), each with that node's `## [<version>]` [changelog](CHANGELOG_1.21.1.md) section as the file changelog. A node whose changelog has **no entry for the tagged version** (i.e. it didn't change this release — the two changelogs diverge) is skipped, so single-node releases don't republish an unchanged jar. Uses [`Kir-Antipov/mc-publish`](https://github.com/Kir-Antipov/mc-publish) against the [CurseForge Upload API](https://support.curseforge.com/en/support/solutions/articles/9000197321-curseforge-upload-api).

The CurseForge step is **off until you arm it** with two repository settings (Settings → Secrets and variables → Actions):

| Kind | Name | Value |
| --- | --- | --- |
| Variable | `CURSEFORGE_PROJECT_ID` | The numeric project id from the mod's CurseForge page. Its presence is the on/off switch — unset ⇒ the CurseForge job is skipped and only the GitHub Release is cut. |
| Secret | `CURSEFORGE_TOKEN` | An API token from [authors.curseforge.com → API Tokens](https://authors.curseforge.com/account/api-tokens). |

Adding an MC version needs one line in the `curseforge` job's matrix (version → its changelog file); the build/gametest jobs stay version-agnostic.

### Tests

`gametest/SkyseedGameTests.java` holds the **1.21.1** GameTest suite (NeoForge `@GameTest`) that asserts
generation/structure invariants (every theme plans without error, generation is deterministic, structures
keep their key blocks). The **26.1.2** node has its own suite in `gametest_26_1_2/` on the newer
`GameTestInstance` framework (200+ tests and growing with the content, incl. a 26.1.2-captured golden master). Run a node's suite with
`./gradlew :<version>:runGameTestServer`, or all nodes with `./gradlew chiseledRunGameTestServer` — the
safety net to run before and after refactors. Add `-PnoOptionalDeps` to run the same suite with the optional guide
backends stripped (the stand-alone contract — see *Building & running* above); CI runs both passes. For test
**coverage** (1.21.1), run `./gradlew gameTestCoverage`
(JaCoCo) → `build/reports/jacoco/gameTestCoverage/html/index.html`.

To see how a building or island turns out without opening the game, use the [island check](island-check/README.md): it grows
real islands on the test server and makes a report and pictures of them.

The build compiles with `-Xlint:all` (warnings stay visible in the log; the build is *not* `-Werror`).

## Repository layout

Every folder is in [MAP.md](MAP.md#every-folder).

Scaffolded from the [NeoForge ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle).
