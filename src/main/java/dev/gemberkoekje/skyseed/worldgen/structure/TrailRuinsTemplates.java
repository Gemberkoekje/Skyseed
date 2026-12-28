package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Trail Ruins: a mud-brick house that is half dug out. One corner with a painted band and a window still stands, and so does
 * the gate, with the path that led to it. Behind the gate a trench lies open down to the gravel, with a mud-brick step out;
 * the rest of the floor is still under the turf. The gravel holds seven {@code suspicious_gravel} (brushable, the vanilla
 * {@code archaeology/trail_ruins_*} loot: pottery sherds and friends), some of them under a heap.
 *
 * <p>Laid out round its anchor at (0, 0) with the ground at y = 0, its front to +Z; the theme's {@code sink} of 3 puts the
 * floor that far down. See {@code PLANOFPLANS.md}.
 */
public final class TrailRuinsTemplates {
    private TrailRuinsTemplates() {}

    /** How deep the floor lies under the ground: the {@code sink} of every theme that has this building. */
    private static final int DEPTH = 3;

    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    private static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState();
    private static final BlockState MUD_SLAB = Blocks.MUD_BRICK_SLAB.defaultBlockState();

    /** What stands above the ground: x, z and height. */
    private static final int[][] STANDING = {
            {-3, -2, 4}, {-3, -1, 3}, {-3, 0, 3}, {-3, 1, 2}, {-3, 2, 1}, {-2, -2, 3}, {-1, -2, 2}, {0, -2, 1}, {3, 1, 2}, {3, 2, 1}};

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("ruins.nbt"), ruins());
    }

    private static Built ruins() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        cellar(m, bes);
        trench(m);
        corner(m);
        gate(m);

        // Loose pieces round about.
        put(m, MUD_SLAB, -2, 1, 3);
        put(m, stair(Blocks.MUD_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), -1, 1, 3);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), 3, 1, -2);
        put(m, masonry(2, 1, -3), 2, 1, -3);
        put(m, GRAVEL, 4, 0, 0, 2, 0, -2);

        anchor(m, bes, new BlockPos(0, -DEPTH, 0), "minecraft:mud_bricks");
        return shifted(new Built(m, bes), 3, DEPTH, 3);
    }

    /** Whether {@code (x, z)} is under the outer wall. */
    private static boolean wall(int x, int z) {
        return Math.abs(x) == 3 || Math.abs(z) == 2;
    }

    /** The buried part: the floor, the gravel with the finds in it, and the walls round it up to the turf. */
    private static void cellar(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) != 3 || Math.abs(z) != 2) {
                    m.put(new BlockPos(x, -3, z), masonry(x, -3, z));
                }
                m.put(new BlockPos(x, -2, z), wall(x, z) ? masonry(x, -2, z) : GRAVEL);
                if (wall(x, z)) {
                    m.put(new BlockPos(x, -1, z), masonry(x, -1, z));
                }
            }
        }
        // Six common finds, and the rare one in the middle.
        for (final int[] find : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}, {0, -1}, {0, 1}, {0, 0}}) {
            final BlockPos p = new BlockPos(find[0], -2, find[1]);
            m.put(p, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState());
            bes.put(p, suspicious("minecraft:archaeology/trail_ruins_" + (find[0] == 0 && find[1] == 0 ? "rare" : "common")));
        }
    }

    /** The part that was dug out, down to the gravel: air where the ground was, a step to climb out, and heaps on some finds. */
    private static void trench(Map<BlockPos, BlockState> m) {
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        fill(m, -2, 1, -1, 0, -1, 1, Blocks.AIR.defaultBlockState());
        put(m, dirt, 2, -1, -1, 2, -1, 1, 1, -1, -1, 1, 0, -1);
        put(m, GRAVEL, 2, -1, 0, 1, -1, 1, -1, -1, 1);
        put(m, stair(Blocks.MUD_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), 1, -1, 0, 2, 0, 0);
        put(m, pot(Direction.SOUTH), -2, -1, -1);
    }

    /** The wall tops in the turf, and the corner that still stands, with a painted band and a window to the west. */
    private static void corner(Map<BlockPos, BlockState> m) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
                if (wall(x, z) && scatter(x, 9, z, 4) != 0) {
                    m.put(new BlockPos(x, 0, z), masonry(x, 0, z));
                }
            }
        }
        final BlockState yellow = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        for (final int[] part : STANDING) {
            final int x = part[0];
            final int z = part[1];
            for (int y = 0; y <= part[2]; y++) {
                m.put(new BlockPos(x, y, z), y != 2 ? masonry(x, y, z)
                        : Math.floorMod(x + z, 3) == 2 ? Blocks.ORANGE_TERRACOTTA.defaultBlockState() : yellow);
            }
        }
        clear(m, -3, 2, 0); // the window
        put(m, yellow, -3, 2, -1);
        put(m, stair(Blocks.MUD_BRICK_STAIRS, Direction.NORTH, Half.TOP), -3, 3, 0);
        put(m, stair(Blocks.MUD_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), -2, 4, -2);
        put(m, MUD_SLAB, -3, 3, 1, -3, 4, -1, 3, 2, 2);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), -1, 3, -2);
        put(m, pot(Direction.NORTH), 0, 2, -2);
    }

    /** The gate on the south side, with a glazed tile over it, and the path that led there. */
    private static void gate(Map<BlockPos, BlockState> m) {
        for (final int x : new int[]{0, 2}) {
            put(m, BRICKS, x, 0, 2, x, 1, 2);
            put(m, masonry(x, 2, 2), x, 2, 2);
            put(m, stair(Blocks.BRICK_STAIRS, x == 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM), x, 3, 2);
        }
        put(m, Blocks.YELLOW_GLAZED_TERRACOTTA.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 1, 3, 2);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), 1, 4, 2);
        put(m, Blocks.PACKED_MUD.defaultBlockState(), 1, 0, 2, 1, 0, 3);
        put(m, GRAVEL, 0, 0, 3);
        put(m, Blocks.MUD_BRICKS.defaultBlockState(), 2, 0, 3);
    }

    private static BlockState pot(Direction facing) {
        return Blocks.DECORATED_POT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    /** Weathered masonry: mostly mud brick, with packed mud, brick and terracotta in it. */
    private static BlockState masonry(int x, int y, int z) {
        return switch (scatter(x, y, z, 7)) {
            case 2 -> Blocks.PACKED_MUD.defaultBlockState();
            case 4 -> BRICKS;
            case 5 -> Blocks.TERRACOTTA.defaultBlockState();
            default -> Blocks.MUD_BRICKS.defaultBlockState();
        };
    }
}
