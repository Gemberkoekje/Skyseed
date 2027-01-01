# Modpack tools

These scripts turn the CurseForge profile you play and test in into a modpack release. You never export by hand, and no
mod jar ever enters this repo: the pack only lists each mod's CurseForge project and file number, and the CurseForge app
downloads the mods for the player.

_To understand this, start by reading `pack.py` (the commands), then `../.github/workflows/modpack.yml` (what GitHub does with a
release) and `modpack-updates.yml` (the weekly look at new versions)._

## The packs

| Pack | Folder | Use `--pack` with | Tags |
| --- | --- | --- | --- |
| Skyseed - Grow your own world | `Modpack-growyourownworld/` | `grow` | `growyourownworld-v…` |
| SkySeed Vanilla | `modpack-vanilla/` | `vanilla` | `skyseed-vanilla-v…` |

`--pack` takes any part of the folder name that fits one pack. The steps below are for "Grow your own world"; for the other
pack, use its own `--pack` and tag. The vanilla pack has no quests, so the quest check skips it.

## Releasing a new version

1. Update the mods in the CurseForge app, start the game and test it, as always. Close the game.
2. Copy the pack from your profile to the repo. This also checks the mods and the quests:

   ```powershell
   python modpack-tools/pack.py sync --pack grow
   ```

   The first time, add `--profile "<profile folder>"`. It is remembered in this PC's git config.
3. Describe what changed in the pack itself in the pack's `CHANGELOG.md`, under `## [<version>]`. Skyseed's own changes and the
   list of changed mods are added by themselves. To see the whole text:

   ```powershell
   python modpack-tools/pack.py notes --version 0.231.0 --pack grow
   ```
4. Commit, open a pull request and merge it. GitHub repeats the checks and keeps a trial zip on the run's page.
5. Tag the merged commit on `main` and push the tag. GitHub builds the zip and uploads it to CurseForge:

   ```powershell
   git tag growyourownworld-v0.231.0-beta.1
   ```

   ```powershell
   git push origin growyourownworld-v0.231.0-beta.1
   ```

   A version ending in `-beta` or `-alpha` (with or without a number) is uploaded as a beta or alpha. Any other version is a release.

## Switching the upload on

Until you do this, a tag only builds the zip. In the repository's Settings → Secrets and variables → Actions:

| Kind | Name | Value |
| --- | --- | --- |
| Variable | `PUBLISH_MODPACKS` | `true` |
| Secret | `CURSEFORGE_TOKEN` | Already there for the mod. It must belong to an account that may upload to the pack's project. |

## Fixes made in the repo

Someone can fix a quest or a setting in the repo while your profile still has the old version. `sync` remembers how each
file looked last time, so it keeps such a fix and tells you about it. With the game closed, this copies the fixes to your
profile, after saving the old files in the profile's `pack-backups` folder:

```powershell
python modpack-tools/pack.py apply --pack grow
```

If a file changed on both sides, `sync` stops before writing anything. Compare the two, then choose with
`--prefer repo` or `--prefer profile`.

After changing quests or KubeJS scripts in the repo, run `python modpack-tools/pack.py quests --pack grow`. The quest check needs the
mod jars, so it runs on the PC. Its result goes into `pack.lock.json` with a fingerprint of what was checked, and GitHub
refuses a pack whose quests, scripts or mods changed after that.

The check also writes `quest-needs.txt`: per quest, everything you can't do without, whichever way you make things. When a mod
update changes a recipe, `sync` says which quests now need something else. Read the texts of those quests again. What the check
can't see is whether a text is right about amounts, or about how you use a machine.

- **A quest is wrong but its repair has to wait?** Put it under `questsLater` in `pack.json`: `same` for two quests that ask for the
  same thing, `help` for a missing "Not working?". Start the line with the number of the quest. The check says when a line can go.
  Right now there is none. The other rules have no exceptions.
- **A mod brings a block that only comes with an ordinary world?** The check names it, because our worlds are empty: nobody can ever get it. Give
  it an island in Skyseed. Until then, put it under `nowhereYet` in `pack.json`, below the name of its mod; the check says when a line can
  go. A block that nobody has to get goes under `leftOut` with the reason, such as a part of the mod that is switched off.
  - The files of a mod don't say everything it puts in a world: code does it too, and buildings have blocks of their own. So of a mod that
    changes worlds, the check looks at every block that can't be made from something else.
  - It can be wrong when a block grows or changes in code, such as a flower that bone meal makes taller. Look at the mod's code, and
    add that way to `MADE_BY_CODE` or `BWG_GROWS` in `questcheck.py`.
- **A new kind of machine?** The check says that it doesn't know the kind of recipe. Add it to `STATIONS` in `questneeds.py`. A
  machine that makes nothing, such as a battery, goes in `ALSO_MACHINES`.
- **Something everybody knows?** Add it to `OBVIOUS`.

## Updates

