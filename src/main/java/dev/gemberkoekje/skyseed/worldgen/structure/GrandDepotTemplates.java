package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The large <b>Sky-Freight Depot</b>, for huge rocky islands only: a freight hall beside a railway line, with a crane tower.
 * A leaking water tower turns the wheel that lifts the platform in the tower, from the cellar to the loft and back; a lever
 * on every floor, in reach from the lift as well, sends it the other way. A chute and a belt take goods from the loft to the
 * train. The line is in the north.
 * Laid out round its anchor at (0, 0), under the floor of the hall.
 *
 * <p>Four parts come in three looks each: the train, the load on the flat wagon, the open west end of the hall and the yard. The
 * rest is the core, always the same. {@link LookWriter} cuts them apart.
 */
public final class GrandDepotTemplates {
    private GrandDepotTemplates() {}

    private static final String C = "create:", IE = "immersiveengineering:";
    /** The outer walls of the hall. */
    private static final int WEST = -8, EAST = 5, NORTH = -3, SOUTH = 7;
    /** The floors, and the edge of the roof. */
    private static final int CELLAR = -6, HALL = 1, LOFT = 8, EAVES = 11;
    /** The middle of the lift, and its pulley. */
    private static final int LX = 7, LZ = -1, PULLEY = 13;
    /** The line the train stands on. */
    private static final int LINE = -9;

    /** What the line brought last: a steam engine that still smokes; one that burst; or a coach with the lights on. */
    private enum Train { STEAM, WRECK, COACH }

    /** What is on the flat wagon: logs; a water wheel; or a cage that is empty now. */
    private enum Load { LOGS, WHEEL, CAGE }

    /** The open west end of the hall: goods; the counter where tickets were sold; or the beds of the crew. */
    private enum Bay { GOODS, TICKETS, BUNKS }

    /** South of the hall: stacks of goods; spare rails and wheels; or the grave of the last driver. */
    private enum Yard { STACKS, SPARES, GRAVE }

