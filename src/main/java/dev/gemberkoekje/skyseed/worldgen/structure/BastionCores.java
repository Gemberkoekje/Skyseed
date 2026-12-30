package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Three large main buildings of the bastion, one of which can stand on the island: treasury, foundry and great gate. */
final class BastionCores {
    private BastionCores() {}

    /** Four solid corner towers of three by three round a building of {@code x1 + 1} by {@code z1 + 1}. */
    private static void corners(Draft d, int x1, int z1, int... tops) {
        int i = 0;
        for (final int[] at : new int[][]{{0, 0, 1, 1}, {x1, 0, -1, 1}, {0, z1, 1, -1}, {x1, z1, -1, -1}}) {
            final int top = tops[i++];
            final int x0 = Math.min(at[0], at[0] + 2 * at[2]);
            final int z0 = Math.min(at[1], at[1] + 2 * at[3]);
            d.bricks(x0, x0 + 2, 0, top, z0, z0 + 2);
            d.fill(at[0], at[0], 2, top - 1, at[1], at[1], BASALT);
            d.set(at[0], top, at[1], CARVED);
            d.set(at[0], top + 1, at[1], POST);
            d.set(at[0] + at[2], top + 1, at[1], SLAB);
            d.set(at[0], top + 1, at[1] + at[3], SLAB);
            d.brick(at[0] + at[2], top + 1, at[1] + at[3]);
            d.set(at[0] + at[2], top + 2, at[1] + at[3], SLAB);
        }
    }

