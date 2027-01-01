"""Tests for the pack tools, with a made-up pack, profile and CurseForge server: python -m unittest discover -s modpack-tools"""
import copy
import io
import json
import os
import re
import shutil
import subprocess
import tempfile
import threading
import unittest
import zipfile
from contextlib import redirect_stderr, redirect_stdout
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from unittest import mock

import jars
import pack
import snbt
import updates

QUESTS = 'config/ftbquests/quests/'


def jar(mod, version='1.0', deps='', files=(), nested=()):
    out = io.BytesIO()
    with zipfile.ZipFile(out, 'w') as z:
        if mod:
            z.writestr('META-INF/neoforge.mods.toml', f'[[mods]]\nmodId="{mod}"\nversion="{version}"\n{deps}')
        for name, value in dict(files).items():
            z.writestr(name, json.dumps(value))
        for i, inner in enumerate(nested):
            z.writestr(f'META-INF/jarjar/{i}.jar', inner)
    return out.getvalue()


def dep(owner, mod, kind='required', wanted=''):
    return f'[[dependencies.{owner}]]\nmodId="{mod}"\ntype="{kind}"\nversionRange="{wanted}"\n'


class VersionTest(unittest.TestCase):
    def test_ranges(self):
        for version, wanted, fits in [
                ('1.21.1', '[1.21.1]', True), ('1.21.1', '[1.21,1.21.1)', False), ('21.1.269', '[21.1.268,)', True),
                ('21.1.234', '[21.1.268,)', False), ('13.2.5', '[13.2.1]', False), ('1.0', '(1.0,)', False),
                ('0.231.0-beta.1', '[0.231.0,)', False), ('1.0.15+mc1.21.1', '[1.0.9,)', True), ('3', '(,1],[2,)', True),
                ('1.5', '(,1],[2,)', False), ('9', '*', True), ('9', '', True), ('1.0', '2.0', True)]:
            with self.subTest(version=version, wanted=wanted):
                self.assertEqual(jars.in_range(version, wanted), fits)


class RepoTest(unittest.TestCase):
    def test_every_pack_has_a_safe_tag_that_starts_the_workflow(self):
        repo = Path(__file__).resolve().parent.parent
        workflow = (repo / '.github/workflows/modpack.yml').read_text('utf-8')
        prefixes = {p.parent.name: json.loads(p.read_text('utf-8'))['tagPrefix'] for p in repo.glob('*/pack.json')}
        for name, prefix in prefixes.items():
            with self.subTest(pack=name):
                self.assertFalse(prefix.startswith('v'), 'a tag that starts with v releases the mod (build.yml)')
                self.assertIn(f"'{prefix}*'", workflow)
                self.assertIn(f"'{name}/**'", workflow)
                self.assertFalse([p for p in prefixes.values() if p != prefix and p.startswith(prefix)])


    def test_the_build_uses_the_patchouli_and_jei_of_the_pack(self):
        # Every other mod in the build's tests comes straight from this list (build.gradle). These two can't: the mod compiles with them.
        repo = Path(__file__).resolve().parent.parent
        lock = json.loads((repo / 'Modpack-growyourownworld/pack.lock.json').read_text('utf-8'))
        for mod in ('patchouli', 'jei'):
            with self.subTest(mod):
                ours = next(f['mods'][mod] for f in lock['files'] if mod in f.get('mods', {}))
                self.assertIn(f'{mod}_1.21.1={ours}\n', (repo / 'gradle.properties').read_text('utf-8'),
                              f'the pack has another {mod} than the build: change {mod}_1.21.1 in gradle.properties')

    def test_our_jei_tabs_come_right_after_crafting(self):
        # JEI puts a new mod's tabs last: on page 3 of 3 in this pack, where nobody looks. It adds what the list doesn't name itself.
        repo = Path(__file__).resolve().parent.parent
        order = 'config/jei/client/recipe-category-sort-order.ini'
        tabs = [re.search(r'RecipeType\.create\(Skyseed\.MODID, "(\w+)"', path.read_text('utf-8'))[1] for path in
                sorted((repo / 'src/main/java/dev/gemberkoekje/skyseed/jei').glob('*Category.java'))]
        self.assertEqual((repo / 'Modpack-growyourownworld/overrides' / order).read_text('utf-8').splitlines(),
                         ['[visible]', '\\=minecraft:crafting', *(f'\\=skyseed:{tab}' for tab in tabs), '[hidden]'])
        self.assertIn(order, pack.tracked(pack.Pack(repo / 'Modpack-growyourownworld')), 'ignored by git, so not in the zip')

    def test_the_pack_has_every_mod_the_build_tests_with(self):
        repo = Path(__file__).resolve().parent.parent
        lock = json.loads((repo / 'Modpack-growyourownworld/pack.lock.json').read_text('utf-8'))
        ours = {mod for f in lock['files'] for mod in f.get('mods', {})}
        flags = dict(re.findall(r"(with\w+): '(\w+)'", (repo / 'build.gradle').read_text('utf-8')))
        self.assertGreaterEqual(len(flags), 8)
        self.assertEqual(set(flags.values()) - ours, set())


