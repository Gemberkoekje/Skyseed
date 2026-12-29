"""Keeps MAP.md, the map of this project, up to date.

    python tools/map.py           fill in what can be read from the code and the data
    python tools/map.py --check   change nothing, fail if the map is out of date (GitHub does this on every pull request)

People write what things are for. This script writes which classes there are, what each of them uses, and which building
grows where. It also tells when the text names something that doesn't exist, or when a folder isn't on the map.
Needs nothing but Python and Git.
"""
import difflib
import json
import re
import subprocess
import sys
from collections import defaultdict
from functools import cache
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MAP = ROOT / 'MAP.md'
RESOURCES = ROOT / 'src/main/resources'
DATA = RESOURCES / 'data/skyseed'
CODE = ROOT / 'src/main/java/dev/gemberkoekje/skyseed'
PACKAGE = 'dev.gemberkoekje.skyseed'

# Nearly every class uses these, so the map says that once and leaves them out of the lists.
EVERYWHERE = {'Skyseed', 'Id', 'Ids', 'Lookup', 'Built', 'StructureParts'}
# Every folder directly in one of these has to be on the map.
FOLDERS_OF = ('', 'src/main/', 'src/main/resources/data/', 'src/main/resources/data/skyseed/',
              'src/main/resources/data/skyseed/worldgen/', 'src/main/resources/assets/skyseed/')
TODO = '?'  # stands where somebody still has to write a sentence

CLASS_LINE = re.compile(r'- \*\*(\w+)\*\* — ([^→]*?)(?: → (.*))?$')
PACKAGE_LINE = re.compile(r'### `([\w/]+)` — (.*)$')
TOKEN = re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'|//[^\n]*|/\*[\s\S]*?\*/')


@cache
def code_of(file):
    return without_comments(file.read_text(encoding='utf-8'))


def without_comments(java):
    """The code without comments and strings. What Stonecutter comments out for the other Minecraft version is code too."""
    out, pos, after_marker = [], 0, False
    for m in TOKEN.finditer(java):
        between, text = java[pos:m.start()], m[0]
        out.append(between)
        after_marker = after_marker and not between.strip()
        if text.startswith(('//?', '/*?')):
            after_marker = True
        else:
            if after_marker and text.startswith('/*') and not text.startswith('/**'):
                out.append(without_comments(text[2:-2]))
            after_marker = False
        out.append(' ')
        pos = m.end()
    return ''.join(out) + java[pos:]


@cache
def read_classes():
    """Every class with its folder and the classes of ours that it uses."""
    folder = {f.stem: f.parent.relative_to(CODE).as_posix().replace('.', '/', 1) + '/' for f in CODE.rglob('*.java')}
    folder = {name: '/' if f == '//' else f for name, f in folder.items()}
    full = {name: '.'.join([PACKAGE, *f.strip('/').split('/')]).rstrip('.') + '.' + name for name, f in folder.items()}
    uses = {}
    for file in CODE.rglob('*.java'):
        name = file.stem
        code = code_of(file)
        imports = set(re.findall(r'import (?:static )?([\w.]+)', code))
        body = re.sub(r'(?m)^\s*(?:import|package) .*$', '', code)
        words = set(re.findall(r'(?<![\w.])[A-Z]\w*', body))
        elsewhere = {i.rsplit('.', 1)[-1] for i in imports}
        uses[name] = {other for other in folder if other != name and (
            any(i == full[other] or i.startswith(full[other] + '.') for i in imports)
            or re.search(re.escape(full[other]) + r'\b', body)
            or folder[other] == folder[name] and other in words and other not in elsewhere)}
    return folder, uses


def used_by_this(name, folder, uses):
    """What goes after the arrow of one class."""
    if folder[name].startswith('gametest'):
        return ''  # tests use nearly everything
    found = uses[name] - EVERYWHERE
    templates = {n for n in folder if n.endswith('Templates')}
    if templates <= found:
        found = found - templates | {'every *Templates class'}
    return ', '.join(sorted(found, key=str.lower))


