"""The logos: the Forest Skyseed with a seedling for the mod, an island with it for SkySeed Vanilla, and an island with a windmill, a
wizard tower and wheat in front of a cog for Grow Your Own World.

The island is made of cubes. The seedling and the wheat are flat and in larger pixels, so that they stay clear in a small list.
"""
import math

import numpy as np
from PIL import Image, ImageFilter

from voxels import PITCH, RIGHT, Grid, around, cloud, colours, put, render, sky

SIZE = 1536  # drawn at this size, and then made smaller
DAY, DUSK = ('1f6fd6', '4fb0f5', 'bfeaff', 'fff6c8'), ('3b2f8f', '6f6fd8', 'ffc9a0', 'ffe9b0')
BIG_CLOUD, SMALL_CLOUD = [(2, 4), (0, 8), (1, 8)], [(3, 3), (1, 6), (0, 9)]


# ----- the seedling. Places are in blocks from the foot of the stem, x to the right and y up -----
GREENS = colours('2f7d1e', '459f27', '62c032', '86d93f', 'aeea56', 'd8f98a')
STEM = [(0, -.1), (0, .8), (0, 1.6), (0, 2.55)]
RIGHT_LEAF = [(.02, 2.45), (.55, 3.75), (2.1, 4.35), (3.75, 3.35)]
LEFT_LEAF = [(.02, 2.45), (-.25, 3.75), (-1.45, 4.75), (-3.05, 4.35)]


def curve(points, steps=140):
    t, p = np.linspace(0, 1, steps)[:, None], np.array(points, float)
    return (1 - t) ** 3 * p[0] + 3 * (1 - t) ** 2 * t * p[1] + 3 * (1 - t) * t ** 2 * p[2] + t ** 3 * p[3]


def beside(x, y, line):
    """How far along the line (0 to 1) every point is, and how far from it: above zero on the left of its direction."""
    best, index = np.full(x.shape, 1e9), np.zeros(x.shape, int)
    for i, (a, b) in enumerate(line):
        distance = (x - a) ** 2 + (y - b) ** 2
        closer = distance < best
        best[closer], index[closer] = distance[closer], i
    way = np.gradient(line, axis=0)
    way /= np.linalg.norm(way, axis=1)[:, None]
    side = np.where(way[index][..., 0] * (y - line[index][..., 1]) - way[index][..., 1] * (x - line[index][..., 0]) >= 0, 1, -1)
    return index / (len(line) - 1), np.sqrt(best) * side


def seedling(x, y):
    """Which green every point has, or -1 for nothing."""
    out = np.full(x.shape, -1.)
    t, d = beside(x, y, curve(STEM))
    wide = .215 - .03 * t + .05 * np.clip(1 - t * 5, 0, 1)
    inside = np.abs(d) < wide
    out[inside] = np.where(d > wide * .25, 3.3, np.where(d < -wide * .35, 1.2, 2.3))[inside]
    for points, width, up in ((LEFT_LEAF, .92, -1), (RIGHT_LEAF, 1.08, 1)):
        t, d = beside(x, y, curve(points))
        q = d * up  # above zero: the half that faces the sun
        wide = width * np.sin(np.pi * np.clip(t, 0, 1) ** .82) ** .85 * (1 - .12 * t)
        wide = np.where((t <= 0) | (t >= 1), 0, wide)
        inside, part = np.abs(q) < wide, np.abs(q) / np.maximum(wide, 1e-6)
        green = np.where(q > 0, 3.55 + .75 * part, 2.45 - .75 * part)
        green += .55 * np.sin(np.clip(t, 0, 1) * np.pi) - .35
        vein = np.abs(((t * 7 - part * 1.15) % 1) - .5) < .085
        green = np.where(vein & (part > .12) & (part < .86) & (t > .1) & (t < .86), green - .62, green)
        green = np.where((np.abs(q) < .068 * (1.25 - t)) & (t < .95), 5, green)
        green = np.where((wide - np.abs(q) < .085) & (q < 0), .55, green)
        green = np.where((wide - np.abs(q) < .085) & (q > 0), 4.7, green)
        out[inside] = green[inside]
    return out


