"""Draws the pictures in the guide: the islands themselves, as they really grow, before a blue sky (or that of the Nether or End).

    python island-check/guide_pictures.py                     grow and draw them all (a few minutes)
    python island-check/guide_pictures.py forest hamlet       only these
    python island-check/guide_pictures.py --from <folder>     draw the .nbt files of an earlier run, without growing anything

They go to src/main/resources/assets/skyseed/textures/guide. Look at them before you commit them. The book shows the top left
200 by 200 of a texture of 256 by 256, so that is where a picture stands. See README.md.
"""
import argparse
import shutil
import subprocess
import sys
import tempfile
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

import render

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / 'src/main/resources/assets/skyseed/textures/guide'
SIZE, TEXTURE, COLOURS = 200, 256, 192

# The picture's name is that of the theme. After it: the biome it looks its best in, if that isn't the usual one (plains, nether
# wastes, End highlands), then the seed, and the side it is seen from.
ISLANDS = {name: ('', 1, 'SE') for name in '''ancient ancient_large aquarium aquatic aquatic_large bastion chorus_forest dragon_trophy
    dungeon dungeon_large end_city end_portal hamlet huge_ancient huge_aquatic huge_meteorite huge_rocky ladder_large ladder_small
    bridge_small meteorite meteorite_large nether_fortress nether_lava nether_lava_large nether_rocky nether_rocky_large outpost pasture
    piglin_trading_post poultry return_portal rocky rocky_large ruined_portal stable trade_post trial_chamber village_center
    wither_arena wool_farm'''.split()}
for biome, names in {
        'badlands': 'badlands badlands_large huge_badlands', 'desert': 'desert desert_large huge_desert desert_temple',
        'forest': 'forest forest_large huge_forest', 'snowy_plains': 'frozen frozen_large huge_frozen bridge_large', 'jungle': 'jungle_temple',
        'lush_caves': 'lush lush_large huge_lush', 'meadow': 'meadow meadow_large huge_meadow', 'swamp': 'witch_hut',
        'mushroom_fields': 'mushroom mushroom_large huge_mushroom', 'basalt_deltas': 'nether_basalt nether_basalt_large',
        'crimson_forest': 'nether_forest', 'warped_forest': 'nether_forest_large', 'soul_sand_valley': 'nether_soul nether_soul_large',
        'ocean': 'ocean_monument', 'dark_forest': 'woodland_mansion'}.items():
    for name in names.split():
        ISLANDS[name] = ('minecraft:' + biome, 1, 'SE')
# Where seed 1 happens to be a dull one.
for name, seed in {'badlands_large': 2, 'bridge_large': 2, 'forest_large': 3, 'meadow_large': 2, 'rocky_large': 2, 'village_center': 3}.items():
    ISLANDS[name] = (ISLANDS[name][0], seed, ISLANDS[name][2])

# Colours from the top of the sky to the bottom, the glow behind the island and how strong that is.
SKIES = {
    'minecraft:overworld': ('1f6fd6', '4fb0f5', 'bfeaff', 'fff6c8', .75),
    'minecraft:the_nether': ('4a141c', '8a2a26', 'c2502c', 'ffb45a', .5),
    'minecraft:the_end': ('15102b', '2a2150', '46367a', 'a98ae6', .45),
}
# The Nether and the End are dark, and on a small picture that is black.
LAMP = {'minecraft:the_nether': .3, 'minecraft:the_end': .35}
# What render.py can't draw, and what looks most like it from afar.
STAND_IN = {'minecraft:end_portal': ('minecraft:black_concrete', {}), 'minecraft:dragon_head': ('minecraft:black_concrete', {})}
CLOUDS = [(.03, .14, [(2, 4), (0, 8), (1, 8)]), (.78, .72, [(3, 3), (1, 6), (0, 9)])]


