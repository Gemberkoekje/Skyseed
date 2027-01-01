"""Works out what a player can't do without to finish a quest, and whether the quest book says so in time.

For every item it finds what is needed whichever way you make it: the machines, the ingredients and the Nether or the End.
An ingredient that has an alternative doesn't count. Ways that work but that nobody would take first don't count either.
"""
import json
import re
from collections import defaultdict, deque

import questcheck

# The machines behind a kind of recipe. "+" is a multiblock: something you build out of blocks and then form.
STATIONS = {
    'create:compacting': ['create:mechanical_press', 'create:basin'],
    'create:crushing': ['create:crushing_wheel'],
    'create:cutting': ['create:mechanical_saw'],
    'create:deploying': ['create:deployer'],
    'create:emptying': ['create:item_drain'],
    'create:filling': ['create:spout'],
    'create:haunting': ['create:encased_fan'],
    'create:mechanical_crafting': ['create:mechanical_crafter'],
    'create:milling': ['create:millstone'],
    'create:mixing': ['create:mechanical_mixer', 'create:basin'],
    'create:pressing': ['create:mechanical_press'],
    'create:sandpaper_polishing': ['#create:sandpaper'],
    'create:splashing': ['create:encased_fan'],
    'create_jetpack:copy_components_mechanical_crafting': ['create:mechanical_crafter'],
    'createaddition:charging': ['createaddition:tesla_coil'],
    'createaddition:rolling': ['createaddition:rolling_mill'],
    'ae2:charger': ['ae2:charger'],
    'ae2:inscriber': ['ae2:inscriber'],
    'farmersdelight:cooking': ['farmersdelight:cooking_pot'],
    'farmersdelight:cutting': ['farmersdelight:cutting_board'],
    'immersiveengineering:alloy': ['+immersiveengineering:multiblocks/alloy_smelter'],
    'immersiveengineering:arc_furnace': ['+immersiveengineering:multiblocks/arcfurnace'],
    'immersiveengineering:blast_furnace': ['+immersiveengineering:multiblocks/blast_furnace'],
    'immersiveengineering:blueprint': ['immersiveengineering:craftingtable'],
    'immersiveengineering:bottling_machine': ['+immersiveengineering:multiblocks/bottling_machine'],
    'immersiveengineering:coke_oven': ['+immersiveengineering:multiblocks/coke_oven'],
    'immersiveengineering:crusher': ['+immersiveengineering:multiblocks/crusher'],
    'immersiveengineering:fermenter': ['+immersiveengineering:multiblocks/fermenter'],
    'immersiveengineering:metal_press': ['+immersiveengineering:multiblocks/metal_press'],
    'immersiveengineering:mixer': ['+immersiveengineering:multiblocks/mixer'],
    'immersiveengineering:refinery': ['+immersiveengineering:multiblocks/refinery'],
    'immersiveengineering:squeezer': ['+immersiveengineering:multiblocks/squeezer'],
    'immersivepetroleum:distillation': ['+immersivepetroleum:multiblocks/distillationtower'],
    'immersivepetroleum:hydrotreater': ['+immersivepetroleum:multiblocks/hydrotreater'],
    'immersivepetroleum:reservoirs': ['+immersivepetroleum:multiblocks/pumpjack'],
    'mysticalagriculture:infusion': ['mysticalagriculture:infusion_altar', 'mysticalagriculture:infusion_pedestal'],
}
# Made by hand, in a crafting table, a furnace or a smithing table.
BY_HAND = re.compile(r'minecraft:|(?!create)\w+:(crafting|shaped|shapeless|smithing|gear_crafting|tool_action|dough|'
                     r'storage_tier_upgrade|basic_backpack|backpack_upgrade|upgrade_next_tier|flux_storage_recipe|'
                     r'turn_and_copy|no_container_item|storage_cell_upgrade|combine|upgrade|hammer_crushing|farmland_till)|'
                     r'create:(sequenced_assembly|item_application)$|ae2:transform$')