    /** One depot: the parts that differ. Everything else is the same in all of them. */
    private record Look(Train train, Load load, Bay bay, Yard yard) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("train", new BoundingBox(-13, 1, -11, -5, 8, -6), new BlockPos(-4, 1, -6), Direction.WEST),
                LookWriter.looks(Train.values(), it -> depot(new Look(it, Load.LOGS, Bay.GOODS, Yard.STACKS))));
        looks.put(new LookWriter.Part("load", new BoundingBox(-3, 4, -10, 6, 6, -8), new BlockPos(7, 4, -10), Direction.WEST),
                LookWriter.looks(Load.values(), it -> depot(new Look(Train.STEAM, it, Bay.GOODS, Yard.STACKS))));
        looks.put(new LookWriter.Part("bay", new BoundingBox(-7, 2, -1, -4, 3, 4), new BlockPos(-7, 2, 5), Direction.NORTH),
                LookWriter.looks(Bay.values(), it -> depot(new Look(Train.STEAM, Load.LOGS, it, Yard.STACKS))));
        looks.put(new LookWriter.Part("yard", new BoundingBox(-8, 0, 9, 3, 7, 12), new BlockPos(0, 0, 8), Direction.SOUTH),
                LookWriter.looks(Yard.values(), it -> depot(new Look(Train.STEAM, Load.LOGS, Bay.GOODS, it))));
        LookWriter.write(base.resolve("freight_depot"), "grand",
                depot(new Look(Train.STEAM, Load.LOGS, Bay.GOODS, Yard.STACKS)), looks);
    }

    /** The whole depot, laid out round its anchor. */
    private static Built depot(Look look) {
        final MixedBuild b = new MixedBuild();
        cellar(b);
        line(b);
        hall(b);
        roof(b);
        tower(b);
        crane(b);
        waterTower(b);
        gears(b);
        lift(b);
        belt(b);
        cellarGoods(b);
        loft(b);
        ruin(b);
        bay(b, look.bay());
        train(b, look.train());
        wagon(b, look.load());
        boxcar(b);
        yard(b, look.yard());
        rooms(b);
        signs(b);
        linkFences(b.blocks);
        b.settlePaths();
        b.turns(Direction.Axis.X, 10, 3, 2, 2.3, 0, 1); // the wheel breaks when it has no room to put itself together
        anchor(b.blocks, b.data, BlockPos.ZERO, "minecraft:stone_bricks");
        return b.built();
    }

    // ------------------------------------------------------------------------------------------------- the masonry

    private static BlockState any(int x, int y, int z, Block... all) {
        return all[scatter(x, y, z, all.length)].defaultBlockState();
    }

    private static BlockState stone(int x, int y, int z) {
        return any(x, y, z, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
    }

    private static BlockState brick(int x, int y, int z) {
        return any(x, y, z, Blocks.BRICKS, Blocks.BRICKS, Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE);
    }

    private static BlockState log(Direction.Axis axis) {
        return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    private static BlockState flow(int level) {
        return Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    private static BlockState lying(Direction to) {
        return Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    private static BlockState copper(int x, int y, int z, Direction to, Half half) {
        return stair(scatter(x, y, z, 4) == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS : Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS, to, half);
    }

    // --------------------------------------------------------------------------------------------------- the line

    /** The bed with its track, the platform along it with a red canopy, and the signal bridge. */
    private static void line(MixedBuild b) {
        for (int x = -13; x <= 13; x++) {
            for (int z = LINE - 2; z <= LINE + 2; z++) {
                if (Math.abs(x) < 12 || Math.abs(z - LINE) < 2) {
                    b.set(x, 0, z, any(x, 0, z, Blocks.GRAVEL, Blocks.GRAVEL, Blocks.GRAVEL, Blocks.ANDESITE, Blocks.COARSE_DIRT));
                }
            }
            b.mod(C + "track[shape=xo,turn=false,waterlogged=false]", x, 1, LINE);
        }
        for (int x = -10; x <= 9; x++) {
            for (int z = -6; z <= -4; z++) {
                b.set(x, 0, z, stone(x, 0, z));
                b.set(x, 1, z, z == -6 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : any(x, 1, z, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE));
            }
        }
        for (int z = -6; z <= -4; z++) {
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), -11, 1, z);
        }
        // The canopy, broken in the west.
        for (int x = -9; x <= 4; x++) {
            final boolean gone = x < -5 && scatter(x, 4, 1, 4) < 3 || x == 0;
            if (!gone) {
                b.put(stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 6, -6, x, 7, -4);
                b.put(topSlab(Blocks.MANGROVE_SLAB), x, 6, -5);
            }
        }
        for (final int x : new int[]{-9, -5, -1, 3}) {
            for (int y = 2; y <= 5; y++) {
                b.put(Blocks.SPRUCE_FENCE, x, y, -6);
            }
            b.put(log(Direction.Axis.Z), x, 6, -5, x, 6, -4);
            b.put(stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 6, -6);
        }
        b.put(hangingLantern(), -1, 5, -5, 3, 5, -5); // on the beams
        b.put(chain(), -9, 5, -5); // here the lantern is gone
        // The signal bridge over the line.
        for (int y = 1; y <= 9; y++) {
            b.put(y < 3 ? Blocks.STONE_BRICKS.defaultBlockState() : log(Direction.Axis.Y), -4, y, LINE - 3);
            if (y > 1) {
                b.put(y < 3 ? Blocks.STONE_BRICKS.defaultBlockState() : log(Direction.Axis.Y), -4, y, LINE + 3);
            }
        }
        b.set(-4, 0, LINE - 3, stone(-4, 0, 1));
        for (int z = LINE - 3; z <= LINE + 3; z++) {
            b.put(log(Direction.Axis.Z), -4, 9, z);
        }
        for (final int z : new int[]{LINE - 1, LINE + 2}) {
            b.put(Blocks.SPRUCE_FENCE, -4, 10, z, -4, 11, z, -4, 12, z);
            b.put(Blocks.REDSTONE_LAMP, -4, 11, z);
            b.put(z < LINE ? Blocks.RED_TERRACOTTA : Blocks.WHITE_TERRACOTTA, -4, 12, z);
            b.put(Blocks.MANGROVE_SLAB, -4, 13, z);
            b.put(z < LINE ? topSlab(Blocks.MANGROVE_SLAB) : Blocks.MANGROVE_SLAB.defaultBlockState(), -4, z < LINE ? 11 : 10, z + 1);
        }
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), -4, 8, LINE - 2);
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), -4, 8, LINE + 2);
        b.put(hangingLantern(), -4, 8, LINE);
    }

    // --------------------------------------------------------------------------------------------------- the hall

    private static boolean pilaster(int x, int z) {
        return (x == WEST || x == -3 || x == 1 || x == EAST) && (z == NORTH || z == SOUTH) || (x == WEST || x == EAST) && z == 2;
    }

    /** Brick between pilasters below, boards and long windows above. */
    private static void hall(MixedBuild b) {
        for (int x = WEST; x <= EAST; x++) {
            for (int z = NORTH; z <= SOUTH; z++) {
                b.set(x, 0, z, stone(x, 0, z));
                b.set(x, HALL, z, any(x, 1, z, Blocks.SMOOTH_STONE, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE));
                final boolean wall = x == WEST || x == EAST || z == NORTH || z == SOUTH;
                if (wall) {
                    b.set(x, HALL, z, stone(x, HALL, z));
                    for (int y = 2; y <= EAVES; y++) {
                        final BlockState at;
                        if (y == LOFT - 1 || y == EAVES) {
                            at = Blocks.POLISHED_ANDESITE.defaultBlockState();
                        } else if (pilaster(x, z)) {
                            at = y < LOFT ? Blocks.STONE_BRICKS.defaultBlockState() : log(Direction.Axis.Y);
                        } else {
                            at = y == 2 ? stone(x, y, z) : brick(x, y, z);
                        }
                        b.set(x, y, z, at);
                    }
                } else if (x > -4) {
                    b.put(x == -3 ? log(Direction.Axis.Z) : Blocks.SPRUCE_PLANKS.defaultBlockState(), x, LOFT, z);
                } else if (z == 2) {
                    b.put(log(Direction.Axis.X), x, LOFT, z);
                }
            }
        }
        for (final int z : new int[]{0, 4}) {
            for (final int x : new int[]{-3, 1}) {
                for (int y = 2; y < LOFT; y++) {
                    b.put(y == 2 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : log(Direction.Axis.Y), x, y, z);
                }
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), x, LOFT - 1, z - 1);
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), x, LOFT - 1, z + 1);
            }
            for (int x = -2; x < EAST; x++) {
                b.put(log(Direction.Axis.X), x, LOFT, z);
            }
        }
        // Doors for goods on the line, with arches; one for people in the south.
        arch(b, 2, 4, 5, NORTH);
        arch(b, -7, -5, 5, NORTH);
        arch(b, -7, -4, 5, SOUTH);
        b.clearBox(4, 4, 2, 3, SOUTH, SOUTH);
        door(b.blocks, Blocks.SPRUCE_DOOR, new BlockPos(4, 2, SOUTH), Direction.NORTH, false);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 4, 1, SOUTH + 1, 3, 1, SOUTH + 1);
        for (final int x : new int[]{-1, 0}) {
            b.put(Blocks.GLASS_PANE, x, 4, SOUTH, x, 5, SOUTH);
        }
        b.put(Blocks.GLASS_PANE, -1, 4, NORTH, 0, 4, NORTH, -1, 5, NORTH, 0, 5, NORTH);
        for (final int z : new int[]{NORTH, SOUTH}) {
            b.put(Blocks.GLASS_PANE, -1, 9, z, -1, 10, z, 3, 9, z, 3, 10, z, -5, 9, z, -5, 10, z, -6, 9, z, -6, 10, z, 0, 9, z, 0, 10, z);
        }
        // The stairs to the loft along the south wall, and those to the cellar under them.
        b.clearBox(-2, 2, LOFT, LOFT, 6, 6);
        for (int k = 2; k <= LOFT; k++) {
            b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), k - 6, k, 6);
            if (k > 2) {
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), k - 6, k - 1, 6);
            }
        }
        for (int x = -2; x <= 2; x++) {
            b.put(Blocks.SPRUCE_FENCE, x, LOFT + 1, 5);
        }
        b.put(Blocks.SPRUCE_FENCE, -3, LOFT + 1, 6);
        for (int x = 1; x >= -5; x--) {
            for (int y = x + 1; y <= Math.min(1, x + 3); y++) {
                b.put(Blocks.AIR, x, y, 6);
            }
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), x, x, 6);
            if (x > -5 && x < 1) {
                b.set(x, x - 1, 6, stone(x, 1, 6));
            }
        }
        b.put(Blocks.SPRUCE_FENCE, 0, 2, 5, -1, 2, 5, -2, 2, 5);
    }

    private static void arch(MixedBuild b, int x0, int x1, int top, int z) {
        b.clearBox(x0, x1, 2, top, z, z);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), x0, top, z);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), x1, top, z);
        for (int x = x0; x <= x1; x++) {
            b.set(x, top + 1, z, x == (x0 + x1) / 2 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
        }
    }

    /** Where the teeth of the roof begin and end. */
    private static final int[][] TEETH = {{-8, -4}, {-3, 1}, {2, 5}};

    /** A saw-tooth roof of green copper: each tooth has a wall of glass to the west. */
    private static void roof(MixedBuild b) {
        for (int t = 1; t < TEETH.length; t++) {
            final int a = TEETH[t][0];
            final int e = TEETH[t][1];
            for (int z = NORTH - 1; z <= SOUTH + 1; z++) {
                final boolean eave = z < NORTH || z > SOUTH;
                for (int x = a; x <= e; x++) {
                    final int y = EAVES + e - x + 1;
                    b.put(copper(x, y, z, Direction.WEST, Half.BOTTOM), x, y, z);
                    if (eave) {
                        if (x > a) {
                            b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), x - 1, y, z);
                        }
                        continue;
                    }
                    if (z == NORTH || z == SOUTH) {
                        for (int k = EAVES + 1; k < y; k++) {
                            b.set(x, k, z, x == a ? log(Direction.Axis.Y) : brick(x, k, z));
                        }
                    }
                }
                if (!eave && z > NORTH && z < SOUTH) {
                    for (int y = EAVES + 1; y <= EAVES + e - a; y++) {
                        b.put(z == 2 ? log(Direction.Axis.Y) : scatter(a, y, z, 9) == 0 ? Blocks.AIR.defaultBlockState() : Blocks.GLASS.defaultBlockState(), a, y, z);
                    }
                    b.put(log(Direction.Axis.Z), a, EAVES, z);
                }
                b.put(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, a, EAVES + e - a + 2, z);
            }
            for (final int z : new int[]{NORTH, SOUTH}) {
                b.put(Blocks.GLASS_PANE, a + 1, EAVES + 1, z, a + 1, EAVES + 2, z);
            }
        }
        for (int x = -2; x < EAST; x++) {
            if (x != 2) {
                b.put(log(Direction.Axis.X), x, EAVES, 2);
            }
        }
    }

    // -------------------------------------------------------------------------------------------------- the tower

    /** Four long posts round the lift, a room for the pulley on top with a steep roof. */
    private static void tower(MixedBuild b) {
        for (final int x : new int[]{5, 9}) {
            for (final int z : new int[]{-3, 1}) {
                for (int y = CELLAR + 1; y <= 16; y++) {
                    b.put(y <= HALL ? Blocks.STONE_BRICKS.defaultBlockState() : log(Direction.Axis.Y), x, y, z);
                }
            }
        }
        for (final int y : new int[]{LOFT, 12}) { // rings that hold them together
            for (int i = -2; i <= 0; i++) {
                b.put(log(Direction.Axis.Z), 9, y, i);
                b.put(log(Direction.Axis.X), 7 + i + 1, y, -3, 7 + i + 1, y, 1);
                if (y > LOFT) {
                    b.put(log(Direction.Axis.Z), 5, y, i);
                }
            }
        }
        for (final int foot : new int[]{3, 9}) { // braces, in the north and the east
            for (int i = 0; i < 3; i++) {
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), 6 + i, foot + i, -3);
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 6 + i, foot + i - 1, -3);
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), 9, foot + i, -2 + i);
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), 9, foot + i - 1, -2 + i);
            }
        }
        // It is open to the hall and the platform on the ground, and to the loft.
        b.clearBox(5, 5, 2, 5, -2, 0);
        b.clearBox(6, 8, 2, 5, -3, -3);
        b.clearBox(5, 5, LOFT + 1, LOFT + 3, -2, 0);
        b.put(Blocks.POLISHED_ANDESITE, 5, 6, -2, 5, 6, -1, 5, 6, 0);
        for (final int y : new int[]{HALL + 1, LOFT + 1}) {
            b.put(Blocks.SPRUCE_FENCE, 5, y, -2, 5, y, 0, 9, y, -2, 9, y, -1, 9, y, 0);
            b.put(Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 5, y, -1);
        }
        b.put(Blocks.SPRUCE_FENCE, 6, HALL + 1, -3, 7, HALL + 1, -3, 8, HALL + 1, -3);
        for (int x = 5; x <= 9; x++) { // the floor of the shaft, and the hole in the hall's floor
            for (int z = -3; z <= 1; z++) {
                b.set(x, CELLAR, z, stone(x, CELLAR, z));
                final boolean in = x > 5 && x < 9 && z > -3 && z < 1;
                if (in) {
                    b.set(x, CELLAR - 1, z, stone(x, CELLAR, z));
                    for (int y = CELLAR; y < PULLEY; y++) {
                        b.put(Blocks.AIR, x, y, z);
                    }
                } else {
                    for (int y = 0; y <= 1; y++) {
                        b.set(x, y, z, stone(x, y, z));
                    }
                }
            }
        }
        // The pulley room.
        for (int x = 4; x <= 10; x++) {
            for (int z = -4; z <= 2; z++) {
                final boolean in = x > 4 && x < 10 && z > -4 && z < 2;
                b.put(in ? Blocks.SPRUCE_PLANKS.defaultBlockState() : topSlab(Blocks.SPRUCE_SLAB), x, PULLEY, z);
                if (in && (x == 5 || x == 9 || z == -3 || z == 1)) {
                    final boolean post = (x == 5 || x == 9) && (z == -3 || z == 1);
                    for (int y = PULLEY + 1; y <= PULLEY + 3; y++) {
                        b.put(post ? log(Direction.Axis.Y) : y == PULLEY + 1 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : scatter(x, y, z, 4) == 0 ? Blocks.AIR.defaultBlockState() : Blocks.GLASS_PANE.defaultBlockState(), x, y, z);
                    }
                }
            }
        }
        final int eaves = PULLEY + 4;
        for (int i = 0; i <= 3; i++) {
            for (int x = 4 + i; x <= 10 - i; x++) {
                for (int z = -4 + i; z <= 2 - i; z++) {
                    final boolean w = x == 4 + i;
                    final boolean e = x == 10 - i;
                    final boolean n = z == -4 + i;
                    final boolean s = z == 2 - i;
                    if (i == 3) {
                        b.put(Blocks.WAXED_OXIDIZED_CUT_COPPER, x, eaves + 3, z);
                    } else if (w || e || n || s) {
                        final Direction in = n ? Direction.SOUTH : s ? Direction.NORTH : w ? Direction.EAST : Direction.WEST;
                        b.put(copper(x, i, z, in, Half.BOTTOM), x, eaves + i, z);
                    }
                }
            }
        }
        b.put(Blocks.LIGHTNING_ROD, LX, eaves + 4, LZ);
        b.put(hangingLantern(), LX, eaves + 2, LZ);
        b.clear(8, PULLEY + 1, 1, 8, PULLEY + 2, 1); // in from the ladder
        b.clear(LX, PULLEY + 1, -3, LX, PULLEY + 2, -3); // and out on the arm
    }

    /** The arm of the crane over the line with its load still on the hook, and the weight behind it. */
    private static void crane(MixedBuild b) {
        final int y = PULLEY + 1;
        for (int z = -12; z <= -4; z++) {
            b.put(log(Direction.Axis.Z), LX, y - 1, z);
            final int up = (z + 13) / 2;
            for (int k = 1; k <= up && z < -3; k++) {
                b.put(k == up ? Blocks.SPRUCE_FENCE : Blocks.IRON_BARS, LX, y - 1 + k, z);
            }
        }
        for (int z = -11; z <= -4; z++) {
            b.clearBox(LX, LX, y, y + 1, z, z);
            if (z > -7) {
                b.put(Blocks.SPRUCE_FENCE, LX, y + 2 + (z + 7) / 2, z);
            }
        }
        for (int z = -11; z <= -4; z++) {
            b.put(topSlab(Blocks.SPRUCE_SLAB), LX - 1, y - 1, z);
            b.put(Blocks.SPRUCE_FENCE, LX - 1, y, z);
        }
        b.clear(LX - 1, y, -8, LX - 1, y - 1, -8, LX - 1, y, -7);
        b.put(Blocks.SPRUCE_FENCE, LX, y, -12);
        for (int i = 0; i < 4; i++) { // the strut under it
            b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), LX, y - 5 + i, -4 - i);
            if (i > 0) {
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), LX, y - 5 + i, -3 - i);
            }
        }
        for (int k = 8; k <= y - 2; k++) {
            b.put(chain(), LX, k, LINE);
        }
        b.put(Blocks.SPRUCE_PLANKS, LX, 7, LINE, LX - 1, 7, LINE, LX + 1, 7, LINE);
        b.put(standingBarrel(), LX, 6, LINE);
        b.mod(IE + "crate", LX - 1, 6, LINE);
        b.put(Blocks.HAY_BLOCK, LX + 1, 6, LINE);
        for (int z = 2; z <= 5; z++) {
            b.put(log(Direction.Axis.Z), LX, y, z);
        }
        b.put(Blocks.POLISHED_ANDESITE, LX, y - 1, 4, LX, y - 1, 5, LX, y - 2, 4, LX, y - 2, 5);
    }

    // --------------------------------------------------------------------------------------------- water and gears

    /** A water tower on four legs. It leaks from a spout into a stone trough, and turns the wheel there. */
    private static void waterTower(MixedBuild b) {
        for (int x = 7; x <= 13; x++) {
            for (int z = 6; z <= 12; z++) {
                final double d = Math.hypot(x - 10, z - 9);
                if (d < 2.6) {
                    b.put(Blocks.SPRUCE_PLANKS, x, 6, z);
                    for (int y = 7; y <= 10; y++) {
                        b.put(d < 1.6 ? Blocks.SPRUCE_PLANKS : y == 8 || y == 10 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS, x, y, z);
                    }
                }
                final double[] cap = {3.3, 2.3, 1.3, .5};
                for (int i = 0; i < cap.length; i++) {
                    if (d < cap[i] && d >= cap[i] - 1.4) {
                        final int dx = Math.abs(x - 10);
                        final int dz = Math.abs(z - 9);
                        final Direction in = dx > dz ? x < 10 ? Direction.EAST : Direction.WEST : z < 9 ? Direction.SOUTH : Direction.NORTH;
                        b.put(i == 3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : copper(x, i, z, in, Half.BOTTOM), x, 11 + i, z);
                    }
                }
            }
        }
        for (final int x : new int[]{8, 12}) {
            for (final int z : new int[]{7, 11}) {
                b.set(x, 0, z, stone(x, 0, z));
                for (int y = 1; y <= 6; y++) {
                    b.put(y == 1 ? Blocks.STONE_BRICKS.defaultBlockState() : log(Direction.Axis.Y), x, y, z);
                }
            }
        }
        for (int i = 9; i <= 11; i++) {
            b.put(topSlab(Blocks.SPRUCE_SLAB), i, 4, 11);
            b.put(log(Direction.Axis.X), i, 6, 7, i, 6, 11);
            b.put(log(Direction.Axis.Z), 8, 6, i - 2, 12, 6, i - 2);
        }
        // The leak: one spring in the tank, out over a lip, down into the trough.
        b.put(Blocks.SPRUCE_PLANKS, 9, 8, 7, 11, 8, 7, 9, 8, 8, 11, 8, 8, 10, 8, 9, 10, 7, 8, 10, 7, 7, 10, 9, 8);
        b.put(flow(0), 10, 8, 8);
        b.put(flow(1), 10, 8, 7);
        b.clear(10, 9, 7);
        for (int z = -2; z <= 7; z++) {
            for (int x = 9; x <= 11; x++) {
                b.set(x, 0, z, stone(x, 0, z));
                if (x != 10 || z == -2 || z == 7) {
                    b.set(x, 1, z, stone(x, 1, z));
                }
            }
        }
        for (int y = 8; y >= 1; y--) {
            b.put(flow(y == 8 ? 2 : 8), 10, y, 6);
        }
        for (int z = 5; z >= -1; z--) {
            b.put(flow(6 - z), 10, 1, z);
        }
        b.mod(C + "large_water_wheel[axis=x,extension=false]", 10, 3, 2);
        b.mod(C + "shaft[axis=x]", 11, 3, 2);
        b.set(12, 0, 2, stone(12, 0, 2));
        b.put(Blocks.STONE_BRICKS, 12, 1, 2);
        b.put(log(Direction.Axis.Y), 12, 2, 2, 12, 3, 2);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), 12, 1, 1);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 12, 1, 3);
    }

    /** The gear house between the wheel and the hall: 4 turns a minute become 32, down to the cellar, and up to the pulley. */
    private static void gears(MixedBuild b) {
        for (int x = 6; x <= 9; x++) {
            for (int z = 2; z <= 5; z++) {
                b.set(x, 0, z, stone(x, 0, z));
                b.set(x, 1, z, stone(x, 1, z));
                for (int y = 2; y <= 7; y++) {
                    if (x == 9 || z == 5) {
                        b.set(x, y, z, y == 7 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : x == 9 && z == 5 ? Blocks.STONE_BRICKS.defaultBlockState() : brick(x, y, z));
                    } else if (y < 7) {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
                b.put(Blocks.SPRUCE_PLANKS, x, LOFT, z);     // a terrace on its roof, in front of the loft
                if (x == 9 || z == 5) {
                    b.put(Blocks.SPRUCE_FENCE, x, LOFT + 1, z);
                }
            }
        }
        for (int x = 6; x <= 8; x++) {
            b.put(Blocks.GLASS_PANE, x, 4, 5);
        }
        b.put(Blocks.GLASS_PANE, 9, 5, 3, 9, 5, 4, 9, 4, 4);
        b.clearBox(5, 5, 2, 3, 3, 3);  // from the hall, between the two axles
        b.clearBox(5, 5, LOFT + 1, LOFT + 2, 2, 2);   // from the loft
        for (int y = LOFT + 1; y <= PULLEY; y++) {
            b.put(Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 8, y, 2);
            b.put(Blocks.SPRUCE_PLANKS, 8, y, 1);
        }
        b.mod(C + "andesite_encased_shaft[axis=x]", 9, 3, 2);
        b.mod(C + "large_cogwheel[axis=x]", 8, 3, 2, 7, 4, 3, 6, 5, 4);
        b.mod(C + "cogwheel[axis=x]", 8, 4, 3, 7, 5, 4, 6, 6, 3);
        b.mod(C + "gearbox[axis=y]", 5, 6, 3);
        b.mod(C + "gearbox[axis=x]", 5, 6, 2);
        for (int y = 5; y > CELLAR + 1; y--) {
            b.mod(C + "shaft[axis=y]", 5, y, 2);
        }
        b.mod(C + "gearbox[axis=x]", 5, CELLAR + 1, 2, 5, CELLAR + 1, 4);
        b.mod(C + "shaft[axis=z]", 5, CELLAR + 1, 3);
        for (int y = CELLAR + 2; y < PULLEY; y++) {
            b.mod(C + "shaft[axis=y]", 5, y, 4);
        }
        b.mod(C + "gearbox[axis=x]", 5, PULLEY, 4);
        for (int z = 3; z > LZ; z--) {
            b.mod(C + "shaft[axis=z]", 5, PULLEY, z);
        }
        b.mod(C + "gearbox[axis=y]", 5, PULLEY, LZ);
        b.mod(C + "shaft[axis=x]", 6, PULLEY, LZ);
        leverOnThePost(b, CELLAR + 2);
        leverOnThePost(b, HALL + 2);
        // In the loft it hangs from the beam under the axle to the pulley, with the gearshift on top: behind the post is the doorway
        // to the terrace. A sign on the post points it out.
        b.mod(C + "gearshift[axis=z,powered=false]", 5, PULLEY, 0);
        b.put(lever(AttachFace.CEILING, Direction.WEST), 5, PULLEY - 2, 0);
    }

    /**
     * A lever on the post beside the lift, in reach from the lift and from the floor, with a gearshift in the axle right behind the
     * post. Nothing may come between them: a torch or a repeater switches it in the middle of a tick, and then the lift falls apart
     * into blocks for a moment when somebody turns it round on its way.
     */
    private static void leverOnThePost(MixedBuild b, int y) {
        b.put(lever(AttachFace.WALL, Direction.NORTH), 5, y, 0);
        b.mod(C + "gearshift[axis=y,powered=false]", 5, y, 2);
    }

    private static BlockState lever(AttachFace on, Direction to) {
        return Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, on).setValue(BlockStateProperties.HORIZONTAL_FACING, to);
    }

    /** The platform, hanging under its pulley at the loft, with a barrel on it. */
    private static void lift(MixedBuild b) {
        b.mod(C + "rope_pulley[axis=x]", LX, PULLEY, LZ);
        for (int x = LX - 1; x <= LX + 1; x++) {
            for (int z = LZ - 1; z <= LZ + 1; z++) {
                b.put(topSlab(Blocks.SPRUCE_SLAB), x, LOFT, z);
            }
        }
        b.put(Blocks.STRIPPED_SPRUCE_LOG, LX, LOFT, LZ, LX, PULLEY - 1, LZ);
        for (int y = LOFT + 1; y < PULLEY - 1; y++) {
            b.put(Blocks.SPRUCE_FENCE, LX, y, LZ);
        }
        b.put(Blocks.SPRUCE_FENCE, LX + 1, LOFT + 1, LZ - 1, LX + 1, LOFT + 1, LZ + 1);
        b.put(standingBarrel(), LX + 1, LOFT + 1, LZ);
        b.glue(LX - 1, LX + 1, LOFT, PULLEY - 1, LZ - 1, LZ + 1);
    }

    /**
     * Worn signs on the post beside the gate: in the hall how the lift works, and in the loft that its lever hangs right above. That
     * one is of light wood, to stand out.
     */
    private static void signs(MixedBuild b) {
        b.sign(Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 4, 3, 1, "lift", 4);
        b.sign(Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 5, LOFT + 2, 0, "loft_lever", 4);
    }

    /** Down a chute from the barrel in the loft, along the hall, out through a hatch, and into the crate by the train. */
    private static void belt(MixedBuild b) {
        b.put(standingBarrel(), 3, LOFT + 1, 2);
        for (int y = 4; y <= LOFT; y++) {
            b.mod(C + "chute[facing=down,shape=normal,waterlogged=false]", 3, y, 2);
        }
        for (int x = 3; x > -2; x--) {
            b.mod(IE + "conveyor_basic[facing=west]", x, 2, 2);
        }
        for (int z = 2; z > -4; z--) {
            b.mod(IE + "conveyor_basic[facing=north]", -2, 2, z);
        }
        b.put(topSlab(Blocks.STONE_BRICK_SLAB), -2, 3, NORTH);
        b.mod(IE + "conveyor_basic[facing=east]", -2, 2, -4, -1, 2, -4, 0, 2, -4);
        b.mod(IE + "crate", 1, 2, -4);
    }

    // --------------------------------------------------------------------------------------------- under the floor

    /** The cargo cellar under the whole hall, on brick pillars. */
    private static void cellar(MixedBuild b) {
        for (int x = -7; x <= 10; x++) {
            for (int z = -4; z <= 8; z++) {
                final boolean tower = x > EAST && z > 5;
                if (tower) {
                    continue;
                }
                final boolean wall = x == -7 || x == 10 || z == -4 || z == 8 || x > EAST && z == 5;
                b.set(x, CELLAR, z, any(x, 7, z, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE));
                for (int y = CELLAR + 1; y < 0; y++) {
                    if (wall) {
                        b.set(x, y, z, stone(x, y, z));
                    } else {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
                if (!b.has(x, 0, z)) {
                    b.set(x, 0, z, stone(x, 0, z));
                }
            }
        }
        for (final int x : new int[]{-3, 1}) {
            for (final int z : new int[]{0, 4}) {
                for (int y = CELLAR + 1; y < 0; y++) {
                    b.put(y == CELLAR + 1 ? Blocks.POLISHED_ANDESITE : Blocks.BRICKS, x, y, z);
                }
                b.put(stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.TOP), x + 1, -1, z);
                b.put(stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.TOP), x - 1, -1, z);
                b.put(stair(Blocks.BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, -1, z - 1);
                b.put(stair(Blocks.BRICK_STAIRS, Direction.NORTH, Half.TOP), x, -1, z + 1);
            }
        }
    }

    private static void cellarGoods(MixedBuild b) {
        final int f = CELLAR + 1;
        b.mod(IE + "crate", -6, f, -3, -5, f, -3, -6, f + 1, -3, 9, f, 3);
        b.mod(IE + "reinforced_crate", -6, f, -2);
        b.mod(IE + "metal_barrel", 9, f, 4, 8, f, 4, 9, f + 1, 4);
        b.put(standingBarrel(), -4, f, -3, 3, f, -3, 4, f, -3, 3, f + 1, -3);
        b.put(lying(Direction.EAST), -6, f, 2, -6, f, 3, -6, f + 1, 2);
        b.put(Blocks.HAY_BLOCK, 1, f, -3, 0, f, -3, 0, f + 1, -3);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 3, f, 7);
        b.data(3, f, 7, lootChest("skyseed:chests/freight_scrap"));
        b.put(Blocks.COBWEB, -6, -1, -3, 4, -1, 7, -1, -1, -3, 9, -1, -3);
        b.put(Blocks.PODZOL, 4, CELLAR, 6, -6, CELLAR, 0);
        b.put(Blocks.BROWN_MUSHROOM, 4, f, 6, -6, f, 0);
        b.put(hangingLantern(), -1, -1, 2, 3, -1, 1);
    }

    /** The loft: the station master's desk, the barrel over the chute, and sacks. */
    private static void loft(MixedBuild b) {
        final int f = LOFT + 1;
        b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.TOP), 0, f, -2);
        b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.TOP), -1, f, -2);
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), 0, f, -1);
        b.put(candles(Blocks.WHITE_CANDLE, 2), -1, f + 1, -2);
        b.mod(C + "desk_bell[facing=up,powered=false,waterlogged=false]", 0, f + 1, -2);
        b.put(Blocks.BOOKSHELF, 1, f, -2, 1, f + 1, -2);
        b.put(Blocks.CARTOGRAPHY_TABLE, 2, f, -2);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 4, f, -2);
        b.data(4, f, -2, lootChest("skyseed:chests/freight_scrap"));
        b.put(Blocks.WHITE_WOOL, 4, f, 6, 4, f + 1, 6);
        b.put(Blocks.WHITE_CARPET, 4, f + 2, 6);
        b.mod(IE + "crate", 4, f, 5);
        b.put(hangingLantern(), 2, EAVES - 1, -2, 3, EAVES - 1, 2); // the beams are low: only over something nobody walks through
        b.put(Blocks.COBWEB, 0, EAVES + 1, -2, 4, EAVES, 6);
        // A desk in the pulley room, for whoever steered the crane.
        b.put(standingBarrel(), 6, PULLEY + 1, 0);
        b.put(Blocks.COBWEB, 8, PULLEY + 3, -2);
    }

    // --------------------------------------------------------------------------------------------------- the ruin

    /** The west end has come down: no roof, no loft, half its walls. Two rafters still reach out. */
    private static void ruin(MixedBuild b) {
        final int[] left = {3, 4, 6, 9, 11};                                // how high the walls still are, from the west
        for (int x = WEST; x <= -4; x++) {
            for (int z = NORTH; z <= SOUTH; z++) {
                if (x > WEST && z > NORTH && z < SOUTH) {
                    continue;
                }
                final int high = x == WEST ? 2 + scatter(x, 1, z, 3) + (z == NORTH || z == SOUTH ? 2 : 0) : left[x - WEST] + scatter(x, 2, z, 2) - (z == SOUTH ? 1 : 0);
                for (int y = high + 1; y <= EAVES + 5; y++) {
                    b.clear(x, y, z);
                }
            }
        }
        b.put(log(Direction.Axis.X), -4, EAVES, NORTH, -5, EAVES, NORTH, -4, EAVES, SOUTH);
        b.put(log(Direction.Axis.X), -4, LOFT, 0, -5, LOFT, 0, -4, LOFT, 4, -5, LOFT, 2, -4, LOFT, 2);
        b.clear(-7, LOFT, 2, -6, LOFT, 2);
        b.put(topSlab(Blocks.SPRUCE_SLAB), -4, LOFT, 1, -4, LOFT, 3);
        for (final int[] h : new int[][]{{-7, -2, 1}, {-7, 5, 2}, {-7, 6, 3}, {-6, 6, 2}, {-6, 5, 1}, {-7, 4, 1}, {-9, 3, 1}, {-9, 5, 2}, {-9, 6, 1}}) {
            for (int y = 2; y < 2 + h[2]; y++) {
                b.set(h[0], h[0] == -9 ? y - 1 : y, h[1], scatter(h[0], y, h[1], 3) == 0 ? stone(h[0], y, h[1]) : brick(h[0], y, h[1]));
            }
        }
        b.put(copper(0, 0, 0, Direction.EAST, Half.BOTTOM), -6, 4, 6, -5, 2, 5);
        b.put(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, -7, 3, 4, -6, 3, 5, -10, 1, 4);
    }

    /** What stands in the open west end: goods; the counter where tickets were sold; or the beds of the crew. */
    private static void bay(MixedBuild b, Bay look) {
        switch (look) {
            case GOODS -> {
                b.mod(IE + "crate", -5, 2, 0, -6, 2, 0, -5, 3, 0);
                b.put(standingBarrel(), -7, 2, 1, -6, 2, 1);
                b.put(Blocks.HAY_BLOCK, -4, 2, 0);
                b.put(Blocks.WHITE_WOOL, -7, 2, 2, -7, 2, 3);
                b.put(Blocks.WHITE_CARPET, -7, 3, 3, -6, 2, 3);
            }
            case TICKETS -> {
                for (int z = -1; z <= 3; z++) {
                    b.put(z % 2 == 0 ? topSlab(Blocks.DARK_OAK_SLAB) : Blocks.DARK_OAK_PLANKS.defaultBlockState(), -6, 2, z);
                }
                b.put(Blocks.IRON_BARS, -6, 3, -1, -6, 3, 1, -6, 3, 3);
                b.mod(C + "desk_bell[facing=up,powered=false,waterlogged=false]", -6, 3, 0);
                b.put(candles(Blocks.CANDLE, 2), -6, 3, 2);
                b.put(Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), -7, 2, 0);
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), -4, 2, 0, -4, 2, 1);
            }
            case BUNKS -> {
                b.put(topSlab(Blocks.SPRUCE_SLAB), -7, 2, 0, -6, 2, 0, -7, 2, 2, -6, 2, 2);
                b.put(Blocks.GRAY_CARPET, -7, 3, 0, -6, 3, 0, -6, 3, 2);
                b.put(Blocks.WHITE_CARPET, -7, 3, 2);
                b.put(skull(Blocks.SKELETON_SKULL, Direction.EAST), -4, 3, 1);
                b.put(standingBarrel(), -4, 2, 1);
                b.put(Blocks.SOUL_LANTERN, -4, 2, 0);
            }
        }
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), -4, 2, 3);
        b.data(-4, 2, 3, lootChest("skyseed:chests/freight_scrap"));
    }

    // --------------------------------------------------------------------------------------------------- the train

    /** What the line brought last: a steam engine that still smokes; one that burst; or a coach with the lights on. */
    private static void train(MixedBuild b, Train look) {
        b.mod(C + "small_bogey[axis=x,waterlogged=false]", -12, 2, LINE, -9, 2, LINE, -6, 2, LINE);
        b.mod(C + "andesite_casing", -11, 2, LINE, -10, 2, LINE, -8, 2, LINE);
        b.mod(C + "railway_casing", -7, 2, LINE);
        for (int x = -13; x <= -5; x++) {
            b.put(Blocks.POLISHED_BLACKSTONE, x, 3, LINE - 1, x, 3, LINE, x, 3, LINE + 1);
        }
        steps(b, look == Train.COACH ? -8 : -6);
        if (look == Train.COACH) {
            coach(b);
            return;
        }
        for (int x = -13; x <= -8; x++) { // the boiler
            final boolean band = x == -13 || x == -10;
            for (int y = 4; y <= 6; y++) {
                for (int z = LINE - 1; z <= LINE + 1; z++) {
                    if (y != 5 && z != LINE) {
                        final Direction in = z < LINE ? Direction.SOUTH : Direction.NORTH;
                        b.put(stair(band ? Blocks.POLISHED_BLACKSTONE_STAIRS : Blocks.WAXED_CUT_COPPER_STAIRS, in, y == 4 ? Half.TOP : Half.BOTTOM), x, y, z);
                    } else if ((y != 5 || z != LINE) && band) {
                        b.put(Blocks.POLISHED_BLACKSTONE_BRICKS, x, y, z);
                    } else if (y != 5 || z != LINE) {
                        b.mod(C + "copper_casing", x, y, z);
                    } else {
                        b.put(Blocks.BLACKSTONE, x, y, z);
                    }
                }
            }
        }
        b.put(Blocks.POLISHED_BLACKSTONE_BRICKS, -13, 5, LINE);
        b.put(Blocks.LANTERN, -13, 7, LINE);
        b.put(Blocks.POLISHED_BLACKSTONE_BRICKS, -12, 7, LINE);
        b.put(Blocks.CAMPFIRE, -12, 8, LINE);
        b.mod(C + "brass_casing", -10, 7, LINE);
        b.put(Blocks.WAXED_CUT_COPPER_SLAB, -9, 7, LINE);
        for (int x = -7; x <= -5; x++) { // the cab
            for (final int z : new int[]{LINE - 1, LINE + 1}) {
                b.put(Blocks.GREEN_TERRACOTTA, x, 4, z);
                b.put(x == -6 ? Blocks.AIR : Blocks.GREEN_TERRACOTTA, x, 5, z, x, 6, z);
            }
            for (int z = LINE - 1; z <= LINE + 1; z++) {
                b.put(Blocks.MANGROVE_SLAB, x, 7, z);
            }
        }
        b.put(Blocks.AIR, -6, 4, LINE + 1);
        b.put(Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -7, 4, LINE);
        b.put(Blocks.GLASS_PANE, -7, 5, LINE, -7, 6, LINE);
        if (look == Train.WRECK) {
            b.clear(-11, 6, LINE - 1, -11, 6, LINE, -11, 6, LINE + 1, -10, 6, LINE, -10, 6, LINE + 1, -11, 5, LINE + 1, -10, 5, LINE + 1, -12, 6, LINE + 1, -12, 8, LINE, -12, 7, LINE, -10, 7, LINE, -9, 7, LINE,
                    -9, 6, LINE + 1, -9, 5, LINE + 1, -9, 6, LINE);
            b.put(Blocks.MAGMA_BLOCK, -11, 5, LINE, -10, 5, LINE);
            b.put(Blocks.COAL_BLOCK, -9, 5, LINE);
            b.put(Blocks.CAMPFIRE, -10, 6, LINE);
            b.put(Blocks.BLACKSTONE_SLAB, -12, 1, LINE + 2, -9, 1, LINE + 2);
            b.put(stair(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.WEST, Half.BOTTOM), -11, 1, LINE + 2);
            b.mod(C + "copper_casing", -10, 1, LINE + 2);
            b.put(Blocks.POLISHED_BLACKSTONE_WALL, -11, 1, LINE - 2);
            b.clear(-5, 7, LINE + 1, -6, 7, LINE + 1);
        }
    }

    /** Two steps from the platform up to the floor of a carriage. */
    private static void steps(MixedBuild b, int x) {
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), x, 2, LINE + 3, x, 3, LINE + 2);
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), x, 2, LINE + 2);
    }

    private static void coach(MixedBuild b) {
        for (int x = -13; x <= -5; x++) {
            final boolean end = x == -13 || x == -5;
            for (int z = LINE - 1; z <= LINE + 1; z++) {
                b.put(Blocks.DARK_OAK_PLANKS, x, 3, z);
                final boolean side = z != LINE;
                if (side || end) {
                    final boolean door = z == LINE && end || side && z > LINE && x == -8;
                    b.put(door ? Blocks.AIR : Blocks.RED_TERRACOTTA, x, 4, z);
                    b.put(door ? Blocks.AIR.defaultBlockState() : end || x == -9 || x == -11 || x == -7 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState(), x, 5, z);
                    b.put(Blocks.DARK_OAK_PLANKS, x, 6, z);
                }
                b.put(side ? stair(Blocks.MANGROVE_STAIRS, z < LINE ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM) : Blocks.MANGROVE_PLANKS.defaultBlockState(), x, 7, z);
            }
            if (!end && x % 3 == 0) {
                b.put(hangingLantern(), x, 6, LINE);
            }
        }
        b.put(Blocks.POLISHED_BLACKSTONE_WALL, -12, 8, LINE);
        b.clear(-8, 7, LINE - 1, -7, 7, LINE - 1);
    }

    /** The flat wagon by the crate, and what is on it. */
    private static void wagon(MixedBuild b, Load look) {
        b.mod(C + "small_bogey[axis=x,waterlogged=false]", -1, 2, LINE, 3, 2, LINE);
        b.mod(C + "andesite_casing", 0, 2, LINE, 1, 2, LINE, 2, 2, LINE, -2, 2, LINE);
        for (int x = -3; x <= 4; x++) {
            b.put(Blocks.SPRUCE_PLANKS, x, 3, LINE - 1, x, 3, LINE, x, 3, LINE + 1);
        }
        switch (look) {
            case LOGS -> {
                for (int x = -2; x <= 3; x++) {
                    final BlockState bark = (x < 3 ? Blocks.SPRUCE_LOG : Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
                    b.put(bark, x, 4, LINE - 1, x, 4, LINE);
                    if (x > -2) {
                        b.put(bark, x, 4, LINE + 1, x, 5, LINE);
                    }
                }
                b.put(Blocks.SPRUCE_FENCE, -3, 4, LINE - 1, -3, 4, LINE + 1, 4, 4, LINE - 1, 4, 4, LINE + 1);
            }
            case WHEEL -> {
                b.mod(C + "large_water_wheel[axis=z,extension=false]", 1, 6, LINE);
                b.put(Blocks.SPRUCE_PLANKS, -2, 4, LINE, 4, 4, LINE);
                b.put(Blocks.SPRUCE_FENCE, 1, 4, LINE - 1, 1, 5, LINE - 1, 1, 4, LINE + 1, 1, 5, LINE + 1);
                b.mod(C + "shaft[axis=z]", 1, 6, LINE - 1, 1, 6, LINE + 1);
            }
            case CAGE -> {
                for (int x = -1; x <= 3; x++) {
                    for (int z = LINE - 1; z <= LINE + 1; z++) {
                        if (x == -1 || x == 3 || z != LINE) {
                            b.put(Blocks.IRON_BARS, x, 4, z, x, 5, z);
                        }
                        b.put(Blocks.DARK_OAK_SLAB, x, 6, z);
                    }
                }
                b.clear(1, 4, LINE + 1, 1, 5, LINE + 1, 2, 5, LINE + 1, 2, 6, LINE + 1);
                b.put(Blocks.HAY_BLOCK, 2, 4, LINE);
                b.put(Blocks.BONE_BLOCK, 0, 4, LINE);
                b.put(chain(), 1, 5, LINE);
            }
        }
    }

    /** A covered wagon that left the rails: its front still stands on them, its tail lies in the gravel. */
    private static void boxcar(MixedBuild b) {
        b.mod(C + "small_bogey[axis=x,waterlogged=false]", 7, 2, LINE);
        for (int x = 6; x <= 12; x++) {
            final int down = x < 9 ? 0 : 1;                                // the tail is a step lower and a step aside
            final int zz = LINE + (x < 9 ? 0 : 1);
            final int f = 3 - down;
            for (int z = zz - 1; z <= zz + 1; z++) {
                b.put(Blocks.SPRUCE_PLANKS, x, f, z);
                final boolean end = x == 6 || x == 12;
                if (z != zz || end) {
                    final boolean post = end && z != zz || x == 9;
                    for (int y = f + 1; y <= f + 2; y++) {
                        b.put(post ? log(Direction.Axis.Y) : scatter(x, y, z, 4) == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.BLUE_TERRACOTTA.defaultBlockState(), x, y, z);
                    }
                }
                if (x > 8) {
                    b.put(z == zz ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : stair(Blocks.DARK_OAK_STAIRS, z < zz ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM), x, f + 3, z);
                }
            }
        }
        b.clear(7, 4, LINE + 1, 7, 5, LINE + 1, 8, 4, LINE + 1, 8, 5, LINE + 1, 11, 5, LINE + 2, 10, 5, LINE + 2);
        steps(b, 8);
        b.put(standingBarrel(), 10, 3, LINE + 1);
        b.put(Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST), 11, 1, LINE + 3);
        b.put(Blocks.HAY_BLOCK, 12, 1, LINE + 3);
        b.set(11, 0, LINE + 3, stone(11, 0, 1));
    }

    // --------------------------------------------------------------------------------------------------- the yard

    /** South of the hall: stacks of goods under a lamp; spare rails and wheels; or the grave of the last driver. */
    private static void yard(MixedBuild b, Yard look) {
        for (int x = -8; x <= 4; x++) {
            for (int z = SOUTH + 1; z <= 12; z++) {
                if (scatter(x, 5, z, 5) < 3 && Math.hypot(x + 2, (z - 9) * 1.6) < 7) {
                    b.put(any(x, 0, z, Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.ANDESITE, Blocks.DIRT_PATH), x, 0, z);
                }
            }
        }
        switch (look) {
            case STACKS -> {
                b.put(standingBarrel(), -6, 1, 10, -5, 1, 10, -5, 2, 10);
                b.put(lying(Direction.SOUTH), -4, 1, 10, -6, 1, 9);
                b.mod(IE + "crate", -2, 1, 11, -1, 1, 11, -2, 2, 11);
                b.put(Blocks.HAY_BLOCK, -3, 1, 11);
                lamp(b, 1, 11);
            }
            case SPARES -> {
                for (int x = -6; x <= -1; x++) {
                    b.mod(C + "track[shape=xo,turn=false,waterlogged=false]", x, 1, 10);
                }
                b.mod(C + "small_bogey[axis=x,waterlogged=false]", -3, 2, 10);
                b.put(Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 1, 1, 10, 1, 1, 11, 2, 1, 10, 2, 1, 11, 1, 2, 10, 1, 2, 11);
                b.mod(C + "large_cogwheel[axis=y]", -5, 1, 12);
                lamp(b, -8, 9);
            }
            case GRAVE -> {
                b.put(Blocks.PODZOL, -4, 0, 10, -3, 0, 10, -4, 0, 11, -3, 0, 11, -5, 0, 10, -5, 0, 11);
                b.put(Blocks.MOSS_CARPET, -4, 1, 10, -3, 1, 10);
                b.put(Blocks.CHISELED_STONE_BRICKS, -6, 1, 10);
                b.put(Blocks.STONE_BRICK_SLAB, -6, 2, 10);
                b.put(Blocks.SOUL_LANTERN, -6, 1, 11);
                b.put(Blocks.POPPY, -4, 1, 11);
                for (int x = -7; x <= -2; x++) {
                    if (x != -3) {
                        b.put(Blocks.SPRUCE_FENCE, x, 1, 12);
                    }
                }
                b.put(Blocks.SPRUCE_FENCE, -7, 1, 11, -7, 1, 9);
                for (int y = 1; y <= 5; y++) {
                    b.put(Blocks.SPRUCE_LOG, 1, y, 11);
                }
                b.put(Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), 0, 4, 11, 2, 5, 11, -1, 5, 11);
                b.put(Blocks.SPRUCE_FENCE, 3, 6, 11, 1, 6, 11, -1, 6, 11);
            }
        }
    }

    private static void lamp(MixedBuild b, int x, int z) {
        b.put(Blocks.COBBLESTONE_WALL, x, 1, z);
        b.put(Blocks.SPRUCE_FENCE, x, 2, z, x, 3, z);
        b.put(Blocks.LANTERN, x, 4, z);
    }

    /** Air in every room, and over everything that stands outside. */
    private static void rooms(MixedBuild b) {
        for (int x = WEST; x < EAST; x++) {
            for (int z = NORTH + 1; z < SOUTH; z++) {
                for (int y = 2; y <= EAVES; y++) {
                    b.blocks.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int x = -13; x <= 13; x++) {
            for (int z = -12; z <= 12; z++) {
                if (b.has(x, 0, z) || b.has(x, 1, z)) {
                    for (int y = 1; y <= 7; y++) {
                        b.blocks.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }
}
