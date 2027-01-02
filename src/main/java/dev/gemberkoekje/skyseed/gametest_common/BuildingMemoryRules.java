package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.BuildingMemory;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** What a world remembers of its rare buildings, so that the same one doesn't come twice in a row. */
public final class BuildingMemoryRules {
    /** Kinds of islands with rare buildings, and a biome where each of them has some. */
    private static final Map<String, String> ISLANDS = Map.of("forest", "forest", "meadow", "plains", "rocky", "windswept_hills",
            "desert", "desert", "badlands", "badlands", "frozen", "snowy_plains", "lush", "swamp", "aquatic", "ocean");
    /** The setting with which every island gets a building. */
    private static final float ALWAYS = 20f;

    private BuildingMemoryRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("the_same_building_never_comes_twice_in_a_row", BuildingMemoryRules::theSameBuildingNeverComesTwiceInARow);
        tests.put("a_building_gets_its_chance_back", BuildingMemoryRules::aBuildingGetsItsChanceBack);
        tests.put("no_normal_island_has_a_very_strong_enemy", BuildingMemoryRules::noNormalIslandHasAVeryStrongEnemy);
        tests.put("huge_islands_get_big_buildings", BuildingMemoryRules::hugeIslandsGetBigBuildings);
        tests.put("a_small_building_on_a_huge_island_has_company", BuildingMemoryRules::aSmallBuildingOnAHugeIslandHasCompany);
        tests.put("the_world_remembers_its_buildings", BuildingMemoryRules::theWorldRemembersItsBuildings);
        tests.put("a_building_chosen_from_memory_survives_a_crash", BuildingMemoryRules::aBuildingChosenFromMemorySurvivesACrash);
        return tests;
    }

    public static void theSameBuildingNeverComesTwiceInARow(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<String> islands = ISLANDS.keySet().stream().sorted().toList();
        final BlockPos center = WorldRules.farAway(helper, 43);
        final RandomSource dice = RandomSource.create(7);
        final Map<String, Integer> count = new TreeMap<>();
        BuildingMemory memory = BuildingMemory.EMPTY;
        String last = "";
        int repeats = 0;
        final Set<String> can = islands.stream().flatMap(island -> kinds(level, island).stream()).collect(Collectors.toSet());
        // With many mods some buildings are so rare that it takes long before all of them have come.
        for (int n = 0; n < 400 || n < 3000 && !count.keySet().equals(can); n++) {
            final String island = islands.get(dice.nextInt(islands.size()));
            final IslandPlan plan = plan(level, island, center, n, ALWAYS, memory);
            helper.assertTrue(plan.building().isPresent(), "a " + island + " island without a building, throw " + n);
            final Id came = plan.building().get();
            final String kind = BuildingMemory.kind(came);
            helper.assertTrue(!kind.equals(last) || kinds(level, island).equals(Set.of(kind)), "throw " + n + " brought " + came
                    + " again, and a " + island + " island can have " + kinds(level, island));
            final String before = last;
            final IslandPlan forgetful = plan(level, island, center, n, ALWAYS, BuildingMemory.EMPTY);
            repeats += forgetful.building().filter(b -> BuildingMemory.kind(b).equals(before)).isPresent() ? 1 : 0;
            memory = memory.after(came);
            count.merge(kind, 1, Integer::sum);
            last = kind;
        }
        Skyseed.LOGGER.info("[skyseed] {} islands brought the buildings {}", memory.buildings(), count);
        helper.assertTrue(repeats > 0, "the test needs throws that would bring the same building again");
        helper.assertTrue(count.keySet().equals(can), "of " + can + " only these came: " + count);

        // Whether a building comes doesn't depend on what came before.
        for (int n = 0; n < 300; n++) {
            final String island = islands.get(n % islands.size());
            helper.assertTrue(plan(level, island, center, n, 1f, memory).building().isPresent()
                    == plan(level, island, center, n, 1f, BuildingMemory.EMPTY).building().isPresent(),
                    "the memory changed how often a building comes on a " + island + " island");
        }
        helper.succeed();
    }

    public static void aBuildingGetsItsChanceBack(GameTestHelper helper) {
        final Id small = Id.of("skyseed:distillery/distillery");
        final Id large = Id.of("skyseed:distillery/grand");
        final Id other = Id.of("skyseed:fossil_dig/dig");
        final Id elsewhere = Id.of("minecraft:distillery/grand");
        helper.assertTrue(BuildingMemory.EMPTY.rested(small) == 1f, "a new world should know no building");
        BuildingMemory memory = BuildingMemory.EMPTY.after(small);
        helper.assertTrue(memory.rested(small) == 0f && memory.rested(large) == 0f, "the large one is the same building as the small one");
        helper.assertTrue(memory.rested(other) == 1f && memory.rested(elsewhere) == 1f, "another building should keep its chance");
        float before = 0f;
        for (int n = 1; n <= BuildingMemory.REST; n++) {
            memory = memory.after(other);
            helper.assertTrue(memory.rested(large) > before, "after " + n + " others it has no more chance than before");
            before = memory.rested(large);
        }
        helper.assertTrue(before == 1f && memory.after(other).rested(large) == 1f, "after " + BuildingMemory.REST + " others it should be back");

        // The weights of a real island, where the small one weighs more than the large one.
        final IslandTheme badlands = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:huge_badlands"));
        final List<RareStructure> all = badlands.rareStructures();
        final float[] always = BuildingMemory.EMPTY.weights(all, RareStructure::weight);
        final float[] now = BuildingMemory.EMPTY.after(large).weights(all, RareStructure::weight);
        for (int i = 0; i < all.size(); i++) {
            final RareStructure one = all.get(i);
            helper.assertTrue(always[i] == one.weight(), one.jigsaw().pool() + " should weigh " + one.weight() + ", not " + always[i]);
            helper.assertTrue(now[i] == (BuildingMemory.kind(one.jigsaw().pool()).equals("skyseed:distillery") ? 0f : one.weight()),
                    one.jigsaw().pool() + " weighs " + now[i] + " after a distillery");
        }
        final List<RareStructure> both = all.stream()
                .filter(one -> BuildingMemory.kind(one.jigsaw().pool()).equals("skyseed:distillery")).toList();
        helper.assertTrue(both.size() == 2, "the test needs a small and a large distillery on this island");
        helper.assertTrue(Arrays.equals(BuildingMemory.EMPTY.after(small).weights(both, RareStructure::weight),
                BuildingMemory.EMPTY.weights(both, RareStructure::weight)), "if nothing else can come, the last one should come again");

        helper.assertTrue(BuildingMemory.pick(new float[0], 0.5f) == -1, "of nothing, nothing should come");
        final float[] row = {0f, 1f, 0f, 3f, 0f};
        helper.assertTrue(BuildingMemory.pick(row, 0f) == 1 && BuildingMemory.pick(row, 0.24f) == 1 && BuildingMemory.pick(row, 0.26f) == 3
                && BuildingMemory.pick(row, 1f) == 3, "something came that weighs nothing, or too often");
        helper.succeed();
    }

    /**
     * A huge Skyseed costs a lot, so at least four out of five buildings on a huge island are big ones, whatever mods there are. A
     * building is big if it needs a plot of eight blocks round its middle, or if it has more rooms than one plot can hold.
     */
    /** A normal island is less dangerous than a larger one, and gives less (Arie). So nobody with the health of a mage of Iron's Spells. */
    public static void noNormalIslandHasAVeryStrongEnemy(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        ModItems.SEEDS.keySet().stream().filter(name -> !name.startsWith("huge_") && !name.endsWith("_large")).map(name -> Id.of("skyseed:" + name))
                .filter(theme -> !ExploreThemes.isAdaptive(theme)).forEach(theme -> Themes.resolve(level.registryAccess(), theme).rareStructures().stream()
                        .flatMap(rare -> rare.mobs().stream()).flatMap(pack -> pack.entries().stream()).filter(entry -> Lookup.hasEntityType(entry.entity()))
                        .forEach(entry -> {
                            if (Entities.create(Lookup.entityType(entry.entity()), level) instanceof Mob mob && mob.getMaxHealth() >= 60) {
                                wrong.add(entry.entity() + " on " + theme.path());
                            }
                        }));
        helper.assertTrue(wrong.isEmpty(), "too strong for a normal island: " + wrong);
        helper.succeed();
    }

    public static void hugeIslandsGetBigBuildings(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        int islands = 0;
        for (final var key : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME).keySet()) {
            final Id island = Id.of(key.toString());
            final List<RareStructure> anywhere = Themes.resolve(level.registryAccess(), island).rareStructures().stream()
                    .filter(one -> one.biomes().isEmpty()).toList();
            if (!island.path().startsWith("huge_") || anywhere.isEmpty()) {
                continue;
            }
            islands++;
            final List<String> mods = anywhere.stream().flatMap(one -> one.requires().stream()).distinct().sorted().toList();
            for (int choice = 0; choice < 1 << mods.size(); choice++) {
                final int chosen = choice;
                final Set<String> have = mods.stream().filter(mod -> (chosen >> mods.indexOf(mod) & 1) == 1).collect(Collectors.toCollection(TreeSet::new));
                final List<RareStructure> here = anywhere.stream().filter(one -> have.containsAll(one.requires())).toList();
                // Also when all but one of the big ones have just been.
                BuildingMemory memory = BuildingMemory.EMPTY;
                for (final RareStructure one : here.stream().filter(RareStructure::isBig).skip(1).toList()) {
                    memory = memory.after(one.jigsaw().pool());
                }
                for (final BuildingMemory now : List.of(BuildingMemory.EMPTY, memory)) {
                    final long big = IntStream.range(0, 100).map(roll -> now.choose(here, RareStructure::weight, true, roll / 100f)).filter(n -> here.get(n).isBig()).count();
                    if (big < 80 || big == 100 && here.stream().anyMatch(one -> !one.isBig())) {
                        wrong.add(island + " with " + have + ": " + big + " of 100");
                    }
                }
            }
        }
        helper.assertTrue(islands >= 10, "the test found only " + islands + " huge islands with buildings");
        helper.assertTrue(wrong.isEmpty(), "four out of five buildings should be big ones: " + wrong);
        helper.succeed();
    }

    /** A huge island with a small building has two or three, all different, each in a place of its own. Growing it again after a crash gives the same. */
    public static void aSmallBuildingOnAHugeIslandHasCompany(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> counts = new TreeMap<>();
        int islands = 0;
        int alone = 0;
        for (final String name : List.of("ancient", "aquatic", "badlands", "desert", "forest", "frozen", "lush", "meadow", "mushroom", "rocky")) {
            final Id island = Id.of("skyseed:huge_" + name);
            final IslandTheme theme = Themes.resolve(level.registryAccess(), island);
            final String biome = ISLANDS.getOrDefault(name, "plains");
            for (int k = 0; k < 6; k++) {
                final int n = k;
                final BlockPos center = WorldRules.farAway(helper, 77).offset(n * 200, 0, name.hashCode() % 1000 * 16);
                final List<RareStructure> can = theme.rareStructures().stream().filter(one -> one.requiresPresent() && one.biomes().isEmpty()
                        && Lookup.hasTemplatePool(level.registryAccess(), one.jigsaw().pool())).toList();
                final List<RareStructure> size = can.stream().filter(one -> one.isBig() == (n == 0)).toList();
                if (size.isEmpty()) {
                    continue; // without other mods a huge Desert island has no big building
                }
                final RareStructure first = size.get(n % size.size());
                final DebugForce force = DebugForce.NONE.withRare(theme.rareStructures().indexOf(first));
                final PendingIsland fresh = PendingIsland.fresh("minecraft:overworld", island.value(), center, "minecraft:" + biome, force);
                final IslandPlan plan = planAt(level, "huge_" + name, biome, center, force, BuildingMemory.EMPTY);
                final String what = name + " " + n + " " + plan.jigsaws().stream().map(one -> one.pool().value()).toList();
                if (first.isBig()) {
                    if (plan.jigsaws().size() != 1) {
                        wrong.add(what + ": a big building should be alone");
                    }
                    continue;
                }
                islands++;
                alone += plan.jigsaws().size() == 1 ? 1 : 0;
                counts.merge(name + " " + plan.jigsaws().size(), 1, Integer::sum);
                if (plan.jigsaws().size() > 3 || plan.jigsaws().stream().map(one -> BuildingMemory.kind(one.pool())).distinct().count() != plan.jigsaws().size()) {
                    wrong.add(what + ": too many, or the same twice");
                }
                for (int a = 0; a < plan.jigsaws().size(); a++) {
                    final List<BoundingBox> boxes = Footprint.of(level, plan.jigsaws().get(a)).pieces();
                    for (int b = a + 1; b < plan.jigsaws().size(); b++) {
                        if (Footprint.of(level, plan.jigsaws().get(b)).pieces().stream().anyMatch(box -> boxes.stream().anyMatch(box::intersects))) {
                            wrong.add(what + ": they stand in each other");
                        }
                    }
                }
                final Set<BlockPos> water = plan.blocks().stream().filter(block -> block.state().is(Blocks.WATER)).map(block -> block.pos().atY(0)).collect(Collectors.toSet());
                plan.jigsaws().forEach(one -> {
                    if (Footprint.of(level, one).pieces().stream().anyMatch(box -> BlockPos.betweenClosedStream(box.minX(), 0, box.minZ(), box.maxX(), 0, box.maxZ()).anyMatch(water::contains))) {
                        wrong.add(what + ": " + one.pool() + " stands in the water");
                    }
                });
                if (name.equals("aquatic") && water.isEmpty()) {
                    wrong.add(what + ": an Aquatic island without water");
                }
                final Optional<IslandPlan> again = CrashRecovery.replan(level, fresh.of(plan));
                if (again.isEmpty() || !again.get().blocks().equals(plan.blocks()) || !again.get().jigsaws().equals(plan.jigsaws())) {
                    wrong.add(what + ": another island after a crash");
                }
            }
        }
        Skyseed.LOGGER.info("[skyseed] buildings together on huge islands: {}", counts);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " islands are wrong: " + wrong.stream().limit(6).toList());
        helper.assertTrue(islands >= 25 && alone * 10 <= islands, alone + " of " + islands + " small buildings have no company: " + counts);
        helper.succeed();
    }

    public static void theWorldRemembersItsBuildings(GameTestHelper helper) {
        // Real throws of the Explore Skyseed, which always brings a building.
        final ServerLevel level = helper.getLevel();
        final SkyseedWorldData data = SkyseedWorldData.get(level.getServer());
        final BlockPos center = WorldRules.farAway(helper, 44);
        String last = "";
        for (int n = 0; n < 5; n++) {
            final int before = data.buildings().buildings();
            FindRules.throwSeed(level, "skyseed:explore", center.offset(0, 0, n * 70), DebugForce.NONE);
            final int now = data.buildings().buildings();
            helper.assertTrue(now == before + 1, "the world didn't notice the building of throw " + n);
            final String kind = data.buildings().last().entrySet().stream().filter(came -> came.getValue() == now)
                    .map(Map.Entry::getKey).collect(Collectors.joining());
            helper.assertTrue(!kind.isEmpty() && !kind.equals(last), "after " + last + " came " + kind);
            last = kind;
        }
        // What a debug seed asks for says nothing about the game, so it doesn't count.
        final BuildingMemory now = data.buildings();
        FindRules.throwSeed(level, "skyseed:forest", center.offset(0, 0, 5 * 70), DebugForce.rare(0));
        FindRules.throwSeed(level, "skyseed:forest", center.offset(0, 0, 6 * 70), DebugForce.rare(DebugForce.NO_BUILDING));
        helper.assertTrue(data.buildings().equals(now), "a debug seed changed what comes next: " + data.buildings());
        helper.succeed();
    }

    public static void aBuildingChosenFromMemorySurvivesACrash(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        final SkyseedWorldData data = new SkyseedWorldData();
        final Map<String, IslandPlan> plans = new LinkedHashMap<>();
        int changed = 0;
        for (int n = 0; n < 24; n++) {
            // The islands of the Nether choose their building in another way.
            final boolean below = n % 4 == 3;
            final ServerLevel here = below ? nether : level;
            final String island = below ? "nether_rocky_large" : List.of("forest", "rocky", "frozen").get(n % 4);
            final String biome = below ? "nether_wastes" : ISLANDS.get(island);
            final BlockPos center = WorldRules.farAway(helper, 45).offset(0, 0, n * 64);
            final DebugForce force = DebugForce.NONE.withRareBuildings(ALWAYS);
            final IslandPlan forgetful = planAt(here, island, biome, center, force, BuildingMemory.EMPTY);
            final Id first = forgetful.building().orElseThrow();
            data.setBuildings(data.buildings().after(first));
            final IslandPlan plan = planAt(here, island, biome, center, force, data.buildings());
            changed += plan.building().equals(forgetful.building()) ? 0 : 1;
            final boolean choice = below || kinds(level, island).size() > 1;
            helper.assertTrue(!choice || !BuildingMemory.kind(plan.building().orElseThrow()).equals(BuildingMemory.kind(first)),
                    first + " came again on a " + island + " island");
            data.setBuildings(data.buildings().after(plan.building().orElseThrow()));
            final PendingIsland growing = PendingIsland.fresh(Lookup.dimensionId(here.dimension()), "skyseed:" + island, center,
                    "minecraft:" + biome, force).of(plan);
            data.putPendingIsland(growing);
            plans.put(growing.key(), plan);
        }
        helper.assertTrue(changed >= 12, "the test needs islands that get another building because of the memory, not " + changed);

        final SkyseedWorldData loaded = FindRules.savedAndLoaded(level, data);
        helper.assertTrue(loaded.buildings().equals(data.buildings()), "the world remembers " + loaded.buildings() + " and not " + data.buildings());
        helper.assertTrue(loaded.pendingIslands().size() == plans.size(), "only " + loaded.pendingIslands().size() + " islands came back");
        for (final PendingIsland growing : loaded.pendingIslands()) {
            final ServerLevel here = growing.dimId().equals(Lookup.dimensionId(level.dimension())) ? level : nether;
            final IslandPlan again = CrashRecovery.replan(here, growing).orElseThrow();
            final IslandPlan before = plans.get(growing.key());
            helper.assertTrue(again.building().equals(before.building()) && again.blocks().equals(before.blocks()),
                    "the island at " + growing.key() + " comes back with " + again.building() + " and not " + before.building());
        }

        // A world from before there was a memory.
        final SkyseedWorldData old = FindRules.savedAndLoaded(level, new SkyseedWorldData());
        helper.assertTrue(old.buildings().equals(BuildingMemory.EMPTY), "an old world remembers " + old.buildings());
        helper.succeed();
    }

    /** The kinds of buildings that can come on this island. */
    private static Set<String> kinds(ServerLevel level, String island) {
        final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island));
        final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:" + ISLANDS.get(island)));
        final String dim = Lookup.dimensionId(level.dimension());
        return theme.rareStructures().stream()
                .filter(one -> one.rollsIn(dim, true) && one.matchesBiome(biome) && one.requiresPresent()
                        && Lookup.hasTemplatePool(level.registryAccess(), one.jigsaw().pool()))
                .map(one -> BuildingMemory.kind(one.jigsaw().pool())).collect(Collectors.toSet());
    }

    private static IslandPlan plan(ServerLevel level, String island, BlockPos center, int dice, float rareBuildings, BuildingMemory memory) {
        return IslandGenerator.planIsland(level, center, Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island)),
                Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:" + ISLANDS.get(island))), RandomSource.create(dice),
                DebugForce.NONE.withRareBuildings(rareBuildings), memory);
    }

    /** As a seed that lands at {@code center} does it, so that it can be planned again. */
    private static IslandPlan planAt(ServerLevel level, String island, String biome, BlockPos center, DebugForce force, BuildingMemory memory) {
        return IslandGenerator.planIsland(level, center, Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island)),
                Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:" + biome)),
                IslandDice.at(level, center), force, memory);
    }
}