# Roundabout ways: growing iron, taking things apart again, and the like.
ROUNDABOUT = re.compile(r'\w+:(block_derived_crop|mystical_crop|insolating|cloche|sawmill|salvaging|salvaging/gear|'
                        r'conversion|storage_cell_disassembly|matter_cannon|reprocessor|entropy)$')
ROUNDABOUT_NAME = re.compile(r'^mysticalagriculture:essence/|recycl|refinery/phenol$')

# Made in a machine without the recipe saying so.
ALSO_MADE = [('the Coke Oven', {'+immersiveengineering:multiblocks/coke_oven'}, {'immersiveengineering:creosote'})]
# What only grows, drops or lies in another dimension, the islands that belong there, and what opens the way.
PLACES = {
    'the Nether': ({'minecraft:' + i for i in (
        'ancient_debris basalt blackstone blaze_rod crimson_fungus crimson_nylium crimson_roots crimson_stem ghast_tear '
        'gilded_blackstone glowstone magma_block magma_cream nether_bricks nether_gold_ore nether_quartz_ore nether_sprouts '
        'nether_wart nether_wart_block netherite_upgrade_smithing_template netherrack quartz shroomlight soul_sand '
        'soul_soil twisting_vines warped_fungus warped_nylium warped_roots warped_stem warped_wart_block weeping_vines '
        'wither_skeleton_skull').split()}, re.compile('nether_|bastion|piglin'), set()),
    'the End': ({'minecraft:' + i for i in (
        'chorus_flower chorus_fruit chorus_plant dragon_breath dragon_egg dragon_head elytra end_stone '
        'shulker_shell').split()}, re.compile('chorus_forest|end_city|dragon_trophy'), {'skyseed:end_portal_skyseed'}),
}
# Found without a recipe, though no island file or loot table says so.
FOUND = {'minecraft:' + i for i in (
    'amethyst_shard cobblestone crying_obsidian egg lava lava_bucket milk_bucket obsidian water water_bucket white_wool').split()}
# What grows on a block later on, and is what you want it for.
GROWS_ON = {'minecraft:budding_amethyst': 'minecraft:amethyst_shard'}
# The same material from several mods. "#c:ingots/electrum" is then a thing to need, whichever mod it comes from. The metals
# everybody finds on the first islands don't count.
MATERIAL = re.compile(r'#c:(dusts|gems|ingots|nuggets|plates|raw_materials|rods|sheetmetals|storage_blocks|wires)/'
                      r'(?!(coal|copper|gold|iron|redstone|wood|wooden)$)')
# Mostly found in chests, though there is a recipe too.
IN_CHESTS = {'irons_spellbooks:' + i for i in 'arcane_essence scroll upgrade_orb'.split()}


