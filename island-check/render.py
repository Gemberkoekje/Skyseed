"""Draws blocks the way the game does, but simply: the game's own block models and textures, seen from a corner, on the CPU.

Takes an island written by the island check, with its real light, or a plain structure file:

    python island-check/render.py picture.png src/main/resources/data/skyseed/structure/stable/stable.nbt --views SE,NW

Needs numpy and Pillow. What it draws in its own simple way: mobs, signs, banners, water, and blocks without a model.
"""
import argparse
import gzip
import io
import json
import math
import struct
import sys
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
AIR = {'air', 'cave_air', 'void_air', 'structure_void', 'jigsaw', 'barrier', 'light'}
VIEWS = {'SE': (-1, -1), 'NW': (1, 1), 'NE': (-1, 1), 'SW': (1, -1), 'TOP': (0, 0)}    # where the viewer stands
STAND, INDOORS, DARK, OUT_OF_REACH = 1, 2, 4, 8     # IslandExport.java


# ===== reading files =====

class _Reader:
    """Minecraft's binary NBT format."""

    def __init__(self, raw):
        self.raw, self.at = raw, 0

    def number(self, kind):
        size = struct.calcsize('>' + kind)
        value = struct.unpack_from('>' + kind, self.raw, self.at)[0]
        self.at += size
        return value

    def text(self):
        size = self.number('H')
        self.at += size
        return self.raw[self.at - size:self.at].decode('utf-8', 'replace')

    def value(self, tag):
        if 1 <= tag <= 6:
            return self.number('bhiqfd'[tag - 1])
        if tag == 7:
            size = self.number('i')
            self.at += size
            return np.frombuffer(self.raw, np.int8, size, self.at - size)
        if tag == 8:
            return self.text()
        if tag == 9:
            kind = self.number('b')
            return [self.value(kind) for _ in range(self.number('i'))]
        if tag == 10:
            found = {}
            while (kind := self.number('b')) != 0:
                name = self.text()
                found[name] = self.value(kind)
            return found
        kind, size = ('>i4', 4) if tag == 11 else ('>i8', 8)
        count = self.number('i')
        self.at += count * size
        return np.frombuffer(self.raw, kind, count, self.at - count * size)


def read_nbt(path):
    raw = Path(path).read_bytes()
    reader = _Reader(gzip.decompress(raw) if raw[:2] == b'\x1f\x8b' else raw)
    kind = reader.number('b')
    reader.text()
    return reader.value(kind)


class Scene:
    """Blocks by position, and for a grown island also its light, its mobs and where one can walk."""

    def __init__(self, path):
        data = read_nbt(path)
        self.data = data
        self.light = 'grid' in data
        if self.light:
            sx, sy, sz = (int(v) for v in data['dim'])
            self.size = (sx, sy, sz)
            palette = [(p['Name'], p.get('Properties', {})) for p in data['palette']]
            solid = np.array([p[0].split(':')[1] not in AIR for p in palette])
            grid = data['grid'].reshape(sy, sz, sx)
            self.blocks = {(int(x), int(y), int(z)): palette[grid[y, z, x]] for y, z, x in np.argwhere(solid[grid])}
            self.block_light, self.sky_light, self.places = (
                data[k].reshape(sy, sz, sx) for k in ('block_light', 'sky_light', 'places'))
            self.entities = data['entities']
        else:
            self.size = tuple(data['size'])
            palette = [(p['Name'], p.get('Properties', {})) for p in data.get('palette') or data['palettes'][0]]
            self.blocks = {tuple(b['pos']): palette[b['state']] for b in data['blocks']
                           if palette[b['state']][0].split(':')[1] not in AIR}
            self.entities = []

    def name(self, pos):
        return self.blocks.get(pos, ('minecraft:air',))[0]


# ===== shapes =====

