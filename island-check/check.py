"""Grows real islands on the headless test server and tells what they look like, without opening the game.

    python island-check/check.py hamlet                            one island, in plains, with seed 1
    python island-check/check.py village_center@minecraft:desert@7 this biome and seed
    python island-check/check.py huge_rocky@@1@ie_factory          with this rare structure
    python island-check/check.py forest@@1@@camp                   with this small thing to find; "any" for whichever comes
    python island-check/check.py rocky@minecraft:deep_dark@1@@@@-30 at this height (only in the overworld), instead of 120
    python island-check/check.py hamlet dungeon --seeds 3          seeds 1, 2 and 3 of both
    python island-check/check.py --list                            all island themes with their rare structures, and all finds

Asking for the same island again gives the same layout. Each island gets a folder with report.txt and pictures.
"""
import argparse
import difflib
import json
import os
import re
import shutil
import subprocess
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
DATA = ROOT / 'src/main/resources/data/skyseed/skyseed'
JAVA = {'1.21.1': 21, '26.1.2': 25}
PACK = ROOT / 'Modpack-growyourownworld/pack.lock.json'
PROFILE = 'modpack.modpack-growyourownworld.profile'     # where modpack-tools remembers the profile folder


def themes():
    """Theme -> its rare structures, those added by the overrides for other mods included."""
    found = {}
    for file in sorted((DATA / 'theme').rglob('*.json')):
        theme = json.loads(file.read_text('utf-8'))
        found[file.relative_to(DATA / 'theme').as_posix()[:-5]] = theme.get('rare_structures', [])
    for file in sorted((DATA / 'theme_override').rglob('*.json')):
        override = json.loads(file.read_text('utf-8'))
        name = override['target'].removeprefix('skyseed:')
        if name in found:
            found[name] = found[name] + override.get('rare_structures', [])
    return found


def list_themes():
    for name, rare in themes().items():
        if name.startswith('gametest/'):
            continue
        print(name)
        for structure in rare:
            needs = structure.get('requires', [])
            only = structure.get('biomes', [])
            print('    ' + structure['jigsaw']['pool'] + (f' (needs {", ".join(needs)})' if needs else '')
                  + (f' (in {", ".join(only)})' if only else ''))
    print('finds')
    for file in sorted((DATA / 'find').glob('*.json')):
        needs = json.loads(file.read_text('utf-8')).get('requires', [])
        print('    ' + file.stem + (f' (needs {", ".join(needs)})' if needs else ''))


def requests(islands, seeds):
    known, lines = themes(), []
    for island in islands:
        theme, biome, seed, rare, find, shape, height = (island.split('@') + [''] * 6)[:7]
        if theme not in known:
            close = [name for name in known if theme in name] or difflib.get_close_matches(theme, known, 3, .5)
            sys.exit(f"There is no island theme '{theme}'." + (f' Did you mean {", ".join(close)}?' if close else '')
                     + ' See --list.')
        for number in [seed] if seed else range(1, seeds + 1):
            # Without a height the line stays as it always was, for it decides on the layout.
            lines.append(f'{theme}|{biome}|{int(number)}|{rare}|{find}|{shape}' + (f'|{int(height)}' if height else ''))
    return list(dict.fromkeys(lines))


def java_home(minecraft):
    """A Java that can build this version: JAVA_HOME if it is new enough, else one of the usual places."""
    folders = [Path(os.environ[k]) for k in ('JAVA_HOME',) if os.environ.get(k)]
    for parent in (Path('C:/Program Files/Java'), Path('C:/Program Files/Eclipse Adoptium'), Path.home() / '.gradle/jdks',
                   Path('/usr/lib/jvm')):
        folders += sorted(parent.glob('*')) if parent.is_dir() else []
    usable = []
    for folder in folders:
        release = folder / 'release'
        version = re.search(r'JAVA_VERSION="(\d+)', release.read_text('utf-8', 'replace')) if release.is_file() else None
        if version and int(version[1]) >= JAVA[minecraft]:
            usable.append((int(version[1]), str(folder)))
    if not usable:
        sys.exit(f'Minecraft {minecraft} needs Java {JAVA[minecraft]}. Set JAVA_HOME to it.')
    return min(usable)[1]


