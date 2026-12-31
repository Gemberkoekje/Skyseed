package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressBridges.D;
import static dev.gemberkoekje.skyseed.worldgen.structure.NetherFortressStyle.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The guard room at the end of a bridge: a skull of bone under a helmet of old brick, with its gate for a mouth, and the one place
 * where Wither Skeletons keep coming. They only come at light 7 or less, so its lamps shine outward and it is dark inside. The gate
 * is two high: a player fits through, a Wither Skeleton doesn't.
 */
final class NetherFortressGuardroom {
    private NetherFortressGuardroom() {}

    private static final BlockState BONE = Blocks.BONE_BLOCK.defaultBlockState();
    private static final int MID = 4;
    private static final int FACE = 1;
    private static final int BACK = 10;
    /** How high the skull is above the floor, from its middle to its side. */
    private static final int[] CROWN = {11, 11, 10, 9, 7};

    static Built guardroom() {
        final Draft d = new Draft();
        foot(d);
        shell(d);
        face(d);
        inside(d);
        d.lastDock(0, D, MID);
        return d.built();
    }

    private static int top(int x, int z) {
        final int side = CROWN[Math.abs(z - MID)];
        final int back = x == BACK ? 3 : x == BACK - 1 ? 1 : 0;
        return D + Math.max(6, side - back);
    }

