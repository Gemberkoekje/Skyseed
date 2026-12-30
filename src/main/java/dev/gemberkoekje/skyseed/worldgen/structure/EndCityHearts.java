package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/**
 * The main buildings of the End City, the ones that stand on the island. In each of them the stair to the tower above starts,
 * there is a treasure, and a jetty leads to the harbour, which every city has: the ship with the elytra lies there.
 */
final class EndCityHearts {
    private EndCityHearts() {}

    /** The way out to the harbour: three wide between low walls, from {@code x0} to {@code x1} round row {@code z}. */
    private static void jetty(Draft d, int x0, int x1, int z, Direction out) {
        for (int x = x0; x <= x1; x++) {
            for (int i = -1; i <= 1; i++) {
                d.set(x, 0, z + i, (x + i) % 2 == 0 ? BRICK : PURPUR);
            }
            for (final int i : new int[]{-2, 2}) {
                d.set(x, 0, z + i, PURPUR);
                d.set(x, 1, z + i, POST);
            }
        }
        final int end = out == Direction.EAST ? x1 : x0;
        for (final int i : new int[]{-2, 2}) {
            d.set(end, 1, z + i, PILLAR);
            d.rod(end, 2, z + i);
        }
        d.dock(end, 0, z, out, HARBOUR);
    }

    /** What stands below the stair, against the north wall: goods from the ships, or what they took to read. */
    private static void stores(Draft d, boolean books) {
        for (int x = 5; x <= 7; x++) {
            d.set(x, 1, 2, books ? BOOKS : StructureParts.standingBarrel());
        }
        d.set(7, 2, 2, books ? BOOKS : DARK_WOOL);
        d.set(6, 2, 2, books ? StructureParts.candles(Blocks.PURPLE_CANDLE, 3) : WOOL);
        d.set(8, 1, 2, books ? BOOKS : WOOL);
        d.set(8, 2, 2, books ? BOOKS : StructureParts.standingBarrel());
        d.rod(8, 3, 2);
    }

    /** What sets the building on its island: an anchor in the floor at (x, z), over the middle of the island. */
    private static void stand(Draft d, int x, int z) {
        StructureParts.anchor(d.m, d.bes, new BlockPos(x, 0, z), "minecraft:end_stone_bricks");
    }

    /** The banded wall of the old base: brick at the foot and the top, pillars between the bays. */
    private static BlockState banded(int i, int y, int top) {
        return i == 1 || i == 9 || i == 3 || i == 7 ? PILLAR : y <= 2 || y == top ? BRICK : PURPUR;
    }

    /** The base there always was, its corners clasped by pillars. Now you can go up in it. */
    static Built keep() {
        final Draft d = new Draft();
        d.fill(1, 9, 0, 0, 1, 9, PURPUR);
        d.fill(3, 7, 0, 0, 3, 7, BRICK);
        d.fill(4, 6, 0, 0, 4, 6, PURPUR);
        d.walls(1, 9, 1, 8, (side, i, y) -> i == 5 && y >= 4 && y <= 6 ? GLASS : banded(i, y, 8));
        d.course(STAIRS, 0, 10, 1, Half.BOTTOM);
        for (final int x : new int[]{0, 10}) {
            for (final int z : new int[]{0, 10}) {
                final int ix = x == 0 ? 1 : 9;
                final int iz = z == 0 ? 1 : 9;
                for (final int[] c : new int[][]{{x, z}, {ix, z}, {x, iz}}) {
                    d.fill(c[0], c[0], 0, 1, c[1], c[1], BRICK);
                    d.fill(c[0], c[0], 2, 7, c[1], c[1], PILLAR);
                    d.set(c[0], 8, c[1], PURPUR);
                }
            }
        }
        d.fill(4, 6, 0, 0, 10, 10, BRICK);              // the front door, with its step and hood
        d.clear(5, 5, 1, 2, 9, 10);
        d.fill(4, 4, 1, 2, 10, 10, PILLAR);
        d.fill(6, 6, 1, 2, 10, 10, PILLAR);
        for (int x = 4; x <= 6; x++) {
            d.step(x, 3, 10, Direction.NORTH);
        }
        d.clear(9, 9, 1, 2, 5, 5);                      // and the way to the harbour, level all the way
        d.clear(10, 10, 1, 1, 4, 6);
        jetty(d, 10, 12, 5, Direction.EAST);
        d.flight(0, 9);
        d.treasure(7, 1, 7, Direction.NORTH);
        d.set(8, 1, 8, PILLAR);
        d.rod(8, 2, 8);
        d.set(2, 1, 8, PILLAR);
        d.rod(2, 2, 8);
        d.step(8, 1, 7, Direction.EAST);
        d.step(3, 1, 8, Direction.SOUTH);
        for (int z = 6; z <= 9; z++) {
            d.set(5, 1, z, z % 2 == 0 ? DARK_CARPET : CARPET);
        }
        stores(d, false);
        stand(d, 5, 5);
        d.top(8, FIRST_TIER);
        return d.built();
    }

