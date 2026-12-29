# Planned notes — open items only

## What's left
- **#70 Waystone drop-compat** — UNSCOPED: decide the interaction (which mod, drop conditions/rate) and build it.
  No code exists yet.

## Reference (standing)
- The `SkyseedVoidChunkGenerator` no-ops biome decoration + structure starts in the void dims, so any
  TerraBlender biome/structure mod is safe — biomes flow into theming, nothing decorates or generates uninvited.
  The one exception is the tag `skyseed:data_only`: features in it still run, because they only note something down and
  place no blocks. Immersive Engineering's mineral veins are in it; without them an Excavator finds nothing.
