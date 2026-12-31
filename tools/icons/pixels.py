"""What every icon is drawn with: the colours, and a few ways to turn text into pixels.

An icon is sixteen lines of sixteen letters. Every letter is one pixel of the colour behind it in COLOURS, a dot is empty.
Nothing here is random: the grain comes from the icon's name, so an icon always comes out the same.
"""
import zlib

import numpy as np
from PIL import Image

COLOURS = {letter: tuple(int(code[i:i + 2], 16) for i in (0, 2, 4)) for letter, code in {
    # greens, from light to dark
    'v': 'b7ee7a', 'G': '86d255', 'g': '5fae3d', 'h': '3f7f2b', 'H': '24511b',
    # earth
    'D': '9c6f45', 'd': '7d5533', 'e': '5b3c22', 'E': '3a2513',
    # stone
    'S': 'a4acb5', 's': '7f8791', 't': '5c636d', 'T': '3c424b', 'k': '23262d', 'K': '14161b',
    # sand
    'A': 'f3e4b0', 'a': 'dcc88a', 'b': 'bfa565', 'B': '937a45',
    # snow, ice and water
    'w': 'ffffff', 'W': 'dff0fb', 'i': '9fd3f2', 'I': '6aaee0', 'j': '417fbd', 'J': '2a5a90',
    # red
    'R': 'f2685a', 'r': 'd2392f', 'q': '951f22', 'Q': '5c1218',
    # orange, and yellow and gold
    'O': 'ffa94d', 'o': 'e8792a', 'p': 'b3541c', 'Y': 'fff3a6', 'y': 'ffd84a', 'z': 'd9a322', 'Z': '9a6a12',
    # purple, pink and teal
    'U': 'c99af0', 'u': '9b5fd0', 'x': '6a3a9c', 'X': '43226a', 'M': 'ffc4e2', 'm': 'f28bc4', 'n': 'c9558f',
    'C': '8cf0dc', 'c': '35b8a8', 'l': '1f7f7c', 'L': '124f55',
    # wood
    'F': 'c9955a', 'f': 'a9743f', 'V': '7a4f28', 'N': '50321a',
    # end stone, obsidian and basalt
    '1': 'eef0c0', '2': 'd5d79b', '3': 'a8a970', '4': '3a2560', '5': '1d1233',
    '6': '74747f', '7': '55555f', '8': '3b3b45', '9': '26262e',
}.items()}

GRASS, SOIL, ROCK = ('G', 'g', 'h'), ('D', 'd', 'e'), ('S', 's', 't')


def lines(text, height=16):
    rows = [row.strip() for row in text.strip().splitlines()]
    wrong = [(y, len(row)) for y, row in enumerate(rows) if len(row) != 16]
    assert not wrong and len(rows) <= height, f'lines that are not 16 long: {wrong}, and {len(rows)} lines:\n{text}'
    return rows


def dot(image, x, y, letter):
    image.putpixel((x, y), COLOURS[letter] + (255,))


def over(image, text):
    """Draws text over what is there already."""
    for y, row in enumerate(lines(text)):
        for x, letter in enumerate(row):
            if letter != '.':
                dot(image, x, y, letter)
    return image


def art(text):
    """An icon that is drawn by hand from edge to edge."""
    assert len(lines(text)) == 16, text
    return over(Image.new('RGBA', (16, 16)), text)


# ----- Huge seeds: an island with a point below -----
# from the left to the right pixel of every row
HUGE = {6: (1, 14), 7: (0, 15), 8: (0, 15), 9: (1, 14), 10: (1, 14), 11: (2, 13), 12: (3, 12), 13: (4, 11), 14: (5, 10), 15: (6, 8)}


