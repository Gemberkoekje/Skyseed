package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;

import net.minecraft.world.level.block.Blocks;

/** The walks along the wall tops of the bastion, and the ledge where nothing else fits. */
final class BastionWalks {
    private BastionWalks() {}

    private static final int LONG = 10;

    /** A walk along a wall top, five wide, on an arch with a pier hanging down in the middle. */
    private static Draft walk() {
        final Draft d = new Draft();
        d.pave(0, LONG, 0, 1, 3);
        for (int x = 0; x <= LONG; x++) {
            for (final int z : new int[]{0, 4}) {
                d.brick(x, 0, z);
                d.battlement(x, 1, z, x);
            }
            final int down = Math.max(0, 4 - Math.abs(x - 5));
            for (int z = 1; z <= 3; z++) {
                for (int y = 1; y <= down; y++) {
                    d.brick(x, -y, z);
                }
                if (down > 0 && down < 4) {
                    d.corbel(x, -down, z, x < 5 ? E : W);
                }
            }
        }
        d.brick(5, -5, 2);
        d.corbel(4, -5, 2, E);
        d.corbel(6, -5, 2, W);
        d.corbel(5, -5, 1, S);
        d.corbel(5, -5, 3, N);
        d.stump(5, 2, -6, 4);
        return d;
    }

    /** Finishes a walk: it hangs on by its west end and leads on from its east end. */
    private static Built done(Draft d) {
        d.lastDock(0, 0, 2);
        d.dock(LONG, 0, 2, E, NEXT);
        return d.built();
    }

    /** A plain walk with battlements on both sides. */
    static Built plain() {
        final Draft d = walk();
        for (final int z : new int[]{0, 4}) {
            d.clear(5, 5, 1, 2, z, z);
            d.pillar(5, z, 1, 2);
            d.set(5, 3, z, CARVED);
            d.set(5, 4, z, z == 0 ? LAMP : SLAB);
        }
        d.set(5, 0, 2, CARVED);
        return done(d);
    }

    /** The middle is gone, and planks lie across. */
    static Built broken() {
        final Draft d = walk();
        d.clear(0, LONG, -12, -1, 0, 4);
        for (int z = 1; z <= 3; z++) {
            d.corbel(0, -1, z, W);
            d.corbel(LONG, -1, z, E);
        }
        d.cliff(5, .3, 3.2);
        for (int x = 2; x <= 8; x++) {
            if (!d.has(x, 0, 2)) {
                d.set(x, 0, 2, StructureParts.topSlab(Blocks.CRIMSON_SLAB));
            }
            if (!d.has(x, 0, 3)) {
                d.set(x, 0, 3, StructureParts.topSlab(Blocks.CRIMSON_SLAB));
            }
            if (!d.has(x, 0, 1) && x % 2 == 0) {
                d.set(x, 0, 1, StructureParts.topSlab(Blocks.CRIMSON_SLAB));
            }
        }
        d.set(9, 1, 1, StructureParts.standingBarrel());
        d.set(1, 1, 3, ROUGH_SLAB);
        return done(d);
    }

    /** A covered walk: a roof on pillars, with banners in the arches. */
    static Built covered() {
        final Draft d = walk();
        for (int x = 0; x <= LONG; x++) {
            for (final int z : new int[]{0, 4}) {
                if (x % 5 == 0) {
                    d.clear(x, x, 1, 2, z, z);
                    d.pillar(x, z, 1, 3);
                    d.set(x, 4, z, CARVED);
                } else {
                    d.clear(x, x, 1, 2, z, z);
                    d.set(x, 1, z, x % 5 == 1 || x % 5 == 4 ? BRICK : POST);
                    d.corbel(x, 4, z, x % 5 == 1 ? W : x % 5 == 4 ? E : z == 0 ? S : N);
                    if (x % 5 == 2 || x % 5 == 3) {
                        d.set(x, 4, z, SLAB_TOP);
                    }
                }
                d.step(TILES, x, 5, z, z == 0 ? S : N);
            }
            d.brick(x, 5, 1);
            d.brick(x, 5, 3);
            d.brick(x, 5, 2);
            d.step(TILES, x, 6, 1, S);
            d.step(TILES, x, 6, 3, N);
            d.set(x, 6, 2, x % 5 == 0 ? CARVED : POLISHED);
            d.set(x, 7, 2, SLAB);
        }
        d.set(5, 7, 2, POST);
        d.set(2, 4, 2, HANGING_LAMP);
        d.set(8, 4, 2, HANGING_LAMP);
        return done(d);
    }

