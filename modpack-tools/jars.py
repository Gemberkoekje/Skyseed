"""Reads mod jars and checks the dependencies they declare. Standard library only."""
import gzip
import io
import json
import os
import re
import tomllib
import zipfile
from concurrent.futures import ProcessPoolExecutor
from dataclasses import dataclass, field
from itertools import repeat

# Data folders the quest check needs.
DATA_KINDS = ('recipe', 'tags', 'loot_table', 'advancement', 'skyseed', 'loot_modifiers')
# Where mods keep the pages of the guide that GuideME shows in the game.
GUIDE_FOLDERS = ('ae2guide',)
# What a mod puts in a world while Minecraft makes it: trees, flowers, veins of ore.
FEATURE_FOLDERS = ('configured_feature', 'placed_feature')
# A mod changes the world when it has such a file or a building of its own, or when its code uses one of these parts of the game.
WORLD_FILES = re.compile(r'data/([^/]+)/(?:worldgen/(?:configured|placed)_feature/|structure/(?!gametest/|multiblocks/)).+')
WORLD_CLASSES = re.compile(rb'net/minecraft/world/level/levelgen/(feature/|SurfaceRules)')
ITEM_MODEL = re.compile(r'assets/([^/]+)/models/item/(.+)\.json')

# FML also accepts mods made for the previous version where Mojang shipped a hotfix (its VersionSupportMatrix).
ALSO_ACCEPTED = {'1.21.1': {'minecraft': '1.21', 'neoforge': '21.0.9999'}}

QUALIFIERS = {'alpha': -5, 'a': -5, 'beta': -4, 'b': -4, 'milestone': -3, 'm': -3, 'rc': -2, 'cr': -2, 'pre': -2,
              'snapshot': -1, '': 0, 'ga': 0, 'final': 0, 'release': 0, 'sp': 1}


@dataclass
class Jar:
    """What one jar contains, the jars nested in it included."""
    file: str
    mods: dict = field(default_factory=dict)    # mod id -> version
    deps: list = field(default_factory=list)    # [owner, mod id, type, version range]
    data: list = field(default_factory=list)    # (namespace, kind, path, content)
    world: set = field(default_factory=set)     # the mods that put something in a world while Minecraft makes it


def read_jar(path, minecraft):
    jar = Jar(os.path.basename(path))
    with zipfile.ZipFile(path) as z:
        _walk(z, jar, minecraft)
    return jar


def read_jars(paths, minecraft):
    if len(paths) < 20:     # starting the helpers would take longer than reading
        return [read_jar(p, minecraft) for p in paths]
    with ProcessPoolExecutor(min(8, os.cpu_count() or 1)) as pool:
        return list(pool.map(read_jar, [str(p) for p in paths], repeat(minecraft), chunksize=2))


def _walk(z, jar, minecraft, nested=False):
    names = set(z.namelist())
    mods = {}
    if 'META-INF/neoforge.mods.toml' in names:
        manifest = z.read('META-INF/MANIFEST.MF').decode('utf-8', 'replace') if 'META-INF/MANIFEST.MF' in names else ''
        mods, deps = _metadata(z.read('META-INF/neoforge.mods.toml').decode('utf-8', 'replace'), manifest)
        if nested and any(d[1:3] == ['minecraft', 'required'] and not _accepts(d[3], minecraft) for d in deps):
            return      # a "universal" jar holds a build per Minecraft version; only the matching one loads
        jar.mods.update(mods)
        jar.deps += deps
    jar.world.update(mods.keys() & {m[1] for m in map(WORLD_FILES.fullmatch, names) if m})
    models = [m for m in map(ITEM_MODEL.fullmatch, names) if m]
    jar.data += [(mod, 'items', '', sorted(m[2] for m in models if m[1] == mod)) for mod in {m[1] for m in models}]
    for name in z.namelist():
        parts = name.split('/')
        if name.endswith('.jar'):
            with zipfile.ZipFile(io.BytesIO(z.read(name))) as inner:
                _walk(inner, jar, minecraft, nested=True)
        elif name.endswith('.class'):
            if mods.keys() - jar.world and WORLD_CLASSES.search(z.read(name)):
                jar.world.update(mods)
        elif name.startswith('data/skyseed/structure/') and name.endswith('.nbt'):
            raw = z.read(name)
            raw = gzip.decompress(raw) if raw[:2] == b'\x1f\x8b' else raw
            ids = sorted({i.decode() for i in re.findall(rb'[a-z0-9_]+:[a-z0-9_/]+', raw)})
            jar.data.append(('skyseed', 'nbt', name, ids))
        elif len(parts) == 5 and parts[2:4] == ['structure', 'multiblocks'] and name.endswith('.nbt'):
            jar.data.append((parts[1], 'multiblock', 'multiblocks/' + parts[4][:-4], _blocks(z.read(name))))
        elif parts[0] == 'assets' and len(parts) > 3 and parts[2] in GUIDE_FOLDERS and name.endswith('.md'):
            jar.data.append((parts[1], 'guide', '/'.join(parts[3:]), None))
        elif parts[0] == 'assets' and parts[2:] == ['lang', 'en_us.json']:
            jar.data.append((parts[1], 'names', '', _names(_json(z, name) or {})))
        elif parts[0] == 'data' and len(parts) > 4 and parts[2] == 'worldgen' and parts[3] in FEATURE_FOLDERS and name.endswith('.json'):
            jar.data.append((parts[1], 'feature', '/'.join(parts[4:])[:-5], _json(z, name)))
        elif parts[0] == 'data' and len(parts) > 3 and parts[2] in DATA_KINDS and name.endswith('.json'):
            content = _json(z, name)
            if content is not None:     # the game skips a broken file too
                jar.data.append((parts[1], parts[2], '/'.join(parts[3:])[:-5], content))