    /** The floor, two courses of corbels that carry it, and what is left of its pillars. */
    private static void foot(Draft d) {
        for (int x = 0; x <= BACK; x++) {
            for (int z = 0; z <= 8; z++) {
                if (x == 0 && (z < 2 || z > 6)) {
                    continue;
                }
                final boolean in = x > 2 && x < BACK && z > 0 && z < 8;
                d.set(x, D, z, in && (x + z) % 2 == 0 ? RED : BRICK);
                if (x == 0) {
                    d.corbel(x, D - 1, z, Direction.EAST);
                } else if (z == 0 || z == 8) {
                    d.corbel(x, D - 1, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
                } else if (x == BACK) {
                    d.corbel(x, D - 1, z, Direction.WEST);
                } else {
                    d.brick(x, D - 1, z);
                    if (x == 1 || x == BACK - 1 || z == 1 || z == 7) {
                        d.corbel(x, D - 2, z,
                                z == 1 ? Direction.SOUTH : z == 7 ? Direction.NORTH : x == 1 ? Direction.EAST : Direction.WEST);
                    } else {
                        d.brick(x, D - 2, z);
                    }
                }
            }
        }
        final int[][] stumps = {{2, 2, 5}, {2, 6, 3}, {5, 4, 2}, {8, 2, 3}, {8, 6, 6}};
        for (final int[] s : stumps) {
            d.stump(s[0], s[1], D - 3, Math.min(s[2], D - 2));
        }
    }

    /** Walls and vault in one: a round skull, hollow, two thick at the front. */
    private static void shell(Draft d) {
        for (int x = FACE; x <= BACK; x++) {
            for (int z = 0; z <= 8; z++) {
                final int top = top(x, z);
                final boolean wall = z == 0 || z == 8 || x <= FACE + 1 || x == BACK;
                for (int y = D + 1; y <= top; y++) {
                    if (wall || y >= Math.min(top, D + 7)) {
                        d.brick(x, y, z);
                    }
                }
                final Direction in = z < MID ? Direction.SOUTH : Direction.NORTH;
                if (Math.abs(z - MID) > 1) {
                    d.step(x, top + 1, z, in);
                } else if (x == BACK || x == BACK - 1) {
                    d.step(x, top + 1, z, Direction.WEST);
                }
            }
        }
        for (int x = 2; x <= BACK - 2; x++) { // the crest of the helmet
            d.set(x, D + 12, MID, x % 3 == 2 ? POST : RED_SLAB);
        }
        for (final int x : new int[]{FACE + 1, BACK - 1}) { // and its horns
            for (final int z : new int[]{0, 8}) {
                d.brick(x, D + 8, z);
                d.set(x, D + 9, z, CARVED);
                d.set(x, D + 10, z, POST);
                d.set(x, D + 11, z, FENCE);
            }
        }
        for (final int z : new int[]{0, 8}) { // tall slits between ribs, under a red band
            for (int x = FACE + 1; x <= BACK - 1; x++) {
                d.set(x, D + 6, z, x % 3 == 2 ? CARVED : RED);
                for (int y = D + 2; y <= D + 4 && (x == 3 || x == 4 || x == 8); y++) {
                    d.set(x, y, z, FENCE);
                }
            }
        }
    }

    /** The skull in the front wall: a mouth to walk through, eyes, a nose, and the rim of the helmet over its brow. */
    private static void face(Draft d) {
        for (int z = 1; z <= 7; z++) {
            for (int y = D + 1; y <= D + 7; y++) {
                if (z > 1 && z < 7 || y > D + 4) {
                    d.set(FACE, y, z, BONE);
                }
            }
        }
        // the mouth: two high, with teeth above it
        d.clear(FACE, FACE + 1, D + 1, D + 2, 3, 5);
        for (int z = 3; z <= 5; z++) {
            d.set(FACE, D + 3, z, BARS);
            d.brick(FACE + 1, D + 3, z);
        }
        // the eyes: deep, with a lamp in each that shines out and not in
        for (final int z : new int[]{2, 6}) {
            final int inner = z == 2 ? 3 : 5;
            for (int y = D + 5; y <= D + 6; y++) {
                d.clear(FACE, y, z);
                d.clear(FACE, y, inner);
            }
            d.set(FACE, D + 5, inner, LAMP);
        }
        d.clear(FACE, D + 4, MID); // the nose
        // the rim of the helmet, and the jaw beside the gate
        for (int z = 1; z <= 7; z++) {
            d.corbel(0, D + 8, z, Direction.EAST);
            d.step(0, D + 9, z, Direction.EAST);
        }
        for (final int z : new int[]{2, 6}) {
            d.brick(0, D + 1, z);
            d.set(0, D + 2, z, SLAB);
        }
    }

    /** The spawner on its throne, the chest in a niche behind it, and what the guards left. Only two single candles give light here. */
    private static void inside(Draft d) {
        // the spawner on its throne in the middle, on a chain from the vault
        d.set(6, D + 1, MID, CARVED);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.step(6 + side.getStepX(), D + 1, MID + side.getStepZ(), side.getOpposite());
        }
        d.set(6, D + 2, MID, Blocks.SPAWNER.defaultBlockState());
        d.bes.put(new BlockPos(6, D + 2, MID), StructureParts.mobSpawner("minecraft:wither_skeleton"));
        for (int y = D + 3; y < top(6, MID) && !d.has(6, y, MID); y++) {
            d.set(6, y, MID, StructureParts.chain());
        }
        // the chest in a niche behind it
        d.clear(BACK, BACK, D + 1, D + 3, 3, 5);
        d.bricks(BACK + 1, BACK + 1, D, D + 4, 2, 6);
        for (int z = 2; z <= 6; z++) {
            d.corbel(BACK + 1, D - 1, z, Direction.WEST);
            d.step(BACK + 1, D + 5, z, Direction.WEST);
        }
        for (int z = 1; z <= 7; z++) {
            d.set(BACK, D + 6, z, z == 1 || z == 7 || z == MID ? CARVED : RED);
        }
        d.set(BACK + 1, D + 3, MID, CARVED);
        d.set(BACK + 1, D + 3, 3, RED);
        d.set(BACK + 1, D + 3, 5, RED);
        d.chest(BACK, D + 1, MID, Direction.WEST);
        for (final int z : new int[]{3, 5}) {
            d.set(BACK, D + 1, z, POST);
            d.set(BACK, D + 2, z, StructureParts.candles(Blocks.RED_CANDLE, 1));
        }
        // the hearth went out long ago
        d.set(6, D + 1, 7, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false)
                .setValue(CampfireBlock.FACING, Direction.NORTH));
        d.set(5, D + 1, 7, BRICK);
        d.set(7, D + 1, 7, BRICK);
        d.set(5, D + 2, 7, Blocks.COAL_BLOCK.defaultBlockState());
        d.brick(7, D + 2, 7);
        for (int x = 5; x <= 7; x++) {
            d.corbel(x, D + 3, 7, Direction.SOUTH);
        }
        // a bench for the watch, and who sat there last
        for (int x = 5; x <= 7; x++) {
            d.step(x, D + 1, 1, Direction.NORTH);
        }
        d.set(4, D + 1, 1, BONE);
        d.set(4, D + 2, 1, StructureParts.skull(Blocks.SKELETON_SKULL, Direction.SOUTH));
        // two stands for weapons. No soul sand or netherrack in here: a Blaze's fireball would light it for ever
        d.set(8, D + 1, 1, POST);
        d.set(8, D + 1, 7, POST);
    }
}
