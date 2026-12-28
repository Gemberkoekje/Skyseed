package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Ocean Monument — the floating-island translation of the overworld monument, one design in two sizes: a stepped temple
 * of prismarine over a deep basin. The basin is sunk into the island (the theme's {@code sink}), so its water stands level
 * with the sand; round its edge runs an arcade with a gable on every side, and the roofs step up to a crown with a great lamp
 * in it. Four springs under the roof fall into the basin, and one corner has come down.
 *
 * <p>The elder guardian and its guardians start in the open water in the middle (the theme's {@code animals} or the rare
 * structure's {@code mobs}). Under water four gates stand round them; behind the south one lies the gold with a
 * {@code chests/buried_treasure} chest on either side — a Heart of the Sea + nautilus shells for a conduit. Two chests, so that
 * the End-chapter monument relic, gated to this table, gets two rolls. Sponges line the west wall. Mining the build is the
 * prismarine + sea-lantern source, and the guardians are the prismarine-shard source. See {@code PLANOFPLANS.md}.
 *
 * <p>Laid out round its anchor at (0, 0) on the basin's floor, its front to −Z. A monument of {@code n} tiers is
 * {@code 6n + 1} wide and its water {@code n + 3} deep; {@code half} is the distance from the middle to the outer wall.
 */
public final class OceanMonumentTemplates {
    private OceanMonumentTemplates() {}

    private static final BlockState PRISM = Blocks.PRISMARINE.defaultBlockState();
    private static final BlockState BRICK = Blocks.PRISMARINE_BRICKS.defaultBlockState();
    private static final BlockState DARK = Blocks.DARK_PRISMARINE.defaultBlockState();
    private static final BlockState LAMP = Blocks.SEA_LANTERN.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final BlockState POST = Blocks.PRISMARINE_WALL.defaultBlockState();
    private static final BlockState BRICK_SLAB = Blocks.PRISMARINE_BRICK_SLAB.defaultBlockState();
    private static final BlockState DARK_SLAB = Blocks.DARK_PRISMARINE_SLAB.defaultBlockState();
    private static final Block BRICK_STAIRS = Blocks.PRISMARINE_BRICK_STAIRS;
    private static final Block DARK_STAIRS = Blocks.DARK_PRISMARINE_STAIRS;

    private static final List<Direction> SIDES = List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    private static final int[] BOTH = {-1, 1};

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("monument.nbt"), monument(2));
        writeIfAbsent(dir.resolve("grand.nbt"), monument(3)); // the rare bonus on the Huge Aquatic seed (SKYHUGEPLAN)
    }

    private static Built monument(int n) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int half = 3 * n;
        final int surface = n + 3;
        basin(m, half, surface);

        int y = surface + 1;
        int pillars = 3;
        for (int tier = n; tier > 1; tier--) {
            final int r = 3 * tier;
            arcade(m, r, y, pillars);
            tierRoof(m, r, y + pillars + 1);
            y += pillars + 3;
            pillars = 2;
        }
        crown(m, y);
        innerPillars(m, n, surface);
        gates(m, 3 * (n - 1), surface);
        stairsDown(m, half, surface);
        treasure(m, bes, n, half);
        seabed(m, n, half);
        falls(m, half, surface);
        collapse(m, n, half, surface);
        waterlog(m, half, surface);

        anchor(m, bes, BlockPos.ZERO, "minecraft:dark_prismarine");
        return shifted(new Built(m, bes), half, half + 2);
    }

    // ------------------------------------------------------------------------------------------------------------
    // The four sides of a square ring: a cell is t blocks along the side from its middle, plus t to the east or south.
    // ------------------------------------------------------------------------------------------------------------

    private static BlockPos at(Direction side, int r, int t, int y) {
        return side.getAxis() == Direction.Axis.Z ? new BlockPos(t, y, side.getStepZ() * r) : new BlockPos(side.getStepX() * r, y, t);
    }

    /** The direction along {@code side} back to its middle, seen from {@code t}. */
    private static Direction inward(Direction side, int t) {
        final boolean plus = t < 0;
        return side.getAxis() == Direction.Axis.Z ? plus ? Direction.EAST : Direction.WEST : plus ? Direction.SOUTH : Direction.NORTH;
    }

    // ------------------------------------------------------------------------------------------------------------
    // The basin and the temple over it.
    // ------------------------------------------------------------------------------------------------------------

    /** The floor with a dark star and rings in it, the water, and the walls: dark pilasters with a lamp in every bay. */
    private static void basin(Map<BlockPos, BlockState> m, int half, int surface) {
        for (int x = -half; x <= half; x++) {
            for (int z = -half; z <= half; z++) {
                final int ring = Math.max(Math.abs(x), Math.abs(z));
                m.put(new BlockPos(x, 0, z), ring % 3 == 0 && ring > 0 || Math.abs(x) == Math.abs(z) ? DARK : (x + z) % 2 == 0 ? PRISM : BRICK);
                for (int y = 1; y <= surface; y++) {
                    m.put(new BlockPos(x, y, z), WATER);
                }
            }
        }
        for (final Direction side : SIDES) {
            for (int t = -half; t <= half; t++) {
                final int bay = Math.abs(t) % 3;
                for (int y = 1; y <= surface; y++) {
                    m.put(at(side, half, t, y), bay == 2 || Math.abs(t) == half ? DARK
                            : y == 1 || y == surface ? BRICK : y == surface - 2 && bay == 0 ? LAMP : PRISM);
                }
            }
        }
    }

    /**
     * One tier of the temple: a square ring of pillars, three blocks apart and {@code height} high, from {@code y}. Heavy
     * piers stand on the corners, round arches run between the pillars, and in the middle of each side a higher arch stands
     * under a gable with a lamp in it.
     */
    private static void arcade(Map<BlockPos, BlockState> m, int r, int y, int height) {
        final int top = y + height;
        for (final Direction side : SIDES) {
            for (int t = -r; t <= r; t++) {
                final int away = Math.abs(t);
                final boolean pier = away >= r - 1;
                if (pier || away % 3 == 2) {
                    for (int q = y; q < top; q++) {
                        m.put(at(side, r, t, q), q == y || !pier ? DARK : BRICK);
                    }
                    m.put(at(side, r, t, top), DARK);
                } else if (away > 1) {
                    final Direction in = inward(side, t);
                    m.put(at(side, r, t, top - 1), stair(BRICK_STAIRS, away % 3 == 0 ? in : in.getOpposite(), Half.TOP));
                    m.put(at(side, r, t, top), BRICK);
                }
            }
            for (final int t : BOTH) {
                m.put(at(side, r, t, top), stair(BRICK_STAIRS, inward(side, t).getOpposite(), Half.TOP));
                m.put(at(side, r, t, top + 1), DARK);
                m.put(at(side, r, 2 * t, top + 1), stair(DARK_STAIRS, inward(side, t), Half.BOTTOM));
                m.put(at(side, r, t, top + 2), stair(DARK_STAIRS, inward(side, t), Half.BOTTOM));
            }
            m.put(at(side, r, 0, top + 1), DARK);
            m.put(at(side, r, 0, top + 2), LAMP);
            m.put(at(side, r, 0, top + 3), DARK_SLAB);
        }
        for (final int sx : BOTH) {
            for (final int sz : BOTH) { // the inner corner of each pier
                for (int q = y; q <= top; q++) {
                    m.put(new BlockPos(sx * (r - 1), q, sz * (r - 1)), q == y || q == top ? DARK : BRICK);
                }
            }
        }
    }

    /** Two steps of roof behind the gables of a tier, from {@code y}, and a lamp on a dark foot over each of its corners. */
    private static void tierRoof(Map<BlockPos, BlockState> m, int r, int y) {
        final Map<BlockPos, BlockState> roof = new HashMap<>();
        hipRoofCourse(roof, BRICK_STAIRS, 1 - r, r - 1, y, Half.BOTTOM);
        hipRoofCourse(roof, Blocks.PRISMARINE_STAIRS, 2 - r, r - 2, y + 1, Half.BOTTOM);
        roof.forEach(m::putIfAbsent);
        for (final int sx : BOTH) {
            for (final int sz : BOTH) {
                put(m, DARK, sx * r, y, sz * r);
                put(m, LAMP, sx * r, y + 1, sz * r);
                put(m, POST, sx * r, y + 2, sz * r);
                put(m, stair(DARK_STAIRS, sx > 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM), sx * (r - 1), y, sz * r);
                put(m, stair(DARK_STAIRS, sz > 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM), sx * r, y, sz * (r - 1));
            }
        }
    }

    /** The crown over the middle, on four pillars that come up from the basin's floor: windows all round, a roof in three
     *  steps, and the great lamp hanging in it. */
    private static void crown(Map<BlockPos, BlockState> m, int y) {
        for (final int sx : BOTH) {
            for (final int sz : BOTH) {
                for (int q = y - 1; q <= y + 2; q++) {
                    put(m, q == y - 1 || q == y + 2 ? DARK : BRICK, 3 * sx, q, 2 * sz, 2 * sx, q, 3 * sz);
                }
                fill(m, 3 * sx, 3 * sx, 1, y + 2, 3 * sz, 3 * sz, DARK);
            }
        }
        for (final Direction side : SIDES) {
            for (int t = -1; t <= 1; t++) {
                m.put(at(side, 3, t, y - 1), BRICK);
                m.put(at(side, 3, t, y + 2), t == 0 ? BRICK : stair(BRICK_STAIRS, inward(side, t).getOpposite(), Half.TOP));
            }
        }
        hipRoofCourse(m, DARK_STAIRS, -3, 3, y + 3, Half.BOTTOM);
        hipRoofCourse(m, BRICK_STAIRS, -2, 2, y + 4, Half.BOTTOM);
        hipRoofCourse(m, DARK_STAIRS, -1, 1, y + 5, Half.BOTTOM);
        put(m, LAMP, -3, y + 3, -3, 3, y + 3, -3, -3, y + 3, 3, 3, y + 3, 3, 0, y + 6, 0, 0, y + 2, 0, 0, y + 1, 0);
        put(m, DARK_SLAB, -3, y + 4, -3, 3, y + 4, -3, -3, y + 4, 3, 3, y + 4, 3);
        put(m, BRICK, 0, y + 5, 0);
        put(m, POST, 0, y + 7, 0, 0, y + 4, 0, 0, y + 3, 0);
    }

    /** The pillars under every tier but the lowest go down through the water to the floor. */
    private static void innerPillars(Map<BlockPos, BlockState> m, int n, int surface) {
        for (int tier = 2; tier < n; tier++) {
            final int r = 3 * tier;
            for (final int sx : BOTH) {
                for (final int sz : BOTH) {
                    fill(m, r * sx, r * sx, 1, surface + 6, r * sz, r * sz, DARK);
                    for (int y = 1; y <= surface + 6; y++) {
                        put(m, y == 1 || y == surface + 6 ? DARK : BRICK, r * sx, y, 2 * sz, 2 * sx, y, r * sz);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Under water.
    // ------------------------------------------------------------------------------------------------------------

    /** A gate to the south, west and east of the middle; the north side stays open, for the stairs. */
    private static void gates(Map<BlockPos, BlockState> m, int r, int surface) {
        for (final Direction side : SIDES) {
            if (side == Direction.NORTH) {
                continue;
            }
            for (final int t : BOTH) {
                for (int y = 1; y < surface; y++) {
                    m.put(at(side, r, 2 * t, y), BRICK);
                }
                m.put(at(side, r, t, surface - 1), stair(BRICK_STAIRS, inward(side, t).getOpposite(), Half.TOP));
            }
            m.put(at(side, r, 0, surface - 1), BRICK);
        }
    }

    /** Stairs from the north rim down into the water, under the arch that is left open for them. */
    private static void stairsDown(Map<BlockPos, BlockState> m, int half, int surface) {
        for (int step = 0; step < 3; step++) {
            final int z = 1 - half + step;
            for (int x = -1; x <= 1; x++) {
                fill(m, x, x, 1, surface - step - 1, z, z, x == 0 ? PRISM : BRICK);
                put(m, stair(BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), x, surface - step, z);
            }
        }
        // The way in over the sand.
        put(m, PRISM, -1, surface, -half - 1, 1, surface, -half - 1, 0, surface, -half - 2);
        put(m, BRICK, 0, surface, -half - 1, 1, surface, -half - 2);
    }

    /** The gold behind the south gate, a chest on either side of it, and the sponges along the west wall. */
    private static void treasure(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int n, int half) {
        for (int z = half - 1; z >= half - n + 1; z--) {
            put(m, GOLD, -1, 1, z, 0, 1, z, 1, 1, z, 0, 2, z);
        }
        for (final int side : BOTH) {
            final BlockPos chest = new BlockPos(side * n, 1, half - 2);
            m.put(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, side < 0 ? Direction.EAST : Direction.WEST));
            bes.put(chest, lootChest("minecraft:chests/buried_treasure"));
            put(m, LAMP, side * n, 1, half - 1);
            put(m, DARK, side * n, 2, half - 1);
        }
        for (int z = -1; z <= 1; z++) {
            put(m, DARK, 1 - half, 1, z);
            fill(m, 1 - half, 1 - half, 2, n, z, z, Blocks.WET_SPONGE.defaultBlockState());
            put(m, DARK_SLAB, 1 - half, n + 1, z);
        }
    }

    /** Sea grass, a sea pickle on its lamp in the east, and light: where the dark rings cross and in every corner. */
    private static void seabed(Map<BlockPos, BlockState> m, int n, int half) {
        put(m, DARK, half - 1, 1, -1, half - 1, 1, 1);
        put(m, LAMP, half - 1, 1, 0);
        put(m, Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 4), half - 1, 2, 0);
        for (final int[] tuft : new int[][]{{half - 2, 1}, {half - 1, -2}, {2 - half, 2}, {-4, 4}, {4, 3}, {-2, half - 3}, {4, -2},
                {1 - half, -3}, {-4, -4}}) {
            m.computeIfPresent(new BlockPos(tuft[0], 1, tuft[1]), (p, there) -> there == WATER ? Blocks.SEAGRASS.defaultBlockState() : there);
        }
        for (int x = 3 - half; x <= half - 3; x += 3) {
            for (int z = 3 - half; z <= half - 3; z += 3) {
                if ((x != 0 || z != 0) && m.get(new BlockPos(x, 1, z)) != DARK) {
                    put(m, LAMP, x, 0, z);
                }
            }
        }
        put(m, LAMP, 0, 0, half - 1);
        for (final int sx : BOTH) {
            for (final int sz : BOTH) {
                put(m, LAMP, sx * (half - 1), 1, sz * (half - 1), sx * (half - 1), 2, sz * (half - 1));
                if (n > 2) {
                    put(m, LAMP, sx * (half - 2), 1, sz * (half - 1), sx * (half - 1), 1, sz * (half - 2));
                }
            }
        }
    }

    /** Four falls behind the arches. Each spring is boxed in under the roof, so its water can only drop into the basin. */
    private static void falls(Map<BlockPos, BlockState> m, int half, int surface) {
        final BlockState falling = WATER.setValue(BlockStateProperties.LEVEL, 8);
        for (final int side : BOTH) {
            final int z = side * (half - 1);
            for (final int x : new int[]{-3, 3}) {
                put(m, WATER, x, surface + 4, z);
                put(m, falling, x, surface + 1, z, x, surface + 2, z, x, surface + 3, z);
                put(m, BRICK, x - 1, surface + 4, z, x + 1, surface + 4, z, x, surface + 4, z - side);
                m.putIfAbsent(new BlockPos(x, surface + 5, z), BRICK);
            }
        }
    }

    /** What came down: the north-east corner of the lowest tier, with a stub that still holds the spring there. */
    private static void collapse(Map<BlockPos, BlockState> m, int n, int half, int surface) {
        final Map<BlockPos, Integer> stumps = Map.of(new BlockPos(half, 0, -half), 2, new BlockPos(half - 1, 0, -half), 1,
                new BlockPos(half, 0, 1 - half), 3, new BlockPos(half - 1, 0, 1 - half), 2);
        m.keySet().removeIf(p -> {
            final int x = p.getX();
            final int north = -p.getZ();
            final int y = p.getY();
            if (y <= surface) {
                return false;
            }
            final int stump = stumps.getOrDefault(new BlockPos(x, 0, -north), 0);
            if (stump > 0) {
                return y > surface + stump;
            }
            final boolean doorPost = x == half && north == 2 || north == half && x == 2;
            return !doorPost && x >= 2 && north >= 2 && x + north >= half + (y <= surface + 4 ? 3 : 2) && Math.max(x, north) > 3 * (n - 1);
        });
        put(m, stair(BRICK_STAIRS, Direction.EAST, Half.BOTTOM), half - 1, surface + 3, 1 - half);
        put(m, Blocks.PRISMARINE_SLAB.defaultBlockState(), half, surface + 3, -half);
        put(m, stair(DARK_STAIRS, Direction.WEST, Half.BOTTOM), half + 1, surface + 1, 3 - half);
        put(m, stair(BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), half - 3, surface + 1, -half - 1);
        put(m, PRISM, half - 3, 1, 3 - half);
        put(m, BRICK, half + 1, surface + 1, 2 - half, half - 2, 1, 4 - half,
                3, surface + 4, -half, 4, surface + 4, 1 - half, 3, surface + 4, 2 - half, 2, surface + 4, 1 - half);
        put(m, BRICK_SLAB, half - 2, surface + 1, -half - 1, half - 2, 1, 2 - half, 3, surface + 5, 1 - half);
        put(m, stair(BRICK_STAIRS, Direction.WEST, Half.TOP), 3, surface + 3, -half);
    }

    /** Whatever can hold water does so under the surface, or it would stand in a pocket of air. */
    private static void waterlog(Map<BlockPos, BlockState> m, int half, int surface) {
        m.replaceAll((p, state) -> p.getY() <= surface && Math.max(Math.abs(p.getX()), Math.abs(p.getZ())) < half
                && state.hasProperty(BlockStateProperties.WATERLOGGED) ? state.setValue(BlockStateProperties.WATERLOGGED, true) : state);
    }
}
