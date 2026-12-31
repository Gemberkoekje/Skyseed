"""Draws small worlds of cubes for the logos: every cube has its own grain, the sun throws shadows, and corners are darker."""
import math
import zlib

import numpy as np
from PIL import Image, ImageFilter


def colours(*codes):
    return np.array([[int(code[i:i + 2], 16) for i in (0, 2, 4)] for code in codes], float)


# four shades each: the usual one first, the rarest last
MATERIALS = {
    'grass': colours('6fcf3a', '7edb46', '5fbd31', '8ee655'), 'dirt': colours('8a5a34', '7a4d2b', '996640', '6d4426'),
    'stone': colours('8b93a1', '7b8391', '9aa3b0', '6c7482'), 'deep': colours('5a6070', '4d5362', '666d7e', '444a58'),
    'field': colours('6b4528', '5c3a20', '7a5030', '4f3019'), 'brick': colours('a9b0bd', '989fad', 'b8bfca', '8a91a0'),
    'wall': colours('f1e6cf', 'e7dabf', 'f7eedb', 'ddceb0'), 'plank': colours('a8703c', '98632f', 'b77e48', '8c5a2b'),
    'roof': colours('c8483a', 'b83d31', 'd85748', 'a93529'), 'purple': colours('8a4fd8', '7a42c6', '9b62e6', '6c37b4'),
    'sail': colours('fffaf0', 'f4ecdc', 'ffffff', 'ece2cf'), 'dark': colours('3a2a20', '33241b', '433127', '3a2a20'),
    'gold': colours('ffc94a', 'ffd867', 'f0b236', 'ffe38c'), 'glow': colours('ffe27a', 'ffd95c', 'ffeb9c', 'ffe27a'),
}
MATERIALS['tuft'] = MATERIALS['grass']  # grass on every side; 'grass' itself shows the earth under it
OFTEN = [.46, .24, .2, .1]
SAMPLES, PIXELS = 8, 4  # along a side of a cube: how often the light is worked out, and how many pixels of grain there are
SIDES = {  # which way it looks, its corner, and the directions along its picture; and how much light it gets
    'top': ((0, 1, 0), (0, 1, 0), (1, 0, 0), (0, 0, 1), 1.0),
    'left': ((0, 0, 1), (0, 1, 1), (1, 0, 0), (0, -1, 0), .86),
    'right': ((1, 0, 0), (1, 1, 1), (0, 0, -1), (0, -1, 0), .62),
}
PITCH = math.radians(30)
FORWARD = np.array([-math.cos(PITCH) / math.sqrt(2), -math.sin(PITCH), -math.cos(PITCH) / math.sqrt(2)])
RIGHT = np.array([1, 0, -1]) / math.sqrt(2)
UP = np.cross(RIGHT, FORWARD)
SUN = np.array((-.35, 1.0, .62)) / np.linalg.norm(np.array((-.35, 1.0, .62)))


class Grid:
    """Cubes of one size."""

    def __init__(self, size=1.0, origin=(0, 0, 0)):
        self.size, self.origin, self.cubes = size, np.array(origin, float), {}

    def set(self, x, y, z, material):
        self.cubes[(int(x), int(y), int(z))] = material

    def box(self, start, end, material):
        for x in range(start[0], end[0] + 1):
            for y in range(start[1], end[1] + 1):
                for z in range(start[2], end[2] + 1):
                    self.cubes[(x, y, z)] = material

    def prepare(self):
        cubes = np.array(list(self.cubes))
        self.low = cubes.min(0) - 1
        self.filled = np.zeros(cubes.max(0) - self.low + 2, bool)
        self.filled[tuple((cubes - self.low).T)] = True

    def solid(self, points):
        index = np.floor((points - self.origin) / self.size).astype(int) - self.low
        inside = ((index >= 0) & (index < self.filled.shape)).all(-1)
        out = np.zeros(inside.shape, bool)
        out[inside] = self.filled[tuple(index[inside].T)]
        return out