def write_classes(old):
    """The list of classes, with the sentences that were there."""
    folder, uses = read_classes()
    sentence, order = {}, {}
    for line in old.splitlines():
        if m := PACKAGE_LINE.match(line):
            order[m[1]] = m[2]
        elif m := CLASS_LINE.match(line):
            sentence[m[1]] = m[2].strip()
    lines = []
    for where in [*(f for f in order if f in folder.values()), *sorted(set(folder.values()) - set(order))]:
        lines += ['', f'### `{where}` — {order.get(where, TODO)}', '']
        for name in sorted((n for n in folder if folder[n] == where), key=str.lower):
            arrow = used_by_this(name, folder, uses)
            lines.append(f'- **{name}** — {sentence.get(name, TODO)}' + (f' → {arrow}' if arrow else ''))
    gone = {name: text for name, text in sentence.items() if name not in folder}
    return '\n'.join(lines[1:]) + '\n', gone


def pools_in(node, rare=False, needs=()):
    """The buildings that an island's file names: (pool, whether it is a rare one, the mods it needs)."""
    if isinstance(node, dict):
        needs = node.get('requires', needs)
        for key, value in node.items():
            if key == 'pool' and isinstance(value, str):
                yield value, rare, needs
            else:
                yield from pools_in(value, rare or key == 'rare_structures', needs)
    elif isinstance(node, list):
        for value in node:
            yield from pools_in(value, rare, needs)


def by_size(themes, every):
    """forest, forest_large, huge_forest -> forest (all sizes)."""
    left, out = set(themes), []
    for base in sorted({re.sub(r'^huge_|_large$', '', t) for t in themes}):
        sizes = {base, f'{base}_large', f'huge_{base}'} & every
        out += [f'{base} (all sizes)'] if len(sizes) > 1 and sizes <= left else sorted(sizes & left)
        left -= sizes
    return ', '.join(out + sorted(left)) or '–'


def write_buildings(_):
    """Every building: the classes that make it and the islands it grows on."""
    writers = defaultdict(set)  # a large building has a class of its own, beside that of its small one
    source = {f.stem: f.read_text(encoding='utf-8') for f in (CODE / 'worldgen/structure').glob('*.java')}
    folders = {f.name for f in (DATA / 'structure').iterdir()} - {'gametest', 'find'}  # a find is no building
    for name, folder in re.findall(r'(\w+)\.generateInto\(base(?:\.resolve\("(\w+)"\))?', source['DevStructureGenerator']):
        for f in [folder] if folder else [f for f in folders if re.search(rf'"{f}["/]', source[name])]:
            writers[f].add(name)

    pools = defaultdict(set)  # folder of a building -> the pools that place its files
    for file in (DATA / 'worldgen/template_pool').rglob('*.json'):
        pool = 'skyseed:' + file.relative_to(DATA / 'worldgen/template_pool').parts[0]
        for place in re.findall(r'"location"\s*:\s*"(\w+:\w+)', file.read_text(encoding='utf-8')):
            pools[place.removeprefix('skyseed:') if place.startswith('skyseed:') else pool].add(pool)

    own, rare, only_with = defaultdict(set), defaultdict(set), defaultdict(set)
    themes = {f.stem for f in (DATA / 'skyseed/theme').glob('*.json')}
    for file in [*(DATA / 'skyseed/theme').glob('*.json'), *(DATA / 'skyseed/theme_override').glob('*.json')]:
        theme = json.loads(file.read_text(encoding='utf-8'))
        name, mod = file.stem, ''
        if file.parent.name == 'theme_override':  # <mod>_<theme>, sometimes with a word more
            name = theme['target'].split(':')[1]
            mod = file.stem.split('_' + name)[0]
        for pool, is_rare, needs in pools_in(theme):
            building = pool.split('/')[0]
            (rare if is_rare else own)[building].add(name)
            only_with[building].add(' and '.join(needs) or mod)

    lines = ['| Building | Made by | Its own island | A rare find on | Only with |', '|---|---|---|---|---|']
    ours = {pool for f in folders for pool in pools[f]}
    for building in [*sorted(folders), *sorted((set(own) | set(rare)) - ours)]:
        at = pools[building] or {building}
        islands = [by_size({t for pool in at for t in where[pool]}, themes) for where in (own, rare)]
        if islands == ['–', '–']:
            islands[0] = 'none, not in use'
        mods = set().union(*(only_with[pool] for pool in at))
        if building.count(':') and not building.startswith('skyseed:'):
            mods = {building.split(':')[0]}
        made_by = ', '.join(sorted(writers[building])) or TODO if building in folders else 'the other mod'
        lines.append(f'| {building.removeprefix("skyseed:")} | {made_by} | {islands[0]} | {islands[1]} | '
                     f'{"–" if "" in mods else ", ".join(sorted(mods)) or "–"} |')
    return '\n'.join(lines) + '\n', {}


