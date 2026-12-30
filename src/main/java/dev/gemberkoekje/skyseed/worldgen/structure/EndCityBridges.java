package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/**
 * The bridges of the End City, and the balconies that come where no bridge does. All of them are five wide, with their floor
 * at {@link #D}. A bridge can be put in either way round, so the one with steps goes up as often as it goes down.
 */
final class EndCityBridges {
    private EndCityBridges() {}

    /** The height of the floor in a piece. What hangs below a bridge is under it. */
    static final int D = 5;
    private static final int Z = 2;

    /** Three wide to walk on, with a bevelled edge and a low wall on either side. */
    static void deck(Draft d, int x0, int x1, int y, boolean rail) {
        for (int x = x0; x <= x1; x++) {
            for (int z = 1; z <= 3; z++) {
                d.set(x, y, z, (x + z) % 2 == 0 ? BRICK : PURPUR);
            }
            d.corbel(x, y, 0, Direction.SOUTH);
            d.corbel(x, y, 4, Direction.NORTH);
            if (rail) {
                d.set(x, y + 1, 0, POST);
                d.set(x, y + 1, 4, POST);
            }
        }
    }

    /** Half an arch below the deck, leaning on what is at {@code x} and reaching out {@code way}. */
    private static void arch(Draft d, int x, int y, Direction way) {
        final int s = way.getStepX();
        for (int z = 1; z <= 3; z++) {
            d.set(x, y - 1, z, PURPUR);
            d.corbel(x + s, y - 1, z, way.getOpposite());
        }
        d.corbel(x, y - 2, 1, way.getOpposite());
        d.set(x, y - 2, 2, PURPUR);
        d.corbel(x, y - 2, 3, way.getOpposite());
        d.set(x, y - 3, 2, PILLAR);
        d.rod(x, y - 4, 2, Direction.DOWN);
    }

    /** A lamp post on either side. */
    private static void lamps(Draft d, int x, int y) {
        for (final int z : new int[]{0, 4}) {
            d.set(x, y + 1, z, PILLAR);
            d.set(x, y + 2, z, POST);
            d.rod(x, y + 3, z);
        }
    }

    /** The bridge there always was: straight, on two half arches. */
    static Built plain() {
        final Draft d = new Draft();
        deck(d, 0, 6, D, true);
        arch(d, 0, D, Direction.EAST);
        arch(d, 6, D, Direction.WEST);
        lamps(d, 3, D);
        d.rod(3, D - 1, Z, Direction.DOWN);
        d.dock(0, D, Z, Direction.WEST, BRIDGES);
        d.dock(6, D, Z, Direction.EAST, BRIDGES);
        return d.built();
    }

    /** Down four blocks, or up. */
    static Built steps() {
        final Draft d = new Draft();
        final int high = D + 4;
        deck(d, 0, 0, high, true);
        for (int x = 1; x <= 4; x++) {
            final int y = high + 1 - x;
            for (int z = 1; z <= 3; z++) {
                d.step(z == 2 ? STAIRS : BRICK_STAIRS, x, y, z, Direction.WEST);
                d.corbel(x, y - 1, z, Direction.EAST);
            }
            for (final int z : new int[]{0, 4}) {
                d.set(x, y, z, PURPUR);
                d.set(x, y + 1, z, POST);
                d.corbel(x, y - 1, z, Direction.EAST);
            }
        }
        deck(d, 5, 6, D, true);
        for (final int z : new int[]{0, 4}) {
            d.set(0, high + 1, z, PILLAR);
            d.rod(0, high + 2, z);
            d.set(6, D + 1, z, PILLAR);
            d.rod(6, D + 2, z);
        }
        d.set(0, high - 1, 2, PURPUR);
        d.corbel(0, high - 1, 1, Direction.SOUTH);
        d.corbel(0, high - 1, 3, Direction.NORTH);
        d.set(0, high - 2, 2, PILLAR);
        d.rod(0, high - 3, 2, Direction.DOWN);
        d.dock(0, high, Z, Direction.WEST, BRIDGES);
        d.dock(6, D, Z, Direction.EAST, BRIDGES);
        return d.built();
    }

