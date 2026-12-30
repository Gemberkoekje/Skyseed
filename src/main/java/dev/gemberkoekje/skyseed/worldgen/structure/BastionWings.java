package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** The closed halls of the bastion. Each is a dead end with its door in the west: barracks, armoury, shrine and stores. */
final class BastionWings {
    private BastionWings() {}

    /** Floor, footing and walls of a hall from x = 1 to {@code x1 - 1}; round it is one row for pillars and eaves. */
    private static Draft hall(int x1, int z1, int top) {
        final Draft d = new Draft();
        final int mid = z1 / 2;
        d.pave(1, x1 - 1, 0, 1, z1 - 1);
        d.footing(1, x1 - 1, -1, 1, z1 - 1, 3);
        d.stump(x1 / 2, mid, -4, 4);
        d.stump(x1 / 2 + 2, mid, -4, 3);
        d.walls(1, x1 - 1, 1, top, 1, z1 - 1);
        for (int i = -2; i <= 2; i++) {
            d.brick(0, 0, mid + i);
        }
        d.corbel(0, -1, mid - 1, E);
        d.corbel(0, -1, mid, E);
        d.corbel(0, -1, mid + 1, E);
        d.doorway(1, 0, mid, W);
        for (int i = -2; i <= 2; i += 4) {
            d.pillar(0, mid + i, 1, 4);
            d.set(0, 5, mid + i, CARVED);
        }
        d.set(0, 5, mid - 1, SLAB_TOP);
        d.set(0, 5, mid, GILDED);
        d.set(0, 5, mid + 1, SLAB_TOP);
        return d;
    }

    /** Pillars against the outside, from a corbel below the floor up to {@code top}. */
    private static void ribs(Draft d, int z1, int top, int... xs) {
        for (final int x : xs) {
            for (final int z : new int[]{0, z1}) {
                d.corbel(x, 0, z, z == 0 ? S : N);
                d.fill(x, x, 1, top, z, z, BASALT);
                d.step(x, top + 1, z, z == 0 ? S : N);
            }
        }
    }

    /** Long and low under a steep roof, with sleeping places down both sides and a hearth at the end. */
    static Built barracks() {
        final Draft d = hall(12, 8, 4);
        for (int x = 0; x <= 12; x++) {
            for (int k = 0; k <= 3; k++) {
                final boolean gone = x >= 7 && x <= 9 && k >= 1 && k <= 2;
                d.step(TILES, x, 5 + k, k, S);
                if (!gone) {
                    d.step(TILES, x, 5 + k, 8 - k, N);
                }
                if (x == 1 || x == 11) {
                    d.bricks(x, x, 5, 4 + k, k + 1, 7 - k);
                }
            }
            d.brick(x, 8, 4);
            d.set(x, 9, 4, x % 3 == 0 ? CARVED : SLAB);
        }
        d.set(0, 5, 2, CARVED);
        d.set(0, 5, 6, CARVED);
        d.set(1, 6, 4, BARS);
        d.set(11, 6, 4, BARS);
        d.fill(11, 11, 2, 3, 3, 3, BARS);
        d.fill(11, 11, 2, 3, 5, 5, BARS);
        for (final int x : new int[]{4, 8}) {
            d.beam(x, x, 5, 1, 7);
            d.set(x, 6, 4, POST);
            d.set(x, 7, 4, POST);
            for (final int z : new int[]{0, 8}) {
                d.corbel(x, 0, z, z == 0 ? S : N);
                d.fill(x, x, 1, 4, z, z, BASALT);
            }
        }
        for (int x = 2; x <= 8; x += 2) {
            for (final int z : new int[]{2, 6}) {
                if (x == 6 && z == 6) {
                    d.set(x, 1, z, StructureParts.standingBarrel());
                    d.set(x, 2, z, StructureParts.candles(Blocks.CANDLE, 2));
                    continue;
                }
                d.set(x, 1, z, CUSHION);
                d.set(x + 1, 1, z, x == 4 ? StructureParts.standingBarrel() : PLANK_SLAB);
            }
        }
        d.set(10, 1, 2, FENCE);
        d.set(10, 2, 2, PLANK_SLAB);
        d.set(10, 1, 6, Blocks.DECORATED_POT.defaultBlockState());
        d.set(10, 1, 4, BRICK);
        d.set(10, 1, 3, SLAB);
        d.set(10, 1, 5, SLAB);
        d.set(10, 2, 4, BRAZIER);
        d.set(4, 4, 4, HANGING_LAMP);
        d.set(8, 4, 4, HANGING_LAMP);
        d.lastDock(0, 0, 4);
        return d.built();
    }

