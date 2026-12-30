# SkySeed Vanilla (CurseForge modpack)

**Skyseed** with a curated **quality-of-life** mod set and no content mods, on NeoForge **1.21.1**. On CurseForge:
[skyseed-vanilla](https://www.curseforge.com/minecraft/modpacks/skyseed-vanilla).

## Layout

```
modpack-vanilla/
├── pack.json          name, CurseForge project and release tag, for the pack tools
├── pack.lock.json     the exact mods and settings of the last sync (written by the tools)
├── mods.txt           the same mod list, for people (written by the tools)
├── CHANGELOG.md       what changed in the pack itself, per version
├── modlist.md         why each mod is in the pack, and which side it runs on
├── icon.png           the picture on CurseForge, put there by hand
├── CONFIG.md          the settings that were tuned; Vein Mining is the important one
└── overrides/         the settings that are copied into the player's profile
```

`manifest.json` and `gen-mods-txt.ps1` are from before the pack tools and are no longer used.

## Update and release it

Update and test the mods in the CurseForge profile, then sync it and push a `skyseed-vanilla-v<version>` tag. The mods
themselves never go into this repo. [`modpack-tools/README.md`](../modpack-tools/README.md) has every step; use
`--pack vanilla`.

## Skyseed integration

- **No Skyseed code changes.** The guide backends (Modonomicon preferred, Patchouli legacy) are the only optional integrations this pack could ship, and both degrade gracefully (written-book fallback). Skyseed's other first-party compat (BWG / Mystical Agriculture / Create / Farmer's Delight) is inert without those mods, so it's invisible here.
- Because Skyseed uses **only vanilla blocks**, JEI shows its recipes, Jade IDs every island block, Vein Mining mines island ores/logs, and Xaero's maps the islands — all with zero patching.

## Client vs. server (if you host)

- **Server-side:** Vein Mining, Fast Leaf Decay, Clumps, FerriteCore, ModernFix, Patchouli, Framework (+ Skyseed).
- **Client-only:** Xaero's (×2), JEI, Jade, AppleSkin, Mouse Tweaks, Controlling, Catalogue, Configured, Embeddium, EntityCulling, FPS Reducer.
- For single-player none of this matters — install everything.