def find_mods(wanted, folder):
    """The jars of these mods and of everything they require."""
    sys.path.insert(0, str(ROOT / 'modpack-tools'))
    from jars import read_jars
    jars = read_jars(sorted(Path(folder).glob('*.jar')), '1.21.1')
    provider = {mod: jar for jar in jars for mod in jar.mods}
    chosen, present, todo = [], {'minecraft', 'neoforge', 'java', 'skyseed'}, list(wanted)
    while todo:
        mod = todo.pop()
        if mod in present:      # also when it is packed inside a jar we already have
            continue
        if mod not in provider:
            sys.exit(f"The mod '{mod}' is not in {folder}")
        jar = provider[mod]
        chosen.append(Path(folder) / jar.file)
        present |= set(jar.mods)
        todo += [d[1] for d in jar.deps if d[2] == 'required' and d[0] in jar.mods]
    return chosen


def profile_mods():
    folder = subprocess.run(['git', 'config', '--get', PROFILE], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    if not folder:
        sys.exit('Say with --mods-from where the mod jars are: the mods folder of the CurseForge profile.')
    return str(Path(folder) / 'mods')


def reasons(log):
    """The lines that say why the server stopped: a mistake in the request, a mod that doesn't load, or a compile error."""
    found = re.findall(r'LogTestReporter\]: \S+ failed at [^!]*! (.+)|(Mod \S+ requires .+)|(\S+\.java:\d+: error: .+)'
                       r'|> (Could not .+)', re.sub(r'\x1b\[[\d;]*m', '', log))
    return list(dict.fromkeys(''.join(groups).strip()[:1500] for groups in found))[:12]


def grow(minecraft, lines, mods, neoforge, log):
    """Runs the test server. Returns the files it wrote."""
    run = ROOT / 'versions' / minecraft / 'run-islands'
    for name in ('islands', 'world', 'mods'):       # all three are made by this tool
        shutil.rmtree(run / name, ignore_errors=True)
    (run / 'mods').mkdir(parents=True)
    for mod in mods:
        shutil.copy2(mod, run / 'mods')
    (run / 'islands.txt').write_text('\n'.join(lines) + '\n', 'utf-8')
    command = [str(ROOT / ('gradlew.bat' if os.name == 'nt' else 'gradlew')), f':{minecraft}:runIslandCheck', '--no-daemon',
               '--console=plain']
    if neoforge:
        command.append(f'-Pneo_{minecraft}={neoforge}')
    with open(log, 'w', encoding='utf-8') as out:
        code = subprocess.run(command, cwd=ROOT, stdout=out, stderr=subprocess.STDOUT,
                              env={**os.environ, 'JAVA_HOME': java_home(minecraft)}).returncode
    if code != 0:
        sys.exit('\n'.join(['The islands were not grown.', *reasons(log.read_text('utf-8', 'replace')), f'Everything: {log}']))
    for line in log.read_text('utf-8', 'replace').splitlines():
        if 'island left out: ' in line:
            print('LEFT OUT: ' + line.split('island left out: ')[1] + '. Ask for another seed.', flush=True)
    return sorted((run / 'islands').glob('*.nbt'))


def draw(file, minecraft, mods, picture, views, caption, box=None, night=False, marks=False):
    from render import Blocks, Picture, Scene, game_jar, sheet
    scene, blocks = Scene(file), Blocks([game_jar(minecraft), *mods])
    sheet(picture, [(caption.format(v), Picture(scene, blocks, v, box, night, marks).draw()) for v in views])


def describe(file, minecraft, mods, folder, pool):
    """Writes the report of one island and starts drawing its pictures. Returns the report and the drawings under way."""
    from render import Blocks, Scene, game_jar
    from report import floors, report
    scene = Scene(file)
    shutil.rmtree(folder, ignore_errors=True)
    folder.mkdir(parents=True)
    shutil.copy2(file, folder / 'island.nbt')
    text = report(scene, Blocks([game_jar(minecraft), *mods]))
    (folder / 'report.txt').write_text(text, 'utf-8')
    this = (file, minecraft, mods)
    drawings = [pool.submit(draw, *this, folder / 'day.png', ('SE', 'NW'), 'Day, seen from {}'),
                pool.submit(draw, *this, folder / 'night.png', ('SE', 'NW'), 'Night, seen from {}', night=True)]
    sx, sy, sz = scene.size
    if scene.data.get('find'):
        x0, y0, z0, x1, y1, z1 = (int(v) for v in scene.data['find_box'])
        box = (max(x0 - 4, 0), max(y0 - 2, 0), max(z0 - 4, 0), min(x1 + 4, sx - 1), min(y1 + 2, sy - 1), min(z1 + 4, sz - 1))
        drawings.append(pool.submit(draw, *this, folder / 'find.png', ('SE', 'NW'), 'What there is to find, seen from {}', box))
    for y, places in floors(scene):
        xs, zs = [p[0] for p in places], [p[2] for p in places]
        box = (max(min(xs) - 2, 0), y - 1, max(min(zs) - 2, 0), min(max(xs) + 2, sx - 1), y + 1, min(max(zs) + 2, sz - 1))
        drawings.append(pool.submit(draw, *this, folder / f'floor-{y}.png', ('TOP', 'SE'),
                                    f'Height {y}, seen from {{}}. Orange = dark, red = out of reach', box, marks=True))
    return text, drawings


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('islands', nargs='*', help='theme[@biome[@seed[@rare structure[@find]]]]')
    parser.add_argument('--seeds', type=int, default=1, help='grow this many of each island that names no seed')
    parser.add_argument('--minecraft', default='1.21.1', choices=list(JAVA))
    parser.add_argument('--mods', default='', help='mod ids, comma separated; their jars come from the modpack profile')
    parser.add_argument('--mods-from', help='take the jars from this folder instead')
    parser.add_argument('--neoforge', help='NeoForge version; with --mods it is the one of the modpack')
    parser.add_argument('--out', type=Path, default=ROOT / 'build/island-check')
    parser.add_argument('--list', action='store_true')
    args = parser.parse_args()
    sys.stdout.reconfigure(encoding='utf-8')
    if args.list:
        return list_themes()
    if not args.islands:
        parser.error('name at least one island')
    lines = requests(args.islands, args.seeds)
    wanted = [m for m in args.mods.split(',') if m]
    if wanted and args.minecraft != '1.21.1' and not args.mods_from:
        sys.exit('The modpack is for 1.21.1. Give the jars for another version with --mods-from.')
    mods = find_mods(wanted, args.mods_from or profile_mods()) if wanted else []
    neoforge = args.neoforge
    if wanted and not neoforge and args.minecraft == '1.21.1':
        neoforge = json.loads(PACK.read_text('utf-8'))['loader'].removeprefix('neoforge-')
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    print(f'Growing {len(lines)} island(s) on {args.minecraft}' + (f' with {", ".join(m.name for m in mods)}' if mods else '')
          + '. This takes about a minute.', flush=True)
    files = grow(args.minecraft, lines, mods, neoforge, out / 'server.log')
    with ProcessPoolExecutor(min(8, os.cpu_count() or 1)) as pool:
        for file, (text, drawings) in [(f, describe(f, args.minecraft, mods, out / f.stem, pool)) for f in files]:
            for drawing in drawings:
                drawing.result()
            print(f'\n{text}\nPictures and this report: {out / file.stem}', flush=True)


if __name__ == '__main__':
    main()
