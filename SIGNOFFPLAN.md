# Sign-off: what has been checked, and how

Pictures and tests can't tell everything, so some things had to be looked at in the game. This is the record of that, with what
is left for a person. Nothing here is open work. The long version, with every diagnosis, is in git (before 28 December 2026).

_To understand this, start by reading `src/main/java/dev/gemberkoekje/skyseed/gametest/ModDataTests.java` and
[island-check/README.md](island-check/README.md)._

## Seen in the game by Arie, July 2026

Quark's limestone and jasper, the Ancient Tomes in chests, the blossom trees in swamps and plains, Farmer's Delight's wild crops,
wild rice and quest book, the meteorites, the biome, Wild and Explore seeds, the buildings for Iron's Spells, the Trial Chamber,
and an island that finishes growing after a crash.

## Checked by tests, 28 December 2026

All with the mod versions of the modpack, on NeoForge 21.1.269.

| What | How | Result |
|---|---|---|
| Quark's stones, Immersive Engineering's metals, AE2's ores, crude oil | Every ore of every mod, at every height and in every biome that has its own band. Now a gametest | All grow. **Zinc, inferium and prosperity did not everywhere; fixed** |
| Names of other mods in our data and buildings | Each one looked up in the real mod, also in Immersive Petroleum, My Nether's Delight and End's Delight. Now a gametest | All exist |
| Nether islands in the five Nether biomes | 31 islands grown and looked at: five families in each biome, and six large ones | The right ground, trees and plants for each biome; no grass or dirt from the overworld. Two had loose roots; fixed |
| Powdery cane | Eight Nether Soul and eight Nether Forest islands grown with My Nether's Delight | On three of the Soul islands and all of the Forest ones, as planned: only one kind of Soul island has it. Nothing popped off |
| Portal twins | In our own overworld and Nether: eight seeds thrown at different spots and heights, four on each side. Frame completed, lit, and a pig sent through and back | All eight pairs work both ways, and the pig comes out exactly at the twin |
| Crude oil | Rocky and large Rocky islands at three heights: counted the sources after growing and 20 seconds later, then put a Fluid Pump on six of them | 6 of the 10 islands had oil. It stays, though it also flows out into caves, and the pump gets it out |
| Power from Create and Immersive Engineering to AE2 | In an empty Skyblock world: an endless capacitor, and a motor with an alternator from Create Crafts & Additions, each beside an energy acceptor | Both fill an energy cell |
| Excavator over the void | 2,176 fresh chunks of our own overworld and Nether, with the settings of the modpack. Now a gametest | **There were no veins at all; fixed.** Now there is one under 89% of the overworld and 87% of the Nether. Land that existed already gets them with `retrogen_excavator_veins` on, as in the modpack since 0.232.0: 576 empty chunks went from no veins to a vein under 93%, and opening the world again added none |

## Only a person can judge

- **How it feels:** whether oil, zinc and shale are easy enough to find, and how long an Excavator takes to pay off.
- **How it looks with the shaders on.** The pictures of the island check don't use them.
- **The aircraft:** it burns coal and blaze powder, not diesel, because it only takes items. Flying it isn't tested.
- **The quest book:** its text and layout on the screen. Whether quests can be finished is checked by `pack.py`.

## What the labels mean

Code comments, theme files and the changelogs refer to these findings from July 2026.

| Label | What it was |
|---|---|
| **B1a** | Bare patches of overworld dirt on Nether islands. The last-resort tree now stands on the island's own ground |
| **B1b** | Powdery cane never grew. We plant its crop now and let it grow a random number of steps (`grow` in a theme) |
| **B2a** | Quark's blossom trees seemed to be missing. They were there, but Quark calls them trumpet trees |
| **B2b** | Shale was there, but nearly black inside deepslate. There is more of it now |
| **B3** | Snowy rocky islands lost all their normal ores, because an override's biome band replaced ours. A band now takes in an override for some of its biomes (`canAbsorb`) |
| **Part 2** | A seed thrown below height 8 gives a deepslate island, whatever the biome |
| **B4** | A portal's twin stood some blocks off. It only moves up or down now, never sideways |
| **T1** | Crude oil was too rare. It is in every band now, most of all in deepslate |
| **M1** | Two ways to turn rotation into AE2 power. Create: AE Generator is out of the pack |
| **U1** | The R key did two things. Reloading the shaders is on N now |
| **U2** | Aircraft don't take diesel. Not a fault: they only burn items |
