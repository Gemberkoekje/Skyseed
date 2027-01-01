# Blocks of other mods: where they grow

Skyseed makes no ordinary world. So a block that a mod only puts in the world itself has to come from one of our islands, or nobody can get it.
Soulstone was forgotten that way for half a year. The check of the modpack looks for such blocks now
([how](../modpack-tools/README.md)), and in January 2027 we went through all it found, one by one. This is where they went.

An island only has them when the mod is there. They are in the files `theme_override/<mod>_<island>.json` ([how those work](theme-files.md#theme-override)),
for every size of the island. In the game, JEI shows the same: press R on a block.

## Oh The Biomes We've Gone

Each grows over the biome where the mod puts it in an ordinary world. Some biomes answer to two seeds: Forest brings the trees, the other one the flowers.

| Seed | Biome | What came along |
| --- | --- | --- |
| Meadow | Asphodel Meadow (new) | white and pink asphodel, also the tall ones, lush grass and lush dirt |
| | Tuscany Plains (new) | Tuscany cypress, olive moss (block and carpet), shrub |
| | Amaranth Grassland | the four jacaranda bushes |
| | Rose Fields | blue rose |
| | Coconino Meadow | green, magenta and purple tulip |
| | Orchard, Prairie, Temperate Grove | daffodil, horseweed, clover patch, flower patch |
| | Firecracker Chaparral, Pumpkin Valley | shrub, crocus, leaf pile |
| Forest | Palisade Grove (new) | palisade with its hanging leaves, its grass and dirt, yellow asphodel |
| | Coniferous Forest, Canadian Shield (new) | fir with its branches and cones, hydrangea bush and hedge, overgrown stone |
| | Eroded Borealis (new) | frosted fir with its branches and cones, frosted grass, snowdrops, frosted fairy slipper |
| | Ironwood Gour | glow cherries, hanging under the island |
| | Sakura Grove | white and yellow petals |
| | Skyris Vale, Dacite Ridges, Pale Bog | overgrown dacite and the kinds of podzol |
| | the other woods | peat, crocus, winter succulent, leaf pile, leather flowers |
| Lush | Jacaranda Jungle (new) | cyan and magenta pitcher plant, jacaranda bushes |
| Aquatic | Dacite Shore (new) | white sand, white dacite, beach grass |
| | Bayou, the Cypress swamps, White Mangrove Marshes | tiny lily pads (also flowering), water silk, leather flowers |
| Desert | Atacama Outback, Mojave, Windswept Desert (new) | all cactuses, cracked sand, quicksand, windswept sand and sandstone, yucca |
| Badlands | Red Rock Valley and Peaks, Rugged Badlands (new) | red rock, cracked red sand, cactuses, palo verde |
| Frozen | Eroded Borealis, Shattered Glacier, Howling Peaks (new) | borealis ice and black ice, also packed, winter cyclamen, rose, scilla and succulent |

Quicksand is only one block deep on our islands. It hurts when your head is in it, and that deep nobody gets.

## The other mods

| Mod | Block | Island | Why there |
| --- | --- | --- | --- |
| Silent Gear | Bort | Rocky and Ancient, most of it low | like diamonds |
| | Crimson Iron | Nether Rocky | the mod puts it in the Nether |
| | Azure Silver | Rocky and Ancient, thrown in the End | the mod puts it in the End |
| | wild flax, wild fluffy plant | one kind of Meadow | they give the seeds |
| Quark | Corundum, nine colours | Rocky and Ancient, each height its own colours | a reason to aim your throw |
| | Permafrost | Frozen | it belongs to the cold |
| | Myalite, Dusky Myalite, Myalite Crystal | Rocky and Ancient, thrown in the End | the mod puts them in the End |
| | Chorus Weeds, Chorus Twist | one kind of Chorus Forest | the mod puts them under the chorus |
| Mystical Agradditions | Inferium and Prosperity of the Nether and the End | Nether Rocky; Rocky and Ancient, thrown in the End | the same |
| Mystical Agriculture | Soulstone | Nether Soul | see the changelog |
| Create: Better Motors | Reggarfonite | Ancient | only has a kind in deepslate |
| Artifact Delight | wild golden basil | one kind of Lush, seldom | it is rare in the mod too |

## Left out on purpose

These are under `leftOut` in the modpack's `pack.json`, with the reason.

| Block | Why |
| --- | --- |
| Create: Radiant Casing, Shadow Casing | leftovers in Create: nothing makes them, nor the compound their metal comes from |
| Quark: the glowing mushrooms | the modpack has their part of Quark switched off |
| Mystical Agradditions: four cruxes | each needs a mod that isn't in the modpack |
| Immersive Engineering: silver and uranium ore in stone | the same ore in deepslate grows on Ancient |
| Silent Gear: the Gear Smithing Table | the mod has no recipe for it |

## Not missing after all

Some have another way: azalea wood comes from an azalea that you grow with bone meal (Quark), the coloured mushroom stems from a mushroom of Biomes
We've Gone that you grow, and a frosted fir cone from a bottle of frost amber on a cone that hangs in the tree.