class Needs:
    """For every item that can be made: everything it can't be made without, itself included.

    Each item gets a number whose bits stand for the items it needs. The number of a recipe is that of its ingredients
    together. An item that can be made in more ways keeps only what all those ways have in common.
    """

    def __init__(self, data, wanted=()):
        self.data = data
        self.bit, self.names, self.value = {}, [], {}
        self.recipes, self.users, self.choices = [], defaultdict(list), {}
        for item in wanted:
            self.index(item)
        for name, gives, needs in self.usable_recipes():
            needs = [self.choice(n) for n in needs]
            for item in gives:
                for one in self.members(item):
                    self.add(needs, self.index(one), True)
        for name, blocks in data.multiblocks.items():
            self.add([self.choice({b}) for b in blocks], self.index('+' + name), True)
        for bucket in [n for n in self.names if n.endswith('_bucket') and '|' not in n]:
            for fluid in (bucket[:-7], bucket[:-7] + '_still'):
                self.add([self.index(fluid), self.index('minecraft:bucket')], self.index(bucket), True)
        self.solve()

    def usable_recipes(self):
        for name, gives, needs in questcheck.parse_recipes(self.data):
            recipe = self.data.recipes[name]
            kind = recipe.get('type', '')
            kind = kind if ':' in kind else 'minecraft:' + kind
            if ROUNDABOUT.match(kind) or ROUNDABOUT_NAME.search(name):
                continue
            stations = self.stations(kind)
            for step in recipe.get('sequence', []):
                stations = stations + self.stations(step.get('type', ''))
            if recipe.get('heat_requirement') in ('heated', 'superheated'):
                stations = stations + ['create:blaze_burner']
            yield name, gives, needs + [{s} for s in stations]
        for needs, gives, how in questcheck.MADE_BY_CODE:
            yield how, gives, [{n} for n in needs]
        for how, needs, gives in ALSO_MADE:
            yield how, gives, [{n} for n in needs]

    @staticmethod
    def stations(kind):
        if kind in STATIONS:
            return STATIONS[kind]
        return [] if BY_HAND.match(kind) else ['?' + kind]      # "?": a machine this file doesn't know

    def members(self, item):
        return self.data.in_tag(item[1:]) if item[0] == '#' else {item}

    def index(self, name):
        if name not in self.bit:
            self.bit[name] = len(self.names)
            self.names.append(name)
        return self.bit[name]

    def choice(self, alternatives):
        """The number of an ingredient; one with alternatives becomes something that each of them can make."""
        key = tuple(sorted(alternatives))
        if len(key) == 1 and key[0][0] != '#':
            return self.index(key[0])
        if key not in self.choices:
            self.choices[key] = self.index('|'.join(key))
            items = {m for a in key for m in self.members(a)}
            same = len(key) == 1 and len(items) > 1 and bool(MATERIAL.match(key[0]))
            for item in items:
                self.add([self.index(item)], self.choices[key], same)
        return self.choices[key]

    def add(self, needs, gives, counts):
        for n in set(needs):
            self.users[n].append(len(self.recipes))
        self.recipes.append((needs, gives, counts))

    def drops(self, block):
        return set(questcheck.loot_items(self.data.block_loot.get(block.replace(':', ':blocks/', 1), {})))

    def natural(self):
        return self.grown() | FOUND | IN_CHESTS

    def grown(self):
        """What islands grow, what falls out of it, and what Minecraft's own mobs drop."""
        out = {later for block, later in GROWS_ON.items() if block in self.data.grows}
        for item in {m for g in self.data.grows for m in self.members(g)}:
            out |= {item, item.removesuffix('_fluid_block'), *self.drops(item)}
        for key, table in self.data.other_loot.items():
            if key.startswith('minecraft:entities/'):
                out.update(questcheck.loot_items(table))
        for tag in ('c:stripped_logs', 'minecraft:logs'):
            out |= self.data.in_tag(tag)
        return {m for i in out for m in self.members(i)} - questcheck.NOT_IN_SURVIVAL - {'minecraft:air'}

    def only_in(self):
        """{item: the place outside the Overworld it has to come from}."""
        out = {}
        for place, (items, islands, _) in PLACES.items():
            out.update(dict.fromkeys(items, place))
            for item, files in self.data.grows.items():
                if item.split(':')[0] != 'minecraft' and all(islands.search(f) for f in files):
                    out.update(dict.fromkeys(self.members(item), place))
        return {self.index(i): 1 << self.index('@' + place) for i, place in out.items()}

    def solve(self):
        only, self.roots = self.only_in(), set()
        made = {gives for _, gives, counts in self.recipes if counts}
        loot = {m for t in self.data.other_loot.values() for i in questcheck.loot_items(t) for m in self.members(i)}
        known = lambda i: '|' not in self.names[i] and (self.names[i][0] == '?' or self.names[i] in loot or
                                                         self.names[i].startswith('minecraft:') and
                                                         self.names[i] not in questcheck.NOT_IN_SURVIVAL)
        found = {self.index(i) for i in self.natural()}
        self.spread(found | {i for i in range(len(self.names)) if i not in made and known(i)}, only)
        # What is left can only be made out of itself, such as dragon's breath: somebody has to find the first one.
        self.spread({i for i in range(len(self.names)) if i not in self.value and known(i)}, only)

    def spread(self, roots, only):
        self.roots |= roots
        todo = deque(roots)
        for i in roots:
            self.value[i] = 1 << i | only.get(i, 0)
        for r in [r for r in self.recipes if not r[0]]:
            self.make(r, todo)
        while todo:
            for r in self.users[todo.popleft()]:
                self.make(self.recipes[r], todo)

    def make(self, recipe, todo):
        needs, gives, counts = recipe
        value = 1 << gives if counts else 0
        for n in needs:
            if n not in self.value:
                return
            value |= self.value[n]
        old = self.value.get(gives)
        if old is None or old & value != old:
            self.value[gives] = value if old is None else old & value
            todo.append(gives)

    def of(self, item):
        """Everything this item can't be made without, or None when no known way makes it."""
        value = self.value.get(self.bit.get(item))
        return value and {self.names[i] for i in range(value.bit_length()) if value >> i & 1 and '|' not in self.names[i]}

    def is_root(self, item):
        return self.bit.get(item) in self.roots

    def many_ways(self, item):
        """Whether it can be had in ways that share nothing, such as out of an ore and out of its raw metal."""
        return not any(n in MACHINES or n[0] in '+@?' or self.is_root(n) for n in self.of(item) - {item})


