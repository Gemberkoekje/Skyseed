# Building, testing and publishing

How to build Skyseed, run its tests, put out a new version, and add another mod or another Minecraft version.

_To understand this, start by reading "Two Minecraft versions from one source" in [MAP.md](../MAP.md#two-minecraft-versions-from-one-source),
then `build.gradle` and `.github/workflows/build.yml`. For the modpacks, see [modpack-tools/README.md](../modpack-tools/README.md)._

- [Building](#building)
- [Testing](#testing)
- [Testing with other mods](#testing-with-other-mods)
- [What GitHub does](#what-github-does)
- [Publishing](#publishing)
- [Adding a Minecraft version](#adding-a-minecraft-version)

## Building

One source, two versions of Minecraft (1.21.1 and 26.1.2), through Stonecutter. `:<version>:<task>` does something for one version.

```sh
./gradlew :1.21.1:build     # the jar for 1.21.1
./gradlew :26.1.2:build     # the jar for 26.1.2
./gradlew chiseledBuild     # every version
./gradlew runClient         # the game, with the version that is active in stonecutter.gradle.kts
```

- 1.21.1 needs JDK 21 and 26.1.2 needs JDK 25. Gradle downloads the one you don't have.
- The first time takes long, because Gradle fetches Minecraft and NeoForge and decompiles them.
- Your own path to Java belongs in the `gradle.properties` of your user folder and never in ours, or nobody else can build.
- The build shows all warnings (`-Xlint:all`) but doesn't stop on them.
- The build files began as the [example of NeoForge](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle).

**Mods that are there while you develop.** Patchouli and Modonomicon (both for the guide) come along by default, where they exist for that
version. With `-PnoOptionalDeps` they stay away, to see that Skyseed also works alone; the jar is the same. JEI only comes with `-PwithJei`,
because it asks for a newer NeoForge than the oldest one we support.

## Testing

```sh
./gradlew :1.21.1:runGameTestServer                      # all tests on one version
./gradlew :26.1.2:runGameTestServer
./gradlew chiseledRunGameTestServer                      # all tests on every version
./gradlew :1.21.1:runGameTestServer -PtestStart=random   # the same tests on other islands
./gradlew :1.21.1:runGameTestServer -PnoOptionalDeps     # without the mods for the guide
```

Which runs a pull request needs is in [CLAUDE.md](../CLAUDE.md#testing-before-a-pull-request). Which test belongs in which folder is in
[MAP.md](../MAP.md#two-minecraft-versions-from-one-source).

- **The same islands on every run.** What grows follows from the place in the world, and Minecraft's test server starts at a random one.
  `TestPlaces` gives every test a place of its own that never changes, so a failure can be repeated and comes from the change itself.
- **Every run starts with an empty world,** or the islands of the last run would still stand there.
- **Other islands:** `-PtestStart=random` writes its start number in the log, and `-PtestStart=<number>` grows those islands again.
- **Two tests about animals** (`a_waiting_cat_and_dog_stay_between_sheep` and `a_fox_stays_until_somebody_disturbs_it`) are skipped on
  GitHub, where they failed now and then. Your own runs are the only check on them.
- **The golden master:** a few islands are compared with a stored result, for each version its own. If it changes and you didn't mean to
  change how islands grow, something is wrong.
- **How much the tests cover** (1.21.1): `./gradlew gameTestCoverage` writes `build/reports/jacoco/gameTestCoverage/html/index.html`.
- **To see an island or building** without opening the game, use the [island check](../island-check/README.md).

**What only a person can judge.** Tests and pictures don't say:

- how it feels: whether oil, zinc and shale are easy enough to find, and how long an Excavator takes to pay off;
- how it looks with the shaders on, because the pictures of the island check don't use them;
- how the aircraft flies;
- how the quest book reads on the screen. Whether its quests can be finished is checked by `pack.py`.

## Testing with other mods

Our islands name blocks of other mods, and skip them when the mod isn't there. The ordinary tests check that those names are in our data.
These load the real mod and check that its blocks really stand on an island (1.21.1 only, because the mods don't exist for 26.1.2):

```sh
./gradlew :1.21.1:runGameTestServer -PwithCreate        # with one mod
./gradlew :1.21.1:runGameTestServer -PwithContentMods   # with all of them
```

The flags are in the table `contentMods` at the top of `build.gradle`. **There is no version to keep up to date:** the mods, the libraries they
need and NeoForge come from the list of our modpack, [pack.lock.json](../Modpack-growyourownworld/pack.lock.json), so the tests run on
what players have.

`ModDataTests` looks at whichever mods are loaded: every name of theirs that we use exists, and every ore grows at every height.

**To add a mod:**

1. It has to be in the modpack. Add `with<Mod>: '<mod id>'` to the table; what the mod needs comes along by itself.
2. Write a test `<mod><Thing>ActuallyPlaces` in `SkyseedGameTests`. Copy `createZincOreActuallyPlaces`: it stops at once when the mod isn't
   loaded, plans an island and looks for the block in `IslandPlan.blocks()`. That works for ores, plants and liquids alike.
   - Look for the mod's id and a word (`create:` and `zinc`), not for the exact name. The tests stand at about Y -60, so an ore there is
     the deepslate kind.
3. Run all tests with the mod. A test that says that something of ours does nothing without the mod now fails: let it stop at once when the
   mod is loaded.
4. Add a line to the matrix of `content-integration` in `build.yml`.

## What GitHub does

All in `.github/workflows/`.

| Workflow | When | What |
|---|---|---|
| `build.yml` | Every pull request, `main` and version tags | Builds the jars, runs all tests and publishes on a tag |
| `random-islands.yml` | Once a week | All tests on random islands, and once more with all other mods; opens an issue if one fails |
| `modpack.yml`, `modpack-updates.yml` | Changes to a modpack; once a week | See [modpack-tools/README.md](../modpack-tools/README.md) |

- **`main` requires two checks:** `build`, which waits for the jars and all tests, and `Tests with other mods`.
- Every version is tested with and without the mods for the guide, each on a machine of its own, because two servers on one machine take
  twice as long. The versions come from `settings.gradle`.
- **A change that can't touch the mod skips all that:** the modpacks, `docs/`, `images/`, the tools and the `.md` files at the top. The list is
  in the job `changes`. The tests with other mods still run if a modpack got another version of a mod.
- `build` also fails when [MAP.md](../MAP.md) doesn't match the code. `python tools/map.py` brings it up to date.

## Publishing

1. Raise `mod_version` in `gradle.properties` and write a `## [<version>]` part in the changelog of each Minecraft version that changed. A
   version whose changelog has no such part isn't put on CurseForge again.
2. Merge it, and push the tag `v<version>`.
3. GitHub builds and tests everything, makes a release with all jars, and uploads each jar to CurseForge. The text there is every part of
   the changelog since the file that CurseForge already has.
4. The text of the CurseForge page itself is [description.md](../description.md). It has to be put there by hand.

After that come the modpacks, see [modpack-tools/README.md](../modpack-tools/README.md).

**To set up CurseForge** (Settings → Secrets and variables → Actions on GitHub):

| Kind | Name | Value |
|---|---|---|
| Variable | `CURSEFORGE_PROJECT_ID` | The number on the mod's CurseForge page. Without it nothing goes to CurseForge |
| Secret | `CURSEFORGE_TOKEN` | A token from [the author pages](https://authors-old.curseforge.com/account/api-tokens). A key from console.curseforge.com doesn't work, because it can only read |

## Adding a Minecraft version

Most of it is settings and a list of compile errors. The data comes along by itself, because a name that a version doesn't have is skipped.
Keep the other versions passing at every step.

1. **Name it.** Add it to `versions(...)` in `settings.gradle`, and its numbers to `gradle.properties` at the top level: `mc_<v>`, `mcrange_<v>`,
   `neo_<v>`, `neorange_<v>` and `java_<v>`. Only if they exist for that version: `parchment_mc_<v>`, `parchment_<v>`, `patchouli_<v>`,
   `modonomicon_<v>`, `jei_<v>` and `neo_for_jei_<v>`. Not in `versions/`: Stonecutter makes that folder anew every time.
   - Begin `neorange_` at exactly the NeoForge that you tested. Even a small step can break the mod: one built on 26.1.2 doesn't run
     on 26.1.0.
2. **Compile it:** `./gradlew :<v>:compileJava`. It fails until step 3 is done; that is where the work begins.
3. **Repair the errors in `compat/`** where you can (`Ids`, `Id`, `Lookup`, `Jigsaw`, `Entities`, `Players`), and otherwise with `//? if >=<v> {`
   in the file itself. The code of the active version stays uncommented.
   - Expect them in reading and writing entities, `SavedData`, recipes, loot modifiers, game rules, where players appear, models, keys, and
     mobs whose class moved.
   - What it was for 26.1.2, with the solution for each, is in parts 2.6 and 2.7 of the
     [old plan](https://github.com/Gemberkoekje/Skyseed/blob/d97b70c16b22c1d8ae8e3b160f9a4e2369ecf28f/REFACTORPLAN.md#26-the-2612-compile--the-live-api-delta-reference-catalog).
   - A class that got another name everywhere can't be hidden behind one `//?`. Keep it inside `compat/`, and use the plain text of an
     id everywhere else.
   - See what really changed in the game itself and in the sources of NeoForge, not in the changelogs. Those were wrong for 26.1.2.
4. **Tests.** The way tests are written changed in 1.21.5. If the new version fits an existing suite, let it use that; otherwise give it a
   `gametest_<v>` folder. `build.gradle` says which version leaves out which folder. `gametest_common/` comes along by itself.
   - Each version has its own golden master. While a result is missing, the log says `[golden] CAPTURE` with the number to store. Never
     change that of another version. Only if versions ever share one suite does that list need the version as a key (**#57**).
5. **Things that only exist there.** A block in a theme needs nothing. A whole seed of its own needs: a `//?` round its entry in `ModItems`,
   its recipe in `recipes/_modern_only/`, a tag instead of the item in its advancements, and `"required": false` in the tag
   `#skyseed:skyseeds`. An item that doesn't exist stops the whole datapack from loading; a tag that doesn't exist is just empty.
   - A block of the game that gets another name would need two versions of the data. That hasn't happened yet (**#58**).
6. **Check the void.** Worlds must still start empty, in all three dimensions. The ids `skyseed:void`, `skyseed:void_nether` and
   `skyseed:void_end` can't change.
7. **Publish it.** Add it to the matrix of the job `curseforge` in `build.yml`, with its changelog and its Java. The rest of GitHub reads the
   list in `settings.gradle`.