    /** A square hall round a pit of lava. The treasure stands on a rock in the middle, under what is left of the roof. */
    static Built treasury() {
        final Draft d = new Draft();
        final int c = 7;
        final int up = 5;
        final int roof = 12;
        d.pave(1, 13, 0, 1, 13);
        d.walls(1, 13, 1, roof - 1, 1, 13);
        for (int i = 3; i <= 11; i++) {
            final boolean door = Math.abs(i - c) <= 2;
            for (final int[] at : new int[][]{{i, 0, 0}, {i, 14, 1}, {0, i, 2}, {14, i, 3}}) {
                final Direction in = new Direction[]{S, N, E, W}[at[2]];
                d.brick(at[0], 0, at[1]);
                if (!door) {
                    d.step(at[0], 1, at[1], in);
                }
                d.corbel(at[0], roof - 1, at[1], in);
                d.brick(at[0], roof, at[1]);
                d.battlement(at[0], roof + 1, at[1], i);
                if (i == 3 || i == 4 || i == 10 || i == 11) {
                    d.set(at[0], 1, at[1], BRICK);
                    d.fill(at[0], at[0], 2, 7, at[1], at[1], BASALT);
                    d.step(at[0], 8, at[1], in);
                }
            }
            if (i != c && Math.abs(i - c) != 1 && i % 2 == 1) { // slits, and a band of carved stone
                for (final int[] at : new int[][]{{i, 1}, {i, 13}, {1, i}, {13, i}}) {
                    d.fill(at[0], at[0], 7, 8, at[1], at[1], BARS);
                    d.set(at[0], 9, at[1], CARVED);
                }
            }
        }
        // the roof: open over the pit, with two beams across
        d.pave(2, 12, roof, 2, 12);
        for (int x = 3; x <= 11; x++) {
            for (int z = 3; z <= 11; z++) {
                final int far = (x - 8) * (x - 8) + (z - 8) * (z - 8);
                if (far < 11 + StructureParts.scatter(x, 5, z, 6)) {
                    d.clear(x, roof, z);
                }
            }
        }
        d.beam(2, 12, roof, 6, 6);
        d.beam(2, 7, roof, 9, 9);
        d.set(8, roof, 9, SLAB_TOP);
        corners(d, 14, 14, 17, 14, 15, 13);
        d.bite(14.5, 14, 14.5, 6.2);
        d.bite(9.5, 12.5, 14, 2.6);
        // the pit and the rock in it
        d.bricks(3, 11, -2, -1, 3, 11);
        for (int x = 4; x <= 10; x++) {
            for (int z = 4; z <= 10; z++) {
                if (Math.abs(x - c) > 1 || Math.abs(z - c) > 1) {
                    d.clear(x, 0, z);
                    d.set(x, -1, z, LAVA);
                }
            }
        }
        for (final int[] at : new int[][]{{4, 4}, {10, 4}, {4, 10}, {10, 10}}) { // the corners of the pit stay dry
            d.brick(at[0], -1, at[1]);
            d.set(at[0], 0, at[1], CARVED);
        }
        d.pave(6, 8, 0, 6, 8);
        d.set(6, 0, 6, GILDED);
        d.set(8, 0, 6, GILDED);
        d.set(6, 0, 8, GILDED);
        d.set(8, 0, 8, GILDED);
        d.set(c, 1, c, GOLD);
        d.set(c, 2, c, Blocks.LODESTONE.defaultBlockState());
        d.chest(c, 1, 8, S, "bastion_treasure");
        d.set(c, 0, 4, BRICK);              // the way across
        d.set(c, 0, 5, SLAB_TOP);
        d.set(c, 0, 10, SLAB_TOP);          // and one that broke
        // chains over the treasure
        d.hang(6, roof - 1, 6, 6);
        d.hang(8, roof - 1, 6, 5);
        d.hang(5, roof - 1, 9, 3);
        // the gallery
        for (int x = 2; x <= 12; x++) {
            for (int z = 2; z <= 12; z++) {
                if (x <= 3 || x >= 11 || z <= 3 || z >= 11) {
                    d.brick(x, up, z);
                }
            }
        }
        for (int i = 4; i <= 10; i++) {
            final BlockPos[] rim = {new BlockPos(i, up, 3), new BlockPos(i, up, 11), new BlockPos(3, up, i), new BlockPos(11, up, i)};
            for (int k = 0; k < 4; k++) {
                d.corbel(rim[k].getX(), up, rim[k].getZ(), new Direction[]{N, S, W, E}[k]);
                if (k < 3 && StructureParts.scatter(i, k, 3, 5) != 0) {
                    d.set(rim[k].getX(), up + 1, rim[k].getZ(), i % 3 == 1 ? BRICK : POST);
                }
            }
        }
        for (final int[] at : new int[][]{{4, 4}, {10, 4}, {4, 10}, {10, 10}}) {
            d.pillar(at[0], at[1], 1, up - 1);
            d.set(at[0], up, at[1], CARVED);
            d.pillar(at[0], at[1], up + 1, roof - 1);
        }
        d.clear(3, 6, up, up, 12, 12);      // the stair up to it, along the south wall
        d.stairway(3, 1, 12, E, 5);
        d.step(3, 1, 12, S);
        d.clear(12, 12, roof, roof, 4, 9);  // and on to the roof, along the east wall
        d.flight(STAIRS, 12, up + 1, 10, N, 7);
        // ways out
        d.doorway(1, 0, c, W);
        d.doorway(13, 0, c, E);
        d.doorway(c, up, 13, S);
        for (int i = 5; i <= 9; i++) {
            d.brick(i, up, 14);
            d.corbel(i, up - 1, 14, N);
        }
        d.set(5, up + 1, 14, POST);
        d.set(9, up + 1, 14, POST);
        d.set(5, up + 2, 14, LAMP);
        gate(d, c);
        d.face(c, 8, 1, N);
        d.banner(5, 5, 0, N);
        d.banner(9, 5, 0, N);
        d.banner(0, 9, 6, W);
        d.banner(0, 9, 8, W);
        // stores, the cage of the magma cube, and a fallen piece of the roof
        d.set(11, 1, 12, Blocks.SPAWNER.defaultBlockState());
        d.bes.put(new BlockPos(11, 1, 12), StructureParts.mobSpawner("minecraft:magma_cube"));
        d.set(11, 2, 12, CARVED);
        d.set(10, 1, 12, BARS);
        d.set(12, 1, 11, BARS);
        d.chest(3, up + 1, 2, S, "bastion_other");
        d.set(4, up + 1, 2, StructureParts.standingBarrel());
        d.set(11, up + 1, 2, Blocks.DECORATED_POT.defaultBlockState());
        d.brazier(4, 1, 2);
        d.brazier(10, 1, 2);
        d.set(9, 1, 11, SLAB);
        d.set(8, 1, 12, BRICK);
        d.step(7, 1, 12, E);
        d.dock(0, 0, c, W, FIRST);
        d.dock(14, 0, c, E, FIRST);
        d.dock(c, up, 14, S, WALKS);
        d.anchor(c, 0, c);
        return d.built();
    }