def seedling_layer(cell, scale, foot):
    """The seedling in pixels of cell wide."""
    n, left, top = SIZE // cell + 2, foot[0] % cell, foot[1] % cell
    middle = (np.arange(n) - .5) * cell
    x, y = np.meshgrid(middle + left, middle + top)
    green = seedling((x - foot[0]) / scale, -(y - foot[1]) / scale)
    colour = GREENS[np.clip(np.round(green), 0, 5).astype(int)]
    small = Image.fromarray(np.dstack([colour, (green >= 0) * 255.]).astype(np.uint8), 'RGBA').resize((n * cell, n * cell), 0)
    out = Image.new('RGBA', (SIZE + 2 * cell, SIZE + 2 * cell))
    out.paste(small, (int(round(left)), int(round(top))))
    return out.crop((cell, cell, SIZE + cell, SIZE + cell))


def seedling_shadow():
    """The two leaves lying over the island, only to keep the sun away."""
    grid, near = Grid(.25), np.array([1, 0, 1]) / math.sqrt(2)
    for points, width in ((LEFT_LEAF, .8), (RIGHT_LEAF, .95)):
        for i, (x, y) in enumerate(curve(points, 60)):
            wide = width * math.sin(math.pi * (i / 59) ** .82)
            for q in np.linspace(-wide, wide, 12):
                grid.set(*np.floor((np.array([.5, 0, .5]) + RIGHT * x + near * q + [0, y * .9, 0]) * 4).astype(int), 'leaf')
    grid.box((1, 0, 2), (2, 8, 2), 'leaf')
    return grid


# ----- the wheat, drawn by hand: grains in pairs that point up and out -----
WHEAT = dict(zip('odmlhgy', colours('804c10', 'd08e22', 'f0b433', 'ffd650', 'fff0a0', '8f9a2c', 'c4ba40')))
PAIR = ['hl...lm', 'llm.lmd', '.lmdmd.']
EAR = ['...h...', '...l...', '..hlm..'] + PAIR * 3 + ['hl...lm', '.lmdmd.', '...d...']
# where each stalk stands, how long and how slanted it is, in pixels from back to front; the last says who stands behind
STALKS = [(-6, 2, 13, -3, True), (5, 2, 14, 3, True), (-10, -1, 7, -7, False), (10, -1, 7, 7, False), (0, -3, 10, 0, False)]
WHEAT_SIZE, WHEAT_FOOT = (56, 48), (28, 40)
FIELD = np.array([2.5, 0, 1.5])  # the middle of the field
# the same stalks in blocks, for their shadow: foot and top
SHADOWS = [(-.5, -.88, 3.05), (.5, .88, 3.2), (-1.0, -1.86, 2.35), (1.0, 1.86, 2.45), (0, 0, 2.95)]


def wheat():
    colour, filled = np.zeros((WHEAT_SIZE[1], WHEAT_SIZE[0], 3)), np.zeros((WHEAT_SIZE[1], WHEAT_SIZE[0]), bool)

    def pixel(x, y, value):
        if 0 <= x < WHEAT_SIZE[0] and 0 <= y < WHEAT_SIZE[1]:
            colour[y, x], filled[y, x] = value, True

    for foot, up, stem, lean, behind in STALKS:
        light, base = .9 if behind else 1, WHEAT_FOOT[1] - up

        def bend(height):
            return WHEAT_FOOT[0] + foot + int(round(lean * (height / (stem + len(EAR))) ** 1.6))

        stalk, ear = {}, {}
        for height in range(stem + 1):
            stalk[(bend(height), base - height)] = WHEAT['y'] * light
            stalk[(bend(height) + 1, base - height)] = WHEAT['g'] * light
        for i, row in enumerate(reversed(EAR)):
            for x, letter in enumerate(row):
                if letter != '.':
                    ear[(bend(stem + i) + x - 3, base - stem - i)] = WHEAT[letter] * light
        for x, y in ear:  # a dark edge, so that the ears stay apart
            for to in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if to not in ear:
                    pixel(*to, WHEAT['o'])
        for place, value in stalk.items():
            if place not in ear:
                pixel(*place, value)
        for place, value in ear.items():
            pixel(*place, value)
    return Image.fromarray(np.dstack([np.clip(colour, 0, 255), filled * 255.]).astype(np.uint8), 'RGBA')


