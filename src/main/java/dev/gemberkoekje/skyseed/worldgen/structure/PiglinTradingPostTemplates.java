package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionTemplates.bricks;
import static dev.gemberkoekje.skyseed.worldgen.structure.BastionTemplates.paving;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Piglin Trading Post — the Nether's "village": a market hall built on what is left of a bastion. A crimson roof
 * with a lit lantern storey stands on basalt posts; the back is the old bastion wall with the stock stacked against it,
 * the other three sides are counters with what piglins barter for. In the middle is the gold "trade pillar". The way in
 * is on the −Z side, between the two lamp posts.
 *
 * <p>The theme's piglins appear on the floor round the anchor, so the nine cells round the pillar stay free; drop a gold
 * ingot near one and it barters (vanilla behaviour). Laid out round the anchor and {@linkplain StructureParts#shifted
 * moved} clear of zero at the end. See PLANOFPLANS.md.
 */
public final class PiglinTradingPostTemplates {
    private PiglinTradingPostTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("trading_post.nbt"), market());
    }

    private static Built market() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        frame(m);
        counters(m);
        roof(m);
        hub(m);
        stock(m, bes);
        linkFences(m);
        anchor(m, bes, new BlockPos(0, 0, 0), "minecraft:blackstone");
        return shifted(new Built(m, bes), 6, 7);
    }

    /** The paving with its ragged edge, the posts under a crimson beam, and the old walls: whole at the back, half the sides. */
    private static void frame(Map<BlockPos, BlockState> m) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -4; z <= 4; z++) {
                m.put(new BlockPos(x, 0, z), paving(x, z));
            }
        }
        for (final int[] c : new int[][]{{-1, -5}, {0, -5}, {1, -5}, {-1, -6}, {0, -6}, {0, -7}, {-2, -5}, {-6, 0}, {6, 0}, {6, 1}}) {
            m.put(new BlockPos(c[0], 0, c[1]), paving(c[0], c[1]));
        }
        put(m, Blocks.GILDED_BLACKSTONE.defaultBlockState(), -2, 0, -2, 2, 0, -2, -2, 0, 2, 2, 0, 2);

        for (final int x : new int[]{-5, -2, 2, 5}) {
            for (final int z : new int[]{-4, 4}) {
                put(m, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), x, 1, z);
                fill(m, x, x, 2, 3, z, z, Blocks.POLISHED_BASALT.defaultBlockState());
            }
        }
        for (int x = -4; x <= 4; x++) {
            for (int y = 1; y <= 3 && Math.abs(x) != 2; y++) {
                m.put(new BlockPos(x, y, 4), bricks(x, y, 4));
            }
        }
        for (final int x : new int[]{-5, 5}) {
            for (int y = 1; y <= 3; y++) {
                for (int z = 1; z <= 3; z++) {
                    m.put(new BlockPos(x, y, z), bricks(x, y, z));
                }
            }
        }
        put(m, Blocks.IRON_BARS.defaultBlockState(), -3, 2, 4, 3, 2, 4, -5, 2, 2, 5, 2, 2);
        for (final int z : new int[]{-4, 4}) {
            fill(m, -5, 5, 4, 4, z, z, beam(Direction.Axis.X));
        }
        for (final int x : new int[]{-5, 5}) {
            fill(m, x, x, 4, 4, -3, 3, beam(Direction.Axis.Z));
        }
    }

    /** Four counters under the eaves, with goods from all over the Nether. */
    private static void counters(Map<BlockPos, BlockState> m) {
        final BlockState counter = topSlab(Blocks.CRIMSON_SLAB);
        put(m, counter, -4, 1, -4, -3, 1, -4, 3, 1, -4, 4, 1, -4);
        fill(m, -5, -5, 1, 1, -3, -1, counter);
        fill(m, 5, 5, 1, 1, -3, -1, counter);
        put(m, Blocks.GILDED_BLACKSTONE.defaultBlockState(), -4, 2, -4);
        put(m, Blocks.DECORATED_POT.defaultBlockState(), -3, 2, -4);
        put(m, Blocks.POTTED_CRIMSON_FUNGUS.defaultBlockState(), 3, 2, -4);
        put(m, Blocks.POTTED_WARPED_FUNGUS.defaultBlockState(), 4, 2, -4);
        put(m, Blocks.QUARTZ_BRICKS.defaultBlockState(), -5, 2, -3);
        put(m, Blocks.NETHER_WART_BLOCK.defaultBlockState(), -5, 2, -2);
        put(m, candles(Blocks.CANDLE, 3), -5, 2, -1);
        put(m, Blocks.CRYING_OBSIDIAN.defaultBlockState(), 5, 2, -3);
        put(m, Blocks.SOUL_SAND.defaultBlockState(), 5, 2, -2);
        put(m, Blocks.DECORATED_POT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 5, 2, -1);
    }

    /** A low skirt of slabs, a lantern storey on four inner posts, and a steep cap with a gilded knob. */
    private static void roof(Map<BlockPos, BlockState> m) {
        ring(m, 6, 5, 4, topSlab(Blocks.CRIMSON_SLAB));
        ring(m, 5, 4, 5, Blocks.CRIMSON_SLAB.defaultBlockState());
        ring(m, 4, 3, 5, topSlab(Blocks.CRIMSON_SLAB));

        for (final int x : new int[]{-3, 3}) {
            for (final int z : new int[]{-2, 2}) {
                put(m, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), x, 1, z);
                fill(m, x, x, 2, 4, z, z, Blocks.POLISHED_BASALT.defaultBlockState());
            }
        }
        ring(m, 3, 2, 6, Blocks.CRIMSON_FENCE.defaultBlockState());
        for (final int z : new int[]{-2, 2}) {
            fill(m, -3, 3, 5, 5, z, z, beam(Direction.Axis.X));
            for (final int x : new int[]{-3, 0, 3}) {
                put(m, beam(Direction.Axis.Y), x, 6, z);
            }
        }
        for (final int x : new int[]{-3, 3}) {
            fill(m, x, x, 5, 5, -1, 1, beam(Direction.Axis.Z));
        }
        put(m, Blocks.GLOWSTONE.defaultBlockState(), -1, 6, -2, 1, 6, -2);

        hipRoofCourse(m, Blocks.CRIMSON_STAIRS, -4, 4, -3, 3, 7, Half.BOTTOM);
        hipRoofCourse(m, Blocks.CRIMSON_STAIRS, -3, 3, -2, 2, 8, Half.BOTTOM);
        hipRoofCourse(m, Blocks.CRIMSON_STAIRS, -2, 2, -1, 1, 9, Half.BOTTOM);
        fill(m, -3, 3, 7, 7, 0, 0, beam(Direction.Axis.X)); // the ridge beams carry the lanterns and close the cap
        fill(m, -2, 2, 8, 8, 0, 0, beam(Direction.Axis.X));
        fill(m, -1, 1, 9, 9, 0, 0, Blocks.CRIMSON_PLANKS.defaultBlockState());
        put(m, Blocks.CRIMSON_SLAB.defaultBlockState(), -1, 10, 0, 1, 10, 0);
        put(m, Blocks.GILDED_BLACKSTONE.defaultBlockState(), 0, 10, 0);
    }

    /** The gold pillar everything turns on, two lanterns over it, and a carpet from the way in. */
    private static void hub(Map<BlockPos, BlockState> m) {
        put(m, Blocks.GILDED_BLACKSTONE.defaultBlockState(), 0, 1, 0);
        put(m, Blocks.GOLD_BLOCK.defaultBlockState(), 0, 2, 0);
        put(m, Blocks.GLOWSTONE.defaultBlockState(), 0, 6, 0);
        for (final int x : new int[]{-2, 2}) {
            put(m, chain(), x, 6, 0, x, 5, 0);
            put(m, hangingLantern(), x, 4, 0);
        }
        put(m, Blocks.ORANGE_CARPET.defaultBlockState(), 0, 1, -4, 0, 1, -3, 0, 1, -2);

        final BlockState banner = Blocks.ORANGE_WALL_BANNER.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        put(m, banner, 0, 3, 3, -2, 3, -5, 2, 3, -5);
        for (final int x : new int[]{-3, 3}) {
            put(m, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), x, 0, -6);
            put(m, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState(), x, 1, -6);
            put(m, Blocks.CRIMSON_FENCE.defaultBlockState(), x, 2, -6);
            put(m, Blocks.LANTERN.defaultBlockState(), x, 3, -6);
        }
    }

    /** The post's stock along the back wall, a chest at either end. */
    private static void stock(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (final int x : new int[]{-4, 4}) {
            put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), x, 1, 3);
            bes.put(new BlockPos(x, 1, 3), lootChest("minecraft:chests/bastion_other"));
        }
        put(m, standingBarrel(), -3, 1, 3, -1, 1, 3, 3, 1, 3);
        put(m, Blocks.BARREL.defaultBlockState(), 0, 1, 3); // its lid to the room
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.X), -1, 2, 3);
        put(m, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 1, 1, 3);
        put(m, candles(Blocks.CANDLE, 2), 0, 2, 3);
    }

    private static BlockState beam(Direction.Axis axis) {
        return along(Blocks.STRIPPED_CRIMSON_STEM, axis);
    }

    /** The rim of the oblong {@code [-x..x]×[-z..z]} at {@code y}. */
    private static void ring(Map<BlockPos, BlockState> m, int x, int z, int y, BlockState state) {
        for (final int side : new int[]{-1, 1}) {
            fill(m, -x, x, y, y, side * z, side * z, state);
            fill(m, side * x, side * x, y, y, -z, z, state);
        }
    }
}