    /** The great gate in a north wall at z = 1: three wide and four high between two pillars, under half a portcullis. */
    private static void gate(Draft d, int x) {
        d.clear(x - 1, x + 1, 1, 4, 1, 1);
        d.fill(x - 1, x + 1, 4, 4, 1, 1, BARS);
        for (final int side : new int[]{-2, 2}) {
            d.pillar(x + side, 0, 1, 5);
            d.set(x + side, 6, 0, CARVED);
            d.set(x + side, 7, 0, LAMP);
        }
        for (int i = -1; i <= 1; i++) {
            d.brick(x + i, 0, 0);
            d.brick(x + i, 6, 0);
        }
        d.corbel(x - 1, 5, 0, W);
        d.corbel(x + 1, 5, 0, E);
        d.set(x, 6, 0, GILDED);
        d.set(x, 7, 0, SLAB);
    }

    /** Where they melt gold: a hall under a steep roof, a tall chimney, and a channel of lava to the moulds. */
    static Built foundry() {
        final Draft d = new Draft();
        final int eaves = 8;
        final int up = 5;
        d.pave(1, 13, 0, 1, 11);
        d.bricks(1, 13, -1, -1, 1, 11);
        d.walls(1, 13, 1, eaves, 1, 11);
        for (int x = 0; x <= 14; x++) {     // the roof, and the two walls that carry its ends
            for (int k = 0; k <= 5; k++) {
                final boolean fallen = x >= 2 && x <= 6 && k >= 2 && StructureParts.scatter(x, k, 3, 5) < 6 - Math.abs(x - 4) * 2;
                if (!fallen) {
                    d.step(TILES, x, eaves + k, 12 - k, N);
                }
                d.step(TILES, x, eaves + k, k, S);
                if (x == 1 || x == 13) {
                    d.bricks(x, x, eaves + 1, eaves + k, k + 1, 11 - k);
                }
            }
            d.set(x, eaves + 6, 6, x % 3 == 0 ? CARVED : SLAB);
            d.brick(x, eaves + 5, 6);
        }
        for (final int x : new int[]{5, 9}) {
            d.beam(x, x, eaves, 2, 10);
            d.set(x, eaves + 1, 6, BRICK);
            d.fill(x, x, eaves + 2, eaves + 4, 6, 6, POST);
        }
        for (final int x : new int[]{1, 7, 13}) { // buttresses
            for (final int z : new int[]{0, 12}) {
                d.pillar(x, z, 1, eaves - 2);
                d.brick(x, 0, z);
                d.set(x, eaves - 1, z, CARVED);
            }
        }
        for (final int[] at : new int[][]{{0, 2}, {0, 10}, {14, 2}, {14, 10}}) {
            d.pillar(at[0], at[1], 1, eaves - 2);
            d.brick(at[0], 0, at[1]);
            d.step(at[0], eaves - 1, at[1], at[0] == 0 ? E : W);
        }
        for (final int y : new int[]{10, 11}) { // a window in each end
            d.set(1, y, 6, BARS);
            d.set(13, y, 7, BARS);
        }
        // the chimney, with the fire at its foot
        d.bricks(9, 13, 0, 19, 1, 5);
        d.clear(10, 12, 1, 19, 2, 4);
        for (final int[] at : new int[][]{{9, 1}, {13, 1}, {9, 5}, {13, 5}}) {
            d.fill(at[0], at[0], eaves + 1, 18, at[1], at[1], BASALT);
        }
        d.fill(10, 12, 0, 0, 2, 4, LAVA);
        d.fill(9, 9, 1, 2, 2, 4, BARS);
        d.fill(10, 12, 1, 2, 5, 5, BARS);
        d.set(9, 3, 3, GILDED);
        d.set(11, 3, 5, GILDED);
        for (int i = 0; i < 5; i++) {
            for (final int[] at : new int[][]{{9 + i, 0, 0}, {9 + i, 6, 1}, {8, 1 + i, 2}, {14, 1 + i, 3}}) {
                final Direction in = new Direction[]{S, N, E, W}[at[2]];
                d.corbel(at[0], 17, at[1], in);
                d.brick(at[0], 18, at[1]);
                d.battlement(at[0], 19, at[1], i);
            }
        }
        for (final int[] at : new int[][]{{8, 0}, {14, 0}, {8, 6}, {14, 6}}) {
            d.set(at[0], 18, at[1], SLAB_TOP);
        }
        d.bricks(10, 12, 16, 16, 2, 4);
        d.set(11, 17, 3, Blocks.CAMPFIRE.defaultBlockState());
        d.set(11, 16, 3, CARVED);
        d.fill(9, 9, 13, 14, 3, 3, BARS);
        d.fill(11, 11, 13, 14, 5, 5, BARS);
        // the channel and the moulds: two still hot, one empty, one full
        d.set(8, 0, 3, CARVED);
        d.clear(7, 7, 0, 0, 3, 8);
        d.fill(7, 7, -1, -1, 3, 8, LAVA);
        d.bricks(6, 8, -2, -2, 2, 9);
        d.set(7, 0, 5, SLAB_TOP);
        d.set(7, 0, 6, SLAB_TOP);
        d.set(6, 0, 7, MAGMA);
        d.set(8, 0, 7, GOLD);
        d.set(6, 0, 8, GILDED);
        d.set(8, 0, 8, MAGMA);
        d.fill(7, 7, 5, 7, 4, 4, CHAIN);    // the ladle over it
        d.set(7, 4, 4, BRAZIER);
        d.beam(2, 12, eaves, 4, 4);
        // tools and stores
        d.set(10, 1, 8, Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, E));
        d.set(12, 1, 7, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
        d.set(12, 1, 8, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
        d.set(12, 2, 7, SLAB);
        d.set(2, 1, 2, Blocks.NETHER_GOLD_ORE.defaultBlockState());
        d.set(3, 1, 2, Blocks.NETHER_GOLD_ORE.defaultBlockState());
        d.set(2, 2, 2, Blocks.NETHER_GOLD_ORE.defaultBlockState());
        d.set(2, 1, 3, ROUGH_SLAB);
        d.chest(12, 1, 10, N, "bastion_other");
        d.set(2, 1, 8, StructureParts.standingBarrel());
        // the walk along the south wall
        for (int x = 7; x <= 12; x++) {
            d.fill(x, x, up, up, 9, 10, SLAB_TOP);
            if (x > 7) {
                d.set(x, up + 1, 9, x == 11 ? BRICK : POST);
            }
        }
        d.clear(12, up + 1, 9);
        d.pillar(8, 9, 1, up - 1);
        d.set(8, up, 9, CARVED);
        d.stairway(2, 1, 10, E, 5);
        d.step(2, 1, 10, S);
        d.set(6, up, 9, SLAB_TOP);
        d.hang(5, eaves - 1, 7, 2);
        d.hang(9, eaves - 1, 8, 2);
        d.hang(3, eaves, 6, 3);
        d.set(3, eaves + 1, 6, BRICK);
        // ways in and out
        gate(d, 4);
        d.doorway(1, 0, 6, W);
        d.doorway(10, 0, 11, S);
        d.doorway(13, up, 9, E);
        for (int i = -2; i <= 2; i++) {
            d.brick(0, 0, 6 + i);
            d.brick(10 + i, 0, 12);
            if (i < 2) {
                d.brick(14, up, 9 + i);
                d.corbel(14, up - 1, 9 + i, W);
            }
        }
        d.face(11, 8, 1, N);
        d.banner(10, 5, 0, N);
        d.banner(12, 5, 0, N);
        d.dock(0, 0, 6, W, FIRST);
        d.dock(10, 0, 12, S, FIRST);
        d.dock(14, up, 9, E, WALKS);
        d.anchor(6, 0, 6);
        return d.built();
    }

    /** Two towers with a high arch between them, a pit of lava in the passage, and the winches in the hall above. */
    static Built gatehouse() {
        final Draft d = new Draft();
        final int up = 8;
        final int roof = 14;
        final int mid = 5;
        d.pave(0, 16, 0, 1, 9);
        d.bricks(5, 11, -2, -1, 2, 6);
        for (final int x0 : new int[]{0, 11}) {
            final int x1 = x0 + 5;
            final int top = x0 == 0 ? roof + 4 : roof + 1;
            d.walls(x0, x1, 1, top - 1, 1, 9);
            d.pave(x0, x1, up, 1, 9);
            d.pave(x0, x1, top, 1, 9);
            for (final int x : new int[]{x0, x1}) {
                for (final int z : new int[]{0, 10}) {
                    d.brick(x, 0, z);
                    d.pillar(x, z, 1, top - 3);
                    d.step(x, top - 2, z, z == 0 ? S : N);
                }
            }
            for (int i = 0; i <= 5; i++) {
                for (final int z : new int[]{0, 10}) {
                    d.corbel(x0 + i, top - 1, z, z == 0 ? S : N);
                    d.brick(x0 + i, top, z);
                    d.battlement(x0 + i, top + 1, z, i + x0);
                }
                if (i > 0 && i < 5 && i % 3 != 0) {
                    d.fill(x0 + i, x0 + i, 3, 4, 1, 1, BARS);
                    d.fill(x0 + i, x0 + i, up + 2, up + 3, 1, 1, BARS);
                }
            }
            for (int z = 1; z <= 9; z++) {
                d.battlement(x0, top + 1, z, z);
                d.battlement(x1, top + 1, z, z);
            }
            for (final int z : new int[]{1, 9}) {
                d.fill(x0, x0, 6, 6, z, z, CARVED);
                d.fill(x1, x1, 6, 6, z, z, CARVED);
            }
        }
        for (final int x : new int[]{0, 16}) { // the outer walls lie back between their corners
            final int in = x == 0 ? 1 : 15;
            final Direction wall = x == 0 ? E : W;
            for (int z = 3; z <= 7; z++) {
                for (int y = 1; y <= roof - 1; y++) {
                    d.clear(x, y, z);
                    if (y != up) {
                        d.brick(in, y, z);
                    }
                }
                d.brick(x, up, z);
                d.corbel(x, up - 1, z, wall);
                d.corbel(x, roof - 1, z, wall);
                if (z == 3 || z == 7) {
                    d.pillar(x, z, 1, up - 2);
                }
                if (z == 4 || z == 6) {
                    d.fill(in, in, 3, 4, z, z, BARS);
                }
            }
            d.banner(x, 5, 5, x == 0 ? W : E);
            d.set(x, up + 1, 3, POST);
            d.set(x, up + 1, 7, POST);
            d.set(x, up + 2, 3, LAMP);
        }
        // the arch, and the hall over it
        d.bricks(6, 10, up, up, 2, 8);
        d.bricks(6, 10, up + 1, roof - 1, 2, 2);
        d.bricks(6, 10, up + 1, roof - 1, 8, 8);
        d.pave(6, 10, roof, 2, 8);
        for (int z = 2; z <= 8; z++) {
            d.corbel(6, up - 1, z, W);
            d.corbel(10, up - 1, z, E);
        }
        for (int x = 6; x <= 10; x++) {
            for (final int z : new int[]{1, 9}) {
                d.corbel(x, up, z, z == 1 ? S : N);
                d.brick(x, up + 1, z);
                d.set(x, up + 2, z, x % 2 == 0 ? SLAB : CARVED);
                d.battlement(x, roof + 1, z == 1 ? 2 : 8, x);
            }
        }
        d.face(8, up + 2, 2, N);
        d.fill(7, 9, up + 3, up + 4, 8, 8, BARS);
        d.fill(6, 10, up - 2, up - 1, 3, 3, BARS); // the portcullis, half way down
        d.fill(7, 9, up - 3, up - 3, 3, 3, BARS);
        d.clear(8, up - 3, 3);
        // the pit, and planks across
        d.clear(6, 10, 0, 0, 4, 5);
        d.fill(6, 10, -1, -1, 4, 5, LAVA);
        d.fill(7, 9, 0, 0, 4, 5, StructureParts.topSlab(Blocks.CRIMSON_SLAB));
        d.fill(7, 7, 1, up - 1, 3, 3, CHAIN);
        d.fill(9, 9, 1, up - 1, 3, 3, CHAIN);
        d.set(7, up - 3, 3, BARS);
        d.set(9, up - 3, 3, BARS);
        // the west tower: the stair
        d.doorway(5, 0, 7, E);
        d.clear(1, 4, up, up, 2, 8);
        d.stairway(2, 1, 7, N, 5);
        d.step(2, 1, 7, W);
        d.bricks(1, 4, 5, 5, 2, 2);
        d.flight(STAIRS, 4, 6, 3, S, 3);
        d.bricks(1, 4, up, up, 6, 8);
        d.corbel(3, 4, 2, N);
        d.doorway(5, up, 5, E);
        d.set(3, up + 1, 5, POST);
        d.set(4, 1, 2, StructureParts.standingBarrel());
        d.set(4, 1, 3, Blocks.DECORATED_POT.defaultBlockState());
        d.hang(2, up + 9, 5, 5);
        d.set(3, 1, 8, CUSHION);
        // its roof, up a ladder
        d.clear(1, 1, roof + 4, roof + 4, 8, 8);
        d.ladder(1, up + 1, roof + 4, 8, E);
        // the east tower: the guards below, stores above
        d.doorway(11, 0, 7, W);
        d.doorway(11, up, 5, W);
        d.set(15, 1, 2, CUSHION);
        d.set(14, 1, 2, PLANK_SLAB);
        d.set(14, 1, 4, CUSHION);
        d.set(13, 1, 4, PLANK_SLAB);
        d.set(12, 1, 2, StructureParts.standingBarrel());
        d.set(12, 2, 2, StructureParts.candles(Blocks.CANDLE, 2));
        d.set(15, 1, 8, Blocks.GRINDSTONE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
        d.hang(13, up - 1, 5, 3);
        d.chest(15, up + 1, 8, W, "bastion_other");
        d.set(15, up + 1, 2, StructureParts.standingBarrel());
        d.set(15, up + 2, 2, StructureParts.standingBarrel());
        d.set(14, up + 1, 2, StructureParts.standingBarrel());
        d.hang(13, roof, 5, 2);
        d.clear(12, 12, roof + 1, roof + 1, 8, 8);
        d.ladder(12, up + 1, roof + 1, 8, N);
        for (int z = 4; z <= 6; z++) { // from the roof of the hall you can step up to that of the tower
            d.clear(11, 11, roof + 2, roof + 3, z, z);
            d.step(10, roof + 1, z, E);
        }
        d.brazier(3, roof + 5, 5);
        d.lamp(8, roof + 1, 7);
        d.lamp(14, roof + 2, 4);
        // the winches
        for (final int x : new int[]{7, 9}) {
            d.set(x, up + 1, 3, StructureParts.along(Blocks.STRIPPED_CRIMSON_STEM, Direction.Axis.X));
            d.set(x, up + 2, 3, CHAIN);
        }
        d.set(8, up + 1, 3, FENCE);
        d.hang(8, roof - 1, 5, 2);
        // ways out
        d.doorway(1, up, mid, W);
        d.doorway(15, up, mid, E);
        d.bite(15.5, 16.5, 10.5, 3.6);
        d.banner(2, 7, 0, N);
        d.banner(3, 7, 0, N);
        d.banner(13, 7, 0, N);
        d.banner(14, 7, 0, N);
        for (int x = 5; x <= 11; x++) {
            d.brick(x, 0, 10);
            d.brick(x, 0, 0);
        }
        for (final int x : new int[]{6, 10}) {
            d.set(x, 1, 0, CARVED);
            d.set(x, 2, 0, LAMP);
        }
        d.dock(8, 0, 10, S, FIRST);
        d.dock(0, up, mid, W, WALKS);
        d.dock(16, up, mid, E, WALKS);
        d.anchor(8, 0, 6);
        return d.built();
    }
}
