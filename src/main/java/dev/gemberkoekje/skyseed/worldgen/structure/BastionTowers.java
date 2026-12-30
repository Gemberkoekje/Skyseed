package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The towers of the bastion. Each is a dead end with its door in the west. */
final class BastionTowers {
    private BastionTowers() {}

    /** A threshold at x = 0 before the wall at x = 1, where a tower docks. */
    private static void threshold(Draft d, int z) {
        for (int i = -1; i <= 1; i++) {
            d.brick(0, 0, z + i);
            d.corbel(0, -1, z + i, E);
        }
    }

    /** A square tower with a stair along its walls, and a wide top with a brazier on it. */
    static Built watch() {
        final Draft d = new Draft();
        d.pave(1, 7, 0, 1, 7);
        d.footing(1, 7, -1, 1, 7, 3);
        d.stump(4, 4, -4, 5);
        threshold(d, 4);
        d.walls(1, 7, 1, 11, 1, 7);
        for (final int x : new int[]{1, 7}) {
            for (final int z : new int[]{1, 7}) {
                d.fill(x, x, 1, 10, z, z, BASALT);
                d.set(x, 6, z, CARVED);
            }
        }
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                final boolean edge = x == 0 || x == 8 || z == 0 || z == 8;
                final boolean corner = (x == 0 || x == 8) && (z == 0 || z == 8);
                if (edge && !corner) {
                    d.corbel(x, 11, z, x == 0 ? E : x == 8 ? W : z == 0 ? S : N);
                    d.brick(x, 12, z);
                    d.battlement(x, 13, z, x + z);
                } else if (!corner) {
                    d.set(x, 12, z, paving(x, z));
                }
            }
        }
        // stairs: two turns, a landing half way
        d.stairway(2, 1, 6, E, 4);
        d.step(2, 1, 6, S);
        d.bricks(6, 6, 1, 4, 6, 6);
        d.flight(STAIRS, 6, 5, 5, N, 3);
        d.brick(6, 7, 2);
        d.flight(STAIRS, 5, 8, 2, W, 4);
        d.clear(2, 5, 12, 12, 2, 2);
        d.step(2, 12, 3, S);
        d.brick(2, 11, 3);
        d.corbel(2, 10, 3, W);
        d.fill(3, 5, 13, 13, 3, 3, POST);
        d.fill(5, 5, 13, 13, 2, 2, POST);
        d.doorway(1, 0, 4, W);
        d.fill(7, 7, 2, 3, 4, 4, BARS);
        d.fill(4, 4, 3, 4, 1, 1, BARS);
        d.fill(7, 7, 7, 8, 4, 4, BARS);
        d.fill(1, 1, 8, 9, 4, 4, BARS);
        d.fill(4, 4, 7, 8, 7, 7, BARS);
        d.banner(0, 7, 3, W);
        d.banner(0, 7, 5, W);
        d.set(4, 0, 4, CARVED);
        d.set(2, 1, 2, StructureParts.standingBarrel());
        d.set(3, 1, 2, Blocks.DECORATED_POT.defaultBlockState());
        d.hang(4, 11, 4, 2);
        d.hang(4, 8, 4, 3);
        d.brazier(4, 13, 4);
        d.lamp(7, 13, 6);
        d.lastDock(0, 0, 4);
        return d.built();
    }

    /** Four posts with an iron cage on a chain between them, over a hole in the floor. */
    static Built cage() {
        final Draft d = new Draft();
        d.pave(1, 9, 0, 1, 9);
        d.footing(1, 9, -1, 1, 9, 3);
        threshold(d, 5);
        for (int i = 1; i <= 9; i++) {
            for (final int[] at : new int[][]{{i, 1}, {i, 9}, {1, i}, {9, i}}) {
                if (at[0] != 1 || Math.abs(i - 5) > 1) {
                    d.battlement(at[0], 1, at[1], i);
                }
            }
        }
        d.clear(4, 6, -4, 0, 4, 6);
        for (int i = 4; i <= 6; i++) { // the hole, with a kerb
            for (final int[] at : new int[][]{{i, 3, 0}, {i, 7, 1}, {3, i, 2}, {7, i, 3}}) {
                d.set(at[0], 1, at[1], i == 5 ? POST : SLAB);
            }
        }
        for (final int[] at : new int[][]{{2, 2}, {8, 2}, {2, 8}, {8, 8}}) {
            d.pillar(at[0], at[1], 1, 9);
            d.set(at[0], 10, at[1], CARVED);
            d.set(at[0], 11, at[1], POST);
        }
        d.beam(3, 7, 9, 2, 2);
        d.beam(3, 7, 9, 8, 8);
        d.beam(2, 2, 9, 3, 7);
        d.beam(8, 8, 9, 3, 7);
        d.beam(3, 7, 10, 5, 5);
        d.set(2, 10, 5, SLAB);
        d.set(8, 10, 5, SLAB);
        for (final int[] at : new int[][]{{3, 2, 0}, {7, 2, 1}, {3, 8, 0}, {7, 8, 1}}) {
            d.corbel(at[0], 8, at[1], at[2] == 0 ? W : E);
        }
        for (final int[] at : new int[][]{{2, 3, 0}, {2, 7, 1}, {8, 3, 0}, {8, 7, 1}}) {
            d.corbel(at[0], 8, at[1], at[2] == 0 ? N : S);
        }
        d.fill(5, 5, 7, 9, 5, 5, CHAIN);
        // the cage
        for (int x = 4; x <= 6; x++) {
            for (int z = 4; z <= 6; z++) {
                d.set(x, 2, z, SLAB_TOP);
                d.set(x, 6, z, x == 5 && z == 5 ? CARVED : SLAB);
                if (x != 5 || z != 5) {
                    d.fill(x, x, 3, 5, z, z, BARS);
                }
            }
        }
        d.set(5, 3, 5, Blocks.BONE_BLOCK.defaultBlockState());
        d.set(5, 5, 5, HANGING_LAMP);
        d.set(5, 2, 5, CARVED); // and a lamp under it, so that the hole isn't dark where there is ground below
        d.set(5, 1, 5, CHAIN);
        d.set(5, 0, 5, HANGING_LAMP);
        d.set(8, 1, 5, StructureParts.along(Blocks.STRIPPED_CRIMSON_STEM, Direction.Axis.Z));
        d.set(8, 1, 4, FENCE);
        d.set(8, 1, 6, FENCE);
        d.banner(5, 8, 1, N);
        d.banner(5, 8, 9, S);
        d.lastDock(0, 0, 5);
        return d.built();
    }

    /** A fat round tower with a bowl of fire on top. */
    static Built round() {
        final Draft d = new Draft();
        final int c = 6;
        for (int y = -4; y <= 12; y++) {
            final double r = y < 0 ? 4.6 + y * .85 : y >= 10 ? 5.4 : 4.6;
            for (int x = 1; x <= 11; x++) {
                for (int z = 1; z <= 11; z++) {
                    final double far = Math.hypot(x - c, z - c);
                    if (far > r) {
                        continue;
                    }
                    if (y == 0) {
                        d.set(x, y, z, paving(x, z));
                    } else if (y == 5 || y == 10) {
                        d.brick(x, y, z);
                    } else if (y < 0 || far > r - 1.05 && y < 12) {
                        d.brick(x, y, z);
                    } else if (y == 12 && far > r - 1.05 && (x + z) % 2 == 0) {
                        d.set(x, y, z, SLAB);
                    }
                }
            }
        }
        d.fill(c, c, -9, -5, c, c, BASALT);
        d.set(c, -10, c, POST);
        for (int x = 1; x <= 11; x++) { // the top leans out on corbels
            for (int z = 1; z <= 11; z++) {
                if (d.has(x, 10, z) && !d.has(x, 9, z) && Math.hypot(x - c, z - c) > 4.6) {
                    final Direction in = Math.abs(x - c) > Math.abs(z - c) ? x < c ? E : W : z < c ? S : N;
                    d.corbel(x, 9, z, in);
                }
            }
        }
        for (final int[] at : new int[][]{{2, 4}, {2, 8}, {10, 4}, {10, 8}, {4, 2}, {8, 2}, {4, 10}, {8, 10}}) {
            d.fill(at[0], at[0], 1, 8, at[1], at[1], BASALT);
            d.set(at[0], 0, at[1], BRICK);
        }
        for (int i = -1; i <= 1; i++) { // the way in
            d.brick(0, 0, c + i);
            d.brick(1, 0, c + i);
            d.corbel(0, -1, c + i, E);
        }
        d.doorway(2, 0, c, W);
        d.clear(1, 1, 1, 3, c - 1, c + 1);
        for (final int[] at : new int[][]{{10, 6}, {6, 2}, {6, 10}}) {
            d.fill(at[0], at[0], 2, 3, at[1], at[1], BARS);
            d.fill(at[0], at[0], 7, 8, at[1], at[1], BARS);
        }
        // up along the wall
        d.clear(5, 8, 5, 5, 8, 9);
        d.stairway(4, 1, 9, E, 5);
        d.clear(3, 1, 8);
        d.clear(3, 1, 9);
        d.fill(5, 7, 6, 6, 8, 8, POST);
        d.fill(5, 7, 5, 5, 8, 8, BRICK);
        d.brick(8, 5, 8);
        d.clear(4, 4, 5, 6, 9, 9);
        d.set(4, 6, 8, POST);
        // and on to the top by a ladder
        d.clear(c, 10, 3);
        d.ladder(c, 6, 10, 3, S);
        d.bricks(c, c, 7, 9, 2, 2);
        // the bowl
        for (int x = 4; x <= 8; x++) {
            for (int z = 4; z <= 8; z++) {
                final int far = Math.max(Math.abs(x - c), Math.abs(z - c));
                final boolean corner = Math.abs(x - c) == 2 && Math.abs(z - c) == 2;
                if (far == 2 && !corner) {
                    d.corbel(x, 12, z, x == 4 ? E : x == 8 ? W : z == 4 ? S : N);
                } else if (far <= 1) {
                    d.brick(x, 11, z);
                    d.set(x, 12, z, x == c && z == c ? LAVA : MAGMA);
                }
            }
        }
        // inside
        d.chest(8, 1, 4, W, "bastion_other");
        d.set(8, 1, 5, GILDED);
        d.set(4, 1, 4, StructureParts.standingBarrel());
        d.set(5, 1, 3, StructureParts.standingBarrel());
        d.set(4, 2, 4, StructureParts.candles(Blocks.CANDLE, 3));
        d.set(c, 4, c, HANGING_LAMP);
        d.set(9, 6, 6, CUSHION);
        d.set(9, 6, 5, PLANK_SLAB);
        d.set(4, 6, 4, Blocks.DECORATED_POT.defaultBlockState());
        d.set(8, 9, 6, HANGING_LAMP);
        d.set(5, 9, 6, HANGING_LAMP);
        d.lastDock(0, 0, c);
        return d.built();
    }

    /** Half a tower: the outer side fell, and crimson grows on the floor that is left. */
    static Built broken() {
        final Draft d = new Draft();
        d.pave(1, 9, 0, 1, 9);
        d.footing(1, 9, -1, 1, 9, 4);
        d.stump(5, 5, -5, 3);
        threshold(d, 5);
        d.walls(1, 9, 1, 12, 1, 9);
        d.bricks(2, 8, 5, 5, 2, 8);
        d.bricks(2, 8, 10, 10, 2, 8);
        for (final int x : new int[]{1, 5, 9}) {
            for (final int z : new int[]{1, 9}) {
                if (x != 5) {
                    d.fill(x, x, 1, 12, z, z, BASALT);
                }
                d.set(x, 5, z, CARVED);
                d.set(x, 13, z, SLAB);
            }
        }
        d.fill(1, 1, 7, 8, 5, 5, BARS);
        d.fill(5, 5, 7, 8, 1, 1, BARS);
        d.bite(9.5, 12, 9, 7.4);
        d.bite(10, 6, 7.5, 3.8);
        d.bite(6, 13.5, 4.5, 3.4);
        d.doorway(1, 0, 5, W);
        d.fill(5, 5, 2, 3, 1, 1, BARS);
        // the stair along the north wall
        d.clear(3, 6, 5, 5, 2, 2);
        d.stairway(3, 1, 2, E, 5);
        d.brick(8, 5, 2);
        d.brick(8, 5, 3);
        d.brick(7, 5, 3);
        for (int x = 2; x <= 5; x++) {
            for (int z = 4; z <= 7; z++) {
                if (d.has(x, 5, z) && StructureParts.scatter(x, 5, z, 3) != 0) {
                    d.set(x, 5, z, NYLIUM);
                    if (StructureParts.scatter(x, 6, z, 2) == 0) {
                        d.set(x, 6, z, ROOTS);
                    }
                }
            }
        }
        d.set(3, 6, 6, Blocks.CRIMSON_FUNGUS.defaultBlockState());
        d.set(6, 1, 7, BRICK);
        d.set(7, 1, 7, SLAB);
        d.set(6, 1, 6, SLAB);
        d.set(5, 1, 8, ROUGH);
        d.set(8, 1, 5, SLAB);
        d.fill(2, 2, 1, 1, 7, 8, StructureParts.standingBarrel());
        d.set(2, 2, 8, StructureParts.candles(Blocks.CANDLE, 1));
        d.set(4, 4, 5, HANGING_LAMP);
        d.lastDock(0, 0, 5);
        return d.built();
    }
}
