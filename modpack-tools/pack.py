"""Builds and releases the CurseForge modpacks in this repo. README.md next to this file explains the steps.

    python modpack-tools/pack.py sync      CurseForge profile -> repo, then check
    python modpack-tools/pack.py apply     fixes made in the repo -> CurseForge profile
    python modpack-tools/pack.py quests    check the quests again after changing them in the repo
    python modpack-tools/pack.py check     is the pack in the repo fit to release?
    python modpack-tools/pack.py build     make the zip that CurseForge accepts
    python modpack-tools/pack.py notes     the changelog of a version
    python modpack-tools/pack.py publish   upload a built zip (GitHub does this for a version tag)
    python modpack-tools/pack.py target    which pack and version a tag stands for (for GitHub)
    python modpack-tools/pack.py updates   which mods have a newer version (GitHub does this every Monday)

All but target take --pack <a part of the pack's folder name>; updates looks at every pack without it.
Standard library only. sync, apply and quests need the profile; everything else also runs on GitHub.
"""
import argparse
import hashlib
import html
import json
import os
import re
import shutil
import subprocess
import sys
import time
import tomllib
import urllib.error
import urllib.request
import uuid
import zipfile
from datetime import datetime
from functools import cmp_to_key
from pathlib import Path

import jars
import questcheck
import questneeds
import updates

ROOT = Path(__file__).resolve().parent.parent
CURSEFORGE = 'https://minecraft.curseforge.com/api'
FOLDERS = {6: 'mods', 12: 'resourcepacks', 6552: 'shaderpacks'}     # CurseForge's id per kind of project
SETTINGS = ('config', 'defaultconfigs', 'kubejs')                   # folders of the profile that belong to the pack
SECRET = re.compile(r'''["']?\b(auth|token|password|passwd|secret|api_?key)["']?\s*[:=]\s*["']?[\w\-+/=.]{16,}''', re.I)
HOME_PATH = re.compile(r'[A-Za-z]:[\\/]+Users[\\/]|/(?:home|Users)/\w')
SAVED_AT = re.compile(rb'^#\w{3} \w{3} \d\d \d\d:\d\d:\d\d \S+ \d{4}\n', re.M)    # Java dates a .properties file on every save
VOLUME = re.compile(rb'^(soundCategory_master:).*$', re.M)       # in options.txt; how loud your own game is
VERSION = re.compile(r'\d+(?:\.\d+)+(?:-(alpha|beta)(?:\.\d+)?)?')

# Headlines about developer matters: these words, or a name in `code` that isn't a /command.
NOT_FOR_PLAYERS = re.compile(r'(?i:gametest|golden master|code.review|documentation|refactor|diagnostic|\bdebug\b)|\bCI\b|`[^/`][^`]*`')
PLAN_REFERENCE = re.compile(r'\s*\((?=[^()]*→)(?:[^()]|\([^()]*\))*\)')      # (→ [SIGNOFFPLAN](SIGNOFFPLAN.md) T1)


class PackError(Exception):
    """A problem the user has to solve; shown without a stack trace."""


class Pack:
    def __init__(self, folder):
        self.dir = ROOT / folder
        self.name = self.dir.name
        self.overrides = self.dir / 'overrides'
        self.settings = json.loads((self.dir / 'pack.json').read_text('utf-8'))
        self.lock_file = self.dir / 'pack.lock.json'

    def lock(self):
        return json.loads(self.lock_file.read_text('utf-8')) if self.lock_file.exists() else None

    def save_lock(self, lock):
        # One line per mod and per file, so a git diff shows what changed.
        def rows(value, one):
            return ',\n'.join('  ' + one(v) for v in value)
        dump = lambda o: json.dumps(o, ensure_ascii=False)
        parts = [f' "{k}": {dump(v)}' for k, v in lock.items() if k not in ('files', 'overrides')]
        parts.append(' "files": [\n' + rows(lock['files'], dump) + '\n ]')
        parts.append(' "overrides": {\n' + rows(lock['overrides'].items(), lambda i: f'{dump(i[0])}: {dump(i[1])}') + '\n }')
        write(self.lock_file, ('{\n' + ',\n'.join(parts) + '\n}\n').encode('utf-8'))