def wheat_layer(cell, scale, foot):
    out = Image.new('RGBA', (SIZE, SIZE))
    out.paste(wheat().resize((WHEAT_SIZE[0] * cell, WHEAT_SIZE[1] * cell), 0),
              (int(foot[0] - (WHEAT_FOOT[0] + 1) * cell), int(foot[1] - WHEAT_FOOT[1] * cell)))
    return out


def wheat_shadow():
    grid = Grid(.25)
    for foot, top, height in SHADOWS:
        for t in np.linspace(0, 1, 24):
            for wide in ((0,) if t < .55 else (-.2, 0, .2)):
                place = FIELD + RIGHT * (foot + (top - foot) * t * t + wide) + [0, height * t * .85, 0]
                grid.set(*np.floor(place * 4).astype(int), 'leaf')
    return grid


# ----- what stands under them -----
def island(radius, depth, seed):
    grid, chance = Grid(), np.random.default_rng(seed)
    turn, around_it = chance.uniform(0, 6.28, 3), int(radius) + 2
    for x in range(-around_it, around_it + 1):
        for z in range(-around_it, around_it + 1):
            far, angle = math.hypot(x, z), math.atan2(z, x)
            edge = radius + .35 * math.sin(3 * angle + turn[0]) + .25 * math.sin(5 * angle + turn[1])
            if far > edge:
                continue
            thick = max(1, int(round(depth * (1 - (far / edge) ** 1.5) ** .85 + chance.uniform(-.5, .6)))) + (1 if far < edge - 1 else 0)
            for y in range(thick):
                earth = y > 0 and y <= 2 - (1 if chance.random() < .3 else 0)
                grid.set(x, -y - 1, z, 'grass' if y == 0 else 'dirt' if earth else 'stone' if y < 5 else 'deep')
    return grid


def forest_skyseed(radius=3.72, size=.5):
    """A ball of earth, with the grass hanging over it."""
    grid, n = Grid(size, (.5, -radius + .35, .5)), int(radius / size) + 1
    for x in range(-n, n + 1):
        for y in range(-n, n + 1):
            for z in range(-n, n + 1):
                place = (np.array([x, y, z]) + .5) * size
                if np.linalg.norm(place) <= radius:
                    angle = math.atan2(place[2], place[0])
                    rim = .35 + .5 * math.sin(3 * angle - .785) + .42 * math.sin(7 * angle - .785)
                    earth = place[1] > -radius * .55 + .2 * math.sin(5 * angle + 1.2)
                    grid.set(x, y, z, 'tuft' if place[1] > rim * .9 else 'dirt' if earth else 'stone')
    return grid


def disc(radius, reach, at=(0, 0)):
    return [(x, z) for x in range(-reach, reach + 1) for z in range(-reach, reach + 1) if math.hypot(x + .5, z + .5) <= radius]


def windmill(at):
    grid = Grid(.25, at)
    for y in range(18):
        for x, z in disc((1.45 + (1.0 - 1.45) * y / (4.6 * 4)) * 4, 9):
            grid.set(x, y, z, 'brick' if y < 4 else 'wall' if y % 8 else 'plank')
    for i in range(7):
        for x, z in disc((1.0 + .32) * 4 * (1 - i / 7.2), 9):
            grid.set(x, 18 + i, z, 'roof')
    for xs, ys, material in ((range(-2, 2), range(6), 'dark'), ((-1, 0), range(9, 12), 'glow')):  # the door and the window
        for x in xs:
            for y in ys:
                for z in range(3, 6):
                    if (x, y, z) in grid.cubes:
                        grid.set(x, y, z, material)
    middle, front = 16, 7
    grid.box((-1, middle - 1, 2), (0, middle, 6), 'dark')
    for i in range(4):
        angle = .35 + i * math.pi / 2
        along = np.array([math.cos(angle), math.sin(angle)])
        aside = np.array([-along[1], along[0]])
        for t in np.linspace(0, 3.1 * 4, 90):
            for q in np.linspace(-.6, 3.6, 20):
                place = along * t + aside * q
                cube = (int(math.floor(place[0])), int(math.floor(place[1] + middle)), front)
                if abs(q) <= .75:
                    grid.set(*cube, 'plank')
                elif t > 3.6 and cube not in grid.cubes:
                    grid.set(*cube, 'sail')
    grid.box((-1, middle - 1, front), (0, middle, front + 1), 'dark')
    return grid