    /** The tower with a hall against it: a steep roof, a coloured window, and the treasure under it. */
    static Built hall() {
        final Draft d = new Draft();
        d.fill(1, 9, 0, 0, 1, 9, PURPUR);
        d.walls(1, 9, 1, 8, (side, i, y) -> side == Direction.SOUTH && i > 3 && i < 7 && y >= 4 && y <= 6 && !(y == 6 && i != 5) ? GLASS
                : side == Direction.NORTH && i >= 3 && i <= 6 && (y == i + 2 || y == i + 1) && y < 8 ? GLASS : banded(i, y, 8));
        for (final int x : new int[]{0, 10}) {          // buttresses on the corners
            for (final int z : new int[]{0, 10}) {
                final Direction in = x == 0 ? Direction.EAST : Direction.WEST;
                d.fill(x, x, 0, 2, z, z, BRICK);
                d.fill(x, x, 3, 6, z, z, PILLAR);
                d.step(BRICK_STAIRS, x, 7, z, in);
            }
        }
        // The hall: five wide inside, its roof as high as the tower's first floor.
        final int far = 16;
        d.fill(10, far, 0, 0, 2, 8, PURPUR);
        for (int x = 10; x <= far; x++) {
            for (final int z : new int[]{2, 8}) {
                final boolean pier = x % 3 == 1;
                d.fill(x, x, 1, 4, z, z, pier ? PILLAR : PURPUR);
                d.set(x, 1, z, BRICK);
                if (!pier) {
                    d.fill(x, x, 2, 3, z, z, x % 3 == 2 ? GLASS : DARK_GLASS);
                } else {
                    final int out = z == 2 ? 1 : 9;
                    d.fill(x, x, 0, 1, out, out, BRICK);
                    d.set(x, 2, out, PILLAR);
                    d.step(BRICK_STAIRS, x, 3, out, z == 2 ? Direction.SOUTH : Direction.NORTH);
                }
            }
            for (int k = 0; k <= 3; k++) {
                d.step(k % 2 == 0 ? STAIRS : BRICK_STAIRS, x, 4 + k, 1 + k, Direction.SOUTH);
                d.step(k % 2 == 0 ? STAIRS : BRICK_STAIRS, x, 4 + k, 9 - k, Direction.NORTH);
                if (k > 0) {
                    d.corbel(x, 3 + k, 1 + k, Direction.NORTH);
                    d.corbel(x, 3 + k, 9 - k, Direction.SOUTH);
                }
            }
            d.set(x, 7, 5, x % 3 == 1 ? BRICK : PURPUR);
            d.set(x, 8, 5, x % 3 == 1 ? POST : BRICK_SLAB);
            if (x % 3 == 1) {
                d.set(x, 6, 5, PURPUR);
            }
        }
        for (int z = 3; z <= 7; z++) {                  // the gable, with the great window in it
            for (int y = 1; y <= 7 - Math.abs(z - 5); y++) {
                final int away = Math.abs(z - 5) + Math.abs(y - 4);
                d.set(far, y, z, y <= 1 ? BRICK : away == 0 ? Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState() : away <= 2 ? away == 1 ? GLASS : DARK_GLASS : PURPUR);
            }
        }
        d.clear(9, 9, 1, 4, 4, 6);                      // a wide arch between tower and hall
        d.corbel(9, 4, 4, Direction.NORTH);
        d.corbel(9, 4, 6, Direction.SOUTH);
        for (int x = 6; x <= 12; x++) {
            d.set(x, 1, 5, DARK_CARPET);
        }
        for (final int x : new int[]{11, 12}) {         // benches along the carpet
            d.step(x, 1, 3, Direction.EAST);
            d.step(x, 1, 7, Direction.EAST);
        }
        d.treasure(14, 1, 5, Direction.WEST);
        d.rod(12, 6, 5, Direction.DOWN);
        d.rod(14, 6, 5, Direction.DOWN);
        d.set(15, 1, 3, PILLAR);
        d.rod(15, 2, 3);
        d.set(15, 1, 7, PILLAR);
        d.rod(15, 2, 7);
        d.fill(4, 6, 0, 0, 10, 10, BRICK);
        d.doorway(5, 1, 9, Direction.SOUTH);
        d.doorway(1, 1, 7, Direction.WEST);
        jetty(d, -1, 0, 7, Direction.WEST);
        d.fill(0, 0, 0, 0, 5, 9, PURPUR);
        d.set(0, 0, 7, BRICK);
        d.flight(0, 9);
        stores(d, true);
        stand(d, 7, 5);
        d.set(7, 1, 5, DARK_CARPET);
        d.top(8, FIRST_TIER);
        return d.built();
    }

