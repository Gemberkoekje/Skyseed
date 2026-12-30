package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The dwellings of the bastion: one of its large main buildings, three houses on top of each other. */
final class BastionTerraces {
    private BastionTerraces() {}

    /** Dwellings on three terraces, one on top of the other, with stairs along the front and a lookout on the last. */
    static Built terraces() {
        final Draft d = new Draft();
        final int one = 5;
        final int two = 10;
        final int three = 15;
        d.pave(1, 13, 0, 0, 13);
        // the lower house, with a yard in front of it
        d.walls(1, 13, 1, one - 1, 5, 13);
        d.pave(1, 13, one, 5, 13);
        // the middle one
        d.walls(3, 13, one + 1, two - 1, 8, 13);
        d.pave(3, 13, two, 8, 13);
        // the lookout
        d.walls(8, 13, two + 1, three - 1, 9, 13);
        d.pave(8, 13, three, 9, 13);
        for (int x = 7; x <= 13; x++) {
            d.corbel(x, three - 1, 8, S);
            d.brick(x, three, 8);
            d.battlement(x, three + 1, 8, x);
            d.corbel(x, three - 1, 14, N);
            d.brick(x, three, 14);
            d.battlement(x, three + 1, 14, x);
        }
        for (int z = 8; z <= 14; z++) {
            d.corbel(7, three - 1, z, E);
            d.brick(7, three, z);
            d.battlement(7, three + 1, z, z);
            d.corbel(14, three - 1, z, W);
            d.brick(14, three, z);
            d.battlement(14, three + 1, z, z);
        }
        // pillars up the corners, and a sloping foot
        for (final int[] at : new int[][]{{0, 5, 6}, {0, 13, 6}, {14, 5, 6}, {14, 13, 11}, {1, 14, 5}, {5, 14, 9}, {9, 14, 9}, {13, 14, 11}}) {
            d.brick(at[0], 0, at[1]);
            d.pillar(at[0], at[1], 1, at[2] - 1);
            d.set(at[0], at[2], at[1], CARVED);
            if (at[2] < 11) {
                d.set(at[0], at[2] + 1, at[1], SLAB);
            }
        }
        // the yard wall
        for (int x = 1; x <= 13; x++) {
            if (Math.abs(x - 9) > 1) {
                d.battlement(x, 1, 0, x);
            }
        }
        for (int z = 1; z <= 4; z++) {
            d.battlement(1, 1, z, z);
            d.battlement(13, 1, z, z + 1);
        }
        for (final int x : new int[]{7, 11}) {
            d.pillar(x, 0, 1, 3);
            d.set(x, 4, 0, CARVED);
            d.set(x, 5, 0, LAMP);
        }
        d.pave(1, 13, 0, 0, 0);
        // stairs: along the front of the lower house, and on along the middle one
        d.clear(2, 7, 1, 1, 4, 4);
        d.stairway(2, 1, 4, E, 5);
        d.step(2, 1, 4, S);
        d.brick(7, 5, 4);
        d.corbel(7, 4, 4, W);
        d.stairway(12, one + 1, 7, W, 5);
        d.brick(7, two, 7);
        d.corbel(7, two - 1, 7, E);
        d.brick(6, two, 7);
        d.corbel(6, two - 1, 7, S);
        for (int x = 1; x <= 13; x++) {     // railings along the terraces
            if (x > 7) {
                d.battlement(x, one + 1, 5, x);
            } else if (x < 6) {
                d.set(x, one + 1, 5, x % 2 == 1 ? POST : SLAB);
            }
            if (x >= 3 && x < 6) {
                d.battlement(x, two + 1, 8, x);
            }
        }
        for (int z = 6; z <= 13; z++) {
            d.battlement(1, one + 1, z, z);
            if (z > 8) {
                d.battlement(3, two + 1, z, z);
            }
        }
        d.battlement(2, one + 1, 13, 0);
        for (int x = 4; x <= 7; x++) {
            d.battlement(x, two + 1, 13, x);
        }
        // doors and windows
        d.doorway(9, 0, 5, N);
        d.clear(5, 5, one + 1, one + 2, 8, 8);
        d.set(5, one + 3, 8, CARVED);
        d.clear(8, 8, two + 1, two + 2, 10, 10);
        d.set(8, two + 3, 10, CARVED);
        d.fill(12, 12, 2, 3, 5, 5, BARS);
        d.fill(8, 8, one + 2, one + 3, 8, 8, BARS);
        d.fill(13, 13, two + 2, two + 3, 11, 11, BARS);
        d.fill(10, 11, two + 2, two + 3, 13, 13, BARS);
        d.fill(13, 13, one + 2, one + 3, 11, 11, BARS);
        d.fill(3, 3, one + 2, one + 3, 11, 11, BARS);
        awning(d, 9, one + 1, 6);
        dormitory(d);
        chief(d, one, two);
        d.face(10, 11, 9, N);
        d.banner(3, 4, 4, N);
        d.banner(11, 4, 4, N);
        // up to the lookout
        d.clear(12, 12, three, three, 12, 12);
        d.ladder(12, two + 1, three, 12, W);
        d.set(9, two + 1, 12, StructureParts.standingBarrel());
        d.set(9, two + 2, 12, StructureParts.candles(Blocks.CANDLE, 2));
        d.set(10, two + 1, 12, CUSHION);
        d.hang(10, three - 1, 11, 1);
        d.brazier(9, three + 1, 12);
        // ways out
        d.doorway(1, 0, 9, W);
        d.doorway(13, 0, 9, E);
        d.doorway(7, one, 13, S);
        for (int i = -2; i <= 2; i++) {
            d.brick(0, 0, 9 + i);
            d.brick(14, 0, 9 + i);
            if (i != 2) {
                d.brick(7 + i, one, 14);
                if (!d.has(7 + i, one - 1, 14)) {
                    d.corbel(7 + i, one - 1, 14, N);
                }
            }
        }
        d.dock(0, 0, 9, W, FIRST);
        d.dock(14, 0, 9, E, FIRST);
        d.dock(7, one, 14, S, WALKS);
        d.anchor(7, 0, 6); // the gate in the yard wall has to open onto the flat ground of the island
        return d.built();
    }