MACHINES = {s for stations in STATIONS.values() for s in stations} | {'create:blaze_burner'}
SIMPLE = {'#create:sandpaper', 'farmersdelight:cutting_board'}     # nothing about these can go wrong
# Things a player has to place, connect or power too, though no recipe is made in them.
ALSO_MACHINES = {
    'ae2:controller', 'ae2:drive', 'ae2:energy_acceptor', 'ae2:growth_accelerator', 'create:water_wheel',
    'create_better_motors:basic_motor', 'create_enchantment_industry:blaze_enchanter', 'create_jetpack:jetpack',
    'createaddition:connector', 'createaddition:electric_motor', 'createaddition:modular_accumulator',
    'createstockbridge:ae_bridge', 'fluxnetworks:basic_flux_storage', 'fluxnetworks:flux_plug', 'fluxnetworks:flux_point',
    'immersiveengineering:connector_lv', 'immersiveengineering:dynamo', 'immersiveengineering:fluid_pump',
    'immersiveengineering:windmill', 'mechanical_botany:mechanical_insolator'}
# Nobody has to be told about these.
OBVIOUS = {'minecraft:' + i for i in (
    'andesite beetroot book bucket carrot chest clay clay_ball coal cobbled_deepslate cobblestone copper_block copper_ingot '
    'crafting_table dirt flower_pot gold_ingot iron_block iron_ingot iron_nugget lava netherrack paper potato red_wool '
    'redstone sand sandstone spruce_planks stick water water_bucket wheat_seeds wooden_shovel').split()} | {'silentgear:template_board'}
# Words in a name that a text may leave out: "certus" is enough for a certus quartz crystal.
VAGUE = set('ball block bucket crystal dust gem ingot item nugget plate raw rod shard sheet'.split())
HELP = 'not working?'
# What the game calls something whose id says it differently.
CALLED = {'arcfurnace': 'arc furnace', 'crudeoil': 'crude oil', 'distillationtower': 'distillation tower',
          'hydrotreater': 'high-pressure refinery unit'}


def name(node):
    """How people call an item, a multiblock or a place."""
    if node[0] == '@':
        return node[1:]
    last = re.split('[:/]', node)[-1]
    return CALLED.get(last.removesuffix('_bucket')) or last.replace('_', ' ')


