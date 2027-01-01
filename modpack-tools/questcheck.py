"""Checks that every quest can be finished with the mods in the pack.

An item counts as obtainable when it is vanilla, Skyseed places it, a loot table gives it, or a recipe makes it from
obtainable ingredients. A quest is blocked when one of its tasks can't be done, or a quest it depends on is blocked.
Needs the mod jars, so it runs on the PC with the CurseForge profile and not on GitHub.
"""
import json
import re
from collections import defaultdict
from pathlib import Path

import snbt

ID = re.compile(r'^#?[a-z0-9_.\-]+:[a-z0-9_./\-]+$')
ALMANAC = Path(__file__).parents[1] / 'src/main/resources/assets/skyseed/patchouli_books/guide/en_us/entries'
OPEN_PAGE = 'docs:patchouli,skyseed:guide,skyseed:'
MOD_PAGE = 'docs:guideme,ae2:guide,'     # the guide of Applied Energistics 2; "ae2:<page>.md" comes after it
RESULT_KEY = re.compile(r'result|output|byproduct|secondar|slag', re.I)
NOT_INGREDIENTS = {'type', 'category', 'group', 'conditions', 'neoforge:conditions', 'transitional_item', 'loops',
                   'heat_requirement'}

# Items that mod code makes, so no recipe or loot table shows them: (needs, gives, how).
MADE_BY_CODE = [
    ({'skyseed:meteorite_skyseed'}, {'ae2:sky_stone_block', 'ae2:mysterious_cube', '#ae2:inscriber_presses'},
     'the meteorite island'),
    ({'create:empty_blaze_burner', 'minecraft:blaze_rod'}, {'create:blaze_burner'}, 'catching a blaze'),
    ({'irons_spellbooks:scroll_forge'}, {'irons_spellbooks:scroll'}, 'the scroll forge'),
    ({'ae2:wireless_crafting_terminal', 'ae2wtlib:wireless_pattern_encoding_terminal'},
     {'ae2wtlib:wireless_universal_terminal'}, 'combining wireless terminals'),
    ({'ae2:condenser', 'ae2:cell_component_64k'}, {'ae2:singularity'}, 'the matter condenser'),
    ({'minecraft:blaze_rod'}, {'create_dragons_plus:blaze_upgrade_smithing_template'}, 'chests in a Nether Fortress'),
    ({'fluxnetworks:flux_block', 'minecraft:redstone', 'minecraft:obsidian'}, {'fluxnetworks:flux_dust'},
     'crushing redstone with a flux block'),
    ({'create:honey', 'minecraft:lava_bucket'}, {'create:limestone'}, 'honey that meets lava'),
    ({'mysticalagriculture:infusion_altar'}, {'mysticalagriculture:' + m + '_essence' for m in ('gold', 'iron', 'zinc')},
     'growing it'),
    ({'ae2:pattern_encoding_terminal', 'ae2:blank_pattern'}, {'ae2:crafting_pattern'}, 'writing a recipe at the terminal'),
    ({'create:brown_toolbox'}, {f'create:{dye}_toolbox' for dye in (
        'black blue cyan gray green light_blue light_gray lime magenta orange pink purple red white yellow').split()}, 'dyeing it'),
    ({'farmersdelight:rich_soil'}, {'farmersdelight:brown_mushroom_colony', 'farmersdelight:red_mushroom_colony'},
     'a mushroom that stands on it'),
    ({'mynethersdelight:resurgent_soil'}, {'mynethersdelight:crimson_fungus_colony', 'mynethersdelight:warped_fungus_colony'},
     'a fungus that stands on it'),
    ({'minecraft:azalea'}, {'quark:azalea_log'}, 'growing the tree'),
]
MADE_BY_CODE += [({f'quark:{c}_corundum'}, {f'quark:{c}_corundum_cluster'}, 'growing, below height 24')
                 for c in 'black blue green indigo orange red violet white yellow'.split()]
