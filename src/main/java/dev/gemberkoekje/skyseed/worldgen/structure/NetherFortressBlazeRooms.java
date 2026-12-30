package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * What is left of a fortress on the Large Nether islands: one blaze spawner and one chest each. The oldest one is in
 * {@code NetherFortressTemplates}.
 */
final class NetherFortressBlazeRooms {
    private NetherFortressBlazeRooms() {}

    /** A ramp of steps up to a throne, and the bridge that once went on from there. */
    static Built throne() {
        final Draft d = new Draft();
        final int deck = 5;
        for (int i = 0; i < 5; i++) {      // broad steps with a wall on both sides
            for (int z = 3; z <= 7; z++) {
                d.step(i, 1 + i, z, Direction.EAST);
                d.bricks(i, i, 0, i, z, z);
            }
            for (final int z : new int[]{2, 8}) {
                d.bricks(i, i, 0, i + 1, z, z);
                d.set(i, i + 2, z, i % 2 == 0 ? POST : SLAB);
            }
        }
        d.bricks(5, 11, deck, deck, 1, 9);
        for (final int x : new int[]{5, 11}) { // arches under the platform; the chest lies in there
            for (final int z : new int[]{1, 5, 9}) {
                d.bricks(x, x, 0, deck - 1, z, z);
            }
            for (final int z : new int[]{1, 5}) {
                d.corbel(x, deck - 1, z + 1, Direction.NORTH);
                d.corbel(x, deck - 1, z + 3, Direction.SOUTH);
            }
        }
        for (final int z : new int[]{1, 9}) {
            d.bricks(8, 8, 0, deck - 1, z, z);
            for (final int x : new int[]{5, 8}) {
                d.corbel(x + 1, deck - 1, z, Direction.WEST);
                d.corbel(x + 2, deck - 1, z, Direction.EAST);
            }
        }
        d.bricks(5, 5, 0, deck - 1, 2, 8);
        d.bricks(5, 11, 0, 0, 1, 9);
        d.chest(6, 1, 5, Direction.EAST);
        d.wart(8, 0, 3, 3);
        d.wart(8, 0, 7, 2);
        d.set(8, deck - 1, 5, HANGING_LAMP);
        for (int x = 5; x <= 11; x++) {    // the railing, and a wall behind the blaze
            for (final int z : new int[]{1, 9}) {
                d.set(x, deck + 1, z, x % 3 == 2 ? BRICK : FENCE);
                if (x % 3 == 2) {
                    d.set(x, deck + 2, z, POST);
                }
            }
        }
        for (final int z : new int[]{1, 2, 8, 9}) {
            d.bricks(11, 11, deck + 1, deck + 3 + (z == 1 || z == 9 ? 1 : 0), z, z);
        }
        for (final int z : new int[]{2, 8}) { // the arch behind it, half of it still up
            final Direction to = z == 2 ? Direction.SOUTH : Direction.NORTH;
            d.set(11, deck + 4, z, CARVED);
            d.brick(11, deck + 5, z);
            d.corbel(11, deck + 5, z + to.getStepZ(), to.getOpposite());
            d.step(11, deck + 6, z, to);
        }
        d.brick(11, deck + 6, 3);
        d.step(11, deck + 7, 3, Direction.SOUTH);
        d.corbel(11, deck + 6, 4, Direction.NORTH);
        d.brick(11, deck + 7, 4);
        d.set(11, deck + 8, 4, FENCE);
        d.set(11, deck + 5, 1, POST);
        d.set(11, deck + 5, 9, LAMP);
        d.lamp(5, deck + 1, 2);
        d.lamp(5, deck + 1, 8);
        for (int x = 12; x <= 14; x++) {   // the bridge went on here
            for (int z = 3; z <= 7; z++) {
                if (x == 12 || x == 13 && z > 3 && z < 7 || x == 14 && z == 5) {
                    d.brick(x, deck, z);
                }
            }
        }
        d.corbel(12, deck - 1, 3, Direction.WEST);
        d.corbel(12, deck - 1, 7, Direction.WEST);
        d.set(12, deck + 1, 3, FENCE);
        d.set(12, deck + 1, 7, BRICK);
        d.set(14, deck, 4, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(13, deck, 3, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(12, 0, 6, CRACKED);          // and lies here now
        d.set(12, 1, 4, SLAB);
        d.set(12, 0, 4, BRICK);
        d.throne(8, deck + 1, 5);
        // Not in the middle: the foot of the steps has to be on the level ground, a radius of 7 round this.
        return NetherFortressKeeps.anchored(d, 5, 5);
    }

    /** Half a tower: the wall fell on one side, so you see the stair wind up to the blaze. */
    static Built brokenTower() {
        final Draft d = new Draft();
        final int c = 5;
        final int floor = 6;
        final BiPredicate<Integer, Integer> in = octagon(4, 6);
        final BiPredicate<Integer, Integer> all = octagon(5, 7);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (!all.test(x, z)) {
                    continue;
                }
                d.brick(c + x, 0, c + z);
                if (in.test(x, z)) {
                    if (z - x < 5) {
                        d.brick(c + x, floor, c + z);
                    }
                    continue;
                }
                // highest in the north-east, down to rubble in the south-west
                final int height = Math.max(1, Math.min(13, 7 + x - z + StructureParts.scatter(x, 0, z, 3)));
                d.bricks(c + x, c + x, 1, height, c + z, c + z);
                final boolean vertex = Math.abs(x) + Math.abs(z) == 7 && (Math.abs(x) == 5 || Math.abs(z) == 5);
                if (height > 6) {
                    d.set(c + x, 6, c + z, vertex ? CARVED : RED);
                }
                if (height > 11) {
                    d.set(c + x, 12, c + z, vertex ? CARVED : RED);
                }
                if (height > 3) {
                    d.set(c + x, height + 1, c + z, Math.floorMod(x * 3 + z, 4) == 0 ? POST : Math.floorMod(x + z, 2) == 0 ? SLAB : BRICK);
                }
                if ((x == 0 || z == 0) && height > 4) { // slits, and arched windows above
                    d.set(c + x, 2, c + z, FENCE);
                    d.set(c + x, 3, c + z, FENCE);
                }
                if ((Math.abs(x) == 5 && Math.abs(z) < 2 || Math.abs(z) == 5 && Math.abs(x) < 2) && height > 10) {
                    d.set(c + x, 8, c + z, FENCE);
                    d.set(c + x, 9, c + z, FENCE);
                    if (x == 0 || z == 0) {
                        d.set(c + x, 10, c + z, FENCE);
                    } else {
                        d.corbel(c + x, 10, c + z, Math.abs(x) == 5 ? z > 0 ? Direction.SOUTH : Direction.NORTH : x > 0 ? Direction.EAST : Direction.WEST);
                    }
                }
            }
        }
        for (int i = 0; i < 6; i++) {      // the stair along the north wall
            final int x = 2 + i;
            for (int z = i == 0 ? 2 : 1; z <= 3; z++) {
                if (!in.test(x - c, z - c)) {
                    continue;
                }
                d.bricks(x, x, 1, i, z, z);
                if (i == 0) {
                    d.clear(x, 1, z);
                }
                d.step(x, 1 + i, z, Direction.EAST);
                if (i >= 1 && i < 5) {
                    d.clear(x, floor, z);
                }
            }
            if (i >= 1 && i < 5) {
                d.set(x, floor + 1, 4, FENCE);
            }
        }
        for (int z = 2; z <= 3; z++) {
            d.step(6, 5, z, Direction.EAST);
            d.step(7, 6, z, Direction.EAST);
        }
        for (final int[] r : new int[][]{{1, 6}, {2, 8}, {3, 8}, {0, 5}, {3, 10}, {1, 9}}) { // what fell down
            d.set(r[0], 1, r[1], StructureParts.scatter(r[0], 1, r[1], 2) == 0 ? CRACKED : SLAB);
        }
        for (final int[] gap : new int[][]{{0, 4}, {0, 5}, {0, 6}, {1, 8}}) {
            d.clear(gap[0], 1, gap[1]);
            d.clear(gap[0], 2, gap[1]);
        }
        d.bricks(5, 5, 1, floor - 1, 6, 6); // a pillar under the floor
        d.corbel(4, floor - 1, 6, Direction.EAST);
        d.corbel(6, floor - 1, 6, Direction.WEST);
        d.corbel(5, floor - 1, 7, Direction.NORTH);
        d.corbel(5, floor - 1, 5, Direction.SOUTH);
        d.chest(8, 1, 6, Direction.WEST);
        d.set(8, floor - 1, 7, HANGING_LAMP);
        d.wart(7, 0, 8, 3);
        d.wart(6, 0, 8, 2);
        d.lamp(8, floor + 1, 6);
        d.throne(6, floor + 1, 6);
        return NetherFortressKeeps.anchored(d, c, c);
    }