def git(*args, data=None, ok=(0,)):
    run = subprocess.run(['git', '-C', str(ROOT), '-c', 'core.quotepath=off', *args], input=data, capture_output=True)
    if run.returncode not in ok:
        raise PackError(f'git {args[0]} failed: {run.stderr.decode("utf-8", "replace").strip()}')
    return run.stdout.decode('utf-8')


def content(path):
    """A file's bytes, or None when there is no such file. Text gets LF line endings and loses its save date and your volume."""
    if not path.is_file():
        return None
    raw = path.read_bytes()
    return raw if b'\0' in raw else VOLUME.sub(rb'\g<1>1.0', SAVED_AT.sub(b'', raw.replace(b'\r\n', b'\n')))


def write(path, raw):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(raw)


def digest(raw):
    return None if raw is None else hashlib.sha256(raw).hexdigest()[:16]


# ---------- the CurseForge profile ----------
class Profile:
    def __init__(self, folder):
        self.dir = Path(folder)
        file = self.dir / 'minecraftinstance.json'
        if not file.is_file():
            raise PackError(f'{self.dir} is not a CurseForge profile (it has no minecraftinstance.json)')
        self.instance = json.loads(file.read_text('utf-8-sig'))
        self.minecraft = self.instance['gameVersion']
        self.loader = self.instance['baseModLoader']['name']

    @classmethod
    def find(cls, pack, given):
        """The profile given on the command line, else the one used last time (kept in this PC's git config)."""
        key = f'modpack.{pack.name.lower()}.profile'
        folder = given or git('config', '--get', key, ok=(0, 1)).strip()
        if not folder:
            raise PackError('tell me once where the CurseForge profile is: --profile "<folder>"')
        profile = cls(folder)
        if given:
            git('config', key, str(profile.dir.resolve()))
        return profile

    def installed(self):
        """(entry for the lock, file on disk) for everything CurseForge installed and that is switched on."""
        out, problems, known = [], [], set()
        for addon in self.instance['installedAddons']:
            file, folder = addon['installedFile'], FOLDERS.get(addon['categoryClassID'])
            if not folder:
                problems.append(f'{addon["name"]} is of a kind this script does not know ({addon["categoryClassID"]})')
                continue
            path = self.dir / folder / file['fileName']
            known.add(path.name)
            if not addon.get('isEnabled', True):
                print(f'  switched off in the profile, so left out: {addon["name"]}')
            elif not path.is_file():
                problems.append(f'{folder}/{path.name} is missing; repair the profile in the CurseForge app')
            else:
                out.append(({'project': addon['addonID'], 'id': file['id'], 'kind': folder, 'name': addon['name'],
                             'author': addon.get('primaryAuthor') or '', 'url': addon.get('webSiteURL') or '',
                             'file': path.name}, path))
        problems += [f'mods/{p.name} was not installed through CurseForge, so players would not get it'
                     for p in sorted((self.dir / 'mods').glob('*.jar')) if p.name not in known]
        if problems:
            raise PackError('\n'.join(problems))
        return sorted(out, key=lambda e: (list(FOLDERS.values()).index(e[0]['kind']), e[0]['name'].lower(), e[0]['id']))

    def settings(self):
        """The paths of the settings that belong to the pack, before .gitignore is applied."""
        paths = [p.relative_to(self.dir).as_posix() for folder in SETTINGS
                 for p in (self.dir / folder).rglob('*') if p.is_file() and not sample_script(p)]
        shader = active_shader(content(self.dir / 'config/iris.properties'))
        return paths + [p for p in ('options.txt', f'shaderpacks/{shader}.txt') if (self.dir / p).is_file()]

    def game_jars(self):
        """(NeoForge, Minecraft): the jars with their own recipes and tags."""
        version = self.loader.removeprefix('neoforge-')
        install = self.dir.parent.parent / 'Install'
        found = [install / f'libraries/net/neoforged/neoforge/{version}/neoforge-{version}-universal.jar',
                 install / f'versions/{self.minecraft}/{self.minecraft}.jar']
        for path in found:
            if not path.is_file():
                raise PackError(f'{path} is missing; start the game once from the CurseForge app')
        return found

    def running(self):
        if os.name != 'nt':
            return False
        query = ("@(Get-CimInstance Win32_Process | Where-Object { $_.Name -match '^(java|javaw|Minecraft)' -and "
                 "$_.CommandLine -and $_.CommandLine.Contains($env:PACK_PROFILE) }).Count")
        run = subprocess.run(['powershell', '-NoProfile', '-Command', query], capture_output=True, text=True,
                             env={**os.environ, 'PACK_PROFILE': self.dir.name})
        if run.returncode or not run.stdout.strip().isdigit():
            raise PackError('could not see whether the game is running, so nothing was changed')
        return run.stdout.strip() != '0'


