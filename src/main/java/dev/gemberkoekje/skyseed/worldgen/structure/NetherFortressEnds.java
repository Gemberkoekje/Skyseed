package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressBridges.D;
import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.outward;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.function.BiPredicate;

/** Where the bridges of the Nether fortress end. A bridge comes in from the west, at {@link NetherFortressBridges#D}. */
final class NetherFortressEnds {
    private NetherFortressEnds() {}

    /** The small garden: nether wart and a chest under a canopy. */
    static Built canopy() {
        final Draft d = new Draft();
        NetherFortressBridges.deck(d, 0, 2);
        NetherFortressBridges.pillars(d, 0, 5, 3);
        d.set(0, D + 3, 5, LAMP);
        d.corbel(1, D - 1, 1, Direction.WEST);
        d.corbel(1, D - 1, 5, Direction.WEST);
        d.corbel(2, D - 1, 3, Direction.WEST);
        for (int z = 2; z <= 4; z += 2) {
            d.wart(1, D + 1, z, 3);
            d.set(2, D + 1, z, FENCE);
            d.set(2, D + 2, z, FENCE);
        }
        d.chest(2, D + 1, 3, Direction.WEST);
        d.step(2, D + 3, 2, Direction.SOUTH);
        d.set(2, D + 3, 3, RED);
        d.step(2, D + 3, 4, Direction.NORTH);
        d.corbel(1, D + 3, 3, Direction.EAST);
        d.set(2, D + 4, 3, SLAB);
        d.lastDock(0, D, 3);
        return d.built();
    }