def render(grids, shadows, size, scale, at=(.5, .5)):
    """A picture of the grids. shadows are grids that you don't see, but that do keep the sun away."""
    blocking = [*grids, *shadows]
    for grid in blocking:
        grid.prepare()
    along = (np.arange(SAMPLES) + .5) / SAMPLES
    faces = []
    for grid in grids:
        for (x, y, z), material in grid.cubes.items():
            for side, (normal, corner, across, down, light) in SIDES.items():
                if (x + normal[0], y + normal[1], z + normal[2]) not in grid.cubes:
                    faces.append((material, side, light, (np.array([x, y, z], float) + corner) * grid.size + grid.origin,
                                  np.array(across, float) * grid.size, np.array(down, float) * grid.size, np.array(normal, float), (x, y, z)))
    corners, acrosses, downs, normals = (np.array([face[i] for face in faces]) for i in (3, 4, 5, 6))
    points = (corners[:, None, None] + acrosses[:, None, None] * along[None, None, :, None] + downs[:, None, None] * along[None, :, None, None]
              + normals[:, None, None] * .02)

    flat = points.reshape(-1, 3)
    shadow = np.zeros(len(flat), bool)
    for far in np.arange(.12, 16, .16):
        for grid in blocking:
            shadow |= grid.solid(flat + SUN * far)
    shadow = shadow.reshape(points.shape[:3])

    # corners are darker: how much is filled close by, in the half in front of the face
    directions = np.random.default_rng(1).normal(size=(22, 3))
    directions /= np.linalg.norm(directions, axis=1)[:, None]
    near = np.zeros(points.shape[:3])
    for direction in directions:
        away = np.where((normals @ direction)[:, None] < 0, -direction, direction)[:, None, None]
        hit = np.zeros(points.shape[:3], bool)
        for far in (.25, .6, 1.05):
            for grid in blocking:
                hit |= grid.solid(points + away * far)
        near += hit
    open_air = 1 - .62 * near / len(directions)

    image, depth = np.zeros((size, size, 3)), np.full((size, size), 1e9)
    for i, (material, side, light, corner, across, down, _, cube) in enumerate(faces):
        chance = np.random.default_rng(zlib.crc32(repr((cube, side, material)).encode()))
        grain = MATERIALS[material][chance.choice(4, (PIXELS, PIXELS), p=OFTEN)]
        if material == 'grass' and side != 'top':
            hanging = chance.integers(1, 3, PIXELS)
            earth = MATERIALS['dirt'][chance.choice(4, (PIXELS, PIXELS), p=OFTEN)]
            grain = np.where((np.arange(PIXELS)[:, None] < hanging)[..., None], grain, earth)
        colour = np.repeat(np.repeat(grain, SAMPLES // PIXELS, 0), SAMPLES // PIXELS, 1)
        if material != 'glow':
            bright = light * open_air[i]
            bright = np.where(shadow[i], bright * .66, bright)
            warm = np.clip((bright - .35) / .6, 0, 1)[..., None]  # yellow in the sun, blue in the shade
            colour = colour * bright[..., None] * (np.array([1.05, 1.0, .93]) * warm + np.array([.80, .92, 1.14]) * (1 - warm))
        three = np.array([corner, corner + across, corner + down])
        px, py, far = three @ RIGHT * scale + size * at[0], -(three @ UP) * scale + size * at[1], three @ FORWARD
        back = np.linalg.inv(np.array([[px[1] - px[0], px[2] - px[0]], [py[1] - py[0], py[2] - py[0]]]))
        xs, ys = (np.array([p[0], p[1], p[2], p[1] + p[2] - p[0]]) for p in (px, py))
        x0, x1 = max(int(xs.min()), 0), min(int(xs.max()) + 2, size)
        y0, y1 = max(int(ys.min()), 0), min(int(ys.max()) + 2, size)
        if x1 <= x0 or y1 <= y0:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1) + .5 - px[0], np.arange(y0, y1) + .5 - py[0])
        s, t = back[0, 0] * gx + back[0, 1] * gy, back[1, 0] * gx + back[1, 1] * gy
        here = far[0] + s * (far[1] - far[0]) + t * (far[2] - far[0])
        mask = (s >= -1e-3) & (s <= 1.001) & (t >= -1e-3) & (t <= 1.001) & (here < depth[y0:y1, x0:x1] - 1e-6)
        shown = colour[np.clip((t * SAMPLES).astype(int), 0, SAMPLES - 1), np.clip((s * SAMPLES).astype(int), 0, SAMPLES - 1)]
        image[y0:y1, x0:x1][mask] = shown[mask]
        depth[y0:y1, x0:x1][mask] = here[mask]
    return Image.fromarray(np.dstack([np.clip(image, 0, 255), (depth < 1e8) * 255.]).astype(np.uint8), 'RGBA')


def sky(size, top, middle, low, glow, glow_height=.42, strength=.75):
    top, middle, low, glow = colours(top, middle, low, glow)
    y = (np.arange(size) + .5) / size
    column = np.where((y < .5)[:, None], top + (middle - top) * (y / .5)[:, None], middle + (low - middle) * ((y - .5) / .5)[:, None])
    image = np.repeat(column[:, None], size, 1)
    weight = (np.clip(1 - np.hypot(y[None] - .5, y[:, None] - glow_height) / .55, 0, 1) ** 1.6 * strength)[..., None]
    return Image.fromarray(np.clip(image * (1 - weight) + glow * weight, 0, 255).astype(np.uint8)).convert('RGBA')


def cloud(image, x, y, unit, rows):
    """rows: where each row starts and how long it is, in units."""
    size, layer = image.width, Image.new('RGBA', image.size, (0, 0, 0, 0))
    for i, (start, length) in enumerate(rows):
        colour = (255, 255, 255, 235) if i < len(rows) - 1 else (214, 234, 250, 235)
        layer.paste(colour, (int(x * size + start * unit), int(y * size + i * unit), int(x * size + (start + length) * unit), int(y * size + (i + 1) * unit)))
    image.alpha_composite(layer)


def around(alpha, blur, limit, soft):
    """The shape, a little wider: for an outline."""
    return alpha.filter(ImageFilter.GaussianBlur(blur)).point(lambda v: 255 if v > limit else 0).filter(ImageFilter.GaussianBlur(soft))


def put(background, picture, outline=15, colour=(18, 34, 66), halo=(255, 255, 255, 110)):
    """The picture on the background, with an outline and a soft light around it."""
    line = around(picture.getchannel('A'), outline * .62, 34, 1.5)
    light = line.filter(ImageFilter.GaussianBlur(42)).point(lambda v: v * halo[3] // 255)
    out = background.copy()
    out.paste(Image.new('RGBA', background.size, halo[:3] + (255,)), (0, 0), light)
    out.paste(Image.new('RGBA', background.size, colour + (255,)), (0, 0), line)
    out.alpha_composite(picture)
    return out