    /** A small gate tower half way. */
    static Built gate() {
        final Draft d = walk();
        for (final int x : new int[]{3, 7}) {
            for (int z = 0; z <= 4; z++) {
                d.clear(x, x, 1, 2, z, z);
                d.bricks(x, x, 1, 7, z, z);
            }
            d.clear(x, x, 1, 3, 1, 3);
            d.corbel(x, 3, 1, N);
            d.corbel(x, 3, 3, S);
            d.set(x, 4, 2, GILDED);
            for (final int z : new int[]{0, 4}) {
                d.fill(x, x, 1, 7, z, z, BASALT);
            }
            d.fill(x, x, 5, 6, 2, 2, BARS);
        }
        for (int x = 4; x <= 6; x++) {
            for (final int z : new int[]{0, 4}) {
                d.clear(x, x, 1, 2, z, z);
                d.bricks(x, x, 1, 7, z, z);
            }
        }
        d.fill(5, 5, 2, 3, 0, 0, BARS);
        d.fill(5, 5, 2, 3, 4, 4, BARS);
        for (int x = 2; x <= 8; x++) {
            for (int z = 0; z <= 4; z++) {
                d.brick(x, 8, z);
                if (x == 2 || x == 8) {
                    d.corbel(x, 7, z, x == 2 ? E : W);
                }
                if (x == 2 || x == 8 || z == 0 || z == 4) {
                    d.battlement(x, 9, z, x + z);
                }
            }
        }
        d.banner(2, 6, 1, W);
        d.banner(2, 6, 3, W);
        d.banner(8, 6, 1, E);
        d.banner(8, 6, 3, E);
        // half a portcullis, and a ladder up through the roof
        d.fill(7, 7, 3, 3, 1, 3, BARS);
        d.clear(4, 8, 1);
        d.ladder(4, 1, 8, 1, S);
        d.hang(5, 7, 2, 2);
        d.set(6, 1, 3, StructureParts.standingBarrel());
        return done(d);
    }

    /** A corner in the walk, with a brazier. */
    static Built corner() {
        final Draft d = new Draft();
        d.pave(0, 6, 0, 0, 6);
        d.footing(0, 6, -1, 0, 6, 3);
        d.stump(3, 3, -4, 5);
        for (int i = 0; i <= 6; i++) {
            d.battlement(6, 1, i, i);
            d.battlement(i, 1, 6, i);
        }
        for (final int[] at : new int[][]{{0, 0}, {0, 5}, {5, 0}}) {
            d.battlement(at[0], 1, at[1], 0);
        }
        d.battlement(0, 1, 1, 0);
        d.battlement(1, 1, 0, 0);
        d.clear(6, 6, 1, 2, 6, 6);
        d.pillar(6, 6, 1, 4);
        d.set(6, 5, 6, CARVED);
        d.set(6, 6, 6, POST);
        d.set(4, 1, 4, CARVED);
        d.set(4, 2, 4, BRAZIER);
        d.step(3, 1, 4, E);
        d.step(4, 1, 3, S);
        d.lastDock(0, 0, 3);
        d.dock(3, 0, 0, N, NEXT);
        return d.built();
    }

    /** What is left where a wing or tower fell: a ledge with a low wall. */
    static Built ledge() {
        final Draft d = new Draft();
        d.pave(0, 2, 0, 0, 4);
        for (int z = 0; z <= 4; z++) {
            d.battlement(2, 1, z, z);
            d.corbel(0, -1, z, W);
            if (z > 0 && z < 4) {
                d.brick(0, -1, z);
                d.corbel(1, -1, z, W);
            }
        }
        for (final int z : new int[]{0, 4}) {
            d.battlement(1, 1, z, 1);
            d.pillar(0, z, 1, 2);
            d.set(0, 3, z, CARVED);
        }
        d.set(0, 4, 0, LAMP);
        d.corbel(0, -2, 2, W);
        d.lastDock(0, 0, 2);
        return d.built();
    }
}
