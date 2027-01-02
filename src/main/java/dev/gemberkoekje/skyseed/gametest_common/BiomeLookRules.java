package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;

/** The biome decides what an island looks like. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
final class BiomeLookRules {
    /** An island in a biome, what one of those islands must have, and what none of them may have (the end of a name is enough). */
    private record Look(String island, String biome, Set<String> has, Set<String> never) {}

    private static final List<Look> LOOKS = List.of(
            new Look("meadow", "cherry_grove", Set.of("pink_petals"), Set.of("sunflower", "tulip")),
            new Look("meadow", "sunflower_plains", Set.of("sunflower"), Set.of("pink_petals", "tulip")),
            new Look("meadow", "savanna", Set.of("coarse_dirt", "tall_grass"), Set.of("pink_petals", "tulip", "sunflower")),
            new Look("badlands", "eroded_badlands", Set.of(":terracotta"), Set.of("coarse_dirt")),
            new Look("badlands", "wooded_badlands", Set.of("coarse_dirt"), Set.of()),
            new Look("frozen", "ice_spikes", Set.of("packed_ice"), Set.of()),
            new Look("aquatic", "warm_ocean", Set.of("_coral_block", "sea_pickle"), Set.of("snow_block")),
            new Look("aquatic", "ocean", Set.of("kelp", "seagrass"), Set.of("coral_block", "_coral", "coral_fan")),
            new Look("aquatic", "frozen_ocean", Set.of("kelp", "snow_block", ":ice"), Set.of("coral_block", "_coral", "coral_fan")),
            new Look("aquatic", "cold_ocean", Set.of("kelp", "snow_block"), Set.of("coral_block", "_coral", "coral_fan")),
            new Look("aquatic", "beach", Set.of("minecraft:sand", "sugar_cane"), Set.of("grass_block")),
            new Look("aquatic", "stony_shore", Set.of("gravel", "kelp"), Set.of("grass_block")));
    private static final List<String> SIZES = List.of("%s", "%s_large", "huge_%s");

    private BiomeLookRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("the_biome_decides_the_look", BiomeLookRules::theBiomeDecidesTheLook);
        tests.put("a_tide_pool_keeps_its_water", BiomeLookRules::aTidePoolKeepsItsWater);
        tests.put("calcite_lies_in_strips", BiomeLookRules::calciteLiesInStrips);
        return tests;
    }

    private static void theBiomeDecidesTheLook(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        for (final Look look : LOOKS) {
            for (final String size : SIZES) {
                final String island = size.formatted(look.island());
                final Set<String> blocks = new TreeSet<>();
                final int few = size.equals("%s") ? 6 : 2;
                for (int n = 0; n < few || n < 40 && !look.has().stream().allMatch(name -> blocks.stream().anyMatch(block -> block.endsWith(name))); n++) {
                    WorldRules.plan(level, island, "minecraft:" + look.biome(), WorldRules.farAway(helper, 6).offset(0, 0, 96 * n)).blocks()
                            .forEach(block -> blocks.add(BuiltInRegistries.BLOCK.getKey(block.state().getBlock()).toString()));
                }
                look.has().stream().filter(name -> blocks.stream().noneMatch(block -> block.endsWith(name)))
                        .forEach(name -> wrong.add(island + " in " + look.biome() + " never has " + name));
                look.never().stream().filter(name -> blocks.stream().anyMatch(block -> block.endsWith(name)))
                        .forEach(name -> wrong.add(island + " in " + look.biome() + " has " + name));
            }
        }
        helper.assertTrue(wrong.isEmpty(), "looks: " + wrong);
        helper.succeed();
    }

    /** A Rocky island at a Stony Shore has no other water than its pools. They come, and there is rock below and all around every one. */
    private static void aTidePoolKeepsItsWater(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final String size : SIZES) {
            final String island = size.formatted("rocky");
            int pools = 0;
            for (int n = 0; n < (size.equals("%s") ? 30 : 6); n++) {
                final IslandPlan plan = WorldRules.plan(level, island, "minecraft:stony_shore", WorldRules.farAway(helper, 7).offset(0, 0, 96 * n));
                final Map<BlockPos, BlockState> blocks = new HashMap<>();
                plan.blocks().forEach(block -> blocks.put(block.pos(), block.state()));
                for (final Map.Entry<BlockPos, BlockState> one : blocks.entrySet()) {
                    if (!isWater(one.getValue())) {
                        continue;
                    }
                    pools++;
                    for (final Direction side : Direction.values()) {
                        final BlockState next = blocks.get(one.getKey().relative(side));
                        helper.assertTrue(side == Direction.UP || next != null && (isWater(next) || next.canOcclude()),
                                "the pool of " + island + " at " + one.getKey() + " runs out at its side " + side + ", where there is " + next);
                    }
                    helper.assertTrue(blocks.get(one.getKey().above()) == null, island + " has something on the water of a pool: " + blocks.get(one.getKey().above()));
                }
            }
            helper.assertTrue(pools > 0, island + " at a Stony Shore never has a pool");
        }
        helper.succeed();
    }

    /** The top of a Stony Peaks island has strips of calcite, no loose blocks: nearly every calcite block there touches two others. */
    private static void calciteLiesInStrips(GameTestHelper helper) {
        for (final String size : SIZES) {
            final String island = size.formatted("rocky");
            final Map<BlockPos, BlockState> top = new HashMap<>();
            WorldRules.plan(helper.getLevel(), island, "minecraft:stony_peaks", WorldRules.farAway(helper, 8)).blocks().stream()
                    .sorted(Comparator.comparingInt(block -> block.pos().getY())).forEach(block -> top.put(block.pos().atY(0), block.state()));
            final List<BlockPos> calcite = top.keySet().stream().filter(at -> top.get(at).is(Blocks.CALCITE)).toList();
            final long together = calcite.stream().filter(at -> BlockPos.betweenClosedStream(at.offset(-1, 0, -1), at.offset(1, 0, 1))
                    .filter(next -> top.containsKey(next) && top.get(next).is(Blocks.CALCITE)).count() > 2).count();
            helper.assertTrue(calcite.size() * 6 > top.size() && calcite.size() * 2 < top.size(), island + " has " + calcite.size() + " calcite on " + top.size() + " columns");
            helper.assertTrue(together * 10 >= calcite.size() * 9, island + ": only " + together + " of " + calcite.size() + " calcite blocks touch two others");
        }
        helper.succeed();
    }

    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER); // a Rocky island can have a lava pit too
    }
}