# What grows out of a plant of Biomes We've Gone, by itself or with bone meal. The mod's code says so.
BWG_GROWS = {
    'fir_sapling': 'fir_branch fir_cone', 'frosted_fir_cone': 'frosted_fir_log frosted_fir_branch',
    'ironwood_sapling': 'flowering_ironwood_leaves', 'palo_verde_sapling': 'flowering_palo_verde_leaves',
    'yucca_sapling': 'flowering_yucca_leaves ripe_yucca_leaves', 'firecracker_flower_bush': 'firecracker_leaves',
    'palisade_sapling': 'palisade_log palisade_leaves flowering_palisade_leaves ripe_palisade_leaves hanging_palisade_leaves vetal_fruit',
    'weeping_milkcap': 'weeping_milkcap_mushroom_block brown_mushroom_stem', 'wood_blewit': 'wood_blewit_mushroom_block brown_mushroom_stem',
    'green_mushroom': 'green_mushroom_block white_mushroom_stem', 'jacaranda_bush': 'flowering_jacaranda_bush',
    'indigo_jacaranda_bush': 'flowering_indigo_jacaranda_bush', 'barrel_cactus': 'flowering_barrel_cactus',
    'white_asphodel': 'tall_white_asphodel', 'pink_asphodel': 'tall_pink_asphodel', 'yellow_asphodel': 'tall_yellow_asphodel'}
MADE_BY_CODE += [({f'biomeswevegone:{plant}'}, {f'biomeswevegone:{i}' for i in later.split()}, 'growing it')
                 for plant, later in BWG_GROWS.items()]
# Blocks for the creative mode, and what an axe, shears, a hoe or a shovel makes of another block.
OTHER_WAY = re.compile(r':(creative|stripped|carved)_|_(farmland|dirt_path)$')
# A step that is always done, for a goal without a step of its own. FTB Quests only finishes a quest without steps when somebody joins.
ALWAYS_DONE = 'minecraft:play_time'
# Something a mod counts, and what you need for it.
COUNTED = {'waystones:waystone_activated': 'waystones:waystone'}
# Machines that turn an ingredient into a fluid. Elsewhere "fluid" in a recipe is what goes in.
FLUID_COMES_OUT = {'immersiveengineering:squeezer', 'immersiveengineering:fermenter'}
NOT_IN_SURVIVAL = {'minecraft:' + name for name in (
    'bedrock', 'barrier', 'command_block', 'structure_block', 'jigsaw', 'light', 'spawner', 'trial_spawner', 'vault',
    'end_portal_frame')}