def wizard_tower(at):
    grid = Grid(.25, at)
    for y in range(20):
        for x, z in disc((1.0 + (.28 if y < 3 or y >= 17 else 0)) * 4, 8):
            grid.set(x, y, z, 'brick')
    for i in range(15):
        bend = int(max(0, i - 9) * .5)
        for x, z in disc(max((1.0 + .55) * 4 * (1 - i / 15) ** 1.15, .8), 9):
            grid.set(x + bend, 20 + i, z - bend, 'purple' if i != 1 else 'gold')
    for xs, zs in (((-1, 0), (2, 3, 4)), ((2, 3, 4), (-1, 0))):
        for y in range(12, 16):
            for x in xs:
                for z in zs:
                    if (x, y, z) in grid.cubes:
                        grid.set(x, y, z, 'glow')
    return grid


def cog(cell=9):
    """A brass cog in pixels, lit from the upper left."""
    n, radius, hole = SIZE // cell + 1, .37, .2
    y, x = np.mgrid[0:n, 0:n]
    x, y = (x + .5) * cell / SIZE - .5, (y + .5) * cell / SIZE - .47
    far, angle = np.hypot(x, y), np.arctan2(y, x) + .13
    edge = radius + np.where(np.cos(angle * 12) > -.05, .07, 0)
    inside, lit = (far < edge) & (far > hole), (-x - y) / np.maximum(far, 1e-6) / 1.42
    brass, bright, dark, line = colours('d9983a', 'ffdf86', '8f5a1c', 'b87a2b')
    colour = brass * np.ones((n, n, 3)) * (1 + .16 * lit[..., None])
    colour[(abs(far - (radius - .035)) < .008) | (abs(far - (hole + .03)) < .008)] = line
    rim, lit = inside & ((far > edge - .014) | (far < hole + .012)), np.where(far < hole + .012, -lit, lit)
    colour[rim & (lit > 0)], colour[rim & (lit <= 0)] = bright, dark
    colour *= (1 + np.random.default_rng(2).choice([-.05, 0, 0, .05], (n, n)))[..., None]
    image = Image.fromarray(np.dstack([np.clip(colour, 0, 255), inside * 255.]).astype(np.uint8), 'RGBA')
    return image.resize((n * cell, n * cell), 0).crop((0, 0, SIZE, SIZE))


def without_crumbs(gear, picture, cell=8):
    """Takes away the small bits of the cog that only just stick out from behind the island."""
    n = SIZE // cell
    behind = np.array(gear.getchannel('A').resize((n, n), 0)) > 0
    front = np.array(picture.getchannel('A').filter(ImageFilter.MaxFilter(25)).resize((n, n), 0)) > 0
    out = behind & ~front
    seen, drop = np.zeros_like(out), np.zeros_like(out)
    for y, x in np.argwhere(out):
        if seen[y, x]:
            continue
        seen[y, x], todo, part = True, [(y, x)], []
        while todo:
            a, b = todo.pop()
            part.append((a, b))
            for to in ((a + 1, b), (a - 1, b), (a, b + 1), (a, b - 1)):
                if 0 <= to[0] < n and 0 <= to[1] < n and out[to] and not seen[to]:
                    seen[to] = True
                    todo.append(to)
        if len(part) < 60:
            for place in part:
                drop[place] = True
    if drop.any():  # what lies under the island next to a crumb goes too, or its edge would still show
        low = np.zeros_like(out)
        low[int(n * .80):, :int(n * .64)] = True
        drop |= low & behind & front
    gone = np.array(Image.fromarray((drop * 255).astype(np.uint8)).resize(gear.size, 0).filter(ImageFilter.MaxFilter(9))) > 0
    alpha = np.array(gear.getchannel('A'))
    alpha[gone] = 0
    gear.putalpha(Image.fromarray(alpha))
    return gear