def sample_script(path):
    """KubeJS writes these "Hello, World!" scripts itself when they are missing."""
    return path.name == 'main.js' and path.stat().st_size < 200 and b'example script)' in path.read_bytes()


def active_shader(iris):
    match = re.search(rb'^shaderPack=(.+)$', iris or b'', re.M)
    return match[1].decode('utf-8').strip() if match else ''


# ---------- sync and apply ----------
def compare(pack, profile, lock):
    """Every settings file as {path: (state, content in the repo, content in the profile)}.

    The lock remembers each file as it was at the last sync. That tells a change made in the repo from one made in the
    profile, so a sync can't undo a fix that never reached the profile.
    """
    repo = {p.relative_to(pack.overrides).as_posix() for p in pack.overrides.rglob('*')
            if p.is_file() and p.name != '.gitkeep'}
    prefix = pack.overrides.relative_to(ROOT).as_posix() + '/'
    spelled = {p.lower(): p for p in repo}      # Windows ignores case, git and GitHub don't
    theirs = {spelled.get(p.lower(), p) for p in profile.settings()}
    listing = '\0'.join(prefix + p for p in sorted(repo | theirs)).encode('utf-8')
    ignored = git('check-ignore', '--no-index', '-z', '--stdin', data=listing, ok=(0, 1)).split('\0')
    out = {}
    for path in sorted((repo | theirs) - {p[len(prefix):] for p in ignored}):
        mine = content(pack.overrides / path)
        other = content(profile.dir / path) if path in theirs else None
        before = lock['overrides'].get(path) if lock else digest(mine)
        state = ('same' if mine == other else 'profile' if digest(mine) == before
                 else 'repo' if digest(other) == before else 'both')
        out[path] = state, mine, other
    return out


def sync(pack, profile, prefer=None):
    lock = pack.lock()
    print(f'{profile.dir} -> {pack.name}')
    installed = profile.installed()
    files = compare(pack, profile, lock)
    clash = [p for p, f in files.items() if f[0] == 'both']
    if clash and not prefer:
        raise PackError('changed in the repo and in the profile since the last sync, so nothing was written:\n'
                        + '\n'.join(f'  {p}' for p in clash)
                        + '\nCompare them, then run this again with --prefer repo or --prefer profile.')
    base, kept = {}, []
    for path, (state, mine, other) in files.items():
        if state == 'profile' or state == 'both' and prefer == 'profile':
            print(f'  {"removed" if other is None else "new    " if mine is None else "changed"}  {path}')
            if other is None:
                (pack.overrides / path).unlink()
            else:
                write(pack.overrides / path, other)
        elif state != 'same':
            kept.append(path)
        if other is not None:
            base[path] = digest(other)
    read = jars.read_jars([p for e, p in installed if e['kind'] == 'mods'], profile.minecraft)
    by_name = {j.file: j for j in read}
    entries = [{**e, 'mods': by_name[e['file']].mods, 'deps': by_name[e['file']].deps} if e['kind'] == 'mods' else e
               for e, _ in installed]
    new = {'minecraft': profile.minecraft, 'loader': profile.loader, 'questCheck': None, 'files': entries, 'overrides': base}
    for line in mod_changes(lock, new) if lock else [f'{len(entries)} mods and packs recorded']:
        print('  ' + line)
    pack.save_lock(new)
    write(pack.dir / 'mods.txt', mod_list(entries).encode('utf-8'))
    if kept:
        print(f'\n{len(kept)} fixes in the repo are not in your profile yet. They were kept; "apply" copies them over:')
        print(*(f'  {p}' for p in kept), sep='\n')
    return check_quests(pack, profile, read)


