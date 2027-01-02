package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.BuildingMemory;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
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
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Water, oil and lava stay where they belong. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class LiquidRules {
    /** Islands with pockets or pools of lava, and with oil if Immersive Petroleum is there, and how high they are thrown: that decides what is in them. */
    private static final List<Pockets> POCKETS = List.of(new Pockets("rocky", "minecraft:windswept_hills", -20, 10), new Pockets("rocky", "minecraft:windswept_hills", 90, 10),
            new Pockets("rocky_large", "minecraft:windswept_hills", 90, 4), new Pockets("huge_rocky", "minecraft:windswept_hills", 60, 1),
            new Pockets("ancient", "minecraft:dark_forest", -20, 10), new Pockets("ancient_large", "minecraft:dark_forest", -20, 4),
            new Pockets("huge_ancient", "minecraft:dark_forest", -10, 1), new Pockets("nether_rocky", "minecraft:nether_wastes", 70, 6),
            new Pockets("nether_basalt_large", "minecraft:basalt_deltas", 70, 3),
            new Pockets("aquatic", "minecraft:ocean", -20, 10), new Pockets("nether_lava", "minecraft:nether_wastes", 70, 10));
    /** So many islands without any means that there is none. One in twenty has a pocket of lava. */
    private static final int ENOUGH = 400;

    private LiquidRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("oil_and_lava_stay_in_the_island", LiquidRules::oilAndLavaStayInTheIsland);
        tests.put("waterfalls_run_down_the_side", LiquidRules::waterfallsRunDownTheSide);
        tests.put("an_island_from_before_keeps_its_waterfalls", LiquidRules::anIslandFromBeforeKeepsItsWaterfalls);
        tests.put("a_building_leaves_the_bank_of_a_pond", LiquidRules::aBuildingLeavesTheBankOfAPond);
        return tests;
    }

    /** @param islands how many islands with oil or lava to look at */
    private record Pockets(String theme, String biome, int height, int islands) {}

    /** No oil or lava has a side or a bottom that is open, whatever shape the island has and whatever was dug out of it. */
    public static void oilAndLavaStayInTheIsland(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        for (final Pockets island : POCKETS) {
            final ServerLevel level = helper.getLevel().getServer().getLevel(island.theme().startsWith("nether") ? Level.NETHER : Level.OVERWORLD);
            final BlockPos home = WorldRules.farAway(helper, 74).atY(island.height());
            int seen = 0;
            for (int n = 0; seen < island.islands(); n++) {
                helper.assertTrue(n < ENOUGH, "only " + seen + " of the first " + n + " islands have oil or lava: " + island);
                final int number = n;
                final BlockPos center = home.offset(n * 97, 0, n * 61);
                final Map<BlockPos, BlockState> blocks = blocks(plan(level, island.theme(), island.biome(), center, n * 7919L));
                final Map<BlockPos, BlockState> liquids = blocks.entrySet().stream().filter(block -> block.getValue().getBlock() instanceof LiquidBlock && !block.getValue().is(Blocks.WATER))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                seen += liquids.isEmpty() ? 0 : 1;
                liquids.forEach((pos, state) -> {
                    for (final Direction side : Direction.values()) {
                        final BlockState beside = blocks.get(pos.relative(side));
                        if (side != Direction.UP && (beside == null || beside.getFluidState().isEmpty() && !beside.blocksMotion())) {
                            wrong.add(island.theme() + " at " + island.height() + ": " + Lookup.blockId(state.getBlock()) + " runs out to the " + side + " at " + pos.subtract(center).toShortString() + " of island " + number
                                    + ", into " + (beside == null ? "nothing" : Lookup.blockId(beside.getBlock())));
                        }
                    }
                });
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " places are open: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** A waterfall starts at the very edge, runs to one side only, and meets nothing of the island on its way down. */
    public static void waterfallsRunDownTheSide(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos home = WorldRules.farAway(helper, 75);
        final Set<String> wrong = new TreeSet<>();
        for (final String theme : List.of("forest", "forest_large", "huge_forest")) {
            final int most = theme.equals("forest_large") ? 3 : 2;
            int wet = 0;
            int falls = 0;
            for (int n = 0; wet < (theme.startsWith("huge") ? 4 : 20) && n < 200; n++) {
                final BlockPos center = home.offset(n * 97, 0, n * 61);
                final Map<BlockPos, BlockState> blocks = blocks(plan(level, theme, "minecraft:ocean", center, n * 7919L));
                final Set<BlockPos> tops = blocks.keySet().stream().filter(pos -> isFalling(blocks.get(pos)) && !isFalling(blocks.get(pos.above()))).collect(Collectors.toSet());
                wet += tops.isEmpty() ? 0 : 1;
                falls += tops.size();
                for (final BlockPos top : tops) {
                    final String name = theme + " " + n + " at " + top.subtract(center);
                    final List<BlockPos> lips = Direction.Plane.HORIZONTAL.stream().map(top::relative).filter(pos -> isSpring(blocks.get(pos))).toList();
                    if (lips.size() != 1) {
                        wrong.add(name + " has " + lips.size() + " springs");
                        continue;
                    }
                    final BlockPos lip = lips.get(0);
                    for (final Direction side : Direction.values()) {
                        final BlockState beside = blocks.get(lip.relative(side));
                        if (side != Direction.UP && !lip.relative(side).equals(top) && (beside == null || !beside.blocksMotion())) {
                            wrong.add(name + " also runs to the " + side);
                        }
                    }
                    blocks.forEach((pos, state) -> {
                        if (pos.getX() == top.getX() && pos.getZ() == top.getZ() && pos.getY() <= top.getY() && !isFalling(state)) {
                            wrong.add(name + " runs through " + Lookup.blockId(state.getBlock()));
                        }
                    });
                }
            }
            helper.assertTrue(wet > 0 && falls >= wet * most * 0.9, theme + " should have " + most + " waterfalls on every island with water, but there are " + falls + " on " + wet);
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " waterfalls are wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /**
     * However near a building stands to a pond, and however low: the water doesn't run out over the land. Only on larger islands, because on a
     * small one the building takes the place of the pond.
     */
    public static void aBuildingLeavesTheBankOfAPond(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> before = new TreeMap<>();
        for (final List<String> island : List.of(List.of("desert_large", "minecraft:desert"), List.of("lush_large", "minecraft:swamp"), List.of("huge_forest", "minecraft:forest"),
                List.of("huge_lush", "minecraft:swamp"), List.of("huge_aquatic", "minecraft:ocean"))) {
            final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island.get(0)));
            final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of(island.get(1)));
            final List<RareStructure> buildings = theme.rareStructures().stream().filter(one -> !one.suppressPond() && one.requiresPresent() && one.matchesBiome(biome)
                    && one.jigsaw().pad() > 0 && one.jigsaw().reach() == 0 && Lookup.hasTemplatePool(level.registryAccess(), one.jigsaw().pool())).toList();
            final int enough = island.get(0).startsWith("huge") ? 6 : 15;
            int seen = 0;
            for (int n = 0; seen < enough && n < 200; n++) {
                final BlockPos center = WorldRules.farAway(helper, 78).offset(n * 97, 0, n * 61);
                final DebugForce force = DebugForce.NONE.withRare(theme.rareStructures().indexOf(buildings.get(n % buildings.size())));
                final IslandPlan plan = IslandGenerator.planIsland(level, center, theme, biome, IslandDice.at(level, center), force);
                final List<BlockPos> spills = spills(blocks(plan));
                seen += plan.blocks().stream().anyMatch(block -> isSpring(block.state())) ? 1 : 0;
                if (!spills.isEmpty()) {
                    wrong.add(island.get(0) + " " + n + " " + plan.building().map(Id::path).orElse("") + ": " + spills.size() + ", such as " + spills.get(0).subtract(center).toShortString());
                }
                before.merge(island.get(0), spills(blocks(IslandGenerator.planIsland(level, center, theme, biome, IslandDice.at(level, center), force, BuildingMemory.EMPTY,
                        Optional.of(plan.building().map(Id::value).orElse("")), Optional.of(plan.company().stream().map(Id::value).toList()),
                        IslandGenerator.Planned.SINCE_LIQUIDS_STAY))).isEmpty() ? 0 : 1, Integer::sum);
            }
            helper.assertTrue(seen == enough, "only " + seen + " islands with a pond in " + island.get(0));
        }
        Skyseed.LOGGER.info("[skyseed] islands where the pond ran out beside a building before 0.236.0: {}", before);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " ponds run out: " + wrong.stream().limit(8).toList() + ", before " + before);
        helper.succeed();
    }

    /** Where still water has nothing beside it and land not far below that. Over the edge of the island it may run. */
    private static List<BlockPos> spills(Map<BlockPos, BlockState> blocks) {
        return blocks.entrySet().stream().filter(block -> isSpring(block.getValue())).flatMap(block -> Direction.Plane.HORIZONTAL.stream().map(block.getKey()::relative))
                .filter(beside -> !blocks.containsKey(beside) && (blocks.containsKey(beside.below()) || blocks.containsKey(beside.below(2)) || blocks.containsKey(beside.below(3)))).toList();
    }

    /** An island that was growing while the mod was updated is finished as it was begun. */
    public static void anIslandFromBeforeKeepsItsWaterfalls(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:forest"));
        final Holder<Biome> ocean = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:ocean"));
        for (int n = 0; n < 100; n++) {
            final BlockPos center = WorldRules.farAway(helper, 75).offset(n * 97, 0, -500);
            final PendingIsland now = PendingIsland.fresh("minecraft:overworld", "skyseed:forest", center, "minecraft:ocean", DebugForce.NONE);
            final IslandPlan fresh = CrashRecovery.replan(level, now.of(IslandGenerator.planIsland(level, center, theme, ocean, RandomSource.create(n), DebugForce.NONE))).orElseThrow();
            final IslandPlan before = CrashRecovery.replan(level, new PendingIsland(now.dimId(), now.themeId(), now.centerX(), now.centerY(), now.centerZ(), now.forcedBiome(),
                    now.force().withShape(fresh.shape().code()), 0, 0, 0, 0, 0, Optional.of(""), List.of(), 1, List.of())).orElseThrow(); // 1: as 0.235.0 saved it
            if (blocks(fresh).values().stream().anyMatch(LiquidRules::isFalling)) {
                helper.assertTrue(blocks(before).values().stream().anyMatch(LiquidRules::isFalling), "the island from before lost its waterfalls");
                helper.assertTrue(!before.blocks().equals(fresh.blocks()), "the island from before got the new waterfalls, which don't fit what is there already");
                helper.succeed();
                return;
            }
        }
        helper.fail("no island with a waterfall in a hundred");
    }

    private static boolean isFalling(BlockState state) {
        return state != null && state.is(Blocks.WATER) && state.getValue(LiquidBlock.LEVEL) == 8;
    }

    private static boolean isSpring(BlockState state) {
        return state != null && state.is(Blocks.WATER) && state.getValue(LiquidBlock.LEVEL) == 0;
    }

    private static IslandPlan plan(ServerLevel level, String theme, String biome, BlockPos center, long seed) {
        return IslandGenerator.planIsland(level, center, Themes.resolve(level.registryAccess(), Id.of("skyseed:" + theme)),
                Lookup.biomeHolder(level.registryAccess(), Id.of(biome)), RandomSource.create(seed), DebugForce.NONE);
    }

    private static Map<BlockPos, BlockState> blocks(IslandPlan plan) {
        return plan.blocks().stream().collect(Collectors.toMap(IslandPlan.BlockPlacement::pos, IslandPlan.BlockPlacement::state, (one, other) -> other, LinkedHashMap::new));
    }
}
