"""Looks up which files in the packs have a newer version, and keeps one GitHub issue about it. `pack.py updates` runs this.

CurseForge's own service needs a key, so the lookup asks cfwidget.com, which shows CurseForge's public file lists. If that
ever stops: https://docs.curseforge.com has the official one (POST /v1/mods, with a key from console.curseforge.com; the
CURSEFORGE_TOKEN of this repo is for uploading and doesn't work there).
"""
import json
import re
import subprocess
import tempfile
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

LOOKUP = 'https://api.cfwidget.com/'
NEOFORGE = 'https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml'
TITLE = 'Modpack updates'
LABEL = 'modpack-updates'
TOLD = re.compile(r'<!-- told:([\d. ]*)-->')     # which updates the issue already mentions


class LookupFailed(Exception):
    """Too little answered to say anything about updates."""


def fetch(url, tries=3, pause=3):
    """The text at a URL, or None when it doesn't answer."""
    for left in reversed(range(tries)):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'mod-update-check'}), timeout=30) as r:
                return r.read().decode('utf-8')
        except urllib.error.HTTPError as e:
            e.close()
            if not left or e.code in (403, 404):
                return None
        except OSError:
            if not left:
                return None
        time.sleep(pause)


def published(project, lookup=LOOKUP, pause=3):
    """The files of a CurseForge project, or None. An empty list also counts as no answer."""
    try:
        return json.loads(fetch(f'{lookup}{project}', pause=pause) or '{}').get('files') or None
    except (ValueError, AttributeError):
        return None


def newer(entry, files, minecraft, loader):
    """(the newest release, the newest file if that is a beta or alpha) that came after the file in the pack."""
    fits = [f for f in files if minecraft in f['versions'] and (entry['kind'] != 'mods' or loader in f['versions'])]
    after = [f for f in fits if f['id'] > entry['id']]
    # Someone who already uses a beta of this mod wants to hear about the next one.
    uses_beta = any(f['id'] == entry['id'] and f['type'] != 'release' for f in files)
    release = max((f for f in after if f['type'] == 'release' or uses_beta), key=lambda f: f['id'], default=None)
    newest = max(after, key=lambda f: f['id'], default=None)
    return release, newest if newest is not release else None


def look(packs, lookup=LOOKUP, neoforge=NEOFORGE, pause=3):
    """What is new. `packs` is a list of (name, settings of pack.json, lock)."""
    projects = {f['project'] for _, settings, lock in packs for f in lock['files']
                if f['project'] != settings.get('flagship', {}).get('project')}     # our own mod is no news
    with ThreadPoolExecutor(4) as pool:
        found = dict(zip(projects, pool.map(lambda p: published(p, lookup, pause), projects)))
    silent = sum(files is None for files in found.values())
    if silent * 10 > len(projects):
        raise LookupFailed(f'{lookup} gave no answer for {silent} of {len(projects)} mods, so nothing can be said about updates')

    rows, unknown = {}, {}
    for pack, settings, lock in packs:
        loader = {'neoforge': 'NeoForge', 'fabric': 'Fabric', 'forge': 'Forge'}[lock['loader'].split('-')[0]]
        skip = {s['project']: s for s in settings.get('skipUpdates', [])}
        for entry in lock['files']:
            if entry['project'] not in projects:
                continue
            files = found[entry['project']]
            if files is None or entry['id'] not in {f['id'] for f in files}:    # an old answer doesn't know our file yet
                unknown.setdefault((entry['project'], entry['name']), []).append(pack)
                continue
            release, beta = newer(entry, files, lock['minecraft'], loader)
            skipped = skip.get(entry['project'])
            until = next((f['id'] for f in files if skipped and f['name'] == skipped['file']), 0)
            for kind, file in (('release', release), ('beta', beta)):
                if file and file['id'] > until:
                    row = rows.setdefault((kind, file['id'], entry['file']), {
                        'kind': kind, 'id': str(file['id']), 'name': entry['name'], 'url': entry['url'], 'old': entry['file'],
                        'new': file['name'], 'date': file['uploaded_at'][:10], 'page': f'{entry["url"]}/files/{file["id"]}', 'packs': []})
                    row['packs'].append(pack)
        version = lock['loader'].partition('-')[2]
        line = '.'.join(version.split('.')[:2]) + '.'
        known = re.findall(r'<version>([\d.]+)</version>', fetch(neoforge, pause=pause) or '')
        latest = max((v for v in known if v.startswith(line)), key=lambda v: [int(n) for n in v.split('.')], default=None)
        if loader == 'NeoForge' and latest is None:
            unknown.setdefault((0, 'NeoForge'), []).append(pack)
        elif loader == 'NeoForge' and latest != version:
            rows.setdefault(('release', latest, version), {
                'kind': 'release', 'id': latest, 'name': 'NeoForge', 'url': 'https://neoforged.net', 'old': version, 'new': latest,
                'date': '', 'page': 'https://neoforged.net', 'packs': []})['packs'].append(pack)
    return sorted(rows.values(), key=lambda r: r['name'].lower()), sorted((name, packs) for (_, name), packs in unknown.items())


