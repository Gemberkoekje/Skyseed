# Modpack tools

These scripts turn the CurseForge profile you play and test in into a modpack release. You never export by hand, and no
mod jar ever enters this repo: the pack only lists each mod's CurseForge project and file number, and the CurseForge app
downloads the mods for the player.

_To understand this, start by reading `pack.py` (the commands), then `../.github/workflows/modpack.yml` (what GitHub does)._

## Releasing a new version

1. Update the mods in the CurseForge app, start the game and test it, as always. Close the game.
2. Copy the pack from your profile to the repo. This also checks the mods and the quests:

   ```powershell
   python modpack-tools/pack.py sync
   ```

   The first time, add `--profile "<profile folder>"`. It is remembered in this PC's git config.
3. Describe what changed in the pack itself in its `CHANGELOG.md`, under `## [<version>]`. Skyseed's own changes and the
   list of changed mods are added by themselves. To see the whole text:

   ```powershell
   python modpack-tools/pack.py notes --version 0.231.0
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
python modpack-tools/pack.py apply
```

If a file changed on both sides, `sync` stops before writing anything. Compare the two, then choose with
`--prefer repo` or `--prefer profile`.

After changing quests or KubeJS scripts in the repo, run `python modpack-tools/pack.py quests`. The quest check needs the
mod jars, so it runs on the PC. Its result goes into `pack.lock.json` with a fingerprint of what was checked, and GitHub
refuses a pack whose quests, scripts or mods changed after that.

## What gets checked

- Every mod has the mods and versions it needs, and no two mods rule each other out (Sodium and Embeddium, for example).
- Every quest can be finished with these mods.
- The resource packs and the shader that the settings turn on are really in the pack; the game drops wrong names silently.
- No jars, zips, passwords, tokens or personal folder names are in the pack's settings.

Not checked: whether the game starts. Only step 1 shows that.

## Files

| File | What it is |
| --- | --- |
| `pack.py` | the commands |
| `jars.py` | reads mod jars, compares versions, checks dependencies |
| `questcheck.py`, `snbt.py` | the quest check, and the parser for the quest files |
| `test_pack.py` | tests: `python -m unittest discover -s modpack-tools` |
| `<pack>/pack.json` | the pack's name, CurseForge project, tag prefix, flagship mod, and conflicts that another mod solves |
| `<pack>/pack.lock.json` | written by `sync`: the exact mods, how each settings file looked, the quest check's result |
| `<pack>/mods.txt` | written by `sync`: the list of files, for people |

## Good to know

- Skyseed's part of the changelog is the bold first sentence of every change in `CHANGELOG_1.21.1.md`, for all versions
  since the previous pack. So write that sentence for players. Sentences about tests, documentation, debugging and other
  developer matters are left out, and so is every sentence with a name in `code` that isn't a `/command`
  (`NOT_FOR_PLAYERS` in `pack.py`).
- The zip holds what git tracks under `overrides/`. To keep a generated file out of the pack, add it to `.gitignore`.
- KubeJS keeps a private login token in `kubejs/config/web_server.json`. It is ignored and must stay that way. An export
  made with the CurseForge app does include it.
- `sync` replaces `gen-mods-txt.ps1` for this pack. That script reads `overrides/mods`, which is empty now.
- Adding the vanilla-like pack: give it a `pack.json` with its own `tagPrefix`, run `sync --pack modpack-vanilla`, and give
  the workflow that tag and folder too. `check` wants a quest check, so that pack needs that step made optional first.