def huge(name, top, ground, soil, rock, edge, extra=()):
    """An island as wide as the icon. ground, soil and rock are a light, a middle and a dark letter each."""
    seed = zlib.crc32(name.encode())
    grain, image = np.random.default_rng(seed), Image.new('RGBA', (16, 16))
    for y, (first, last) in HUGE.items():
        for x in range(first, last + 1):
            place = (x - first) / max(1, last - first)  # the light comes from the left
            tone = 0 if place < .28 else 1 if place < .68 else 2
            if grain.random() < .22:
                tone = min(2, max(0, tone + (1 if grain.random() < .5 else -1)))
            if y <= 7:
                letter = ground[0 if y == 6 and grain.random() < .75 else 1]
            elif y == 8:
                letter = ground[2] if (x * 5 + seed) % 3 else soil[tone]
            else:
                letter = (soil if y <= 10 else rock)[tone]
            if (x in (first, last) and y > 8) or y == 15 or (y == 14 and x in (first, first + 1, last)):
                letter = edge
            dot(image, x, y, letter)
    for x, y, letter in extra:
        dot(image, x, y, letter)
    return over(image, top)


# ----- small and Large seeds: a ball, and a wide one -----
BALL = {1: (6, 9), 2: (4, 11), 3: (3, 12), 4: (2, 13), 5: (2, 13), 6: (1, 14), 7: (1, 14), 8: (1, 14), 9: (1, 14), 10: (2, 13), 11: (2, 13),
        12: (3, 12), 13: (4, 11), 14: (6, 9)}
LOW_BALL = {4: (5, 10), 5: (3, 12), 6: (2, 13), 7: (1, 14), 8: (1, 14), 9: (1, 14), 10: (1, 14), 11: (1, 14), 12: (1, 14), 13: (2, 13),
            14: (3, 12), 15: (5, 10)}  # leaves room for a sprout
WIDE = {6: (3, 12), 7: (2, 13), 8: (1, 14), 9: (1, 14), 10: (1, 14), 11: (2, 13), 12: (3, 12), 13: (5, 10)}


def seed(name, shape, material, details):
    """A round seed. material(x, y) gives a light, a middle and a dark letter, and the letter of the outline there."""
    grain, image = np.random.default_rng(zlib.crc32(name.encode())), Image.new('RGBA', (16, 16))
    top, bottom = min(shape), max(shape)
    for y, (first, last) in shape.items():
        for x in range(first, last + 1):
            across, down = (x - 7.5) / 7, (y - (top + bottom) / 2) / ((bottom - top) / 2)
            shade = .75 * across + .8 * down + grain.normal() * .24  # the light comes from the upper left
            *tones, outline = material(x, y)
            letter = tones[0 if shade < -.38 else 1 if shade < .42 else 2]
            above, below = shape.get(y - 1), shape.get(y + 1)
            if x in (first, last) or any(row is None or not row[0] <= x <= row[1] for row in (above, below)):
                letter = outline
            dot(image, x, y, letter)
    return over(image, details)


def covered(name, cover, body, line, hang=2):
    """A layer that hangs over the rest in drops, such as grass over earth. line is the lowest row it always reaches."""
    drops = np.random.default_rng(zlib.crc32(name.encode()) + 1).integers(0, hang + 1, 16)
    return lambda x, y: cover if y <= line + drops[x] else body


def quarters(upper_left, upper_right, lower_left, lower_right, row):
    return lambda x, y: ((upper_left, upper_right), (lower_left, lower_right))[y > row][x > 7]


# ----- buildings: they stand on a strip of land -----
LAND = {11: (0, 15), 12: (0, 15), 13: (1, 14), 14: (3, 12), 15: (5, 10)}


def on_land(name, building, ground, soil, edge):
    grain, image = np.random.default_rng(zlib.crc32(name.encode())), Image.new('RGBA', (16, 16))
    for y, (first, last) in LAND.items():
        for x in range(first, last + 1):
            place = (x - first) / (last - first) + grain.normal() * .16
            tone = 0 if place < .3 else 1 if place < .72 else 2
            hanging = y == 12 and grain.random() < .45
            letter = ground[tone] if y == 11 or hanging else soil[tone]
            if (x in (first, last) and y > 11) or y == 15 or (y == 14 and x in (first, first + 1, last - 1, last)):
                letter = edge
            dot(image, x, y, letter)
    return over(image, building)