def goals(quest, data):
    """What a quest asks for, as names that Needs knows."""
    out = set()
    for task in quest.get('tasks', []):
        if task['type'] == 'item':
            out.add(questcheck.item_id(task['item']))
        if task['type'] == 'observation' and questcheck.observed_block(task):
            out.add(questcheck.observed_block(task))
        for criterion in data.advancements.get(task.get('advancement'), {}).get('criteria', {}).values():
            conditions = criterion.get('conditions') or {}
            if 'multiblock' in conditions:
                out.add('+' + conditions['multiblock'])
            elif conditions.get('to') in ('minecraft:the_nether', 'minecraft:the_end'):
                out.add('@the ' + conditions['to'][14:].capitalize())
    return out


class Book:
    """The quests with their texts, and what comes before what."""

    def __init__(self, chapters, lang, data):
        self.lang, self.data = lang, data
        self.chapter = {q['id']: name for name, c in chapters.items() for q in c.get('quests', [])}
        self.quests = {q['id']: q for c in chapters.values() for q in c.get('quests', [])}
        self.goals = {i: goals(q, data) for i, q in self.quests.items()}
        self.text = {i: self.text_of(q) for i, q in self.quests.items()}
        self.before = {}
        for i in self.quests:
            self.walk(i)
        self.teachers = defaultdict(set)
        for i, wanted in self.goals.items():
            for node in wanted:
                self.teachers[node].add(i)
                for place, (_, _, opened_by) in PLACES.items():
                    if node in opened_by:
                        self.teachers['@' + place].add(i)
        self.needs = Needs(data, set().union(*self.goals.values()))

    def title(self, i):
        return f'"{self.lang.get(f"quest.{i}.title", i)}"'.replace('\\&', '&')

    def text_of(self, quest):
        i = quest['id']
        parts = [self.lang.get(f'quest.{i}.{key}') or '' for key in ('title', 'quest_subtitle', 'quest_desc')]
        parts += [self.lang.get(f'task.{t["id"]}.title') or '' for t in quest.get('tasks', [])]
        whole = ' '.join(''.join(words for words, _ in questcheck.parts_of(line))
                         for p in parts for line in questcheck.text_lines(p))
        return re.sub('§.', '', whole).lower()

    def walk(self, i, path=()):
        """All quests that have to be done before this one. After any three of five, only what every three of them share."""
        if i not in self.before:
            direct = [d for d in self.quests[i].get('dependencies', []) if d in self.quests and d not in path]
            roads = [{d} | self.walk(d, (*path, i)) for d in direct]
            free = max(0, len(direct) - questcheck.enough(self.quests[i]))      # how many of them a player can leave out
            self.before[i] = {j for j in set().union(*roads) if sum(j in road for road in roads) > free}
        return self.before[i]

    def needed(self, i):
        """Everything a quest can't be done without, apart from what it asks for."""
        found = [self.needs.of(g) for g in self.goals[i]]
        return set().union(*(f for f in found if f)) - self.goals[i]

    def told(self, node, i):
        """Whether this quest, or one before it, mentions the thing. All its words have to be in one text."""
        if node[0] == '@':
            words = [name(node).lower()]
        else:
            words = name(node).split()
            words = words[-1:] if node.endswith('_relic') else [w for w in words if w not in VAGUE] or words
        return any(all(re.search(r'\b' + re.escape(w), self.text[j]) for w in words) for j in {i} | self.before[i])