class PackData:
    """Recipes, tags, loot and advancements as the game ends up with them."""

    def __init__(self, overrides, jars, vanilla):
        self.problems = []
        self.recipes, self.advancements, self.block_loot, self.other_loot = {}, {}, {}, {}
        self.tags, self.placed, self.grows, self.multiblocks = defaultdict(set), set(), defaultdict(set), {}
        self.guide_pages, self.features, self.names = set(), defaultdict(list), defaultdict(set)
        self.mods = {'minecraft', 'neoforge', 'c'}.union(*(j.mods for j in jars))
        self.change_worlds = set().union(*(j.world for j in jars)) - {'neoforge', 'skyseed'}
        self.items = set()
        # create_better_motors loads after createaddition; both replace the same Create recipe.
        ordered = [vanilla, *sorted(jars, key=lambda j: 'create_better_motors' in j.mods)]
        for own in (True, False):   # a mod's own data first, then what other mods put over it
            for jar in ordered:
                for namespace, kind, path, content in jar.data:
                    if (jar is vanilla or namespace in jar.mods) == own:
                        self.add(namespace, kind, path, content)
        self.add_kubejs(overrides / 'kubejs')
        self.grow_features()

    def add(self, namespace, kind, path, content):
        key = f'{namespace}:{path}'
        if kind == 'recipe':
            self.recipes[key] = content
        elif kind == 'advancement':
            self.advancements[key] = content
        elif kind == 'tags':
            registry, _, tag = path.partition('/')
            if registry in ('item', 'block', 'fluid'):
                for v in content.get('values', []):
                    self.tags[f'{namespace}:{tag}'].add(v if isinstance(v, str) else v.get('id', ''))
        elif kind == 'loot_table':
            (self.block_loot if path.startswith('blocks/') else self.other_loot)[key] = content
        elif kind == 'loot_modifiers':
            if namespace != 'minecraft':
                self.other_loot[f'{namespace}:mod/{path}'] = content
        elif kind in ('skyseed', 'nbt'):
            self.placed.update(s for s in strings(content) if ID.match(s) and s[0] != '#')
            if kind == 'skyseed':       # an island, not a building on it
                for s in strings(content):
                    if ID.match(s):
                        self.grows[s].add(path)
        elif kind == 'multiblock':
            self.multiblocks[key] = content
        elif kind == 'guide':
            self.guide_pages.add(key)
        elif kind == 'feature':
            self.features[key].append(content)
        elif kind == 'names':
            for name, what, item in content:
                self.names[name].add((what, item))
        elif kind == 'items':
            self.items.update(f'{namespace}:{name}' for name in content)

    def grow_features(self):
        """An island can name a tree or a patch of flowers of a mod. What is in there grows on that island too."""
        for name, islands in list(self.grows.items()):
            todo, seen = [name] if name in self.features else [], set()
            while todo:
                feature = todo.pop()
                seen.add(feature)
                for s in {s for s in strings(self.features[feature]) if ID.match(s) and s[0] != '#'} - seen:
                    self.placed.add(s)
                    self.grows[s] |= islands
                    if s in self.features:
                        todo.append(s)

    def add_kubejs(self, folder):
        for file in sorted(folder.glob('data/**/*.json')):
            namespace, kind, *path = file.relative_to(folder / 'data').with_suffix('').parts
            try:
                self.add(namespace, kind, '/'.join(path), json.loads(file.read_text('utf-8')))
            except ValueError as e:
                self.problems.append(f'{file.relative_to(folder.parent).as_posix()} is not valid JSON: {e}')
        for script in folder.glob('server_scripts/remove_ae2*.js'):
            for name in re.findall(r"^\s+'(\w+)'", script.read_text('utf-8'), re.M):
                if self.recipes.pop(f'mysticalagriculture:essence/appliedenergistics2/{name}', None) is None:
                    self.problems.append(f'{script.name} removes the recipe {name}, which no longer exists')

    def applies(self, condition):
        kind = condition.get('type', '').split(':')[-1]
        if kind == 'mod_loaded':
            return condition.get('modid') in self.mods
        if kind == 'not':
            return not self.applies(condition.get('value', {}))
        if kind in ('and', 'or'):
            return (all if kind == 'and' else any)(map(self.applies, condition.get('values', [])))
        if kind == 'tag_empty':
            return not self.in_tag(condition.get('tag', ''))
        return kind != 'false'

    def in_tag(self, tag, seen=()):
        out = set()
        for v in self.tags.get(tag, ()):
            if not v.startswith('#'):
                out.add(v)
            elif v[1:] not in seen:
                out |= self.in_tag(v[1:], (*seen, tag))
        return out


def strings(o):
    if isinstance(o, str):
        yield o
    elif isinstance(o, (dict, list)):
        for v in o.values() if isinstance(o, dict) else o:
            yield from strings(v)


def named(o):
    """The one item, tag or fluid a dict names, or None."""
    for key in ('item', 'id', 'fluid', 'tag', 'fluid_tag', 'fluidTag', 'name'):
        v = o.get(key)
        if isinstance(v, str) and ID.match(v):
            return ('#' if 'tag' in key.lower() else '') + v.lstrip('#')


