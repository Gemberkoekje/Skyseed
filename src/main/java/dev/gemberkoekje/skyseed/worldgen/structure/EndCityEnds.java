package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityBridges.D;
import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.outward;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/** What the bridges of the End City lead to. A bridge comes in from the west, at {@link EndCityBridges#D}. */
final class EndCityEnds {
    private EndCityEnds() {}

    /** The hanging house, with a treasure in it. */
    static Built house() {
        final Draft d = new Draft();
        for (int x = 1; x <= 7; x++) {
            for (int z = 1; z <= 7; z++) {
                d.set(x, D, z, x > 2 && x < 6 && z > 2 && z < 6 ? BRICK : PURPUR);
            }
        }
        d.course(1, 7, 1, 7, D, Half.TOP);
        for (int k = 1; k <= 2; k++) {
            d.fill(1 + k, 7 - k, D - k, D - k, 1 + k, 7 - k, PURPUR);
            d.course(k == 1 ? BRICK_STAIRS : STAIRS, 1 + k, 7 - k, D - k, Half.TOP);
        }
        d.set(4, D - 3, 4, PURPUR);
        d.set(4, D - 4, 4, PILLAR);
        d.rod(4, D - 5, 4, Direction.DOWN);
        d.walls(1, 7, D + 1, D + 5, (side, i, y) -> i == 1 || i == 7 ? PILLAR
                : i >= 3 && i <= 5 && y > D + 1 && y < D + 5 && !(y == D + 4 && i != 4) ? GLASS
                : y == D + 1 || y == D + 5 ? BRICK : PURPUR);
        d.doorway(1, D + 1, 4, Direction.WEST);
        for (int z = 2; z <= 6; z++) {                  // the doorstep
            d.set(0, D, z, BRICK);
        }
        d.set(0, D + 1, 2, POST);
        d.set(0, D + 1, 6, POST);
        d.rod(0, D + 2, 2);
        d.rod(0, D + 2, 6);
        // A steep roof, and a finial on it.
        for (int k = 0; k <= 4; k++) {
            d.course(k % 2 == 0 ? STAIRS : BRICK_STAIRS, k, 8 - k, D + 6 + k, Half.BOTTOM);
            if (k < 4) {
                d.course(STAIRS, k + 1, 7 - k, D + 6 + k, Half.TOP);
            }
        }
        d.set(4, D + 10, 4, PURPUR);
        d.set(4, D + 11, 4, PILLAR);
        d.rod(4, D + 12, 4);
        d.set(4, D + 9, 4, PURPUR);
        d.set(4, D + 8, 4, CHAIN);
        d.rod(4, D + 7, 4, Direction.DOWN);
        d.treasure(5, D + 1, 4, Direction.WEST);
        d.set(6, D + 1, 6, BOOKS);
        d.set(6, D + 2, 6, StructureParts.candles(Blocks.PURPLE_CANDLE, 2));
        d.set(6, D + 1, 2, StructureParts.standingBarrel());
        d.set(2, D + 1, 6, DARK_WOOL);
        d.set(3, D + 1, 6, WOOL);
        d.lastDock(0, D, 4);
        return d.built();
    }