def needs_problems(book):
    """Rules 1 and 2: what a quest needs has its own quest before it, or is at least mentioned in time."""
    problems, missing = {}, {}
    for i in sorted(book.quests, key=lambda i: len(book.before[i])):
        late, untold = defaultdict(set), set()
        for node in book.needed(i):
            teachers, is_machine = book.teachers.get(node, set()), node in MACHINES or node[0] in '+@?'
            if teachers & book.before[i]:
                continue
            if node[0] == '?':
                problems.setdefault(i, []).append(f'needs a recipe of the kind {node[1:]}, and questneeds.py doesn\'t know '
                                                  'which machine makes those')
            elif teachers and is_machine:
                late[min(teachers)].add(node)
            elif node not in OBVIOUS and not book.told(node, i):
                if teachers or is_machine or book.needs.is_root(node) or book.needs.many_ways(node):
                    untold.add(node)
        missing[i] = untold.union(*late.values())
        already = set().union(*(missing[j] for j in book.before[i]))
        for teacher, nodes in sorted(late.items()):
            if nodes - already:
                names = ', '.join(sorted(map(name, nodes - already)))
                problems.setdefault(i, []).append(f'needs {names}, so quest {book.title(teacher)} has to come before it')
        if untold - already:
            names = ', '.join(sorted(map(name, untold - already)))
            problems.setdefault(i, []).append(f'needs {names}, but neither it nor a quest before it says so')
    return [f'quest {book.title(i)} {why}' for i, reasons in problems.items() for why in reasons]


ISLAND_PAGE = 'skyseed:grows_on_an_island'


def only_in_ae2(book):
    """Items JEI shows no recipe for: AE2 shows its own machines only in its guide, unless this other mod is there."""
    if 'ae2jeiintegration' in book.data.mods:
        return set()
    kinds = defaultdict(set)
    for name, gives, _ in questcheck.parse_recipes(book.data):
        for item in gives:
            kinds[item].add(book.data.recipes[name].get('type', '').startswith('ae2:'))
    for machines, gives, _ in questcheck.MADE_BY_CODE:
        for item in gives:
            kinds[item].add(any(machine.startswith('ae2:') for machine in machines))
    return {item for item, ae2 in kinds.items() if ae2 == {True}}


def link_problems(book, obtainable):
    """Links that would open nothing, because no recipe or no island gives the item, or because the mod has no such page."""
    problems, grown, hidden = [], book.needs.grown(), only_in_ae2(book)
    for i in book.quests:
        for line in book.lang.get(f'quest.{i}.quest_desc') or []:
            for _, click in questcheck.parts_of(line):
                link, page = questcheck.recipe_link(click), questcheck.guide_page(click)
                if page and page not in book.data.guide_pages:
                    problems.append(f'quest {book.title(i)}: a link goes to {page}, and no guide in the pack has that page')
                if link and link['id'] not in obtainable:
                    problems.append(f'quest {book.title(i)}: a link shows {link["id"]}, which can\'t be obtained')
                elif link and link.get('recipe_type') == ISLAND_PAGE and link['id'] not in grown:
                    problems.append(f'quest {book.title(i)}: a link asks where {link["id"]} grows, and it grows nowhere')
                elif link and not link.get('recipe_type') and link['id'] in hidden:
                    problems.append(f'quest {book.title(i)}: JEI shows no recipe for {link["id"]} '
                                    'without the mod AE2 JEI Integration')
    return problems


def highlighted(line):
    """The words in colour in a line of text."""
    if questcheck.parts_of(line)[0][0] == line:
        return re.findall(r'§e(.*?)§r', line)
    found = json.loads(line)
    return [p.get('text', '') for p in (found if isinstance(found, list) else [found])
            if isinstance(p, dict) and p.get('color') == 'yellow']


def word_problems(book, obtainable):
    """Things a text shows in colour that nobody can get."""
    data, problems = book.data, []
    formed = {re.sub(r'.*/|_', '', name) for name in data.multiblocks}      # machines you build out of blocks and never hold
    def nobody_gets(words):
        found = {n for w in (words, words.removesuffix('s'), re.sub('ies$', 'y', words), words.removesuffix('es'))
                 for n in data.names.get(w, ()) if n[1].split(':')[0] in data.mods}
        held = [i for what, i in found if what == 'item' or i in book.needs.drops(i)]       # not something you can only look at
        return held and not any(i in obtainable or i.split(':')[1].replace('_', '') in formed for _, i in found)
    for i in book.quests:
        for line in book.lang.get(f'quest.{i}.quest_desc') or []:
            problems += [f'quest {book.title(i)} talks about {words}, and nobody can get that' for words in highlighted(line)
                         if nobody_gets(words.strip(' .,:-').lower())]
    return problems