def results(o):
    if isinstance(o, str):
        if ID.match(o):
            yield o
    elif isinstance(o, dict) and named(o):
        yield named(o)
    elif isinstance(o, (dict, list)):
        for v in o.values() if isinstance(o, dict) else o:
            yield from results(v)


def ingredients(o):
    """One set of alternatives per ingredient."""
    if isinstance(o, str):
        if ID.match(o):
            yield {o}
    elif isinstance(o, list):
        for v in o:
            yield from ingredients(v)
    elif isinstance(o, dict):
        if named(o):
            yield {named(o)}
        else:
            for v in o.values():
                if isinstance(v, (dict, list)):
                    yield from ingredients(v)


def loot_items(o):
    if isinstance(o, dict):
        kind, name = o.get('type', ''), o.get('name')
        if isinstance(name, str) and kind.endswith((':item', ':tag')):
            yield ('#' if kind.endswith(':tag') else '') + name
        item = o.get('item')        # global loot modifiers
        item = item.get('id') if isinstance(item, dict) else item
        if isinstance(item, str) and ID.match(item) and not (isinstance(name, str) and kind.endswith((':item', ':tag'))):
            yield item
    if isinstance(o, (dict, list)):
        for v in o.values() if isinstance(o, dict) else o:
            yield from loot_items(v)


def parse_recipes(data):
    """[(name, results, [alternatives per ingredient])] for every recipe that is switched on."""
    any_of = lambda o: set().union(*ingredients(o))
    out = []
    for name, recipe in data.recipes.items():
        if not isinstance(recipe, dict):
            continue
        if not all(data.applies(c) for c in recipe.get('neoforge:conditions', []) if isinstance(c, dict)):
            continue
        recipe = recipe.get('baseRecipe', recipe)       # Immersive Engineering wraps a recipe that gives your tool back
        half_done = recipe.get('transitional_item')
        half_done = named(half_done) if isinstance(half_done, dict) else None
        gives, needs = set(), []
        for key, v in recipe.items():
            if key in NOT_INGREDIENTS:
                continue
            if RESULT_KEY.search(key) or key == 'fluid' and recipe.get('type') in FLUID_COMES_OUT:
                gives.update(results(v))
            elif key == 'key':
                needs += map(any_of, v.values())
            elif key == 'ingredient' and isinstance(v, list):
                needs.append(any_of(v))
            elif key == 'ingredients' and isinstance(v, list):
                for part in v:
                    needs += [any_of(part)] if isinstance(part, list) else ingredients(part)
            elif isinstance(v, (dict, list)) or key in ('ingredient', 'input', 'base', 'addition', 'template'):
                needs += ingredients(v)
        needs = [n for n in needs if n and half_done not in n]
        if 'sequence' in recipe:
            needs = [n for n in needs if not n & gives]
        if gives:
            out.append((name, gives, needs))
    return out


class Obtainable:
    """Every modded item a player can get."""

    def __init__(self, data):
        self.data, self.items = data, set()
        self.drops = {key.replace(':blocks/', ':'): set(loot_items(t)) for key, t in data.block_loot.items()}
        for item in data.placed:
            if item.split(':')[0] in data.mods - {'minecraft'}:
                self.add(item)
        for table in data.other_loot.values():
            for item in loot_items(table):
                self.add(item)
        waiting = parse_recipes(data) + [(how, gives, [{n} for n in needs]) for needs, gives, how in MADE_BY_CODE]
        self.recipe_count, changed = len(waiting), True
        while changed:
            changed, rest = False, []
            for recipe in waiting:
                if all(any(item in self for item in alternatives) for alternatives in recipe[2]):
                    for item in recipe[1]:
                        changed |= self.add(item)
                else:
                    rest.append(recipe)
            waiting = rest

    def add(self, item):
        if item[0] == '#':
            return any([self.add(i) for i in self.data.in_tag(item[1:])])
        if item in self.items or item in NOT_IN_SURVIVAL:
            return False
        self.items.add(item)
        for drop in self.drops.get(item, ()):
            self.add(drop)
        if item.endswith('_fluid_block'):
            self.add(item[:-12])
        return True

    def __contains__(self, item):
        if item[0] == '#':
            return any(i in self for i in self.data.in_tag(item[1:]))
        if item.startswith('minecraft:'):
            return item not in NOT_IN_SURVIVAL
        fluid = item[:-7] if item.endswith('_bucket') else None
        return item in self.items or bool(fluid) and (fluid in self.items or fluid + '_still' in self.items)