def exists(name, folder):
    """Whether a name between backticks is there. <something> stands for any name."""
    m = re.fullmatch(r'([A-Z]\w+)(?:\.(\w+))?', name)
    if m and m[2] not in ('md', 'java'):  # a class, or something in it
        if m[1] not in folder:
            return False
        file = CODE / folder[m[1]].strip('/') / f'{m[1]}.java'
        return not m[2] or re.search(rf'\b{m[2]}\b', code_of(file)) is not None
    if re.fullmatch(r'[\w<>.-]+(/[\w<>.-]*)+|\w[\w.-]*\.[a-z]+', name):  # a folder or a file
        pattern = re.sub(r'<[^>]*>', '*', name).strip('/')
        return any(found.is_dir() or not name.endswith('/') for base in (ROOT, RESOURCES, CODE) for found in base.glob(pattern))
    return True  # not a name of ours


def look_over(text):
    """What only a person can put right."""
    folder = read_classes()[0]
    problems = []
    for number, line in enumerate(text.splitlines(), 1):
        if re.search(rf'— {re.escape(TODO)}(?: →|$)|\| {re.escape(TODO)} \|', line):
            problems.append(f'MAP.md:{number}: write what this is for, in one sentence: {line}')
        for name in re.findall(r'`([^`\s]+)`', line):
            if ':' not in name and not PACKAGE_LINE.match(line) and not exists(name, folder):
                problems.append(f'MAP.md:{number}: `{name}` does not exist')
    files = subprocess.run(['git', 'ls-files', '-z', '--cached', '--others', '--exclude-standard'], cwd=ROOT, check=True,
                           capture_output=True).stdout.decode('utf-8').split('\0')
    named = set(re.findall(r'`([^`\s]+)`', text))
    for parent in FOLDERS_OF:
        inside = {f[len(parent):].split('/')[0] for f in files
                  if f.startswith(parent) and '/' in f[len(parent):] and (ROOT / f).exists()}
        for name in sorted(inside):
            path = f'{parent}{name}/'
            if not named & {path, path.removeprefix('src/main/resources/')}:
                problems.append(f'MAP.md: the folder `{path}` is not on the map')
    return problems


def differences(old, new):
    """The lines that are out of date, short enough to read in a log."""
    changes = list(difflib.unified_diff(old.splitlines(), new.splitlines(), lineterm='', n=0))[2:]
    return [f'  {line[0]} {line[1:]}' for line in changes if line[0] != '@' and line[1:]]


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    check = sys.argv[1:] == ['--check']
    if sys.argv[1:] and not check:
        sys.exit(__doc__)
    old = MAP.read_text(encoding='utf-8')
    if re.search(r'(?m)^(<<<<<<<|>>>>>>>)', old):
        sys.exit('MAP.md still has a merge conflict. Keep the sentences of both sides, then run this again.')
    new, gone = old, {}
    for part, write in (('classes', write_classes), ('buildings', write_buildings)):
        start, end = f'<!-- {part}: ', f'<!-- end of {part} -->'
        before, rest = new.split(start, 1)
        comment, rest = rest.split('\n', 1)
        body, after = rest.split(end, 1)
        filled, dropped = write(body)
        gone |= dropped
        new = f'{before}{start}{comment}\n\n{filled}\n{end}{after}'
    problems = look_over(new)
    if check and new != old:
        problems.insert(0, 'MAP.md is out of date. Run `python tools/map.py` and commit it. This would change:\n'
                        + '\n'.join(differences(old, new)))
    if not check and new != old:
        with MAP.open('w', encoding='utf-8', newline='\n') as out:
            out.write(new)
        print('MAP.md is filled in again. Read the sentences of what you changed: are they still true?')
        for name, text in gone.items():
            print(f'  {name} is gone. Its sentence was: {text}')
    if problems:
        print('\n'.join(problems))
        sys.exit(1)
    print('MAP.md is up to date.')


if __name__ == '__main__':
    main()
