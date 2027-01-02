# Island check

See what an island looks like in the game without opening the game. The headless test server grows real islands, and these
scripts turn them into a text report and pictures. Made for Claude sessions that work on buildings, but anybody can use it.

_To understand this, start by reading `check.py` (the command), then
`../src/main/java/dev/gemberkoekje/skyseed/islandcheck/IslandExport.java` (what happens on the server)._

## Using it

```powershell
python island-check/check.py hamlet village_center@minecraft:desert@7
```

An island is `theme@biome@seed@rare structure@find@shape@height`, and all but the theme may be left out. Without a biome it grows in plains,
nether wastes or the End highlands; without a seed it uses seed 1. A part of the name of the rare structure or the find (one of
the small things to come across) is enough. With `any` as the find it gets whichever comes; without one it gets none. A shape is
`terraces`, `crescent`, `ring`, `broken`, `points` or `spiral`; without one the island has the ordinary shape.

| Command | What it does |
| --- | --- |
| `check.py --list` | All themes with their rare structures, and which mod or biome those need; and all finds |
| `check.py forest@@1@@camp desert@@2@@any` | With something to find; `find.png` shows it from close by |
| `check.py meadow_large@@1@@@ring` | With a shape |
| `check.py ancient@@1@@@@-30` | Deep down, where many islands have other ores; without it the height is 120 |
| `check.py hamlet dungeon --seeds 3` | Seeds 1, 2 and 3 of both |
| `check.py huge_rocky@@1@ie_factory --mods immersiveengineering` | With mods from the modpack profile, their libraries included |
| `check.py stable --minecraft 26.1.2` | On the other Minecraft version |

It takes about a minute, whether it is one island or eight, so ask for everything you want to see at once. The first run after
changing the Minecraft or NeoForge version takes a few minutes longer. It needs Python with numpy and Pillow, and doesn't use the
graphics card. Don't start two checks at the same time in the same checkout.

Each island gets a folder in `build/island-check/` (or `--out`):

- `report.txt`: blocks per mod, where the doors, chests, beds and spawners are, what the signs say, which rooms are dark, where a
  villager can't walk to, which mobs spawned, what popped off, who found no bed at night, and a plan of the largest floors with their light.
- `day.png` and `night.png`: the whole island from two sides, with its real light.
- `floor-<height>.png`: the largest floors with the roof taken off. Orange is dark, red is out of reach.
- `island.nbt`: all of it as data, for a closer look.

The report names positions. To see one from close by, without what is above it:

```powershell
python island-check/render.py near.png build/island-check/hamlet-plains-1/island.nbt --near 13,15,7 --views SE,NW,TOP
```

`render.py` also draws a structure file without growing anything. That takes a second, but there is no light, no ground and no
random layout. For blocks of a mod, add `--jar` with that mod's jar.

```powershell
python island-check/render.py stable.png src/main/resources/data/skyseed/structure/stable/stable.nbt
```

## The pictures in the guide

`guide_pictures.py` draws the picture of every island for the guide, in `src/main/resources/assets/skyseed/textures/guide/`. It
grows them first, twelve at a time, so all 72 take a while; name the islands you changed to do only those. The list at its top
says in which biome each one grows, from which seed and from which side you see it. If you have the `island.nbt` files already,
put them in one folder as `<theme>-<biome>-<seed>.nbt` and give it with `--from`.

```powershell
python island-check/guide_pictures.py hamlet stable
```

## How to read the results

- **It reports, it doesn't judge.** A dark dungeon or a loft without a ladder can be on purpose. Only lines with `PROBLEM`
  are nearly always wrong.
- **Out of reach** means that a villager from outside finds no way in. They open wooden doors, but don't climb ladders and don't
  open iron doors, trapdoors or fence gates. Tops of furniture and beams show up here too.
- **`LEFT OUT`** means that an island had no room for the find you asked for. The others did grow. Ask for another seed.
- **The same request gives the same layout**, because the place in the world is worked out from the request. Grass, flowers,
  open doors and where the mobs stand still differ a little. So you can compare before and after a change to a building.
- **The pictures are simple.** Signs, banners and mobs are plain boxes. A bright magenta block is one without a normal
  model; the report names them. Chests, beds, stairs and other blocks do show the right way round.
- **The world is empty and flat** around the island. What a second island does to a first is not tested.

## Decisions and pitfalls

- **Not part of the gametests.** It is a run of its own (`runIslandCheck`), so it neither slows them down nor changes their
  number, and it isn't in the mod we ship.
- **It uses the theme with all overrides mixed in** (`Themes.resolve`). Reading the theme alone leaves out everything that
  comes from other mods, without any warning. Check the `Blocks:` line of the report to see that a mod's blocks are there.
- **`--mods` also uses the modpack's NeoForge version.** Some mods don't load on the older one Skyseed is built with.
- **A test server that can't load a mod stops with "success".** That's why `build.gradle` checks the log for "All … required
  tests passed", for this run and for `runGameTestServer`.
- **On 1.21.1 a gametest belongs to the namespace of its template**, not of its class. Hence the copy of the empty test room in
  `data/skyseed_islands`.
- **No mod jars in the repo.** They're copied from the profile to `versions/1.21.1/run-islands/mods`, which Git ignores.

## Files

| File | What it is |
| --- | --- |
| `check.py` | The command: starts the server, then the report and pictures |
| `render.py` | Draws islands and structure files |
| `report.py` | Writes the report |
| `guide_pictures.py` | Draws the pictures for the guide |
| `../src/main/java/…/islandcheck/IslandExport.java` | Grows the islands and writes down what is there |
| `../src/main/java/…/gametest/IslandCheck.java` | Starts it on 1.21.1 |
| `../src/main/java/…/gametest_26_1_2/SkyseedTests.java` | Starts it on 26.1.2 |
| `../build.gradle` | The `islandCheck` run, and the check that tests really ran |
