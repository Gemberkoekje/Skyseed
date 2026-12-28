package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Ancient City — the huge Ancient island's rare deep-dark ruin (SKYHUGEPLAN §3). What is left of a square in a sunken
 * city: broken walls on the corners, among them a house with a piece of its dark-oak roof and an arch, lantern posts at
 * four ways in, and a rim that has crumbled into the ground. On a stepped dais at its heart burns a blue soul fire before a
 * tall broken frame, with one of its two horns still up and the central chest under the bow. Sculk creeps in from two
 * sides, over the walls and up the frame: a sculk catalyst, sensors, and {@code can_summon} sculk shriekers flush in the
 * floor — walk it carelessly and you wake the Warden. A torn runner of grey carpet, which sensors can't hear, leads in.
 * Three chests carry the vanilla {@code minecraft:chests/ancient_city} loot (echo shards, Swift Sneak, disc fragments).
 *
 * <p>Laid out round its anchor at (0, 0), the floor centre, so it sits flush on the island's surface; the front is to −Z.
 * Rim cells that have crumbled away are left out, so the island's own ground shows there. The structure is placed without
 * block updates, so the soul fire (on soul soil) and flush shriekers persist as authored.
 */
public final class AncientCityTemplates {
    private AncientCityTemplates() {}

    private static final String LOOT = "minecraft:chests/ancient_city";
    private static final int MAX = 7;

    private static final BlockState POLISHED = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    private static final BlockState SCULK = Blocks.SCULK.defaultBlockState();
    private static final BlockState BRICK_SLAB = Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState();
    private static final BlockState TILE_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
    private static final BlockState LANTERN = Blocks.SOUL_LANTERN.defaultBlockState();
    private static final BlockState HANGING_LANTERN = LANTERN.setValue(BlockStateProperties.HANGING, true);

    public static void generateInto(Path dir) throws IOException {
        StructureParts.writeIfAbsent(dir.resolve("plaza.nbt"), plaza());
    }