def apply(pack, profile):
    lock = pack.lock()
    if not lock:
        raise PackError('run sync first')
    files = compare(pack, profile, lock)
    todo = [p for p, f in files.items() if f[0] == 'repo']
    clash = [p for p, f in files.items() if f[0] == 'both']
    if clash:
        print('left alone, because your profile changed them too:', *(f'  {p}' for p in clash), sep='\n')
    if not todo:
        print('your profile already has every fix from the repo')
        return
    if profile.running():
        raise PackError('close the game first; it would write its own settings back')
    backup = profile.dir / 'pack-backups' / datetime.now().strftime('%Y-%m-%d %H.%M.%S')
    for path in todo:
        target = profile.dir / path
        if target.is_file():
            (backup / path).parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(target, backup / path)
    for path in todo:
        mine = files[path][1]
        print(f'  {"removed" if mine is None else "copied "}  {path}')
        if mine is None:
            (profile.dir / path).unlink()
            lock['overrides'].pop(path, None)
        else:
            write(profile.dir / path, mine)
            lock['overrides'][path] = digest(mine)
    pack.save_lock(lock)
    print(f'the old files are in {backup}')


def has_quests(pack):
    return any(p.startswith('config/ftbquests/quests/') for p in tracked(pack))


def check_quests(pack, profile, read=None):
    """Runs the quest check with the profile's jars and records the result in the lock, for GitHub to look at."""
    if not has_quests(pack):
        print('\nthis pack has no quests to check')
        return
    lock = pack.lock()
    if not lock:
        raise PackError('run sync first')
    installed = [(e, p) for e, p in profile.installed() if e['kind'] == 'mods']
    here, there = {e['id'] for e, _ in installed}, {f['id'] for f in lock['files'] if f['kind'] == 'mods'}
    if here != there or profile.loader != lock['loader']:
        raise PackError('your profile has other mods than the repo; run sync first')
    read = read or jars.read_jars([p for _, p in installed], profile.minecraft)
    neoforge, vanilla = jars.read_jars(profile.game_jars(), profile.minecraft)
    chapters, lang, problems = questcheck.load_quests(pack.overrides / 'config/ftbquests/quests')
    data = questcheck.PackData(pack.overrides, [*read, neoforge], vanilla)
    more, blocked, summary = questcheck.check(chapters, lang, data, pack.settings.get('nowhereYet'), pack.settings.get('leftOut'))
    problems += more
    print(f'\nquest check: {summary}')
    if chapters:
        more, needs = questneeds.check(chapters, lang, data, blocked, pack.settings.get('questsLater'))
        problems += more
        report_needs(pack.dir / 'quest-needs.txt', needs)
    lock['questCheck'] = {'inputs': quest_inputs(pack, lock), 'problems': problems, 'summary': summary}
    pack.save_lock(lock)


def report_needs(path, needs):
    """Writes what every quest needs, and says what a mod update or an edit changed about that."""
    old = (content(path) or b'').decode('utf-8')
    changed = questneeds.changes(old, needs) if old else []
    if changed:
        print('what quests need has changed, so read their texts again:', *(f'  {line}' for line in changed), sep='\n')
    write(path, needs.encode('utf-8'))


def quest_inputs(pack, lock):
    """A fingerprint of everything the quest check looks at."""
    sha = hashlib.sha256()
    for name in ('questcheck.py', 'questneeds.py', 'jars.py', 'snbt.py'):
        sha.update(content(Path(__file__).with_name(name)))
    for setting in ('questsLater', 'nowhereYet', 'leftOut'):
        sha.update(json.dumps(pack.settings.get(setting, {})).encode())
    sha.update(repr((lock['minecraft'], lock['loader'], sorted(f['id'] for f in lock['files']))).encode())
    for path in tracked(pack):
        if path.startswith(('config/ftbquests/quests/', 'kubejs/')):
            sha.update(f'{path}\0{digest(content(pack.overrides / path))}\0'.encode())
    return sha.hexdigest()[:16]


# ---------- check ----------
def tracked(pack):
    """The files that go in the zip: everything in overrides/ that git keeps or would keep."""
    prefix = pack.overrides.relative_to(ROOT).as_posix() + '/'
    listing = git('ls-files', '-z', '--cached', '--others', '--exclude-standard', '--', prefix).split('\0')
    return sorted({p[len(prefix):] for p in listing if p and not p.endswith('/.gitkeep') and (ROOT / p).is_file()})


