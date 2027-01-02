package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlacement;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.OreDepth;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** The shapes of islands. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class ShapeRules {
    /** Islands that can have a shape, and a biome where they are what they are at home. */
    private static final Map<String, String> TERRAINS = new LinkedHashMap<>();
    static {
        TERRAINS.put("forest", "minecraft:forest");
        TERRAINS.put("meadow", "minecraft:plains");
        TERRAINS.put("rocky", "minecraft:windswept_hills");
        TERRAINS.put("desert", "minecraft:desert");
        TERRAINS.put("badlands", "minecraft:badlands");
        TERRAINS.put("frozen", "minecraft:snowy_plains");
        TERRAINS.put("mushroom", "minecraft:mushroom_fields");
        TERRAINS.put("ancient", "minecraft:dark_forest");
        TERRAINS.put("aquatic", "minecraft:ocean");
        TERRAINS.put("lush", "minecraft:jungle");
        TERRAINS.put("nether_rocky", "minecraft:nether_wastes");
        TERRAINS.put("nether_forest", "minecraft:crimson_forest");
        TERRAINS.put("nether_basalt", "minecraft:basalt_deltas");
        TERRAINS.put("nether_soul", "minecraft:soul_sand_valley");
        TERRAINS.put("nether_lava", "minecraft:nether_wastes");
        TERRAINS.put("chorus_forest", "minecraft:end_highlands");
    }

    private ShapeRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("every_shape_is_one_whole_island", ShapeRules::everyShapeIsOneWholeIsland);
        tests.put("a_shape_is_worth_as_much_as_an_ordinary_island", ShapeRules::aShapeIsWorthAsMuchAsAnOrdinaryIsland);
        tests.put("four_in_ten_islands_are_ordinary", ShapeRules::fourInTenIslandsAreOrdinary);
        tests.put("some_islands_never_get_a_shape", ShapeRules::someIslandsNeverGetAShape);
        tests.put("a_shape_survives_a_crash", ShapeRules::aShapeSurvivesACrash);
        return tests;
    }

    /** An island that can be grown: with its theme, and in which biome and dimension. */
    private record Where(String name, IslandTheme theme, Holder<Biome> biome, ServerLevel level) {
        IslandPlan plan(BlockPos center, long seed, DebugForce force) {
            return IslandGenerator.planIsland(level, center, theme, biome, RandomSource.create(seed), force);
        }

        IslandPlan plan(BlockPos center, long seed, IslandShape shape) {
            return plan(center, seed, new DebugForce(DebugForce.NO_BUILDING, false).withShape(shape.code()));
        }
    }

    private static Optional<Where> where(GameTestHelper helper, String name, String biome) {
        final IslandTheme theme = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + name));
        final String dimension = theme == null || theme.baseValidIn("minecraft:overworld") ? "minecraft:overworld" : theme.dimensions().get(0);
        final ServerLevel level = Stream.of(Level.OVERWORLD, Level.NETHER, Level.END).filter(key -> Lookup.dimensionId(key).equals(dimension))
                .map(key -> helper.getLevel().getServer().getLevel(key)).findFirst().orElseThrow();
        return theme == null ? Optional.empty()
                : Optional.of(new Where(name, theme, Lookup.biomeHolder(level.registryAccess(), Id.of(biome)), level));
    }

    /** Every terrain in every size that there is of it. */
    private static List<Where> everywhere(GameTestHelper helper) {
        return TERRAINS.entrySet().stream().flatMap(terrain -> Stream.of(terrain.getKey(), terrain.getKey() + "_large", "huge_" + terrain.getKey())
                .map(name -> where(helper, name, terrain.getValue())).flatMap(Optional::stream)).toList();
    }

    // --- What a shape looks like ------------------------------------------------------------------------------------

    public static void everyShapeIsOneWholeIsland(GameTestHelper helper) {
        final Map<String, Integer> wrong = new TreeMap<>();
        final Map<IslandShape, Integer> count = new EnumMap<>(IslandShape.class);
        final var access = helper.getLevel().registryAccess();
        final Set<String> forgotten = Lookup.registry(access, SkyseedRegistries.THEME).keySet().stream().map(name -> name.getPath())
                .filter(name -> !name.startsWith("gametest/") && !name.equals("explore") // which always has a building
                        && IslandGenerator.mayHaveShape(Themes.resolve(access, Id.of("skyseed:" + name)))).collect(Collectors.toSet());
        everywhere(helper).forEach(where -> forgotten.remove(where.name()));
        helper.assertTrue(forgotten.isEmpty(), "these can have a shape as well: " + forgotten);
        for (final Where where : everywhere(helper)) {
            helper.assertTrue(IslandGenerator.mayHaveShape(where.theme()), where.name() + " always looks the same");
            for (final IslandShape shape : IslandShape.values()) {
                for (int seed = 0; seed < (where.name().startsWith("huge_") ? 2 : 4); seed++) {
                    final IslandPlan plan = where.plan(new BlockPos(1000 * seed, 120, 77), seed, shape);
                    if (plan.shape() != shape) {
                        wrong.merge(where.name() + " has no " + shape.code(), 1, Integer::sum);
                        continue;
                    }
                    count.merge(shape, 1, Integer::sum);
                    faults(where, plan).forEach(fault -> wrong.merge(shape.code() + ": " + fault + " (" + where.name() + ")", 1, Integer::sum));
                }
            }
        }
        Skyseed.LOGGER.info("[skyseed] looked at these shapes: {}", count);
        wrong.forEach((what, times) -> Skyseed.LOGGER.error("[skyseed] {} x {}", times, what));
        helper.assertTrue(count.size() == IslandShape.values().length, "not every shape grows: " + count);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong with the shapes, see the log. The first: "
                + wrong.keySet().stream().limit(3).toList());
        helper.succeed();
    }

    private static Set<String> faults(Where where, IslandPlan plan) {
        final ServerLevel level = where.level();
        final Set<String> out = new TreeSet<>();
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        plan.blocks().forEach(bp -> blocks.put(bp.pos(), bp.state()));
        final Set<Long> columns = plan.ground().bottom().stream().map(ShapeRules::column).collect(Collectors.toSet());

        if (!blocks.keySet().containsAll(plan.ground().surface())) {
            out.add("there is a hole in the ground");
        }
        plan.mobs().stream().filter(mob -> !mob.inWater()).filter(mob -> !blocks.containsKey(mob.pos())
                || blocks.get(mob.pos()).getCollisionShape(level, mob.pos()).isEmpty()).forEach(mob -> out.add("an animal has no ground"));
        // An ordinary island may have a crumb left by its caves, or a lake that runs over at the edge.
        if (plan.shape() != IslandShape.ORDINARY) {
            final int pieces = pieces(blocks.keySet());
            if (pieces != 1) {
                out.add("it is in " + pieces + " pieces");
            }
            blocks.forEach((p, state) -> {
                final boolean inCave = where.theme().caves().isPresent() && state.is(Blocks.LAVA); // where it may run
                if (!state.getFluidState().isEmpty() && !inCave && Stream.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH,
                        Direction.WEST).anyMatch(side -> !blocks.containsKey(p.relative(side)))) {
                    out.add(Lookup.blockId(state.getBlock()) + " runs off");
                }
            });
            for (final IslandPlan.TreeSite tree : plan.trees()) {
                if (BlockPos.betweenClosedStream(tree.pos().offset(-1, 0, -1), tree.pos().offset(1, 0, 1)).anyMatch(p -> !columns.contains(column(p)))) {
                    out.add("a tree stands at the edge");
                }
            }
        }
        WorldRules.loosePlants(level, plan).forEach(plant -> out.add("can't stay: " + plant));

        // The room that is asked for is the island itself: what fills a bay or a hole is not in the way.
        if (!IslandPlacement.check(plan, List.of(), (x, y, z) -> !blocks.containsKey(new BlockPos(x, y, z))).ok()
                || IslandPlacement.check(plan, List.of(), (x, y, z) -> blocks.containsKey(new BlockPos(x, y, z))).ok()) {
            out.add("it asks for other room than it takes");
        }
        return out;
    }

    private static long column(BlockPos p) {
        return BlockPos.asLong(p.getX(), 0, p.getZ());
    }

    /** In how many pieces {@code blocks} are, if only those count together that touch with a side. */
    private static int pieces(Set<BlockPos> blocks) {
        final Set<BlockPos> left = new HashSet<>(blocks);
        int pieces = 0;
        while (!left.isEmpty()) {
            pieces++;
            final Deque<BlockPos> next = new ArrayDeque<>(List.of(left.iterator().next()));
            left.remove(next.peek());
            while (!next.isEmpty()) {
                final BlockPos p = next.poll();
                Stream.of(Direction.values()).map(p::relative).filter(left::remove).forEach(next::add);
            }
        }
        return pieces;
    }

    // --- What it is worth -------------------------------------------------------------------------------------------

    /** A height where there is diamond in the rock. */
    private static final int LOW = -10;

    /** Terrains whose islands are counted together, how high they are thrown, and how many of each there are. */
    private record Group(List<String> names, int height, int islands) {}

    public static void aShapeIsWorthAsMuchAsAnOrdinaryIsland(GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        // Desert has no pond only in its small size, so these are the ones that every shape is compared on. The low ones have the
        // ores that are only found deep in an island. Huge ones differ too much for that: it took 300 of each shape to see that they
        // have as much of it as well.
        for (final Group group : List.of(new Group(List.of("rocky", "badlands", "forest", "desert"), 120, 100),
                new Group(List.of("rocky_large", "badlands_large", "meadow_large"), 120, 30),
                new Group(List.of("huge_rocky", "huge_badlands"), 120, 20),
                new Group(List.of("rocky"), LOW, 300), new Group(List.of("rocky_large"), LOW, 100))) {
            final Map<IslandShape, double[]> worth = new EnumMap<>(IslandShape.class);
            for (final String name : group.names()) {
                final Where where = where(helper, name, TERRAINS.get(name.replace("huge_", "").replace("_large", ""))).orElseThrow();
                final Set<String> ores = ores(where.theme(), Set.of(OreDepth.values()));
                final Set<String> deep = ores(where.theme(), Set.of(OreDepth.DEEP_CORE));
                for (final IslandShape shape : IslandShape.values()) {
                    for (int seed = 0; seed < group.islands(); seed++) {
                        final IslandPlan plan = where.plan(new BlockPos(500 * seed, group.height(), 0), seed, shape);
                        final double[] sum = worth.computeIfAbsent(shape, s -> new double[5]);
                        sum[0] += plan.ground().bottom().size();
                        sum[1] += plan.blocks().size();
                        for (final IslandPlan.BlockPlacement block : plan.blocks()) {
                            final String id = Lookup.blockId(block.state().getBlock());
                            sum[2] += ores.contains(id) ? 1 : 0;
                            sum[4] += group.height() == LOW && deep.contains(id) ? 1 : 0;
                        }
                        sum[3] += plan.trees().size();
                    }
                }
            }
            final double[] ordinary = worth.get(IslandShape.ORDINARY);
            worth.forEach((shape, sum) -> {
                final double[] part = IntStream.range(0, sum.length).mapToDouble(i -> ordinary[i] == 0 ? 1 : sum[i] / ordinary[i]).toArray();
                final String line = String.format(Locale.ROOT, "%s at %d, %s: ground %.2f, blocks %.2f, ore %.2f, trees %.2f, deep ore %.2f",
                        group.names().get(0), group.height(), shape.code(), part[0], part[1], part[2], part[3], part[4]);
                Skyseed.LOGGER.info("[skyseed] {}", line);
                if (Math.abs(part[0] - 1) > 0.05 || Math.abs(part[1] - 1) > 0.08 || Math.abs(part[2] - 1) > 0.2 || Math.abs(part[3] - 1) > 0.2
                        || Math.abs(part[4] - 1) > 0.25) {
                    wrong.add(line);
                }
            });
        }
        helper.assertTrue(wrong.isEmpty(), "a shape gives more or less than an ordinary island: " + wrong);
        helper.succeed();
    }

    private static Set<String> ores(IslandTheme theme, Set<OreDepth> depths) {
        return Stream.concat(theme.ores().stream(), theme.biomeOverrides().stream().map(BiomeOverride::ores).flatMap(Optional::stream).flatMap(List::stream))
                .filter(ore -> depths.contains(ore.depth())).map(OreEntry::block).map(Id::value).collect(Collectors.toSet());
    }

    // --- When it comes ----------------------------------------------------------------------------------------------

    private static final DebugForce BY_CHANCE = new DebugForce(DebugForce.NO_BUILDING, false).withShape(DebugForce.SHAPE_BY_CHANCE);

    public static void fourInTenIslandsAreOrdinary(GameTestHelper helper) {
        // An island without a pond, so every shape can come.
        final Map<IslandShape, Integer> count = new EnumMap<>(IslandShape.class);
        final int throwsOfIt = 600;
        for (final String name : List.of("forest", "badlands")) {
            final Where where = where(helper, name, TERRAINS.get(name)).orElseThrow();
            for (int n = 0; n < throwsOfIt / 2; n++) {
                count.merge(where.plan(WorldRules.farAway(helper, 45).offset(n * 37, 0, n % 7 * 61), n, BY_CHANCE).shape(), 1, Integer::sum);
            }
        }
        Skyseed.LOGGER.info("[skyseed] the shapes of {} islands: {}", throwsOfIt, count);
        helper.assertTrue(count.size() == IslandShape.values().length, "not every shape came: " + count);
        count.forEach((shape, times) -> {
            final double part = times / (double) throwsOfIt;
            final double least = shape == IslandShape.ORDINARY ? 0.33 : 0.06;
            final double most = shape == IslandShape.ORDINARY ? 0.47 : 0.15;
            helper.assertTrue(part >= least && part <= most, shape + " came " + times + " times: " + count);
        });
        // Whoever says nothing gets what every island was before there were shapes. A thrown seed says "by chance".
        helper.assertTrue(DebugForce.NONE.shape().equals("ordinary") && new DebugForce(2, true).shape().equals("ordinary"),
                "without a word an island gets a shape");
        helper.succeed();
    }

    public static void someIslandsNeverGetAShape(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        final var access = helper.getLevel().registryAccess();
        // Ladders, villages, portals, islands around one building, the start island.
        int same = 0;
        for (final var name : Lookup.registry(access, SkyseedRegistries.THEME).keySet()) {
            final IslandTheme theme = Themes.resolve(access, Id.of(name.toString()));
            if (!IslandGenerator.mayHaveShape(theme)) {
                same++;
            } else if (theme.jigsaw().isPresent() || theme.ladderShaft().isPresent() || theme.twin().isPresent()) {
                wrong.add(name + " can have a shape");
            }
        }
        helper.assertTrue(same > 20, "only " + same + " islands always look the same");
        // A building, a pond, a lava lake, a river, a waterfall, and an island that is too small.
        int buildings = 0;
        int ponds = 0;
        final Where forest = where(helper, "forest_large", "minecraft:forest").orElseThrow();
        final Where aquatic = where(helper, "aquatic", "minecraft:ocean").orElseThrow();
        for (int n = 0; n < 40; n++) {
            final BlockPos center = WorldRules.farAway(helper, 46).offset(n * 41, 0, 0);
            final IslandPlan built = forest.plan(center, n, DebugForce.rare(0).withShape(n % 2 == 0 ? DebugForce.SHAPE_BY_CHANCE : "ring"));
            if (built.building().isPresent()) {
                buildings++;
                if (built.shape() != IslandShape.ORDINARY) {
                    wrong.add("a building on a " + built.shape().code());
                }
            }
            final IslandPlan pond = aquatic.plan(center, n, BY_CHANCE);
            if (pond.blocks().stream().anyMatch(bp -> Lookup.blockId(bp.state().getBlock()).equals("minecraft:water"))) {
                ponds++;
                if (!pond.shape().holdsPond()) {
                    wrong.add("a pond on a " + pond.shape().code());
                }
            }
        }
        helper.assertTrue(buildings == 40 && ponds == 40, "the test needs islands with buildings and with ponds: " + buildings + ", " + ponds);
        helper.assertTrue(wrong.isEmpty(), "" + wrong);
        helper.succeed();
    }

    // --- Saving -----------------------------------------------------------------------------------------------------

    /** Far more islands than it takes before every shape has come. */
    private static final int MOST_ISLANDS = 600;

    public static void aShapeSurvivesACrash(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final SkyseedWorldData data = new SkyseedWorldData();
        final Map<String, IslandPlan> plans = new HashMap<>();
        final Set<IslandShape> seen = new HashSet<>();
        // Which shape an island gets is luck, so on after the first sixty until every shape has come.
        for (int n = 0; n < 60 || seen.size() < IslandShape.values().length && n < MOST_ISLANDS; n++) {
            final String island = List.of("rocky", "forest_large", "aquatic").get(n % 3);
            final BlockPos center = WorldRules.farAway(helper, 47).offset(n * 37, 0, n % 7 * 61);
            final Where where = where(helper, island, "minecraft:plains").orElseThrow();
            final DebugForce thrown = DebugForce.NONE.withShape(DebugForce.SHAPE_BY_CHANCE);
            final IslandPlan plan = where.plan(center, IslandDice.seed(level, center), thrown);
            seen.add(plan.shape());
            final PendingIsland growing = PendingIsland.fresh("minecraft:overworld", "skyseed:" + island, center, "minecraft:plains", thrown).of(plan);
            data.putPendingIsland(growing.withProgress(n, 0, 0, 0, 0));
            plans.put(growing.key(), plan);
        }
        helper.assertTrue(seen.size() == IslandShape.values().length, "the test needs an island of every shape, not only " + seen);
        for (final PendingIsland growing : FindRules.savedAndLoaded(level, data).pendingIslands()) {
            final IslandPlan again = CrashRecovery.replan(level, growing).orElseThrow();
            final IslandPlan first = plans.remove(growing.key());
            helper.assertTrue(again.shape() == first.shape() && again.blocks().equals(first.blocks())
                            && again.scatterPositions().equals(first.scatterPositions()),
                    "a " + first.shape().code() + " island comes back different, as a " + again.shape().code());
        }
        helper.assertTrue(plans.isEmpty(), plans.size() + " islands didn't come back");
        helper.succeed();
    }
}