class UpdatesTest(unittest.TestCase):
    """With a made-up lookup site and a made-up `gh`."""

    def setUp(self):
        self.site, self.calls, self.issues = {}, [], []
        case = self

        class Server(BaseHTTPRequestHandler):
            def do_GET(self):
                body = case.site.get(self.path.strip('/'))
                self.send_response(200 if body is not None else 404)
                self.end_headers()
                self.wfile.write((body if isinstance(body, str) else json.dumps(body)).encode('utf-8') if body is not None else b'')

            def log_message(self, *args):
                pass

        server = HTTPServer(('127.0.0.1', 0), Server)
        threading.Thread(target=server.serve_forever, daemon=True).start()
        self.addCleanup(server.server_close)
        self.addCleanup(server.shutdown)
        self.url = f'http://127.0.0.1:{server.server_port}/'
        self.site['neoforge'] = '<version>21.1.9</version><version>21.1.269</version><version>21.8.3</version>'
        self.settings, self.lock = {}, {'minecraft': '1.21.1', 'loader': 'neoforge-21.1.269', 'files': []}
        for project in range(1, 13):    # enough mods that one without an answer doesn't stop the report
            self.mod(project, [self.file(100)])

    @staticmethod
    def file(number, kind='release', versions=('NeoForge', '1.21.1'), name=None):
        return {'id': number, 'name': name or f'{number}.jar', 'type': kind, 'versions': list(versions), 'uploaded_at': '2026-12-28T10:00:00Z'}

    def mod(self, project, files, has=100):
        self.lock['files'] = [f for f in self.lock['files'] if f['project'] != project] + [{
            'project': project, 'id': has, 'kind': 'mods', 'name': f'Mod {project}', 'file': f'{has}.jar', 'url': f'https://example.invalid/{project}'}]
        self.site[str(project)] = {'files': files}

    def look(self):
        return updates.look([('Pack', self.settings, self.lock)], self.url, self.url + 'neoforge', pause=0)

    def found(self):
        return [(r['kind'], r['name'], r['new']) for r in self.look()[0]]

    def gh(self, *args, body=None):
        self.calls.append((args[:2], body))
        if args[:2] == ('issue', 'list'):
            return json.dumps(self.issues)
        if args[:2] == ('issue', 'create'):
            self.issues = [{'number': 5, 'state': 'OPEN', 'body': body}]
        elif args[:2] == ('issue', 'edit'):
            self.issues[0]['body'] = body
        elif args[:2] in (('issue', 'close'), ('issue', 'reopen')):
            self.issues[0]['state'] = 'CLOSED' if args[1] == 'close' else 'OPEN'
        return ''

    def monday(self):
        self.calls = []
        updates.tell(*self.look(), ['Pack'], 'someone', self.gh)
        return [args[1] for args, _ in self.calls if args[1] != 'list']

    def test_only_files_for_our_version_and_loader(self):
        self.mod(1, [self.file(105, versions=('NeoForge', '26.1.2')), self.file(104, versions=('Fabric', '1.21.1')),
                     self.file(103), self.file(102), self.file(100), self.file(99)])
        self.assertEqual(self.found(), [('release', 'Mod 1', '103.jar')])

    def test_a_beta_is_apart_unless_we_already_use_one(self):
        self.mod(1, [self.file(102, 'beta'), self.file(101), self.file(100)])
        self.mod(2, [self.file(102, 'beta'), self.file(100, 'beta')])
        self.assertEqual(self.found(), [('release', 'Mod 1', '101.jar'), ('beta', 'Mod 1', '102.jar'), ('release', 'Mod 2', '102.jar')])

    def test_a_skipped_version_stays_quiet_until_the_next(self):
        self.settings['skipUpdates'] = [{'project': 1, 'file': '101.jar', 'why': 'breaks our recipes'}]
        self.mod(1, [self.file(101), self.file(100)])
        self.assertEqual(self.found(), [])
        self.mod(1, [self.file(102), self.file(101), self.file(100)])
        self.assertEqual(self.found(), [('release', 'Mod 1', '102.jar')])

    def test_our_own_mod_and_a_newer_neoforge(self):
        self.settings['flagship'] = {'project': 1}
        self.mod(1, [self.file(101), self.file(100)])
        self.site['neoforge'] += '<version>21.1.270</version>'
        self.assertEqual(self.found(), [('release', 'NeoForge', '21.1.270')])

    def test_no_answer_and_an_old_answer_are_shown(self):
        del self.site['1'], self.site['neoforge']
        self.mod(2, [self.file(90)])
        self.assertEqual(self.look(), ([], [('Mod 1', ['Pack']), ('Mod 2', ['Pack']), ('NeoForge', ['Pack'])]))

    def test_stops_when_the_site_is_gone(self):
        self.site.clear()
        with self.assertRaisesRegex(updates.LookupFailed, 'no answer for 12 of 12'):
            self.look()

    def test_a_message_only_for_something_new(self):
        self.assertEqual(self.monday(), [])
        self.mod(1, [self.file(101), self.file(100)])
        self.assertEqual(self.monday(), ['create', 'create'])       # the label and the issue
        self.assertEqual(self.monday(), ['edit'])                   # an edit sends no message
        self.mod(2, [self.file(101), self.file(100)])
        self.mod(3, [self.file(107, 'beta'), self.file(100)])
        self.site['2']['files'][0]['id'] = 106
        self.assertEqual(self.monday(), ['edit', 'comment'])
        self.assertIn('Mod 2', self.calls[-1][1])
        self.assertNotIn('Mod 1', self.calls[-1][1])
        self.assertNotIn('Mod 3', self.calls[-1][1])

    def test_a_week_without_an_answer_is_not_news_afterwards(self):
        self.mod(1, [self.file(101), self.file(100)])
        self.monday()
        answer = self.site.pop('1')
        self.assertEqual(self.monday(), ['edit'])                   # and it stays open
        self.site['1'] = answer
        self.assertEqual(self.monday(), ['edit'])

    def test_closes_when_done_and_opens_again(self):
        self.mod(1, [self.file(101), self.file(100)])
        self.monday()
        self.mod(1, [self.file(101), self.file(100)], has=101)
        self.assertEqual(self.monday(), ['edit', 'close'])
        self.mod(1, [self.file(102), self.file(101)], has=101)
        self.assertEqual(self.monday(), ['edit', 'reopen', 'comment'])

    def test_names_of_others_cannot_do_anything(self):
        self.mod(1, [self.file(101, name='@someone [x](https://example.invalid) | <img>'), self.file(100)])
        text = updates.report(*self.look(), ['Pack'])
        self.assertIn(r'@&#x200b;someone \[x\](https://example.invalid) \| \<img\>', text)