    /** Thick walls, a flat roof with battlements, and inside the arms and a chest behind bars. */
    static Built armoury() {
        final Draft d = hall(10, 10, 5);
        for (int x = 0; x <= 10; x++) {
            for (final int z : new int[]{0, 10}) {
                d.corbel(x, 5, z, z == 0 ? S : N);
                d.brick(x, 6, z);
                d.battlement(x, 7, z, x);
            }
        }
        for (int z = 1; z <= 9; z++) {
            for (final int x : new int[]{0, 10}) {
                if (x == 10 || Math.abs(z - 5) > 2) {
                    d.corbel(x, 5, z, x == 0 ? E : W);
                }
                d.brick(x, 6, z);
                d.battlement(x, 7, z, z);
            }
        }
        d.pave(1, 9, 6, 1, 9);
        for (final int[] at : new int[][]{{0, 0}, {10, 0}, {0, 10}, {10, 10}}) { // heavy corners
            d.corbel(at[0], 0, at[1], at[1] == 0 ? S : N);
            d.fill(at[0], at[0], 1, 5, at[1], at[1], BASALT);
            d.set(at[0], 6, at[1], CARVED);
            d.set(at[0], 7, at[1], BRICK);
            d.set(at[0], 8, at[1], POST);
        }
        ribs(d, 10, 3, 3, 7);
        d.fill(5, 5, 2, 3, 1, 1, BARS);
        d.fill(5, 5, 2, 3, 9, 9, BARS);
        d.face(9, 2, 5, E);
        d.fill(9, 9, 2, 3, 5, 5, POLISHED);
        // four pillars carry arches
        for (final int[] at : new int[][]{{3, 3}, {7, 3}, {3, 7}, {7, 7}}) {
            d.pillar(at[0], at[1], 1, 4);
            d.set(at[0], 5, at[1], CARVED);
            for (final Direction way : new Direction[]{N, S, W, E}) {
                d.corbel(at[0] + way.getStepX(), 5, at[1] + way.getStepZ(), way.getOpposite());
            }
        }
        // behind bars at the back
        d.fill(7, 7, 1, 3, 4, 6, BARS);
        d.clear(7, 7, 1, 2, 5, 5);
        d.set(7, 3, 5, GILDED);
        d.chest(8, 1, 5, W, "bastion_other");
        d.set(8, 1, 3, GOLD);
        d.set(8, 1, 7, StructureParts.standingBarrel());
        d.set(8, 1, 2, GILDED);
        d.set(7, 1, 2, StructureParts.standingBarrel());
        d.set(8, 2, 2, StructureParts.candles(Blocks.RED_CANDLE, 3));
        // the smith's corner, and racks along the walls
        d.set(2, 1, 8, Blocks.SMITHING_TABLE.defaultBlockState());
        d.set(3, 1, 8, Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
        d.set(5, 1, 8, Blocks.GRINDSTONE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, N));
        d.set(2, 1, 2, StructureParts.standingBarrel());
        for (final int x : new int[]{4, 6}) {
            d.fill(x, x, 1, 2, 2, 2, FENCE);
            d.set(x, 3, 2, PLANK_SLAB);
        }
        d.set(5, 3, 2, PLANK_SLAB);
        d.set(5, 1, 2, PLANK_SLAB);
        d.ladder(8, 1, 6, 8, N); // up to the roof
        d.set(5, 5, 5, CHAIN);
        d.lamp(2, 7, 2);
        d.brazier(5, 7, 5);
        d.set(5, 4, 5, HANGING_LAMP);
        d.lastDock(0, 0, 5);
        return d.built();
    }

