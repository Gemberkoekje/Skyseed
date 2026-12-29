# Skyseed

## Looking at islands and buildings

You can't open the game, but you can see what grows. After changing a structure or an island theme, run
`python island-check/check.py <theme>` (about a minute). It grows the real island on the test server and gives a report (dark
rooms, unreachable places, blocks that popped off, villagers without a bed) and pictures by day, by night and per floor.
Look at the pictures too. `python island-check/render.py out.png <structure>.nbt` draws one structure file in a second.
See `island-check/README.md` for biomes, seeds, rare structures, mods and 26.1.2.

## The map of the code: MAP.md

`MAP.md` says what is where and what is connected to what: how a throw becomes an island, where to change what, every class with
the classes it uses, and every building with its class and islands. **Start there** for any question about the code, then read the
files themselves: they are the truth, the map only shows the way.

**Always keep it up to date, in the same commit as the change:**

- Added, moved, renamed or removed a class, building or folder, or changed what uses what? Run `python tools/map.py`. It writes the
  names and connections, and says where you have to write a sentence.
- Changed what something does, or the order of the steps? Correct the sentences about it by hand. The script can't see that.
- Merge conflict in it? Keep the sentences of both sides and run the script.

GitHub checks this on every pull request: `build` fails when the map doesn't match the code.