def item_id(o):
    """The id of a quest item. A missing mod's item is saved as ftbquests:missing_item with the real id beside it."""
    if isinstance(o, str):
        return o
    return o.get('components', {}).get('ftbquests:missing_item') or o.get('id', '')


def observed_block(task):
    """The block that an observation task wants the player to look at, or None when it wants something else."""
    block = re.match(r'[a-z0-9_.\-]+:[a-z0-9_./\-]+', task.get('to_observe', ''))
    return block and block[0] if task.get('observation_type') in ('block', 'block_state') else None


def parts_of(line):
    """[(words, click)] of a line of text. A line with links in it is JSON; every other line is one part without a click.

    Raises ValueError when the JSON is broken. The game then shows an error in the middle of the quest.
    """
    if not (line[:1] == '[' and line[-1:] == ']' or line[:1] == '{' and line[-1:] == '}' and not line.startswith('{image:')):
        return [(line, None)]
    found = json.loads(line)
    out = []
    for part in found if isinstance(found, list) else [found]:
        if isinstance(part, str):
            out.append((part, None))
        else:
            click = part.get('clickEvent')
            out.append((part.get('text', ''), click and (click.get('action'), click.get('value', ''))))
    return out


def text_lines(value):
    return value if isinstance(value, list) else [value]


def recipe_link(click):
    """{'id': the item, 'recipe_type': the tab in JEI} when a click opens JEI, otherwise None."""
    if click and click[0] == 'open_url' and click[1].startswith('recipe:'):
        return dict(part.partition('=')[::2] for part in click[1].removeprefix('recipe:').split('&'))


def guide_page(click):
    """The page of another mod's guide that a click opens, or None."""
    return click[1].removeprefix(MOD_PAGE) if click and click[0] == 'open_url' and click[1].startswith(MOD_PAGE) else None


def link_problem(click, known):
    """What is wrong with a link in a text. The game says nothing when somebody clicks a wrong one."""
    action, value = click
    if action == 'change_page':
        return '' if value in known else f'a link goes to {value}, which does not exist'
    if action == 'open_url' and value.startswith(OPEN_PAGE):
        page = ALMANAC / f'{value.removeprefix(OPEN_PAGE)}.json'
        if not page.is_file():
            return f'a link goes to a page that the Almanac does not have: {page.stem}'
        locked = json.loads(page.read_text('utf-8')).get('advancement')
        return f'a link goes to {page.stem} in the Almanac, which is locked at first' if locked else ''
    if action == 'run_command' and value.startswith('/ponder ') or action == 'open_url' and value.startswith('https://'):
        return ''
    if guide_page(click):
        return '' if ID.match(guide_page(click)) else f'a link has no page: {value}'
    if recipe_link(click):
        return '' if ID.match(recipe_link(click).get('id', '')) else f'a link has no item: {value}'
    return f'the checker does not know the link {action} {value}'


def load_quests(folder):
    """(chapters, lang, problems) from the quest files."""
    chapters, lang, problems = {}, {}, []
    for file in sorted(folder.glob('**/*.snbt')):
        try:
            content = snbt.loads(file.read_text('utf-8'))
        except ValueError as e:
            problems.append(f'quest file {file.relative_to(folder).as_posix()}: {e}')
            continue
        if file.parent.name == 'chapters':
            chapters[file.stem] = content
        elif 'lang' in file.relative_to(folder).parts:
            lang.update(content)
    return chapters, lang, problems