def sky(dimension, px):
    *colours, strength = SKIES[dimension]
    top, middle, low, glow = (np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], float) for c in colours)
    at = (np.arange(px) + .5) / px
    column = np.where((at < .5)[:, None], top + (middle - top) * (at / .5)[:, None], middle + (low - middle) * ((at - .5) / .5)[:, None])
    near = (np.clip(1 - np.hypot(at[None] - .5, at[:, None] - .42) / .55, 0, 1) ** 1.6 * strength)[..., None]
    out = Image.fromarray(np.clip(column[:, None] * (1 - near) + glow * near, 0, 255).astype(np.uint8)).convert('RGBA')
    if dimension == 'minecraft:overworld':
        unit, white = px / 47, Image.new('RGBA', out.size)
        for x, y, rows in CLOUDS:
            for i, (start, length) in enumerate(rows):
                corner = (int(x * px + start * unit), int(y * px + i * unit))
                white.paste((255, 255, 255, 235) if i < len(rows) - 1 else (214, 234, 250, 235),
                            (*corner, int(corner[0] + length * unit), int(corner[1] + unit)))
        out.alpha_composite(white)
    return out


def draw(job):
    name, file, out = job
    scene = render.Scene(file)
    scene.entities = []         # the drawing of a mob is only a box
    scene.blocks = {at: STAND_IN.get(block[0], block) for at, block in scene.blocks.items()}
    dimension = scene.data.get('dimension', 'minecraft:overworld')
    picture = render.Picture(scene, render.Blocks([render.game_jar('1.21.1')]), ISLANDS[name][2], width=900)
    picture.ambient = LAMP.get(dimension, picture.ambient)
    picture.draw()
    there = picture.depth < 1e9
    (top, left), (bottom, right) = np.argwhere(there).min(0), np.argwhere(there).max(0) + 1
    # draw() cuts its picture off with a border; do the same with where something is
    edge_top, edge_left = max(top - 12, 0), max(left - 12, 0)
    pixels = picture.pixels[top - edge_top:top - edge_top + bottom - top, left - edge_left:left - edge_left + right - left]
    island = Image.fromarray(np.dstack([np.clip(pixels, 0, 255), there[top:bottom, left:right] * 255.]).astype(np.uint8), 'RGBA')
    big = SIZE * 4
    fit = min(big * .92 / island.width, big * .92 / island.height)
    island = island.resize((max(1, round(island.width * fit)), max(1, round(island.height * fit))), Image.LANCZOS)
    whole = sky(dimension, big)
    whole.alpha_composite(island, ((big - island.width) // 2, (big - island.height) // 2))
    page = Image.new('RGB', (TEXTURE, TEXTURE))
    page.paste(whole.convert('RGB').resize((SIZE, SIZE), Image.LANCZOS), (0, 0))
    page.quantize(COLOURS, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG).save(Path(out) / f'{name}.png', optimize=True)
    return name


def file_of(name):
    """The name check.py gives the file of this island."""
    biome, seed, _ = ISLANDS[name]
    return f'{name}-{biome.split(":")[-1]}-{seed}.nbt'


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('islands', nargs='*', help='the themes to draw; all if left out')
    parser.add_argument('--from', dest='folder', help='a folder with the .nbt files of these islands')
    parser.add_argument('--out', default=str(OUT))
    args = parser.parse_args()
    unknown = [name for name in args.islands if name not in ISLANDS]
    if unknown:
        sys.exit(f'Not an island with a picture: {", ".join(unknown)}. There are: {", ".join(sorted(ISLANDS))}')
    names = args.islands or sorted(ISLANDS)
    Path(args.out).mkdir(parents=True, exist_ok=True)
    grown = Path(args.folder) if args.folder else Path(tempfile.mkdtemp(prefix='guide-pictures-'))
    if not args.folder:
        wanted = [f'{name}@{ISLANDS[name][0]}@{ISLANDS[name][1]}' for name in names]
        # A night with many islands in one world takes long, so a few at a time.
        for i in range(0, len(wanted), 12):
            subprocess.run([sys.executable, str(ROOT / 'island-check/check.py'), *wanted[i:i + 12], '--out', str(grown / 'reports')], check=True)
            for file in (grown / 'reports').glob('*/island.nbt'):
                shutil.copy2(file, grown / f'{file.parent.name}.nbt')
    with ProcessPoolExecutor() as pool:
        for name in pool.map(draw, [(name, str(find(grown, name)), args.out) for name in names]):
            print(name)


def find(folder, name):
    """Its file; without a biome the island check names it after the usual one."""
    exact = folder / file_of(name)
    if ISLANDS[name][0]:
        return exact
    found = sorted(folder.glob(f'{name}-*-{ISLANDS[name][1]}.nbt'))
    if not found:
        sys.exit(f'No island file for {name} in {folder}')
    return found[0]


if __name__ == '__main__':
    main()