    /** The bridge snapped off here. Somebody camped behind the rubble, and never left. */
    static Built snapped() {
        final Draft d = new Draft();
        NetherFortressBridges.deck(d, 0, 2);
        NetherFortressBridges.pillars(d, 0, 7, 4);
        d.corbel(1, D - 1, 1, Direction.WEST);
        d.corbel(1, D - 1, 5, Direction.WEST);
        d.clear(2, D - 1, 3);
        for (final int[] c : new int[][]{{3, 1}, {3, 2}, {3, 3}, {3, 4}, {4, 2}, {4, 3}, {5, 2}}) {
            d.brick(c[0], D, c[1]);
        }
        d.set(4, D, 4, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(5, D, 3, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(6, D, 2, StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        d.set(3, D + 1, 1, FENCE);
        d.clear(2, D + 1, 5);
        d.corbel(3, D - 1, 2, Direction.WEST);
        d.set(3, D - 1, 3, FENCE);         // hanging out of the break
        d.set(3, D - 2, 3, FENCE);
        d.set(4, D - 1, 2, FENCE);
        d.set(5, D - 1, 2, FENCE);
        d.set(3, D + 1, 2, BRICK);         // the barricade
        d.set(3, D + 1, 3, SLAB);
        d.set(3, D + 1, 4, POST);
        d.set(3, D + 2, 2, SLAB);
        d.set(2, D + 1, 4, CRACKED);
        d.set(1, D + 1, 4, Blocks.SOUL_CAMPFIRE.defaultBlockState());
        d.chest(2, D + 1, 3, Direction.WEST);
        d.set(1, D + 1, 2, StructureParts.skull(Blocks.SKELETON_SKULL, Direction.SOUTH));
        d.set(2, D + 1, 2, Blocks.BONE_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        d.lastDock(0, D, 3);
        return d.built();
    }

    /** A watchtower: a round stair up to a lookout with a fire, and a chest for who climbs it. */
    static Built watchtower() {
        final Draft d = new Draft();
        final int top = D + 9;
        final int c = 4;                   // the lookout is wider than the shaft, so the shaft stands back from the dock
        final BiPredicate<Integer, Integer> cells = octagon(3, 5);
        final BiPredicate<Integer, Integer> wide = octagon(4, 6);
        NetherFortressBridges.turretFoot(d, c, c, cells, 3);
        for (int z = 2; z <= 6; z++) {     // the doorstep
            d.brick(0, D, z);
            d.corbel(0, D - 1, z, Direction.EAST);
            if (z == 2 || z == 6) {
                d.brick(0, D + 1, z);
                d.set(0, D + 2, z, LAMP);
            }
        }
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                final boolean flat = Math.abs(x) == 3 && Math.abs(z) < 2 || Math.abs(z) == 3 && Math.abs(x) < 2;
                if (rim(cells, x, z)) {
                    d.bricks(c + x, c + x, D + 1, top, c + z, c + z);
                    d.set(c + x, D + 5, c + z, flat ? RED : CARVED);
                } else if (rim(wide, x, z)) {
                    d.corbel(c + x, top - 1, c + z, outward(x, z).getOpposite());
                    d.brick(c + x, top, c + z);
                    final boolean tooth = Math.floorMod(x + z, 2) == 0;
                    d.set(c + x, top + 1, c + z, Math.abs(x) == 4 && z == 0 || Math.abs(z) == 4 && x == 0 ? RED : BRICK);
                    d.set(c + x, top + 2, c + z, Math.abs(x) == Math.abs(z) ? CARVED : tooth ? SLAB : FENCE);
                    if (Math.abs(x) == Math.abs(z)) {
                        d.set(c + x, top + 3, c + z, POST);
                    }
                } else if (wide.test(x, z) && !cells.test(x, z)) {
                    d.brick(c + x, top, c + z);
                }
            }
        }
        for (int y = D + 2; y <= D + 7; y++) { // tall slits, and an arch to come in by
            if (y != D + 5) {
                d.set(c, y, c - 3, FENCE);
                d.set(c, y, c + 3, FENCE);
                d.set(c + 3, y, c, FENCE);
            }
        }
        d.clear(1, 1, D + 1, D + 3, 3, 5);
        d.corbel(1, D + 3, 3, Direction.NORTH);
        d.corbel(1, D + 3, 5, Direction.SOUTH);
        d.set(1, D + 4, 4, CARVED);
        // the stair winds round a pillar, half a block at a time
        d.bricks(c, c, D + 1, top, c, c);
        final int[][] round = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        for (int i = 0; i < 18; i++) {
            final int[] at = round[i % 8];
            d.set(c + at[0], D + 1 + i / 2, c + at[1], i % 2 == 0 ? SLAB : StructureParts.topSlab(Blocks.NETHER_BRICK_SLAB));
        }
        for (int x = -2; x <= 2; x++) {    // the floor of the lookout, open above the last turn of the stair
            for (int z = -2; z <= 2; z++) {
                final boolean stair = Math.abs(x) <= 1 && Math.abs(z) <= 1 && !(x == 0 && z == 0);
                if (cells.test(x, z) && !stair) {
                    d.brick(c + x, top, c + z);
                }
            }
        }
        d.brick(c + 1, top, c - 1);        // the only step below with a head's room to spare
        d.fire(c, top + 1, c);
        d.chest(c + 3, top + 1, c, Direction.WEST);
        d.lamp(c + 2, D + 1, c);
        d.lastDock(0, D, 4);
        return d.built();
    }

    /** The lava well: one spring in the head of a pillar. It fills the basin, and runs out over the edge into the depths. */
    static Built lavaWell() {
        final Draft d = new Draft();
        final BiPredicate<Integer, Integer> cells = octagon(4, 6);
        NetherFortressBridges.turretFoot(d, 4, 4, cells, 4);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (rim(cells, x, z) && !(x == -4 && Math.abs(z) < 2)) {
                    d.set(4 + x, D + 1, 4 + z, Math.abs(x) + Math.abs(z) == 6 ? BRICK : POST);
                    if (Math.abs(x) + Math.abs(z) == 6) {
                        d.set(4 + x, D + 2, 4 + z, Math.abs(x) == 4 ? FENCE : SLAB);
                    }
                }
            }
        }
        for (int x = -1; x <= 1; x++) {    // the basin lies in the floor, behind a low rim
            for (int z = -1; z <= 1; z++) {
                d.brick(4 + x, D - 1, 4 + z);
                d.clear(4 + x, D, 4 + z);
            }
        }
        for (int i = -2; i <= 2; i++) {
            for (final int e : new int[]{-2, 2}) {
                d.set(4 + i, D + 1, 4 + e, RED_SLAB);
                d.set(4 + e, D + 1, 4 + i, RED_SLAB);
            }
        }
        for (final int sx : new int[]{-2, 2}) {
            for (final int sz : new int[]{-2, 2}) {
                d.set(4 + sx, D + 1, 4 + sz, CARVED);
            }
        }
        for (int y = D; y <= D + 3; y++) {
            d.brick(4, y, 4);
        }
        d.set(4, D + 3, 4, CARVED);
        d.set(4, D + 4, 4, Blocks.LAVA.defaultBlockState());
        for (final int sx : new int[]{-1, 1}) { // the broken bowl of the spring
            for (final int sz : new int[]{-1, 1}) {
                d.corbel(4 + sx, D + 3, 4 + sz, sx > 0 ? Direction.WEST : Direction.EAST);
                d.set(4 + sx, D + 4, 4 + sz, sx == sz ? POST : SLAB);
            }
        }
        for (int x = 6; x <= 8; x++) {     // the way out
            d.brick(x, D - 1, 4);
            d.clear(x, D, 4);
            d.clear(x, D + 1, 4);
        }
        d.clear(8, D - 1, 4);
        d.set(8, D + 1, 3, BRICK);
        d.set(8, D + 1, 5, BRICK);
        d.set(8, D + 2, 3, POST);
        d.set(8, D + 2, 5, POST);
        d.chest(4, D + 1, 1, Direction.SOUTH);
        d.lastDock(0, D, 4);
        return d.built();
    }