def structure_problems(chapters, lang):
    """What is wrong with the quest files themselves; needs no mod jars."""
    problems, users = [], defaultdict(list)
    quests = [q for c in chapters.values() for q in c.get('quests', [])]
    for name, chapter in chapters.items():
        users[chapter['id']].append(name)
    for q in quests:
        for o in [q, *q.get('tasks', []), *q.get('rewards', [])]:
            users[o['id']].append(q['id'])
    waited_for = {d for q in quests for d in q.get('dependencies', [])}
    for q in quests:        # FTB Quests only finishes a quest without tasks when somebody joins, so it can only be a page to read
        if not q.get('tasks') and (q.get('rewards') or q['id'] in waited_for or f'quest.{q["id"]}.title' not in lang):
            problems.append(f'quest {q["id"]} has no tasks')
        elif not q.get('tasks') and not q.get('disable_toast'):
            problems.append(f'quest {q["id"]} has no tasks, so a new player sees "Quest completed!" at once; add disable_toast: true')
    for name, chapter in chapters.items():      # such a chapter is finished at the same moment
        pages = chapter.get('quests', [])
        if pages and not any(q.get('tasks') for q in pages) and not chapter.get('disable_toast'):
            problems.append(f'chapter {name} has only quests without tasks; add disable_toast: true')
    problems += [f'id {i} is used more than once: {", ".join(u)}' for i, u in users.items() if len(u) > 1]
    for q in quests:
        problems += [f'quest {q["id"]} depends on {d}, which does not exist'
                     for d in q.get('dependencies', []) if d not in users]
        if enough(q) > len(q.get('dependencies', [])):
            problems.append(f'quest {q["id"]} waits for more quests than it has lines to')
    for key in lang:
        match = re.match(r'(?:quest|chapter|task|reward)\.([0-9A-F]{16})\.', key)
        if match and match[1] not in users:
            problems.append(f'text for {key}, which does not exist')
        for line in text_lines(lang[key]):
            if re.search(r'(?<!\\)&\s', line):
                problems.append(f'{key}: write \\& for a loose &, or the game shows an error instead of the text')
            try:
                problems += [f'{key}: {why}' for _, click in parts_of(line) if click and (why := link_problem(click, users))]
            except ValueError as e:
                problems.append(f'{key}: a line with links in it is broken: {e}')
    return problems


def enough(quest):
    """How many of the quests before it have to be done. A goal can ask for any three of five."""
    return int(quest.get('min_required_dependencies', 0)) or len(quest.get('dependencies', []))


def task_problem(task, data, obtainable):
    if task['type'] == 'checkmark':
        return ''
    if task['type'] == 'item':
        item = item_id(task['item'])
        if item.split(':')[0] not in data.mods:
            return f'{item} is from a mod that is not in the pack'
        return '' if item in obtainable else f'{item} can\'t be obtained'
    if task['type'] == 'advancement':
        advancement = data.advancements.get(task.get('advancement'))
        if advancement is None:
            return f'the advancement {task.get("advancement")} does not exist'
        criterion = task.get('criterion', '')
        missing = criterion and criterion not in advancement.get('criteria', {})
        return f'{task["advancement"]} has no criterion {criterion}' if missing else ''
    if task['type'] == 'observation':
        block = observed_block(task)
        if block is None:
            return f'the checker can\'t say how to look at {task.get("to_observe")} ({task.get("observation_type")})'
        return '' if block in obtainable else f'{block} can\'t be obtained, so nobody can look at it'
    if task['type'] == 'stat' and task.get('stat') == ALWAYS_DONE and str(task.get('value')) == '1':
        return ''
    if task['type'] == 'stat' and task.get('stat') in COUNTED:
        needed = COUNTED[task['stat']]
        return '' if needed in obtainable else f'{needed} can\'t be obtained'
    return f'the checker does not know the task type {task["type"]}'


