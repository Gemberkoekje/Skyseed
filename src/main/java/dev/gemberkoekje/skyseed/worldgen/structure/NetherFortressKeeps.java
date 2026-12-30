package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/**
 * The hearts of the Nether fortress. Each stands in the middle of its island, holds the one blaze spawner, can be reached
 * from the ground, and has bridges going out over the edge. The oldest one is in {@code NetherFortressTemplates}.
 */
final class NetherFortressKeeps {
    private NetherFortressKeeps() {}

    /** The great tower: a hall at the foot, the bridges on the first floor, and the blaze on the roof under a broken crown. */
    static Built tower() {
        final Draft d = new Draft();
        final int c = 6;
        final int deck = 6;
        final int roof = 12;
        final BiPredicate<Integer, Integer> in = octagon(4, 6);
        final BiPredicate<Integer, Integer> all = octagon(5, 7);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (!all.test(x, z)) {
                    continue;
                }
                if (in.test(x, z)) {
                    for (final int y : new int[]{0, deck, roof}) {
                        d.set(c + x, y, c + z, Math.max(Math.abs(x), Math.abs(z)) == 2 ? RED : BRICK);
                    }
                    continue;
                }
                d.bricks(c + x, c + x, 0, roof, c + z, c + z);
                final boolean vertex = Math.abs(x) + Math.abs(z) == 7 && (Math.abs(x) == 5 || Math.abs(z) == 5);
                for (final int y : new int[]{deck, roof}) {
                    d.set(c + x, y, c + z, vertex ? CARVED : RED);
                }
                d.brick(c + x, roof + 1, c + z);
                if (vertex) {
                    d.bricks(c + x, c + x, roof + 1, roof + 2, c + z, c + z);
                } else if ((x + z) % 2 == 0) {
                    d.brick(c + x, roof + 2, c + z);
                }
            }
        }
        // the crown: ribs that bend inward over the blaze, some of them broken off
        int n = 0;
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                for (final boolean longX : new boolean[]{true, false}) {
                    final int x = c + (longX ? 5 : 2) * sx;
                    final int z = c + (longX ? 2 : 5) * sz;
                    final Direction to = longX ? sx > 0 ? Direction.WEST : Direction.EAST : sz > 0 ? Direction.NORTH : Direction.SOUTH;
                    final int height = new int[]{6, 3, 6, 6, 4, 6, 6, 2}[n++];
                    d.bricks(x, x, roof + 3, roof + Math.min(height, 5), z, z);
                    if (height == 6) {
                        d.set(x, roof + 5, z, CARVED);
                        rib(d, x, roof + 6, z, to);
                    } else {
                        d.set(x, roof + height + 1, z, height % 2 == 0 ? SLAB : POST);
                    }
                }
            }
        }
        // buttresses north and south, and a bridgehead on pillars east and west
        for (final int sx : new int[]{-2, 2}) {
            for (final int z : new int[]{0, 12}) {
                d.bricks(c + sx, c + sx, 0, 8, z, z);
                d.step(c + sx, 9, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
            }
        }
        for (final int x : new int[]{0, 12}) {
            final Direction wall = x == 0 ? Direction.EAST : Direction.WEST;
            for (int z = 4; z <= 8; z++) {
                d.brick(x, deck, z);
            }
            for (final int z : new int[]{4, 8}) {
                d.bricks(x, x, 0, deck - 1, z, z);
                d.set(x, deck + 1, z, BRICK);
                d.set(x, deck + 2, z, POST);
                d.corbel(x, deck - 1, z == 4 ? 5 : 7, z == 4 ? Direction.NORTH : Direction.SOUTH);
            }
            d.corbel(x, deck - 1, 6, wall);
            final int w = x == 0 ? 1 : 11;
            for (int z = 5; z <= 7; z++) { // the gate to the bridge
                d.clear(w, w, deck + 1, deck + 3, z, z);
            }
            d.corbel(w, deck + 3, 5, Direction.NORTH);
            d.corbel(w, deck + 3, 7, Direction.SOUTH);
            d.set(w, deck + 4, 6, CARVED);
        }
        for (final int z : new int[]{1, 11}) { // tall arched windows north and south, and the door at the foot
            for (int x = 5; x <= 7; x++) {
                d.set(x, deck + 2, z, FENCE);
                d.set(x, deck + 3, z, FENCE);
            }
            d.set(6, deck + 4, z, FENCE);
            d.corbel(5, deck + 4, z, Direction.WEST);
            d.corbel(7, deck + 4, z, Direction.EAST);
        }
        d.clear(5, 7, 1, 3, 11, 11);
        d.corbel(5, 3, 11, Direction.WEST);
        d.corbel(7, 3, 11, Direction.EAST);
        d.set(6, 4, 11, CARVED);
        for (int x = 5; x <= 7; x++) {
            d.brick(x, 0, 12);
        }
        // Over the middle of the door only: where another piece stands against the tower, a ledge as wide as the gap between
        // the buttresses is a hole you can fall into and not get out of.
        d.set(6, 4, 12, StructureParts.stair(STAIRS, Direction.NORTH, Half.BOTTOM));
        d.set(6, 2, 1, FENCE);
        d.set(6, 3, 1, FENCE);
        flight(d, 1, new int[]{2, 3, 4}, 4, 1);      // along the north wall, up to the bridges
        flight(d, deck + 1, new int[]{8, 9, 10}, 8, -1); // along the south wall, up to the roof
        d.fire(6, 0, 7);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.set(6 + side.getStepX(), 1, 7 + side.getStepZ(), StructureParts.stair(STAIRS, side.getOpposite(), Half.BOTTOM));
        }
        d.wart(3, 0, 8, 3);
        d.wart(9, 0, 8, 3);
        d.wart(2, 0, 7, 3);
        d.wart(10, 0, 7, 2);
        d.set(6, deck - 1, 9, HANGING_LAMP);
        d.set(9, roof - 1, 5, HANGING_LAMP);
        d.set(4, roof - 1, 7, HANGING_LAMP);
        d.set(3, deck - 1, 6, HANGING_LAMP);
        d.throne(6, roof + 1, 6);
        d.lamp(8, roof + 1, 3);
        d.dock(12, deck, 6, FrontAndTop.EAST_UP, FIRST);
        d.dock(0, deck, 6, FrontAndTop.WEST_UP, FIRST);
        return anchored(d, 6, 6);
    }

    /** One rib of a broken dome: three courses that lean {@code to} the middle from ({@code x}, {@code y}, {@code z}) up. */
    private static void rib(Draft d, int x, int y, int z, Direction to) {
        final int dx = to.getStepX();
        final int dz = to.getStepZ();
        d.step(x, y, z, to);
        d.corbel(x + dx, y - 1, z + dz, to.getOpposite());
        d.brick(x + dx, y, z + dz);
        d.step(x + dx, y + 1, z + dz, to);
        d.corbel(x + 2 * dx, y, z + 2 * dz, to.getOpposite());
        d.brick(x + 2 * dx, y + 1, z + 2 * dz);
        d.set(x + 2 * dx, y + 2, z + 2 * dz, SLAB);
    }

    /** Six steps three wide, from {@code x0} on in direction {@code dir}, with solid brick below and a hole and railing above. */
    private static void flight(Draft d, int y0, int[] zs, int x0, int dir) {
        final Direction up = dir > 0 ? Direction.EAST : Direction.WEST;
        final int rail = zs[0] < 6 ? zs[2] + 1 : zs[0] - 1;
        final BiPredicate<Integer, Integer> in = octagon(4, 6); // a step in the cut corner would break the wall
        for (int i = 0; i < 6; i++) {
            final int x = x0 + dir * i;
            for (final int z : zs) {
                if (!in.test(x - 6, z - 6)) {
                    continue;
                }
                for (int y = y0; y < y0 + i; y++) {
                    d.brick(x, y, z);
                }
                d.step(x, y0 + i, z, up);
                if (i >= 2 && i < 5) {
                    d.clear(x, y0 + 5, z);
                }
            }
            if (i >= 1 && i < 5) {
                d.set(x, y0 + 6, rail, FENCE);
            }
        }
        for (final int z : zs) {
            if (in.test(x0 + dir - 6, z - 6)) {
                d.set(x0 + dir, y0 + 6, z, FENCE);
            }
        }
    }

    /** The long hall: a pillared nave with a steep roof that came down on one side, and the blaze before a burning window. */
    static Built hall() {
        final Draft d = new Draft();
        final int deck = 2;
        // a base with arches all round, a glow below the floor
        d.bricks(1, 13, deck, deck, 2, 10);
        for (int x = 1; x <= 13; x++) {
            for (final int z : new int[]{2, 10}) {
                final int at = Math.floorMod(x - 1, 4);
                if (at == 0) {
                    d.bricks(x, x, 0, 1, z, z);
                } else if (at != 2) {
                    d.corbel(x, 1, z, at == 1 ? Direction.WEST : Direction.EAST);
                }
            }
        }
        for (int z = 2; z <= 10; z++) {
            for (final int x : new int[]{1, 13}) {
                final int at = Math.floorMod(z - 2, 4);
                if (at == 0) {
                    d.bricks(x, x, 0, 1, z, z);
                } else if (at != 2) {
                    d.corbel(x, 1, z, at == 1 ? Direction.NORTH : Direction.SOUTH);
                }
            }
        }
        for (int x = 4; x <= 10; x += 3) {
            d.set(x, 1, 6, MAGMA);
        }
        d.bricks(7, 7, 0, 1, 4, 4);
        d.bricks(7, 7, 0, 1, 8, 8);
        for (int x = 2; x <= 12; x++) {    // floor: a red border along the nave
            d.set(x, deck, 5, RED);
            d.set(x, deck, 7, RED);
        }
        for (int x = 1; x <= 13; x++) {
            for (final int z : new int[]{2, 10}) {
                final Direction in = z == 2 ? Direction.SOUTH : Direction.NORTH;
                final int out = z - in.getStepZ();
                final int at = Math.floorMod(x - 1, 4);
                d.bricks(x, x, deck + 1, deck + 6, z, z);
                d.set(x, deck + 6, z, at == 0 ? CARVED : RED);
                if (at == 0) {             // a buttress with a pinnacle
                    d.bricks(x, x, 0, deck + 5, out, out);
                    d.set(x, deck + 6, out, CARVED);
                    d.set(x, deck + 7, out, POST);
                    d.set(x, deck + 8, out, FENCE);
                } else {
                    for (int y = deck + 2; y <= deck + 4; y++) {
                        d.set(x, y, z, FENCE);
                    }
                    if (at == 2) {
                        d.set(x, deck + 5, z, FENCE);
                    } else {
                        d.corbel(x, deck + 5, z, at == 1 ? Direction.WEST : Direction.EAST);
                    }
                    d.step(x, deck + 6, out, in);
                }
                for (int i = 0; i < 4; i++) { // the roof, open to its ridge from inside
                    final int rz = z + i * in.getStepZ();
                    d.step(x, deck + 7 + i, rz, in);
                    if (i > 0) {
                        d.corbel(x, deck + 6 + i, rz, in.getOpposite());
                    }
                }
            }
            d.brick(x, deck + 10, 6);
            d.brick(x, deck + 11, 6);
            d.set(x, deck + 12, 6, Math.floorMod(x - 1, 4) == 0 ? POST : SLAB);
        }
        for (final int x : new int[]{1, 13}) { // both gables
            for (int z = 3; z <= 9; z++) {
                d.bricks(x, x, deck + 1, deck + 6 + Math.min(z - 2, 10 - z), z, z);
            }
            for (final int z : new int[]{2, 10}) {
                d.bricks(x, x, deck + 7, deck + 9, z, z);
                d.set(x, deck + 10, z, POST);
                d.set(x, deck + 11, z, FENCE);
            }
        }
        for (int y = -3; y <= 3; y++) {    // the burning window behind the blaze
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(z) + Math.max(0, Math.abs(y) - 1) <= 2) {
                    d.set(1, deck + 6 + y, 6 + z, y == 0 && z == 0 ? CARVED : (y == 0 || z == 0) && Math.abs(y) < 3 && Math.abs(z) < 2 ? RED : GLASS);
                }
            }
        }
        d.clear(13, 13, deck + 1, deck + 4, 5, 7); // the gate to the bridge, a window above it
        d.corbel(13, deck + 4, 5, Direction.NORTH);
        d.corbel(13, deck + 4, 7, Direction.SOUTH);
        d.set(13, deck + 5, 6, CARVED);
        for (int y = deck + 7; y <= deck + 8; y++) {
            for (int z = 5; z <= 7; z++) {
                d.set(13, y, z, FENCE);
            }
        }
        for (int z = 4; z <= 8; z++) {
            d.brick(14, deck, z);
        }
        for (final int z : new int[]{4, 8}) {
            d.bricks(14, 14, 0, 1, z, z);
            d.set(14, deck + 1, z, BRICK);
            d.set(14, deck + 2, z, LAMP);
        }
        for (final int x : new int[]{6, 7, 8}) { // side doors: north to a second bridge, south down to the ground
            d.clear(x, x, deck + 1, deck + 3, 2, 2);
            d.clear(x, x, deck + 1, deck + 3, 10, 10);
        }
        for (final int z : new int[]{2, 10}) {
            d.corbel(6, deck + 3, z, Direction.WEST);
            d.corbel(8, deck + 3, z, Direction.EAST);
            d.set(7, deck + 4, z, RED);
        }
        for (int x = 5; x <= 9; x++) {
            d.brick(x, deck, 1);
            d.brick(x, deck, 0);
            d.corbel(x, 1, 0, Direction.SOUTH);
        }
        for (final int x : new int[]{5, 9}) {
            d.bricks(x, x, 0, 1, 0, 0);
            d.set(x, deck + 1, 0, BRICK);
            d.set(x, deck + 2, 0, POST);
        }
        for (int x = 6; x <= 8; x++) {
            d.brick(x, 0, 11);
            d.brick(x, 1, 11);
            d.step(x, deck, 11, Direction.NORTH);
            d.brick(x, 0, 12);
            d.step(x, 1, 12, Direction.NORTH);
        }
        for (final int x : new int[]{5, 9}) { // two rows of pillars
            for (final int z : new int[]{4, 8}) {
                d.bricks(x, x, deck + 1, deck + 7, z, z);
                d.set(x, deck + 1, z, CARVED);
                d.set(x, deck + 5, z, CARVED);
                d.corbel(x - 1, deck + 7, z, Direction.EAST);
                d.corbel(x + 1, deck + 7, z, Direction.WEST);
                d.brick(x, deck + 8, z);
            }
        }
        for (final int x : new int[]{5, 9}) { // a beam from pillar to pillar
            for (int z = 5; z <= 7; z++) {
                d.brick(x, deck + 9, z);
            }
            d.corbel(x, deck + 8, 5, Direction.NORTH);
            d.corbel(x, deck + 8, 7, Direction.SOUTH);
            d.set(x, deck + 8, 6, HANGING_LAMP);
        }
        for (int z = 4; z <= 8; z++) {     // the place of the blaze, two steps up
            for (int x = 2; x <= 3; x++) {
                d.brick(x, deck + 1, z);
            }
            d.step(4, deck + 1, z, Direction.WEST);
        }
        for (final int z : new int[]{3, 9}) {
            d.wart(2, deck, z, 3);
            d.wart(3, deck, z, 2);
        }
        d.throne(3, deck + 2, 6);
        // the roof came down over the south-east corner
        for (int x = 9; x <= 12; x++) {
            for (int i = 0; i < 4; i++) {
                if (i + x >= 11 && !(x == 12 && i == 3) && !(x == 9 && i == 3)) {
                    d.clear(x, deck + 7 + i, 10 - i);
                    d.clear(x, deck + 6 + i, 10 - i);
                }
            }
        }
        for (int x = 10; x <= 12; x++) {
            d.set(x, deck + 6, 10, x == 11 ? SLAB : RED);
            d.clear(x, deck + 6, 11);
        }
        d.set(11, deck + 1, 8, CRACKED);
        d.set(12, deck + 1, 8, SLAB);
        d.set(11, deck + 1, 9, BRICK);
        d.set(11, deck + 2, 9, SLAB);
        d.set(10, deck + 1, 9, SLAB);
        d.step(12, deck + 1, 9, Direction.WEST);
        d.fire(12, deck, 3);
        d.lamp(5, deck + 1, 3);
        d.lamp(9, deck + 1, 3);
        d.lamp(5, deck + 1, 9);
        d.dock(14, deck, 6, FrontAndTop.EAST_UP, FIRST);
        d.dock(7, deck, 0, FrontAndTop.NORTH_UP, FIRST);
        return anchored(d, 7, 6);
    }

    /** The high bridge: it crosses the whole island on great arches. The blaze has its throne on a balcony halfway. */
    static Built viaduct() {
        final Draft d = new Draft();
        final int deck = 9;
        for (int x = 0; x <= 14; x++) {
            for (int z = 4; z <= 8; z++) {
                d.brick(x, deck, z);
            }
            for (final int z : new int[]{4, 8}) {
                d.set(x, deck + 1, z, FENCE);
            }
        }
        for (final int[] pier : new int[][]{{0, 1}, {6, 8}, {13, 14}}) {
            for (final int z : new int[]{4, 7}) { // two legs each, with an arch between them
                d.bricks(pier[0], pier[1], 0, deck - 1, z, z + 1);
                d.fill(pier[0], pier[1], 5, 5, z, z + 1, RED);
            }
            d.bricks(pier[0], pier[1], deck - 3, deck - 1, 6, 6);
            for (final int z : new int[]{4, 8}) {
                for (final int x : pier) {
                    d.set(x, deck + 1, z, BRICK);
                    d.set(x, deck + 2, z, x == 0 || x == 14 ? BRICK : POST);
                    if (x == 0 && z == 4 || x == 14 && z == 8) {
                        d.set(x, deck + 3, z, LAMP);
                    }
                }
            }
        }
        for (int z = 4; z <= 8; z++) {     // two great arches
            for (final int[] a : new int[][]{{2, 5}, {9, 12}}) {
                d.corbel(a[0], deck - 2, z, Direction.WEST);
                d.brick(a[0], deck - 1, z);
                d.corbel(a[0] + 1, deck - 1, z, Direction.WEST);
                d.corbel(a[1], deck - 2, z, Direction.EAST);
                d.brick(a[1], deck - 1, z);
                d.corbel(a[1] - 1, deck - 1, z, Direction.EAST);
            }
        }
        // the stair up from the ground, along the north side
        for (int i = 0; i < 9; i++) {
            final int x = 2 + i;
            for (int z = 2; z <= 3; z++) {
                d.step(x, 1 + i, z, Direction.EAST);
                for (int y = i > 4 ? i - 1 : 0; y <= i; y++) {
                    d.brick(x, y, z);
                }
            }
            if (i > 1 && i < 8) {
                d.set(x, 2 + i, 2, POST);
            }
        }
        for (final int x : new int[]{6, 10}) { // it leans on two pillars of its own
            d.bricks(x, x, 0, x - 3, 2, 3);
        }
        d.corbel(9, 6, 2, Direction.EAST);
        d.corbel(9, 6, 3, Direction.EAST);
        d.corbel(7, 4, 2, Direction.WEST);
        d.corbel(7, 4, 3, Direction.WEST);
        for (int x = 11; x <= 12; x++) {
            for (int z = 2; z <= 3; z++) {
                d.brick(x, deck, z);
                d.corbel(x, deck - 1, z, x == 11 ? Direction.WEST : Direction.EAST);
            }
            d.clear(x, deck + 1, 4);
            d.set(x, deck + 1, 2, POST);
        }
        // the balcony of the blaze, on a round pillar against the middle pier
        for (int x = 4; x <= 10; x++) {
            for (int z = 9; z <= 12; z++) {
                if (z == 12 && (x < 5 || x > 9)) {
                    continue;
                }
                d.brick(x, deck, z);
                final boolean edge = x == 4 || x == 10 || z == 12;
                if (edge) {
                    d.set(x, deck + 1, z, FENCE);
                }
            }
        }
        for (int x = 5; x <= 9; x++) {
            d.clear(x, deck + 1, 8);
            for (int z = 9; z <= 11; z++) {
                d.brick(x, deck - 1, z);
            }
            d.corbel(x, deck - 1, 12, Direction.NORTH);
        }
        for (int z = 9; z <= 11; z++) {
            d.corbel(4, deck - 1, z, Direction.EAST);
            d.corbel(10, deck - 1, z, Direction.WEST);
        }
        d.bricks(6, 8, 0, deck - 2, 9, 11);
        for (int z = 9; z <= 11; z++) {
            d.corbel(5, deck - 2, z, Direction.EAST);
            d.corbel(9, deck - 2, z, Direction.WEST);
            d.set(6, 3, z, RED);
            d.set(8, 3, z, RED);
        }
        for (int x = 6; x <= 8; x++) {
            d.set(x, 3, 11, RED);
        }
        for (final int x : new int[]{4, 10}) { // two horns beside the throne
            d.bricks(x, x, deck + 1, deck + 4, 11, 11);
            d.set(x, deck + 4, 11, CARVED);
            d.set(x, deck + 5, 11, BRICK);
            final Direction to = x == 4 ? Direction.EAST : Direction.WEST;
            d.step(x, deck + 6, 11, to);
            d.corbel(x + to.getStepX(), deck + 5, 11, to.getOpposite());
            d.brick(x + to.getStepX(), deck + 6, 11);
            d.set(x + to.getStepX(), deck + 7, 11, POST);
            d.set(x + to.getStepX(), deck + 8, 11, FENCE);
            d.bricks(x, x, deck + 1, deck + 2, 8, 8);
            d.set(x, deck + 3, 8, LAMP);
        }
        for (int x = 6; x <= 8; x++) {     // a fence behind the blaze, as high as itself
            d.set(x, deck + 1, 12, BRICK);
            d.set(x, deck + 2, 12, FENCE);
            d.set(x, deck + 3, 12, x == 7 ? FENCE : RED_SLAB);
        }
        d.set(7, deck + 4, 12, RED_SLAB);
        d.throne(7, deck + 1, 10);
        d.wart(3, 0, 10, 3);
        d.wart(4, 0, 11, 3);
        d.wart(10, 0, 11, 2);
        d.wart(11, 0, 10, 3);
        d.dock(14, deck, 6, FrontAndTop.EAST_UP, FIRST);
        d.dock(0, deck, 6, FrontAndTop.WEST_UP, FIRST);
        return anchored(d, 7, 6);
    }

    /** The piece with the connector that sets it on its island, at ({@code x}, {@code z}) in its lowest layer. */
    static Built anchored(Draft d, int x, int z) {
        StructureParts.anchor(d.m, d.bes, new BlockPos(x, 0, z), "minecraft:nether_bricks");
        return d.built();
    }
}
