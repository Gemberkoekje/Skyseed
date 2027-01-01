# The icons

Every icon here is drawn by hand or by a small script, pixel by pixel. No image generator is used, and nothing is copied from
Minecraft or another mod.

## Change an icon

1. Find it. The file says which kind it is:

   | File | What is in it |
   |---|---|
   | `seeds.py` | The small and the Large seeds of a landscape |
   | `huge_seeds.py` | The Huge seeds |
   | `buildings.py` | The seeds that grow a building |
   | `items.py` | Relics, edges, ladders and bridges |
   | `meteorite_core.py` | The three meteorite cores |
   | `logos.py` | The logos of the mod and both modpacks; `voxels.py` draws their cubes |

2. Change its letters. Every letter is one pixel, a dot is empty, and the list of colours is at the top of `pixels.py`. For the seeds you
   only draw what lies on top; the ball or the island under it is made of the colours beside it.
3. Run `python tools/icons/draw.py`. It only writes the files that changed. With `--sheet sheet.png` it puts all icons in one picture
   instead, so that you can look first. The logos are drawn with `--logos`.

It needs Python with numpy and Pillow, like the [island check](../../island-check/README.md).

## Icons without a drawing here

These were shaded by scripts that aren't kept, so change the picture itself: the guide, the debug seed, the shard of a portal frame, and
the seeds `forest`, `forest_large`, `rocky` and `explore`. They are in `src/main/resources/assets/skyseed/textures/item/`.