def world_blocks(content):
    """The blocks that a feature puts in the world."""
    for key, v in content.items() if isinstance(content, dict) else enumerate(content) if isinstance(content, list) else ():
        if key in ('Name', 'block', 'state', 'to_place') and isinstance(v, str) and ID.match(v):
            yield v
        else:
            yield from world_blocks(v)


def nowhere_problems(data, obtainable, known, left_out=None):
    """Blocks that a mod only puts in a world while Minecraft makes it. Our worlds are empty, so an island has to have them.

    The files of a mod don't say everything it puts in a world: code does it too, and buildings have blocks of their own. So of
    a mod that changes worlds, every block counts that can't be made from something else either.
    known: {mod: [block]}, the ones that still have to get an island (nowhereYet in pack.json).
    left_out: {mod: {block: why}}, the ones that nobody has to get (leftOut in pack.json).
    """
    scattered = {b for contents in data.features.values() for b in world_blocks(contents)}
    made = {item for _, gives, needs in parse_recipes(data) for item in gives - set().union(*needs)}
    nowhere = set()
    for key, table in data.block_loot.items():
        block, drops = key.replace(':blocks/', ':'), set(loot_items(table))
        natural = block in scattered or block in data.items and block not in made and not OTHER_WAY.search(block)
        wanted = {block} if block in drops else drops | {block}
        if block.split(':')[0] in data.change_worlds and natural and drops and not any(i in obtainable for i in wanted):
            nowhere.add(block)
    full = lambda blocks: {f'{mod}:{name}' for mod, names in (blocks or {}).items() for name in names}
    known, left_out = full(known), full(left_out)
    return [f'nobody can get {b}: its mod only puts it in an ordinary world, and none of our islands has it. Give it an island, '
            'or list it under nowhereYet or leftOut in pack.json' for b in sorted(nowhere - known - left_out)] + \
           [f'pack.json: {setting} still lists {b}, which is fine now'
            for setting, blocks in (('nowhereYet', known), ('leftOut', left_out)) for b in sorted(blocks - nowhere)]


def check(chapters, lang, data, nowhere_yet=None, left_out=None):
    """Returns (problems, the quests that can't be finished, summary line)."""
    obtainable = Obtainable(data)
    problems = structure_problems(chapters, lang) + data.problems + nowhere_problems(data, obtainable, nowhere_yet, left_out)
    quests = {q['id']: q for c in chapters.values() for q in c.get('quests', [])}
    title = lambda q: f'quest "{lang.get(f"quest.{q}.title", q)}"'
    blocked = {}
    for i, q in quests.items():
        reasons = [r for r in (task_problem(t, data, obtainable) for t in q.get('tasks', [])) if r]
        if reasons:
            blocked[i] = '; '.join(reasons)
        for reward in q.get('rewards', []):
            if reward['type'] == 'item' and item_id(reward['item']).split(':')[0] not in data.mods:
                problems.append(f'{title(i)}: the reward {item_id(reward["item"])} is from a mod that is not in the pack')
    changed = True
    while changed:
        changed = False
        for i, q in quests.items():
            before = q.get('dependencies', [])
            needs = [d for d in before if d in blocked]
            if i not in blocked and len(before) - len(needs) < enough(q):
                blocked[i], changed = f'comes after {title(needs[0])}', True
    problems += [f'{title(i)} can\'t be finished: {why}' for i, why in blocked.items()]
    if not quests:
        problems.append('no quests found')
    return problems, blocked, (f'{len(quests)} quests in {len(chapters)} chapters, {len(blocked)} blocked '
                               f'({obtainable.recipe_count} recipes, {len(obtainable.items)} obtainable modded items)')
