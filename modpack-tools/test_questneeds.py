"""Tests for the rules of the quest book: python -m unittest discover -s modpack-tools"""
import json
import tempfile
import unittest
import zipfile
from pathlib import Path

import jars
import questcheck
import questneeds
import snbt

HELP = ' §eNot working?§r Turn it on.'


def crafted(result, *ingredients, kind='minecraft:crafting_shapeless', **more):
    return {'type': kind, 'ingredients': [{'item': i} for i in ingredients], 'result': {'id': result}, **more}


class NeedsTest(unittest.TestCase):
    """A small mod: ore, which grows on islands, is pressed into plates, and plates and rods make a robot."""

    def setUp(self):
        self.recipes = {
            'press': crafted('create:mechanical_press', 'minecraft:iron_ingot'),
            'plate': crafted('toys:plate', 'toys:ore', kind='create:pressing'),
            'rod': crafted('toys:rod', 'minecraft:blaze_rod'),
            'robot': crafted('toys:robot', 'toys:plate', 'toys:rod')}
        self.grows, self.multiblocks, self.advancements = {'theme/rocky': ['toys:ore', 'minecraft:iron_ore']}, {}, {}
        self.quests, self.lang, self.tags, self.guide = {}, {}, {}, []
        self.features, self.loot, self.names, self.items, self.world = {}, {}, [], [], set()
        self.quest('ore', 'toys:ore', 'Mine it on a Rocky island.')
        self.quest('press', 'create:mechanical_press', 'It presses ore.' + HELP, 'ore')
        self.quest('nether', 'minecraft:quartz', 'Go to the Nether.')
        self.quest('robot', 'toys:robot', 'A plate and a blaze rod.', 'press', 'nether')

    def quest(self, name, item, text, *after):
        self.quests[name] = {'id': name, 'dependencies': list(after), 'tasks': [
            {'id': 't' + name, 'type': 'item', 'item': {'id': item}} if ':' in item else
            {'id': 't' + name, 'type': 'advancement', 'advancement': 'toys:' + item}]}
        self.lang |= {f'quest.{name}.title': name.capitalize(), f'quest.{name}.quest_desc': [text]}

    def data(self):
        files = [('toys', 'recipe', name, recipe) for name, recipe in self.recipes.items()]
        files += [('toys', 'advancement', name, {'criteria': {'x': {'conditions': c}}}) for name, c in self.advancements.items()]
        files += [('toys', 'multiblock', name, blocks) for name, blocks in self.multiblocks.items()]
        files += [('c', 'tags', 'item/' + name, {'values': ids}) for name, ids in self.tags.items()]
        files += [('skyseed', 'skyseed', name, {'blocks': ids}) for name, ids in self.grows.items()]
        files += [('toys', 'guide', page, None) for page in self.guide]
        files += [('toys', 'feature', name, content) for name, content in self.features.items()] + [('toys', 'names', '', self.names)]
        files += [('toys', 'items', '', self.items)]
        files += [(block.split(':')[0], 'loot_table', 'blocks/' + block.split(':')[1], {'entries': [{'type': 'minecraft:item', 'name': i} for i in ids]})
                  for block, ids in self.loot.items()]
        with tempfile.TemporaryDirectory() as empty:
            return questcheck.PackData(Path(empty), [jars.Jar('toys.jar', {'toys': '1'}, data=files, world=self.world)], jars.Jar('minecraft.jar'))

    def problems(self, later=None):
        return questneeds.check({'start': {'quests': list(self.quests.values())}}, self.lang, self.data(), later=later)[0]

    def needs(self, item):
        return questneeds.Needs(self.data(), {item}).of(item)

    # ---------- what an item needs ----------
    def test_needs_go_all_the_way_down(self):
        self.assertEqual(self.needs('toys:robot'), {
            'toys:robot', 'toys:plate', 'toys:ore', 'toys:rod', 'create:mechanical_press', 'minecraft:iron_ingot',
            'minecraft:blaze_rod', '@the Nether'})

    def test_only_what_every_way_has_in_common_counts(self):
        self.recipes['rod2'] = crafted('toys:rod', 'minecraft:iron_ingot', 'minecraft:stick')
        self.assertNotIn('minecraft:blaze_rod', self.needs('toys:robot'))
        self.recipes['rod']['ingredients'].append({'item': 'minecraft:stick'})
        self.assertIn('minecraft:stick', self.needs('toys:robot'))

    def test_a_recipe_that_waits_for_a_tag_counts_when_the_tag_has_something(self):
        self.recipes['rod']['neoforge:conditions'] = [{'type': 'neoforge:not', 'value': {'type': 'neoforge:tag_empty', 'tag': 'c:ingots/tin'}}]
        self.assertNotIn('toys:rod', questcheck.Obtainable(self.data()))
        self.tags = {'ingots/tin': ['minecraft:iron_ingot']}
        self.assertIn('toys:rod', questcheck.Obtainable(self.data()))

    def test_a_choice_of_ingredients_is_no_need(self):
        self.recipes['rod']['ingredients'] = [[{'item': 'minecraft:blaze_rod'}, {'item': 'minecraft:stick'}]]
        self.assertFalse({'minecraft:blaze_rod', 'minecraft:stick', '@the Nether'} & self.needs('toys:robot'))

    def test_the_same_metal_from_two_mods_is_a_need(self):
        self.recipes['rod']['ingredients'] = [{'tag': 'c:ingots/tin'}]
        self.recipes |= {'tin1': crafted('toys:tin', 'minecraft:dirt'), 'tin2': crafted('cans:tin', 'minecraft:sand')}
        self.tags = {'ingots/tin': ['toys:tin', 'cans:tin']}
        self.assertIn('#c:ingots/tin', self.needs('toys:robot'))
        self.assertEqual(self.problems(), ['quest "Robot" needs tin, but neither it nor a quest before it says so'])

    def test_a_roundabout_way_does_not_count(self):
        self.recipes['old'] = crafted('toys:plate', 'minecraft:dirt', kind='immersiveengineering:cloche')
        self.assertIn('toys:ore', self.needs('toys:robot'))

    def test_going_round_in_circles_makes_nothing(self):
        self.recipes = {'a': crafted('toys:a', 'toys:b'), 'b': crafted('toys:b', 'toys:a')}
        self.assertIsNone(self.needs('toys:a'))

    def test_heat_and_multiblocks_are_machines(self):
        self.recipes['hot'] = crafted('toys:hot', 'toys:ore', kind='create:mixing', heat_requirement='heated')
        self.recipes |= {name: crafted(f'create:{name}', 'minecraft:stone')
                         for name in ('basin', 'mechanical_mixer', 'empty_blaze_burner')}
        self.assertLessEqual({'create:basin', 'create:mechanical_mixer', 'create:blaze_burner', '@the Nether'},
                             self.needs('toys:hot'))
        self.multiblocks['multiblocks/oven'] = ['toys:plate']
        self.assertIn('toys:ore', self.needs('+toys:multiblocks/oven'))

    def test_an_ore_from_the_nether_needs_the_nether(self):
        self.grows = {'theme/nether_soul': ['toys:ore']}
        self.assertIn('@the Nether', self.needs('toys:plate'))
        self.grows['theme/rocky'] = ['toys:ore']
        self.assertNotIn('@the Nether', self.needs('toys:plate'))

    # ---------- the rules ----------
    def test_a_good_book_has_no_problems(self):
        self.assertEqual(self.problems(), [])

    def test_a_machine_with_a_quest_comes_first(self):
        self.quests['robot']['dependencies'] = ['nether', 'ore']
        self.assertEqual(self.problems(), [
            'quest "Robot" needs mechanical press, so quest "Press" has to come before it'])

    def test_a_place_with_a_quest_comes_first(self):
        self.advancements['to_nether'] = {'to': 'minecraft:the_nether'}
        self.quest('nether', 'to_nether', 'Go to the Nether.')
        self.assertEqual(self.problems(), [])
        self.quests['robot']['dependencies'] = ['press']
        self.assertEqual(self.problems(), ['quest "Robot" needs the Nether, so quest "Nether" has to come before it'])

    def test_looking_at_a_machine_is_a_step_too(self):
        look = {'id': 'look task', 'type': 'observation', 'observation_type': 'block_state',
                'to_observe': 'toys:robot[awake=true]'}
        data = self.data()
        why = lambda: questcheck.task_problem(look, data, questcheck.Obtainable(data))
        self.assertEqual(why(), '')
        look['to_observe'] = 'toys:nowhere[awake=true]'
        self.assertEqual(why(), 'toys:nowhere can\'t be obtained, so nobody can look at it')
        look |= {'to_observe': 'minecraft:pig', 'observation_type': 'entity_type'}
        self.assertEqual(why(), 'the checker can\'t say how to look at minecraft:pig (entity_type)')
        look |= {'to_observe': 'create:mechanical_press[facing=north]', 'observation_type': 'block_state'}
        self.quests['ore']['tasks'] = [look]
        self.assertIn('quest "Ore" is about a machine, but has no "Not working?"', self.problems())

    def test_what_is_not_obvious_has_to_be_told_in_time(self):
        self.lang['quest.robot.quest_desc'] = ['A plate and a rod.']
        self.assertEqual(self.problems(), ['quest "Robot" needs blaze rod, but neither it nor a quest before it says so'])
        self.lang['quest.nether.quest_desc'] = ['The Nether has §eblaze§r rods.']       # "rod" may be left out, but "blaze" may not
        self.assertEqual(self.problems(), [])
        self.lang['quest.nether.quest_desc'] = ['The Nether is ablaze.']
        self.assertEqual(len(self.problems()), 1)

    def test_a_gap_is_reported_once(self):
        self.lang['quest.robot.quest_desc'] = ['A plate and a rod.']
        self.recipes['army'] = crafted('toys:army', 'toys:robot')
        self.quest('army', 'toys:army', 'More of them.', 'robot')
        self.assertEqual(len(self.problems()), 1)

    def test_a_metal_with_several_ores_has_to_be_told_too(self):
        self.recipes['rod'] = crafted('toys:rod', 'toys:tin')
        self.recipes |= {'tin1': crafted('toys:tin', 'toys:tin_ore'), 'tin2': crafted('toys:tin', 'toys:raw_tin')}
        self.grows['theme/rocky'] += ['toys:tin_ore', 'toys:raw_tin']
        self.assertEqual(self.problems(), ['quest "Robot" needs tin, but neither it nor a quest before it says so'])

    def test_a_machine_the_check_does_not_know(self):
        self.recipes['rod'] = crafted('toys:rod', 'minecraft:blaze_rod', kind='toys:zapping')
        self.assertEqual(self.problems(), ['quest "Robot" needs a recipe of the kind toys:zapping, and questneeds.py '
                                           'doesn\'t know which machine makes those'])
        del self.recipes['rod']
        self.assertEqual(self.problems(), ['quest "Robot": questneeds.py finds no way to get robot'])

    def test_a_quest_has_a_text(self):
        self.lang['quest.ore.quest_desc'] = []
        self.assertEqual(self.problems(), ['quest "Ore" has no text'])

    def test_a_coloured_word_is_something_you_can_get(self):
        self.names = [('soul jar', 'item', 'toys:jar'), ('jar rack', 'block', 'toys:rack'), ('oil', 'block', 'toys:oil'),
                      ('big oven', 'block', 'toys:big_oven'), ('plate', 'item', 'toys:plate')]
        self.loot = {'toys:rack': ['toys:rack'], 'toys:oil': ['minecraft:air'], 'toys:big_oven': ['toys:big_oven']}
        self.multiblocks['multiblocks/bigoven'] = ['toys:plate']
        for words, wrong in (('Soul Jars', True), ('Jar Rack', True), ('Oil', False), ('Big Oven', False), ('Plates', False), ('Look out', False)):
            for line in (f'Take §e{words}§r.', json.dumps(['Take ', {'text': words, 'color': 'yellow'}, '.'])):
                self.lang['quest.ore.quest_desc'] = [line]
                self.assertEqual(self.problems(), [f'quest "Ore" talks about {words}, and nobody can get that'] if wrong else [])
        self.lang['quest.ore.quest_desc'] = ['Take a soul jar.']
        self.assertEqual(self.problems(), [])

    def test_a_block_that_only_an_ordinary_world_has(self):
        why = lambda known=None, left_out=None: questcheck.nowhere_problems(data := self.data(), questcheck.Obtainable(data), known, left_out)
        nobody = lambda block: (f'nobody can get toys:{block}: its mod only puts it in an ordinary world, and none of our islands has it. '
                                'Give it an island, or list it under nowhereYet or leftOut in pack.json')
        self.features = {'vein': {'config': {'targets': [{'state': {'Name': 'toys:rare_ore'}}, {'state': {'Name': 'toys:ore'}}]}},
                         'bush': {'config': {'to_place': {'type': 'simple', 'state': {'Name': 'toys:twig'}}}}}
        self.loot = {'toys:rare_ore': ['toys:rare'], 'toys:ore': ['toys:ore']}        # a twig gives nothing
        self.assertEqual(why(), [])             # this mod changes no world
        self.world = {'toys'}
        self.assertEqual(why(), [nobody('rare_ore')])
        self.assertEqual(why({'toys': ['rare_ore']}), [])
        self.assertEqual(why(None, {'toys': {'rare_ore': 'switched off'}}), [])
        self.recipes['rare'] = crafted('toys:rare', 'toys:ore')
        self.assertEqual(why({'toys': ['rare_ore']}), ['pack.json: nowhereYet still lists toys:rare_ore, which is fine now'])
        self.assertEqual(why(None, {'toys': {'rare_ore': 'rare'}}), ['pack.json: leftOut still lists toys:rare_ore, which is fine now'])
        self.loot['toys:rare_ore'].append('toys:rare_ore')      # with silk touch you would get the block itself, and nobody can
        self.assertEqual(why(), [nobody('rare_ore')])
        self.loot['toys:rare_ore'].pop()
        del self.recipes['rare']
        self.features['patch'] = {'feature': 'toys:vein'}
        self.grows['theme/rocky'].append('toys:patch')      # an island that has the whole patch has what is in it
        self.assertEqual(why(), [])
        self.assertIn('toys:rare', questneeds.Needs(self.data()).grown())

    def test_a_block_that_a_mod_places_in_code(self):
        def why():
            data = self.data()
            return [p.split(':')[1] for p in questcheck.nowhere_problems(data, questcheck.Obtainable(data), None)]
        self.world = {'toys'}
        names = ('moss', 'creative_moss', 'stripped_moss', 'carved_moss', 'moss_farmland', 'moss_slab', 'stem')
        self.loot = {f'toys:{i}': [f'toys:{i}'] for i in names}
        self.items = [i for i in names if i != 'stem']      # nobody can hold a stem
        self.recipes['moss_slab'] = crafted('toys:moss_slab', 'toys:moss')
        self.assertEqual(why(), ['moss'])       # the slab comes along with the moss
        self.recipes['more_moss'] = crafted('toys:moss', 'toys:moss', 'minecraft:water_bucket')
        self.assertEqual(why(), ['moss'])       # a recipe that needs the moss itself is no way to get the first
        self.grows['theme/rocky'].append('toys:moss')
        self.assertEqual(why(), [])

    def test_a_mod_that_changes_the_world(self):
        def world(**files):
            with tempfile.TemporaryDirectory() as folder:
                path = Path(folder) / 'mod.jar'
                with zipfile.ZipFile(path, 'w') as z:
                    z.writestr('META-INF/neoforge.mods.toml', '[[mods]]\nmodId="toys"\nversion="1"\n')
                    z.writestr('assets/toys/models/item/moss.json', '{}')
                    for name, content in files.items():
                        z.writestr(name.replace('__', '/').replace('_json', '.json').replace('_class', '.class'), content)
                jar = jars.read_jar(path, '1.21.1')
            self.assertIn(('toys', 'items', '', ['moss']), jar.data)
            return jar.world
        self.assertEqual(world(), set())
        self.assertEqual(world(data__toys__structure__gametest__room_nbt=b''), set())
        self.assertEqual(world(data__toys__structure__house_nbt=b''), {'toys'})
        self.assertEqual(world(data__toys__worldgen__placed_feature__vein_json='{}'), {'toys'})
        self.assertEqual(world(Toys_class=b'net/minecraft/world/level/Level'), set())
        self.assertEqual(world(Toys_class=b'..net/minecraft/world/level/levelgen/feature/Feature..'), {'toys'})

    def test_a_question_has_no_steps(self):
        check = lambda: questcheck.structure_problems({'start': {'id': 'start', 'quests': list(self.quests.values())}}, self.lang)
        self.quests['ore']['tasks'] = []
        self.assertEqual(check(), ['quest ore has no tasks'])       # "Press" waits for it
        self.quests['press']['dependencies'] = []
        self.assertIn('add disable_toast', *check())
        self.quests['ore']['disable_toast'] = True
        self.assertEqual(check(), [])
        self.quests['ore']['rewards'] = [{'id': 'r', 'type': 'item', 'item': {'id': 'toys:plate'}}]
        self.assertEqual(check(), ['quest ore has no tasks'])

    def test_a_chapter_with_only_questions(self):
        page = {'id': 'ore', 'tasks': [], 'disable_toast': True}
        chapter = {'id': 'start', 'quests': [page]}
        check = lambda: questcheck.structure_problems({'start': chapter}, {'quest.ore.title': 'Where is the ore?'})
        self.assertEqual(check(), ['chapter start has only quests without tasks; add disable_toast: true'])
        chapter['disable_toast'] = True
        self.assertEqual(check(), [])

    def test_two_waystones(self):
        count = {'id': 'count', 'type': 'stat', 'stat': 'waystones:waystone_activated', 'value': 2}
        why = lambda: questcheck.task_problem(count, data := self.data(), questcheck.Obtainable(data))
        self.assertEqual(why(), 'waystones:waystone can\'t be obtained')
        self.recipes['waystone'] = crafted('waystones:waystone', 'minecraft:stone')
        self.assertEqual(why(), '')

    def test_oil_comes_out_of_a_squeezer(self):
        self.recipes['oil'] = {'type': 'immersiveengineering:squeezer', 'fluid': {'id': 'toys:oil', 'amount': 80}, 'input': {'item': 'toys:ore'}}
        self.recipes['drink'] = {'type': 'toys:pour', 'fluid': {'id': 'toys:oil'}, 'result': {'id': 'toys:drink'}}
        self.assertIn('+immersiveengineering:multiblocks/squeezer', questneeds.STATIONS['immersiveengineering:squeezer'])
        obtainable = questcheck.Obtainable(self.data())
        self.assertTrue('toys:oil' in obtainable and 'toys:drink' in obtainable)
        del self.recipes['oil']
        self.assertNotIn('toys:drink', questcheck.Obtainable(self.data()))

    # ---------- links ----------
    def link(self, action, value, words='Look'):
        click = {'text': words, 'clickEvent': {'action': action, 'value': value}}
        self.lang['quest.ore.quest_desc'] = ['Mine it.', json.dumps(['', click, ' and go on.'])]
        chapters = {'start': {'id': 'c', 'quests': [{'id': 'ore', 'tasks': [], 'rewards': []}]}}
        return [p.partition(': ')[2] for p in questcheck.structure_problems(chapters, self.lang) if ' link' in p]

    def test_a_link_goes_somewhere(self):
        self.assertEqual(self.link('change_page', 'ore'), [])
        self.assertEqual(self.link('change_page', 'gone'), ['a link goes to gone, which does not exist'])
        self.assertEqual(self.link('run_command', '/ponder create:water_wheel'), [])
        self.assertEqual(self.link('run_command', '/kill'), ['the checker does not know the link run_command /kill'])
        self.assertEqual(self.link('open_url', 'recipe:type=item'), ['a link has no item: recipe:type=item'])

    def test_a_link_to_the_almanac_opens_a_page(self):
        page = 'docs:patchouli,skyseed:guide,skyseed:'
        self.assertEqual(self.link('open_url', page + 'introduction'), [])
        self.assertEqual(self.link('open_url', page + 'gone'), ['a link goes to a page that the Almanac does not have: gone'])
        self.assertEqual(self.link('open_url', page + 'bastion_island'),
                         ['a link goes to bastion_island in the Almanac, which is locked at first'])

    def test_a_link_to_the_guide_of_another_mod_opens_a_page(self):
        page = 'docs:guideme,ae2:guide,'
        self.assertEqual(self.link('open_url', page + 'nothing here'), [f'a link has no page: {page}nothing here'])
        self.guide = ['charger.md']
        self.assertEqual(self.link('open_url', page + 'toys:charger.md'), [])
        self.assertEqual(self.problems(), [])
        self.link('open_url', page + 'toys:gone.md')
        self.assertEqual(self.problems(), ['quest "Ore": a link goes to toys:gone.md, and no guide in the pack has that page'])

    def test_a_broken_line_with_links_is_found(self):
        self.lang['quest.ore.quest_desc'] = ['["", {"text": "Look"]']
        found = questcheck.structure_problems({'start': {'id': 'c', 'quests': [{'id': 'ore'}]}}, self.lang)
        self.assertTrue(any(p.startswith('quest.ore.quest_desc: a line with links in it is broken') for p in found), found)

    def test_a_link_to_jei_shows_something(self):
        island = '&type=item&recipe_type=skyseed:grows_on_an_island'
        self.link('open_url', 'recipe:id=toys:ore' + island)
        self.assertEqual(self.problems(), [])
        self.link('open_url', 'recipe:id=toys:plate' + island)
        self.assertEqual(self.problems(), ['quest "Ore": a link asks where toys:plate grows, and it grows nowhere'])
        self.link('open_url', 'recipe:id=minecraft:amethyst_shard' + island)
        self.assertEqual(len(self.problems()), 1)
        self.grows['theme/rocky'].append('minecraft:budding_amethyst')
        self.assertEqual(self.problems(), [])
        self.link('open_url', 'recipe:id=toys:gone&type=item')
        self.assertEqual(self.problems(), ['quest "Ore": a link shows toys:gone, which can\'t be obtained'])

    def test_jei_does_not_show_the_machines_of_ae2(self):
        self.recipes['chip'] = crafted('toys:chip', 'toys:ore', kind='ae2:inscriber')
        self.link('open_url', 'recipe:id=toys:chip&type=item')
        self.assertEqual(self.problems(), ['quest "Ore": JEI shows no recipe for toys:chip without the mod AE2 JEI Integration'])
        self.recipes['chip by hand'] = crafted('toys:chip', 'toys:ore')
        self.assertEqual(self.problems(), [])

    def test_only_the_words_of_a_link_count_as_told(self):
        self.lang['quest.robot.quest_desc'] = [json.dumps(['A plate and a ', {'text': 'rod', 'clickEvent': {
            'action': 'open_url', 'value': 'recipe:id=minecraft:blaze_rod&type=item'}}])]
        self.assertEqual(self.problems(), ['quest "Robot" needs blaze rod, but neither it nor a quest before it says so'])

    def test_no_two_quests_ask_for_the_same_thing(self):
        self.quest('again', 'toys:ore', 'Once more.')
        found = ['quest "Ore" asks for the same thing as "Again"', 'quest "Again" asks for the same thing as "Ore"']
        self.assertEqual(self.problems(), found)
        self.assertEqual(self.problems({'same': ['ore Ore (one quest in batch 4)']}), found[1:])

    def test_a_machine_has_a_not_working(self):
        self.lang['quest.press.quest_desc'] = ['It presses ore.']
        self.assertEqual(self.problems(), ['quest "Press" is about a machine, but has no "Not working?"'])
        self.assertEqual(self.problems({'help': ['press Press (batch 3)']}), [])

    def test_an_exception_goes_when_it_is_solved(self):
        self.assertEqual(self.problems({'help': ['press Press (batch 3)', 'gone Gone (batch 3)']}), [
            'pack.json: questsLater.help still lists gone, which is fine now',
            'pack.json: questsLater.help still lists "Press", which is fine now'])

    def test_a_recipe_inside_another_one_counts(self):
        self.recipes['map'] = {'type': 'immersiveengineering:no_container_item', 'baseRecipe': crafted('toys:map', 'toys:plate')}
        self.assertEqual(self.needs('toys:map') - self.needs('toys:plate'), {'toys:map'})

    def goal(self, how_many, *after):
        self.quests['goal'] = snbt.loads('{ id: "goal", dependencies: %s, min_required_dependencies: %d, tasks: [{ id: "tgoal", '
                                         'type: "stat", stat: "minecraft:play_time", value: 1 }] }' % (json.dumps(after), how_many))
        self.lang |= {'quest.goal.title': 'Goal', 'quest.goal.quest_desc': ['Any of them.']}

    def test_after_some_of_the_quests_only_what_they_share_is_done(self):
        self.quest('plate', 'toys:plate', 'Press it.', 'press')
        self.goal(1, 'plate', 'nether')
        self.quest('late', 'toys:robot', 'A plate and a rod.', 'goal')
        del self.quests['robot'], self.lang['quest.robot.title'], self.lang['quest.robot.quest_desc']
        self.assertEqual(self.problems(), [
            'quest "Late" needs mechanical press, so quest "Press" has to come before it',
            'quest "Late" needs blaze rod, ore, the Nether, but neither it nor a quest before it says so'])
        self.quests['goal']['min_required_dependencies'] = '2'
        self.assertEqual(self.problems(), ['quest "Late" needs blaze rod, but neither it nor a quest before it says so'])

    def test_a_goal_can_leave_out_a_quest_that_nobody_can_finish(self):
        check = lambda: questcheck.check({'start': {'id': 'start', 'quests': list(self.quests.values())}}, self.lang, self.data())[0]
        self.quests, self.lang = {}, {}
        self.quest('ore', 'toys:ore', 'Mine it.')
        self.quest('nether', 'minecraft:quartz', 'Go to the Nether.')
        self.quest('never', 'toys:unknown', 'It is not there.')
        self.goal(2, 'ore', 'nether', 'never')
        never = 'quest "Never" can\'t be finished: toys:unknown can\'t be obtained'
        self.assertEqual(check(), [never])
        self.quests['goal']['min_required_dependencies'] = '3'
        self.assertEqual(check(), [never, 'quest "Goal" can\'t be finished: comes after quest "Never"'])
        self.quests['goal']['min_required_dependencies'] = '4'
        self.assertIn('quest goal waits for more quests than it has lines to', check())
        self.quests['goal']['tasks'][0]['stat'] = 'minecraft:jump'
        self.assertIn('quest "Goal" can\'t be finished: the checker does not know the task type stat', check())

    def test_a_loose_and_needs_a_backslash(self):
        self.lang['quest.ore.title'] = 'Ore & Dust'
        check = lambda: questcheck.structure_problems({'start': {'id': 'start', 'quests': list(self.quests.values())}}, self.lang)
        self.assertIn('quest.ore.title: write \\& for a loose &, or the game shows an error instead of the text', check())
        self.lang['quest.ore.title'] = 'Ore \\& Dust'
        self.assertEqual(check(), [])

    # ---------- the list for people ----------
    def test_says_what_changed(self):
        text = lambda: questneeds.check({'start': {'quests': list(self.quests.values())}}, self.lang, self.data())[1]
        old = text()
        self.assertIn('robot Robot (start)\n  go to:    the Nether\n  machines: create:mechanical_press\n'
                      '  find:     blaze_rod, iron_ingot, toys:ore\n  make:     toys:plate, toys:rod\n', old)
        self.assertEqual(questneeds.changes(old, text()), [])
        self.recipes['rod'] = crafted('toys:rod', 'minecraft:quartz')
        self.assertEqual(questneeds.changes(old, text()), ['Robot (start): now needs quartz; no longer needs blaze_rod'])


if __name__ == '__main__':
    unittest.main()