def plain(text):
    """Other people's text, safe to put in an issue: it can't make links, break the table or mention anyone."""
    return re.sub(r'([\\`*_\[\]<>|#!])', r'\\\1', text.replace('\n', ' ')).replace('@', '@&#x200b;')


def table(rows, packs):
    lines = ['| Mod | In the pack | New | Since | Pack |', '| --- | --- | --- | --- | --- |']
    for r in rows:
        where = 'both' if len(r['packs']) == len(packs) == 2 else ', '.join(r['packs'])
        lines.append(f'| [{plain(r["name"])}]({r["url"]}) | {plain(r["old"])} | [{plain(r["new"])}]({r["page"]}) | {r["date"]} | {where} |')
    return '\n'.join(lines)


def report(rows, unknown, packs, told=()):
    """The text of the issue. `told` are updates it mentioned before and that couldn't be looked up now."""
    releases, betas = [r for r in rows if r['kind'] == 'release'], [r for r in rows if r['kind'] == 'beta']
    text = ['Every Monday this list is compared with CurseForge. You get a message only when something new appears.', '',
            f'## {len(releases)} updates' if len(releases) != 1 else '## 1 update', '',
            table(releases, packs) if releases else 'Everything is up to date.', '']
    if betas:
        text += ['<details><summary>Only as beta or alpha (' + str(len(betas)) + ')</summary>', '', table(betas, packs), '', '</details>', '']
    if unknown:
        text += ['## Not checked', '', 'These gave no answer, or an old one. If that stays so, the mod may be gone from CurseForge.', '',
                 *(f'- {plain(name)} ({", ".join(where)})' for name, where in unknown), '']
    text += ['Update in the CurseForge app, test, then run `pack.py sync`. To skip a version on purpose, add it to `skipUpdates` in the '
             'pack\'s `pack.json`; [the README](../blob/main/modpack-tools/README.md#updates) shows how.', '',
             f'<!-- told: {" ".join(sorted({r["id"] for r in releases} | set(told)))} -->']
    return '\n'.join(text) + '\n'


def gh(*args, body=None):
    """Runs GitHub's own command line tool. Text goes through a file, so nothing in it can end up as a command."""
    with tempfile.TemporaryDirectory() as folder:
        if body is not None:
            file = Path(folder) / 'body.md'
            file.write_text(body, 'utf-8')
            args += ('--body-file', str(file))
        return subprocess.run(['gh', *args], check=True, capture_output=True, text=True, encoding='utf-8').stdout


def tell(rows, unknown, packs, owner=None, run=gh):
    """Keeps the issue up to date. Returns what happened, for the log."""
    releases = [r for r in rows if r['kind'] == 'release']
    issues = json.loads(run('issue', 'list', '--label', LABEL, '--state', 'all', '--limit', '1', '--json', 'number,state,body'))
    if not issues:
        if not releases:
            return 'nothing new, and no issue yet'
        run('label', 'create', LABEL, '--force', '--description', 'New versions of mods in the packs')
        return run('issue', 'create', '--title', TITLE, '--label', LABEL, *(('--assignee', owner) if owner else ()),
                   body=report(rows, unknown, packs)).strip()
    issue, number = issues[0], str(issues[0]['number'])
    told = set(' '.join(TOLD.findall(issue['body'])).split())
    new = [r for r in releases if r['id'] not in told]
    # A mod that gives no answer this week must not be announced again next week.
    run('issue', 'edit', number, body=report(rows, unknown, packs, told if unknown else ()))
    if new:
        if issue['state'] == 'CLOSED':
            run('issue', 'reopen', number)
        run('issue', 'comment', number, body='New since last time:\n\n' + table(new, packs) + '\n')
        return f'issue {number}: {len(new)} new'
    if not releases and not unknown and issue['state'] == 'OPEN':
        run('issue', 'close', number)
        return f'issue {number}: everything is up to date, closed'
    return f'issue {number}: nothing new'
