"""The meteorite core: dark rock with a glowing heart and cracks, more of them for a higher tier.

Every tier has two pictures: the block itself, and only its cracks, which the block's model draws once more at full light.
"""
import math

import numpy as np
from PIL import Image


def colours(*codes):
    return np.array([[int(code[i:i + 2], 16) for i in (0, 2, 4)] for code in codes], float)


STONE = colours('15161c', '1e2029', '2a2d38', '3a3f4d')
GLOW = colours('17353f', '1f6f78', '35c4b8', '9af5e4', 'f4fffb')
# how many cracks, how long, and how large the heart is
TIERS = {'small': (4, 9, 1.6), 'medium': (6, 11, 2.2), 'large': (9, 14, 2.9)}


def core(cracks, length, heart):
    chance = np.random.default_rng(5)
    noise = chance.random((16, 16))
    picture = STONE[np.digitize((noise + np.roll(noise, 1, 0) + np.roll(noise, 1, 1)) / 3, [.36, .52, .66])]
    glow = np.zeros((16, 16))
    for i in range(cracks):
        angle, place, step = 2 * math.pi * (i + .35 * chance.random()) / cracks + .4, np.array([7.5, 7.5]), 0
        while 0 <= place[0] < 16 and 0 <= place[1] < 16 and step < length:
            x, y = int(place[0]), int(place[1])
            glow[y, x] = max(glow[y, x], 3.1 - step * .24)
            angle += chance.normal() * .42
            place, step = place + np.array([math.cos(angle), math.sin(angle)]), step + 1
    y, x = np.mgrid[0:16, 0:16]
    distance = np.hypot(x - 7.5, y - 7.5)
    glow = np.maximum(glow, np.where(distance < heart, 4.4 - distance * .5, 0))
    glow = np.where((glow == 0) & (distance < heart + 1.1), .6, glow)
    picture[glow > .3] = GLOW[np.clip(np.round(glow[glow > .3]), 0, 4).astype(int)]
    lit = np.dstack([picture, np.full((16, 16), 255)])
    lit[glow <= .7] = 0
    return Image.fromarray(picture.astype(np.uint8)).convert('RGBA'), Image.fromarray(lit.astype(np.uint8), 'RGBA')


PICTURES = {}
for tier, numbers in TIERS.items():
    PICTURES[f'meteorite_core_{tier}'], PICTURES[f'meteorite_core_{tier}_glow'] = core(*numbers)