def check(pack):
    """(errors, warnings) for the pack as it is in the repo. Needs no mod jars."""
    lock = pack.lock()
    if not lock:
        return ['there is no pack.lock.json yet; run sync'], []
    files = lock['files']
    errors, warnings = jars.dependency_problems([f for f in files if f['kind'] == 'mods'], lock['minecraft'],
                                                lock['loader'].removeprefix('neoforge-'),
                                                pack.settings.get('madeCompatible', []))
    seen = {}
    for f in files:
        if seen.setdefault(f['project'], f) is not f:
            errors.append(f'{f["name"]} is in the pack twice: {seen[f["project"]]["file"]} and {f["file"]}')
    for path in tracked(pack):
        raw = content(pack.overrides / path)
        if path.startswith('mods/') or path.endswith(('.jar', '.zip')):
            errors.append(f'overrides/{path}: other people\'s files don\'t belong in the repo, and CurseForge refuses them')
            continue
        text = raw.decode('utf-8-sig', 'replace')
        if SECRET.search(text):
            errors.append(f'overrides/{path} seems to contain a password or token')
        if HOME_PATH.search(text):
            errors.append(f'overrides/{path} contains a path on someone\'s PC')
        try:
            if path.endswith('.toml'):
                tomllib.loads(text)
            elif path.endswith('.json'):
                json.loads(text)
        except ValueError as e:
            errors.append(f'overrides/{path} can\'t be read: {e}')
    for path, line in pack.settings.get('mustStay', {}).items():
        text = (content(pack.overrides / path) or b'').decode('utf-8-sig', 'replace')
        if line not in map(str.strip, text.splitlines()):   # a setting under a [heading] is indented
            errors.append(f'overrides/{path} must say "{line}" (mustStay in pack.json); '
                          'change it in the profile too, or the next sync brings the old value back')
    errors += look_problems(pack, files)
    result = lock.get('questCheck')
    if not has_quests(pack):
        pass
    elif not result or result['inputs'] != quest_inputs(pack, lock):
        errors.append('the quests, scripts or mods changed after the last quest check; '
                      'run "python modpack-tools/pack.py quests" on the PC with the profile')
    else:
        errors += result['problems']
    return errors, warnings


def look_problems(pack, files):
    """The game silently drops a resource pack or shader that is not there, so look for wrong names."""
    problems, names = [], {f['file'] for f in files}
    options = (content(pack.overrides / 'options.txt') or b'').decode('utf-8')
    line = re.search(r'^resourcePacks:(.+)$', options, re.M)
    chosen = [p.removeprefix('file/') for p in json.loads(line[1]) if p.startswith('file/')] if line else []
    problems += [f'options.txt turns on the resource pack "{p}", which is not in the pack' for p in chosen if p not in names]
    problems += [f'the resource pack "{f["file"]}" is in the pack, but options.txt does not turn it on'
                 for f in files if f['kind'] == 'resourcepacks' and f['file'] not in chosen]
    shader = active_shader(content(pack.overrides / 'config/iris.properties'))
    base, _, patch = shader.partition(' + ')    # Euphoria Patches makes "<shader> + EuphoriaPatches_<version>" itself
    patch_version = patch.removeprefix('EuphoriaPatches_')
    if shader and not {base, base + '.zip'} & names:
        problems.append(f'iris.properties selects the shader "{base}", which is not in the pack')
    if patch and not any(n.startswith(f'EuphoriaPatcher-{patch_version}-') for n in names):
        problems.append(f'iris.properties selects "{patch}", but the pack has another version of Euphoria Patches')
    return problems


# ---------- build, notes and publish ----------
def release_type(version):
    match = VERSION.fullmatch(version)
    if not match:
        raise PackError(f'"{version}" is not a version like 0.231.0 or 0.231.0-beta.1')
    return match[1] or 'release'


def full_name(pack, lock, version):
    return f'{pack.settings["name"]}-{lock["minecraft"]}_{version}'


