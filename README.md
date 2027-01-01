# Skyseed

A mod for **Minecraft 1.21.1 and 26.1.2** on **NeoForge**: a skyblock in which you grow your own world. Craft a Skyseed, throw it into
open air, and where it comes to rest an island grows.

> craft a Skyseed → throw it → a new island grows → harvest it → craft the next, pricier Skyseed

You start on a small island that was built by hand, so nobody can get stuck there. Everything after it is grown. Each recipe gives
another kind of island, and where you throw it counts too: the biome, the height and the dimension change what grows.

Players find everything about the game itself on the [project page](description.md).

## Ideas behind it

1. **A theme, but never the same twice.** Every island gets its own outline, plants and ores within its theme.
2. **The start is fixed, the rest grows.**
3. **New things to grow are data, not code.** An island, a recipe or an ore is a JSON file. See [the files of an island](docs/theme-files.md).

## Where to find what

| To know | Read |
|---|---|
| What the mod does for a player | [description.md](description.md), which is also the text of the CurseForge page |
| How the code works, and what is where | [MAP.md](MAP.md) |
| How to change an island or add one with a datapack | [docs/theme-files.md](docs/theme-files.md) |
| Which blocks of other mods grow where, and which don't | [docs/blocks-of-other-mods.md](docs/blocks-of-other-mods.md) |
| How to build, test and publish, add another mod or another Minecraft version | [docs/developing.md](docs/developing.md) |
| How to see an island or building without opening the game | [island-check/README.md](island-check/README.md) |
| How the icons and logos are drawn | [tools/icons/README.md](tools/icons/README.md) |
| What is next | [TODO.md](TODO.md) |
| The large plans, and decisions and rules that go for all of them | [PLANOFPLANS.md](PLANOFPLANS.md) |
| What changed in each version | [1.21.1](CHANGELOG_1.21.1.md) and [26.1.2](CHANGELOG_26.1.md) |
| The modpacks | [modpack-tools/README.md](modpack-tools/README.md), and below |

## Building

```sh
./gradlew :1.21.1:build                 # the jar for 1.21.1
./gradlew :26.1.2:build                 # the jar for 26.1.2
./gradlew runClient                     # the game with the mod
./gradlew :1.21.1:runGameTestServer     # the tests
```

Everything else is in [docs/developing.md](docs/developing.md).

## Settings

In the game: **Mods → Skyseed → Config**. The same settings are in two files in the `config` folder. On a server, only the server's own
`skyseed-common.toml` counts.

| Setting | File | Default | What it does |
|---|---|---|---|
| `preciseThrowMode` | `skyseed-client.toml` | `true` | Throw precisely, or in an arc. The throw mode key changes it too |
| `skyblockFirst` | `skyseed-client.toml` | `true` | A new world starts with the Skyblock world type chosen |
| `rareBuildings` | `skyseed-common.toml` | `1.0` | How often an island comes with a rare building, compared with normal (0 to 20) |
| `growingSpeed` | `skyseed-common.toml` | `1.0` | How fast islands grow, compared with normal (0.1 to 10) |
| `finds` | `skyseed-common.toml` | `true` | About one in three new islands in the Overworld has something small to find |
| `guideForNewPlayers` | `skyseed-common.toml` | `true` | Everybody gets the Almanac on their first visit to a world |
| `wildMeteorChance` | `skyseed-common.toml` | `0.01` | Chance of a small meteor on an ordinary island. Only does something, and is only on the screen, with Applied Energistics 2 |

## Languages

English, Dutch, German, French, Spanish, Brazilian Portuguese and Simplified Chinese, in `assets/skyseed/lang/`. The illustrated
guide and the menu of the debug seed are only in English. Found a mistake, or do you want to add a language? Open an issue or a pull
request.

## Working with other mods

None of them is needed. Their blocks only grow when the mod is there.

- **The guide:** [Modonomicon](https://www.curseforge.com/minecraft/mc-mods/modonomicon) or
  [Patchouli](https://www.curseforge.com/minecraft/mc-mods/patchouli). Without either you get a plain written book.
- **JEI** shows on which islands something grows, and everything that grows from a seed.
- **On our islands:** Create, Immersive Engineering, Applied Energistics 2, Mystical Agriculture and Agradditions, Quark, Silent Gear,
  Farmer's Delight and its add-ons, Iron's Spells, Oh The Biomes We've Gone and Sophisticated Backpacks.

An add-on can bring its own seeds, see [docs/theme-files.md](docs/theme-files.md).

## The modpacks

Both are for NeoForge 1.21.1, and are on CurseForge:

- **Grow Your Own World** ([`Modpack-growyourownworld/`](Modpack-growyourownworld/README.md)): the large one, built around Create, with
  Immersive Engineering, Applied Energistics 2, Mystical Agriculture and much more, and a quest book.
- **Skyseed, vanilla** ([`modpack-vanilla/`](modpack-vanilla/README.md)): the mod with some comfort, such as a map and a recipe viewer, and
  no new things to grow.

Both are checked, built and uploaded from here. The mods themselves aren't in the repository, only their numbers on CurseForge.