Every Monday GitHub looks up whether a mod, a pack or NeoForge has a newer version for the pack's Minecraft version, and keeps
that list in one issue, "Modpack updates". You only get a message when something new appears; betas and alphas are listed
without a message, unless the pack already uses one. When everything is up to date the issue closes, until the next update.

To see the list now, on your PC:

```powershell
python modpack-tools/pack.py updates
```

To skip a version on purpose, add it to the pack's `pack.json`. It stays quiet until there is something newer than that file:

```json
"skipUpdates": [
  { "project": 123456, "file": "some_mod-2.0.0.jar", "why": "breaks our recipes" }
]
```

The project number is in `pack.lock.json`. The lookup uses cfwidget.com, a free website that shows CurseForge's public file lists.
If more than one in ten mods get no answer, the workflow fails instead of saying that all is well.

## The mod's tests use these versions

GitHub also tests Skyseed together with six of these mods. The build takes their versions from this pack's `pack.lock.json`, so a
pull request with a modpack update runs those tests with the new versions before you merge it. Patchouli is the exception,
because the mod is compiled with it: a tool test says so when `patchouli_1.21.1` in `gradle.properties` has to follow.

## What gets checked

- Every mod has the mods and versions it needs, and no two mods rule each other out (Sodium and Embeddium, for example).
- Every quest can be finished with these mods.
- The quests tell the truth, so that nobody needs a wiki:
  - A machine, the Nether or the End gets its own quest before the quests that need it.
  - Everything else a quest can't do without, and that isn't obvious, is named in its text or in a quest before it.
  - Every quest has a text, and no two quests ask for the same thing. A question in "Stuck?" is a quest without
    steps, and has `disable_toast: true`, or every new player gets a message about it.
  - Every thing whose name stands in colour in a text is something you can get.
  - Every quest about a machine has a "Not working?".
  - Every link in a text goes somewhere: to a quest, to an item in JEI, to a page in the guide of Applied Energistics, or to a page of
    the Almanac that is open from the start. JEI doesn't show what AE2's own machines make, so those links go to its guide.
- Every block that a mod only puts in an ordinary world grows on one of our islands, or is on one of the lists
  `nowhereYet` (has to get an island) and `leftOut` (nobody has to get it, with the reason).
- The resource packs and the shader that the settings turn on are really in the pack; the game drops wrong names silently.
- No jars, zips, passwords, tokens or personal folder names are in the pack's settings.
- Settings that must stay as they are, listed under `mustStay` in `pack.json`. Skyseed's throw mode is one: it's a personal choice
  that the game saves in a file of the pack, so pressing V in the profile would otherwise change it for every new player.

Not checked: whether the game starts. Only step 1 shows that.

## Files

| File | What it is |
| --- | --- |
| `pack.py` | the commands |
| `jars.py` | reads mod jars, compares versions, checks dependencies |
| `questcheck.py`, `snbt.py` | can every quest be finished? And the parser for the quest files |
| `questneeds.py` | what does every quest need, and does the quest book say so in time? |
| `updates.py` | looks up newer versions and keeps the issue |
| `test_pack.py`, `test_questneeds.py` | tests: `python -m unittest discover -s modpack-tools` |
| `<pack>/pack.json` | the pack's name, CurseForge project, tag prefix, flagship mod, conflicts that another mod solves, settings that must stay, quests to repair later, blocks that nobody can get, and updates to skip |
| `<pack>/pack.lock.json` | written by `sync`: the exact mods, how each settings file looked, the quest check's result |
| `<pack>/mods.txt` | written by `sync`: the list of files, for people |
| `<pack>/quest-needs.txt` | written by `sync` and `quests`: what every quest needs, for people |

## Good to know

- Skyseed's part of the changelog is the bold first sentence of every change in `CHANGELOG_1.21.1.md`, for all versions
  since the previous pack. So write that sentence for players. Sentences about tests, documentation, debugging and other
  developer matters are left out, and so is every sentence with a name in `code` that isn't a `/command`
  (`NOT_FOR_PLAYERS` in `pack.py`). A part "### In short" goes first and is taken over completely.
- The zip holds what git tracks under `overrides/`. To keep a generated file out of the pack, add it to `.gitignore`.
- Grow Your Own World brings a short list for the order of JEI's tabs (`config/jei/client/recipe-category-sort-order.ini`), with
  Skyseed's two right after crafting. JEI adds the rest and writes the whole list back. That is why such files are ignored, and
  why this one was added by hand (`git add -f`): it goes in the zip, and `sync` and `apply` leave it alone.
- KubeJS keeps a private login token in `kubejs/config/web_server.json`. It is ignored and must stay that way. An export
  made with the CurseForge app does include it.
- Adding a pack: give its folder a `pack.json` with a `tagPrefix` of its own, add that tag and folder to
  `.github/workflows/modpack.yml`, and run `sync` with `--profile`. **A `tagPrefix` must never start with `v`:** every tag
  that does releases the mod. A test checks this.
