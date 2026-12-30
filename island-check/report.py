"""Tells in words what is on an island from the island check. Positions are x, height, z, counted from the file's corner."""
from collections import Counter, defaultdict

import numpy as np

from render import DARK, INDOORS, OUT_OF_REACH, STAND

NOTABLE = ('chest', 'barrel', 'spawner', 'vault', '_bed', '_door', 'lectern', 'brewing_stand', 'enchanting_table', '_portal')
SMALLEST_FLOOR = 9      # places to stand; anything smaller is a cellar hatch or a gap under a roof
# What the ground is made of. Below a roof of this is a cave or an overhang, not a room.
GROUND = {'stone', 'deepslate', 'andesite', 'diorite', 'granite', 'tuff', 'calcite', 'dirt', 'coarse_dirt', 'rooted_dirt',
          'grass_block', 'podzol', 'mycelium', 'mud', 'clay', 'gravel', 'sand', 'red_sand', 'sandstone', 'red_sandstone',
          'terracotta', 'snow_block', 'packed_ice', 'dripstone_block', 'pointed_dripstone', 'moss_block', 'netherrack', 'basalt',
          'blackstone', 'soul_sand', 'soul_soil', 'crimson_nylium', 'warped_nylium', 'magma_block', 'end_stone', 'glowstone',
          'amethyst_block', 'budding_amethyst', 'smooth_basalt', 'obsidian', 'glow_lichen'}


def _short(name):
    return name.removeprefix('minecraft:')


def _listed(positions, most=8):
    shown = ', '.join('(%d, %d, %d)' % tuple(p) for p in positions[:most])
    return shown + (f' and {len(positions) - most} more' if len(positions) > most else '')


def _groups(positions):
    """Places next to each other, largest group first."""
    left, groups = set(positions), []
    while left:
        todo = [left.pop()]
        group = list(todo)
        while todo:
            x, y, z = todo.pop()
            near = [(x + dx, y + dy, z + dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) for dy in (-1, 0, 1)]
            near = [p for p in near if p in left]
            left.difference_update(near)
            todo += near
            group += near
        groups.append(group)
    return sorted(groups, key=len, reverse=True)


def _where(scene, positions, most=6):
    groups = _groups(positions)
    for group in groups[:most]:
        low, high = np.min(group, axis=0), np.max(group, axis=0)
        ground = Counter(_short(scene.name((x, y - 1, z))) for x, y, z in group).most_common(3)
        yield (f'    {len(group)} at ' + ('(%d, %d, %d)' % tuple(low)) + (' to (%d, %d, %d)' % tuple(high) if len(group) > 1 else '')
               + ', on ' + ', '.join(f'{name} x{count}' for name, count in ground))
    if len(groups) > most:
        yield f'    and {sum(len(g) for g in groups[most:])} more in {len(groups) - most} smaller groups'


def _spots(scene, flags, unwanted=0):
    found = np.argwhere(((scene.places & flags) == flags) & ((scene.places & unwanted) == 0))
    return [(int(x), int(y), int(z)) for y, z, x in found]


def rooms_and_caves(scene):
    """The places indoors, split by what is overhead."""
    rooms, caves = [], []
    for x, y, z in _spots(scene, STAND | INDOORS):
        roof = next((n for n in (scene.name((x, h, z)).split(':')[1] for h in range(y + 2, scene.size[1]))
                     if n != 'air' and 'leaves' not in n), '')
        (caves if roof in GROUND or 'ore' in roof.split('_') else rooms).append((x, y, z))
    return rooms, caves


def floors(scene, most=4):
    """The heights with the most room indoors, lowest first: [(height, places)]."""
    levels = defaultdict(list)
    for place in rooms_and_caves(scene)[0]:
        levels[place[1]].append(place)
    largest = sorted(levels.items(), key=lambda kv: -len(kv[1]))[:most]
    return sorted((y, places) for y, places in largest if len(places) >= SMALLEST_FLOOR)


def _plan(scene, blocks, y, places):
    xs, zs = [p[0] for p in places], [p[2] for p in places]
    sx, _, sz = scene.size
    for z in range(max(min(zs) - 1, 0), min(max(zs) + 2, sz)):
        row = ''
        for x in range(max(min(xs) - 1, 0), min(max(xs) + 2, sx)):
            flags, block = int(scene.places[y, z, x]), scene.blocks.get((x, y, z))
            if flags & INDOORS:
                row += '!' if flags & OUT_OF_REACH else '%X' % scene.block_light[y, z, x]
            elif block is None or flags & STAND:
                row += '.'
            else:
                row += '#' if blocks.full(block) else '+'
        yield '    ' + row