    /** A covered way: pillars, panes between them and a pitched roof. */
    static Built arcade() {
        final Draft d = new Draft();
        deck(d, 0, 8, D, false);
        arch(d, 0, D, Direction.EAST);
        arch(d, 8, D, Direction.WEST);
        for (int x = 0; x <= 8; x++) {
            for (final int z : new int[]{0, 4}) {
                final Direction in = z == 0 ? Direction.SOUTH : Direction.NORTH;
                if (x % 4 == 0) {
                    d.set(x, D + 1, z, BRICK);
                    d.fill(x, x, D + 2, D + 3, z, z, PILLAR);
                    d.set(x, D + 4, z, BRICK);
                } else {
                    d.set(x, D + 1, z, PANE);
                    d.set(x, D + 4, z, x % 4 == 2 ? TOP_SLAB : StructureParts.stair(STAIRS, x % 4 == 1 ? Direction.WEST : Direction.EAST, Half.TOP));
                }
                d.step(x, D + 5, z, in);
                d.step(BRICK_STAIRS, x, D + 6, z == 0 ? 1 : 3, in);
            }
            d.set(x, D + 6, 2, x % 4 == 0 ? BRICK : PURPUR);
            d.set(x, D + 7, 2, x % 4 == 0 ? BRICK : SLAB);
        }
        d.rod(2, D + 5, 2, Direction.DOWN);
        d.rod(6, D + 5, 2, Direction.DOWN);
        d.dock(0, D, Z, Direction.WEST, BRIDGES);
        d.dock(8, D, Z, Direction.EAST, BRIDGES);
        return d.built();
    }

    /** Most of this one fell into the void. What is left is just wide enough. */
    static Built broken() {
        final Draft d = new Draft();
        deck(d, 0, 8, D, true);
        arch(d, 0, D, Direction.EAST);
        arch(d, 8, D, Direction.WEST);
        d.clear(2, 6, D, D + 1, 3, 4);                  // the south side is gone
        d.clear(3, 5, D, D + 1, 0, 1);
        for (int x = 3; x <= 5; x++) {
            d.set(x, D, 2, x == 4 ? TOP_SLAB : BRICK);
        }
        d.set(2, D, 3, TOP_SLAB);
        d.set(6, D, 3, TOP_SLAB);
        d.set(3, D, 1, TOP_SLAB);
        d.corbel(3, D - 1, 2, Direction.WEST);
        d.corbel(5, D - 1, 2, Direction.EAST);
        d.clear(2, D + 1, 0);
        d.set(4, D - 1, 2, CHAIN);                      // a lamp still hangs in the gap
        d.set(4, D - 2, 2, CHAIN);
        d.rod(4, D - 3, 2, Direction.DOWN);
        d.set(1, D + 1, 4, PILLAR);
        d.rod(1, D + 2, 4);
        d.set(7, D + 1, 0, PILLAR);
        d.rod(7, D + 2, 0);
        d.dock(0, D, Z, Direction.WEST, BRIDGES);
        d.dock(8, D, Z, Direction.EAST, BRIDGES);
        return d.built();
    }

    /** Light and airy: a floor of slabs on chains, between two gates. */
    static Built hanging() {
        final Draft d = new Draft();
        deck(d, 0, 1, D, true);
        deck(d, 9, 10, D, true);
        for (int x = 2; x <= 8; x++) {
            for (int z = 1; z <= 3; z++) {
                d.set(x, D, z, TOP_SLAB);
            }
            for (final int z : new int[]{0, 4}) {
                d.set(x, D + 5, z, lying(Direction.Axis.X));
                d.set(x, D, z, lying(Direction.Axis.X));
                if (x % 2 == 0 && x != 2 && x != 8) {
                    d.fill(x, x, D + 1, D + 4, z, z, CHAIN);
                } else {
                    d.set(x, D + 1, z, PANE);
                }
            }
        }
        for (final int x : new int[]{1, 9}) {
            for (final int z : new int[]{0, 4}) {
                d.set(x, D, z, BRICK);
                d.set(x, D + 1, z, BRICK);
                d.fill(x, x, D + 2, D + 5, z, z, PILLAR);
                d.set(x, D + 6, z, BRICK);
                d.rod(x, D + 7, z);
                d.set(x, D - 1, z, PILLAR);
                d.rod(x, D - 2, z, Direction.DOWN);
            }
            d.set(x, D + 5, 2, BRICK);
            d.corbel(x, D + 5, 1, Direction.NORTH);
            d.corbel(x, D + 5, 3, Direction.SOUTH);
            d.set(x, D + 6, 2, BRICK_SLAB);
            d.step(x, D + 6, 1, Direction.NORTH);
            d.step(x, D + 6, 3, Direction.SOUTH);
        }
        d.rod(5, D - 1, 2, Direction.DOWN);
        d.dock(0, D, Z, Direction.WEST, BRIDGES);
        d.dock(10, D, Z, Direction.EAST, BRIDGES);
        return d.built();
    }

