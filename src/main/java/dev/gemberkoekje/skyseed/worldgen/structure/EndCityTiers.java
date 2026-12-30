package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** The storeys of the End City's main tower. A door leads out onto the lip wherever a bridge or a balcony can come. */
final class EndCityTiers {
    private EndCityTiers() {}

    /** A door in the wall at {@code wall}, and an opening in the parapet at {@code edge} where the next piece docks. */
    private static void way(Draft d, Direction side, int wall, int edge) {
        final int x = side == Direction.WEST ? wall : side == Direction.EAST ? 10 - wall : 5;
        final int z = side == Direction.SOUTH ? 10 - wall : 5;
        d.doorway(x, 1, z, side);
        final int ex = side == Direction.WEST ? edge : side == Direction.EAST ? 10 - edge : 5;
        final int ez = side == Direction.SOUTH ? 10 - edge : 5;
        for (int i = -1; i <= 1; i++) {
            d.clear(side == Direction.SOUTH ? ex + i : ex, 1, side == Direction.SOUTH ? ez : ez + i);
        }
        d.dock(ex, 0, ez, side, SIDES);
    }

    private static void cornerRods(Draft d, int lo, int hi, int y) {
        for (final int x : new int[]{lo, hi}) {
            for (final int z : new int[]{lo, hi}) {
                d.rod(x, y, z);
            }
        }
    }

    /** Slanting windows beside the stair in the north wall: from outside you see it climb. */
    private static boolean stairWindow(int i, int y) {
        return i >= 3 && i <= 6 && (y == i || y == i + 1) && y <= 6;
    }