    /** The great garden: beds of nether wart in terraces on both sides of a stair. */
    static Built garden() {
        final Draft d = new Draft();
        final BiPredicate<Integer, Integer> floor = octagon(4, 6);
        NetherFortressBridges.turretFoot(d, 4, 4, floor, 4);
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                if (floor.test(x - 4, z - 4)) {
                    d.brick(x, D, z);
                    if (rim(floor, x - 4, z - 4) && (x > 0 || z < 3 || z > 5)) {
                        gardenWall(d, x, z);
                    }
                }
            }
        }
        for (final int z : new int[]{2, 6}) {
            d.bricks(0, 0, D + 1, D + 3, z, z);
            d.set(0, D + 4, z, CARVED);
            d.set(0, D + 5, z, LAMP);
        }
        for (int s = 0; s < 3; s++) {      // three terraces, one block higher every time, with the stair in between
            final int x = 2 + 2 * s;
            for (final int z0 : new int[]{1, 6}) {
                for (int z = z0; z <= z0 + 1; z++) {
                    for (int bx = x; bx <= x + 1; bx++) {
                        if (rim(floor, bx - 4, z - 4) || !floor.test(bx - 4, z - 4)) {
                            continue; // the wall
                        }
                        d.bricks(bx, bx, D + 1, D + s, z, z);
                        final int age = StructureParts.scatter(bx, s, z, 5);
                        if (s > 0) {
                            d.set(bx, D + s, z, SOUL_SAND);
                        } else {
                            d.set(bx, D, z, SOUL_SAND);
                        }
                        if (age < 4 && (bx + z) % 3 != 0) {
                            d.set(bx, D + s + 1, z, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, age));
                        }
                    }
                }
            }
        }
        for (int z = 3; z <= 5; z++) {
            d.step(4, D + 1, z, Direction.EAST);
            d.brick(5, D + 1, z);
            d.brick(6, D + 1, z);
            d.brick(7, D + 1, z);
            d.step(6, D + 2, z, Direction.EAST);
            d.brick(7, D + 2, z);
        }
        for (int s = 1; s < 3; s++) {
            for (final int z : new int[]{2, 6}) {
                d.set(2 + 2 * s, D + s, z, BRICK);
                d.clear(2 + 2 * s, D + s + 1, z);
            }
        }
        d.chest(7, D + 3, 4, Direction.WEST);
        d.lamp(7, D + 3, 3);
        d.lamp(7, D + 3, 5);
        d.lamp(3, D + 1, 2);
        d.lamp(3, D + 1, 6);
        d.set(6, D + 4, 1, LAMP);
        d.set(6, D + 3, 1, RED_POST);
        d.set(6, D + 4, 7, LAMP);
        d.set(6, D + 3, 7, RED_POST);
        d.lastDock(0, D, 4);
        return d.built();
    }

    /** The garden's wall: ribs that once carried a glass dome, some still bending inward, and tall windows between them. */
    private static void gardenWall(Draft d, int x, int z) {
        final int dx = x - 4;
        final int dz = z - 4;
        final boolean rib = Math.abs(dx) == 4 && Math.abs(dz) == 2 || Math.abs(dz) == 4 && Math.abs(dx) == 2;
        final int broken = StructureParts.scatter(x, 2, z, 4);
        if (rib) {
            final Direction in = outward(dx, dz).getOpposite();
            d.bricks(x, x, D + 1, D + 5, z, z);
            d.set(x, D + 4, z, CARVED);
            if (broken == 0) {             // broken off
                d.clear(x, D + 5, z);
                d.set(x, D + 5, z, POST);
                return;
            }
            d.step(x, D + 6, z, in);
            d.corbel(x + in.getStepX(), D + 5, z + in.getStepZ(), in.getOpposite());
            d.brick(x + in.getStepX(), D + 6, z + in.getStepZ());
            d.step(x + in.getStepX(), D + 7, z + in.getStepZ(), in);
            if (broken > 1) {
                d.corbel(x + 2 * in.getStepX(), D + 6, z + 2 * in.getStepZ(), in.getOpposite());
                d.set(x + 2 * in.getStepX(), D + 7, z + 2 * in.getStepZ(), SLAB);
            }
            return;
        }
        d.brick(x, D + 1, z);
        if (Math.abs(dx) == 3 && Math.abs(dz) == 3) { // the cut corners: solid, with a red band
            d.brick(x, D + 2, z);
            d.set(x, D + 3, z, RED);
            d.set(x, D + 4, z, SLAB);
            return;
        }
        d.set(x, D + 2, z, FENCE);
        if (broken > 0) {
            d.set(x, D + 3, z, FENCE);
        }
    }

    /** A chapel to the blaze: a burning rose window behind the altar, and what was offered under it. */
    static Built chapel() {
        final Draft d = new Draft();
        d.bricks(0, 9, D, D, 0, 6);
        d.bricks(1, 8, D - 1, D - 1, 1, 5);
        for (int x = 0; x <= 9; x++) {
            d.corbel(x, D - 1, 0, Direction.SOUTH);
            d.corbel(x, D - 1, 6, Direction.NORTH);
        }
        for (int z = 1; z <= 5; z++) {
            d.corbel(0, D - 1, z, Direction.EAST);
            d.corbel(9, D - 1, z, Direction.WEST);
        }
        d.stump(1, 1, D - 2, 5);
        d.stump(1, 5, D - 2, 3);
        d.stump(5, 1, D - 2, 2);
        d.stump(5, 5, D - 2, 6);
        d.stump(8, 3, D - 2, 5);
        for (int x = 1; x <= 8; x++) {     // a floor with a red runner
            d.set(x, D, 3, RED);
        }
        for (int x = 0; x <= 9; x++) {     // walls, with a tall window in every bay
            for (final int z : new int[]{0, 6}) {
                final Direction in = z == 0 ? Direction.SOUTH : Direction.NORTH;
                final boolean column = x % 3 == 0;
                d.bricks(x, x, D + 1, D + 4, z, z);
                if (!column) {
                    d.set(x, D + 2, z, GLASS);
                    d.set(x, D + 3, z, GLASS);
                } else {
                    d.set(x, D + 4, z, CARVED);
                }
                d.step(x, D + 5, z, in);
                d.brick(x, D + 5, z + in.getStepZ());
                d.step(x, D + 6, z + in.getStepZ(), in);
                d.corbel(x, D + 5, z + in.getStepZ(), in.getOpposite());
                d.brick(x, D + 7, z + 2 * in.getStepZ());
                d.step(x, D + 7, z + 2 * in.getStepZ(), in);
                d.corbel(x, D + 6, z + 2 * in.getStepZ(), in.getOpposite());
            }
            d.brick(x, D + 8, 3);
            d.brick(x, D + 7, 3);
            d.set(x, D + 9, 3, x % 3 == 0 ? POST : SLAB);
        }
        for (final int x : new int[]{0, 9}) { // both gables
            d.bricks(x, x, D + 1, D + 5, 1, 5);
            d.bricks(x, x, D + 6, D + 6, 2, 4);
        }
        d.clear(0, 0, D + 1, D + 3, 2, 4); // the way in
        d.corbel(0, D + 3, 2, Direction.NORTH);
        d.corbel(0, D + 3, 4, Direction.SOUTH);
        d.set(0, D + 4, 3, CARVED);
        d.set(0, D + 6, 3, GLASS);
        for (int y = 0; y <= 4; y++) {     // the rose
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(y - 2) + Math.abs(z) <= 2 || Math.abs(y - 2) == 1 && Math.abs(z) == 1) {
                    d.set(9, D + 2 + y, 3 + z, (y - 2) == 0 && z == 0 ? CARVED : GLASS);
                }
            }
        }
        for (int z = 2; z <= 4; z++) {     // the altar
            d.step(6, D + 1, z, Direction.EAST);
            d.brick(7, D + 1, z);
            d.brick(8, D + 1, z);
        }
        d.brick(8, D + 1, 1);
        d.brick(8, D + 1, 5);
        d.brick(7, D + 1, 1);
        d.brick(7, D + 1, 5);
        d.chest(8, D + 2, 3, Direction.WEST);
        for (final int z : new int[]{1, 5}) {
            d.lamp(8, D + 2, z);
            d.set(3, D + 1, z, POST);
            d.set(3, D + 2, z, StructureParts.candles(Blocks.RED_CANDLE, 3));
        }
        d.set(3, D + 7, 3, BRICK);
        d.set(3, D + 6, 3, HANGING_LAMP);
        d.set(1, D + 1, 1, StructureParts.candles(Blocks.RED_CANDLE, 2));
        d.set(1, D + 1, 5, StructureParts.candles(Blocks.RED_CANDLE, 4));
        d.bricks(9, 9, D + 8, D + 9, 3, 3); // a spire over the altar
        d.set(9, D + 10, 3, POST);
        d.set(9, D + 11, 3, FENCE);
        d.lastDock(0, D, 3);
        return d.built();
    }
}
