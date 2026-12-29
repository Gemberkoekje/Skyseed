# Skyseed

## Looking at islands and buildings

You can't open the game, but you can see what grows. After changing a structure or an island theme, run
`python island-check/check.py <theme>` (about a minute). It grows the real island on the test server and gives a report (dark
rooms, unreachable places, blocks that popped off, villagers without a bed) and pictures by day, by night and per floor.
Look at the pictures too. `python island-check/render.py out.png <structure>.nbt` draws one structure file in a second.
See `island-check/README.md` for biomes, seeds, rare structures, mods and 26.1.2.

## graphify

Knowledge graph at graphify-out/ (god nodes, communities, cross-file
relationships). If you generated one, an Obsidian vault lives at
graphify-out/obsidian/.

The graph is not in Git, so it only exists on a PC where somebody made it, and then in the main checkout, not in the
worktrees. No graph? Then skip the rules below and search the code. Making one is up to the user (`/graphify`).

INVOCATION: the `graphify` CLI may not be on PATH. The interpreter recorded at
graphify-out/.graphify_python always works — prefer it:
  bash:       "$(cat graphify-out/.graphify_python)" -m graphify <args>
  powershell: & (Get-Content graphify-out/.graphify_python) -m graphify <args>
(If that file is missing, run graphify once in this folder to recreate it.)

Rules:
- Codebase questions: run `... -m graphify query "<question>"` first (also
  `path "<A>" "<B>"`, `explain "<concept>"`). Every result line carries
  `src=<file>` — the real source. Use query to LOCATE, then Read/Edit the actual
  src= file. Never treat graph or vault text as the source of truth for a fix;
  it is derived and may lag the code.
- Staleness: the graph/vault reflect the last extraction and go stale on edit.
  `... -m graphify update .` re-runs AST and refreshes CODE-derived nodes cheaply
  (no API cost). Nodes from SEMANTIC extraction (docs, config/YAML, papers,
  images) are NOT refreshed by AST-only update — those need a full re-extract.
  So: code edits -> `update .`; doc/config edits -> re-extract, or treat the
  graph as describing the prior state.
- graphify-out/obsidian/ (if present) is the human entry point (open in
  Obsidian): _COMMUNITY_*.md per subsystem, [[wikilinks]] between notes,
  graph.canvas for the spatial view. For agent work prefer `query` — same
  relationships, already scoped, with real file paths.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review.
