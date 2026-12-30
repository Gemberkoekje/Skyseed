package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Three of the ruins that stand now and then on a Large Nether island: a sunken head, the foot of a tower and a smithy. */
final class BastionRemnants {
    private BastionRemnants() {}

    private static final BlockState TEARS = Blocks.CRYING_OBSIDIAN.defaultBlockState();

    /** A stone head of a piglin, sunk in to its snout and leaning. You go in through the back. */
    static Built head() {
        final Draft d = new Draft();
        d.pave(1, 9, 0, 1, 9);
        for (int y = 1; y <= 8; y++) {
            final double r = y < 6 ? 4.7 : 4.7 - (y - 5) * .75;
            for (int x = 0; x <= 10; x++) {
                for (int z = 1; z <= 9; z++) {
                    final double far = Math.pow(Math.pow(Math.abs(x - 5) / (r + .3), 3) + Math.pow(Math.abs(z - 5) / r, 3), 1 / 3.);
                    if (far <= 1 && (far > .74 || y == 8)) {
                        d.brick(x, y, z);
                    }
                }
            }
        }
        // its face looks north
        d.bricks(3, 7, 1, 4, 0, 1);
        d.fill(3, 7, 1, 3, 0, 0, GILDED);
        d.set(3, 3, 0, POLISHED);
        d.set(7, 3, 0, POLISHED);
        d.set(4, 2, 0, TEARS);
        d.set(6, 2, 0, TEARS);
        d.fill(3, 7, 4, 4, 0, 0, SLAB);
        for (final int x : new int[]{2, 8}) {
            d.set(x, 1, 0, Blocks.QUARTZ_BLOCK.defaultBlockState());
            d.step(Blocks.QUARTZ_STAIRS, x, 2, 0, x == 2 ? E : W);
            d.fill(x, x, 5, 5, 0, 1, POLISHED);
            d.clear(x, 5, 0);
            d.set(x, 5, 1, Blocks.SHROOMLIGHT.defaultBlockState());
        }
        for (int x = 1; x <= 9; x++) {
            if (d.has(x, 6, 1) || d.has(x, 6, 2)) {
                d.corbel(x, 6, 1, S);
            }
        }
        for (final int x : new int[]{0, 10}) { // ears
            d.fill(x, x, 3, 6, 5, 6, BASALT);
            d.set(x, 7, 5, SLAB);
        }
        d.bite(8.5, 8.5, 8.5, 4.2);
        // the way in, and what is inside
        d.clear(4, 6, 1, 3, 8, 10);
        d.corbel(4, 3, 9, W);
        d.corbel(6, 3, 9, E);
        d.pave(4, 6, 0, 10, 10);
        d.chest(5, 1, 3, S, "bastion_other");
        d.set(4, 1, 3, GOLD);
        d.set(6, 1, 3, StructureParts.candles(Blocks.RED_CANDLE, 3));
        d.set(3, 1, 4, Blocks.DECORATED_POT.defaultBlockState());
        d.set(7, 1, 7, TEARS);
        d.set(7, 1, 8, SLAB);
        d.set(3, 0, 6, NYLIUM);
        d.set(3, 0, 7, NYLIUM);
        d.set(3, 1, 7, ROOTS);
        d.anchor(5, 0, 5);
        return d.built();
    }

