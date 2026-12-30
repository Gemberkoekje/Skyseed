package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BastionStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.HashMap;
import java.util.Map;

/**
 * The small ruins of the bastion, laid out by hand:
 * <ul>
 *   <li>three of its main buildings: a <b>vault</b> with a broken gallery along its high walls, a lodestone treasure plinth, a
 *       {@code bastion_treasure} chest and a magma-cube spawner; an <b>arch</b> over a lava channel to a broken gate tower with
 *       a chest; and a <b>house</b> with half of its upper floor left, a wart bed, stores and a chest</li>
 *   <li>its small <b>courtyard</b></li>
 *   <li>the <b>rampart</b> of crying obsidian, one of the ruins on the Large Nether islands (see {@link BastionRemnants})</li>
 * </ul>
 *
 * <p>The walls are ruins: each cell has its own height (see {@link #wallX}), highest at the north-west corner and nearly
 * gone in the south-east. Buttresses and rubble lie outside the walls, so a piece is laid out round its walls and
 * {@linkplain StructureParts#shifted moved} clear of zero at the end. <b>Nothing may stick out on the side of a
 * {@link #doorway}</b>: a yard whose box touches the ruin's is silently left out.
 */
final class BastionRuins {
    private BastionRuins() {}

    private static final BlockState TEARS = Blocks.CRYING_OBSIDIAN.defaultBlockState();

    /** What a wall is made of, cell by cell. */
    private interface Masonry {
        BlockState at(int x, int y, int z);
    }

    /** A ruined wall along X from {@code (x0, z)}: one height per cell, and a half on top means a slab. */
    private static void wallX(Map<BlockPos, BlockState> m, Masonry of, int z, double... heights) {
        for (int x = 0; x < heights.length; x++) {
            column(m, of, x, z, heights[x]);
        }
    }

    /** A ruined wall along Z from {@code (x, 1)}, between the two walls along X (see {@link #wallX}). */
    private static void wallZ(Map<BlockPos, BlockState> m, Masonry of, int x, double... heights) {
        for (int i = 0; i < heights.length; i++) {
            column(m, of, x, 1 + i, heights[i]);
        }
    }

    private static void column(Map<BlockPos, BlockState> m, Masonry of, int x, int z, double height) {
        final int whole = (int) height;
        for (int y = 1; y <= whole; y++) {
            m.put(new BlockPos(x, y, z), of.at(x, y, z));
        }
        if (height > whole) {
            put(m, SLAB, x, whole + 1, z);
        }
    }

    /** A basalt corner post on a brick foot. */
    private static void post(Map<BlockPos, BlockState> m, int x, int z, int top) {
        fill(m, x, x, 2, top, z, z, BASALT);
        put(m, BRICK, x, 1, z);
    }

    /** A buttress outside the wall on its {@code wall} side, its sloping top against the masonry. */
    private static void buttress(Map<BlockPos, BlockState> m, int x, int z, int top, Direction wall) {
        post(m, x, z, top);
        put(m, brickStair(wall, Half.BOTTOM), x, top + 1, z);
    }