    private static Built plaza() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        walls(m);
        arch(m);
        house(m, bes);
        dais(m, bes);
        frame(m);
        fallenCorner(m, bes);
        floor(m); // last of the masonry: it has to lie under everything that stands
        sculk(m);
        put(m, Blocks.GRAY_CARPET.defaultBlockState(), 0, 1, -7, 0, 1, -6, 0, 1, -4, 1, 1, -4, 0, 2, -2);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:deepslate_tiles");
        return shifted(new Built(m, bes), MAX, MAX);
    }

    /** What stands of the walls: three corners at broken heights, and the lantern posts and stumps at the four ways in. */
    private static void walls(Map<BlockPos, BlockState> m) {
        // x, z, height
        final int[][] columns = {
                {-6, -6, 5}, {-5, -6, 4}, {-4, -6, 2}, {-3, -6, 1}, {-6, -5, 4}, {-6, -4, 4}, {-6, -3, 2},
                {-6, 6, 6}, {-5, 6, 6}, {-4, 6, 5}, {-3, 6, 4}, {-6, 5, 6}, {-6, 4, 5}, {-6, 3, 3},
                {6, -6, 3}, {5, -6, 2}, {6, -5, 1}, {2, -7, 2}, {-7, -2, 1}};
        for (final int[] c : columns) {
            column(m, c[0], c[1], c[2]);
        }
        for (final int[] c : new int[][]{{-2, -7, 4}, {-7, 2, 3}, {7, -2, 3}, {-2, 7, 2}, {2, 7, 3}}) {
            column(m, c[0], c[1], c[2]);
            put(m, LANTERN, c[0], c[2] + 1, c[1]);
        }
        put(m, step(Direction.WEST), -4, 3, -6, -5, 5, -6, -3, 5, 6);
        put(m, step(Direction.SOUTH), -6, 4, 3);
        put(m, step(Direction.NORTH), 6, 2, -5);
        put(m, step(Direction.EAST), 2, 3, -7);
        put(m, BRICK_SLAB, -3, 2, -6, -6, 3, -3, -6, 5, -5, 5, 3, -6);
        // windows: a barred one in the corner by the gate, an arched one in the house
        clear(m, -6, 3, -4, -4, 2, 6);
        put(m, Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), -6, 2, -4);
        put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.WEST, Half.TOP), -4, 3, 6);
    }

    /** A free-standing arch on two piers, with the start of the wall it was part of. */
    private static void arch(Map<BlockPos, BlockState> m) {
        column(m, 3, 6, 5);
        column(m, 6, 6, 5);
        column(m, 6, 5, 3);
        column(m, 6, 4, 1);
        put(m, step(Direction.SOUTH), 6, 4, 5);
        put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.WEST, Half.TOP), 4, 4, 6);
        put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.EAST, Half.TOP), 5, 4, 6);
        put(m, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 4, 5, 6);
        put(m, brick(5, 5, 6), 5, 5, 6);
        put(m, TILE_SLAB, 3, 6, 6, 6, 6, 6);
    }

    /** The house in the tallest corner: a post, two beams and what is left of the roof, over a chest, grey wool and carpet. */
    private static void house(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        fill(m, -3, -3, 1, 3, 3, 3, along(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
        fill(m, -6, -3, 4, 4, 3, 3, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        fill(m, -3, -3, 4, 4, 4, 5, along(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
        put(m, Blocks.DARK_OAK_PLANKS.defaultBlockState(), -5, 5, 5, -5, 5, 4, -4, 5, 5, -4, 5, 4, -5, 5, 3);
        put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), -3, 5, 5, -4, 5, 3);
        put(m, BRICK_SLAB, -6, 5, 3);
        put(m, HANGING_LANTERN, -4, 3, 3);
        put(m, Blocks.GRAY_WOOL.defaultBlockState(), -4, 1, 5);
        put(m, Blocks.GRAY_CARPET.defaultBlockState(), -5, 1, 4, -4, 1, 4);
        chest(m, bes, new BlockPos(-5, 1, 5), Direction.NORTH);
    }

    /** The heart (y1): an eight-sided dais with steps, the soul fire, the chest, candles, the catalyst and two sensors. */
    private static void dais(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) + Math.abs(z) <= 5) {
                    m.put(new BlockPos(x, 1, z), tile(x, 1, z));
                }
            }
        }
        steps(m, Blocks.DEEPSLATE_TILE_STAIRS, 1, 3, (x, z) -> Math.max(Math.abs(x), Math.abs(z)) <= 3 && Math.abs(x) + Math.abs(z) <= 5, false);
        put(m, Blocks.SOUL_SOIL.defaultBlockState(), 0, 1, 0);
        put(m, Blocks.SOUL_FIRE.defaultBlockState(), 0, 2, 0);
        put(m, Blocks.SCULK_CATALYST.defaultBlockState(), -2, 2, 1);
        put(m, POLISHED, -2, 1, -2, 2, 1, -2);
        put(m, Blocks.SCULK_SENSOR.defaultBlockState(), -2, 2, -2, 2, 2, -2);
        put(m, candles(Blocks.CANDLE, 3), -1, 2, 2);
        put(m, candles(Blocks.CANDLE, 4), 1, 2, 2);
        chest(m, bes, new BlockPos(0, 2, 2), Direction.NORTH);
    }

    /** The frame at the back of the dais: two piers with buttresses, a bow, and a horn on each side; the right one fell. */
    private static void frame(Map<BlockPos, BlockState> m) {
        for (int side = -1; side <= 1; side += 2) {
            final int pier = 2 * side;
            put(m, POLISHED, pier, 1, 2, pier, 1, 3, 3 * side, 1, 2, 3 * side, 6, 2);
            for (int y = 2; y <= 6; y++) {
                put(m, brick(pier, y, 2), pier, y, 2);
            }
            for (int y = 2; y <= 5; y++) {
                put(m, y % 2 == 0 ? brick(3 * side, y, 2) : Blocks.DEEPSLATE_TILES.defaultBlockState(), 3 * side, y, 2);
            }
            put(m, brick(pier, 2, 3), pier, 2, 3);
            put(m, brick(pier, 3, 3), pier, 3, 3);
            put(m, step(Direction.NORTH), pier, 4, 3);
            put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, side < 0 ? Direction.WEST : Direction.EAST, Half.TOP), side, 6, 2);
        }
        fill(m, -3, 1, 7, 7, 2, 2, Blocks.DEEPSLATE_TILES.defaultBlockState());
        put(m, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 0, 7, 2);
        put(m, tile(-1, 8, 2), -1, 8, 2);
        put(m, tile(0, 8, 2), 0, 8, 2);
        put(m, TILE_SLAB, -2, 8, 2, 1, 8, 2);
        put(m, chain(), 0, 6, 2);
        put(m, HANGING_LANTERN, 0, 5, 2);
        // the horn that is still up: out from the corner, then up to a point
        put(m, POLISHED, -3, 8, 2, -4, 9, 2, -4, 10, 2);
        put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.EAST, Half.TOP), -4, 8, 2);
        put(m, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState(), -4, 11, 2);
        // the other came down with its corner, and lies beside the dais
        clear(m, 3, 6, 2);
        put(m, step(Direction.WEST), 2, 7, 2, 3, 5, 2, 6, 1, 2);
        put(m, POLISHED, 5, 1, 2);
        put(m, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 4, 1, 2);
        put(m, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState(), 5, 1, 1);
        put(m, TILE_SLAB, 4, 1, 1);
        put(m, Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState(), 5, 2, 2);
    }

    /** The corner that is down: a column lies before the third chest, among loose stones. */
    private static void fallenCorner(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        chest(m, bes, new BlockPos(5, 1, -5), Direction.SOUTH);
        put(m, POLISHED, 2, 1, -5, 4, 1, -5);
        put(m, Blocks.DEEPSLATE_TILES.defaultBlockState(), 3, 1, -5);
        put(m, BRICK_SLAB, 4, 1, -6, -3, 1, -5, 3, 1, -7);
        put(m, Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState(), 6, 1, -4, 4, 1, -4);
    }

    /** The floor (y0): a cross of polished stone in a field of tiles; the rim is gone where nothing stands on it. */
    private static void floor(Map<BlockPos, BlockState> m) {
        for (int x = -MAX; x <= MAX; x++) {
            for (int z = -MAX; z <= MAX; z++) {
                final int far = Math.max(Math.abs(x), Math.abs(z));
                final int near = Math.min(Math.abs(x), Math.abs(z));
                final int roll = scatter(x, 3, z, 8);
                final boolean crumbled = far + near >= 12 || far == MAX && near != 0 && roll < 4 || far == MAX - 1 && roll == 0;
                if (crumbled && !m.containsKey(new BlockPos(x, 1, z))) {
                    continue;
                }
                final boolean paved = near == 0 && roll != 0 || near == 1 && far > 3 && roll < 2;
                m.put(new BlockPos(x, 0, z), paved ? POLISHED : near == 1 || far >= MAX - 1 ? brick(x, 0, z) : tile(x, 0, z));
            }
        }
    }

    /** Sculk creeps in round the two shriekers, over the nearest walls and up the frame, with veins at its edge. */
    private static void sculk(Map<BlockPos, BlockState> m) {
        for (final BlockPos shrieker : new BlockPos[]{new BlockPos(-4, 0, -3), new BlockPos(4, 0, 4)}) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    final BlockPos p = shrieker.offset(dx, 0, dz);
                    if (m.containsKey(p) && dx * dx + dz * dz <= (scatter(p.getX(), 1, p.getZ(), 3) == 0 ? 2 : 4)) {
                        m.put(p, SCULK);
                    }
                }
            }
            m.put(shrieker, Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(BlockStateProperties.CAN_SUMMON, true));
        }
        put(m, SCULK, -3, 0, -4, -5, 0, 0, -4, 0, 0, -4, 0, 1, -5, 0, 1, -4, 0, -1, -5, 0, -1,
                5, 0, 3, 3, 0, 4, 2, 0, 4, 1, 0, 4, -1, 0, 4, 5, 0, 5, 5, 0, 4);
        put(m, SCULK, -2, 1, 1, -2, 1, 0, -1, 1, 1, -2, 1, 2, -2, 2, 2, -2, 3, 2, -3, 2, 2,
                -6, 1, -3, -6, 1, -4, -6, 1, -5, -6, 2, -5, 6, 1, 5, 6, 2, 5, 6, 1, 4);
        put(m, vein(Direction.DOWN), -6, 1, 0, -5, 1, 2, -2, 1, -4, -2, 2, 0, -1, 2, 1, 3, 1, 5);
        put(m, vein(Direction.WEST), -5, 2, -5, -5, 3, -5, -1, 3, 2);
        put(m, vein(Direction.SOUTH), -3, 3, 1, -2, 3, 1, -2, 4, 1);
        put(m, vein(Direction.EAST), 5, 3, 5);
    }

    /** A wall one block thick and {@code height} high, on a polished course. */
    private static void column(Map<BlockPos, BlockState> m, int x, int z, int height) {
        for (int y = 1; y <= height; y++) {
            m.put(new BlockPos(x, y, z), y == 1 ? POLISHED : brick(x, y, z));
        }
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction facing) {
        m.put(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
        bes.put(p, StructureParts.lootChest(LOOT));
    }

    /** A brick stair on a broken edge, its high side toward {@code high}. */
    private static BlockState step(Direction high) {
        return stair(Blocks.DEEPSLATE_BRICK_STAIRS, high, Half.BOTTOM);
    }

    /** Sculk vein on the block at its {@code on} side. */
    private static BlockState vein(Direction on) {
        return Blocks.SCULK_VEIN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(on), true);
    }

    private static BlockState brick(int x, int y, int z) {
        return (scatter(x, y, z, 4) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
    }

    private static BlockState tile(int x, int y, int z) {
        final Block tile = switch (scatter(x, y, z, 5)) {
            case 2 -> Blocks.CRACKED_DEEPSLATE_TILES;
            case 4 -> Blocks.COBBLED_DEEPSLATE;
            default -> Blocks.DEEPSLATE_TILES;
        };
        return tile.defaultBlockState();
    }
}
