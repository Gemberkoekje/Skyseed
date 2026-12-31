"""Draws the icons of the mod.

    python tools/icons/draw.py                    every item icon and the meteorite core
    python tools/icons/draw.py hamlet huge_wild   only these
    python tools/icons/draw.py --logos            the logos of the mod and the modpacks (10 seconds)
    python tools/icons/draw.py --sheet sheet.png  changes nothing, but puts all icons in one large picture
    python tools/icons/draw.py --check            changes nothing, but fails if a file differs from its drawing

Needs Python with numpy and Pillow, like the island check. tools/icons/README.md says how to change an icon.
"""
import argparse
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.dont_write_bytecode = True
import buildings  # noqa: E402
import huge_seeds  # noqa: E402
import items  # noqa: E402
import meteorite_core  # noqa: E402
import seeds  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
TEXTURES = ROOT / 'src/main/resources/assets/skyseed/textures'
LOGO_FILES = {'skyseed': 'icon.png', 'skyseed-vanilla': 'modpack-vanilla/icon.png', 'growyourownworld': 'Modpack-growyourownworld/icon.png'}


def drawings():
    """Every picture by its name, and the file it belongs in."""
    icons = {**seeds.ICONS, **huge_seeds.ICONS, **buildings.ICONS, **items.ICONS}
    for name, image in icons.items():
        file = name if name.endswith(('_relic', '_edge')) else 'island_seed_' + name
        yield name, TEXTURES / 'item' / (file + '.png'), image
    for name, image in meteorite_core.PICTURES.items():
        yield name, TEXTURES / 'block' / (name + '.png'), image


def differs(file, image):
    if not file.exists():
        return True
    shipped = Image.open(file)
    return shipped.size != image.size or shipped.convert('RGBA').tobytes() != image.convert('RGBA').tobytes()


def sheet(pictures, file, columns=9, zoom=10):
    """Every icon large, on the grey of a slot, and next to its name at the size it has in the game."""
    wide, high = 16 * zoom + 10, 16 * zoom + 30
    out = Image.new('RGB', (wide * columns, high * -(-len(pictures) // columns)), (139, 139, 139))
    text = ImageDraw.Draw(out)
    for i, (name, _, image) in enumerate(pictures):
        x, y = wide * (i % columns), high * (i // columns)
        text.text((x + 3, y + 4), name, fill='white')
        for size, at in ((16 * zoom, (x + 5, y + 22)), (16, (x + wide - 20, y + 2))):
            shown = image.resize((size, size), Image.NEAREST)
            out.paste(shown, at, shown)
    out.save(file)


def main():
    options = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    options.add_argument('names', nargs='*')
    options.add_argument('--logos', action='store_true')
    options.add_argument('--sheet', metavar='FILE')
    options.add_argument('--check', action='store_true')
    options = options.parse_args()

    if options.logos:
        import logos
        pictures = [(name, ROOT / file, logos.logo(name)) for name, file in LOGO_FILES.items()]
        # the game shows the logo at 50 interface pixels high, and a larger file would look rough there
        pictures.append(('list of mods', ROOT / 'src/main/resources/skyseed.png', pictures[0][2].resize((256, 256), Image.LANCZOS)))
    else:
        pictures = list(drawings())
    unknown = set(options.names) - {name for name, *_ in pictures}
    if unknown:
        sys.exit(f"No drawing for {', '.join(sorted(unknown))}. There is one for: {', '.join(name for name, *_ in pictures)}")
    pictures = [picture for picture in pictures if not options.names or picture[0] in options.names]

    if options.sheet:
        sheet(pictures, options.sheet)
        return
    changed = [(file, image) for _, file, image in pictures if differs(file, image)]
    for file, image in changed:
        print(file.relative_to(ROOT).as_posix())
        if not options.check:
            image.save(file, optimize=True)
    print(f"{len(pictures)} drawings, {len(changed)} {'differ from their file' if options.check else 'files changed'}")
    if options.check and changed:
        sys.exit(1)


if __name__ == '__main__':
    main()