    /** A round end behind a square front: they worship a great golden snout in it. */
    static Built shrine() {
        final Draft d = hall(12, 10, 6);
        // the far end is round
        for (int x = 7; x <= 12; x++) {
            for (int z = 0; z <= 10; z++) {
                final double far = Math.hypot(x - 7, z - 5);
                if (far > 4.6) {
                    d.clear(x, x, -4, 7, z, z);
                } else if (far > 3.6) {
                    d.brick(x, 0, z);
                    d.bricks(x, x, 1, 6, z, z);
                } else if (x == 11) {
                    d.clear(x, x, 1, 6, z, z);
                }
            }
        }
        // what is left of the dome
        for (int y = 6; y <= 10; y++) {
            final double r = Math.sqrt(Math.max(0, 25 - (y - 5.4) * (y - 5.4)));
            for (int x = 1; x <= 12; x++) {
                for (int z = 0; z <= 10; z++) {
                    final double far = Math.hypot(Math.max(0, x - 7), z - 5);
                    if (far < r && far > r - 1.45 && (y > 6 || far > 3.6)) {
                        d.brick(x, y, z);
                    }
                }
            }
        }
        for (int z = 1; z <= 9; z++) { // its front
            for (int y = 7; y <= 10; y++) {
                if (Math.hypot(z - 5, y - 5.4) < 5) {
                    d.brick(1, y, z);
                }
            }
        }
        d.fill(1, 1, 7, 8, 5, 5, BARS);
        d.fill(1, 1, 7, 7, 4, 4, BARS);
        d.fill(1, 1, 7, 7, 6, 6, BARS);
        for (final int[] at : new int[][]{{11, 3}, {11, 7}, {9, 1}, {9, 9}}) { // pillars and slits in the round
            d.fill(at[0], at[0], 1, 6, at[1], at[1], BASALT);
            d.set(at[0], 0, at[1], CARVED);
            d.brick(at[0], 7, at[1]);
        }
        for (final int[] at : new int[][]{{10, 2}, {10, 8}}) {
            d.fill(at[0], at[0], 3, 4, at[1], at[1], BARS);
        }
        d.bite(6.5, 11.5, 3.5, 3.6);
        ribs(d, 10, 6, 3, 6);
        for (final int z : new int[]{0, 10}) {
            d.corbel(1, 0, z, z == 0 ? S : N);
            d.fill(1, 1, 1, 5, z, z, BASALT);
            d.set(1, 6, z, CARVED);
            d.brick(1, 7, z); // whole, so you can jump back up from it
        }
        // the idol: a head three wide on a stepped foot
        d.bricks(9, 10, 1, 1, 3, 7);
        for (int z = 3; z <= 7; z++) {
            d.step(8, 1, z, E);
        }
        d.bricks(10, 10, 2, 5, 3, 7);
        d.fill(9, 9, 2, 4, 4, 6, GILDED);
        d.set(9, 4, 4, Blocks.SHROOMLIGHT.defaultBlockState());
        d.set(9, 4, 6, Blocks.SHROOMLIGHT.defaultBlockState());
        d.set(9, 4, 5, GOLD);
        d.set(8, 2, 5, GOLD);
        d.corbel(9, 5, 4, E);
        d.corbel(9, 5, 5, E);
        d.corbel(9, 5, 6, E);
        d.step(Blocks.QUARTZ_STAIRS, 9, 2, 3, S);
        d.step(Blocks.QUARTZ_STAIRS, 9, 2, 7, N);
        // candles, cushions and a red path
        for (int x = 2; x <= 7; x++) {
            d.set(x, 0, 5, x % 2 == 0 ? CARVED : GILDED);
        }
        for (final int x : new int[]{3, 5}) {
            d.set(x, 1, 3, CUSHION);
            d.set(x, 1, 7, CUSHION);
        }
        for (final int z : new int[]{2, 8}) {
            d.set(7, 1, z, CARVED);
            d.set(7, 2, z, StructureParts.candles(Blocks.RED_CANDLE, 4));
            d.set(2, 1, z, POST);
            d.set(2, 2, z, LAMP);
        }
        d.fill(4, 4, 3, 4, 1, 1, BARS);
        d.fill(4, 4, 3, 4, 9, 9, BARS);
        d.lastDock(0, 0, 5);
        return d.built();
    }

