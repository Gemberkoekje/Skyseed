package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * The Pillager Outpost — a wide cobblestone-and-dark-oak watchtower (the vanilla outpost translated to a floating
 * island) ringed by a small camp. A semi-open arched base holds the iron-golem cage at its centre (the golem
 * spawns at the jigsaw origin via the theme's {@code iron_golems}, so it lands inside) with room to walk past it
 * to the corner ladder; the middle floor is an <b>enclosed</b> room with the pillager spawner + a
 * {@code chests/pillager_outpost} chest, so spawned pillagers can't fall off the island; the top is an open lookout
 * with a gallery all round under a pitched roof. The camp has two tents, a signal fire, a shooting range and the
 * illagers' flag. Laid out round its anchor at (0, 0), the door to the south. See {@code PLANOFPLANS.md}.
 */
public final class OutpostTemplates {
    private OutpostTemplates() {}

    private static final BlockState LOG = Blocks.DARK_OAK_LOG.defaultBlockState();
    private static final BlockState PLANK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    private static final BlockState FENCE = Blocks.DARK_OAK_FENCE.defaultBlockState();
    private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    private static final BlockState BIRCH = Blocks.BIRCH_PLANKS.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        final Path file = dir.resolve("tower.nbt");
        if (!Files.exists(file)) {
            final Built b = tower();
            StructureWriter.write(b.blocks(), b.blockEntities(), file);
            Skyseed.LOGGER.info("[skyseed] generated structure template {}", file.getFileName());
        }
    }

    /** A deterministic cobble/mossy mix for the weathered base. */
    private static BlockState stone(int x, int z) {
        return Math.floorMod((x + 6) * 5 + (z + 6) * 3, 4) == 0 ? MOSSY : COBBLE;
    }

    private static Built tower() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        base(m, bes);
        watchRoom(m, bes);
        gallery(m, bes);
        roof(m);
        // The ladder up the northwest inside corner; the west wall is solid behind it the whole way.
        fill(m, -2, -2, 1, 8, -2, -2, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        camp(m, bes);

        linkFences(m); // join the railing + cage walls (jigsaw placement won't recompute them)
        anchor(m, bes, new BlockPos(0, 0, 0), "minecraft:mossy_cobblestone");
        return shifted(new Built(m, bes), 7, 6);
    }

    /** The ground floor (y0-4): weathered cobble between dark-oak posts, wide arches, a porch, the golem's cage. */
    private static void base(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                put(m, stone(x, z), x, 0, z);
            }
        }
        for (int y = 1; y <= 4; y++) {
            walls(m, y, OutpostTemplates::stone);
        }
        // Arches three wide (y2-3) in the back and side walls.
        fill(m, -1, 1, 2, 3, -3, -3, AIR);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.TOP), -1, 3, -3);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.EAST, Half.TOP), 1, 3, -3);
        for (final int x : new int[]{-3, 3}) {
            fill(m, x, x, 2, 3, -1, 1, AIR);
            put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.TOP), x, 3, -1);
            put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.TOP), x, 3, 1);
        }
        // Buttresses against both sides of every corner.
        for (final int s : new int[]{-1, 1}) {
            for (final int t : new int[]{-1, 1}) {
                put(m, stone(4 * s, 3 * t), 4 * s, 1, 3 * t);
                put(m, stair(Blocks.COBBLESTONE_STAIRS, s > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM), 4 * s, 2, 3 * t);
                put(m, stone(3 * s, 4 * t), 3 * s, 1, 4 * t);
                put(m, stair(Blocks.COBBLESTONE_STAIRS, t > 0 ? Direction.NORTH : Direction.SOUTH, Half.BOTTOM), 3 * s, 2, 4 * t);
            }
        }
        // The front door, flush with the wall, under a porch between two torches.
        door(m, Blocks.DARK_OAK_DOOR, new BlockPos(0, 1, 3), Direction.NORTH, false);
        fill(m, -1, 1, 3, 3, 4, 4, Blocks.DARK_OAK_SLAB.defaultBlockState());
        put(m, FENCE, -1, 1, 4, -1, 2, 4, 1, 1, 4, 1, 2, 4);
        put(m, Blocks.WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -2, 2, 4, 2, 2, 4);

        // Iron-golem cage: an all-fence 3×3 ring around the centre pen; the golem spawns on the floor at (0,1,0)
        // and is penned in. The whole ring is fence (not log) on purpose — the ~1.4-wide golem brushes the ring,
        // and a full block there (a log) sits inside its eye-box and suffocates it; fences don't.
        for (final int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}, {0, -1}, {-1, 0}, {1, 0}, {0, 1}}) {
            fill(m, c[0], c[0], 1, 3, c[1], c[1], FENCE);
        }

        // A supply chest in a base corner, beside the golem cage. The End-chapter outpost relic is gated to this
        // pillager-outpost table, so a second chest (with the watch-room one) gives the relic two rolls per outpost —
        // a lone chest left it tied for the rarest relic to find (see PLANOFPLANS.md). The stores stand to the right of the
        // door: the way round the cage is one block wide, and the left half of it leads to the ladder.
        chest(m, bes, new BlockPos(2, 1, 2), Direction.WEST);
        put(m, standingBarrel(), 2, 1, 1);
        put(m, barrel(Direction.WEST), 2, 1, 0, 2, 2, 1);

        fill(m, -2, 2, 4, 4, -2, 2, PLANK);
        put(m, AIR, -2, 4, -2); // the ladder hole
    }

    /** The enclosed spawner room (y5-7): birch between dark-oak posts on a cobble course, one pane in every wall. */
    private static void watchRoom(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        walls(m, 5, OutpostTemplates::stone);
        for (int y = 6; y <= 7; y++) {
            walls(m, y, (x, z) -> BIRCH);
        }
        put(m, Blocks.GLASS_PANE.defaultBlockState(), 0, 6, -3, 0, 6, 3, -3, 6, 0, 3, 6, 0);
        m.put(new BlockPos(0, 5, 0), Blocks.SPAWNER.defaultBlockState());
        bes.put(new BlockPos(0, 5, 0), mobSpawner("minecraft:pillager"));
        // Everything else stands in the corners, so the spawner keeps its room.
        chest(m, bes, new BlockPos(2, 5, 2), Direction.WEST);
        put(m, barrel(Direction.WEST), 2, 5, -2);
        put(m, standingBarrel(), 2, 6, -2);
        put(m, Blocks.GRAY_CARPET.defaultBlockState(), -2, 5, 1, -2, 5, 2, -1, 5, 2);
    }

    /** The lookout (y8-11): a floor with a gallery on brackets all round, a railing, and a banner on every side. */
    private static void gallery(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        fill(m, -3, 3, 8, 8, -3, 3, PLANK);
        put(m, AIR, -2, 8, -2); // the ladder hole
        for (int t = -4; t <= 4; t++) {
            put(m, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), t, 8, -4, t, 8, 4);
            put(m, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z), -4, 8, t, 4, 8, t);
            put(m, FENCE, t, 9, -4, t, 9, 4, -4, 9, t, 4, 9, t);
        }
        for (int t = -3; t <= 3; t += 2) {
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.TOP), t, 7, -4);
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.TOP), t, 7, 4);
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.TOP), -4, 7, t);
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.TOP), 4, 7, t);
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            illagerBanner(m, bes, new BlockPos(0, 8, 0).relative(side, 5), side);
        }
        put(m, standingBarrel(), 2, 9, -2);
        put(m, Blocks.FLETCHING_TABLE.defaultBlockState(), 2, 9, -1);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), -2, 9, 2);
    }

    /** Four braced posts, a beam that closes the gap under the eaves, and a pitched roof with birch gables. */
    private static void roof(Map<BlockPos, BlockState> m) {
        for (final int x : new int[]{-3, 3}) {
            for (final int z : new int[]{-3, 3}) {
                fill(m, x, x, 9, 11, z, z, LOG);
                put(m, stair(Blocks.DARK_OAK_STAIRS, x > 0 ? Direction.EAST : Direction.WEST, Half.TOP), x > 0 ? 2 : -2, 11, z);
                put(m, stair(Blocks.DARK_OAK_STAIRS, z > 0 ? Direction.SOUTH : Direction.NORTH, Half.TOP), x, 11, z > 0 ? 2 : -2);
            }
        }
        for (int t = -3; t <= 3; t++) {
            put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.X), t, 12, -3, t, 12, 3);
            put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.Z), -3, 12, t, 3, 12, t);
        }
        for (int i = 0; i < 4; i++) {
            fill(m, i - 4, i - 4, 12 + i, 12 + i, -4, 4, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM));
            fill(m, 4 - i, 4 - i, 12 + i, 12 + i, -4, 4, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM));
        }
        fill(m, 0, 0, 16, 16, -4, 4, Blocks.DARK_OAK_SLAB.defaultBlockState());
        for (final int z : new int[]{-3, 3}) {
            for (int y = 13; y <= 15; y++) {
                fill(m, y - 15, 15 - y, y, y, z, z, BIRCH);
                put(m, LOG, 0, y, z);
            }
            clear(m, 0, 14, z); // a loophole
        }
        fill(m, 0, 0, 12, 15, 0, 0, chain());
        put(m, hangingLantern(), 0, 11, 0);
    }

    /** The camp round the tower: two tents, a signal fire with seats, the flag, a shooting range, stores, a path. */
    private static void camp(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        tent(m, new BlockPos(-7, 0, -1), Direction.EAST, Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL);
        put(m, Blocks.BROWN_CARPET.defaultBlockState(), -7, 1, -2, -6, 1, -2);
        tent(m, new BlockPos(7, 0, 1), Direction.WEST, Blocks.LIGHT_GRAY_WOOL, Blocks.GRAY_WOOL);
        put(m, Blocks.RED_CARPET.defaultBlockState(), 7, 1, 0, 6, 1, 0);
        put(m, standingBarrel(), -6, 1, 0, 6, 1, 2, -3, 1, -6);
        // Hay under the fire: its smoke is seen from afar.
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), -3, 0, 6);
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                .setValue(BlockStateProperties.SIGNAL_FIRE, true), -3, 1, 6);
        put(m, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z), -5, 1, 5, -5, 1, 6, -1, 1, 6);
        // The flag.
        fill(m, 4, 4, 1, 4, 5, 5, FENCE);
        m.put(new BlockPos(4, 5, 5), Blocks.WHITE_BANNER.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 14));
        bes.put(new BlockPos(4, 5, 5), StructureParts.illagerBanner());
        // The shooting range behind the tower.
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 4, 1, -6, -4, 1, -5);
        put(m, FENCE, 6, 1, -4);
        put(m, Blocks.TARGET.defaultBlockState(), 4, 2, -6, 6, 2, -4);
        put(m, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), 1, 1, -6);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.Z), 2, 1, -6, -5, 2, -5);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), -5, 1, -5);
        // A trodden path from the door to the fire.
        put(m, Blocks.GRAVEL.defaultBlockState(), 0, 0, 4, 0, 0, 6, -1, 0, 5, 1, 0, 7);
        put(m, Blocks.COARSE_DIRT.defaultBlockState(), 0, 0, 5, 0, 0, 7, 1, 0, 5, -2, 0, 6, -2, 0, 5);
    }

    /** The seven by seven ring of tower walls at height {@code y}: dark-oak posts, {@code wall} between them. */
    private static void walls(Map<BlockPos, BlockState> m, int y, BiFunction<Integer, Integer, BlockState> wall) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) == 3) {
                    put(m, Math.abs(x) == Math.abs(z) ? LOG : wall.apply(x, z), x, y, z);
                }
            }
        }
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction facing) {
        m.put(p, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
        bes.put(p, lootChest("minecraft:chests/pillager_outpost"));
    }

    private static BlockState barrel(Direction lid) {
        return Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, lid);
    }
}