class SnbtTest(unittest.TestCase):
    def test_reads(self):
        self.assertEqual(snbt.loads('{\n a: 1b\n "b c": ["x", "\\"y"]\n d: [I; 1, 2]\n}\n'),
                         {'a': '1b', 'b c': ['x', '"y'], 'd': ['1', '2']})

    def test_rejects(self):
        for broken in ('{a: 1', '{a 1}', '{a: 1, a: 2}', '{a: "x}', '{} {}', '', '[1, 2'):
            with self.subTest(broken=broken), self.assertRaises(ValueError):
                snbt.loads(broken)


class PackTest(unittest.TestCase):
    """Every test starts from a pack that was just synced and is ready to release."""
    ready = None    # the first test makes that pack, the others start from a copy

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve() / 'repo'
        for change in (mock.patch.object(pack, 'ROOT', self.root),
                       mock.patch.object(pack.Profile, 'running', lambda _: False)):
            change.start()
            self.addCleanup(change.stop)
        self.folder, self.profile = self.root / 'Pack', self.root / 'CurseForge/Instances/Test'
        if PackTest.ready:
            shutil.copytree(PackTest.ready[0], self.root)
            self.addons = copy.deepcopy(PackTest.ready[1])
            self.git('config', 'modpack.pack.profile', str(self.profile))
            return
        self.make_pack()
        ready = tempfile.TemporaryDirectory()
        self.addClassCleanup(ready.cleanup)
        shutil.copytree(self.root, Path(ready.name) / 'repo')
        PackTest.ready = Path(ready.name) / 'repo', copy.deepcopy(self.addons)

    def make_pack(self):
        self.root.mkdir()
        subprocess.run(['git', 'init', '-q', '-b', 'main', str(self.root)], check=True)
        with open(self.root / '.git/config', 'a') as config:
            config.write('[user]\n\tname = test\n\temail = test@example.invalid\n[core]\n\tautocrlf = false\n')
        (self.root / '.gitignore').write_bytes((Path(__file__).resolve().parent.parent / '.gitignore').read_bytes())
        self.write(self.folder / 'pack.json', json.dumps({
            'name': 'Test pack', 'author': '', 'curseforgeProject': 7, 'tagPrefix': 'test-v', 'recommendedRam': 4096,
            'madeCompatible': [{'mod': 'iris', 'with': 'embeddium', 'by': 'monocle'}]}))
        self.write(self.folder / 'CHANGELOG.md', '# Changes\n\n## [1.0.0] - today\n\nFirst **one**.\n\n## [0.9.0]\n\nOld.\n')

        install, self.addons = self.root / 'CurseForge/Install', []
        self.write(install / 'versions/1.21.1/1.21.1.jar', jar('', files={
            'data/minecraft/advancement/story/root.json': {'criteria': {}}}))
        self.write(install / 'libraries/net/neoforged/neoforge/21.1.269/neoforge-21.1.269-universal.jar', jar('neoforge'))
        self.install('gears', jar('gears', files={'data/gears/recipe/gear.json': {
            'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:stone'}],
            'result': {'id': 'gears:gear', 'count': 1}}}))
        self.install('Look', b'zip', 12, 'Look.zip')
        self.settings = {
            'options.txt': 'fov:0.5\nresourcePacks:["vanilla","file/Look.zip"]\n', 'config/gears.toml': 'speed = 1\n',
            'kubejs/config/web_server.json': '{"auth": "abcdefghijklmnopqrstuvwxyz123456"}',
            'kubejs/startup_scripts/main.js': "console.info('Hello, World! (Loaded startup example script)')\n",
            QUESTS + 'lang/en_us.snbt': self.texts('Make a Gear', 'Of stone.'),
            QUESTS + 'chapters/start.snbt': self.chapter('gears:gear')}
        for path, text in self.settings.items():
            self.write(self.profile / path, text)
        self.assertEqual(self.run_pack('sync', '--profile', str(self.profile)), 0, self.output)
        self.commit()

    # ---------- helpers ----------
    @staticmethod
    def write(path, value):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(value if isinstance(value, bytes) else value.encode('utf-8'))

    @staticmethod
    def chapter(item):
        return ('{\n\tid: "00000000000000A1"\n\tquests: [\n'
                '\t\t{ id: "00000000000000B1", tasks: [{ id: "00000000000000C1", type: "item", item: { id: "%s" } }] }\n'
                '\t\t{ id: "00000000000000B2", dependencies: ["00000000000000B1"]\n'
                '\t\t\ttasks: [{ id: "00000000000000C2", type: "advancement", advancement: "minecraft:story/root" }] }\n'
                '\t]\n}\n') % item

    @staticmethod
    def texts(title, text):
        return ('{ quest.00000000000000B1.title: "%s"\n quest.00000000000000B1.quest_desc: ["%s"]\n'
                ' quest.00000000000000B2.quest_desc: ["Go."] }') % (title, text)

    def git(self, *args):
        subprocess.run(['git', '-C', str(self.root), *args], check=True, capture_output=True)

    def commit(self, tag=None):
        self.git('add', 'Pack', '.gitignore')
        self.git('commit', '-q', '--allow-empty', '-m', 'x')
        if tag:
            self.git('tag', tag)

    def install(self, name, raw, kind=6, file=None):
        """Installs or updates a mod, like the CurseForge app does."""
        old = next((a for a in self.addons if a['name'] == name), None)
        if old:
            (self.profile / pack.FOLDERS[old['categoryClassID']] / old['installedFile']['fileName']).unlink()
            self.addons.remove(old)
        file = file or f'{name}-{len(raw)}.jar'
        self.write(self.profile / pack.FOLDERS[kind] / file, raw)
        self.addons.append({'addonID': old['addonID'] if old else 100 + len(self.addons), 'name': name,
                            'primaryAuthor': 'A & B', 'webSiteURL': 'https://example.invalid/' + name,
                            'categoryClassID': kind, 'isEnabled': True,
                            'installedFile': {'id': 5000 + len(raw), 'fileName': file}})
        self.write(self.profile / 'minecraftinstance.json', json.dumps({
            'gameVersion': '1.21.1', 'baseModLoader': {'name': 'neoforge-21.1.269'}, 'installedAddons': self.addons}))

    def run_pack(self, *args):
        out = io.StringIO()
        with redirect_stdout(out), redirect_stderr(out), mock.patch.dict(os.environ, {'GITHUB_ACTIONS': ''}):
            code = pack.main(list(args))
        self.output = out.getvalue()
        return code

    def fails(self, message, *args):
        self.assertEqual(self.run_pack(*args), 1, self.output)
        self.assertIn(message, self.output)

    def repo(self, path):
        return self.folder / 'overrides' / path

    # ---------- sync ----------
    def test_sync_copies_the_pack_but_not_private_or_generated_files(self):
        self.assertEqual(self.repo('config/gears.toml').read_text(), 'speed = 1\n')
        self.assertFalse(self.repo('kubejs/config/web_server.json').exists())
        self.assertFalse(self.repo('kubejs/startup_scripts/main.js').exists())
        self.assertFalse(self.repo('mods').exists())
        self.assertIn('# mods (1)\ngears-', (self.folder / 'mods.txt').read_text())

    def test_sync_twice_changes_nothing(self):
        before = (self.folder / 'pack.lock.json').read_bytes()
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertEqual((self.folder / 'pack.lock.json').read_bytes(), before)

    def test_sync_ignores_the_date_of_the_last_start(self):
        file = self.profile / 'config/gui.properties'
        self.write(file, '#Shader settings\n#Mon Dec 28 14:51:04 CET 2026\r\nshaders=true\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertEqual(self.repo('config/gui.properties').read_bytes(), b'#Shader settings\nshaders=true\n')
        self.write(file, '#Shader settings\n#Tue Dec 29 09:00:00 CET 2026\r\nshaders=true\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertNotIn('gui.properties', self.output)

    def test_sync_leaves_your_volume_out(self):
        file = self.profile / 'options.txt'
        packs = 'resourcePacks:["file/Look.zip"]\n'
        self.write(file, packs + 'soundCategory_master:0.25\nsoundCategory_music:0.5\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertEqual(self.repo('options.txt').read_text('utf-8'), packs + 'soundCategory_master:1.0\nsoundCategory_music:0.5\n')
        self.write(file, packs + 'soundCategory_master:0.8\nsoundCategory_music:0.5\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertNotIn('options.txt', self.output)

    def test_sync_takes_changes_from_the_profile(self):
        self.write(self.profile / 'config/gears.toml', 'speed = 2\r\n')
        self.write(self.profile / 'config/new.toml', 'a = 1\n')
        (self.profile / 'options.txt').write_text('resourcePacks:["file/Look.zip"]\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertEqual(self.repo('config/gears.toml').read_bytes(), b'speed = 2\n')
        self.assertTrue(self.repo('config/new.toml').exists())
        (self.profile / 'config/new.toml').unlink()
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertFalse(self.repo('config/new.toml').exists())

    def test_sync_keeps_a_fix_that_the_profile_does_not_have(self):
        self.write(self.repo('config/gears.toml'), 'speed = 3\n')
        self.write(self.repo('config/extra.toml'), 'b = 1\n')
        for _ in range(2):
            self.assertEqual(self.run_pack('sync'), 0, self.output)
            self.assertIn('2 fixes in the repo are not in your profile yet', self.output)
            self.assertEqual(self.repo('config/gears.toml').read_text(), 'speed = 3\n')
        self.assertEqual(self.run_pack('apply'), 0, self.output)
        self.assertEqual((self.profile / 'config/gears.toml').read_text(), 'speed = 3\n')
        self.assertEqual((self.profile / 'config/extra.toml').read_text(), 'b = 1\n')
        saved = list((self.profile / 'pack-backups').rglob('gears.toml'))
        self.assertEqual([p.read_text() for p in saved], ['speed = 1\n'])
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertNotIn('not in your profile', self.output)

    def test_sync_stops_when_both_sides_changed_a_file(self):
        self.write(self.repo('config/gears.toml'), 'speed = 3\n')
        self.write(self.profile / 'config/gears.toml', 'speed = 4\n')
        self.write(self.profile / 'config/new.toml', 'a = 1\n')
        self.fails('config/gears.toml', 'sync')
        self.assertFalse(self.repo('config/new.toml').exists())
        self.assertEqual(self.run_pack('sync', '--prefer', 'repo'), 0, self.output)
        self.assertEqual(self.repo('config/gears.toml').read_text(), 'speed = 3\n')
        self.assertIn('not in your profile yet', self.output)
        self.write(self.profile / 'config/gears.toml', 'speed = 5\n')
        self.assertEqual(self.run_pack('sync', '--prefer', 'profile'), 0, self.output)
        self.assertEqual(self.repo('config/gears.toml').read_text(), 'speed = 5\n')

    def test_sync_refuses_a_mod_that_players_would_not_get(self):
        self.write(self.profile / 'mods/handmade.jar', jar('handmade'))
        self.fails('mods/handmade.jar was not installed through CurseForge', 'sync')

    def test_apply_waits_until_the_game_is_closed(self):
        self.write(self.repo('config/gears.toml'), 'speed = 3\n')
        with mock.patch.object(pack.Profile, 'running', lambda _: True):
            self.fails('close the game first', 'apply')
        self.assertEqual((self.profile / 'config/gears.toml').read_text(), 'speed = 1\n')

    # ---------- check ----------
    def test_check_finds_mods_that_do_not_go_together(self):
        self.install('embeddium', jar('embeddium', '1.0.15', dep('embeddium', 'sodium', 'incompatible')))
        self.install('sodium', jar('sodium'))
        self.fails('embeddium does not work together with sodium 1.0', 'sync')
        self.fails('embeddium does not work together with sodium 1.0', 'check')

    def test_check_finds_a_wrong_version_and_a_missing_mod(self):
        self.install('artifacts', jar('artifacts', '13.2.1'))
        self.install('reliquified', jar('reliquified', deps=dep('reliquified', 'artifacts', wanted='[13.2.5]')
                                        + dep('reliquified', 'relics') + dep('reliquified', 'neoforge', wanted='[21.1.270,)')))
        self.fails('needs artifacts [13.2.5], but the pack has artifacts 13.2.1', 'sync')
        self.assertIn('needs relics , which is not in the pack', self.output)
        self.assertIn('needs neoforge [21.1.270,), but the pack has neoforge 21.1.269', self.output)

    def test_a_solved_conflict_needs_the_mod_that_solves_it(self):
        self.install('embeddium', jar('embeddium'))
        self.install('iris', jar('iris', deps=dep('iris', 'embeddium', 'incompatible')))
        self.fails('iris does not work together with embeddium', 'sync')
        self.install('monocle', jar('monocle'))
        self.assertEqual(self.run_pack('sync'), 0, self.output)

    def test_a_universal_jar_counts_for_this_minecraft_version_only(self):
        self.install('zoom', jar('', nested=[
            jar('zoom', '1', dep('zoom', 'minecraft', wanted='[1.21,1.21.1)')),
            jar('zoom', '2', dep('zoom', 'minecraft', wanted='[26.1]') + dep('zoom', 'neoforge', wanted='[26.1.2,)'))]))
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertIn('"mods": {"zoom": "1"}', (self.folder / 'pack.lock.json').read_text())

    def test_check_finds_a_quest_that_can_not_be_finished(self):
        self.write(self.profile / QUESTS / 'chapters/start.snbt', self.chapter('gears:cog'))
        self.fails('quest "Make a Gear" can\'t be finished: gears:cog can\'t be obtained', 'sync')
        self.assertIn('comes after quest "Make a Gear"', self.output)
        self.fails('gears:cog can\'t be obtained', 'check')

    def test_check_wants_a_new_quest_check_after_an_edit(self):
        self.write(self.repo(QUESTS + 'lang/en_us.snbt'), self.texts('Gear!', 'A stone.'))
        self.fails('changed after the last quest check', 'check')
        self.assertEqual(self.run_pack('quests'), 0, self.output)
        self.assertEqual(self.run_pack('check'), 0, self.output)

    def test_a_mod_that_changes_a_recipe_makes_a_quest_wrong(self):
        self.assertIn('Make a Gear (start)\n  find:     stone\n', (self.folder / 'quest-needs.txt').read_text())
        self.install('gears', jar('gears', '2.0', files={'data/gears/recipe/gear.json': {
            'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:blaze_rod'}],
            'result': {'id': 'gears:gear', 'count': 1}}}))
        self.fails('quest "Make a Gear" needs blaze rod, the Nether, but neither it nor a quest before it says so', 'sync')
        self.assertIn('Make a Gear (start): now needs blaze_rod, the Nether; no longer needs stone', self.output)
        self.fails('needs blaze rod', 'check')
        self.write(self.profile / QUESTS / 'lang/en_us.snbt', self.texts('Make a Gear', 'Of a blaze rod, from the Nether.'))
        self.assertEqual(self.run_pack('sync'), 0, self.output)

    def test_check_finds_a_look_that_would_be_dropped(self):
        self.install('Look', b'zip2', 12, 'Look2.zip')
        self.fails('turns on the resource pack "Look.zip", which is not in the pack', 'sync')
        self.assertIn('"Look2.zip" is in the pack, but options.txt does not turn it on', self.output)
        self.write(self.repo('config/iris.properties'), 'shaderPack=Shine_r1 + EuphoriaPatches_1.2\n')
        self.fails('selects the shader "Shine_r1"', 'check')

    def test_check_finds_a_setting_that_must_stay(self):
        settings = json.loads((self.folder / 'pack.json').read_bytes())
        settings['mustStay'] = {'config/throw.toml': 'precise = true'}
        self.write(self.folder / 'pack.json', json.dumps(settings))
        self.fails('config/throw.toml must say "precise = true"', 'check')      # no file at all
        self.write(self.profile / 'config/throw.toml', '# mode\nprecise = true\n')
        self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.write(self.profile / 'config/throw.toml', '# mode\nprecise = false\n')     # the player pressed a key
        self.fails('config/throw.toml must say "precise = true"', 'sync')
        self.write(self.profile / 'config/throw.toml', '[general]\n\tprecise = true\n')     # under a heading, so indented
        self.assertEqual(self.run_pack('sync'), 0, self.output)

    def test_check_finds_files_that_must_not_be_public(self):
        self.write(self.repo('config/web.json'), '{"auth": "abcdefghijklmnopqrstuvwxyz123456"}')
        self.write(self.repo('config/path.toml'), 'log = "C:\\\\Users\\\\someone\\\\x"\n')
        self.write(self.repo('config/broken.toml'), 'a = \n')
        self.write(self.repo('config/lib.jar'), jar('x'))
        self.fails('config/web.json seems to contain a password or token', 'check')
        self.assertIn('config/path.toml contains a path', self.output)
        self.assertIn('config/broken.toml can\'t be read', self.output)
        self.assertIn('config/lib.jar: other people', self.output)

    # ---------- build, notes and publish ----------
    def test_build_makes_a_curseforge_zip_without_mods(self):
        for out in ('one', 'two'):
            self.assertEqual(self.run_pack('build', '--version', '1.0.0', '--out', str(self.root / out)), 0, self.output)
        file = self.root / 'one/Test pack-1.21.1_1.0.0.zip'
        self.assertEqual(file.read_bytes(), (self.root / 'two' / file.name).read_bytes())
        with zipfile.ZipFile(file) as z:
            manifest = json.loads(z.read('manifest.json'))
            self.assertEqual(sorted(z.namelist()), sorted(['manifest.json', 'modlist.html', 'overrides/options.txt',
                             'overrides/config/gears.toml', f'overrides/{QUESTS}chapters/start.snbt',
                             f'overrides/{QUESTS}lang/en_us.snbt']))
            self.assertIn('gears (by A &amp; B)', z.read('modlist.html').decode())
        self.assertEqual(manifest['minecraft'], {'version': '1.21.1', 'recommendedRam': 4096,
                                                 'modLoaders': [{'id': 'neoforge-21.1.269', 'primary': True}]})
        self.assertEqual([f['projectID'] for f in manifest['files']], [100, 101])

    def test_build_refuses_a_strange_version(self):
        for version in ('1', 'v1.0.0', '1.0.0-rc1', '1.0.0;x'):
            self.fails('is not a version', 'build', '--version', version)

    def test_a_pack_without_quests_needs_no_quest_check(self):
        shutil.rmtree(self.folder / 'overrides/config/ftbquests')
        shutil.rmtree(self.profile / 'config/ftbquests')
        settings = json.loads((self.folder / 'pack.json').read_bytes())
        del settings['recommendedRam']
        self.write(self.folder / 'pack.json', json.dumps(settings))
        with mock.patch.object(pack.Profile, 'game_jars', side_effect=AssertionError('not needed')):
            self.assertEqual(self.run_pack('sync'), 0, self.output)
        self.assertIn('no quests to check', self.output)
        self.install('gears', jar('gears', '2.0', dep('gears', 'cogs')))
        self.assertEqual(self.run_pack('sync'), 1, self.output)     # the other checks still count
        self.assertIn('needs cogs', self.output)
        self.run_pack('build', '--version', '1.0.0', '--out', str(self.root / 'out'))
        with zipfile.ZipFile(next((self.root / 'out').glob('*.zip'))) as z:
            self.assertNotIn('recommendedRam', json.loads(z.read('manifest.json'))['minecraft'])

    def test_two_packs(self):
        other = json.loads((self.folder / 'pack.json').read_bytes()) | {'tagPrefix': 'other-v'}
        self.write(self.root / 'Other-one/pack.json', json.dumps(other))
        self.fails('say which pack; use --pack with one of: Other-one, Pack', 'check')
        self.fails('"nope" fits 0 packs', 'check', '--pack', 'nope')
        self.assertEqual(self.run_pack('check', '--pack', 'pac'), 0, self.output)
        self.fails('Other-one: 1 problems', 'check', '--pack', 'other')
        for tag, says in [('', 'packs=Other-one Pack\nversion=0.0.0\n'), ('test-v1.0.0-beta.2', 'packs=Pack\nversion=1.0.0-beta.2\n'),
                          ('other-v1.0.0', 'packs=Other-one\nversion=1.0.0\n')]:
            self.assertEqual(self.run_pack('target', '--tag', tag), 0, self.output)
            self.assertEqual(self.output, says)
        self.fails('fits 0 packs', 'target', '--tag', 'v1.0.0')
        self.fails('is not a version', 'target', '--tag', 'test-vx')

    def test_notes(self):
        self.assertEqual(self.run_pack('notes', '--version', '1.0.0-beta.1'), 0, self.output)
        self.assertEqual(self.output, 'First **one**.\n')
        self.fails('add "## [1.1.0]"', 'notes', '--version', '1.1.0')
        self.commit('test-v1.0.0')
        self.install('cogs', jar('cogs'))
        self.run_pack('sync')
        self.commit('test-v1.1.0-beta.1')
        self.install('cogs', jar('cogs', '1.0.1'))
        self.run_pack('sync')
        self.run_pack('notes', '--version', '1.1.0-beta.2')
        self.assertIn('- Updated cogs: cogs-', self.output)
        self.run_pack('notes', '--version', '1.1.0')
        self.assertEqual(self.output, '### Mods\n\n- Added cogs\n')

    def test_notes_start_with_the_flagship_mod(self):
        settings = json.loads((self.folder / 'pack.json').read_bytes())
        settings['flagship'] = {'name': 'Cogs', 'project': 102, 'mod': 'cogs', 'changelog': 'COGS.md', 'link': 'https://example.invalid/v{version}'}
        self.write(self.folder / 'pack.json', json.dumps(settings))
        self.write(self.root / 'COGS.md', """# Cogs
## [Unreleased]
### Added
- **Not in any pack yet.** Later.
## [0.10.0] - 2026-03-03
### Fixed
- **Cogs no longer
  jam (→ [PLAN](PLAN.md) T1).** A long story.
- **`/cogs` works.** Yes.
- **`teeth` field.** For datapacks.
- **Gametests for the above.** On both.
- **No cog turns twice in a row,** whatever you do.
### Internal
- **Cogs are counted from one.** In the code.
### Added
- No bold start here. More text.
### In short
- **Better cogs,** in every
  size.

All details are below.
## [0.9.0] - 2026-02-02
### Fixed
- **Cogs turn:**
  - left
  - right
## [0.8.0] - 2026-01-01
### Added
- **Cogs.** The first ones.
""")
        self.install('cogs', jar('cogs', '1.21.1_0.8.0'))
        self.assertEqual(self.addons[-1]['addonID'], 102)
        self.run_pack('sync')
        self.run_pack('notes', '--version', '1.0.0')        # the first pack: only the version it has
        self.assertEqual(self.output, '## Cogs 0.8.0\n\n### Added\n\n- Cogs.\n\n'
                                      '[Everything about these changes](https://example.invalid/v0.8.0)\n\n## The modpack\n\nFirst **one**.\n')
        self.commit('test-v1.0.0')
        self.install('cogs', jar('cogs', '1.21.1_0.10.0'))
        self.install('axles', jar('axles'))
        self.run_pack('sync')
        self.run_pack('notes', '--version', '1.1.0')        # skipped 0.9.0, so tells about that too
        self.assertEqual(self.output, '## Cogs 0.10.0\n\n### In short\n\n- **Better cogs,** in every\n  size.\n\nAll details are below.\n\n'
                                      '### Added\n\n- No bold start here.\n\n### Fixed\n\n'
                                      '- Cogs no longer jam.\n- `/cogs` works.\n- No cog turns twice in a row.\n- Cogs turn.\n\n'
                                      '[Everything about these changes](https://example.invalid/v0.10.0)\n\n'
                                      '## The modpack\n\n### Mods\n\n- Added axles\n')
        self.write(self.root / 'COGS.md', '# Cogs')         # nothing to say about it: then it is a mod like the others
        self.run_pack('notes', '--version', '1.1.0')
        self.assertIn('- Updated cogs: cogs-', self.output)

    def publish(self, answers, version='1.0.0-beta.1', token='secret-token'):
        """Uploads to a server on this PC that gives these answers. Returns the uploads it received."""
        received = []

        class Server(BaseHTTPRequestHandler):
            def reply(self, code, body):
                self.send_response(code)
                self.end_headers()
                self.wfile.write(json.dumps(body).encode())

            def do_GET(self):
                self.reply(200, [{'id': 11, 'name': '1.21.1'}, {'id': 12, 'name': 'NeoForge'}, {'id': 13, 'name': '1.21.1'}])

            def do_POST(self):
                body = self.rfile.read(int(self.headers['Content-Length']))
                received.append((self.path, self.headers, body))
                self.reply(*answers[len(received) - 1])

            def log_message(self, *_):
                pass

        server = HTTPServer(('127.0.0.1', 0), Server)
        threading.Thread(target=server.serve_forever, daemon=True).start()
        self.addCleanup(server.server_close)
        self.addCleanup(server.shutdown)
        self.write(self.root / 'a.zip', b'PK\r\n--zip')
        with mock.patch.dict(os.environ, {'CURSEFORGE_TOKEN': token}), redirect_stdout(io.StringIO()):
            try:
                return pack.publish(pack.Pack('Pack'), version, self.root / 'a.zip', '<p>Hé</p>',
                                    f'http://127.0.0.1:{server.server_port}', 0), received
            except pack.PackError as e:
                return str(e), received

    def test_publish_sends_the_zip_as_a_beta(self):
        result, received = self.publish([(200, {'id': 99})])
        self.assertEqual((result, len(received)), (99, 1))
        path, headers, body = received[0]
        self.assertEqual((path, headers['X-Api-Token']), ('/projects/7/upload-file', 'secret-token'))
        mark = headers['Content-Type'].partition('boundary=')[2].encode()
        parts = [p.partition(b'\r\n\r\n')[2].removesuffix(b'\r\n') for p in body.split(b'--' + mark)[1:-1]]
        self.assertEqual(json.loads(parts[0]), {
            'changelog': '<p>Hé</p>', 'changelogType': 'html', 'displayName': 'Test pack-1.21.1_1.0.0-beta.1',
            'gameVersions': [11, 12], 'releaseType': 'beta'})
        self.assertEqual(parts[1], b'PK\r\n--zip')

    def test_publish_tries_again_only_when_that_can_help(self):
        self.assertEqual(self.publish([(502, {}), (200, {'id': 5})])[0], 5)
        result, received = self.publish([(403, {'errorMessage': 'no'}), (200, {'id': 5})])
        self.assertIn('CurseForge refused the upload. HTTP 403', result)
        self.assertEqual(len(received), 1)
        self.assertIn('failed 3 times', self.publish([(500, {})] * 3)[0])

    def test_publish_needs_a_token(self):
        self.assertEqual(self.publish([], token=''), ('CURSEFORGE_TOKEN is not set', []))


if __name__ == '__main__':
    unittest.main()