def check(chapters, lang, data, blocked=(), later=None):
    """Returns (problems, what every quest needs as text)."""
    book, later = Book(chapters, lang, data), later or {}
    problems = needs_problems(book)
    problems += [f'quest {book.title(i)}: questneeds.py finds no way to get {name(g)}' for i in book.quests if i not in blocked
                 for g in sorted(book.goals[i]) if g[0] != '@' and not book.needs.of(g)]
    obtainable = questcheck.Obtainable(data)
    problems += link_problems(book, obtainable) + word_problems(book, obtainable)
    problems += [f'quest {book.title(i)} has no text' for i in book.quests if not lang.get(f'quest.{i}.quest_desc')]
    found = {'same': {}, 'help': {}}
    for i in book.quests:
        twin = next((j for j in book.quests if j != i and book.goals[i] and book.goals[i] == book.goals[j]), None)
        if twin:
            found['same'][i] = f'quest {book.title(i)} asks for the same thing as {book.title(twin)}'
        machine = any(g in (MACHINES | ALSO_MACHINES) - SIMPLE or g[0] == '+' for g in book.goals[i])
        if machine and HELP not in book.text[i]:
            found['help'][i] = f'quest {book.title(i)} is about a machine, but has no "Not working?"'
    for rule, quests in found.items():
        parked = {line.split()[0] for line in later.get(rule, [])}
        problems += [why for i, why in quests.items() if i not in parked]
        problems += [f'pack.json: questsLater.{rule} still lists {book.title(i) if i in book.quests else i}, which is fine now'
                     for i in sorted(parked - set(quests))]
    return problems, needs_text(book)


# ---------- what every quest needs, for people ----------
HEADING = '''\
What you can't do without for each quest, whichever way you make things. Written by pack.py; don't edit it.
Something changed here after a mod update? Then a recipe changed: read the text of that quest again.
'''


def short(node):
    return node.removeprefix('minecraft:') if node[0] not in '+@?#' else name(node)


def needs_text(book):
    lines = [HEADING]
    for i, quest in book.quests.items():
        needed = book.needed(i)
        if not needed:
            continue
        places = {n for n in needed if n[0] == '@'}
        machines = {n for n in needed if n in MACHINES or n[0] in '+?'}
        finds = {n for n in needed - places - machines if book.needs.is_root(n)}
        lines.append(f'\n{i} {book.title(i)[1:-1]} ({book.chapter[i]})\n')
        for label, nodes in (('go to', places), ('machines', machines), ('find', finds),
                             ('make', needed - places - machines - finds)):
            if nodes:
                lines.append(f'  {label + ":":<10}{", ".join(sorted(map(short, nodes)))}\n')
    return ''.join(lines)


def changes(old, new):
    """What quests need now that they didn't need before, and the other way round."""
    def read(text):
        out = {}
        for part in text.split('\n\n')[1:]:
            title, *lines = part.strip().split('\n')
            out[title.split()[0]] = (title.split(' ', 1)[1], {n for line in lines for n in line[12:].split(', ')})
        return out
    old, new, lines = read(old), read(new), []
    for i in old.keys() & new.keys():
        more, less = new[i][1] - old[i][1], old[i][1] - new[i][1]
        if more or less:
            parts = [f'{what} {", ".join(sorted(items))}'
                     for what, items in (('now needs', more), ('no longer needs', less)) if items]
            lines.append(f'{new[i][0]}: {"; ".join(parts)}')
    return sorted(lines)