    /** A round square in the middle of nowhere, where the way splits. */
    static Built plaza() {
        final Draft d = new Draft();
        final BiPredicate<Integer, Integer> floor = octagon(4, 6);
        platform(d, 4, 4, 4);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (rim(floor, x, z) && Math.abs(x) + Math.abs(z) >= 5) {
                    d.set(4 + x, D + 1, 4 + z, Math.abs(x) + Math.abs(z) == 6 ? BRICK : POST);
                    if (Math.abs(x) + Math.abs(z) == 6 && Math.abs(x) == 4) {
                        d.fill(4 + x, 4 + x, D + 2, D + 3, 4 + z, 4 + z, PILLAR);
                        d.set(4 + x, D + 4, 4 + z, BRICK);
                        d.corbel(4 + x - Integer.signum(x), D + 4, 4 + z, x > 0 ? Direction.EAST : Direction.WEST);
                        d.rod(4 + x - Integer.signum(x), D + 3, 4 + z, Direction.DOWN);
                    }
                }
            }
        }
        for (int i = -1; i <= 1; i++) {                 // the bed of chorus in the middle
            d.step(BRICK_STAIRS, 4 + i, D + 1, 3, Direction.SOUTH);
            d.step(BRICK_STAIRS, 4 + i, D + 1, 5, Direction.NORTH);
        }
        d.step(BRICK_STAIRS, 3, D + 1, 4, Direction.EAST);
        d.step(BRICK_STAIRS, 5, D + 1, 4, Direction.WEST);
        d.chorus(4, D + 2, 4, "u(e*)u(wu*)(su*)");
        d.fill(3, 5, D + 1, D + 1, 0, 0, POST);
        d.dock(0, D, 4, Direction.WEST, BRIDGES);
        d.dock(8, D, 4, Direction.EAST, BRIDGES);
        d.dock(4, D, 8, Direction.SOUTH, BRIDGES);
        return d.built();
    }

    /** An eight-sided floor at {@link #D} with a pattern in it, and the root it floats on. */
    static void platform(Draft d, int cx, int cz, int r) {
        final BiPredicate<Integer, Integer> floor = octagon(r, r + r / 2);
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (floor.test(x, z)) {
                    d.set(cx + x, D, cz + z, rim(floor, x, z) ? BRICK : Math.max(Math.abs(x), Math.abs(z)) % 2 == 0 ? BRICK : PURPUR);
                }
            }
        }
        d.root(cx, cz, D, r - 1);
    }

    // ---- where no bridge leaves ----

    /** A seat over the edge. */
    static Built balcony() {
        final Draft d = new Draft();
        deck(d, 0, 2, D, true);
        for (int z = 0; z <= 4; z++) {
            d.corbel(2, D, z, Direction.WEST);
            d.step(BRICK_STAIRS, 2, D + 1, z, Direction.EAST);
        }
        for (final int z : new int[]{0, 4}) {
            d.set(2, D + 1, z, PILLAR);
            d.rod(2, D + 2, z);
        }
        brackets(d);
        d.lastDock(0, D, Z);
        return d.built();
    }

    /** A bay with chorus in a trough, half behind glass. */
    static Built oriel() {
        final Draft d = new Draft();
        deck(d, 0, 3, D, false);
        for (int x = 0; x <= 3; x++) {
            for (final int z : new int[]{0, 4}) {
                d.set(x, D + 1, z, BRICK);
                d.fill(x, x, D + 2, D + 3, z, z, x == 0 || x == 3 ? PILLAR : GLASS);
                d.step(x, D + 4, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
            }
            d.set(x, D + 4, 1, TOP_SLAB);
            d.set(x, D + 4, 2, PURPUR);
            d.set(x, D + 4, 3, TOP_SLAB);
        }
        for (int z = 0; z <= 4; z++) {
            d.corbel(3, D, z, Direction.WEST);
            d.step(3, D + 4, z, Direction.WEST);
        }
        for (int z = 1; z <= 3; z++) {
            d.set(3, D + 2, z, PANE);
            d.set(3, D + 3, z, PANE);
        }
        d.chorus(3, D + 2, 2, "u*");
        d.set(3, D + 1, 1, BRICK);
        d.set(3, D + 1, 3, BRICK);
        d.rod(2, D + 3, 2, Direction.DOWN);
        brackets(d);
        d.lastDock(0, D, Z);
        return d.built();
    }

    /** What carries a balcony: two brackets against the wall it hangs on. */
    private static void brackets(Draft d) {
        for (final int z : new int[]{1, 3}) {
            d.set(0, D - 1, z, PURPUR);
            d.corbel(1, D - 1, z, Direction.WEST);
            d.corbel(0, D - 2, z, Direction.WEST);
        }
    }

    /** A window ledge, for a side where nothing else fits: one deep, and nothing of it hangs below the floor. */
    static Built ledge() {
        final Draft d = new Draft();
        for (int z = 1; z <= 3; z++) {
            d.set(0, D, z, z == 2 ? BRICK : PURPUR);
            d.set(0, D + 1, z, POST);
        }
        d.corbel(0, D, 0, Direction.SOUTH);
        d.corbel(0, D, 4, Direction.NORTH);
        for (final int z : new int[]{0, 4}) {
            d.set(0, D + 1, z, PILLAR);
            d.rod(0, D + 2, z);
        }
        d.lastDock(0, D, Z);
        return d.built();
    }
}