    /** The lighthouse: a slender tower with a stair that winds up to a lamp room, and a treasure for who climbs it. */
    static Built lighthouse() {
        final Draft d = new Draft();
        final int c = 4;
        final int top = D + 10;
        final BiPredicate<Integer, Integer> shaft = octagon(3, 5);
        final BiPredicate<Integer, Integer> room = octagon(4, 6);
        EndCityBridges.platform(d, c, c, 3);
        for (int z = 2; z <= 6; z++) {
            d.set(0, D, z, BRICK);
        }
        for (int y = D + 1; y < top; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (rim(shaft, x, z)) {
                        final boolean corner = Math.abs(x) + Math.abs(z) == 5;
                        final boolean slit = (x == 0 || z == 0) && (y - D) % 4 != 1 && !(x == -3 && y < D + 4);
                        d.set(c + x, y, c + z, corner ? PILLAR : slit ? DARK_GLASS : (y - D) % 5 == 1 ? BRICK : PURPUR);
                    }
                }
            }
        }
        d.doorway(1, D + 1, c, Direction.WEST);
        d.rod(0, D + 1, 2);
        d.rod(0, D + 1, 6);
        // The stair: along the walls, with a landing in every corner.
        final int[][] steps = {{2, 3, 1}, {3, 2, 2}, {4, 2, 3}, {5, 2, 4}, {6, 3, 5}, {6, 4, 6}, {6, 5, 7}, {5, 6, 8}, {4, 6, 9}};
        final Direction[] ways = {Direction.NORTH, Direction.EAST, Direction.EAST, Direction.EAST, Direction.SOUTH, Direction.SOUTH, Direction.SOUTH, Direction.WEST, Direction.WEST};
        for (int i = 0; i < steps.length; i++) {
            d.step(BRICK_STAIRS, steps[i][0], D + steps[i][2], steps[i][1], ways[i]);
            if (steps[i][2] > 1) {
                d.corbel(BRICK_STAIRS, steps[i][0], D + steps[i][2] - 1, steps[i][1], ways[i].getOpposite());
            }
        }
        d.set(2, D + 1, 2, BRICK);
        d.set(6, D + 4, 2, BRICK);
        d.set(6, D + 7, 6, BRICK);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (room.test(x, z)) {
                    if (rim(room, x, z)) {
                        d.corbel(c + x, top, c + z, outward(x, z).getOpposite());
                        final boolean post = Math.abs(x) + Math.abs(z) == 6;
                        d.set(c + x, top + 1, c + z, post ? BRICK : POST);
                        if (post) {
                            d.fill(c + x, c + x, top + 2, top + 3, c + z, c + z, PILLAR);
                        }
                        d.set(c + x, top + 4, c + z, BRICK);
                    } else {
                        d.set(c + x, top, c + z, PURPUR);
                    }
                }
            }
        }
        d.clear(6, top, 6);
        d.clear(5, top, 6);
        d.clear(4, top, 6);
        d.step(BRICK_STAIRS, 3, top, 6, Direction.WEST);
        d.corbel(BRICK_STAIRS, 3, top - 1, 6, Direction.EAST);
        d.fill(4, 6, top + 1, top + 1, 5, 5, POST);
        d.spire(c, c, top + 5, 4, 2, STAIRS);
        // The light hangs under the roof, big enough to see from the next island.
        d.fill(c, c, top + 6, top + 11, c, c, CHAIN);
        d.rod(c - 1, top + 7, c, Direction.WEST);       // nobody gets into the loft, so it has a light of its own
        d.set(c, top + 5, c, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.set(c + side.getStepX(), top + 5, c + side.getStepZ(), GLASS);
        }
        d.set(c, top + 4, c, GLASS);
        d.fill(c, c, D + 1, top - 1, c, c, PILLAR);
        d.rod(c, D + 4, c - 1, Direction.NORTH);
        d.rod(c, D + 8, c - 1, Direction.NORTH);
        d.rod(c - 1, D + 2, c, Direction.WEST);
        d.chest(5, top + 1, 2, Direction.SOUTH, TREASURE);
        d.lastDock(0, D, c);
        return d.built();
    }

    /** The bowl: a garden that broke off somewhere, with chorus all over it. */
    static Built bowl() {
        final Draft d = new Draft();
        final int c = 5;
        final BiPredicate<Integer, Integer> all = octagon(5, 7);
        EndCityBridges.platform(d, c, c, 5);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (!all.test(x, z)) {
                    continue;
                }
                final boolean path = Math.abs(z) <= 1 && x < 2 || Math.max(Math.abs(x), Math.abs(z)) <= 1;
                if (rim(all, x, z)) {
                    if (!(x == -5 && Math.abs(z) <= 1)) {
                        d.step(BRICK_STAIRS, c + x, D + 1, c + z, outward(x, z).getOpposite());
                    }
                } else if (!path) {
                    d.set(c + x, D + 1, c + z, STONE);
                } else {
                    d.set(c + x, D, c + z, PURPUR);
                }
            }
        }
        d.chorus(c + 3, D + 2, c, "uu(wuu*)(nuu(n*)u*)(su*)");
        d.chorus(c, D + 2, c - 3, "uu(wuu*)(euu(e*)u*)");
        d.chorus(c - 2, D + 2, c + 3, "u(e*)u*");
        d.chorus(c + 2, D + 2, c + 3, "*");
        d.chorus(c - 3, D + 2, c - 2, "*");
        d.step(c + 1, D + 1, c - 1, Direction.EAST);    // a bench
        d.step(c + 1, D + 1, c, Direction.EAST);
        d.step(c + 1, D + 1, c + 1, Direction.EAST);
        d.rod(c - 5, D + 1, c - 2);
        d.rod(c - 5, D + 1, c + 2);
        d.set(c + 2, D + 1, c - 2, PILLAR);
        d.rod(c + 2, D + 2, c - 2);
        d.lastDock(0, D, c);
        return d.built();
    }

    /** A balloon, moored where the bridge ends. */
    static Built balloon() {
        final Draft d = new Draft();
        final Draft pier = new Draft();                 // five wide, and the balloon is nine: put them in line
        EndCityBridges.deck(pier, 0, 1, D, true);
        pier.m.forEach((p, s) -> d.m.put(p.offset(0, 0, 3), s));
        d.set(1, D + 1, 3, PILLAR);
        d.set(1, D + 1, 7, PILLAR);
        d.rod(1, D + 2, 3);
        d.rod(1, D + 2, 7);
        // The basket.
        for (int x = 2; x <= 6; x++) {
            for (int z = 3; z <= 7; z++) {
                final boolean edge = x == 2 || x == 6 || z == 3 || z == 7;
                d.set(x, D, z, edge ? DARK_WOOL : PURPUR);
                if (edge && !(x == 2 && z > 3 && z < 7)) {
                    d.set(x, D + 1, z, (x == 2 || x == 6) && (z == 3 || z == 7) ? PILLAR : DARK_WOOL);
                }
            }
        }
        d.fill(3, 5, D - 1, D - 1, 4, 6, PURPUR);
        d.course(3, 5, 4, 6, D - 1, Half.TOP);
        for (final int x : new int[]{2, 6}) {
            for (final int z : new int[]{3, 7}) {
                d.fill(x, x, D + 2, D + 7, z, z, CHAIN);  // the balloon is round, so it starts a block higher here
            }
        }
        d.set(5, D + 1, 6, StructureParts.standingBarrel());
        d.set(5, D + 1, 5, WOOL);
        d.set(5, D + 1, 4, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        // The balloon: striped, with a burner under it.
        final int[][] rings = {{2, 3}, {3, 5}, {4, 6}, {4, 6}, {4, 6}, {4, 6}, {3, 5}, {2, 3}};
        for (int k = 0; k < rings.length; k++) {
            final BiPredicate<Integer, Integer> now = octagon(rings[k][0], rings[k][1]);
            final BiPredicate<Integer, Integer> next = k + 1 < rings.length ? octagon(rings[k + 1][0], rings[k + 1][1]) : octagon(-1, -1);
            final BiPredicate<Integer, Integer> last = k > 0 ? octagon(rings[k - 1][0], rings[k - 1][1]) : now;
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    if (now.test(x, z) && (rim(now, x, z) || !next.test(x, z) || !last.test(x, z))) {
                        final boolean light = Math.floorMod(Math.round(Math.atan2(z, x) / Math.PI * 4), 2) == 0;
                        d.set(4 + x, D + 7 + k, 5 + z, k == 0 ? BRICK : light && k != 4 ? WOOL : DARK_WOOL);
                    }
                }
            }
        }
        d.set(4, D + 15, 5, SLAB);
        d.rod(4, D + 6, 5, Direction.DOWN);
        d.set(4, D + 7, 5, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
        for (int x = 3; x <= 5; x++) {
            for (int z = 4; z <= 6; z++) {
                if (x != 4 || z != 5) {
                    d.clear(x, D + 7, z);
                }
            }
        }
        d.set(4, D + 7, 4, CHAIN.setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        d.set(4, D + 7, 6, CHAIN.setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        d.lastDock(0, D, 5);
        return d.built();
    }

    /** The star globe: rings round a small sun, on a floor that shows the winds. */
    static Built globe() {
        final Draft d = new Draft();
        final int c = 5;
        final BiPredicate<Integer, Integer> all = octagon(5, 7);
        EndCityBridges.platform(d, c, c, 5);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (rim(all, x, z) && !(x == -5 && Math.abs(z) <= 1)) {
                    final boolean post = Math.abs(x) + Math.abs(z) == 7;
                    d.set(c + x, D + 1, c + z, post ? BRICK : POST);
                    if (post && Math.abs(x) == 5) {
                        d.set(c + x, D + 2, c + z, PILLAR);
                        d.rod(c + x, D + 3, c + z);
                    }
                }
            }
        }
        final int h = D + 6;                            // the height of the sun
        for (int a = -4; a <= 4; a++) {
            for (int b = -4; b <= 4; b++) {
                final double r = Math.sqrt(a * a + b * b);
                if (r >= 3.5 && r < 4.5) {
                    d.set(c + a, h + b, c, PURPUR);
                    if (Math.abs(a) > 1 || b < -3) {
                        d.set(c, h + b, c + a, BRICK);
                    }
                }
                if (r >= 2.5 && r < 3.5) {              // the inner ring is tilted
                    final int up = Math.floorDiv(a + 1, 2);
                    d.set(c + a, h + up, c + b, PILLAR);
                }
            }
        }
        d.set(c, h, c, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
        for (final Direction side : Direction.values()) {
            d.rod(c + side.getStepX(), h + side.getStepY(), c + side.getStepZ(), side);
        }
        d.fill(c, c, D + 1, D + 1, c, c, BRICK);
        d.set(c, D + 2, c, PURPUR);
        d.set(c, h - 3, c, POST);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.step(BRICK_STAIRS, c + side.getStepX(), D + 1, c + side.getStepZ(), side.getOpposite());
        }
        d.set(c + 3, D + 1, c + 2, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        d.lastDock(0, D, c);
        return d.built();
    }
}