def _json(z, name):
    try:
        return json.loads(z.read(name).decode('utf-8-sig'))
    except ValueError:
        return None


def _names(lang):
    """[(the English name, "item" or "block", its id)] of a language file."""
    found = [(re.fullmatch(r'(item|block)\.([a-z0-9_-]+)\.([a-z0-9_/-]+)', key), name) for key, name in lang.items()]
    return [(name.lower(), m[1], f'{m[2]}:{m[3]}') for m, name in found if m and isinstance(name, str)]


def _blocks(raw):
    """The names of the blocks in a structure file."""
    raw = gzip.decompress(raw) if raw[:2] == b'\x1f\x8b' else raw
    starts = [m.end() for m in re.finditer(rb'\x08\x00\x04Name', raw)]      # a text called "Name", then its length
    return sorted({raw[i + 2:i + 2 + int.from_bytes(raw[i:i + 2])].decode() for i in starts} - {'minecraft:air'})


def _accepts(wanted, minecraft):
    also = ALSO_ACCEPTED.get(minecraft, {}).get('minecraft')
    return in_range(minecraft, wanted) or bool(also) and in_range(also, wanted)


def _metadata(text, manifest):
    """(mods, dependencies) from a neoforge.mods.toml."""
    try:
        toml = tomllib.loads(text)
    except tomllib.TOMLDecodeError:     # FML's parser is more forgiving; the ids are still worth having
        toml = {'mods': [{'modId': i} for i in re.findall(r'modId\s*=\s*"([^"]+)"', text.split('[[dependencies')[0])]}
    built = re.search(r'Implementation-Version:\s*(\S+)', manifest)
    own = {m['modId']: str(m.get('version', '1')).replace('${file.jarVersion}', built[1] if built else '0.0NONE')
           for m in toml.get('mods', [])}
    deps, dependencies = [], toml.get('dependencies', {})
    for owner, entries in dependencies.items() if isinstance(dependencies, dict) else ():
        for d in entries if isinstance(entries, list) else [entries]:
            if owner in own and isinstance(d, dict) and d.get('modId'):
                kind = d.get('type', 'required' if d.get('mandatory', True) else 'optional').lower()
                deps.append([owner, d['modId'], kind, d.get('versionRange', '')])
    return own, deps


# ---------- versions, compared the way Maven does ----------
def _tokens(version):
    out = []
    for part in re.split(r'[.\-_+]', version.lower()):
        out += re.findall(r'\d+|[a-z]+', part) or ['0']
    return [(2, int(t), '') if t.isdigit() else (1, QUALIFIERS[t], '') if t in QUALIFIERS else (1, 2, t) for t in out]


def compare(a, b):
    a, b = _tokens(a), _tokens(b)
    for i in range(max(len(a), len(b))):
        x, y = a[i] if i < len(a) else None, b[i] if i < len(b) else None
        x, y = x or (y[0], 0, ''), y or (x[0], 0, '')
        if x != y:
            return -1 if x < y else 1
    return 0


def in_range(version, wanted):
    """True when the version is in a Maven range such as [1.0,2.0) or (,1.5],[2.0,)."""
    wanted = (wanted or '').strip()
    if wanted[:1] not in ('[', '('):
        return True     # empty, * or a bare version: only a recommendation
    for start, inner, end in re.findall(r'([\[(])([^\[\]()]*)([\])])', wanted):
        bounds = [b.strip() for b in inner.split(',')]
        if len(bounds) == 1:
            if not bounds[0] or compare(version, bounds[0]) == 0:
                return True
            continue
        low, high = bounds[:2]
        if low and (compare(version, low) < 0 or start == '(' and compare(version, low) == 0):
            continue
        if high and (compare(version, high) > 0 or end == ')' and compare(version, high) == 0):
            continue
        return True
    return False


def dependency_problems(files, minecraft, neoforge, made_compatible=()):
    """Returns (errors, warnings): what stops the game from starting, and what a mod only advises against.

    files: [{'file', 'mods', 'deps'}]. made_compatible: [{'mod', 'with', 'by'}] for a declared conflict between two
    mods that a third mod solves; it only counts while that third mod is in the pack.
    """
    present = {'minecraft': [minecraft], 'neoforge': [neoforge]}
    for mod, version in ALSO_ACCEPTED.get(minecraft, {}).items():
        present[mod].append(version)
    provider = {}
    for f in files:
        for mod, version in f.get('mods', {}).items():
            present.setdefault(mod, []).append(version)
            provider.setdefault(mod, f['file'])
    solved = {(m['mod'], m['with']) for m in made_compatible if m['by'] in present}
    errors, warnings = [], []
    for f in files:
        for owner, mod, kind, wanted in f.get('deps', []):
            versions = present.get(mod, [])
            fits = any(in_range(v, wanted) for v in versions)
            have = f'{mod} {versions[0]} ({provider.get(mod, "the loader")})' if versions else ''
            if kind == 'required' and not versions:
                errors.append(f'{f["file"]}: {owner} needs {mod} {wanted}, which is not in the pack')
            elif kind in ('required', 'optional') and versions and not fits:
                errors.append(f'{f["file"]}: {owner} needs {mod} {wanted}, but the pack has {have}')
            elif kind == 'incompatible' and fits and (owner, mod) not in solved:
                errors.append(f'{f["file"]}: {owner} does not work together with {have}')
            elif kind == 'discouraged' and fits:
                warnings.append(f'{f["file"]}: {owner} advises against {have}')
    return errors, warnings