    /** Stores under a stepped roof: barrels, pots, wart and a hoist. */
    static Built stores() {
        final Draft d = hall(10, 10, 4);
        for (int k = 0; k <= 4; k++) { // the roof goes up in steps
            final int a = k;
            final int b = 10 - k;
            for (int i = a; i <= b; i++) {
                if (k % 2 == 0) {
                    for (final int[] at : new int[][]{{i, a}, {i, b}, {a, i}, {b, i}}) {
                        d.brick(at[0], 5 + k / 2 * 2, at[1]);
                        if ((i - a) % 2 == 0) {
                            d.set(at[0], 6 + k / 2 * 2, at[1], SLAB);
                        }
                    }
                } else {
                    for (final int[] at : new int[][]{{i, a}, {i, b}, {a, i}, {b, i}}) {
                        d.brick(at[0], 5 + (k - 1) / 2 * 2, at[1]);
                        d.brick(at[0], 6 + (k - 1) / 2 * 2, at[1]);
                    }
                }
            }
        }
        d.set(5, 9, 5, SLAB_TOP);
        for (int i = 1; i <= 9; i++) {
            for (final int[] at : new int[][]{{i, 0, 0}, {i, 10, 1}, {10, i, 3}}) {
                d.corbel(at[0], 4, at[1], new Direction[]{S, N, E, W}[at[2]]);
            }
        }
        for (final int z : new int[]{1, 2, 8, 9}) {
            d.corbel(0, 4, z, E);
        }
        d.fill(0, 0, 5, 5, 3, 7, BRICK);
        for (final int x : new int[]{1, 9}) {
            for (final int z : new int[]{0, 10}) {
                d.corbel(x, 0, z, z == 0 ? S : N);
                d.fill(x, x, 1, 3, z, z, BASALT);
                d.set(x, 4, z, CARVED);
            }
        }
        d.fill(4, 6, 2, 3, 1, 1, BARS);
        d.fill(9, 9, 2, 3, 4, 6, BARS);
        d.set(4, 2, 1, BRICK);
        d.set(6, 2, 1, BRICK);
        final BlockState barrel = StructureParts.standingBarrel();
        final BlockState lying = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, W);
        for (final int[] at : new int[][]{{8, 1, 2}, {8, 1, 3}, {8, 2, 2}, {7, 1, 2}, {8, 1, 7}, {8, 1, 8}, {7, 1, 8}, {8, 2, 8}, {2, 1, 2}}) {
            d.set(at[0], at[1], at[2], StructureParts.scatter(at[0], at[1], at[2], 2) == 0 ? barrel : lying);
        }
        d.set(6, 1, 8, Blocks.DECORATED_POT.defaultBlockState());
        d.set(2, 1, 3, Blocks.DECORATED_POT.defaultBlockState());
        d.set(3, 1, 2, SLAB);
        d.fill(2, 3, 1, 1, 8, 8, CUSHION);
        d.set(2, 2, 8, CUSHION);
        d.set(2, 1, 7, CUSHION);
        d.set(6, 1, 2, GILDED);
        // the hoist over a trapdoor to the void
        d.beam(5, 5, 7, 3, 7);
        d.fill(5, 5, 3, 6, 5, 5, CHAIN);
        d.flap(5, 2, 5, S, Half.TOP, false);
        d.set(5, 1, 5, barrel);
        d.hang(3, 6, 5, 1);
        d.hang(7, 6, 5, 1);
        d.lastDock(0, 0, 5);
        return d.built();
    }
}
