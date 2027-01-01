package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.event.TotemShrineEvents;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Where your things are after you died, with Quark's Totem of Holding. Quark isn't on the test server, so an armour stand that is
 * put where Quark puts the totem takes its place: one block above the player's feet, and never in the lowest three of the world.
 */
final class TotemRules {
    private static final int DEEP = 5;      // an island at this height is one of deepslate
    private static final int ISLANDS = 100; // where the first island of a world is

    private TotemRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("a_totem_stays_on_a_deep_island", TotemRules::aTotemStaysOnADeepIsland);
        tests.put("a_totem_comes_up_after_a_fall", TotemRules::aTotemComesUpAfterAFall);
        return tests;
    }

    private static Entity totem(ServerLevel level, double x, double feet, double z) {
        final Entity totem = Entities.create(EntityType.ARMOR_STAND, level);
        Entities.place(totem, x, Math.max(level.dimensionType().minY() + 3, feet + 1), z, 0, 0);
        return totem;
    }

    /** The columns of an island that lies deep below the others, grown for this test. */
    private static Set<BlockPos> deepIsland(GameTestHelper helper, ServerLevel level) {
        final IslandPlan plan = WorldRules.plan(level, "rocky", "minecraft:plains", WorldRules.farAway(helper, 0).atY(DEEP));
        WorldRules.grow(helper, level, plan);
        final Set<BlockPos> columns = new HashSet<>();
        plan.blocks().forEach(block -> columns.add(block.pos().atY(0)));
        return columns;
    }

    private static void aTotemStaysOnADeepIsland(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final BlockPos column : deepIsland(helper, level)) {
            final int feet = level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ());
            // In the middle of a block, and as far over its edge as one can stand.
            for (final double aside : new double[]{0.5, -0.29, 1.29}) {
                helper.assertTrue(!TotemShrineEvents.isOutOfReach(level, totem(level, column.getX() + aside, feet, column.getZ() + 0.5)),
                        "the totem of somebody who died on a deep island at " + column.atY(feet) + " doesn't stay there");
            }
        }
        helper.succeed();
    }

    private static void aTotemComesUpAfterAFall(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<BlockPos> island = deepIsland(helper, level);
        final BlockPos under = island.iterator().next();
        final BlockPos beside = new BlockPos(island.stream().mapToInt(BlockPos::getX).max().orElseThrow() + 3, 0, under.getZ());
        final int bottom = level.dimensionType().minY();
        helper.assertTrue(TotemShrineEvents.isOutOfReach(level, totem(level, under.getX() + 0.5, bottom - 65, under.getZ() + 0.5)),
                "the totem of somebody who fell out of the world under an island stays there");
        for (final int feet : new int[]{bottom - 65, bottom + 20, DEEP, 48}) {
            helper.assertTrue(TotemShrineEvents.isOutOfReach(level, totem(level, beside.getX() + 0.5, feet, beside.getZ() + 0.5)),
                    "the totem of somebody who died at height " + feet + ", falling past an island, stays there");
        }
        helper.assertTrue(!TotemShrineEvents.isOutOfReach(level, totem(level, beside.getX() + 0.5, 49, beside.getZ() + 0.5)),
                "a totem at the height of the islands doesn't stay where it is");

        final Entity totem = totem(level, beside.getX() + 0.5, bottom - 65, beside.getZ() + 0.5);
        TotemShrineEvents.raise(level, totem, ISLANDS);
        helper.assertTrue(totem.blockPosition().equals(beside.atY(ISLANDS)), "the totem came up to " + totem.blockPosition());
        helper.assertTrue(level.getBlockState(beside.atY(ISLANDS - 1)).is(Blocks.SEA_LANTERN), "the totem has no floor under it");
        for (final int x : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 1}) {
                helper.assertTrue(level.getBlockState(beside.offset(x, ISLANDS + 2, z)).is(Blocks.SOUL_LANTERN),
                        "a lantern is missing at the shrine of the totem");
            }
        }
        helper.assertTrue(!TotemShrineEvents.isOutOfReach(level, totem), "the totem in its shrine is still out of reach");
        helper.succeed();
    }
}
