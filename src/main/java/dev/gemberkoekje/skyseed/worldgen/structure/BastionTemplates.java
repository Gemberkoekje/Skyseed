package dev.gemberkoekje.skyseed.worldgen.structure;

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

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Bastion remnant structures — three weighted variants in the {@code skyseed:bastion/bastion} pool, mirroring the
 * vanilla bastion types:
 * <ul>
 *   <li><b>Treasure</b> — a blackstone ruin with a broken gallery along its high walls, a lodestone treasure plinth, a
 *       {@code bastion_treasure} chest and a magma-cube spawner.</li>
 *   <li><b>Bridge</b> — a ramp and one arch over a lava channel to a broken gate tower, which holds a
 *       {@code bastion_other} chest.</li>
 *   <li><b>Housing</b> — a tall ruined house with half of its upper floor left, a wart bed, stores and a
 *       {@code bastion_other} chest.</li>
 * </ul>
 * Piglins, a brute, hoglins and magma cubes drift across whichever lands (the theme's {@code mobs}). A fourth, more
 * ruined {@link #remnant()} lives in its own {@code skyseed:bastion/remnant} pool: the rare-structure roll on the
 * bastion-biome Large Nether seeds (crying obsidian + cracked polished blackstone), distinct from the dedicated seed's
 * pool. Its garrison appears on the floor round the anchor. See PLANOFPLANS.md.
 *
 * <p>The walls are ruins: each cell has its own height (see {@link #wallX}), highest at the north-west corner and nearly
 * gone in the south-east. Buttresses and rubble lie outside the walls, so a piece is laid out round its walls and
 * {@linkplain StructureParts#shifted moved} clear of zero at the end. <b>Nothing may stick out on the side of a
 * {@link #courtConnector}</b>: a courtyard whose box touches the bastion's is silently left out.
 */
public final class BastionTemplates {
    private BastionTemplates() {}

    private static final BlockState BASALT = Blocks.POLISHED_BASALT.defaultBlockState();
    private static final BlockState BRICK = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState CRACKED = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState BLACKSTONE = Blocks.BLACKSTONE.defaultBlockState();
    private static final BlockState POLISHED = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
    private static final BlockState CHISELED = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
    private static final BlockState GILDED = Blocks.GILDED_BLACKSTONE.defaultBlockState();
    private static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
    private static final BlockState SLAB = Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState();
    private static final BlockState SLAB_TOP = topSlab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
    private static final BlockState ROUGH_SLAB = Blocks.BLACKSTONE_SLAB.defaultBlockState();
    private static final BlockState PARAPET = Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();
    private static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("treasure.nbt"), treasure());
        writeIfAbsent(dir.resolve("bridge.nbt"), bridge());
        writeIfAbsent(dir.resolve("housing.nbt"), housing());
        writeIfAbsent(dir.resolve("remnant.nbt"), remnant());
        writeIfAbsent(dir.resolve("courtyard.nbt"), courtyard());
    }

    /** The masonry of a bastion: polished blackstone bricks, some cracked, some fallen back to raw blackstone. */
    static BlockState bricks(int x, int y, int z) {
        return switch (scatter(x, y, z, 7)) {
            case 0, 6 -> CRACKED;
            case 4 -> BLACKSTONE;
            default -> BRICK;
        };
    }

    /** The floor of a bastion: polished blackstone with raw and brick slabs between. */
    static BlockState paving(int x, int z) {
        return switch (scatter(x, 0, z, 5)) {
            case 2 -> BLACKSTONE;
            case 4 -> BRICK;
            default -> POLISHED;
        };
    }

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

    /** A floor-level outward connector (Phase 5 sprawl) on a bastion wall, drawing the courtyard pool; the doorway
     *  above it is open (a ruined breach when nothing attaches, a passage when a courtyard does). */
    private static void courtConnector(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop dir, String floor) {
        put(m, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, dir), x, 0, z);
        bes.put(new BlockPos(x, 0, z), jig("skyseed:bastion_edge", "skyseed:court_door", "skyseed:bastion/courtyard", floor));
        clear(m, x, 1, z, x, 2, z);
    }

    /** A connective courtyard (Phase 5): a small ruined yard cantilevering off a bastion over the void, with a brazier, a
     *  patch of crimson and a fallen pillar — a door connector that mates a wall's {@link #courtConnector}, and a far
     *  connector that re-draws the courtyard pool so bastions sprawl into chained yards. The row between the two doorways
     *  stays free. */
    private static Built courtyard() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 6, mid = 3;
        floor(m, max);
        wallX(m, BastionTemplates::bricks, 0, 0, 3, 2.5, 3, 2, 2.5, 0);
        wallZ(m, BastionTemplates::bricks, 0, 2.5, 3, 0, 3, 2.5);
        wallZ(m, BastionTemplates::bricks, max, 2, 3, 0, 2.5, 1);
        wallX(m, BastionTemplates::bricks, max, 0, 2, 1.5, 0, 1, 1.5, 0);
        for (final int[] c : new int[][]{{0, 0, 5}, {max, 0, 4}, {0, max, 3}, {max, max, 2}}) {
            post(m, c[0], c[1], c[2]);
            put(m, SLAB, c[0], c[2] + 1, c[1]);
        }
        put(m, SLAB, 0, 3, mid);
        put(m, brickStair(Direction.WEST, Half.TOP), 1, 4, 0);
        put(m, BARS, 3, 2, 0);

        put(m, CHISELED, 3, 1, 1);
        put(m, Blocks.LAVA_CAULDRON.defaultBlockState(), 3, 2, 1);
        put(m, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 4, 0, 4, 5, 0, 4, 4, 0, 5, 5, 0, 5, 3, 0, 5);
        put(m, Blocks.CRIMSON_FUNGUS.defaultBlockState(), 5, 1, 5);
        put(m, Blocks.CRIMSON_ROOTS.defaultBlockState(), 4, 1, 5, 5, 1, 4);
        put(m, GILDED, 1, 1, 5);
        put(m, SLAB, 1, 2, 5, 5, 1, 1);
        put(m, along(Blocks.POLISHED_BASALT, Direction.Axis.X), 2, 1, 5);

        // Door connector (−X, mates a wall) + far connector (+X, re-draws the courtyard pool).
        put(m, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.WEST_UP), 0, 0, mid);
        bes.put(new BlockPos(0, 0, mid), jig("skyseed:court_door", "skyseed:bastion_edge", "minecraft:empty", "minecraft:blackstone"));
        courtConnector(m, bes, max, mid, FrontAndTop.EAST_UP, "minecraft:blackstone");
        return new Built(m, bes);
    }

    /** A 9×9 ruin with a lodestone treasure plinth, a magma-cube spawner and the best loot. */
    private static Built treasure() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        floor(m, max);
        put(m, GILDED, 1, 0, 1, 7, 0, 1, 1, 0, 7, 7, 0, 7);
        wallX(m, BastionTemplates::bricks, 0, 0, 5, 6, 5, 6, 5, 6, 4.5, 0);
        wallZ(m, BastionTemplates::bricks, 0, 6, 5, 6, 5, 5.5, 4, 3);
        wallZ(m, BastionTemplates::bricks, max, 4.5, 5, 3.5, 2, 0, 1.5, 2);
        wallX(m, BastionTemplates::bricks, max, 0, 2, 1.5, 1, 0, 0, 0.5, 1, 0);
        gateway(m, SLAB_TOP);
        post(m, 0, 0, 8);
        post(m, max, 0, 6);
        post(m, 0, max, 4);
        post(m, max, max, 2);
        put(m, CHISELED, 0, 8, 0);
        put(m, PARAPET, 0, 9, 0);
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
        put(m, CHISELED, 6, 5, 2);
        put(m, brickStair(Direction.SOUTH, Half.BOTTOM), 6, 5, 1);
        post(m, 2, 6, 2);
        put(m, SLAB, 2, 3, 6);

        put(m, CHISELED, mid, 1, mid);
        put(m, Blocks.LODESTONE.defaultBlockState(), mid, 2, mid);
        put(m, GOLD, mid - 1, 1, mid);
        chest(m, bes, mid + 1, 1, mid, Direction.EAST, "bastion_treasure"); // back to the pedestal
        chest(m, bes, 6, 1, 6, Direction.NORTH, "bastion_other");
        magmaSpawner(m, bes, 2, 1, 2);

        // The south wall lies in and before the ruin.
        put(m, bricks(4, 1, 9), 4, 1, 9);
        put(m, SLAB, 3, 1, 9, 9, 1, 5);
        put(m, ROUGH_SLAB, 5, 1, 7);
        put(m, brickStair(Direction.WEST, Half.BOTTOM), 6, 1, 9);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 7, 1, 5);

        courtConnector(m, bes, 0, mid, FrontAndTop.WEST_UP, "minecraft:blackstone");   // a yard may sprawl off the west wall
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
    private static Built bridge() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        fill(m, 0, 10, 0, 0, 2, 4, BLACKSTONE);
        fill(m, 4, 7, 0, 0, 3, 3, Blocks.LAVA.defaultBlockState()); // walled in by the blackstone round it
        // The ramp up, on solid masonry.
        for (int x = 0; x <= 3; x++) {
            for (int z = 1; z <= 5; z++) {
                for (int y = 1; y <= x; y++) {
                    m.put(new BlockPos(x, y, z), bricks(x, y, z));
                }
                put(m, brickStair(Direction.EAST, Half.BOTTOM), x, x + 1, z);
            }
        }
        clear(m, 0, 1, 1);
        put(m, ROUGH_SLAB, 1, 2, 5);
        // One arch over the lava, its parapet broken on the south side.
        for (int z = 1; z <= 5; z++) {
            for (int x = 4; x <= 7; x++) {
                m.put(new BlockPos(x, 4, z), bricks(x, 4, z));
            }
            put(m, brickStair(Direction.WEST, Half.TOP), 4, 3, z);
            put(m, brickStair(Direction.EAST, Half.TOP), 7, 3, z);
        }
        clear(m, 6, 4, 5);
        put(m, SLAB_TOP, 6, 4, 1);
        put(m, brickStair(Direction.WEST, Half.TOP), 5, 4, 5);
        put(m, GILDED, 4, 4, 3, 7, 4, 3);
        put(m, GOLD, 5, 4, 3);
        put(m, PARAPET, 4, 5, 1, 5, 5, 1, 7, 5, 1, 4, 5, 5, 7, 5, 5, 3, 5, 1, 3, 5, 5);
        put(m, Blocks.LANTERN.defaultBlockState(), 4, 6, 1);
        put(m, chain(), 5, 3, 1, 5, 2, 1);

        gateTower(m);
        put(m, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 9, 4, 2);
        put(m, Blocks.CRIMSON_ROOTS.defaultBlockState(), 9, 5, 2);
        chest(m, bes, 9, 5, 4, Direction.NORTH, "bastion_other"); // onto the walkway

        anchor(m, bes, new BlockPos(5, 0, 3), "minecraft:blackstone");
        return new Built(m, bes);
    }

    /** The bridge's far end: a solid foot with a niche on either side, and above the deck three broken corners. */
    private static void gateTower(Map<BlockPos, BlockState> m) {
        for (int x = 8; x <= 10; x++) {
            for (int z = 1; z <= 5; z++) {
                for (int y = 1; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), bricks(x, y, z));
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
                m.put(new BlockPos(10, y, c[0]), bricks(10, y, c[0]));
            }
        }
        put(m, BARS, 10, 6, 3);
        put(m, SLAB, 10, 7, 4, 9, 9, 1, 10, 9, 2, 9, 5, 5, 8, 7, 5);
        put(m, SLAB_TOP, 9, 8, 2);
        put(m, PARAPET, 9, 5, 1);
        put(m, BRICK, 9, 8, 1, 8, 8, 2, 8, 9, 1, 10, 9, 1);
        put(m, brickStair(Direction.NORTH, Half.TOP), 8, 8, 3);
        put(m, chain(), 9, 7, 1, 8, 7, 3);
        put(m, hangingLantern(), 9, 6, 1);
    }

    /** A 9×9 house, its walls eight high at the back and gone at the front, with half an upper floor. */
    private static Built housing() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        floor(m, max);
        wallX(m, BastionTemplates::bricks, 0, 0, 8, 7.5, 8, 0, 7, 8, 6.5, 0);
        wallZ(m, BastionTemplates::bricks, 0, 8, 7, 7.5, 0, 6, 4.5, 3);
        wallZ(m, BastionTemplates::bricks, max, 7, 6.5, 6, 4, 3, 2.5, 1);
        wallX(m, BastionTemplates::bricks, max, 0, 3, 2.5, 2, 0, 1, 1.5, 0, 0);
        for (final int[] c : new int[][]{{0, 0, 9}, {max, 0, 8}, {0, max, 4}, {max, max, 2}, {mid, 0, 8}, {0, mid, 7}, {mid, max, 3}}) {
            post(m, c[0], c[1], c[2]);
        }
        put(m, SLAB, 0, 10, 0, 4, 9, 0, 8, 9, 0, 0, 5, 8);
        put(m, SLAB_TOP, max, 3, mid);    // the lintel over the east doorway
        buttress(m, 2, -1, 4, Direction.SOUTH);
        buttress(m, 6, -1, 3, Direction.SOUTH);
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
        put(m, bricks(7, 1, 7), 7, 1, 7);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 6, 1, 7);
        put(m, ROUGH_SLAB, 7, 1, 9);

        courtConnector(m, bes, max, mid, FrontAndTop.EAST_UP, "minecraft:blackstone");   // a yard may sprawl off the east doorway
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
                m.put(new BlockPos(1, y, z), bricks(1, y, z));
            }
            put(m, stair(Blocks.CRIMSON_STAIRS, Direction.NORTH, Half.BOTTOM), 1, step + 1, z);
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
     * A ruined bastion <b>remnant</b> for the rare-structure roll (its own {@code skyseed:bastion/remnant} pool, not
     * part of the dedicated seed's treasure/bridge/housing): a crumbling rampart of cracked polished-blackstone
     * bricks on a polished-blackstone floor, with weeping {@code crying_obsidian} corner towers and a wept
     * central shard, gilded/gold accents, a magma-cube spawner and a {@code bastion_other} chest. A piglin
     * garrison spawns in (the rare structure's {@code mobs} pack). Open-topped, so the garrison stands on the floor.
     */
    private static Built remnant() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 8, mid = 4;
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                put(m, scatter(x, 0, z, 6) != 0 ? POLISHED : scatter(x, 5, z, 3) == 0 ? CRYING : BLACKSTONE, x, 0, z);
            }
        }
        final Masonry cracked = (x, y, z) -> scatter(x, y, z, 3) == 0 ? BRICK : CRACKED;
        wallX(m, cracked, 0, 0, 5, 6, 5, 6, 5, 6, 4.5, 0);
        wallZ(m, cracked, 0, 5, 4.5, 5, 4, 4.5, 3, 2.5);
        wallZ(m, cracked, max, 4, 3.5, 2, 0, 0, 1.5, 2);
        wallX(m, cracked, max, 0, 2.5, 2, 1, 0, 0.5, 1.5, 2, 0);
        gateway(m, CRYING);
        // The corners weep, and it has run into the walls beside them.
        for (final int[] c : new int[][]{{0, 0, 7}, {max, 0, 5}, {0, max, 4}, {max, max, 3}}) {
            fill(m, c[0], c[0], 1, c[2], c[1], c[1], CRYING);
            put(m, c[2] == 7 ? Blocks.BLACKSTONE_WALL.defaultBlockState() : ROUGH_SLAB, c[0], c[2] + 1, c[1]);
        }
        put(m, Blocks.OBSIDIAN.defaultBlockState(), 0, 4, 0, max, 2, 0);
        put(m, CRYING, 1, 2, 0, 0, 1, 1, 7, 2, 0, 0, 1, 7, 0, 3, 7, 1, 4, 0, 0, 3, 1, 8, 1, 1);
        for (final int x : new int[]{2, 6}) {
            fill(m, x, x, 1, 3, -1, -1, BLACKSTONE);
            put(m, brickStair(Direction.SOUTH, Half.BOTTOM), x, 4, -1);
        }
        put(m, bricks(-1, 1, 2), -1, 1, 2);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), -1, 2, 2, -1, 1, 5);

        // The wept heart: a chiseled dais under a crying-obsidian shard, flanked by gold and gilded blackstone.
        put(m, CHISELED, mid, 1, mid);
        put(m, CRYING, mid, 2, mid, mid, 3, mid);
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
        put(m, CRYING, 2, 1, 6);
        put(m, SLAB, 1, 1, 6, 7, 1, 5, 4, 1, 9);
        put(m, ROUGH_SLAB, 2, 1, 7);
        put(m, brickStair(Direction.EAST, Half.BOTTOM), 7, 1, 3);
        clear(m, 5, 1, 8);
        put(m, cracked.at(3, 1, 9), 3, 1, 9);

        courtConnector(m, bes, max, mid, FrontAndTop.EAST_UP, "minecraft:polished_blackstone");   // a yard may sprawl off the collapsed east span
        anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:polished_blackstone");
        return shifted(new Built(m, bes), 1, 1);
    }
}