    /** A sun roof of crimson wood on two posts against the wall at z + 2. */
    private static void awning(Draft d, int x, int y, int z) {
        for (final int i : new int[]{1, 4}) {
            d.fill(x + i, x + i, y, y + 1, z, z, FENCE);
        }
        for (int i = 0; i <= 4; i++) {
            if (i != 2) {
                d.set(x + i, y + 2, z, PLANK_SLAB);
            }
        }
        d.set(x + 2, y + 2, z, Blocks.CRIMSON_TRAPDOOR.defaultBlockState());
        d.set(x + 1, y, z, StructureParts.standingBarrel());
        d.set(x + 1, y + 1, z, FENCE);
    }

    /** The lower house: places to sleep along the back wall, a hearth, and a store behind a screen. */
    private static void dormitory(Draft d) {
        for (final int x : new int[]{4, 10}) {
            d.pillar(x, 9, 1, 3);
            d.set(x, 4, 9, CARVED);
            d.beam(x, x, 4, 6, 8);
            d.beam(x, x, 4, 10, 12);
        }
        for (final int x : new int[]{2, 5, 8, 11}) {
            d.set(x, 1, 12, CUSHION);
            d.set(x, 1, 11, PLANK_SLAB);
            d.fill(x + 1, x + 1, 1, 2, 12, 12, STEM);
            d.set(x + 1, 3, 12, PLANK_SLAB);
        }
        d.set(12, 1, 12, CUSHION);
        d.set(3, 1, 11, StructureParts.standingBarrel());
        d.set(6, 1, 11, Blocks.DECORATED_POT.defaultBlockState());
        // the hearth between the pillars
        d.set(2, 1, 6, BRICK);
        d.set(3, 1, 6, BRAZIER);
        d.set(4, 1, 6, BRICK);
        d.set(2, 2, 6, StructureParts.candles(Blocks.RED_CANDLE, 3));
        d.set(5, 1, 6, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, S));
        d.set(6, 1, 6, StructureParts.standingBarrel());
        d.set(12, 1, 6, GILDED);
        d.set(12, 2, 6, SLAB);
        d.hang(7, 4, 9, 1);
        d.hang(12, 4, 8, 1);
    }

    /** The middle house: one big room with a table and the chief's chest. */
    private static void chief(Draft d, int floor, int ceiling) {
        for (int x = 9; x <= 11; x++) {
            d.set(x, floor + 1, 11, StructureParts.topSlab(Blocks.CRIMSON_SLAB));
            d.step(WOOD_STAIRS, x, floor + 1, 10, N);
        }
        d.set(10, floor + 2, 11, StructureParts.candles(Blocks.CANDLE, 3));
        d.set(12, floor + 1, 11, GILDED);
        d.set(12, floor + 2, 11, SLAB);
        d.chest(12, floor + 1, 12, W, "bastion_other");
        d.set(12, floor + 1, 9, StructureParts.standingBarrel());
        d.set(4, floor + 1, 12, CUSHION);
        d.set(5, floor + 1, 12, PLANK_SLAB);
        d.set(4, floor + 1, 11, Blocks.DECORATED_POT.defaultBlockState());
        d.set(4, floor + 1, 9, Blocks.CRIMSON_NYLIUM.defaultBlockState());
        d.set(4, floor + 2, 9, Blocks.CRIMSON_FUNGUS.defaultBlockState());
        d.beam(4, 12, ceiling - 1, 10, 10);
        d.hang(6, ceiling - 2, 10, 1);
        d.hang(10, ceiling - 2, 10, 1);
    }
}