    /** The kiln: a dome that glows through its grates, with a chimney that is open to the sky. */
    static Built kiln() {
        final Draft d = new Draft();
        final int c = 6;
        final double[] radius = {5.9, 5.5, 5.5, 5.5, 5.5, 5.1, 4.5, 3.6, 2.3};
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                if (disc(radius[0]).test(x, z)) {
                    d.brick(c + x, 0, c + z);
                }
            }
        }
        for (int y = 1; y <= 8; y++) {     // every course closes the gap to the smaller one above it
            final BiPredicate<Integer, Integer> course = disc(radius[y]);
            final BiPredicate<Integer, Integer> hollow = disc(Math.min(radius[y] - 1.1, y < 8 ? radius[y + 1] - 1.1 : 1.5));
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    if (course.test(x, z) && !hollow.test(x, z)) {
                        d.brick(c + x, y, c + z);
                    }
                }
            }
            if (y > 4 && y < 8) {
                final Map<BlockPos, BlockState> edge = new HashMap<>();
                StructureParts.steps(edge, y == 5 ? RED_STAIRS : STAIRS, y, 6, course, false);
                edge.forEach((p, s) -> d.set(c + p.getX(), p.getY(), c + p.getZ(), s));
            }
        }
        for (int x = -2; x <= 2; x++) {    // the chimney, one side of it broken off
            for (int z = -2; z <= 2; z++) {
                if (disc(2.3).test(x, z) && !disc(1.5).test(x, z)) {
                    final int height = x + z < -1 ? 9 : x + z > 1 ? 12 : 11;
                    d.bricks(c + x, c + x, 8, height, c + z, c + z);
                    if (height > 9) {
                        d.set(c + x, 10, c + z, RED);
                    }
                    d.set(c + x, height + 1, c + z, (x + z) % 2 == 0 ? SLAB : POST);
                }
            }
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) { // the mouth in the south; grates on the other sides
            final Direction across = side.getClockWise();
            final boolean mouth = side == Direction.SOUTH;
            for (int i = -2; i <= 2; i++) {
                final int x = c + side.getStepX() * 5 + across.getStepX() * i;
                final int z = c + side.getStepZ() * 5 + across.getStepZ() * i;
                if (Math.abs(i) == 2) {
                    d.fill(x, x, 1, 4, z, z, RED);
                    d.set(x, 4, z, CARVED);
                } else {
                    for (int y = 1; y <= 3; y++) {
                        d.clear(x, y, z);
                    }
                    d.set(x, 4, z, i == 0 ? CARVED : RED);
                    if (i != 0) {
                        d.corbel(x, 3, z, i < 0 ? across.getOpposite() : across);
                    }
                    if (!mouth) {
                        d.brick(x, 1, z);
                        d.set(x, 2, z, BARS);
                        if (i == 0) {
                            d.set(x, 3, z, BARS);
                        }
                    }
                }
                final int ox = x + side.getStepX();
                final int oz = z + side.getStepZ();
                if (Math.abs(i) == 2) {    // a buttress on both sides
                    d.bricks(ox, ox, 0, 2, oz, oz);
                    d.step(ox, 3, oz, side.getOpposite());
                } else if (mouth) {
                    d.brick(ox, 0, oz);
                }
            }
        }
        for (final int sx : new int[]{-1, 1}) { // the fire bed: glowing corners round the blaze
            for (final int sz : new int[]{-1, 1}) {
                d.set(c + 3 * sx, 0, c + 3 * sz, MAGMA);
                d.set(c + 3 * sx, 0, c + 2 * sz, MAGMA);
                d.set(c + 2 * sx, 0, c + 3 * sz, MAGMA);
            }
        }
        d.fire(c + 3, 0, c - 3);
        d.fire(c - 3, 0, c - 3);
        d.chest(c - 4, 1, c + 1, Direction.EAST);
        d.throne(c, 1, c);
        d.wart(c + 4, 0, c + 1, 3);
        d.wart(c + 4, 0, c, 3);
        d.set(c - 2, 3, c + 6, RED_POST);
        d.set(c - 2, 4, c + 6, LAMP);
        d.set(c + 2, 3, c + 6, RED_POST);
        d.set(c + 2, 4, c + 6, LAMP);
        return NetherFortressKeeps.anchored(d, c, c);
    }

    private static BiPredicate<Integer, Integer> disc(double radius) {
        return (x, z) -> x * x + z * z <= radius * radius;
    }
}