def report(scene, blocks):
    data, (sx, sy, sz) = scene.data, scene.size
    lines = [f'# {data["name"]}',
             f'{data["theme"]} in {data["biome"]} ({data["dimension"]}), seed {data["seed"]}'
             + (f', rare structure {data["rare"]}' if data['rare'] else '')
             + (', find {} at {}, {}, {}'.format(data['find'], *data['find_box'][:3]) if data['find'] else ''),
             f'Size {sx} x {sy} x {sz} (x east, height, z south). All positions count from its north-west bottom corner.', '']

    names = Counter(name for name, _ in scene.blocks.values())
    sources = Counter()
    for name, count in names.items():
        sources[name.split(':')[0]] += count
    lines.append('Blocks: ' + ', '.join(f'{count} from {source}' for source, count in sources.most_common()))
    if blocks.unknown & set(names):
        lines.append('Shown as a magenta box, because there is no model for it: ' + ', '.join(sorted(blocks.unknown & set(names))))
    notable = defaultdict(list)
    for pos, (name, state) in sorted(scene.blocks.items()):
        if any(part in name for part in NOTABLE) and state.get('half') != 'upper' and state.get('part') != 'foot':
            notable[_short(name)].append(pos)
    lines += [f'  {name} x{len(found)}: {_listed(found)}' for name, found in sorted(notable.items())]
    for detail in data['details']:
        if 'says' in detail:
            lines.append('  The sign at %s says: %s' % (_listed([detail['pos']]), detail['says'].replace('\n', ' / ') or '(nothing)'))
    for pos, (name, _) in sorted(scene.blocks.items()):
        above = scene.blocks.get((pos[0], pos[1] + 1, pos[2]))
        if name.endswith('chest') and above and blocks.full(above):
            lines.append(f'  PROBLEM: the {_short(name)} at {_listed([pos])} cannot open, {_short(above[0])} is on top of it')
    lines.append('')

    rooms, caves = rooms_and_caves(scene)
    dark, stuck = ([p for p in rooms if scene.places[p[1], p[2], p[0]] & flag] for flag in (DARK, OUT_OF_REACH))
    outside = _spots(scene, STAND, unwanted=INDOORS)
    unlit = sum(scene.block_light[y, z, x] == 0 for x, y, z in outside)
    lines.append(f'Indoors: {len(rooms)} places to stand, with something built overhead')
    lines.append(f'  {len(dark)} have no block light, so monsters can appear there' + (':' if dark else ''))
    lines += _where(scene, dark)
    if data['walked']:
        lines.append(f'  {len(stuck)} cannot be reached on foot by a villager from outside (doors are fine, ladders are not)'
                     + (':' if stuck else ''))
        lines += _where(scene, stuck)
    else:
        lines.append('  Not checked who can walk there: there was no open ground to start from')
    if caves:
        lines.append(f'Caves and overhangs: {len(caves)} places to stand')
    lines.append(f'Outdoors: {unlit} of {len(outside)} places to stand have no block light, so monsters can appear there at night')
    lines.append('')

    mobs, loose = defaultdict(list), defaultdict(list)
    for entity in scene.entities:
        at = tuple(int(np.floor(entity[k] + .01)) for k in 'xyz')
        if entity['item']:
            loose[_short(entity['item'].split(' ', 1)[-1])].append(at)
        else:
            mobs[_short(entity['id'])].append(at)
            if entity['in_wall']:
                lines.append(f'PROBLEM: a {_short(entity["id"])} is stuck in a wall at {_listed([at])}')
    lines.append('Mobs and other entities after 5 seconds: ' + ('none' if not mobs else ''))
    lines += [f'  {name} x{len(found)}: {_listed(found)}' for name, found in sorted(mobs.items())]
    if loose:
        lines.append('PROBLEM: blocks that popped off or items that lie around after 5 seconds:')
        lines += [f'  {name} x{len(found)}: {_listed(found)}' for name, found in sorted(loose.items())]
    if data['villagers']:
        lines.append(f'At night: {data["villagers"]} villagers, {data["beds"]} beds, {len(data["awake"])} villagers still awake')
        lines += [f'  awake at ({who["at"]}), ' + ('has a bed' if who['has_bed'] else 'found no bed') for who in data['awake']]
    lines.append('')

    found = floors(scene)
    if found:
        lines.append('Floors, north up. 0-F = block light where one can stand, ! = out of reach, # = wall, + = something in the'
                     ' way, . = open air or outdoors')
    for y, places in found:
        lines.append(f'  Height {y}, from x {max(min(p[0] for p in places) - 1, 0)}, z {max(min(p[2] for p in places) - 1, 0)}:')
        lines += _plan(scene, blocks, y, places)
    return '\n'.join(line.rstrip() for line in lines).rstrip() + '\n'
