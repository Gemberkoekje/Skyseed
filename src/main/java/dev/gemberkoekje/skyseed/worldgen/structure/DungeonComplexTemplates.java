package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Sprawling Dungeon (SKYDUNGEONPLAN Part A) — a recursing jigsaw of small cobblestone rooms + corridors, dressed
 * like the vanilla monster dungeon (cobble, mossed by the {@code hamlet_weathering} pool processor, mob spawners,
 * {@code chests/simple_dungeon}), with the better masonry of its first builders where it counts: brick round every doorway,
 * brick paths through the floors, a cornice in the rooms. It is connected like a vanilla stronghold (a hub, straight/corner/cross corridors, and
 * varied terminal rooms). Every piece self-links through the {@code dungeon_complex/parts} pool via doorway connectors
 * ({@link StructureParts#jig} jigsaw blocks whose final state is air, so a connected pair opens into one passage and an
 * unreached one is a shallow alcove in the island stone). The {@code start} hub carries an open stepped stairwell up to
 * the surface — the only tell of the buried complex. Reused two ways: the Huge Rocky 2.5% rare, and the dedicated
 * {@code dungeon_large} island seed. See {@link DevStructureGenerator}.
 */
public final class DungeonComplexTemplates {
    private DungeonComplexTemplates() {}

    /** Every piece self-links through this pool — connector name = target = {@code skyseed:dungeon}. */
    private static final String POOL = "skyseed:dungeon_complex/parts";

    private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();
    private static final BlockState BRICKS = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState CHISELED = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
    private static final BlockState POST = Blocks.STONE_BRICK_WALL.defaultBlockState();
    private static final BlockState COBWEB = Blocks.COBWEB.defaultBlockState();
    //? if >=26.1.2 {
    /*private static final BlockState CHAIN = Blocks.IRON_CHAIN.defaultBlockState();*/
    //?} else {
    private static final BlockState CHAIN = Blocks.CHAIN.defaultBlockState();
    //?}

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("start.nbt"), start());
        writeIfAbsent(dir.resolve("corridor.nbt"), corridor());
        writeIfAbsent(dir.resolve("corner.nbt"), corner());
        writeIfAbsent(dir.resolve("cross.nbt"), cross());
        writeIfAbsent(dir.resolve("cell_block.nbt"), cellBlock());
        writeIfAbsent(dir.resolve("flooded_room.nbt"), floodedRoom());
        writeIfAbsent(dir.resolve("lava_room.nbt"), lavaRoom());
        writeIfAbsent(dir.resolve("treasure_vault.nbt"), treasureVault());
        writeIfAbsent(dir.resolve("dead_end.nbt"), deadEnd());
        writeIfAbsent(dir.resolve("stairs_down.nbt"), stairsDown());
        writeIfAbsent(dir.resolve("shaft.nbt"), shaft());
        for (final String mob : new String[]{"zombie", "skeleton", "spider"}) {
            writeIfAbsent(dir.resolve("spawner_" + mob + ".nbt"), spawnerRoom("minecraft:" + mob));
        }
    }

    // ---- shared geometry helpers -------------------------------------------------------------------------------

    /** A cobblestone box from the origin to {@code (maxX, ceilY, maxZ)}: floor, ceiling, walls, hollow (air) inside. */
    private static void box(Map<BlockPos, BlockState> m, int maxX, int maxZ, int ceilY) {
        for (int x = 0; x <= maxX; x++) {
            for (int z = 0; z <= maxZ; z++) {
                m.put(new BlockPos(x, 0, z), (x + z) % 5 == 0 ? MOSSY : COBBLE);
                m.put(new BlockPos(x, ceilY, z), COBBLE);
                final boolean wall = x == 0 || x == maxX || z == 0 || z == maxZ;
                for (int y = 1; y < ceilY; y++) {
                    m.put(new BlockPos(x, y, z), wall ? (x + y + z) % 7 == 0 ? MOSSY : COBBLE : AIR);
                }
            }
        }
    }

    /** A solid cobble block from the origin to {@code (maxX, maxY, maxZ)} — carved afterwards for descending pieces. */
    private static void solid(Map<BlockPos, BlockState> m, int maxX, int maxY, int maxZ) {
        for (final BlockPos p : BlockPos.betweenClosed(0, 0, 0, maxX, maxY, maxZ)) {
            m.put(p.immutable(), (p.getX() + p.getY() + p.getZ()) % 7 == 0 ? MOSSY : COBBLE);
        }
    }

    /** The better masonry: stone brick, some of it cracked or mossy. */
    private static BlockState brick(int x, int y, int z) {
        return mix(x, y, z, BRICKS, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), BRICKS, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
    }

    /** Brick set into the floor at every x, z pair in {@code cells}. */
    private static void path(Map<BlockPos, BlockState> m, int... cells) {
        for (int i = 0; i < cells.length; i += 2) {
            m.put(new BlockPos(cells[i], 0, cells[i + 1]), brick(cells[i], 0, cells[i + 1]));
        }
    }

    /** Upside-down stairs all round under the ceiling, backs to the wall, with a full block in the corners. */
    private static void cornice(Map<BlockPos, BlockState> m, int maxX, int maxZ, int y) {
        for (int x = 1; x < maxX; x++) {
            m.put(new BlockPos(x, y, 1), stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.TOP));
            m.put(new BlockPos(x, y, maxZ - 1), stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.TOP));
        }
        for (int z = 1; z < maxZ; z++) {
            m.put(new BlockPos(1, y, z), stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.TOP));
            m.put(new BlockPos(maxX - 1, y, z), stair(Blocks.COBBLESTONE_STAIRS, Direction.EAST, Half.TOP));
        }
        for (final int x : new int[]{1, maxX - 1}) {
            for (final int z : new int[]{1, maxZ - 1}) {
                m.put(new BlockPos(x, y, z), BRICKS);
            }
        }
    }

    /** A 1-wide, 2-tall doorway connector at floor level {@code (x,1,z)} facing {@code dir}, self-linking into the parts pool. */
    private static void door(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop dir) {
        doorAt(m, bes, x, 1, z, dir);
    }

    /** As {@link #door}, but at an arbitrary height {@code y} — so a piece's two doors can sit at different levels (the
     *  descending staircase / shaft), which makes the next piece attach lower and the complex go down, not just out. */
    private static void doorAt(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop dir) {
        doorway(m, x, y, z, dir, 2);
        m.put(new BlockPos(x, y, z), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, dir));
        bes.put(new BlockPos(x, y, z), jig("skyseed:dungeon", "skyseed:dungeon", POOL, "minecraft:air"));
    }

    /**
     * A one-way DESCENDING exit for the staircase/shaft, at the piece's low end: its name is {@code skyseed:dungeon_down},
     * which no ordinary piece <em>targets</em> — so a parent can never enter the stair from this low connector (which
     * would make it climb). It only ever expands downward (its target is {@code skyseed:dungeon}, so it still spawns the
     * ordinary pieces below). The entry stays the normal {@link #doorAt} at the high end, so stairs only ever go down.
     */
    private static void doorAtDown(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop dir, int height) {
        doorway(m, x, 1, z, dir, height);
        m.put(new BlockPos(x, 1, z), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, dir));
        bes.put(new BlockPos(x, 1, z), jig("skyseed:dungeon_down", "skyseed:dungeon", POOL, "minecraft:air"));
    }

    /** An opening {@code height} tall in the wall that {@code dir} looks out of, in a brick surround with a keystone. */
    private static void doorway(Map<BlockPos, BlockState> m, int x, int y, int z, FrontAndTop dir, int height) {
        final Direction.Axis along = dir.front().getClockWise().getAxis();
        for (int off = -1; off <= 1; off++) {
            for (int up = 0; up <= height; up++) {
                m.computeIfPresent(new BlockPos(x, y + up, z).relative(along, off), (p, old) -> brick(p.getX(), p.getY(), p.getZ()));
            }
        }
        for (int up = 0; up < height; up++) {
            m.put(new BlockPos(x, y + up, z), AIR);
        }
        m.put(new BlockPos(x, y + height, z), CHISELED);
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction facing) {
        m.put(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
        bes.put(p, lootChest("minecraft:chests/simple_dungeon"));
    }

    private static void skull(Map<BlockPos, BlockState> m, int x, int y, int z, int rotation) {
        m.put(new BlockPos(x, y, z), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, rotation));
    }

    /** Four stone posts on chiseled feet, one in each corner of the room. */
    private static void cornerPosts(Map<BlockPos, BlockState> m, int max, int top, BlockState foot, BlockState post) {
        for (final int x : new int[]{1, max - 1}) {
            for (final int z : new int[]{1, max - 1}) {
                m.put(new BlockPos(x, 1, z), foot);
                fill(m, x, x, 2, top, z, z, post);
            }
        }
    }

    /**
     * A hanging cage of iron trapdoors with someone still in it: four standing open against the middle cell and a closed one
     * for a floor, just over your head when {@code y} is 3. The chain holds it to a ceiling two blocks up.
     */
    private static void cage(Map<BlockPos, BlockState> m, int x, int y, int z) {
        final BlockState trapdoor = Blocks.IRON_TRAPDOOR.defaultBlockState();
        for (final Direction side : Direction.Plane.HORIZONTAL) { // an open trapdoor stands on the side it faces away from
            m.put(new BlockPos(x, y, z).relative(side), trapdoor.setValue(BlockStateProperties.HORIZONTAL_FACING, side)
                    .setValue(BlockStateProperties.OPEN, true));
        }
        m.put(new BlockPos(x, y - 1, z), trapdoor.setValue(BlockStateProperties.HALF, Half.TOP));
        m.put(new BlockPos(x, y + 1, z), CHAIN);
        skull(m, x, y, z, 2);
    }

    // ---- pieces ------------------------------------------------------------------------------------------------

    /** A buried 9×9 hub: four corridor branches, posts in the corners, two cages and a lantern on a chain, with no surface
     *  entrance — the sink seats the whole complex deep in the island, so you only find it by digging in (a fun surprise). */
    private static Built start() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 8, 8, 5);
        cornice(m, 8, 8, 4);
        cornerPosts(m, 8, 3, CHISELED, POST);
        for (int x = 0; x <= 8; x++) { // a brick path from every door, meeting in a round
            for (int z = 0; z <= 8; z++) {
                if (Math.abs((x - 4) * (z - 4)) <= 2) {
                    path(m, x, z);
                }
            }
        }
        m.put(new BlockPos(4, 5, 4), CHISELED);
        m.put(new BlockPos(4, 4, 4), CHAIN);
        m.put(new BlockPos(4, 3, 4), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        cage(m, 6, 3, 2);
        cage(m, 2, 3, 6);
        m.put(new BlockPos(7, 1, 6), stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        m.put(new BlockPos(1, 3, 2), COBWEB);
        // Four corridor branches; no surface stair — the complex is fully buried (the sink puts it deep in the island).
        door(m, bes, 4, 0, FrontAndTop.NORTH_UP);
        door(m, bes, 4, 8, FrontAndTop.SOUTH_UP);
        door(m, bes, 0, 4, FrontAndTop.WEST_UP);
        door(m, bes, 8, 4, FrontAndTop.EAST_UP);
        anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:chiseled_stone_bricks");
        return new Built(m, bes);
    }

    /** A straight 3-wide corridor with a brick rib halfway, doors N + S (the jigsaw rotates it for E–W runs). */
    private static Built corridor() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 2, 4, 3);
        path(m, 1, 0, 1, 1, 1, 2, 1, 3, 1, 4);
        fill(m, 0, 0, 1, 2, 2, 2, BRICKS);
        fill(m, 2, 2, 1, 2, 2, 2, BRICKS);
        m.put(new BlockPos(1, 3, 2), CHISELED);
        m.put(new BlockPos(1, 2, 2), COBWEB); // a stray cobweb
        door(m, bes, 1, 0, FrontAndTop.NORTH_UP);
        door(m, bes, 1, 4, FrontAndTop.SOUTH_UP);
        return new Built(m, bes);
    }

    /** An L-corner, doors N + E (rotated for the other three turns), with some rubble where nobody walks. */
    private static Built corner() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 4, 4, 3);
        path(m, 2, 0, 2, 1, 2, 2, 3, 2, 4, 2);
        skull(m, 1, 1, 3, 6);
        m.put(new BlockPos(1, 2, 3), COBWEB);
        m.put(new BlockPos(1, 1, 2), Blocks.COBBLESTONE_SLAB.defaultBlockState());
        m.put(new BlockPos(3, 1, 3), stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        door(m, bes, 2, 0, FrontAndTop.NORTH_UP);
        door(m, bes, 4, 2, FrontAndTop.EAST_UP);
        return new Built(m, bes);
    }

    /** A 4-way crossing — the branch points, doors on all sides + a lantern hanging from the keystone. */
    private static Built cross() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 4, 4, 4);
        for (int i = 0; i <= 4; i++) {
            path(m, 2, i, i, 2);
        }
        for (final int x : new int[]{1, 3}) {
            for (final int z : new int[]{1, 3}) {
                m.put(new BlockPos(x, 3, z), Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP));
            }
        }
        m.put(new BlockPos(2, 4, 2), CHISELED);
        m.put(new BlockPos(2, 3, 2), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        door(m, bes, 2, 0, FrontAndTop.NORTH_UP);
        door(m, bes, 2, 4, FrontAndTop.SOUTH_UP);
        door(m, bes, 0, 2, FrontAndTop.WEST_UP);
        door(m, bes, 4, 2, FrontAndTop.EAST_UP);
        return new Built(m, bes);
    }

    /** A spawner room (vanilla-dungeon style): a mob spawner centred on the floor + two loot chests; one door (a
     *  destination). Three baked variants, each dressed for its mob: torn-up floor for zombies, bones for skeletons, webs and
     *  moss for spiders. No light in here: monsters need it dark. */
    private static Built spawnerRoom(String mobId) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 6, 6, 4);
        cornice(m, 6, 6, 3);
        path(m, 3, 0, 3, 1, 2, 2, 3, 2, 4, 2, 2, 3, 4, 3, 2, 4, 3, 4, 4, 4);
        m.put(new BlockPos(3, 0, 3), CHISELED);
        m.put(new BlockPos(3, 1, 3), Blocks.SPAWNER.defaultBlockState());
        bes.put(new BlockPos(3, 1, 3), mobSpawner(mobId));
        chest(m, bes, new BlockPos(1, 1, 3), Direction.EAST);
        chest(m, bes, new BlockPos(5, 1, 3), Direction.WEST);
        m.put(new BlockPos(2, 3, 4), CHAIN);
        m.put(new BlockPos(4, 3, 2), CHAIN);
        m.put(new BlockPos(1, 2, 1), COBWEB);
        m.put(new BlockPos(5, 2, 5), COBWEB);
        switch (mobId) {
            case "minecraft:zombie" -> {
                for (final int[] c : new int[][]{{1, 5}, {1, 4}, {5, 1}, {5, 2}, {4, 5}}) {
                    m.put(new BlockPos(c[0], 0, c[1]), Blocks.COARSE_DIRT.defaultBlockState());
                }
                m.put(new BlockPos(1, 1, 5), MOSSY);
                m.put(new BlockPos(2, 1, 5), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState());
            }
            case "minecraft:skeleton" -> {
                fill(m, 1, 1, 1, 2, 5, 5, along(Blocks.BONE_BLOCK, Direction.Axis.Y));
                fill(m, 5, 5, 1, 2, 1, 1, along(Blocks.BONE_BLOCK, Direction.Axis.Y));
                m.put(new BlockPos(3, 2, 6), along(Blocks.BONE_BLOCK, Direction.Axis.X));
                m.put(new BlockPos(5, 2, 5), AIR);
                skull(m, 5, 1, 5, 14);
            }
            case "minecraft:spider" -> {
                for (final int[] c : new int[][]{{1, 2, 5}, {5, 2, 1}, {2, 2, 1}, {5, 1, 5}, {1, 2, 2}, {4, 2, 5}, {2, 3, 3}, {4, 3, 4}}) {
                    m.put(new BlockPos(c[0], c[1], c[2]), COBWEB);
                }
                for (final int[] c : new int[][]{{1, 5}, {2, 5}, {5, 2}}) {
                    m.put(new BlockPos(c[0], 0, c[1]), Blocks.MOSS_BLOCK.defaultBlockState());
                }
            }
            default -> throw new IllegalArgumentException("no dungeon room for " + mobId);
        }
        door(m, bes, 3, 0, FrontAndTop.NORTH_UP);
        return new Built(m, bes);
    }

    /** A prison cell block (stronghold-style): a walkway with two barred cells beside it, doors N + S (a pass-through). The
     *  first cell stands open and holds the chest; the second never let its prisoner go. */
    private static Built cellBlock() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 4, 6, 4);
        path(m, 3, 0, 3, 1, 3, 2, 3, 3, 3, 4, 3, 5, 3, 6);
        fill(m, 2, 2, 1, 3, 1, 5, BARS);
        fill(m, 1, 2, 1, 3, 3, 3, BRICKS);
        fill(m, 2, 2, 1, 2, 2, 2, AIR); // the way into the first cell
        chest(m, bes, new BlockPos(1, 1, 1), Direction.SOUTH);
        m.put(new BlockPos(1, 3, 1), COBWEB);
        fill(m, 1, 1, 0, 0, 4, 5, Blocks.COARSE_DIRT.defaultBlockState());
        m.put(new BlockPos(1, 1, 4), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        fill(m, 1, 1, 2, 3, 4, 4, CHAIN);
        skull(m, 1, 1, 5, 7);
        door(m, bes, 3, 0, FrontAndTop.NORTH_UP);
        door(m, bes, 3, 6, FrontAndTop.SOUTH_UP);
        return new Built(m, bes);
    }

    /** A flooded room — a drowned spawner on a plinth in the water, two sunken steps to it from the door N, and dripstone
     *  overhead. */
    private static Built floodedRoom() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 6, 6, 4);
        cornice(m, 6, 6, 3);
        // Flood the interior floor with a thin water layer (contained by the cobble walls).
        fill(m, 1, 5, 1, 1, 1, 5, Blocks.WATER.defaultBlockState());
        m.put(new BlockPos(3, 1, 3), CHISELED); // a dry plinth
        m.put(new BlockPos(3, 2, 3), Blocks.SPAWNER.defaultBlockState());
        bes.put(new BlockPos(3, 2, 3), mobSpawner("minecraft:drowned"));
        m.put(new BlockPos(3, 1, 1), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        m.put(new BlockPos(3, 1, 2), Blocks.COBBLESTONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        cornerPosts(m, 6, 2, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState());
        for (final int[] c : new int[][]{{2, 4}, {4, 2}, {4, 4}}) {
            m.put(new BlockPos(c[0], 3, c[1]), Blocks.POINTED_DRIPSTONE.defaultBlockState()
                    .setValue(BlockStateProperties.VERTICAL_DIRECTION, Direction.DOWN));
        }
        for (final int[] c : new int[][]{{2, 2}, {4, 5}, {5, 3}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.SEAGRASS.defaultBlockState());
        }
        m.put(new BlockPos(2, 2, 5), Blocks.LILY_PAD.defaultBlockState());
        m.put(new BlockPos(5, 2, 4), Blocks.LILY_PAD.defaultBlockState());
        m.put(new BlockPos(0, 2, 3), BARS);
        m.put(new BlockPos(6, 2, 3), BARS);
        door(m, bes, 3, 0, FrontAndTop.NORTH_UP);
        return new Built(m, bes);
    }

    /** A lava-hazard room — a lava trench you must cross to the chest, over the magma step or a jump, door N. The brick along
     *  the trench has burnt through in places. */
    private static Built lavaRoom() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 6, 6, 4);
        cornice(m, 6, 6, 3);
        path(m, 3, 0, 3, 1);
        for (int x = 1; x <= 5; x++) {
            path(m, x, 2, x, 4);
            m.put(new BlockPos(x, 0, 3), Blocks.LAVA.defaultBlockState()); // a lava trench across the room
        }
        for (final int[] c : new int[][]{{3, 3}, {1, 2}, {4, 4}}) { // a single stepping stone, and two hot spots beside it
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.MAGMA_BLOCK.defaultBlockState());
        }
        m.put(new BlockPos(5, 0, 2), Blocks.BLACKSTONE.defaultBlockState());
        m.put(new BlockPos(2, 0, 4), Blocks.BLACKSTONE.defaultBlockState());
        cornerPosts(m, 6, 2, CHISELED, POST);
        chest(m, bes, new BlockPos(3, 1, 5), Direction.NORTH);
        m.put(new BlockPos(2, 1, 5), stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(4, 1, 5), stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM));
        m.put(new BlockPos(2, 3, 3), CHAIN);
        fill(m, 4, 4, 2, 3, 3, 3, CHAIN);
        door(m, bes, 3, 0, FrontAndTop.NORTH_UP);
        return new Built(m, bes);
    }

    /** The treasure vault — the capstone {@code centerpiece}: a barred strongroom with three chests round a gold block in the
     *  floor, one door (terminal). */
    private static Built treasureVault() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 6, 6, 4);
        cornice(m, 6, 6, 3);
        path(m, 3, 0, 3, 1, 3, 2, 3, 3, 2, 3, 4, 3, 2, 4, 4, 4);
        m.put(new BlockPos(3, 0, 4), Blocks.GOLD_BLOCK.defaultBlockState());
        // An inner barred wall just past the door — the strongroom gate, with a 1-wide opening.
        fill(m, 1, 5, 1, 2, 2, 2, BARS);
        fill(m, 1, 5, 3, 3, 2, 2, BRICKS);
        fill(m, 1, 1, 1, 2, 2, 2, BRICKS);
        fill(m, 5, 5, 1, 2, 2, 2, BRICKS);
        fill(m, 3, 3, 1, 2, 2, 2, AIR);
        m.put(new BlockPos(3, 3, 2), CHISELED);
        chest(m, bes, new BlockPos(1, 1, 4), Direction.EAST);
        chest(m, bes, new BlockPos(5, 1, 4), Direction.WEST);
        chest(m, bes, new BlockPos(3, 1, 5), Direction.NORTH);
        for (final int x : new int[]{2, 4}) {
            m.put(new BlockPos(x, 1, 5), CHISELED);
            m.put(new BlockPos(x, 2, 5), Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, x == 2 ? 3 : 2)
                    .setValue(BlockStateProperties.LIT, true));
        }
        m.put(new BlockPos(3, 3, 4), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        door(m, bes, 3, 0, FrontAndTop.NORTH_UP);
        return new Built(m, bes);
    }

    /** A capped dead-end stub — one door, the other three sides solid, so a branch terminates as a small alcove. */
    private static Built deadEnd() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        box(m, 2, 2, 3);
        path(m, 1, 0, 1, 1);
        m.put(new BlockPos(1, 1, 2), Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        m.put(new BlockPos(1, 2, 2), BARS);
        m.put(new BlockPos(1, 2, 1), COBWEB);
        skull(m, 1, 1, 1, 1);
        door(m, bes, 1, 0, FrontAndTop.NORTH_UP);
        return new Built(m, bes);
    }

    /** A descending staircase: 1-wide brick stairs cut into a solid block, their top door (nbt y5) four blocks above the
     *  bottom door (nbt y1) — so whatever attaches below lands four levels down. The complex goes down, not just out. */
    private static Built stairsDown() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        solid(m, 2, 8, 4);
        for (int z = 0; z <= 4; z++) {
            final int tread = 4 - z; // descends one per step; the last one is floor, level with the next piece
            m.put(new BlockPos(1, tread, z), z < 4 ? stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM) : BRICKS);
            // 3-tall headroom over each tread, so the 45° descent isn't head-blocked by the next step's ceiling.
            fill(m, 1, 1, tread + 1, tread + 3, z, z, AIR);
            m.put(new BlockPos(1, tread + 4, z), BRICKS);
            m.put(new BlockPos(0, tread + 1, z), brick(0, tread + 1, z));
            m.put(new BlockPos(2, tread + 1, z), brick(2, tread + 1, z));
        }
        doorAt(m, bes, 1, 5, 0, FrontAndTop.NORTH_UP);       // top — the entry (a parent connects here)
        doorAtDown(m, bes, 1, 4, FrontAndTop.SOUTH_UP, 3);   // bottom — one-way descending exit (4 lower), 3 tall: see above
        return new Built(m, bes);
    }

    /** A ladder shaft (a "ladder room"): a solid 3×3 tower with brick bands and a 1-wide ladder well down its core, its top
     *  door (nbt y7) six blocks above its bottom door (nbt y1) — a steeper plunge than the staircase. */
    private static Built shaft() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        solid(m, 2, 9, 2);                     // 1 block taller, so the top rung has a clear block above it
        for (int y = 0; y <= 9; y += 3) {
            for (int x = 0; x <= 2; x++) {
                for (int z = 0; z <= 2; z++) {
                    m.put(new BlockPos(x, y, z), brick(x, y, z));
                }
            }
        }
        fill(m, 1, 1, 1, 8, 1, 1, AIR);        // carve the ladder well AND a head-clearance block (y8) above the top rung
        fill(m, 1, 1, 1, 7, 1, 1, Blocks.LADDER.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST)); // rungs y1-7, backed by the east wall
        doorAt(m, bes, 1, 7, 0, FrontAndTop.NORTH_UP);       // top — the entry, level with the top rung (clear above to dismount)
        doorAtDown(m, bes, 1, 2, FrontAndTop.SOUTH_UP, 2);   // bottom — one-way descending exit (6 lower)
        return new Built(m, bes);
    }
}