def _turn(axis, degrees):
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    return np.array({'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]],
                     'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis])


# The corners of each side in the order the game lays a texture on them: top left, bottom left, bottom right, top right.
CORNERS = {'down': [(0, 0, 1), (0, 0, 0), (1, 0, 0), (1, 0, 1)], 'up': [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)],
           'north': [(1, 1, 0), (1, 0, 0), (0, 0, 0), (0, 1, 0)], 'south': [(0, 1, 1), (0, 0, 1), (1, 0, 1), (1, 1, 1)],
           'west': [(0, 1, 0), (0, 0, 0), (0, 0, 1), (0, 1, 1)], 'east': [(1, 1, 1), (1, 0, 1), (1, 0, 0), (1, 1, 0)]}
OUTWARD = {'down': (0, -1, 0), 'up': (0, 1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0)}
CLOCKWISE = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
FROM_SOUTH = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
WHOLE = [(0, 0), (0, 1), (1, 1), (1, 0)]


def _default_uv(side, a, b):
    (x0, y0, z0), (x1, y1, z1) = a, b
    return {'down': (x0, 16 - z1, x1, 16 - z0), 'up': (x0, z0, x1, z1), 'north': (16 - x1, 16 - y1, 16 - x0, 16 - y0),
            'south': (x0, 16 - y1, x1, 16 - y0), 'west': (z0, 16 - y1, z1, 16 - y0),
            'east': (16 - z1, 16 - y1, 16 - z0, 16 - y0)}[side]


def _plain(colour):
    texture = np.empty((1, 1, 4), np.float32)
    texture[0, 0] = (*colour, 255)
    return texture


def _box(a, b, colour, turn=np.eye(3)):
    """A box in one colour, from a to b in sixteenths of a block."""
    quads = []
    for side, corners in CORNERS.items():
        q = np.array([[b[i] if c[i] else a[i] for i in range(3)] for c in corners], float) / 16
        quads.append(((q - .5) @ turn.T + .5, WHOLE, _plain(colour), turn @ np.array(OUTWARD[side], float), None, None))
    return quads


def _move(x, y, z):
    m = np.eye(4)
    m[:3, 3] = (x, y, z)
    return m


def _turn4(axis, degrees):
    m = np.eye(4)
    m[:3, :3] = _turn(axis, degrees)
    return m


PIXELS = np.diag([1 / 16, 1 / 16, 1 / 16, 1.])


def _sheet_box(texture, u, v, corner, size, matrix):
    """A box of the kind chests, beds and heads are made of, with its sides unfolded on a texture sheet from (u, v)."""
    if texture is None:
        return []
    height, width = texture.shape[:2]
    (x, y, z), (w, h, d) = corner, size
    far = (x + w, y + h, z + d)
    X, Y, Z = far
    sides = [([(X, y, Z), (x, y, Z), (x, y, z), (X, y, z)], (u + d, v, u + d + w, v + d)),
             ([(X, Y, z), (x, Y, z), (x, Y, Z), (X, Y, Z)], (u + d + w, v + d, u + d + 2 * w, v)),
             ([(x, y, z), (x, y, Z), (x, Y, Z), (x, Y, z)], (u, v + d, u + d, v + d + h)),
             ([(X, y, z), (x, y, z), (x, Y, z), (X, Y, z)], (u + d, v + d, u + d + w, v + d + h)),
             ([(X, y, Z), (X, y, z), (X, Y, z), (X, Y, Z)], (u + d + w, v + d, u + 2 * d + w, v + d + h)),
             ([(x, y, Z), (X, y, Z), (X, Y, Z), (x, Y, Z)], (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h))]
    middle = (matrix @ np.array([x + w / 2, y + h / 2, z + d / 2, 1]))[:3]
    quads = []
    for corners, (u0, v0, u1, v1) in sides:
        q = (np.c_[np.array(corners, float), np.ones(4)] @ matrix.T)[:, :3]
        uv = [(u1 / width, v0 / height), (u0 / width, v0 / height), (u0 / width, v1 / height), (u1 / width, v1 / height)]
        q, uv = q[[0, 3, 2, 1]], [uv[0], uv[3], uv[2], uv[1]]
        normal = np.cross(q[1] - q[0], q[3] - q[0])
        normal = normal / np.linalg.norm(normal)
        quads.append((q, uv, texture, -normal if normal @ (q.mean(0) - middle) < 0 else normal, None, None))
    return quads


HEADS = {'wither_skeleton': 'skeleton/wither_skeleton', 'skeleton': 'skeleton/skeleton', 'zombie': 'zombie/zombie',
         'creeper': 'creeper/creeper'}
CHESTS = {'chest': 'normal', 'trapped_chest': 'trapped', 'ender_chest': 'ender'}
# Plants whose texture is grey: the game colours them by biome. These are the plains colours.
TINTS = {'spruce_leaves': (97, 153, 97), 'birch_leaves': (128, 167, 85), 'lily_pad': (32, 128, 48), 'vine': (72, 181, 24),
         # Sophisticated Backpacks: the leather and the border of a backpack; a sleeping bag can have any colour, and is always green here.
         'backpack': ((204, 97, 58), (98, 46, 26)), 'sleeping_bag': (94, 124, 22)}
# Models that a mod puts together in code, by the files it takes for that.
TOGETHER = {'sophisticatedbackpacks:block/backpack': [f'sophisticatedbackpacks:block/backpack_{part}'
                                                      for part in ('base', 'straps', 'front_pouch', 'left_pouch', 'right_pouch')]}
GRASS, LEAVES = (124, 189, 107), (119, 171, 47)
MOBS = {'villager': (190, 140, 95), 'cow': (90, 60, 40), 'pig': (240, 160, 160), 'sheep': (235, 235, 235),
        'chicken': (250, 250, 250), 'horse': (150, 100, 60), 'donkey': (120, 100, 85), 'cat': (230, 150, 60),
        'wolf': (200, 200, 200), 'iron_golem': (215, 205, 195), 'witch': (80, 50, 110), 'item': (255, 235, 90)}
OTHER_MOB, UNKNOWN_BLOCK = (200, 60, 200), (255, 0, 255)


class Blocks:
    """Turns block states into quads: corners, texture coordinates, texture, normal, side that hides it, tint."""

    def __init__(self, jars):
        self.where = {}
        for jar in reversed([zipfile.ZipFile(j) for j in jars]):    # the first jar wins
            self.where.update(dict.fromkeys(jar.namelist(), jar))
        self.models, self.textures, self.quads_of, self.full_of = {}, {}, {}, {}
        self.unknown = set()    # drawn as a magenta box

    def _json(self, kind, name):
        space, path = name.split(':') if ':' in name else ('minecraft', name)
        file = f'assets/{space}/{kind}/{path}.json'
        return json.loads(self.where[file].read(file)) if file in self.where else None

    def _image(self, name):
        if name not in self.textures:
            space, path = name.split(':') if ':' in name else ('minecraft', name)
            file, image = f'assets/{space}/textures/{path}.png', None
            if file in self.where:
                image = Image.open(io.BytesIO(self.where[file].read(file))).convert('RGBA')
                if '/' in path and not path.startswith('entity/'):
                    image = image.crop((0, 0, image.width, image.width))    # the first frame of a moving texture
                image = np.asarray(image, np.float32)
            self.textures[name] = image
        return self.textures[name]

    @staticmethod
    def _grey(image):
        seen = image[image[..., 3] > 0][:, :3]
        return not len(seen) or np.ptp(seen, axis=1).mean() < 12

    def _model(self, name):
        if name not in self.models:
            model, textures, elements = self._json('models', name) or {}, {}, None
            if 'parent' in model:
                inherited, elements = self._model(model['parent'])
                textures.update(inherited)
            textures.update(model.get('textures', {}))
            self.models[name] = (textures, model.get('elements', elements))
        return self.models[name]

    def _special(self, name, state):
        """Blocks the game draws in code instead of from a model."""
        block, facing = name.split(':')[1], state.get('facing', 'north')
        if block in CHESTS and name.startswith('minecraft:'):
            half = state.get('type', 'single')
            sheet = self._image(f'entity/chest/{CHESTS[block]}{"" if half == "single" else "_" + half}')
            m = _move(.5, .5, .5) @ _turn4('y', -FROM_SOUTH[facing]) @ _move(-.5, -.5, -.5) @ PIXELS
            x, w = {'single': (1, 14), 'left': (0, 15), 'right': (1, 15)}[half]
            lock, lock_w = {'single': (7, 2), 'left': (0, 1), 'right': (15, 1)}[half]
            return (_sheet_box(sheet, 0, 19, (x, 0, 1), (w, 10, 14), m) + _sheet_box(sheet, 0, 0, (x, 9, 1), (w, 5, 14), m)
                    + _sheet_box(sheet, 0, 0, (lock, 7, 15), (lock_w, 4, 1), m))
        if block.endswith('_bed') and name.startswith('minecraft:'):
            sheet, head = self._image('entity/bed/' + block[:-4]), state.get('part') == 'head'
            m = (_move(0, .5625, 0) @ _turn4('x', 90) @ _move(.5, .5, .5) @ _turn4('z', 180 + FROM_SOUTH[facing])
                 @ _move(-.5, -.5, -.5) @ PIXELS)
            quads = _sheet_box(sheet, 0, 0 if head else 22, (0, 0, 0), (16, 16, 6), m)
            for v, x, y in ((6, 0, 0), (18, 13, 0)) if head else ((0, 0, 13), (12, 13, 13)):
                quads += _sheet_box(sheet, 50, v, (x, y, 6), (3, 3, 3), m)
            return quads
        for mob, sheet in HEADS.items():
            if block in (f'{mob}_skull', f'{mob}_head', f'{mob}_wall_skull', f'{mob}_wall_head'):
                wall = 'wall' in block
                out = OUTWARD[facing] if wall else (0, 0, 0)
                yaw = FROM_SOUTH[facing] + 180 if wall else int(state.get('rotation', 0)) * 22.5
                m = (_move(.5 - out[0] / 4, .25 if wall else 0, .5 - out[2] / 4) @ _turn4('y', -yaw)
                     @ np.diag([-1, -1, 1, 1.]) @ PIXELS)
                return _sheet_box(self._image('entity/' + sheet), 0, 0, (-4, -8, -4), (8, 8, 8), m)
        turn = _turn('y', -CLOCKWISE.get(facing, 0))
        if block.endswith('chest'):
            return _box((1, 0, 1), (15, 14, 15), (150, 100, 40), turn) + _box((7, 7, 0), (9, 11, 1), (220, 220, 220), turn)
        if block.endswith('_sign') or block.endswith('_banner'):
            return _box((1, 6, 7), (15, 14, 9), (170, 140, 90), turn)
        if block in ('water', 'lava'):
            return _box((0, 0, 0), (16, 14, 16), (50, 90, 220) if block == 'water' else (240, 110, 20))
        return None

    def quads(self, block):
        name, state = block
        key = (name, tuple(sorted(state.items())))
        if key not in self.quads_of:
            quads = self._special(name, state) or self._modelled(name, state)
            if not quads:
                self.unknown.add(name)
                quads = _box((2, 2, 2), (14, 14, 14), UNKNOWN_BLOCK)
            self.quads_of[key] = quads
        return self.quads_of[key]

    def _parts(self, name, state):
        def fits(when):
            if 'OR' in when:
                return any(fits(w) for w in when['OR'])
            if 'AND' in when:
                return all(fits(w) for w in when['AND'])
            return all(state.get(k, '') in str(v).lower().split('|') for k, v in when.items())

        found = self._json('blockstates', name) or {}
        first = lambda choice: choice[0] if isinstance(choice, list) else choice
        for wanted, choice in found.get('variants', {}).items():
            if all(state.get(w.split('=')[0]) == w.split('=')[1] for w in wanted.split(',') if '=' in w):
                return [first(choice)]
        return [first(p['apply']) for p in found.get('multipart', []) if fits(p.get('when', {}))]

    def _modelled(self, name, state):
        block, quads = name.split(':')[1], []
        for part in [{**part, 'model': model} for part in self._parts(name, state) for model in TOGETHER.get(part['model'], [part['model']])]:
            textures, elements = self._model(part['model'])
            turn = _turn('y', -part.get('y', 0)) @ _turn('x', -part.get('x', 0))
            for element in elements or []:
                a, b, tilt = element['from'], element['to'], element.get('rotation')
                for side, face in element.get('faces', {}).items():
                    texture = face.get('texture')
                    while isinstance(texture, str) and texture.startswith('#'):
                        texture = textures.get(texture[1:])
                    texture = texture.get('sprite') if isinstance(texture, dict) else texture
                    texture = self._image(texture) if texture else None
                    if texture is None or side not in CORNERS:
                        continue
                    q = np.array([[b[i] if c[i] else a[i] for i in range(3)] for c in CORNERS[side]], float)
                    if tilt and tilt.get('angle'):
                        origin = np.array(tilt['origin'], float)
                        q = (q - origin) @ _turn(tilt['axis'], tilt['angle']).T
                        if tilt.get('rescale'):
                            grow = 1 / math.cos(math.radians(abs(tilt['angle'])))
                            q *= np.array([1 if axis == tilt['axis'] else grow for axis in 'xyz'])
                        q += origin
                    u0, v0, u1, v1 = face.get('uv') or _default_uv(side, a, b)
                    uv, spin = [(u0, v0), (u0, v1), (u1, v1), (u1, v0)], face.get('rotation', 0) // 90
                    uv = [(uv[(i + spin) % 4][0] / 16, uv[(i + spin) % 4][1] / 16) for i in range(4)]
                    tint = TINTS.get(block, LEAVES if 'leaves' in block else GRASS) if 'tintindex' in face else None
                    if tint and 'leaves' in block and not self._grey(texture):
                        tint = None    # cherry leaves are pink already: the game only colours grey ones
                    if tint and isinstance(tint[0], tuple):
                        tint = tint[min(face['tintindex'], len(tint) - 1)]
                    hidden = None
                    if face.get('cullface') in OUTWARD:
                        hidden = tuple(int(round(v)) for v in turn @ np.array(OUTWARD[face['cullface']], float))
                    quads.append(((q / 16 - .5) @ turn.T + .5, uv, texture, turn @ np.array(OUTWARD[side], float), hidden, tint))
        return quads

    def full(self, block):
        """Whether the block hides what is behind it."""
        name, state = block
        key = (name, tuple(sorted(state.items())))
        if key not in self.full_of:
            see_through = any(part in name for part in ('glass', 'leaves', 'ice', 'spawner', 'grate', 'vault'))
            sides = [q for q in self.quads(block) if q[4] is not None and (np.ptp(q[0], axis=0) > .999).sum() == 2]
            self.full_of[key] = not see_through and len(sides) >= 6 and all(q[2][..., 3].min() > 250 for q in sides)
        return self.full_of[key]


# ===== light =====

def _curve(level):
    level = np.asarray(level, float) / 15
    return level / (4 - 3 * level)


def _colour(block, sky, night, ambient):
    """The game's light map at the default brightness setting: warm block light, bluish sky light."""
    day = .2 if night else 1.
    lamp, sun = np.minimum(_curve(block) * 1.5, 1.5), _curve(sky) * (day * .95 + .05)
    red = sun * (.35 + .65 * day) if night else sun
    colour = np.stack([lamp + red, lamp * ((lamp * .6 + .4) * .6 + .4) + red, lamp * (lamp * lamp * .6 + .4) + sun], -1)
    colour = np.clip((colour + ambient) * .96 + .03, 0, 1)
    return np.clip((colour * .5 + (1 - (1 - colour) ** 4) * .5) * .96 + .03, 0, 1)


class Picture:
    """One view of a scene. box is (x0, y0, z0, x1, y1, z1), the upper bounds included: what is outside is left out."""

    def __init__(self, scene, blocks, view, box=None, night=False, marks=False, width=700):
        self.scene, self.blocks, self.night, self.marks, self.facing = scene, blocks, night, marks, {}
        sx, sy, sz = scene.size
        self.box = box or (0, 0, 0, sx - 1, sy - 1, sz - 1)
        dimension = scene.data.get('dimension', 'minecraft:overworld') if scene.light else 'minecraft:overworld'
        self.ambient = {'minecraft:the_nether': .1, 'minecraft:the_end': .25}.get(dimension, 0)
        side = VIEWS[view]
        if view == 'TOP':
            self.forward, self.right, self.up = (np.array(v, float) for v in ((0, -1, 0), (1, 0, 0), (0, 0, -1)))
        else:
            self.forward = np.array([side[0], -.62 * math.hypot(*side), side[1]], float)
            self.forward /= np.linalg.norm(self.forward)
            self.right = np.cross(self.forward, [0, 1, 0])
            self.right /= np.linalg.norm(self.right)
            self.up = np.cross(self.right, self.forward)
        x0, y0, z0, x1, y1, z1 = self.box
        ends = np.array([[x, y, z] for x in (x0, x1 + 1) for y in (y0, y1 + 1) for z in (z0, z1 + 1)], float)
        across, down = ends @ self.right, -(ends @ self.up)
        self.scale = max(8, min(32, width / (np.ptp(across) + 1)))
        self.left, self.top = across.min() - .5, down.min() - .5
        w, h = int((np.ptp(across) + 1) * self.scale), int((np.ptp(down) + 1) * self.scale)
        sky = (18, 22, 38) if night else (206, 222, 240)
        self.pixels, self.depth = np.full((h, w, 3), sky, np.float32), np.full((h, w), 1e9, np.float32)

    def _inside(self, x, y, z):
        x0, y0, z0, x1, y1, z1 = self.box
        return x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1

    def draw(self):
        for pos, block in self.scene.blocks.items():
            if self._inside(*pos):
                for quad, hidden, flat in self._facing(block):
                    if hidden is not None:
                        behind = (pos[0] + hidden[0], pos[1] + hidden[1], pos[2] + hidden[2])
                        if self._inside(*behind) and behind in self.scene.blocks and self.blocks.full(self.scene.blocks[behind]):
                            continue
                    self._quad(pos, quad, both_sides=flat)
        for mob in self.scene.entities:
            at = np.array([mob['x'], mob['y'], mob['z']])
            if self._inside(*np.floor(at)):
                self._mob(mob, at)
        if self.marks:
            for y, z, x in np.argwhere(self.scene.places & (DARK | OUT_OF_REACH)):
                if self._inside(x, y, z):
                    red = self.scene.places[y, z, x] & OUT_OF_REACH
                    tile = np.array([[.25, .08, .25], [.25, .08, .75], [.75, .08, .75], [.75, .08, .25]])
                    self._quad((x, y, z), (tile, WHOLE, _plain((255, 40, 40) if red else (255, 170, 0)),
                                           np.array([0, 1., 0]), None, None), lit=False)
        drawn = np.argwhere(self.depth < 1e9)
        if len(drawn):
            (y0, x0), (y1, x1) = np.maximum(drawn.min(0) - 12, 0), drawn.max(0) + 13
            self.pixels = self.pixels[y0:y1, x0:x1]
        return Image.fromarray(np.clip(self.pixels, 0, 255).astype(np.uint8))

    def _facing(self, block):
        """The sides of a block that this view can see: (quad, side that can hide it, whether it has no back)."""
        key = (block[0], tuple(sorted(block[1].items())))
        if key not in self.facing:
            sides, full = [], self.blocks.full(block)
            for quad in self.blocks.quads(block):
                flat = quad[4] is None and not full and np.ptp(quad[0], axis=0).min() < 1e-6
                if flat or quad[3] @ self.forward <= 1e-6:
                    sides.append((quad, quad[4], flat))
            self.facing[key] = sides
        return self.facing[key]

    def _mob(self, mob, at):
        w, h = mob['width'], mob['height']
        colour = MOBS.get(mob['id'].split(':')[1], OTHER_MOB)
        turn, cell = _turn('y', -mob['yaw']), tuple(int(v) for v in np.floor(at))
        body = _box((8 - 8 * w, 0, 8 - 8 * w), (8 + 8 * w, 16 * h, 8 + 8 * w), colour, turn)
        face = _box((8 - 4 * w, 11.5 * h, 8 + 8 * w), (8 + 4 * w, 14.7 * h, 9.5 + 8 * w), tuple(int(c * .55) for c in colour), turn)
        for q, *rest in body + face:
            self._quad(cell, (q + at - (.5, 0, .5) - np.array(cell), *rest), smooth=False)

    def _levels(self, x, y, z):
        sx, sy, sz = self.scene.size
        if 0 <= x < sx and 0 <= y < sy and 0 <= z < sz:
            return self.scene.block_light[y, z, x], self.scene.sky_light[y, z, x]
        return 0, 15 if self.ambient == 0 else 0

    def _corner_light(self, pos, q, normal, smooth):
        axis = int(np.argmax(np.abs(normal)))
        cell, outward = list(pos), 1 if normal[axis] > 0 else -1
        on_edge = abs(normal[axis]) > .99 and (q[:, axis].max() > .999 if outward > 0 else q[:, axis].min() < .001)
        cell[axis] += outward if on_edge else 0
        covered = self.scene.blocks.get(tuple(cell)) if on_edge else None
        if covered and self.blocks.full(covered):
            return np.full((4, 3), .5)      # where the picture cuts through a wall there is no light to show
        if not smooth or not on_edge or np.ptp(q, axis=0).max() < .9:
            levels = [self._levels(*cell)] * 4
        else:
            others, levels = [i for i in range(3) if i != axis], []
            for corner in q:
                around = [self._levels(*cell)]
                for a, b in ((0, 1), (1, 0), (1, 1)):
                    near = list(cell)
                    near[others[0]] += a * (1 if corner[others[0]] > .5 else -1)
                    near[others[1]] += b * (1 if corner[others[1]] > .5 else -1)
                    block = self.scene.blocks.get(tuple(near))
                    if block is None or not self.blocks.full(block):
                        around.append(self._levels(*near))
                levels.append(np.mean(around, axis=0))
        return _colour(np.array([v[0] for v in levels]), np.array([v[1] for v in levels]), self.night, self.ambient)

    def _quad(self, pos, quad, both_sides=False, lit=True, smooth=True):
        q, uv, texture, normal, _, tint = quad
        if normal @ self.forward > 1e-6 and not both_sides:
            return
        world = q + np.array(pos, float)
        X, Y = (world @ self.right - self.left) * self.scale, (-(world @ self.up) - self.top) * self.scale
        depth, (height, width) = world @ self.forward, self.depth.shape
        x0, x1 = max(int(X.min()), 0), min(int(X.max()) + 2, width)
        y0, y1 = max(int(Y.min()), 0), min(int(Y.max()) + 2, height)
        edges = np.array([[X[3] - X[0], X[1] - X[0]], [Y[3] - Y[0], Y[1] - Y[0]]])
        if x1 <= x0 or y1 <= y0 or abs(np.linalg.det(edges)) < 1e-6:
            return
        back = np.linalg.inv(edges)
        gx, gy = np.meshgrid(np.arange(x0, x1) + .5 - X[0], np.arange(y0, y1) + .5 - Y[0])
        s, t = back[0, 0] * gx + back[0, 1] * gy, back[1, 0] * gx + back[1, 1] * gy
        d = depth[0] + s * (depth[3] - depth[0]) + t * (depth[1] - depth[0])
        nearest = self.depth[y0:y1, x0:x1]
        mask = (s >= -1e-3) & (s <= 1.001) & (t >= -1e-3) & (t <= 1.001) & (d < nearest - 1e-5)
        if not mask.any():
            return
        h, w = texture.shape[:2]
        u = uv[0][0] + s * (uv[3][0] - uv[0][0]) + t * (uv[1][0] - uv[0][0])
        v = uv[0][1] + s * (uv[3][1] - uv[0][1]) + t * (uv[1][1] - uv[0][1])
        texel = texture[np.clip((v * h).astype(int), 0, h - 1), np.clip((u * w).astype(int), 0, w - 1)]
        mask &= texel[..., 3] > 40
        shade = .55 + .45 * max(normal[1], 0) if abs(normal[1]) > .5 else .82 if abs(normal[2]) > .5 else .64
        colour = texel[..., :3] * shade
        if tint:
            colour = colour * np.array(tint) / 255
        if lit and self.scene.light:
            corner = self._corner_light(pos, q, normal, smooth)
            a, b = np.clip(s, 0, 1)[..., None], np.clip(t, 0, 1)[..., None]
            colour = colour * ((1 - a) * (1 - b) * corner[0] + (1 - a) * b * corner[1] + a * b * corner[2] + a * (1 - b) * corner[3])
        solid = texel[..., 3] >= 250
        cover, target = np.where(solid, 1., .55)[..., None], self.pixels[y0:y1, x0:x1]
        target[mask] = (colour * cover + target * (1 - cover))[mask]
        nearest[mask & solid] = d[mask & solid]


# ===== putting it together =====

def sheet(path, pictures):
    """Saves pictures side by side, each with its caption."""
    try:
        font = ImageFont.truetype('arial.ttf', 14)
    except OSError:
        font = ImageFont.load_default()
    width = sum(max(p.width, 240) + 12 for _, p in pictures) + 12
    out = Image.new('RGB', (width, max(p.height for _, p in pictures) + 38), 'white')
    pen, x = ImageDraw.Draw(out), 12
    for caption, picture in pictures:
        pen.text((x, 6), caption, fill=(20, 20, 20), font=font)
        out.paste(picture, (x, 28))
        x += max(picture.width, 240) + 12
    out.save(path)


def game_jar(minecraft='1.21.1'):
    """The jar with the game's models and textures that Gradle put in the build folder, in this checkout or the main one."""
    for root in (ROOT, *ROOT.parents):
        built = root / f'versions/{minecraft}/build/moddev/artifacts'
        found = sorted(built.glob('*client-extra*.jar')) or sorted(built.glob('minecraft-patched-*.jar'))
        if found:
            return found[-1]
    sys.exit(f'No game textures for {minecraft} yet. Run an island check for that version once; Gradle then puts them in place.')


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('picture')
    parser.add_argument('files', nargs='+')
    parser.add_argument('--views', default='SE,NW', help='any of ' + ', '.join(VIEWS))
    parser.add_argument('--top', type=int, help='leave out everything above this height, to look inside')
    parser.add_argument('--near', help='x,height,z from the report: only what is close to it, without the roof')
    parser.add_argument('--marks', action='store_true', help='orange = dark indoors, red = out of reach')
    parser.add_argument('--night', action='store_true', help='only for an island from the island check')
    parser.add_argument('--minecraft', default='1.21.1')
    parser.add_argument('--jar', action='append', default=[], help="a mod's jar, for its textures; may be repeated")
    args = parser.parse_args()
    blocks, pictures = Blocks([game_jar(args.minecraft), *args.jar]), []
    for file in args.files:
        scene = Scene(file)
        sx, sy, sz = scene.size
        box = (0, 0, 0, sx - 1, sy - 1 if args.top is None else args.top, sz - 1)
        if args.near:
            x, y, z = (int(v) for v in args.near.split(','))
            box = (max(x - 6, 0), max(y - 2, 0), max(z - 6, 0), min(x + 6, sx - 1), args.top or y + 1, min(z + 6, sz - 1))
        for view in args.views.split(','):
            pictures.append((f'{Path(file).stem}, from {view}', Picture(scene, blocks, view, box, args.night, args.marks and scene.light).draw()))
    sheet(args.picture, pictures)
    print(args.picture)


if __name__ == '__main__':
    main()
