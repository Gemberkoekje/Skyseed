package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/** The open yards of the bastion, eleven by eleven, hanging off the island on a footing that gets smaller further down. */
final class BastionYards {
    private BastionYards() {}

    private static final int END = 10;
    private static final int MID = 5;

    /** Floor, footing and a low old wall all round, with an opening in it on every side in {@code open}. */
    private static Draft yard(Direction... open) {
        final Draft d = new Draft();
        d.pave(0, END, 0, 0, END);
        d.footing(0, END, -1, 0, END, 4);
        d.stump(5, 5, -5, 5);
        d.stump(3, 5, -4, 3);
        d.stump(6, 7, -4, 4);
        for (int i = 0; i <= END; i++) {
            for (final int[] at : new int[][]{{i, 0}, {i, END}, {0, i}, {END, i}}) {
                d.battlement(at[0], 1, at[1], i);
            }
        }
        for (final int[] at : new int[][]{{0, 0}, {END, 0}, {0, END}, {END, END}}) {
            d.clear(at[0], at[0], 1, 2, at[1], at[1]);
            d.pillar(at[0], at[1], 1, 3);
            d.set(at[0], 4, at[1], CARVED);
            d.set(at[0], 5, at[1], SLAB);
        }
        for (final Direction way : open) {
            opening(d, way);
        }
        return d;
    }

    /** An opening three wide between two posts, one with a lantern. The dock itself is the last thing to be set. */
    private static void opening(Draft d, Direction way) {
        final int x = way == W ? 0 : way == E ? END : MID;
        final int z = way == N ? 0 : way == S ? END : MID;
        final int ax = Math.abs(way.getStepZ());
        final int az = Math.abs(way.getStepX());
        for (int i = -1; i <= 1; i++) {
            d.clear(x + i * ax, x + i * ax, 1, 2, z + i * az, z + i * az);
        }
        for (int i = -2; i <= 2; i += 4) {
            d.pillar(x + i * ax, z + i * az, 1, 2);
            d.set(x + i * ax, 3, z + i * az, CARVED);
            d.set(x + i * ax, 4, z + i * az, (i < 0) == (way == N || way == E) ? LAMP : SLAB);
        }
    }

    /** Finishes a yard: it hangs on by its west side and leads on at every side in {@code out}. */
    private static Built done(Draft d, Direction... out) {
        d.lastDock(0, 0, MID);
        for (final Direction way : out) {
            d.dock(way == E ? END : MID, 0, way == N ? 0 : way == S ? END : MID, way, NEXT);
        }
        return d.built();
    }

