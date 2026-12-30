package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.outward;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/**
 * The bridges of the Nether fortress. A bridge runs along x, five wide (z = 1..5) with its middle at z = 3, and docks at
 * {@link #D}. The room below it is for what is left of its pillars: over the void they hang there, torn off.
 */
final class NetherFortressBridges {
    private NetherFortressBridges() {}

    /** The height of the deck in every bridge and ending. */
    static final int D = 8;
    private static final int[] EDGES = {1, 5};

    /** Deck and railings from {@code x0} to {@code x1}, with a glowing channel under the middle. */
    static void deck(Draft d, int x0, int x1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = 1; z <= 5; z++) {
                d.brick(x, D, z);
            }
            for (final int z : EDGES) {
                d.set(x, D + 1, z, FENCE);
            }
            d.set(x, D - 1, 3, MAGMA);
        }
    }

    /** A pair of pillars under the deck at {@code x}, torn off at different lengths, with posts above them. */
    static void pillars(Draft d, int x, int north, int south) {
        d.stump(x, 1, D - 1, north);
        d.stump(x, 5, D - 1, south);
        for (final int z : EDGES) {
            d.fill(x, x, D + 1, D + 2, z, z, BRICK);
        }
    }

    /** The two halves of an arch between the pillars at {@code x0} and {@code x1}, under both edges of the deck. */
    static void arch(Draft d, int x0, int x1) {
        for (final int z : EDGES) {
            d.corbel(x0 + 1, D - 1, z, Direction.WEST);
            d.corbel(x1 - 1, D - 1, z, Direction.EAST);
        }
    }

    static void docks(Draft d, int x1, int z) {
        d.dock(0, D, z, FrontAndTop.WEST_UP, SPANS);
        d.dock(x1, D, z, FrontAndTop.EAST_UP, SPANS);
    }

    /** The plain stretch: one arch. */
    static Built bridge() {
        final Draft d = new Draft();
        deck(d, 0, 3);
        arch(d, 0, 4);
        pillars(d, 0, 6, 3);
        d.set(0, D + 3, 1, LAMP);
        docks(d, 3, 3);
        return d.built();
    }

    /** The same stretch, worse for wear. */
    static Built bridgeWorn() {
        final Draft d = new Draft();
        deck(d, 0, 3);
        arch(d, 0, 4);
        pillars(d, 0, 2, 7);
        d.set(1, D, 2, CRACKED);
        d.set(2, D, 4, CRACKED);
        d.set(3, D, 2, CRACKED);
        d.set(2, D + 1, 5, SLAB);
        d.clear(0, D + 2, 5);
        d.set(1, D, 4, MAGMA);
        d.corbel(1, D - 1, 4, Direction.NORTH);
        docks(d, 3, 3);
        return d.built();
    }

    /** A stretch with nether wart and a chest along its edges. */
    static Built balcony() {
        final Draft d = new Draft();
        deck(d, 0, 3);
        arch(d, 0, 4);
        pillars(d, 0, 4, 5);
        d.set(0, D + 3, 5, LAMP);
        d.wart(1, D + 1, 1, 3);
        d.wart(2, D + 1, 5, 3);
        d.chest(1, D + 1, 5, Direction.NORTH);
        docks(d, 3, 3);
        return d.built();
    }

    /** A plain crossing of two bridges. */
    static Built crossing() {
        final Draft d = new Draft();
        d.bricks(0, 4, D, D, 1, 5);
        d.set(2, D - 1, 3, MAGMA);
        pillars(d, 0, 5, 3);
        pillars(d, 4, 2, 6);
        d.set(0, D + 3, 1, LAMP);
        d.set(4, D + 3, 5, LAMP);
        docks(d, 4, 3);
        d.dock(2, D, 1, FrontAndTop.NORTH_UP, SPANS);
        d.dock(2, D, 5, FrontAndTop.SOUTH_UP, SPANS);
        return d.built();
    }

    /** Down one block, or up one when the bridge comes from the other side. */
    static Built stairDown() {
        final Draft d = new Draft();
        deck(d, 0, 1);
        pillars(d, 0, 4, 6);
        d.set(0, D + 3, 1, LAMP);
        d.stump(2, 1, D - 2, 2);
        d.stump(2, 5, D - 2, 4);
        for (int x = 2; x <= 3; x++) {
            d.bricks(x, x, D - 1, D - 1, 1, 5);
            d.set(x, D - 2, 3, MAGMA);
            for (final int z : EDGES) {
                d.set(x, D, z, FENCE);
            }
        }
        for (int z = 2; z <= 4; z++) {
            d.step(1, D, z, Direction.WEST);
        }
        d.dock(0, D, 3, FrontAndTop.WEST_UP, SPANS);
        d.dock(3, D - 1, 3, FrontAndTop.EAST_UP, SPANS);
        return d.built();
    }

    /** Part of the deck fell away. What is left is a ledge along the railing. */
    static Built broken() {
        final Draft d = new Draft();
        deck(d, 0, 7);
        pillars(d, 0, 6, 4);
        pillars(d, 7, 4, 2);
        d.set(7, D + 3, 1, LAMP);
        d.corbel(1, D - 1, 1, Direction.WEST);
        d.corbel(6, D - 1, 1, Direction.EAST);
        d.corbel(1, D - 1, 5, Direction.WEST);
        for (final int[] gone : new int[][]{{2, 5}, {3, 4}, {3, 5}, {4, 3}, {4, 4}, {4, 5}, {5, 4}, {5, 5}, {6, 5}}) {
            d.clear(gone[0], D, gone[1]);
            d.clear(gone[0], D + 1, gone[1]);
        }
        d.clear(3, D - 1, 3);
        d.clear(4, D - 1, 3);
        for (int x = 1; x <= 6; x++) {
            d.set(x, D, 2, x % 2 == 0 ? CRACKED : BRICK);
        }
        d.set(3, D, 3, CRACKED);
        d.set(5, D, 3, CRACKED);
        d.set(2, D, 4, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(6, D, 4, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.clear(1, D + 1, 5);
        d.set(4, D - 1, 2, POST);          // what still hangs under the hole
        d.set(4, D - 2, 2, FENCE);
        d.set(2, D - 1, 4, FENCE);
        d.set(5, D + 1, 3, SLAB);          // rubble
        d.set(1, D + 1, 4, SLAB);
        docks(d, 7, 3);
        return d.built();
    }

    /** A gate tower over the bridge, its portcullis pulled up. */
    static Built gate() {
        final Draft d = new Draft();
        d.bricks(0, 4, D, D, 0, 6);
        d.bricks(0, 4, D - 1, D - 1, 1, 5);
        for (int x = 0; x <= 4; x++) {     // the foot of the tower narrows down to one torn-off pillar
            d.corbel(x, D - 1, 0, Direction.SOUTH);
            d.corbel(x, D - 1, 6, Direction.NORTH);
        }
        d.bricks(1, 3, D - 2, D - 2, 2, 4);
        for (int z = 2; z <= 4; z++) {
            d.corbel(0, D - 2, z, Direction.EAST);
            d.corbel(4, D - 2, z, Direction.WEST);
        }
        for (int x = 1; x <= 3; x++) {
            d.corbel(x, D - 2, 1, Direction.SOUTH);
            d.corbel(x, D - 2, 5, Direction.NORTH);
        }
        d.bricks(1, 3, D - 4, D - 3, 3, 3);
        d.bricks(2, 2, D - 4, D - 3, 2, 4);
        d.stump(2, 3, D - 5, 3);
        for (final int z : new int[]{0, 6}) {
            final Direction in = z == 0 ? Direction.SOUTH : Direction.NORTH;
            d.bricks(0, 4, D + 1, D + 6, z, z);
            d.bricks(0, 4, D + 1, D + 6, z + in.getStepZ(), z + in.getStepZ());
            for (int y = D + 2; y <= D + 3; y++) {
                d.set(2, y, z, BARS);
                d.clear(2, y, z + in.getStepZ());
            }
            d.set(2, D + 1, z + in.getStepZ(), BRICK);
            d.fill(0, 4, D + 5, D + 5, z, z, RED);
            for (final int x : new int[]{0, 4}) {
                d.fill(x, x, D + 7, D + 8, z, z, BRICK);
                d.set(x, D + 9, z, FENCE);
                d.set(x, D + 5, z, CARVED);
            }
        }
        for (int x = 0; x <= 4; x += 4) {  // the arch on both faces
            d.corbel(x, D + 4, 2, Direction.NORTH);
            d.set(x, D + 4, 3, CARVED);
            d.corbel(x, D + 4, 4, Direction.SOUTH);
        }
        d.fill(0, 4, D + 5, D + 5, 2, 4, RED);
        d.bricks(0, 4, D + 6, D + 6, 2, 4);
        for (int z = 2; z <= 4; z++) {
            d.set(2, D + 4, z, BARS);
        }
        d.set(1, D + 4, 3, HANGING_LAMP);
        d.set(3, D + 4, 3, HANGING_LAMP);
        for (final int[] p : new int[][]{{0, 2}, {0, 4}, {4, 2}, {4, 4}, {2, 0}, {2, 6}}) {
            d.set(p[0], D + 7, p[1], BRICK);
        }
        d.fire(2, D + 7, 3);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.step(2 + side.getStepX(), D + 7, 3 + side.getStepZ(), side.getOpposite());
        }
        docks(d, 4, 3);
        return d.built();
    }

    /** A covered way with arched windows, under a pitched roof with a hole in it. */
    static Built gallery() {
        final Draft d = new Draft();
        deck(d, 0, 8);
        arch(d, 0, 4);
        arch(d, 4, 8);
        for (final int z : EDGES) {
            final int out = z == 1 ? 0 : 6;
            final Direction in = z == 1 ? Direction.SOUTH : Direction.NORTH;
            for (int x = 0; x <= 8; x++) {
                final boolean column = x % 4 == 0;
                d.brick(x, D + 1, z);
                if (column) {
                    d.bricks(x, x, D + 1, D + 4, z, z);
                    d.set(x, D + 4, z, CARVED);
                    d.bricks(x, x, D, D + 2, out, out);
                    d.step(x, D + 3, out, in);
                    d.corbel(x, D - 1, out, in);
                } else {
                    d.set(x, D + 2, z, FENCE);
                    if (x % 4 == 2) {
                        d.set(x, D + 3, z, FENCE);
                    } else {
                        d.corbel(x, D + 3, z, x % 4 == 1 ? Direction.WEST : Direction.EAST);
                    }
                    d.set(x, D + 4, z, RED);
                }
                d.step(x, D + 5, z, in);
                d.step(x, D + 6, z + in.getStepZ(), in);
                d.set(x, D + 4, out, StructureParts.stair(STAIRS, in, Half.BOTTOM));
            }
        }
        for (int x = 0; x <= 8; x++) {
            d.brick(x, D + 6, 3);
            d.set(x, D + 7, 3, x % 4 == 0 ? POST : SLAB);
        }
        for (int x = 0; x <= 8; x += 8) {  // the arch at both ends
            d.bricks(x, x, D + 5, D + 5, 2, 4);
            d.corbel(x, D + 4, 2, Direction.NORTH);
            d.corbel(x, D + 4, 4, Direction.SOUTH);
        }
        d.stump(0, 1, D - 1, 4);
        d.stump(0, 5, D - 1, 6);
        d.stump(4, 1, D - 1, 7);
        d.stump(4, 5, D - 1, 3);
        d.stump(8, 1, D - 1, 3);
        d.stump(8, 5, D - 1, 5);
        d.set(4, D + 5, 3, HANGING_LAMP);
        for (final int[] gone : new int[][]{{5, D + 5, 5}, {6, D + 5, 5}, {6, D + 6, 4}, {7, D + 6, 4}, {6, D + 4, 6}, {5, D + 4, 6}, {6, D + 7, 3}}) {
            d.clear(gone[0], gone[1], gone[2]);
        }
        d.set(6, D + 1, 4, SLAB);          // what came down
        docks(d, 8, 3);
        return d.built();
    }

    /** The bridge turns a corner in an open turret with a pointed roof. */
    static Built bend() {
        final Draft d = new Draft();
        final BiPredicate<Integer, Integer> floor = octagon(3, 5);
        turretFoot(d, 3, 3, floor, 3);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (!rim(floor, x, z)) {
                    continue;
                }
                final boolean post = Math.abs(x) + Math.abs(z) == 5;
                final boolean open = x == -3 && Math.abs(z) < 2 || z == 3 && Math.abs(x) < 2;
                if (post) {
                    d.bricks(3 + x, 3 + x, D + 1, D + 3, 3 + z, 3 + z);
                    d.set(3 + x, D + 4, 3 + z, CARVED);
                } else {
                    if (!open && Math.abs(x) + Math.abs(z) < 5) {
                        d.brick(3 + x, D + 1, 3 + z);
                        d.set(3 + x, D + 2, 3 + z, FENCE);
                    }
                    if (Math.abs(x) == 1 || Math.abs(z) == 1) {
                        d.corbel(3 + x, D + 4, 3 + z, Math.abs(x) == 3 ? z > 0 ? Direction.SOUTH : Direction.NORTH : x > 0 ? Direction.EAST : Direction.WEST);
                    } else {
                        d.set(3 + x, D + 4, 3 + z, RED);
                    }
                }
            }
        }
        d.spire(3, 3, D + 5, 3, 2, STAIRS, FENCE);
        d.set(3, D + 7, 3, BRICK);
        d.set(3, D + 6, 3, HANGING_LAMP);
        d.dock(0, D, 3, FrontAndTop.WEST_UP, SPANS);
        d.dock(3, D, 6, FrontAndTop.SOUTH_UP, SPANS);
        return d.built();
    }

    /** An eight-sided floor that narrows down to a torn-off pillar, like the foot of a turret. */
    static void turretFoot(Draft d, int cx, int cz, BiPredicate<Integer, Integer> floor, int r) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (floor.test(x, z)) {
                    d.set(cx + x, D, cz + z, (x + z) % 2 == 0 || rim(floor, x, z) ? BRICK : RED);
                }
            }
        }
        for (int i = 1; i <= r; i++) {
            final BiPredicate<Integer, Integer> course = octagon(r - i + 1, Math.max(r - i + 1, 2 * (r - i + 1) - 1));
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (!course.test(x, z) || !floor.test(x, z)) {
                        continue;
                    }
                    if (rim(course, x, z) && i < r) {
                        d.corbel(cx + x, D - i, cz + z, outward(x, z).getOpposite());
                    } else {
                        d.brick(cx + x, D - i, cz + z);
                    }
                }
            }
        }
        d.stump(cx, cz, D - r - 1, Math.min(4, D - r - 1));
    }

    /** Where bridges meet: a round place with a fire in the middle and the ribs of a fallen dome above it. */
    static Built rotunda() {
        final Draft d = new Draft();
        final BiPredicate<Integer, Integer> floor = octagon(5, 7);
        turretFoot(d, 5, 5, floor, 5);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (rim(floor, x, z) && Math.abs(x) != 5 && Math.abs(z) != 5) {
                    d.brick(5 + x, D + 1, 5 + z);
                    d.set(5 + x, D + 2, 5 + z, FENCE);
                }
            }
        }
        int n = 0;
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                for (final boolean longX : new boolean[]{false, true}) {
                    final int px = longX ? 5 * sx : 2 * sx;
                    final int pz = longX ? 2 * sz : 5 * sz;
                    final Direction in = longX ? sx > 0 ? Direction.WEST : Direction.EAST : sz > 0 ? Direction.NORTH : Direction.SOUTH;
                    final int height = new int[]{6, 3, 6, 5, 2, 6, 4, 6}[n++];
                    d.bricks(5 + px, 5 + px, D + 1, D + Math.min(height, 5), 5 + pz, 5 + pz);
                    if (height == 6) {     // a rib that still stands: it bends inward
                        d.set(5 + px, D + 4, 5 + pz, CARVED);
                        d.step(5 + px, D + 6, 5 + pz, in);
                        d.corbel(5 + px + in.getStepX(), D + 5, 5 + pz + in.getStepZ(), in.getOpposite());
                        d.brick(5 + px + in.getStepX(), D + 6, 5 + pz + in.getStepZ());
                        d.step(5 + px + in.getStepX(), D + 7, 5 + pz + in.getStepZ(), in);
                        d.corbel(5 + px + 2 * in.getStepX(), D + 6, 5 + pz + 2 * in.getStepZ(), in.getOpposite());
                        d.brick(5 + px + 2 * in.getStepX(), D + 7, 5 + pz + 2 * in.getStepZ());
                    } else {
                        d.set(5 + px, D + height + 1, 5 + pz, height % 2 == 0 ? SLAB : POST);
                    }
                }
            }
        }
        d.fire(5, D + 1, 5);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.step(5 + side.getStepX(), D + 1, 5 + side.getStepZ(), side.getOpposite());
        }
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                d.set(5 + sx, D + 1, 5 + sz, RED_POST);
            }
        }
        docks(d, 10, 5);
        d.dock(5, D, 0, FrontAndTop.NORTH_UP, SPANS);
        d.dock(5, D, 10, FrontAndTop.SOUTH_UP, SPANS);
        return d.built();
    }
}