def build(pack, version, out):
    release_type(version)
    lock = pack.lock()
    if not lock:
        raise PackError('run sync first')
    manifest = {
        'minecraft': {'version': lock['minecraft'], 'modLoaders': [{'id': lock['loader'], 'primary': True}]}
                     | {k: pack.settings[k] for k in ('recommendedRam',) if k in pack.settings},
        'manifestType': 'minecraftModpack', 'manifestVersion': 1, 'name': pack.settings['name'],
        'version': f'{lock["minecraft"]}_{version}', 'author': pack.settings['author'],
        'files': [{'projectID': f['project'], 'fileID': f['id'], 'required': True} for f in lock['files']],
        'overrides': 'overrides'}
    credits = ''.join(f'<li><a href="{html.escape(f["url"])}">{html.escape(f["name"])} (by {html.escape(f["author"])})</a></li>\n'
                      for f in lock['files'])
    out.mkdir(parents=True, exist_ok=True)
    target = out / (full_name(pack, lock, version) + '.zip')
    with zipfile.ZipFile(target, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        def add(name, raw):
            info = zipfile.ZipInfo(name, (2020, 1, 1, 0, 0, 0))     # a fixed date: same input, same zip
            info.compress_type, info.external_attr = zipfile.ZIP_DEFLATED, 0o644 << 16
            z.writestr(info, raw)
        add('manifest.json', json.dumps(manifest, indent=2, ensure_ascii=False).encode('utf-8'))
        add('modlist.html', f'<ul>\n{credits}</ul>\n'.encode('utf-8'))
        for path in tracked(pack):
            add(f'overrides/{path}', content(pack.overrides / path))
    return target


def mod_list(files):
    sections = []
    for kind in FOLDERS.values():
        names = sorted((f['file'] for f in files if f['kind'] == kind), key=str.lower)
        sections.append('\n'.join([f'# {kind} ({len(names)})', *names]) + '\n')
    return '\n'.join(sections)


def mod_changes(old, new, told=0):
    """One line per changed mod, except the project that was already told about."""
    before, after = ({f['project']: f for f in lock['files'] if f['project'] != told} for lock in (old, new))
    out = [f'Added {f["name"]}' for p, f in after.items() if p not in before]
    out += [f'Removed {f["name"]}' for p, f in before.items() if p not in after]
    out += [f'Updated {f["name"]}: {before[p]["file"]} → {f["file"]}' for p, f in after.items()
            if p in before and before[p]['id'] != f['id']]
    if old['loader'] != new['loader']:
        out.append(f'Updated the mod loader: {old["loader"]} → {new["loader"]}')
    return out


def changelog(path):
    """{version: text} for a changelog with a "## [version]" heading per version."""
    text = (content(path) or b'').decode('utf-8')
    return {v: body.strip() for v, body in re.findall(r'^## \[([^\]\n]+)\][^\n]*\n(.*?)(?=^## \[|\Z)', text, re.M | re.S)}


def flagship_changes(pack, old, new):
    """What changed in the mod this pack is built around: "In short" as it is, then the headline of every change in its changelog.

    Covers every version after the one in the old lock, so also those that no pack ever had.
    """
    flagship = pack.settings.get('flagship')
    if not flagship:
        return ''

    def version_in(lock):
        file = next((f for f in lock['files'] if f['project'] == flagship['project']), None)
        return file['mods'][flagship['mod']].rpartition('_')[2] if file else ''     # 1.21.1_0.231.0 -> 0.231.0

    now, before = version_in(new), version_in(old) if old else ''
    changes, short = {}, []
    for version, text in changelog(ROOT / flagship['changelog']).items():
        if not now or not VERSION.fullmatch(version) or jars.compare(version, now) > 0:
            continue
        if version != now if not before else jars.compare(version, before) <= 0:     # a first pack tells about one version
            continue
        for heading, body in re.findall(r'^### ([^\n]+)\n(.*?)(?=^### |\Z)', text, re.M | re.S):
            if heading.strip() == 'In short':
                short.append(body.strip())
                continue
            if heading.strip() == 'Internal':       # for whoever works on the mod
                continue
            for item in re.findall(r'^- (.+?)(?=^- |\Z)', body, re.M | re.S):
                bold = re.match(r'\*\*(.+?)\*\*', item, re.S)
                line = ' '.join((bold[1] if bold else re.split(r'(?<=\.)\s', item)[0]).split())
                line = PLAN_REFERENCE.sub('', line).rstrip('.:,')
                if not NOT_FOR_PLAYERS.search(line):
                    changes.setdefault(heading.strip(), []).append(f'- {line}.')
    if not changes and not short:
        return ''
    order = ['Added', 'Changed', 'Fixed', 'Removed']
    parts = ['### In short\n\n' + '\n\n'.join(short)] if short else []
    parts += [f'### {h}\n\n' + '\n'.join(changes[h]) for h in sorted(changes, key=lambda h: (order + [h]).index(h))]
    link = flagship['link'].replace('{version}', now)
    return f'## {flagship["name"]} {now}\n\n' + '\n\n'.join(parts) + f'\n\n[Everything about these changes]({link})'


def notes(pack, version):
    """What to tell players: the flagship mod's changes, the version's section of CHANGELOG.md, and the changed mods."""
    release_type(version)
    plain = version.partition('-')[0]           # a beta uses the notes of the version it leads to
    written = changelog(pack.dir / 'CHANGELOG.md')
    section = written.get(version) or written.get(plain, '')
    prefix, earlier = pack.settings['tagPrefix'], []
    for tag in git('tag', '--list', f'{prefix}*').split():
        other = VERSION.fullmatch(tag[len(prefix):])
        # A release tells what changed since the last release, not since its own betas.
        if other and jars.compare(other[0], version) < 0 and not (other[1] and release_type(version) == 'release'):
            earlier.append(other[0])
    new, old = pack.lock(), None
    if earlier:
        last = max(earlier, key=cmp_to_key(jars.compare))
        old = json.loads(git('show', f'{prefix}{last}:{pack.name}/pack.lock.json'))
    top = flagship_changes(pack, old, new)
    changes = mod_changes(old, new, pack.settings['flagship']['project'] if top else 0) if old else []
    mods = '### Mods\n\n' + '\n'.join(f'- {c}' for c in changes) if changes else ''
    heading = '## The modpack' if top and (section or mods) else ''
    text = '\n\n'.join(part for part in (top, heading, section, mods) if part)
    if not text:
        raise PackError(f'nothing to tell players: add "## [{plain}]" to {pack.name}/CHANGELOG.md')
    return text + '\n'


def publish(pack, version, archive, changelog, api=CURSEFORGE, pause=10):
    """Uploads the zip. Returns CurseForge's id for the new file."""
    token = os.environ.get('CURSEFORGE_TOKEN')
    if not token:
        raise PackError('CURSEFORGE_TOKEN is not set')
    lock = pack.lock()

    def call(path, data=None, kind=None):
        headers = {'X-Api-Token': token, 'User-Agent': 'modpack-tools'} | ({'Content-Type': kind} if kind else {})
        with urllib.request.urlopen(urllib.request.Request(api + path, data, headers), timeout=120) as response:
            return json.load(response)

    known = {}
    for v in call('/game/versions'):
        known.setdefault(v['name'], v['id'])
    wanted = [lock['minecraft'], 'NeoForge']
    if missing := [v for v in wanted if v not in known]:
        raise PackError(f'CurseForge does not know the game version {", ".join(missing)}')
    metadata = {'changelog': changelog, 'changelogType': 'html', 'displayName': full_name(pack, lock, version),
                'gameVersions': [known[v] for v in wanted], 'releaseType': release_type(version)}
    mark = uuid.uuid4().hex
    body = (f'--{mark}\r\nContent-Disposition: form-data; name="metadata"\r\n\r\n{json.dumps(metadata)}\r\n'
            f'--{mark}\r\nContent-Disposition: form-data; name="file"; filename="{archive.name}"\r\n'
            f'Content-Type: application/zip\r\n\r\n').encode('utf-8') + archive.read_bytes() + f'\r\n--{mark}--\r\n'.encode()
    for attempt in range(1, 4):
        try:
            return call(f'/projects/{pack.settings["curseforgeProject"]}/upload-file', body,
                        f'multipart/form-data; boundary={mark}')['id']
        except urllib.error.HTTPError as e:
            with e:
                reason = f'HTTP {e.code}: {e.read().decode("utf-8", "replace")[:500]}'
            if e.code < 500:
                raise PackError(f'CurseForge refused the upload. {reason}') from None
        except urllib.error.URLError as e:
            reason = str(e.reason)
        print(f'attempt {attempt} of 3 failed: {reason}')
        if attempt < 3:
            time.sleep(pause)
    raise PackError('the upload failed 3 times; look on CurseForge whether the file arrived before you try again')


# ---------- command line ----------
def find_pack(name):
    """The pack with this folder name, or with this in its name when that fits one pack only."""
    packs = sorted(p.parent.name for p in ROOT.glob('*/pack.json'))
    fits = [p for p in packs if p == name] or [p for p in packs if (name or '').lower() in p.lower()]
    if len(fits) != 1:
        raise PackError((f'"{name}" fits {len(fits)} packs' if name else 'say which pack') + f'; use --pack with one of: {", ".join(packs)}')
    return Pack(fits[0])


def target(tag):
    """(packs, version) for the workflow: the one pack that a tag releases, or every pack for a trial build."""
    prefixes = {p.parent.name: json.loads(p.read_text('utf-8'))['tagPrefix'] for p in sorted(ROOT.glob('*/pack.json'))}
    if not tag:
        return list(prefixes), '0.0.0'
    found = [(name, tag[len(prefix):]) for name, prefix in prefixes.items() if tag.startswith(prefix)]
    if len(found) != 1:
        raise PackError(f'the tag "{tag}" fits {len(found)} packs; the prefixes are {", ".join(prefixes.values())}')
    release_type(found[0][1])
    return [found[0][0]], found[0][1]


def show_updates(packs, issue=False):
    names = [p.settings['name'] for p in packs]
    try:
        rows, unknown = updates.look([(name, p.settings, p.lock()) for name, p in zip(names, packs)])
        if issue:
            print(updates.tell(rows, unknown, names, os.environ.get('GITHUB_REPOSITORY_OWNER')))
    except updates.LookupFailed as e:
        raise PackError(str(e)) from None
    except subprocess.CalledProcessError as e:
        raise PackError(f'GitHub refused: {e.stderr.strip()}') from None
    print(updates.report(rows, unknown, names))


def report(pack):
    errors, warnings = check(pack)
    print()
    for w in warnings:
        print(f'note: {w}')
    for e in errors:
        print(f'PROBLEM: {e}')
        if os.environ.get('GITHUB_ACTIONS'):
            print(f'::error title={pack.name}::{e}')
    print(f'{pack.name}: {len(errors)} problems' if errors else f'{pack.name} is ready to release')
    return 1 if errors else 0


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('command', choices=['sync', 'apply', 'quests', 'check', 'build', 'notes', 'publish', 'target', 'updates'])
    parser.add_argument('--pack', help='the pack\'s folder, or a part of its name such as vanilla')
    parser.add_argument('--profile', help='the CurseForge profile folder; remembered on this PC')
    parser.add_argument('--prefer', choices=['repo', 'profile'], help='sync: which side wins when both changed a file')
    parser.add_argument('--version', help='build, notes, publish: the pack version, such as 0.231.0 or 0.231.0-beta.1')
    parser.add_argument('--tag', default='', help='target: the tag that was pushed')
    parser.add_argument('--issue', action='store_true', help='updates: put the result in the GitHub issue (for GitHub)')
    parser.add_argument('--out', type=Path, default=ROOT / 'build/modpack', help='build: where to put the zip')
    parser.add_argument('--zip', type=Path, help='publish: the zip to upload')
    parser.add_argument('--changelog', type=Path, help='publish: the changelog as HTML')
    args = parser.parse_args(argv)
    try:
        if args.command == 'target':
            packs, version = target(args.tag)
            print(f'packs={" ".join(packs)}\nversion={version}')
            return 0
        if args.command == 'updates':
            packs = [find_pack(args.pack)] if args.pack else [Pack(name) for name in target('')[0]]
            show_updates([p for p in packs if p.lock()], args.issue)
            return 0
        pack = find_pack(args.pack)
        if args.command in ('build', 'notes', 'publish') and not args.version:
            raise PackError(f'{args.command} needs --version')
        if args.command in ('sync', 'apply', 'quests'):
            profile = Profile.find(pack, args.profile)
            if args.command == 'apply':
                apply(pack, profile)
                return 0
            sync(pack, profile, args.prefer) if args.command == 'sync' else check_quests(pack, profile)
            return report(pack)
        if args.command == 'check':
            return report(pack)
        if args.command == 'build':
            print(build(pack, args.version, args.out))
        elif args.command == 'notes':
            print(notes(pack, args.version), end='')
        else:
            if not args.zip or not args.changelog:
                raise PackError('publish needs --zip and --changelog')
            print('uploaded, CurseForge file', publish(pack, args.version, args.zip, args.changelog.read_text('utf-8')))
        return 0
    except PackError as e:
        print(f'STOPPED: {e}', file=sys.stderr)
        return 1


if __name__ == '__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    sys.stderr.reconfigure(encoding='utf-8')
    sys.exit(main())