    /** The foot of a fallen tower, with the top of it lying beside. */
    static Built stub() {
        final Draft d = new Draft();
        d.pave(0, 6, 0, 0, 6);
        d.walls(0, 6, 1, 8, 0, 6);
        for (final int x : new int[]{0, 6}) {
            for (final int z : new int[]{0, 6}) {
                d.fill(x, x, 1, 8, z, z, BASALT);
                d.set(x, 5, z, CARVED);
            }
        }
        d.bricks(1, 5, 5, 5, 1, 5);
        d.bite(6.5, 9, 5, 6.2);
        d.bite(7, 4, 3, 2.4);
        d.clear(2, 4, 1, 3, 0, 0);
        d.corbel(2, 3, 0, W);
        d.corbel(4, 3, 0, E);
        // the stair, to what is left of the floor
        d.clear(1, 1, 5, 5, 1, 4);
        d.stairway(1, 1, 5, N, 4);
        d.bricks(1, 1, 1, 3, 1, 1);
        d.set(1, 4, 1, BRICK);
        d.step(1, 5, 1, E);
        d.brick(2, 5, 1);
        d.brick(2, 5, 2);
        // the top, in the grass before it
        d.fill(8, 8, 1, 1, 2, 5, StructureParts.along(Blocks.POLISHED_BASALT, Direction.Axis.Z));
        d.pave(7, 9, 0, 1, 6);
        d.brick(9, 1, 4);
        d.brick(9, 1, 5);
        d.set(9, 2, 4, SLAB);
        d.set(8, 1, 6, CARVED);
        d.set(7, 1, 5, SLAB);
        d.set(9, 1, 2, TEARS);
        d.chest(5, 1, 5, N, "bastion_other");
        d.set(4, 1, 5, GILDED);
        d.set(3, 1, 5, StructureParts.standingBarrel());
        d.set(3, 2, 5, StructureParts.candles(Blocks.CANDLE, 2));
        d.set(5, 0, 2, NYLIUM);
        d.set(4, 0, 2, NYLIUM);
        d.set(5, 1, 2, ROOTS);
        d.anchor(3, 0, 3);
        return d.built();
    }

    /** An open smithy: a furnace with half a chimney, and a roof on two of its four posts. */
    static Built smithy() {
        final Draft d = new Draft();
        d.pave(0, 8, 0, 0, 6);
        d.bricks(0, 3, 1, 4, 0, 0);
        d.bricks(0, 0, 1, 3, 1, 5);
        d.bricks(1, 3, 1, 9, 1, 3);
        d.clear(2, 2, 1, 9, 2, 2);
        d.set(2, 0, 2, LAVA);
        d.clear(2, 1, 3);
        d.set(2, 1, 3, BARS);
        d.set(2, 2, 3, GILDED);
        for (final int[] at : new int[][]{{1, 1}, {3, 1}, {1, 3}, {3, 3}}) {
            d.fill(at[0], at[0], 1, 8, at[1], at[1], BASALT);
            d.set(at[0], 4, at[1], CARVED);
        }
        d.bite(3.5, 10.2, 3, 2.9);
        for (final int[] at : new int[][]{{8, 0, 5}, {4, 6, 4}, {8, 6, 2}, {0, 6, 4}}) {
            d.pillar(at[0], at[1], 1, at[2]);
            d.set(at[0], at[2] + 1, at[1], at[2] > 2 ? CARVED : SLAB);
        }
        d.beam(4, 7, 5, 0, 0);
        d.beam(1, 3, 5, 6, 6);
        for (int x = 4; x <= 7; x++) {
            for (int z = 1; z <= 3 - (x - 4) / 2; z++) {
                d.set(x, 5, z, SLAB_TOP);
            }
        }
        for (int x = 4; x <= 7; x++) {
            d.old(x, 0, 1, x < 6 ? 3 : 2);
        }
        d.set(5, 1, 4, Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, E));
        d.chest(5, 1, 1, S, "bastion_other");
        d.set(6, 1, 1, GOLD);
        d.set(4, 1, 1, StructureParts.standingBarrel());
        d.set(1, 1, 5, Blocks.CAULDRON.defaultBlockState());
        d.hang(4, 4, 2, 1);
        d.set(7, 1, 5, SLAB);
        d.set(6, 1, 6, BRICK);
        d.set(7, 1, 2, TEARS);
        d.set(8, 1, 3, ROUGH_SLAB);
        d.anchor(5, 0, 3);
        return d.built();
    }
}