    /** The gate: two legs with an arch between them, and a room above the arch. */
    static Built gate() {
        final Draft d = new Draft();
        final int room = 6;
        d.fill(1, 9, 0, 0, 0, 10, PURPUR);
        for (int z = 0; z <= 10; z++) {                 // the road under the arch
            for (int x = 4; x <= 6; x++) {
                d.set(x, 0, z, (x + z) % 2 == 0 ? BRICK : PURPUR);
            }
        }
        for (final int x0 : new int[]{1, 7}) {
            for (int y = 1; y < room; y++) {
                for (int x = x0; x <= x0 + 2; x++) {
                    for (int z = 0; z <= 10; z++) {
                        if (x != x0 + 1 || z == 0 || z == 10) {
                            final boolean corner = (z == 0 || z == 10) && x != x0 + 1;
                            d.set(x, y, z, y == 1 ? BRICK : corner || z % 5 == 0 && x != x0 + 1 ? PILLAR : y == 5 ? BRICK : PURPUR);
                        }
                    }
                }
            }
            for (final int z : new int[]{0, 10}) {      // the ends of the legs stand out and slope back
                d.set(x0 + 1, 3, z, GLASS);
                d.set(x0 + 1, 4, z, GLASS);
                for (int x = x0; x <= x0 + 2; x++) {
                    d.step(BRICK_STAIRS, x, room, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
                }
            }
        }
        for (int z = 1; z <= 9; z++) {                  // the arch
            d.fill(4, 6, 5, 5, z, z, z % 4 == 1 ? BRICK : PURPUR);
            d.corbel(4, 4, z, Direction.WEST);
            d.corbel(6, 4, z, Direction.EAST);
        }
        d.rod(5, 4, 3, Direction.DOWN);
        d.rod(5, 4, 7, Direction.DOWN);
        // The room above it.
        d.fill(1, 9, room, room, 1, 9, PURPUR);
        d.fill(4, 6, room, room, 5, 7, BRICK);
        d.walls(1, 9, room + 1, 11, (side, i, y) -> {
            final int h = y - room;
            final boolean wide = side == Direction.SOUTH || side == Direction.NORTH;
            return i == 1 || i == 9 || i == 3 || i == 7 ? PILLAR
                    : side == Direction.SOUTH && Math.abs(i - 5) + Math.abs(h - 3) <= 1 ? GLASS
                    : side == Direction.NORTH && i >= 3 && i <= 6 && (h == i || h == i + 1) && h < 5 ? GLASS
                    : !wide && i == 5 && h >= 2 && h <= 3 ? DARK_GLASS
                    : h == 1 || h == 5 ? BRICK : PURPUR;
        });
        for (final int e : new int[]{0, 10}) {          // brackets that carry the storey above
            for (final int i : new int[]{1, 3, 7, 9}) {
                d.corbel(e, 11, i, e == 0 ? Direction.EAST : Direction.WEST);
                d.corbel(e, 10, i, e == 0 ? Direction.EAST : Direction.WEST);
            }
        }
        d.flight(0, 12);
        d.clear(2, 2, room, room, 4, 6);
        d.step(BRICK_STAIRS, 2, 5, 4, Direction.NORTH);
        d.fill(3, 3, room + 1, room + 1, 4, 6, POST);
        d.set(3, room + 1, 7, POST);
        d.rod(3, room + 2, 7);
        d.clear(3, 3, 1, 2, 9, 9);                      // into the leg with the stair
        d.corbel(BRICK_STAIRS, 4, 3, 9, Direction.WEST);
        d.rod(2, 4, 9, Direction.DOWN);
        d.set(2, 5, 9, BRICK);
        d.rod(2, 1, 1);                                 // nobody gets in behind the stair, so it has a light of its own
        d.clear(7, 7, 1, 2, 5, 5);                      // through the other leg to the harbour
        d.clear(9, 9, 1, 2, 5, 5);
        d.corbel(BRICK_STAIRS, 6, 3, 5, Direction.EAST);
        d.set(8, 5, 5, BRICK);
        d.rod(8, 4, 5, Direction.DOWN);
        d.set(8, 1, 8, StructureParts.standingBarrel());
        d.set(8, 1, 9, StructureParts.standingBarrel());
        d.set(8, 2, 9, WOOL);
        d.set(8, 1, 1, DARK_WOOL);
        d.set(8, 1, 2, WOOL);
        jetty(d, 10, 12, 5, Direction.EAST);
        d.treasure(6, room + 1, 7, Direction.NORTH);
        d.set(8, room + 1, 8, BOOKS);
        d.set(8, room + 2, 8, StructureParts.candles(Blocks.MAGENTA_CANDLE, 3));
        stand(d, 5, 5);
        d.top(11, FIRST_TIER);
        return d.built();
    }

    /** The drum: round, with four needles that lean their arches against it. */
    static Built drum() {
        final Draft d = new Draft();
        final int c = 5;
        final BiPredicate<Integer, Integer> all = octagon(5, 7);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (!all.test(x, z)) {
                    continue;
                }
                final int ring = Math.max(Math.abs(x), Math.abs(z));
                d.set(c + x, 0, c + z, ring == 3 || ring == 1 && (x == 0 || z == 0) || rim(all, x, z) ? BRICK : PURPUR);
                if (rim(all, x, z)) {
                    final int along = Math.min(Math.abs(x), Math.abs(z));
                    for (int y = 1; y <= 8; y++) {
                        final boolean post = along == 2 || Math.abs(x) == Math.abs(z);
                        final boolean glass = (along == 0 || along == 1 && y < 6) && y >= 4 && y <= 6;
                        d.set(c + x, y, c + z, post ? PILLAR : glass ? along == 0 ? GLASS : DARK_GLASS : y <= 2 || y == 7 ? BRICK : PURPUR);
                    }
                }
            }
        }
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                final int x = c + 5 * sx;
                final int z = c + 5 * sz;
                final Direction in = sx < 0 ? Direction.EAST : Direction.WEST;
                d.fill(x, x, 0, 1, z, z, BRICK);
                d.fill(x, x, 2, 6, z, z, PILLAR);
                d.set(x, 7, z, BRICK);
                d.rod(x, 8, z);
                d.corbel(x - sx, 6, z, in.getOpposite());
                d.set(x - sx, 7, z, PURPUR);
                d.set(x - sx, 7, z - sz, PURPUR);
                d.corbel(x - sx, 6, z - sz, in);
                d.set(x - sx, 8, z - sz, SLAB);
            }
        }
        d.fill(4, 6, 0, 0, 10, 10, BRICK);
        d.clear(5, 5, 1, 2, 10, 10);
        d.set(5, 3, 10, BRICK);
        d.clear(10, 10, 1, 2, 5, 5);
        d.set(10, 3, 5, BRICK);
        jetty(d, 11, 12, 5, Direction.EAST);
        d.flight(0, 9);
        for (final int[] p : new int[][]{{2, 8}, {8, 8}, {8, 2}}) { // pillars inside
            d.set(p[0], 1, p[1], BRICK);
            d.fill(p[0], p[0], 2, 7, p[1], p[1], PILLAR);
            d.set(p[0], 8, p[1], BRICK);
        }
        d.treasure(2, 1, 7, Direction.EAST);
        d.clear(2, 2, 1, 1, 6, 6);                      // the foot of the stair stays free
        d.rod(6, 1, 9);
        d.rod(1, 1, 4);
        for (final int[] s : new int[][]{{8, 7}, {8, 3}}) {
            d.step(s[0], 1, s[1], Direction.EAST);
        }
        for (int x = 3; x <= 7; x++) {                  // a round carpet with the middle left free
            for (int z = 3; z <= 7; z++) {
                final int ring = Math.abs(x - 5) + Math.abs(z - 5);
                if (ring == 2 || ring == 3) {
                    d.set(x, 1, z, ring == 2 ? CARPET : DARK_CARPET);
                }
            }
        }
        d.set(5, 1, 2, BOOKS);
        d.set(6, 1, 2, BOOKS);
        d.set(7, 1, 2, BOOKS);
        d.set(6, 2, 2, StructureParts.candles(Blocks.PURPLE_CANDLE, 3));
        d.set(7, 2, 2, BOOKS);
        stand(d, 5, 5);
        d.top(8, FIRST_TIER);
        return d.built();
    }
}
