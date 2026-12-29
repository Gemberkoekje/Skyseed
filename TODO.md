# To do

What is left for Skyseed and its modpacks, most urgent first. This is the list to follow. [PLANOFPLANS.md](PLANOFPLANS.md)
says which plan holds the details.

_Last checked against `main` on 28 December 2026. Finished something? Move it to "Done" below._

## For Arie

1. **Walk through the new buildings in the game** before 0.232.0. Batches 2 to 17 of
   [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) have only been seen in pictures and tests. The stable, the abandoned cottage and
   the wizard tower (batch 1) are already in 0.231.0.
2. **Join a 26.1.2 world with 0.231.0.** The login kick is fixed according to the tests. Skip this if you've already joined one.
3. **Install both modpacks as a completely new profile** from CurseForge, once. So far only existing profiles were updated.

## Before 0.232.0

4. **Buildings:** the overhaul of [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) is done, except the six small "epics" (numbers
   53 to 55). Decision D1 keeps those as they are. Decide whether they stay that way.

## Releases

5. **0.232.0:** the new buildings and everything under "Done" that changes the mod.
6. **Both modpacks** with 0.232.0, following [modpack-tools/README.md](modpack-tools/README.md). In Grow Your Own World, decide
   whether existing worlds get Excavator veins too. [IEPLAN.md](Modpack-growyourownworld/IEPLAN.md) names the setting.

## After that

7. **Finish the Dependabot clean-up.** Merge [#66](https://github.com/Gemberkoekje/Skyseed/pull/66), a new version of a GitHub action. [#57](https://github.com/Gemberkoekje/Skyseed/pull/57), [#59](https://github.com/Gemberkoekje/Skyseed/pull/59) and
   [#68](https://github.com/Gemberkoekje/Skyseed/pull/68) are about mods and should close by themselves, now that Dependabot leaves those alone. The security alerts can wait, because
   the mod doesn't bundle any of those libraries.

## Later

8. **Something new with every throw:** small finds such as a camp, a well or a lost cart, other island shapes, and a building
   chance that grows with the number of buildings. The design is ready in [SURPRISEPLAN.md](SURPRISEPLAN.md), nothing is built.
9. **Code cleanup:** one debug seed instead of about 550, tests out of the released jar, and `graphify-out/` out of Git.
10. **More settings and translations.**
11. **Bigger, better and more varied buildings.** Ideas are collected in [BUILDINGLOOKPLAN.md](BUILDINGLOOKPLAN.md) under "For
    later versions", so they don't make the overhaul in 0.232.0 larger.
12. **New content:** the six epic structures ([EPICSTRUCTUREPLAN.md](EPICSTRUCTUREPLAN.md)), End lighting, and the Quark and bee
    quests.

## Done

Since 0.231.0, on 28 December 2026:

- Islands, villages and portal islands leave nearby builds alone: a seed makes room for everything it will build, or comes back
  with a message.
- Seeds respect land you may not build on, and adventure mode and spectators can't throw them.
- Smaller fixes: Trial Chamber gravel holds something, snow stays on stair roofs, raids stay on if you turn them back
  on, mushrooms no longer pop off, every villager has a bed, and the Pyromancer Tower's boss appears where it fits. (It wasn't
  meant to break blocks: it stood under too low a ceiling.)
- Test runs no longer fail at random on the farmstead's wheat ([#91](https://github.com/Gemberkoekje/Skyseed/pull/91)).
- An error while an island grows no longer crashes the server, and growing an island leaves an admin's `/forceload` alone ([#82](https://github.com/Gemberkoekje/Skyseed/pull/82)).
- The Mansion library's chest opens, and its carpets no longer pop off ([#87](https://github.com/Gemberkoekje/Skyseed/pull/87)).
- What the island check showed in the rebuilt buildings is repaired: Biomes We've Gone villages have their shops, trees stay out of
  buildings, and you can walk up to the Citadel ([#92](https://github.com/Gemberkoekje/Skyseed/pull/92)).
- Buildings: batches 2 to 17 ([#74](https://github.com/Gemberkoekje/Skyseed/pull/74) to [#87](https://github.com/Gemberkoekje/Skyseed/pull/87),
  [#94](https://github.com/Gemberkoekje/Skyseed/pull/94) to [#97](https://github.com/Gemberkoekje/Skyseed/pull/97), and [#99](https://github.com/Gemberkoekje/Skyseed/pull/99)).
- Sugar cane no longer grows where it would pop off ([#78](https://github.com/Gemberkoekje/Skyseed/pull/78)).
- Both modpacks are uploaded to CurseForge with Skyseed 0.231.0, and are now released from the repo ([#85](https://github.com/Gemberkoekje/Skyseed/pull/85), [#89](https://github.com/Gemberkoekje/Skyseed/pull/89)).
- Impossible quests in Grow Your Own World are fixed ([#71](https://github.com/Gemberkoekje/Skyseed/pull/71)).
- The [island check](island-check/README.md): see how an island turns out without opening the game ([#90](https://github.com/Gemberkoekje/Skyseed/pull/90)).
- No water runs off the Ocean Monument's island, no cactus pops off next to a building, and no dripstone comes loose in the caves of
  huge islands. The same check covers all plants on all islands ([#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- Zinc, inferium and prosperity grow at every height and in every biome that should have them, and an Immersive Engineering
  Excavator finds veins in the void ([#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- The older in-game checks are done, most of them by tests. [SIGNOFFPLAN.md](SIGNOFFPLAN.md) says what was checked, and what
  only a person can judge ([#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- GitHub also tests with Iron's Spells and Biomes We've Gone, checks that structure files match their code, and checks that every
  name of another mod that we use exists ([#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- `PLANOFPLANS.md` only lists what is really open ([#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- The tests with other mods take their versions from the modpack and also run on a modpack update. A weekly GitHub issue lists what's
  new for the modpacks, and Dependabot leaves mods alone ([modpack-tools/README.md](modpack-tools/README.md), [#100](https://github.com/Gemberkoekje/Skyseed/pull/100)).
- Test runs fail when a mod doesn't load, and GitHub tests the mods on the modpack's NeoForge version ([#90](https://github.com/Gemberkoekje/Skyseed/pull/90)).