# ----- the three logos -----
def flat(point):
    """Where a place in the world comes in the picture, in blocks from its middle."""
    across = (point[0] - point[2]) / math.sqrt(2)
    return across, -(point[1] * math.cos(PITCH) - (point[0] + point[2]) / math.sqrt(2) * .5)


def fitted(grids, shadows, box, foot, more=None):
    """Draws the grids so that they just fill the box. Also says how large a block is, and where the foot of the plant comes."""
    x0, y0, x1, y1 = [(v - 192) / 18 for v in render(grids, shadows, 384, 18).getchannel('A').getbbox()]
    if more:
        x0, y0, x1, y1 = min(x0, more[0]), min(y0, more[1]), max(x1, more[2]), max(y1, more[3])
    scale = min((box[2] - box[0]) * SIZE / (x1 - x0), (box[3] - box[1]) * SIZE / (y1 - y0))
    at = ((box[0] + box[2]) / 2 - (x0 + x1) / 2 * scale / SIZE, (box[1] + box[3]) / 2 - (y0 + y1) / 2 * scale / SIZE)
    return render(grids, shadows, SIZE, scale, at), scale, (at[0] * SIZE + foot[0] * scale, at[1] * SIZE + foot[1] * scale)


def with_plant(picture, plant, blur, line, colour):
    picture.paste(Image.new('RGBA', picture.size, colour), (0, 0), around(plant.getchannel('A'), blur, line, 1.2))
    picture.alpha_composite(plant)
    return picture


def background(colours_of_sky):
    image = sky(SIZE, *colours_of_sky)
    for x, y, unit, rows in ((.02, .16, 30, BIG_CLOUD), (.78, .72, 30, SMALL_CLOUD), (.04, .80, 22, SMALL_CLOUD)):
        cloud(image, x, y, unit, rows)
    return image


def with_seedling(ground, colours_of_sky):
    foot = flat((.5, 0, .5))
    y, x = np.mgrid[-6:1:.05, -5:5:.05]
    leaf = seedling(x, -y) >= 0
    room = (x[leaf].min() + foot[0], y[leaf].min() + foot[1], x[leaf].max() + foot[0], y[leaf].max() + foot[1])
    picture, scale, at = fitted([ground], [seedling_shadow()], (.10, .05, .90, .95), foot, room)
    plant = seedling_layer(int(round(scale / 8)), scale, at)
    return put(background(colours_of_sky), with_plant(picture, plant, 5, 40, (20, 52, 40, 255)))


def grow_your_own_world():
    land = island(5.6, 6.8, 8)
    for x in range(1, 4):
        for z in range(0, 3):
            if (x, -1, z) in land.cubes:
                land.set(x, -1, z, 'field')
    grids = [land, windmill((-1.7, 0, 1.2)), wizard_tower((3.0, 0, -2.4))]
    picture, scale, at = fitted(grids, [wheat_shadow()], (.15, .12, .85, .95), flat(FIELD))
    picture = with_plant(picture, wheat_layer(int(round(scale / 8)), scale, at), 4, 40, (64, 38, 20, 255))
    behind = put(background(DUSK), without_crumbs(cog(), picture), outline=12, colour=(40, 24, 52), halo=(255, 236, 190, 120))
    return put(behind, picture)


LOGOS = {
    'skyseed': lambda: with_seedling(forest_skyseed(), DAY),
    'skyseed-vanilla': lambda: with_seedling(island(4.4, 6.8, 3), DUSK),
    'growyourownworld': grow_your_own_world,
}


def logo(name, size=512):
    return LOGOS[name]().convert('RGB').resize((size, size), Image.LANCZOS)