    /** The library: books up to the ceiling, a reading table and a window seat. */
    static Built library() {
        final Draft d = new Draft();
        d.lip(0, 10);
        d.course(STAIRS, 0, 10, 1, Half.BOTTOM);
        d.walls(1, 9, 1, 6, (side, i, y) -> i == 1 || i == 9 ? PILLAR
                : side == Direction.NORTH && stairWindow(i, y) ? GLASS
                : side == Direction.SOUTH && i >= 4 && i <= 6 && y >= 2 && y <= 4 ? GLASS
                : side == Direction.EAST && i != 3 && i != 7 && y >= 3 && y <= 4 ? GLASS
                : (i == 3 || i == 7) && side != Direction.NORTH ? PILLAR : y == 1 || y == 6 ? BRICK : PURPUR);
        d.flight(0, 7);
        for (final int x : new int[]{2, 3, 7, 8}) {
            d.fill(x, x, 1, 4, 8, 8, BOOKS);
            d.set(x, 5, 8, TOP_SLAB);
        }
        d.fill(8, 8, 1, 2, 6, 7, BOOKS);
        d.set(8, 3, 7, BOOKS);
        d.fill(4, 6, 1, 1, 8, 8, StructureParts.stair(STAIRS, Direction.SOUTH, Half.BOTTOM)); // the window seat
        d.set(5, 1, 6, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.NORTH));
        d.set(4, 1, 6, PILLAR);
        d.set(4, 2, 6, StructureParts.candles(Blocks.PURPLE_CANDLE, 3));
        d.set(6, 1, 6, BOOKS);
        for (int x = 4; x <= 6; x++) {
            d.set(x, 1, 5, x == 5 ? DARK_CARPET : CARPET);
        }
        way(d, Direction.WEST, 1, 0);
        cornerRods(d, 0, 10, 1);
        d.seat();
        d.top(6, TIERS);
        return d.built();
    }

    /** The hothouse: glass all round, and chorus in beds of end stone. */
    static Built hothouse() {
        final Draft d = new Draft();
        d.lip(0, 10);
        for (int i = 0; i <= 10; i++) {                 // a low rail of brick
            for (final int e : new int[]{0, 10}) {
                d.set(i, 1, e, POST);
                d.set(e, 1, i, POST);
            }
        }
        d.walls(1, 9, 1, 6, (side, i, y) -> i == 1 || i == 9 ? PILLAR : y == 1 ? BRICK : y == 6 ? PURPUR
                : i == 5 || side != Direction.NORTH && (i == 3 || i == 7) ? y == 5 ? PURPUR : PILLAR
                : (i + y) % 3 == 0 ? DARK_GLASS : GLASS);
        d.flight(0, 7);
        for (final int[] bed : new int[][]{{7, 8, 5, 8}, {2, 4, 7, 8}}) {
            d.fill(bed[0], bed[1], 1, 1, bed[2], bed[3], STONE);
        }
        for (int z = 5; z <= 8; z++) {
            d.step(BRICK_STAIRS, 6, 1, z, Direction.EAST);
        }
        d.step(BRICK_STAIRS, 7, 1, 4, Direction.SOUTH);
        d.step(BRICK_STAIRS, 8, 1, 4, Direction.SOUTH);
        for (int x = 2; x <= 4; x++) {
            d.step(BRICK_STAIRS, x, 1, 6, Direction.SOUTH);
        }
        d.chorus(8, 2, 7, "u(w*)u*");
        d.chorus(7, 2, 5, "u*");
        d.chorus(3, 2, 7, "u(e*)u*");
        way(d, Direction.WEST, 1, 0);
        way(d, Direction.SOUTH, 1, 0);
        d.clear(5, 1, 8);
        d.seat();
        d.top(6, TIERS);
        return d.built();
    }

    /** The loggia: no walls at all, only pillars, arches and the wind. */
    static Built loggia() {
        final Draft d = new Draft();
        d.lip(0, 10);
        for (int x = 2; x <= 8; x++) {                  // a floor of two colours
            for (int z = 4; z <= 8; z++) {
                if ((x + z) % 2 == 0) {
                    d.set(x, 0, z, BRICK);
                }
            }
        }
        for (final int i : new int[]{1, 4, 6, 9}) {
            for (final int e : new int[]{1, 9}) {
                for (final int[] c : new int[][]{{i, e}, {e, i}}) {
                    d.set(c[0], 1, c[1], BRICK);
                    d.fill(c[0], c[0], 2, 4, c[1], c[1], PILLAR);
                    d.set(c[0], 5, c[1], BRICK);
                }
            }
        }
        d.walls(1, 9, 6, 6, (side, i, y) -> PURPUR);
        for (final int e : new int[]{1, 9}) {           // the arches
            for (final int[] a : new int[][]{{2, 1}, {3, 0}, {7, 1}, {8, 0}}) {
                d.corbel(a[0], 5, e, a[1] == 1 ? Direction.WEST : Direction.EAST);
                d.corbel(e, 5, a[0], a[1] == 1 ? Direction.NORTH : Direction.SOUTH);
            }
            for (int i = 2; i <= 8; i++) {
                if (i != 4 && i != 5 && i != 6) {
                    d.set(i, 1, e, PANE);
                    d.set(e, 1, i, PANE);
                }
            }
            d.set(5, 5, e, TOP_SLAB);
            d.set(e, 5, 5, TOP_SLAB);
        }
        d.set(5, 1, 1, PANE);
        d.flight(0, 7);
        // The round table, and the glass that looks at the stars.
        d.set(3, 1, 7, POST);
        d.set(3, 2, 7, SLAB);
        d.set(2, 1, 7, DARK_CARPET);
        d.set(4, 1, 7, DARK_CARPET);
        d.set(3, 1, 8, DARK_CARPET);
        d.set(3, 1, 6, DARK_CARPET);
        d.set(7, 1, 7, POST);
        d.set(7, 2, 7, lying(Direction.Axis.X));
        d.rod(8, 2, 7, Direction.EAST);
        for (final Direction side : new Direction[]{Direction.WEST, Direction.EAST}) {
            d.dock(side == Direction.WEST ? 0 : 10, 0, 5, side, SIDES);
        }
        d.dock(5, 0, 10, Direction.SOUTH, SIDES);
        for (int i = 1; i <= 9; i++) {                  // the parapet, open at the three docks
            d.step(BRICK_STAIRS, i, 1, 0, Direction.SOUTH);
            if (i < 4 || i > 6) {
                d.step(BRICK_STAIRS, i, 1, 10, Direction.NORTH);
                d.step(BRICK_STAIRS, 0, 1, i, Direction.EAST);
                d.step(BRICK_STAIRS, 10, 1, i, Direction.WEST);
            }
        }
        for (final int x : new int[]{0, 10}) {
            for (final int z : new int[]{0, 10}) {
                d.set(x, 1, z, BRICK);
                d.rod(x, 2, z);
            }
        }
        d.seat();
        d.top(6, TIERS);
        return d.built();
    }

    /** The sail loft: wider than the tower below it, with room to hang a sail out. */
    static Built sailLoft() {
        final Draft d = new Draft();
        d.lip(-1, 11);
        for (final int e : new int[]{0, 10}) {
            for (int i = 1; i <= 9; i++) {
                d.set(i, 0, e, BRICK);
                d.set(e, 0, i, BRICK);
            }
        }
        d.walls(0, 10, 1, 7, (side, i, y) -> i == 0 || i == 10 ? PILLAR : i == 3 || i == 7 ? y == 7 ? PURPUR : PILLAR
                : y <= 1 ? BRICK : y == 7 ? PURPUR
                : i > 3 && i < 7 && y >= 3 && y <= 6 && !(y == 6 && i != 5) ? GLASS
                : (i < 3 || i > 7) && y == 6 ? BRICK : PURPUR);
        d.course(STAIRS, -1, 11, 1, Half.BOTTOM);
        d.flight(0, 8);
        for (int x = 3; x <= 7; x++) {                  // the stair stands free here: posts carry it
            d.set(x, 1, 1, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, x % 2 == 0 ? Direction.UP : Direction.SOUTH));
        }
        d.set(5, 2, 1, WOOL);
        d.set(6, 2, 1, DARK_WOOL);
        d.set(4, 2, 1, DARK_WOOL);
        // The sail hangs from a yard under the ceiling, striped like that of the ship.
        d.fill(2, 8, 7, 7, 8, 8, lying(Direction.Axis.X));
        for (int y = 3; y <= 6; y++) {
            for (int x = 2; x <= 8; x++) {
                if (y > 3 || x < 5) {
                    d.set(x, y, 8, y % 2 == 0 ? WOOL : DARK_WOOL);
                }
            }
        }
        d.set(5, 3, 8, WOOL);
        d.set(1, 1, 8, Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        d.set(1, 1, 7, Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        d.set(9, 1, 9, WOOL);
        d.set(9, 1, 8, DARK_WOOL);
        d.set(8, 1, 9, DARK_WOOL);
        d.set(9, 2, 9, WOOL);
        d.set(9, 1, 7, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        for (final int[] c : new int[][]{{3, 6, 0}, {4, 6, 1}, {5, 6, 0}, {6, 6, 1}, {4, 7, 0}, {5, 7, 1}, {6, 7, 0}}) {
            d.set(c[0], 1, c[1], c[2] == 0 ? CARPET : DARK_CARPET);
        }
        way(d, Direction.WEST, 0, -1);
        way(d, Direction.EAST, 0, -1);
        cornerRods(d, -1, 11, 1);
        d.seat();
        d.top(7, TIERS);
        return d.built();
    }

    /** The kitchen, banded with brick: chorus in the pot, and a long table. */
    static Built kitchen() {
        final Draft d = new Draft();
        d.lip(0, 10);
        d.course(BRICK_STAIRS, 0, 10, 1, Half.BOTTOM);
        d.walls(1, 9, 1, 6, (side, i, y) -> i == 1 || i == 9 || i == 3 || i == 7 ? PILLAR
                : side == Direction.NORTH && stairWindow(i, y) ? DARK_GLASS
                : side != Direction.NORTH && (i == 2 || i == 8) && y >= 3 && y <= 4 ? PANE
                : y <= 2 || y >= 5 ? BRICK : PURPUR);
        for (final int e : new int[]{1, 9}) {           // turrets on the corners of the lip
            for (final int f : new int[]{1, 9}) {
                final int x = e == 1 ? 0 : 10;
                final int z = f == 1 ? 0 : 10;
                d.fill(x, x, 1, 1, z, z, BRICK);
                d.fill(x, x, 2, 4, z, z, PILLAR);
                d.set(x, 5, z, BRICK_SLAB);
            }
        }
        d.flight(0, 7);
        // The stove, with its hood up to the ceiling.
        d.set(2, 1, 8, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        d.set(3, 1, 8, StructureParts.waterCauldron(3));
        d.set(2, 4, 8, BRICK);
        d.set(3, 4, 8, BRICK);
        d.corbel(BRICK_STAIRS, 2, 3, 8, Direction.SOUTH);
        d.corbel(BRICK_STAIRS, 3, 3, 8, Direction.SOUTH);
        d.fill(2, 3, 5, 6, 8, 8, BRICK);
        d.set(2, 1, 7, StructureParts.standingBarrel());
        d.set(2, 2, 7, Blocks.BREWING_STAND.defaultBlockState());
        for (int z = 5; z <= 7; z++) {                  // the long table
            d.set(7, 1, z, TOP_SLAB);
            d.step(8, 1, z, Direction.EAST);
        }
        d.set(7, 2, 5, StructureParts.candles(Blocks.MAGENTA_CANDLE, 2));
        d.set(8, 1, 8, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH));
        d.set(8, 2, 8, StructureParts.standingBarrel());
        way(d, Direction.WEST, 1, 0);
        way(d, Direction.SOUTH, 1, 0);
        d.seat();
        d.top(6, TIERS);
        return d.built();
    }
}