    /** Three stalls for hoglins under a wooden roof, with a trough and a place to tie them up. */
    static Built stable() {
        final Draft d = yard(W, E);
        for (int x = 0; x <= END; x++) {
            d.clear(x, x, 1, 5, 0, 0);
            d.bricks(x, x, 1, 4, 0, 0);
            d.set(x, 5, 0, x % 5 == 0 ? CARVED : SLAB);
        }
        for (int x = 1; x <= 9; x++) { // the roof slopes to the front, and one corner has come down
            for (int z = 1; z <= 4; z++) {
                if (x < 8 || z < 3) {
                    d.set(x, z < 3 ? 5 : 4, z, z == 2 || z == 4 ? PLANK_SLAB : StructureParts.topSlab(Blocks.CRIMSON_SLAB));
                }
            }
        }
        for (final int x : new int[]{1, 4, 7}) {
            d.fill(x, x, 1, 3, 3, 3, STEM);
            d.fill(x, x, 1, 1, 1, 2, FENCE);
            d.fill(x, x, 2, 2, 1, 2, FENCE);
            d.set(x, 3, 4, FENCE);
            d.set(x, 4, 3, STEM);
        }
        d.fill(9, 9, 1, 2, 3, 3, STEM);
        d.set(9, 3, 3, PLANK_SLAB);
        for (final int x : new int[]{2, 5}) {
            d.set(x, 1, 3, FENCE);
            d.set(x + 1, 1, 3, Blocks.CRIMSON_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, S).setValue(FenceGateBlock.OPEN, x == 2));
        }
        for (int x = 2; x <= 9; x++) {
            for (int z = 1; z <= 3; z++) {
                if (x != 4 && x != 7 && StructureParts.scatter(x, 2, z, 4) != 0) {
                    d.set(x, 0, z, NYLIUM);
                }
            }
        }
        d.set(2, 1, 1, CUSHION);
        d.set(5, 1, 1, CUSHION);
        d.set(6, 1, 1, ROOTS);
        d.set(8, 1, 1, CUSHION);
        d.set(9, 1, 1, CUSHION);
        d.set(8, 2, 1, PLANK_SLAB);
        d.set(3, 1, 2, ROOTS);
        d.set(8, 1, 2, ROOTS);
        for (final int x : new int[]{2, 5, 8}) {
            d.set(x, 3, 0, BARS);
        }
        d.set(3, 3, 2, HANGING_LAMP);
        d.set(3, 4, 2, CHAIN);
        // the trough, and a rail to tie them to
        d.fill(2, 4, 1, 1, 8, 8, TILES.defaultBlockState());
        for (int x = 2; x <= 4; x++) {
            d.step(TILES, x, 1, 9, S);
            d.set(x, 1, 8, x == 3 ? CUSHION : SLAB);
        }
        d.fill(7, 7, 1, 1, 7, 7, FENCE);
        d.fill(9, 9, 1, 1, 7, 7, FENCE);
        d.set(8, 1, 7, FENCE);
        d.set(8, 1, 9, StructureParts.standingBarrel());
        d.set(9, 1, 9, StructureParts.standingBarrel());
        d.set(9, 2, 9, StructureParts.candles(Blocks.CANDLE, 2));
        return done(d, E);
    }

    /** A garden of crimson with a great fungus in it. */
    static Built garden() {
        final Draft d = yard(W, N, S);
        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 9; z++) {
                final boolean path = x >= 4 && x <= 6 || z >= 4 && z <= 6 && x < 7;
                if (!path) {
                    d.set(x, 0, z, NYLIUM);
                    final int grows = StructureParts.scatter(x, 3, z, 6);
                    if (grows < 2) {
                        d.set(x, 1, z, ROOTS);
                    } else if (grows == 2) {
                        d.set(x, 1, z, Blocks.CRIMSON_FUNGUS.defaultBlockState());
                    }
                }
            }
        }
        // the great fungus
        final BlockState wood = Blocks.CRIMSON_STEM.defaultBlockState();
        d.fill(8, 8, 1, 7, 5, 5, wood);
        d.set(8, 1, 4, StructureParts.along(Blocks.CRIMSON_STEM, Direction.Axis.Z));
        d.set(8, 1, 6, StructureParts.along(Blocks.CRIMSON_STEM, Direction.Axis.Z));
        d.set(7, 1, 5, StructureParts.along(Blocks.CRIMSON_STEM, Direction.Axis.X));
        for (int x = 6; x <= 10; x++) {
            for (int z = 3; z <= 7; z++) {
                final int far = Math.max(Math.abs(x - 8), Math.abs(z - 5));
                final boolean corner = Math.abs(x - 8) == 2 && Math.abs(z - 5) == 2;
                if (!corner && (far < 2 || StructureParts.scatter(x, 8, z, 6) != 0)) {
                    d.set(x, far == 2 ? 6 : 7, z, CUSHION);
                    if (far == 2 && StructureParts.scatter(x, 1, z, 3) == 0) {
                        d.set(x, 5, z, CUSHION);
                        d.set(x, 4, z, Blocks.WEEPING_VINES.defaultBlockState());
                    }
                    if (far <= 1 && (x == 8 || z == 5)) {
                        d.set(x, 8, z, CUSHION);
                    }
                }
            }
        }
        d.set(7, 6, 4, Blocks.SHROOMLIGHT.defaultBlockState());
        d.set(9, 6, 6, Blocks.SHROOMLIGHT.defaultBlockState());
        d.set(7, 6, 5, CUSHION);
        d.set(8, 6, 4, CUSHION);
        d.set(8, 6, 6, CUSHION);
        d.set(9, 6, 5, CUSHION);
        // benches along the path
        d.step(WOOD_STAIRS, 3, 1, 3, W);
        d.step(WOOD_STAIRS, 3, 1, 7, W);
        d.brazier(5, 1, 5);
        d.step(5, 1, 4, S);
        d.step(5, 1, 6, N);
        d.step(4, 1, 5, E);
        d.step(6, 1, 5, W);
        return done(d, N, S);
    }

    /** Where they practise with the crossbow: targets against a high wall, and racks for the arms. */
    static Built drill() {
        final Draft d = yard(W, E, N);
        for (int x = 0; x <= END; x++) {
            final int top = Math.abs(x - 5) == 5 ? 6 : 5;
            d.clear(x, x, 1, 5, END, END);
            d.old(x, END, 1, top);
            d.set(x, 1, 9, BRICK);
            d.step(x, 2, 9, S);
        }
        for (final int x : new int[]{0, 10}) {
            d.fill(x, x, 2, 5, END, END, BASALT);
            d.set(x, 6, END, CARVED);
            d.set(x, 7, END, POST);
            d.clear(x, x, 1, 2, 9, 9);
            d.brick(x, 1, 9);
        }
        for (final int x : new int[]{2, 5, 8}) {
            d.set(x, 2, 9, STEM);
            d.set(x, 3, 9, Blocks.TARGET.defaultBlockState());
        }
        d.banner(3, 4, 9, N);
        d.banner(7, 4, 9, N);
        for (int z = 1; z <= 8; z++) { // lanes
            d.set(3, 0, z, z == 5 ? CARVED : BRICK);
            d.set(7, 0, z, z == 5 ? CARVED : BRICK);
        }
        for (final int x : new int[]{1, 9}) { // the racks
            d.set(x, 1, 1, STEM);
            d.set(x, 2, 1, PLANK_SLAB);
            d.fill(x, x, 1, 2, 2, 2, FENCE);
            d.set(x, 3, 2, x == 1 ? LAMP : PLANK_SLAB);
        }
        d.set(2, 1, 1, Blocks.FLETCHING_TABLE.defaultBlockState());
        d.set(8, 1, 1, StructureParts.standingBarrel());
        d.set(1, 1, 8, CUSHION);
        return done(d, E, N);
    }

    /** A well of lava. It runs away under the floor and out of the mouth of a great face, down into the void. */
    static Built well() {
        final Draft d = yard(W, N, S);
        for (int x = 2; x <= 8; x++) {
            for (int z = 2; z <= 8; z++) {
                final int far = Math.max(Math.abs(x - 5), Math.abs(z - 5));
                final boolean corner = Math.abs(x - 5) == 3 && Math.abs(z - 5) == 3;
                if (far == 3 && !corner && (Math.abs(x - 5) == 3 ? Math.abs(z - 5) : Math.abs(x - 5)) < 2) {
                    d.step(x, 1, z, x == 2 ? E : x == 8 ? W : z == 2 ? S : N);
                } else if (far == 2) {
                    d.set(x, 1, z, Math.abs(x - 5) == Math.abs(z - 5) ? CARVED : BRICK);
                }
            }
        }
        d.fill(5, 5, 1, 4, 5, 5, BASALT);
        d.set(5, 5, 5, LAVA);
        for (final int[] at : new int[][]{{3, 3}, {7, 3}, {3, 7}, {7, 7}}) {
            d.fill(at[0], at[0], 2, 4, at[1], at[1], POST);
            d.set(at[0], 5, at[1], CARVED);
            d.set(at[0], 6, at[1], SLAB);
        }
        // the face on the far side, and the channel to its mouth
        for (int z = 2; z <= 8; z++) {
            d.clear(END, END, 1, 5, z, z);
            d.old(END, z, 1, Math.abs(z - 5) == 3 ? 4 : 6);
        }
        d.bricks(9, 9, -2, -1, 3, 7);
        d.bricks(END, END, -2, 0, 3, 7);
        d.face(END, 2, 5, E);
        d.set(END, -1, 5, LAVA);
        d.set(9, -1, 5, LAVA);
        d.set(END, 0, 5, SLAB_TOP);
        return done(d, N, S);
    }

    /** A yard of which half fell into the void. What is left still leads on to the north. */
    static Built fallen() {
        final Draft d = yard(W, N);
        d.cliff(11, 11, 7);
        d.cliff(11.5, 6, 3.6);
        // a column that came down across the edge
        d.fill(3, 6, 1, 1, 3, 3, StructureParts.along(Blocks.POLISHED_BASALT, Direction.Axis.X));
        d.clear(5, 1, 3);
        d.set(2, 1, 3, CARVED);
        d.set(2, 1, 8, BRICK);
        d.set(1, 1, 8, SLAB);
        d.set(3, 1, 7, SLAB);
        d.set(1, 0, 2, NYLIUM);
        d.set(1, 0, 3, NYLIUM);
        d.set(2, 0, 2, NYLIUM);
        d.set(1, 1, 2, Blocks.CRIMSON_FUNGUS.defaultBlockState());
        d.set(2, 1, 2, ROOTS);
        d.set(8, 1, 1, GILDED);
        d.flap(1, 1, 7, S, Half.BOTTOM, false);
        return done(d, N);
    }
}