    private static BlockState brickStair(Direction high, Half half) {
        return stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, high, half);
    }

    private static void floor(Map<BlockPos, BlockState> m, int max) {
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), paving(x, z));
            }
        }
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, Direction facing, String loot) {
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), x, y, z);
        bes.put(new BlockPos(x, y, z), lootChest("minecraft:chests/" + loot));
    }

    private static void magmaSpawner(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z) {
        put(m, Blocks.SPAWNER.defaultBlockState(), x, y, z);
        bes.put(new BlockPos(x, y, z), mobSpawner("minecraft:magma_cube"));
    }

    /** An open doorway in a wall, with the connector in its floor for what comes on the other side. */
    private static void doorway(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop out, String pool, String floor) {
        connector(m, bes, x, z, out, jig("bastion_out", "bastion_in", pool, floor));
        clear(m, x, 1, z, x, 2, z);
    }

    private static void connector(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop out, CompoundTag tag) {
        put(m, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, out), x, 0, z);
        bes.put(new BlockPos(x, 0, z), tag);
    }

    /** A small ruined yard over the void, with a brazier, a patch of crimson and a fallen pillar. The row between its two
     *  doorways stays free. What comes behind it is from the pool {@code next}. */
    static Built courtyard(String next) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 6, mid = 3;
        floor(m, max);
        wallX(m, BastionStyle::masonry, 0, 0, 3, 2.5, 3, 2, 2.5, 0);
        wallZ(m, BastionStyle::masonry, 0, 2.5, 3, 0, 3, 2.5);
        wallZ(m, BastionStyle::masonry, max, 2, 3, 0, 2.5, 1);
        wallX(m, BastionStyle::masonry, max, 0, 2, 1.5, 0, 1, 1.5, 0);
        for (final int[] c : new int[][]{{0, 0, 5}, {max, 0, 4}, {0, max, 3}, {max, max, 2}}) {
            post(m, c[0], c[1], c[2]);
            put(m, SLAB, c[0], c[2] + 1, c[1]);
        }
        put(m, SLAB, 0, 3, mid);
        put(m, brickStair(Direction.WEST, Half.TOP), 1, 4, 0);
        put(m, BARS, 3, 2, 0);

        put(m, CARVED, 3, 1, 1);
        put(m, Blocks.LAVA_CAULDRON.defaultBlockState(), 3, 2, 1);
        put(m, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 4, 0, 4, 5, 0, 4, 4, 0, 5, 5, 0, 5, 3, 0, 5);
        put(m, Blocks.CRIMSON_FUNGUS.defaultBlockState(), 5, 1, 5);
        put(m, Blocks.CRIMSON_ROOTS.defaultBlockState(), 4, 1, 5, 5, 1, 4);
        put(m, GILDED, 1, 1, 5);
        put(m, SLAB, 1, 2, 5, 5, 1, 1);
        put(m, along(Blocks.POLISHED_BASALT, Direction.Axis.X), 2, 1, 5);

        connector(m, bes, 0, mid, FrontAndTop.WEST_UP, jig("bastion_in", "empty", "minecraft:empty", "minecraft:blackstone"));
        doorway(m, bes, max, mid, FrontAndTop.EAST_UP, next, "minecraft:blackstone");
        return new Built(m, bes);
    }

    /** A 9×9 ruin with a lodestone treasure plinth, a magma-cube spawner and the best loot. */
    static Built vault() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        floor(m, max);
        put(m, GILDED, 1, 0, 1, 7, 0, 1, 1, 0, 7, 7, 0, 7);
        wallX(m, BastionStyle::masonry, 0, 0, 5, 6, 5, 6, 5, 6, 4.5, 0);
        wallZ(m, BastionStyle::masonry, 0, 6, 5, 6, 5, 5.5, 4, 3);
        wallZ(m, BastionStyle::masonry, max, 4.5, 5, 3.5, 2, 0, 1.5, 2);
        wallX(m, BastionStyle::masonry, max, 0, 2, 1.5, 1, 0, 0, 0.5, 1, 0);
        gateway(m, SLAB_TOP);
        post(m, 0, 0, 8);
        post(m, max, 0, 6);
        post(m, 0, max, 4);
        post(m, max, max, 2);
        put(m, CARVED, 0, 8, 0);
        put(m, POST, 0, 9, 0);
        put(m, SLAB, max, 7, 0);
        put(m, SLAB_TOP, 0, 3, mid);      // the lintel over the west doorway
        put(m, GILDED, 1, 3, 0, 7, 3, 0);
        buttress(m, 2, -1, 4, Direction.SOUTH);
        buttress(m, 6, -1, 4, Direction.SOUTH);
        buttress(m, max + 1, 2, 3, Direction.WEST);

        // What is left of a gallery along the two high walls, with chains and lanterns under it.
        for (int x = 1; x <= 6; x++) {
            put(m, brickStair(Direction.NORTH, Half.TOP), x, 4, 1);
        }
        put(m, BRICK, 1, 4, 1);
        put(m, SLAB_TOP, 7, 4, 1, 2, 4, 2);
        put(m, brickStair(Direction.WEST, Half.TOP), 1, 4, 2, 1, 4, 3);
        put(m, chain(), 1, 3, 1, 6, 3, 1, 6, 2, 1, 1, 3, 3, 2, 3, 2, 2, 2, 2);
        put(m, hangingLantern(), 1, 2, 1, 1, 2, 3);
        // Two of its pillars.
        post(m, 6, 2, 4);
        put(m, CARVED, 6, 5, 2);
        put(m, brickStair(Direction.SOUTH, Half.BOTTOM), 6, 5, 1);
        post(m, 2, 6, 2);
        put(m, SLAB, 2, 3, 6);

        put(m, CARVED, mid, 1, mid);
        put(m, Blocks.LODESTONE.defaultBlockState(), mid, 2, mid);
        put(m, GOLD, mid - 1, 1, mid);
        chest(m, bes, mid + 1, 1, mid, Direction.EAST, "bastion_treasure"); // back to the pedestal
        chest(m, bes, 6, 1, 6, Direction.NORTH, "bastion_other");
        magmaSpawner(m, bes, 2, 1, 2);

        // The south wall lies in and before the ruin.
        put(m, masonry(4, 1, 9), 4, 1, 9);
        put(m, SLAB, 3, 1, 9, 9, 1, 5);
        put(m, ROUGH_SLAB, 5, 1, 7);
        put(m, brickStair(Direction.WEST, Half.BOTTOM), 6, 1, 9);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 7, 1, 5);

        doorway(m, bes, 0, mid, FrontAndTop.WEST_UP, YARDS, "minecraft:blackstone");
        anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:blackstone");
        return shifted(new Built(m, bes), 0, 1);
    }

    /** The three-wide gate in the north wall, a stair in each upper corner and {@code keystone} between them. */
    private static void gateway(Map<BlockPos, BlockState> m, BlockState keystone) {
        for (int y = 1; y <= 3; y++) {
            clear(m, 3, y, 0, 4, y, 0, 5, y, 0);
        }
        put(m, brickStair(Direction.WEST, Half.TOP), 3, 4, 0);
        put(m, keystone, 4, 4, 0);
        put(m, brickStair(Direction.EAST, Half.TOP), 5, 4, 0);
    }

    /** A ramp (11 long with the rest), one arch over a lava channel, and a gate tower of which the far wall still stands. */
    static Built arch() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        fill(m, 0, 10, 0, 0, 2, 4, ROUGH);
        fill(m, 4, 7, 0, 0, 3, 3, Blocks.LAVA.defaultBlockState()); // walled in by the blackstone round it
        // The ramp up, on solid masonry.
        for (int x = 0; x <= 3; x++) {
            for (int z = 1; z <= 5; z++) {
                for (int y = 1; y <= x; y++) {
                    m.put(new BlockPos(x, y, z), masonry(x, y, z));
                }
                put(m, brickStair(Direction.EAST, Half.BOTTOM), x, x + 1, z);
            }
        }
        clear(m, 0, 1, 1);
        put(m, ROUGH_SLAB, 1, 2, 5);
        // One arch over the lava, its parapet broken on the south side.
        for (int z = 1; z <= 5; z++) {
            for (int x = 4; x <= 7; x++) {
                m.put(new BlockPos(x, 4, z), masonry(x, 4, z));
            }
            put(m, brickStair(Direction.WEST, Half.TOP), 4, 3, z);
            put(m, brickStair(Direction.EAST, Half.TOP), 7, 3, z);
        }
        clear(m, 6, 4, 5);
        put(m, SLAB_TOP, 6, 4, 1);
        put(m, brickStair(Direction.WEST, Half.TOP), 5, 4, 5);
        put(m, GILDED, 4, 4, 3, 7, 4, 3);
        put(m, GOLD, 5, 4, 3);
        put(m, POST, 4, 5, 1, 5, 5, 1, 7, 5, 1, 4, 5, 5, 7, 5, 5, 3, 5, 1, 3, 5, 5);
        put(m, Blocks.LANTERN.defaultBlockState(), 4, 6, 1);
        put(m, chain(), 5, 3, 1, 5, 2, 1);

        gateTower(m);
        put(m, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 9, 4, 2);
        put(m, Blocks.CRIMSON_ROOTS.defaultBlockState(), 9, 5, 2);
        chest(m, bes, 9, 5, 4, Direction.NORTH, "bastion_other"); // onto the walkway

        // A landing at the foot of the ramp: right behind a low doorway you would hit your head on the first step, and from here
        // you can also come from the sides when there is a yard in front of it.
        fill(m, -1, -1, 0, 0, 2, 4, ROUGH);
        connector(m, bes, -1, 3, FrontAndTop.WEST_UP, jig("bastion_out", "bastion_in", YARDS, "minecraft:blackstone"));
        anchor(m, bes, new BlockPos(5, 0, 3), "minecraft:blackstone");
        return new Built(m, bes);
    }

    /** The bridge's far end: a solid foot with a niche on either side, and above the deck three broken corners. */
    private static void gateTower(Map<BlockPos, BlockState> m) {
        for (int x = 8; x <= 10; x++) {
            for (int z = 1; z <= 5; z++) {
                for (int y = 1; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), masonry(x, y, z));
                }
                put(m, POLISHED, x, 4, z);
            }
        }
        for (final int z : new int[]{1, 5}) {
            clear(m, 9, 1, z, 9, 2, z);
            put(m, SLAB_TOP, 9, 3, z);
            put(m, GILDED, 9, 1, z == 1 ? 2 : 4);
        }
        for (final int x : new int[]{8, 10}) {
            buttress(m, x, 0, 3, Direction.SOUTH);
            buttress(m, x, 6, 3, Direction.NORTH);
        }
        for (final int[] c : new int[][]{{8, 1, 8}, {10, 1, 8}, {10, 5, 7}, {8, 5, 6}}) {
            fill(m, c[0], c[0], 6, c[2], c[1], c[1], BASALT);
            put(m, BRICK, c[0], 5, c[1]);
        }
        for (final int[] c : new int[][]{{2, 8}, {3, 7}, {4, 6}}) {
            for (int y = 5; y <= c[1]; y++) {
                m.put(new BlockPos(10, y, c[0]), masonry(10, y, c[0]));
            }
        }
        put(m, BARS, 10, 6, 3);
        put(m, SLAB, 10, 7, 4, 9, 9, 1, 10, 9, 2, 9, 5, 5, 8, 7, 5);
        put(m, SLAB_TOP, 9, 8, 2);
        put(m, POST, 9, 5, 1);
        put(m, BRICK, 9, 8, 1, 8, 8, 2, 8, 9, 1, 10, 9, 1);
        put(m, brickStair(Direction.NORTH, Half.TOP), 8, 8, 3);
        put(m, chain(), 9, 7, 1, 8, 7, 3);
        put(m, hangingLantern(), 9, 6, 1);
    }

    /** A 9×9 house, its walls eight high at the back and gone at the front, with half an upper floor. */
    static Built house() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        floor(m, max);
        wallX(m, BastionStyle::masonry, 0, 0, 8, 7.5, 8, 0, 7, 8, 6.5, 0);
        wallZ(m, BastionStyle::masonry, 0, 8, 7, 7.5, 0, 6, 4.5, 3);
        wallZ(m, BastionStyle::masonry, max, 7, 6.5, 6, 4, 3, 2.5, 1);
        wallX(m, BastionStyle::masonry, max, 0, 3, 2.5, 2, 0, 1, 1.5, 0, 0);
        for (final int[] c : new int[][]{{0, 0, 9}, {max, 0, 8}, {0, max, 4}, {max, max, 2}, {mid, 0, 8}, {0, mid, 7}, {mid, max, 3}}) {
            post(m, c[0], c[1], c[2]);
        }
        put(m, SLAB, 0, 10, 0, 4, 9, 0, 8, 9, 0, 0, 5, 8);
        put(m, SLAB_TOP, max, 3, mid);    // the lintel over the east doorway
        buttress(m, 2, -1, 4, Direction.SOUTH);
        buttress(m, 6, -1, 6, Direction.SOUTH); // as high as its wall, so whoever lands on it can get off
        buttress(m, -1, 2, 4, Direction.EAST);
        put(m, BARS, 2, 2, 0, 6, 2, 0, 0, 2, 2, 0, 2, 6, 2, 6, 0, 6, 6, 0, 0, 6, 2, 8, 6, 2);
        upstairs(m);

        // Downstairs: a wart bed behind its kerb, stores, and the chest in the corner under the floor.
        for (int x = 6; x <= 7; x++) {
            for (int z = 1; z <= 2; z++) {
                put(m, Blocks.SOUL_SAND.defaultBlockState(), x, 0, z);
                put(m, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, (x + z) % 4), x, 1, z);
            }
        }
        put(m, BRICK, 5, 1, 1, 7, 1, 3);
        put(m, SLAB, 5, 1, 2, 6, 1, 3);
        chest(m, bes, 1, 1, 1, Direction.SOUTH, "bastion_other");
        put(m, GOLD, 2, 1, 1);
        put(m, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.SOUTH), 3, 1, 1);
        put(m, standingBarrel(), 1, 1, 3);
        put(m, candles(Blocks.CANDLE, 2), 1, 2, 3);
        put(m, hangingLantern(), 3, 2, 2, 5, 2, 3);
        // The south wall lies in and before the house.
        put(m, GILDED, 2, 0, 6, 3, 1, 7);
        put(m, SLAB, 6, 1, 6, 5, 1, 9);
        put(m, masonry(7, 1, 7), 7, 1, 7);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 6, 1, 7);
        put(m, ROUGH_SLAB, 7, 1, 9);

        doorway(m, bes, max, mid, FrontAndTop.EAST_UP, YARDS, "minecraft:blackstone");
        anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:blackstone");
        return shifted(new Built(m, bes), 1, 1);
    }

    /** Half an upper floor of crimson planks, broken off along a ragged line, with the stair up to it and a place to sleep. */
    private static void upstairs(Map<BlockPos, BlockState> m) {
        final int[] planksTo = {4, 4, 4, 3, 4, 5, 5}; // the last whole plank of every row, x = 1..7
        for (int x = 1; x <= 7; x++) {
            final int edge = planksTo[x - 1];
            fill(m, x, x, 4, 4, 1, edge, Blocks.CRIMSON_PLANKS.defaultBlockState());
            if (x == 2 || x == 5 || x == 7) {
                put(m, topSlab(Blocks.CRIMSON_SLAB), x, 4, edge + 1);
            }
        }
        for (final int x : new int[]{3, 5}) {
            fill(m, x, x, 3, 3, 1, 3, along(Blocks.STRIPPED_CRIMSON_STEM, Direction.Axis.Z));
        }
        for (int step = 0; step < 4; step++) { // on solid masonry, up along the west wall
            final int z = 7 - step;
            for (int y = 1; y <= step; y++) {
                m.put(new BlockPos(1, y, z), masonry(1, y, z));
            }
            put(m, stair(Blocks.CRIMSON_STAIRS, step == 0 ? Direction.WEST : Direction.NORTH, Half.BOTTOM), 1, step + 1, z); // you come from the room
        }
        put(m, Blocks.RED_CARPET.defaultBlockState(), 1, 5, 1, 1, 5, 2);
        put(m, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2, 5, 1);
        put(m, topSlab(Blocks.CRIMSON_SLAB), 4, 5, 1);
        put(m, candles(Blocks.CANDLE, 1), 4, 6, 1);
        put(m, Blocks.DECORATED_POT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 6, 5, 1);
        put(m, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST), 7, 5, 1);
        put(m, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 6, 4, 2); // the Nether grows back in through the floor
        put(m, Blocks.CRIMSON_ROOTS.defaultBlockState(), 6, 5, 2);
    }

    /**
     * A crumbling rampart of cracked bricks with corner towers of crying obsidian that weep into the walls beside them, a
     * shard of it in the middle between gold and gilded blackstone, a magma-cube spawner and a chest. It has no roof, so the
     * garrison stands on its floor.
     */
    static Built rampart() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                put(m, scatter(x, 0, z, 6) != 0 ? POLISHED : scatter(x, 5, z, 3) == 0 ? TEARS : ROUGH, x, 0, z);
            }
        }
        final Masonry cracked = (x, y, z) -> scatter(x, y, z, 3) == 0 ? BRICK : CRACKED;
        wallX(m, cracked, 0, 0, 5, 6, 5, 6, 5, 6, 4.5, 0);
        wallZ(m, cracked, 0, 5, 4.5, 5, 4, 4.5, 3, 2.5);
        wallZ(m, cracked, max, 4, 3.5, 2, 0, 0, 1.5, 2);
        wallX(m, cracked, max, 0, 2.5, 2, 1, 0, 0.5, 1.5, 2, 0);
        gateway(m, TEARS);
        // The corners weep, and it has run into the walls beside them.
        for (final int[] c : new int[][]{{0, 0, 7}, {max, 0, 5}, {0, max, 4}, {max, max, 3}}) {
            fill(m, c[0], c[0], 1, c[2], c[1], c[1], TEARS);
            put(m, c[2] == 7 ? Blocks.BLACKSTONE_WALL.defaultBlockState() : ROUGH_SLAB, c[0], c[2] + 1, c[1]);
        }
        put(m, Blocks.OBSIDIAN.defaultBlockState(), 0, 4, 0, max, 2, 0);
        put(m, TEARS, 1, 2, 0, 0, 1, 1, 7, 2, 0, 0, 1, 7, 0, 3, 7, 1, 4, 0, 0, 3, 1, 8, 1, 1);
        for (final int x : new int[]{2, 6}) {
            fill(m, x, x, 1, 3, -1, -1, ROUGH);
            put(m, brickStair(Direction.SOUTH, Half.BOTTOM), x, 4, -1);
        }
        put(m, masonry(-1, 1, 2), -1, 1, 2);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), -1, 2, 2, -1, 1, 5);

        // The wept heart: a chiseled dais under a crying-obsidian shard, flanked by gold and gilded blackstone.
        put(m, CARVED, mid, 1, mid);
        put(m, TEARS, mid, 2, mid, mid, 3, mid);
        put(m, ROUGH_SLAB, mid, 4, mid);
        put(m, GOLD, mid - 1, 1, mid);
        put(m, GILDED, mid + 1, 1, mid, 6, 1, 2);
        // The spawner chained to a bracket over one corner, a lantern on the other, a chest at the back.
        magmaSpawner(m, bes, 2, 1, 2);
        put(m, brickStair(Direction.NORTH, Half.TOP), 2, 4, 1, 6, 4, 1);
        put(m, SLAB_TOP, 2, 4, 2);
        put(m, chain(), 2, 3, 2, 2, 2, 2, 6, 3, 1);
        put(m, hangingLantern(), 6, 2, 1);
        chest(m, bes, 6, 1, 6, Direction.NORTH, "bastion_other");
        // Rubble.
        put(m, TEARS, 2, 1, 6);
        put(m, SLAB, 1, 1, 6, 7, 1, 5, 4, 1, 9);
        put(m, ROUGH_SLAB, 2, 1, 7);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 7, 1, 3);
        clear(m, 5, 1, 8);
        put(m, cracked.at(3, 1, 9), 3, 1, 9);

        doorway(m, bes, max, mid, FrontAndTop.EAST_UP, REMNANT_YARDS, "minecraft:polished_blackstone"); // the collapsed east span
        anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:polished_blackstone");
        return shifted(new Built(m, bes), 1, 1);
    }
}
